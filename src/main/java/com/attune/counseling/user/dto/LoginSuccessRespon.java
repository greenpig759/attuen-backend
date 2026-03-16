package com.attune.counseling.user.dto;

import com.attune.counseling.jwt.dto.TokenResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginSuccessRespon {
    private TokenResponse tokenResponse;
    private String name;
}
