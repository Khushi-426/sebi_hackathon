package com.platform.consistency.internal;

import com.platform.consistency.api.ComparisonDefinitionDto;
import com.platform.shared.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "comparison_definition")
public class ComparisonDefinition extends BaseEntity {

    @Column(name = "check_code", nullable = false, unique = true, length = 64)
    private String checkCode;

    @Column(name = "check_name", nullable = false, length = 128)
    private String checkName;

    @Column(name = "source_a_type", nullable = false, length = 64)
    private String sourceAType;

    @Column(name = "source_b_type", nullable = false, length = 64)
    private String sourceBType;

    @Column(name = "tolerance_type", nullable = false, length = 32)
    private String toleranceType;

    @Column(name = "tolerance_value", precision = 10, scale = 4)
    private BigDecimal toleranceValue;

    @Column(name = "severity", nullable = false, length = 32)
    private String severity;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    protected ComparisonDefinition() {
        // JPA
    }

    public ComparisonDefinition(String checkCode, String checkName, String sourceAType, String sourceBType,
                                String toleranceType, BigDecimal toleranceValue, String severity) {
        this.checkCode = checkCode;
        this.checkName = checkName;
        this.sourceAType = sourceAType;
        this.sourceBType = sourceBType;
        this.toleranceType = toleranceType;
        this.toleranceValue = toleranceValue;
        this.severity = severity;
        this.active = true;
    }

    public ComparisonDefinitionDto toDto() {
        return new ComparisonDefinitionDto(
                getId(),
                checkCode,
                checkName,
                sourceAType,
                sourceBType,
                toleranceType,
                toleranceValue,
                severity,
                active,
                getCreatedAt(),
                getUpdatedAt()
        );
    }

    public void update(String checkName, String sourceAType, String sourceBType, String toleranceType,
                       BigDecimal toleranceValue, String severity, boolean active) {
        this.checkName = checkName;
        this.sourceAType = sourceAType;
        this.sourceBType = sourceBType;
        this.toleranceType = toleranceType;
        this.toleranceValue = toleranceValue;
        this.severity = severity;
        this.active = active;
    }

    public String getCheckCode() {
        return checkCode;
    }

    public String getCheckName() {
        return checkName;
    }

    public String getSourceAType() {
        return sourceAType;
    }

    public String getSourceBType() {
        return sourceBType;
    }

    public String getToleranceType() {
        return toleranceType;
    }

    public BigDecimal getToleranceValue() {
        return toleranceValue;
    }

    public String getSeverity() {
        return severity;
    }

    public boolean isActive() {
        return active;
    }
}
