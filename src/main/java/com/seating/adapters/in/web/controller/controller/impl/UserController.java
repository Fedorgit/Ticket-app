package com.seating.adapters.in.web.controller.controller.impl;

import com.seating.adapters.in.web.controller.controller.interfaces.IUser;
import com.seating.adapters.out.dto.user.UserDto;
import com.seating.ports.in.interfaces.AuthUser;
import com.seating.security.dto.GoogleLoginRequest;
import com.seating.security.dto.RefreshRequest;
import com.seating.security.dto.TokenResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController implements IUser {

    private final AuthUser authUser;

    @PostMapping("/google")
    public TokenResponse loginWithGoogle(@RequestBody GoogleLoginRequest request) {
        return authUser.getAccessToken(request);
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@RequestBody RefreshRequest request) {
        return authUser.getRefreshToken(request);
    }


    @Override
    public ResponseEntity<UserDto> setUserInfo() {
        return null;
    }

    @Override
    public ResponseEntity<UserDto> getUser() {
        return null;
    }

    @Override
    public ResponseEntity<?> deleteUser() {
        return null;
    }

    @Override
    public ResponseEntity<?> login() {
        return null;
    }

//    public String addUser(){
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        if (authentication instanceof OAuth2AuthenticationToken token){
//            OAuth2User oAuth2User = token.getPrincipal();
//            if (oAuth2User!=null){
//                Map<String, Object> attributes = oAuth2User.getAttributes();
//                Optional<User> optionalUser = userRepository.findById((String) attributes.get("sub"));
//                if (optionalUser.isEmpty()){
//                    User user = new User();
//                    user.setId((String) attributes.get("sub"));
//                    user.setFirstName((String) attributes.get("given_name"));
//                    user.setLastName((String) attributes.get("family_name"));
//                    user.setEmail((String) attributes.get("email"));
//                    user.setRole(new Role());
//                    user.setBirthDay(LocalDate.now());
//                    userRepository.save(user);
//                }
//                StringBuilder stringBuilder =new StringBuilder();
//                attributes.forEach((s, o) -> {
//                    stringBuilder
//                            .append(s)
//                            .append(":")
//                            .append(o.toString())
//                            .append("\n");
//                });
//                return "Hello" + stringBuilder.toString();
//            }
//        }
//        return "NoToken";
//    }
}
