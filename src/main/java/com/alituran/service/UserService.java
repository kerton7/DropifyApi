package com.alituran.service;

import com.alituran.entity.User;
import com.alituran.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {


    private final UserRepository userRepository;

    public User getOrCreateUser(Jwt jwt){
        String keycloakId = jwt.getSubject();

        return userRepository.findByKeycloakId(keycloakId).orElseGet(()->{
            User newUser = new User();
            newUser.setKeycloakId(keycloakId);
            newUser.setEmail(jwt.getClaimAsString("email"));
            newUser.setUsername(jwt.getClaimAsString("preferred_username"));
             return userRepository.save(newUser);
        });
    }




}
