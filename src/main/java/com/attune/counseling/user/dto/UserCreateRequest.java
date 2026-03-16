package com.attune.counseling.user.dto;

import com.attune.counseling.user.entity.User;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UserCreateRequest {
    private String email;
    private String password;
    private String name;

    public User toEntity(String encodedPassword) {
        return new User(this.email, encodedPassword, this.name);
    }
}
