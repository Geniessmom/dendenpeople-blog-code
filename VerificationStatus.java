package com.deundeun.domain.worker;

import java.util.Set;
import java.util.Map;

/**
 * 파출부 검증 상태
 *
 * 상태 흐름:
 * PENDING → DOCUMENT_SUBMITTED → VERIFIED
 *                                    ↓
 *                               SUSPENDED
 *
 * 매칭 엔진은 VERIFIED 상태만 후보로 올린다.
 */
public enum VerificationStatus {

    PENDING("서류 미제출") {
        @Override
        public Set<VerificationStatus> allowedNext() {
            return Set.of(DOCUMENT_SUBMITTED);
        }
    },
    DOCUMENT_SUBMITTED("서류 제출 완료") {
        @Override
        public Set<VerificationStatus> allowedNext() {
            return Set.of(VERIFIED);
        }
    },
    VERIFIED("검증 완료") {
        @Override
        public Set<VerificationStatus> allowedNext() {
            return Set.of(SUSPENDED);
        }
    },
    SUSPENDED("활동 정지") {
        @Override
        public Set<VerificationStatus> allowedNext() {
            return Set.of(); // 터미널 상태
        }
    };

    private final String displayName;

    VerificationStatus(String displayName) {
        this.displayName = displayName;
    }

    public abstract Set<VerificationStatus> allowedNext();

    public void validateTransitionTo(VerificationStatus next) {
        if (!allowedNext().contains(next)) {
            throw new IllegalStateException(
                String.format("'%s' → '%s' 상태 전환은 허용되지 않습니다.",
                    this.displayName, next.displayName));
        }
    }

    public String getDisplayName() {
        return displayName;
    }
}
