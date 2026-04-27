package com.hms.user.service;

import com.hms.user.dto.UserDTO;
import com.hms.user.enums.Roles;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class ApiService {

    private final WebClient.Builder webClient;

    public Mono<Long> addProfile(UserDTO userDTO){
        if(userDTO.getRole().equals(Roles.DOCTOR)){
            
        return webClient.build()
                .post()
                .uri("http://localhost:8081/profile/doctor/add")
                .bodyValue(userDTO)
                .retrieve().bodyToMono(Long.class);

        } else if (userDTO.getRole().equals(Roles.PATIENT)) {
            return webClient.build().post()
                    .uri("http://localhost:8081/profile/patient/add")
                    .bodyValue(userDTO)
                    .retrieve().bodyToMono(Long.class);
        }

        return null;
    }
}
