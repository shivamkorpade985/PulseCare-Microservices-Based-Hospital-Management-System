package com.hms.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hms.user.entity.User;
import com.hms.user.enums.Roles;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {

    private Long id;

    @NotBlank(message = "Name is mandatory")
    private String name;

    @NotBlank(message = "Email is mandatory")
    @Email(message = "Email should be valid")
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) //do not expose password in responses
    @NotBlank(message = "Password is mandatory")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,15}$",
            message = "Password must be 8-15 characters long and include at least one uppercase letter, one lowercase letter, one digit, and one special character"
    )
    private String password;

    private Roles role;
    private Long profileId;


    public User toEntity(){
            return new User(this.id,this.name,this.email, this.password,this.role,this.profileId);
    }
}
