package com.deundeun.domain.worker;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 든든피플 파출부(Worker) 핵심 도메인 엔티티
 *
 * 설계 원칙:
 * - 검증(Verification) 상태가 매칭 자격을 결정한다
 * - TrustScore는 AI가 산출해서 주입 — Worker 스스로 계산하지 않는다
 * - 서비스 분야(ServiceType)는 복수 보유 가능
 */
@Entity
@Table(name = "workers")
public class Worker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── 기본 정보 ──────────────────────────────────────────
    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String phoneNumber;

    @Column(nullable = false)
    private LocalDate birthDate;

    private String profileImageUrl;

    // ── 검증 상태 ──────────────────────────────────────────
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VerificationStatus verificationStatus;

    private LocalDateTime verifiedAt;

    // 검증 담당 거점 (전국 약 50개)
    private String verifiedBranch;

    // ── Trust-Fit 스코어 ───────────────────────────────────
    @Embedded
    private TrustScore trustScore;

    // ── 서비스 분야별 숙련도 ───────────────────────────────
    @OneToMany(mappedBy = "worker", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkerSkill> skills = new ArrayList<>();

    // ── 리뷰 ───────────────────────────────────────────────
    @OneToMany(mappedBy = "worker", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkerReview> reviews = new ArrayList<>();

    // ── 메타 ───────────────────────────────────────────────
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    protected Worker() {}

    // ── 생성 팩토리 ────────────────────────────────────────
    public static Worker register(String name, String phoneNumber, LocalDate birthDate) {
        Worker worker = new Worker();
        worker.name = name;
        worker.phoneNumber = phoneNumber;
        worker.birthDate = birthDate;
        worker.verificationStatus = VerificationStatus.PENDING;
        worker.trustScore = TrustScore.initial();
        worker.createdAt = LocalDateTime.now();
        worker.updatedAt = LocalDateTime.now();
        return worker;
    }

    // ── 검증 상태 전환 ────────────────────────────────────
    public void submitDocuments() {
        verificationStatus.validateTransitionTo(VerificationStatus.DOCUMENT_SUBMITTED);
        this.verificationStatus = VerificationStatus.DOCUMENT_SUBMITTED;
        this.updatedAt = LocalDateTime.now();
    }

    public void verify(String branch) {
        verificationStatus.validateTransitionTo(VerificationStatus.VERIFIED);
        this.verificationStatus = VerificationStatus.VERIFIED;
        this.verifiedBranch = branch;
        this.verifiedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public void suspend(String reason) {
        this.verificationStatus = VerificationStatus.SUSPENDED;
        this.updatedAt = LocalDateTime.now();
    }

    // ── Trust-Fit 스코어 갱신 (Azure ML → 주입) ──────────
    public void updateTrustScore(TrustScore newScore) {
        this.trustScore = newScore;
        this.updatedAt = LocalDateTime.now();
    }

    // ── 매칭 자격 확인 ────────────────────────────────────
    public boolean isMatchable() {
        return verificationStatus == VerificationStatus.VERIFIED
                && trustScore.isAboveMinimumThreshold();
    }

    // ── 스킬 추가 ─────────────────────────────────────────
    public void addSkill(ServiceType serviceType, int experienceMonths) {
        boolean alreadyExists = skills.stream()
                .anyMatch(s -> s.getServiceType() == serviceType);
        if (alreadyExists) {
            throw new IllegalArgumentException(
                serviceType.getDisplayName() + " 분야는 이미 등록되어 있습니다.");
        }
        skills.add(WorkerSkill.of(this, serviceType, experienceMonths));
    }

    // ── Getters ───────────────────────────────────────────
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getPhoneNumber() { return phoneNumber; }
    public VerificationStatus getVerificationStatus() { return verificationStatus; }
    public TrustScore getTrustScore() { return trustScore; }
    public List<WorkerSkill> getSkills() { return List.copyOf(skills); }
    public List<WorkerReview> getReviews() { return List.copyOf(reviews); }
}
