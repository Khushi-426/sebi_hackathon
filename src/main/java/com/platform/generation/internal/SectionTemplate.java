package com.platform.generation.internal;

import com.platform.generation.api.SectionTemplateDto;
import com.platform.shared.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "section_template")
public class SectionTemplate extends BaseEntity {

    @Column(name = "section_code", nullable = false, unique = true, length = 64)
    private String sectionCode;

    @Column(name = "section_class", nullable = false, length = 16)
    private String sectionClass;

    @Column(name = "template_name", nullable = false, length = 128)
    private String templateName;

    @Column(name = "template_content", nullable = false, columnDefinition = "text")
    private String templateContent;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    protected SectionTemplate() {
        // JPA
    }

    public SectionTemplate(String sectionCode, String sectionClass, String templateName, String templateContent) {
        this.sectionCode = sectionCode;
        this.sectionClass = sectionClass;
        this.templateName = templateName;
        this.templateContent = templateContent;
        this.active = true;
    }

    public SectionTemplateDto toDto() {
        return new SectionTemplateDto(
                getId(),
                sectionCode,
                sectionClass,
                templateName,
                templateContent,
                active,
                getCreatedAt(),
                getUpdatedAt()
        );
    }

    public void updateContent(String templateName, String templateContent, boolean active) {
        this.templateName = templateName;
        this.templateContent = templateContent;
        this.active = active;
    }

    public String getSectionCode() {
        return sectionCode;
    }

    public String getSectionClass() {
        return sectionClass;
    }

    public String getTemplateName() {
        return templateName;
    }

    public String getTemplateContent() {
        return templateContent;
    }

    public boolean isActive() {
        return active;
    }
}
