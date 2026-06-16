package com.deundeun.domain.worker;

import jakarta.persistence.*;

/**
 * 파출부 서비스 분야별 숙련도
 *
 * Worker : WorkerSkill = 1 : N
 * 동일 ServiceType 중복 불가 (Worker에서 검증)
 */
@Entity
@Table(name = "worker_skills",
       uniqueConstraints = @UniqueConstraint(columnNames = {"worker_id", "service_type"}))
public class WorkerSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "worker_id", nullable = false)
    private Worker worker;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ServiceType serviceType;

    // 경력 (개월 수)
    private int experienceMonths;

    // 숙련도 레벨 (경력 기반 자동 산출)
    @Enumerated(EnumType.STRING)
    private SkillLevel skillLevel;

    protected WorkerSkill() {}

    public static WorkerSkill of(Worker worker, ServiceType serviceType, int experienceMonths) {
        WorkerSkill skill = new WorkerSkill();
        skill.worker = worker;
        skill.serviceType = serviceType;
        skill.experienceMonths = experienceMonths;
        skill.skillLevel = SkillLevel.from(experienceMonths);
        return skill;
    }

    public enum SkillLevel {
        BEGINNER("초급", 0, 5),
        INTERMEDIATE("중급", 6, 23),
        ADVANCED("고급", 24, 59),
        EXPERT("전문가", 60, Integer.MAX_VALUE);

        private final String displayName;
        private final int minMonths;
        private final int maxMonths;

        SkillLevel(String displayName, int minMonths, int maxMonths) {
            this.displayName = displayName;
            this.minMonths = minMonths;
            this.maxMonths = maxMonths;
        }

        public static SkillLevel from(int months) {
            for (SkillLevel level : values()) {
                if (months >= level.minMonths && months <= level.maxMonths) return level;
            }
            return BEGINNER;
        }

        public String getDisplayName() { return displayName; }
    }

    public ServiceType getServiceType() { return serviceType; }
    public int getExperienceMonths() { return experienceMonths; }
    public SkillLevel getSkillLevel() { return skillLevel; }
}
