package com.platform.capitalstructure.internal;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.capitalstructure.api.CapitalStructureEventDto;
import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "capital_structure_event")
class CapitalStructureEvent extends TenantScopedEntity {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Column(name = "filing_id", nullable = false)
    private UUID filingId;

    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    @Column(name = "event_type", nullable = false, length = 32)
    private String eventType;

    @Column(name = "instrument", nullable = false, length = 32)
    private String instrument;

    @Column(name = "quantity", nullable = false)
    private long quantity;

    @Column(name = "face_value", nullable = false, precision = 10, scale = 2)
    private BigDecimal faceValue;

    @Column(name = "issue_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal issuePrice;

    @Column(name = "consideration_type", nullable = false, length = 32)
    private String considerationType;

    @Column(name = "allottee_party_id")
    private UUID allotteePartyId;

    @Column(name = "allottee_name", nullable = false, length = 256)
    private String allotteeName;

    @Column(name = "source_fact_ids", nullable = false, columnDefinition = "jsonb")
    private String sourceFactIdsJson;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected CapitalStructureEvent() {
        // JPA
    }

    CapitalStructureEvent(UUID organizationId, UUID filingId, LocalDate eventDate, String eventType,
                          String instrument, long quantity, BigDecimal faceValue, BigDecimal issuePrice,
                          String considerationType, UUID allotteePartyId, String allotteeName,
                          List<UUID> sourceFactIds) {
        setOrganizationId(organizationId);
        this.filingId = filingId;
        this.eventDate = eventDate;
        this.eventType = eventType;
        this.instrument = instrument;
        this.quantity = quantity;
        this.faceValue = faceValue;
        this.issuePrice = issuePrice;
        this.considerationType = considerationType;
        this.allotteePartyId = allotteePartyId;
        this.allotteeName = allotteeName;
        this.sourceFactIdsJson = serialize(sourceFactIds);
    }

    UUID getFilingId() {
        return filingId;
    }

    LocalDate getEventDate() {
        return eventDate;
    }

    String getEventType() {
        return eventType;
    }

    String getInstrument() {
        return instrument;
    }

    long getQuantity() {
        return quantity;
    }

    BigDecimal getFaceValue() {
        return faceValue;
    }

    BigDecimal getIssuePrice() {
        return issuePrice;
    }

    String getConsiderationType() {
        return considerationType;
    }

    UUID getAllotteePartyId() {
        return allotteePartyId;
    }

    String getAllotteeName() {
        return allotteeName;
    }

    List<UUID> getSourceFactIds() {
        return deserialize(sourceFactIdsJson);
    }

    Instant getDeletedAt() {
        return deletedAt;
    }

    void setDeletedAt(Instant deletedAt) {
        this.deletedAt = deletedAt;
    }

    private static String serialize(List<UUID> ids) {
        try {
            return MAPPER.writeValueAsString(ids != null ? ids : Collections.emptyList());
        } catch (Exception e) {
            return "[]";
        }
    }

    private static List<UUID> deserialize(String json) {
        try {
            return MAPPER.readValue(json != null ? json : "[]", new TypeReference<List<UUID>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    CapitalStructureEventDto toDto() {
        return new CapitalStructureEventDto(
                getId(),
                getOrganizationId(),
                filingId,
                eventDate,
                eventType,
                instrument,
                quantity,
                faceValue,
                issuePrice,
                considerationType,
                allotteePartyId,
                allotteeName,
                getSourceFactIds(),
                getCreatedAt()
        );
    }
}
