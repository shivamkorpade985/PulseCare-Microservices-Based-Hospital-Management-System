package com.hms.user.service;

import com.hms.user.clients.ProfileClient;
import com.hms.user.dto.UserDTO;
import com.hms.user.entity.User;
import com.hms.user.enums.Roles;
import com.hms.user.exception.HmsException;
import com.hms.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ProfileClient profileClient;

    @Override
    public void registerUser(UserDTO userDTO) throws HmsException {

        Optional<User> user = userRepository.findByEmail(userDTO.getEmail());
        if (user.isPresent()){
            throw new HmsException("USER_ALREADY_EXISTS");
        }

        if (userDTO.getRole() == null) {
            userDTO.setRole(Roles.PATIENT); // or USER
        }

        if(userDTO.getRole() == Roles.ADMIN){
            userDTO.setPassword(passwordEncoder.encode(userDTO.getPassword()));
            userRepository.save(userDTO.toEntity());
        }else {
            //create profile for doctor or patient
            userDTO.setPassword(passwordEncoder.encode(userDTO.getPassword()));

            Long profileId = null;
            if(userDTO.getRole().equals(Roles.DOCTOR)){
                 profileId = profileClient.addDoctorProfile(userDTO); //
            }
            else if (userDTO.getRole().equals(Roles.PATIENT)) {
                 profileId = profileClient.addPatientProfile(userDTO); //
            }

            System.out.println(profileId);
            userDTO.setProfileId(profileId);

            userRepository.save(userDTO.toEntity());
        }
    }

    @Override
    public UserDTO loginUser(UserDTO userDTO) throws HmsException {
        User user = userRepository.findByEmail(userDTO.getEmail())
                .orElseThrow(() -> new HmsException("USER_NOT_FOUND"));

        if( !passwordEncoder.matches(userDTO.getPassword(),user.getPassword())){
            throw new HmsException("INVALID_CREDENTIALS");
        }
        //user.setPassword(null);// removing password for response
        return user.toDTO();
    }

    @Override
    public UserDTO getUserById(Long id) throws HmsException {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new HmsException("USER_NOT_FOUND"));
        return user.toDTO();
    }

    @Override
    public void updateUser(UserDTO userDTO) {

        //Rare Case (If user wants to update his passoword or name)


    }

    @Override
    public UserDTO getUser(String email) throws HmsException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new HmsException("USER_NOT_FOUND"));
        return user.toDTO();
    }
}
