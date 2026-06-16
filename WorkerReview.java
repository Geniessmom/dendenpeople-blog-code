package com.deundeun.domain.worker;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 파출부 리뷰
 *
 * - 매칭 완료 후 의뢰인이 작성
 * - TrustScore 갱신 트리거 역할 (점수 누적 → Azure ML 재산출)
 * - 재의뢰 의사(wouldReRequest)가 Trust-Fit의 핵심 지표
 */
@Entity
@Table(name = "worker_reviews")
public class WorkerReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "worker_id", nullable = false)
    private Worker worker;

    // 매칭 ID (Job 도메인 참조)
    @Column(nullable = false)
    private Long jobId;

    // 별점 (1 ~ 5)
    @Column(nullable = false)
    private int score;

    // 재의뢰 의사 — TrustScore reRequestRate의 핵심 데이터
    private boolean wouldReRequest;

    private String comment;

    @Enumerated(EnumType.STRING)
    private ServiceType serviceType;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected WorkerReview() {}

    public static WorkerReview write(Worker worker, Long jobId,
                                      int score, boolean wouldReRequest,
                                      String comment, ServiceType serviceType) {
        validateScore(score);

        WorkerReview review = new WorkerReview();
        review.worker = worker;
        review.jobId = jobId;
        review.score = score;
        review.wouldReRequest = wouldReRequest;
        review.comment = comment;
        review.serviceType = serviceType;
        review.createdAt = LocalDateTime.now();
        return review;
    }

    private static void validateScore(int score) {
        if (score < 1 || score > 5) {
            throw new IllegalArgumentException("리뷰 점수는 1~5 사이여야 합니다: " + score);
        }
    }

    public int getScore() { return score; }
    public boolean isWouldReRequest() { return wouldReRequest; }
    public ServiceType getServiceType() { return serviceType; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
