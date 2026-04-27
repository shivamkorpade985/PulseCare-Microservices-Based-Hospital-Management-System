package com.hms.user.jwt;

import com.hms.user.dto.UserDTO;
import com.hms.user.exception.HmsException;
import com.hms.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MyUserDetailsService implements UserDetailsService{


    private final UserService userService;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        try {
            UserDTO dto = userService.getUser(email);

//            System.out.println(">>> EMAIL FROM DB = " + dto.getEmail());
//            System.out.println(">>> PASSWORD FROM DB = [" + dto.getPassword() + "]");

            //List<GrantedAuthority> authorities =
                  //  List.of(new SimpleGrantedAuthority("ROLE_" + dto.getRole().name())); // Prefixing with "ROLE_" fixed

            return new CustomUserDetails(
                    dto.getId(),
                    dto.getEmail(),   // username
                    dto.getEmail(),
                    dto.getPassword(),
                    dto.getRole(),
                    dto.getName(),
                    null
            );
        } catch (HmsException e) {
            throw new UsernameNotFoundException("User not found with email: " + email);
        }
    }
}
