package com.attune.counseling.counsel.service;

import com.attune.counseling.counsel.dto.CounselingSessionListResponse;
import com.attune.counseling.counsel.dto.ReportDetailResponse;
import com.attune.counseling.counsel.entity.CounselingSession;
import com.attune.counseling.counsel.repository.CounselingSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CounselingService {

    private final CounselingSessionRepository counselingSessionRepository;

    // 상담 내역 목록 페이징 메서드
    @Transactional(readOnly = true)
    public Page<CounselingSessionListResponse> getSessionList(Long userId, Pageable pageable) {

        // DB에서 리스트 가져오기
        Page<CounselingSession> sessions = counselingSessionRepository.findByUserIdOrderByStartedAtDesc(userId, pageable);

        // 꺼내온 엔티티를 DTO로 변환, 리턴
        return sessions.map(session -> new CounselingSessionListResponse(
                session.getId(),
                session.getCounselingType(),
                session.getTopic(),
                session.getStartedAt(),
                session.getEndedAt()
        ));
    }

    // 상담 리포트 조회 메서드
    @Transactional(readOnly = true)
    public ReportDetailResponse getReportDetail(Long counselingSessionId, Long userId) {
        // DB에서 세션, 리포트 가져오기
        CounselingSession session = counselingSessionRepository.findByIdWithReport(counselingSessionId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 상담 내역입니다"));

        // 요청을 보낸 유저와 리포트의 유저가 동일 인물인지 검사
        if(!session.getUserId().equals(userId)) {
            throw new SecurityException("타인의 심리 상담 기록은 확인할 수 없습니다");
        }

        // 리포트 가져오기(만일 AI가 아직 생성중이라면 안내 문구 출력)
        if(session.getReport() == null) {
            throw new IllegalArgumentException("아직 AI가 리포트를 생성 중입니다");
        }

        // 문제 없다면 DTO 형태로 전송
        return new ReportDetailResponse(
                session.getTopic(),
                session.getStartedAt(),
                session.getEndedAt(),
                session.getReport().getSummary(),
                session.getReport().getPrimaryEmotion(),
                session.getReport().getFeedback(),
                session.getReport().getIssuedAt()
        );
    }

    // 상담 내역 삭제 메서드
    @Transactional
    public void deleteSession(Long sessionId, Long userId) {

        // DB에서 지울 세션 찾기
        CounselingSession session = counselingSessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 상담 내역입니다"));

        // 요청 유저와 세션의 유저가 동일 인물인지 확인
        if(!session.getUserId().equals(userId)) {
            throw new SecurityException("타인의 심리 상담 기록은 지울 수 없습니다");
        }

        // 이상 없다면 세션 삭제
        counselingSessionRepository.deleteById(sessionId);
    }
}
