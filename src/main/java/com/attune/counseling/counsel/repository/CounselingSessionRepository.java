package com.attune.counseling.counsel.repository;


import com.attune.counseling.counsel.entity.CounselingSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CounselingSessionRepository extends JpaRepository<CounselingSession, Long> {

    // userId로 찾기, startedAt을 기준으로 내림차순으로 페이징
    Page<CounselingSession> findByUserIdOrderByStartedAtDesc(Long userID, Pageable pageable);

    // LEFT JOIN을 사용(만일 리포트가 없다고 해도 안전하게 조회)
    @Query("SELECT s FROM CounselingSession s LEFT JOIN FETCH s.report WHERE s.id = :sessionId")
    Optional<CounselingSession> findByIdWithReport(@Param("sessionId") Long sessionId);

    // userId를 기반으로 세션 하나만 가져오기
    Optional<CounselingSession> findByUserId(Long userId);
}
