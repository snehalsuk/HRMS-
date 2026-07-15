package com.hrms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;

@Entity
@Table(name = "leave_types")
public class LeaveType extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "accrual_type", nullable = false, length = 20)
    private AccrualType accrualType = AccrualType.ANNUAL;

    @Column(name = "accrual_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal accrualRate = BigDecimal.ZERO;

    @Column(name = "annual_cap", nullable = false, precision = 5, scale = 2)
    private BigDecimal annualCap;

    @Column(name = "carry_forward_cap", nullable = false, precision = 5, scale = 2)
    private BigDecimal carryForwardCap = BigDecimal.ZERO;

    @Column(name = "encashment_allowed", nullable = false)
    private boolean encashmentAllowed = false;

    @Column(name = "requires_document", nullable = false)
    private boolean requiresDocument = false;

    @Column(nullable = false)
    private boolean active = true;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public AccrualType getAccrualType() {
        return accrualType;
    }

    public void setAccrualType(AccrualType accrualType) {
        this.accrualType = accrualType;
    }

    public BigDecimal getAccrualRate() {
        return accrualRate;
    }

    public void setAccrualRate(BigDecimal accrualRate) {
        this.accrualRate = accrualRate;
    }

    public BigDecimal getAnnualCap() {
        return annualCap;
    }

    public void setAnnualCap(BigDecimal annualCap) {
        this.annualCap = annualCap;
    }

    public BigDecimal getCarryForwardCap() {
        return carryForwardCap;
    }

    public void setCarryForwardCap(BigDecimal carryForwardCap) {
        this.carryForwardCap = carryForwardCap;
    }

    public boolean isEncashmentAllowed() {
        return encashmentAllowed;
    }

    public void setEncashmentAllowed(boolean encashmentAllowed) {
        this.encashmentAllowed = encashmentAllowed;
    }

    public boolean isRequiresDocument() {
        return requiresDocument;
    }

    public void setRequiresDocument(boolean requiresDocument) {
        this.requiresDocument = requiresDocument;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
