package com.mikheil.lore.service.profile;

import com.mikheil.lore.dto.profile.ProfileRequestDto;
import com.mikheil.lore.dto.profile.ProfileResponseDto;
import com.mikheil.lore.dto.profile.accountVerification.VerificationResponseDto;
import com.mikheil.lore.entity.user.User;
import com.mikheil.lore.repository.user.UserRepository;
import com.mikheil.lore.service.mail.MailService;
import com.mikheil.lore.service.user.AppUserDetailsService;
import com.mikheil.lore.util.JwtUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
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
    public ResponseEntity<?> logout(HttpServletResponse response) {
        try {
            // Clear the JWT cookie
            Cookie cookie = new Cookie("jwt", "");
            cookie.setMaxAge(0);  // Expire the cookie immediately
            cookie.setPath("/");
            cookie.setHttpOnly(true);
            cookie.setSecure(false);  // Set to true if using HTTPS
            response.addCookie(cookie);

            // Clear security context
            SecurityContextHolder.clearContext();

            return ResponseEntity.ok(Map.of("message", "Logged out successfully"));

        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", ex.getMessage()));
        }
    }

    @Override
    public ResponseEntity<?> sendResetOtp(String email) {
        try {
            User existingUser = userRepository.findByUserEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found by email: " + email));

            // generates 6 digit otp
            String otp = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));

            // set expiration time to 5 minutes
            long expireTime = System.currentTimeMillis() + (5 * 60 * 1000);

            //updates user
            existingUser.setResetOtp(otp);
            existingUser.setResetOtpExpiresAt(expireTime);

            //update user in database
            userRepository.save(existingUser);

            try {
                mailService.sendResetOtpMail(email, otp);
            } catch (Exception ex) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Map.of("error", "Unable to send mail: " + ex.getMessage()));
            }

            return ResponseEntity.ok(Map.of("message", "OTP sent successfully"));

        } catch (UsernameNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", ex.getMessage()));
        }
    }

    @Override
    public ResponseEntity<?> resetPassword(String email, String otp, String newPassword) {
        try {
            // Find new registered user in db
            User user = userRepository.findByUserEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found by email: " + email));

            // Compare user's submitted OTP with DB OTP
            if (user.getResetOtp() == null || !user.getResetOtp().equals(otp)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "Invalid OTP code"));
            }

            // Check if OTP expired
            if (System.currentTimeMillis() > user.getResetOtpExpiresAt()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "OTP code has expired"));
            }

            user.setUserPassword(passwordEncoder.encode(newPassword));
            user.setResetOtp(null);
            user.setResetOtpExpiresAt(0L);

            // save user with new data
            userRepository.save(user);

            return ResponseEntity.ok(Map.of("message", "Password reset successfully"));

        } catch (UsernameNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", ex.getMessage()));
        }
    }

    @Override
    public ResponseEntity<?> generateVerificationOtp(String email) {
        try {
            // Find new registered user in db
            User existingUser = userRepository.findByUserEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found by email: " + email));

            // Check if user is already verified
            if (existingUser.getIsAccountVerified()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("error", "User already verified"));
            }

            // generate 6 digit random number
            String otp = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));

            // set expiration time to 5 minutes
            long expireTime = System.currentTimeMillis() + (5 * 60 * 1000);

            // Get userName
            String userName = existingUser.getDisplayName();

            // Save OTP to user
            existingUser.setOtp(otp);
            existingUser.setOtpExpiresAt(expireTime);
            userRepository.save(existingUser);

            try {
                //send code to user for verification account
                mailService.sendVerificationOtpMail(email, userName, otp);
            } catch (Exception ex) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Map.of("error", "Unable to send mail: " + ex.getMessage()));
            }

            return ResponseEntity.ok(new VerificationResponseDto(
                    email,
                    "Verification code sent to your email"
            ));

        } catch (UsernameNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", ex.getMessage()));
        }
    }

    @Override
    public ResponseEntity<?> verifyOtp(String email, String userSubmittedOtp) {
        try {
            // Find user
            User user = userRepository.findByUserEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found by email: " + email));

            // Check if already verified
            if (user.getIsAccountVerified()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("error", "User already verified"));
            }

            // Compare user's submitted OTP with DB OTP
            if (user.getOtp() == null || !user.getOtp().equals(userSubmittedOtp)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "Invalid OTP code"));
            }

            // Check if OTP expired
            if (System.currentTimeMillis() > user.getOtpExpiresAt()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "OTP code has expired"));
            }

            // Mark as verified
            user.setIsAccountVerified(true);
            user.setOtp(null);
            user.setOtpExpiresAt(0L);
            userRepository.save(user);

            return ResponseEntity.ok(new VerificationResponseDto(
                    email,
                    "Email verified successfully"
            ));

        } catch (UsernameNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", ex.getMessage()));
        }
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
