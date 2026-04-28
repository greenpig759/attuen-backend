package com.attune.counseling.counsel.controller;


import com.attune.counseling.counsel.dto.CounselingSessionListResponse;
import com.attune.counseling.counsel.dto.ReportDetailResponse;
import com.attune.counseling.counsel.service.CounselingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/counseling")
@RequiredArgsConstructor
public class CounselingController {

    private final CounselingService counselingService;

    // 상담 내역 리스트 반환 컨트롤러
    @GetMapping("/sessions")
    public ResponseEntity<Page<CounselingSessionListResponse>> getSessionList(
            @AuthenticationPrincipal Long userId,
            @PageableDefault(size = 10, page = 0)Pageable pageable) {

        Page<CounselingSessionListResponse> response = counselingService.getSessionList(userId, pageable);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/sessions/{sessionId}/report")
    public ResponseEntity<ReportDetailResponse> getReportDetail(
            @PathVariable("sessionId") Long sessionId,
            @AuthenticationPrincipal Long userId) {

        ReportDetailResponse response = counselingService.getReportDetail(sessionId, userId);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/sessions/{sessionId}")
    public ResponseEntity<String> deleteSession(
            @PathVariable Long sessionId,
            @AuthenticationPrincipal Long userId
    ) {
        // 서비스 로직 실행
        counselingService.deleteSession(sessionId, userId);

        // 성공 사인 보내기
        return ResponseEntity.ok("상담 내역이 성공적으로 삭제되었습니다");
    }
}
