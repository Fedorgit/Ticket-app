package com.seating.config;

import com.seating.domain.service.UserService;
import com.seating.security.jwt.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class DomainConfig {

    private final JwtService jwtService;

//    @Bean
//    public UserService userService(){
//        return new UserService(jwtService);
//    }
}
