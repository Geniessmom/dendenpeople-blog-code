package com.deundeun.domain.worker;

import jakarta.persistence.Embeddable;
import java.time.LocalDateTime;

/**
 * Trust-Fit AI가 산출한 종합 신뢰 점수
 *
 * Worker가 직접 계산하지 않는다.
 * Azure ML 파이프라인 결과를 수신해서 저장한다.
 *
 * 구성 요소:
 * - reviewAvgScore    : 리뷰 평균 점수 (0.0 ~ 5.0)
 * - completionRate    : 매칭 완료율 (0.0 ~ 1.0)
 * - reRequestRate     : 재의뢰율 (0.0 ~ 1.0) — 단골 지표
 * - noShowCount       : 노쇼 횟수 (감점 요소)
 * - totalScore        : 종합 점수 (0 ~ 100, AI 산출)
 */
@Embeddable
public class TrustScore {

    private static final double MINIMUM_THRESHOLD = 60.0;

    private double reviewAvgScore;
    private double completionRate;
    private double reRequestRate;
    private int noShowCount;
    private double totalScore;
    private LocalDateTime calculatedAt;

    protected TrustScore() {}

    // 신규 등록 시 초기값
    public static TrustScore initial() {
        TrustScore score = new TrustScore();
        score.reviewAvgScore = 0.0;
        score.completionRate = 0.0;
        score.reRequestRate = 0.0;
        score.noShowCount = 0;
        score.totalScore = 0.0;
        score.calculatedAt = LocalDateTime.now();
        return score;
    }

    // Azure ML 결과 수신
    public static TrustScore of(
            double reviewAvgScore,
            double completionRate,
            double reRequestRate,
            int noShowCount,
            double totalScore) {

        validate(reviewAvgScore, completionRate, reRequestRate, noShowCount, totalScore);

        TrustScore score = new TrustScore();
        score.reviewAvgScore = reviewAvgScore;
        score.completionRate = completionRate;
        score.reRequestRate = reRequestRate;
        score.noShowCount = noShowCount;
        score.totalScore = totalScore;
        score.calculatedAt = LocalDateTime.now();
        return score;
    }

    private static void validate(double reviewAvg, double completionRate,
                                  double reRequestRate, int noShowCount, double totalScore) {
        if (reviewAvg < 0 || reviewAvg > 5.0)
            throw new IllegalArgumentException("리뷰 점수는 0~5 사이여야 합니다: " + reviewAvg);
        if (completionRate < 0 || completionRate > 1.0)
            throw new IllegalArgumentException("완료율은 0~1 사이여야 합니다: " + completionRate);
        if (noShowCount < 0)
            throw new IllegalArgumentException("노쇼 횟수는 0 이상이어야 합니다: " + noShowCount);
        if (totalScore < 0 || totalScore > 100)
            throw new IllegalArgumentException("종합 점수는 0~100 사이여야 합니다: " + totalScore);
    }

    // 매칭 최소 기준 통과 여부
    public boolean isAboveMinimumThreshold() {
        return totalScore >= MINIMUM_THRESHOLD;
    }

    // 등급 산출 (UI 표시용)
    public TrustGrade getGrade() {
        if (totalScore >= 90) return TrustGrade.PLATINUM;
        if (totalScore >= 80) return TrustGrade.GOLD;
        if (totalScore >= 70) return TrustGrade.SILVER;
        if (totalScore >= 60) return TrustGrade.BRONZE;
        return TrustGrade.UNRANKED;
    }

    public enum TrustGrade {
        PLATINUM("플래티넘"), GOLD("골드"), SILVER("실버"),
        BRONZE("브론즈"), UNRANKED("미등급");

        private final String displayName;
        TrustGrade(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
    }

    // Getters
    public double getReviewAvgScore() { return reviewAvgScore; }
    public double getCompletionRate() { return completionRate; }
    public double getReRequestRate() { return reRequestRate; }
    public int getNoShowCount() { return noShowCount; }
    public double getTotalScore() { return totalScore; }
    public LocalDateTime getCalculatedAt() { return calculatedAt; }
}
