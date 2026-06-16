package com.deundeun.domain.worker;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Worker 도메인 테스트")
class WorkerTest {

    private Worker createWorker() {
        return Worker.register("김든든", "010-1234-5678",
                LocalDate.of(1985, 3, 15));
    }

    @Nested
    @DisplayName("검증 상태 전환")
    class VerificationStatusTest {

        @Test
        @DisplayName("신규 등록 시 PENDING 상태이다")
        void registerWorker_isPending() {
            Worker worker = createWorker();
            assertThat(worker.getVerificationStatus())
                    .isEqualTo(VerificationStatus.PENDING);
        }

        @Test
        @DisplayName("서류 제출 → 검증 완료 정상 전환")
        void verificationFlow_success() {
            Worker worker = createWorker();

            worker.submitDocuments();
            assertThat(worker.getVerificationStatus())
                    .isEqualTo(VerificationStatus.DOCUMENT_SUBMITTED);

            worker.verify("의정부 거점");
            assertThat(worker.getVerificationStatus())
                    .isEqualTo(VerificationStatus.VERIFIED);
        }

        @Test
        @DisplayName("PENDING 상태에서 바로 VERIFIED로 전환 불가")
        void invalidTransition_throws() {
            Worker worker = createWorker();

            assertThatThrownBy(() -> worker.verify("의정부 거점"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("상태 전환은 허용되지 않습니다");
        }
    }

    @Nested
    @DisplayName("매칭 가능 여부")
    class MatchableTest {

        @Test
        @DisplayName("VERIFIED + TrustScore 60점 이상이면 매칭 가능")
        void matchable_whenVerifiedAndScoreAboveThreshold() {
            Worker worker = createWorker();
            worker.submitDocuments();
            worker.verify("강남 거점");

            TrustScore score = TrustScore.of(4.5, 0.95, 0.7, 0, 85.0);
            worker.updateTrustScore(score);

            assertThat(worker.isMatchable()).isTrue();
        }

        @Test
        @DisplayName("VERIFIED라도 TrustScore 60점 미만이면 매칭 불가")
        void notMatchable_whenScoreBelowThreshold() {
            Worker worker = createWorker();
            worker.submitDocuments();
            worker.verify("강남 거점");

            TrustScore lowScore = TrustScore.of(2.0, 0.5, 0.1, 3, 45.0);
            worker.updateTrustScore(lowScore);

            assertThat(worker.isMatchable()).isFalse();
        }

        @Test
        @DisplayName("PENDING 상태는 매칭 불가")
        void notMatchable_whenPending() {
            Worker worker = createWorker();
            assertThat(worker.isMatchable()).isFalse();
        }
    }

    @Nested
    @DisplayName("서비스 분야 스킬")
    class SkillTest {

        @Test
        @DisplayName("가사 + 간병 복수 분야 등록 가능")
        void addMultipleSkills() {
            Worker worker = createWorker();
            worker.addSkill(ServiceType.HOUSEKEEPING, 36);
            worker.addSkill(ServiceType.CAREGIVING, 12);

            assertThat(worker.getSkills()).hasSize(2);
        }

        @Test
        @DisplayName("동일 분야 중복 등록 불가")
        void duplicateSkill_throws() {
            Worker worker = createWorker();
            worker.addSkill(ServiceType.HOUSEKEEPING, 24);

            assertThatThrownBy(() -> worker.addSkill(ServiceType.HOUSEKEEPING, 12))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("이미 등록되어 있습니다");
        }

        @Test
        @DisplayName("경력 36개월 → ADVANCED 레벨")
        void skillLevel_advanced() {
            Worker worker = createWorker();
            worker.addSkill(ServiceType.HOUSEKEEPING, 36);

            WorkerSkill skill = worker.getSkills().get(0);
            assertThat(skill.getSkillLevel())
                    .isEqualTo(WorkerSkill.SkillLevel.ADVANCED);
        }
    }

    @Nested
    @DisplayName("TrustScore")
    class TrustScoreTest {

        @Test
        @DisplayName("90점 이상 → PLATINUM 등급")
        void trustGrade_platinum() {
            TrustScore score = TrustScore.of(5.0, 1.0, 0.9, 0, 92.0);
            assertThat(score.getGrade())
                    .isEqualTo(TrustScore.TrustGrade.PLATINUM);
        }

        @Test
        @DisplayName("리뷰 점수 범위 초과 시 예외")
        void invalidReviewScore_throws() {
            assertThatThrownBy(() -> TrustScore.of(6.0, 0.9, 0.5, 0, 80.0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("리뷰 점수는 0~5 사이");
        }
    }
}
