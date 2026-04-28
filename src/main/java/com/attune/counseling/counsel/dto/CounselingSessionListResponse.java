package com.attune.counseling.counsel.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class CounselingSessionListResponse {
    private long sessionId;
    private String counselingType;
    private String topic;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
}
