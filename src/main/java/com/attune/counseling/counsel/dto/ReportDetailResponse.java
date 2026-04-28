package com.attune.counseling.counsel.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class ReportDetailResponse {
    // 세션 기본 정보
    private String topic;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;

    // 리포트 정보
    private String summary;
    private String primaryEmotion;
    private String feedback;
    private LocalDateTime issuedAt;
}
