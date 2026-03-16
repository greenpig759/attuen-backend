package com.attune.counseling.jwt.dto;

import lombok.Getter;

@Getter
public class ReissueRequest {
    private String refreshToken;
}
