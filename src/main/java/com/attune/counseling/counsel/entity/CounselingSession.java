package com.attune.counseling.counsel.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor
@Table(name = "counseling_sessions")
public class CounselingSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, length = 50)
    private String counselingType;

    @Column(nullable = false)
    private String topic;

    @Column(nullable = false)
    private LocalDateTime startedAt;

    @Column(nullable = false)
    private LocalDateTime endedAt;

    @OneToOne(fetch = FetchType.LAZY, // 지연 로딩 설정인데 안 먹힌다고 함
            cascade = CascadeType.ALL) // 영속성 정의: 부모를 삭제하면 자식도 삭제
    @JoinColumn(name = "report_id")
    private CounselingReport report;

}
