package com.mikheil.lore.service.profile;

import com.mikheil.lore.dto.profile.ProfileRequestDto;
import com.mikheil.lore.dto.profile.ProfileResponseDto;
import com.mikheil.lore.dto.profile.accountVerification.VerificationResponseDto;
import com.mikheil.lore.entity.user.User;
import com.mikheil.lore.repository.user.UserRepository;
import com.mikheil.lore.service.mail.MailService;
import com.mikheil.lore.service.user.AppUserDetailsService;
import com.mikheil.lore.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService{

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final AppUserDetailsService appUserDetailsService;
    private final JwtUtil jwtUtil;
    private final MailService mailService;
    /*********************************  PUBLIC METHODS  ***************************************/
    @Override
    public ProfileResponseDto createProfile(ProfileRequestDto request){
        User user = convertToUserEntity(request);
        if(!userRepository.existsByUserEmail(request.getUserEmail())) {
            user = userRepository.save(user);
            return convertToProfileResponse(user);
        }
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exist");
    }

    @Override
    public ResponseEntity<?> login(ProfileRequestDto request){
        System.out.println(request.getUserEmail());
        try{
            authenticate(request.getUserEmail(), request.getUserPassword());
            final UserDetails userDetails = appUserDetailsService.loadUserByUsername(request.getUserEmail());
            final String jwtToken = jwtUtil.generateToken(userDetails);
            ResponseCookie cookie = ResponseCookie.from("jwt", jwtToken)
                    .httpOnly(true)
                    .path("/")
                    .maxAge(Duration.ofDays(1))
                    .sameSite("Strict")
                    .build();
            return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body("login successful");
        }
        catch (BadCredentialsException ex){
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", "Email or password is incorrect");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
        catch (DisabledException ex){
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", "Account is disabled");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        catch (Exception ex){
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", "Authentication failed");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
    }

    @Override
    public void sendResetOtp(String email) {
        User existingUser = userRepository.findByUserEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found by email: " + email));

        // generates 6 digit otp
        String otp = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));

        // set expiration time to 10 minutes
        long expireTime =  System.currentTimeMillis() + (3 * 60 * 1000);

        //updates user
        existingUser.setOtp(otp);
        existingUser.setOtpExpiresAt(expireTime);

        //update user in database
        userRepository.save(existingUser);

        try {
            mailService.sendResetOtpMail(email, otp);
        } catch (Exception ex) {
            throw new RuntimeException("Unable to send mail");
        }
    }

    @Override
    public void resetPassword(String email, String otp, String newPassword) {
        // Find new registered user in db
        User user = userRepository.findByUserEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found by email: " + email));

        // Compare user's submitted OTP with DB OTP
        if (user.getResetOtp() == null || !user.getResetOtp().equals(otp)) {
            throw new IllegalArgumentException("Invalid OTP code");
        }

        // Check if OTP expired
        if (System.currentTimeMillis() > user.getOtpExpiresAt()) {
            throw new IllegalArgumentException("OTP code has expired");
        }

        user.setUserPassword(passwordEncoder.encode(newPassword));
        user.setResetOtp(null);
        user.setResetOtpExpiresAt(0L);

        // save user with new data
        userRepository.save(user);

    }

    @Override
    public VerificationResponseDto generateVerificationOtp(String email) {
        // Find new registered user in db
        User existingUser = userRepository.findByUserEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found by email: " + email));

        // Check if user is already verified
        if (existingUser.getIsAccountVerified()) {
            throw new IllegalStateException("User already verified");
        }

        // generate 6 digit random number
        String otp = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));

        // set expiration time to 10 minutes
        long expireTime =  System.currentTimeMillis() + (3 * 60 * 1000);

        // Get userName
        String userName = existingUser.getDisplayName();

        // Save OTP to user
        existingUser.setOtp(otp);
        existingUser.setOtpExpiresAt(expireTime);
        userRepository.save(existingUser);

        //send code to user for verification account
        mailService.sendVerificationOtpMail(email, userName, otp);

        return new VerificationResponseDto(
                email,
                "Verification code sent to your email"
        );
    }

    @Override
    public VerificationResponseDto verifyOtp(String email, String userSubmittedOtp) {
        // Find user
        User user = userRepository.findByUserEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found by email: " + email));

        // Check if already verified
        if (user.getIsAccountVerified()) {
            throw new IllegalStateException("User already verified");
        }

        // Compare user's submitted OTP with DB OTP
        if (user.getOtp() == null || !user.getOtp().equals(userSubmittedOtp)) {
            throw new IllegalArgumentException("Invalid OTP code");
        }

        // Check if OTP expired
        if (System.currentTimeMillis() > user.getOtpExpiresAt()) {
            throw new IllegalArgumentException("OTP code has expired");
        }

        // Mark as verified
        user.setIsAccountVerified(true);
        user.setOtp(null);
        user.setOtpExpiresAt(0L);
        userRepository.save(user);

        return new VerificationResponseDto(
                email,
                "Email verified successfully"
        );
    }

    @Override
    public ProfileResponseDto getProfile(String email){
        User existingUser = userRepository.findByUserEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
        return convertToProfileResponse(existingUser);
    }

    /*********************************  PRIVET METHODS  ***************************************/
    private User convertToUserEntity(ProfileRequestDto request){
        return User.builder()
                .userName(request.getUserName())
                .userEmail(request.getUserEmail())
                .userPassword(passwordEncoder.encode(request.getUserPassword()))
                .userRole(request.getUserRole())
                .isAccountVerified(false)
                .build();
    }

    private ProfileResponseDto convertToProfileResponse(User newUser){
        return ProfileResponseDto.builder()
                .userName(newUser.getDisplayName())
                .userEmail(newUser.getUserEmail())
                .userRole(newUser.getUserRole())
                .isAccountVerified(newUser.getIsAccountVerified())
                .build();
    }

    private void authenticate(String email, String password){
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
    }


}
