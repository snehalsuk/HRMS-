package com.hrms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "appraisals", uniqueConstraints = @UniqueConstraint(name = "uq_cycle_employee", columnNames = {"cycle_id", "employee_id"}))
public class Appraisal extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cycle_id", nullable = false)
    private AppraisalCycle cycle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "self_assessment", columnDefinition = "TEXT")
    private String selfAssessment;

    @Column(name = "self_assessment_submitted_at")
    private Instant selfAssessmentSubmittedAt;

    @Column(name = "manager_review", columnDefinition = "TEXT")
    private String managerReview;

    @Column(name = "manager_score", precision = 4, scale = 2)
    private BigDecimal managerScore;

    @Column(name = "manager_reviewed_at")
    private Instant managerReviewedAt;

    @Column(name = "hr_calibration_comments", columnDefinition = "TEXT")
    private String hrCalibrationComments;

    @Column(name = "hr_score", precision = 4, scale = 2)
    private BigDecimal hrScore;

    @Column(name = "hr_calibrated_at")
    private Instant hrCalibratedAt;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private AppraisalStatus status = AppraisalStatus.SELF_ASSESSMENT;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AppraisalCycle getCycle() {
        return cycle;
    }

    public void setCycle(AppraisalCycle cycle) {
        this.cycle = cycle;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public String getSelfAssessment() {
        return selfAssessment;
    }

    public void setSelfAssessment(String selfAssessment) {
        this.selfAssessment = selfAssessment;
    }

    public Instant getSelfAssessmentSubmittedAt() {
        return selfAssessmentSubmittedAt;
    }

    public void setSelfAssessmentSubmittedAt(Instant selfAssessmentSubmittedAt) {
        this.selfAssessmentSubmittedAt = selfAssessmentSubmittedAt;
    }

    public String getManagerReview() {
        return managerReview;
    }

    public void setManagerReview(String managerReview) {
        this.managerReview = managerReview;
    }

    public BigDecimal getManagerScore() {
        return managerScore;
    }

    public void setManagerScore(BigDecimal managerScore) {
        this.managerScore = managerScore;
    }

    public Instant getManagerReviewedAt() {
        return managerReviewedAt;
    }

    public void setManagerReviewedAt(Instant managerReviewedAt) {
        this.managerReviewedAt = managerReviewedAt;
    }

    public String getHrCalibrationComments() {
        return hrCalibrationComments;
    }

    public void setHrCalibrationComments(String hrCalibrationComments) {
        this.hrCalibrationComments = hrCalibrationComments;
    }

    public BigDecimal getHrScore() {
        return hrScore;
    }

    public void setHrScore(BigDecimal hrScore) {
        this.hrScore = hrScore;
    }

    public Instant getHrCalibratedAt() {
        return hrCalibratedAt;
    }

    public void setHrCalibratedAt(Instant hrCalibratedAt) {
        this.hrCalibratedAt = hrCalibratedAt;
    }

    public AppraisalStatus getStatus() {
        return status;
    }

    public void setStatus(AppraisalStatus status) {
        this.status = status;
    }
}
