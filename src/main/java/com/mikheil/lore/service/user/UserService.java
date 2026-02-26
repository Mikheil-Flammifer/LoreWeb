package com.mikheil.lore.service.user;

import com.mikheil.lore.dto.user.UserAddDto;
import com.mikheil.lore.entity.user.User;
import com.mikheil.lore.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    /*
    public List<User> findAll(){
        return UserRepository.findAll();
    }
    */

    public User findById(Long id){
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    public User create(UserAddDto userAddDto){
        User user = new User();
        user.setUserName(userAddDto.getName());
        user.setUserEmail(userAddDto.getEmail());
        user.setUserPassword(passwordEncoder.encode(userAddDto.getPassword()));
        user.setCreatedAt(Instant.now());

        return userRepository.save(user);
    }


}
