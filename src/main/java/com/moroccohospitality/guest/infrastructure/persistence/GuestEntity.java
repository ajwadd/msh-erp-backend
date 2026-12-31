package com.moroccohospitality.guest.infrastructure.persistence;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "guests")
public class GuestEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(length = 180)
    private String email;

    @Column(length = 50)
    private String phone;

    @Column(length = 60)
    private String nationality = "Moroccan";

    @Column(name = "passport_or_cin", length = 50)
    private String passportOrCin;

    @Column(columnDefinition = "TEXT")
    private String preferences;

    @Column(name = "marketing_consent", nullable = false)
    private boolean marketingConsent = false;

    @Column(name = "data_processing_consent", nullable = false)
    private boolean dataProcessingConsent = true;

    @Column(name = "total_stays_count", nullable = false)
    private int totalStaysCount = 0;

    @Column(name = "total_spent_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalSpentAmount = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    public GuestEntity() {
    }

    public GuestEntity(UUID tenantId, String firstName, String lastName, String email, String phone, String nationality, String passportOrCin) {
        this.tenantId = tenantId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.nationality = nationality != null ? nationality : "Moroccan";
        this.passportOrCin = passportOrCin;
        this.marketingConsent = false;
        this.dataProcessingConsent = true;
        this.totalStaysCount = 0;
        this.totalSpentAmount = BigDecimal.ZERO;
        this.createdAt = OffsetDateTime.now();
        this.updatedAt = OffsetDateTime.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    public String getPassportOrCin() { return passportOrCin; }
    public void setPassportOrCin(String passportOrCin) { this.passportOrCin = passportOrCin; }

    public String getPreferences() { return preferences; }
    public void setPreferences(String preferences) { this.preferences = preferences; }

    public boolean isMarketingConsent() { return marketingConsent; }
    public void setMarketingConsent(boolean marketingConsent) { this.marketingConsent = marketingConsent; }

    public boolean isDataProcessingConsent() { return dataProcessingConsent; }
    public void setDataProcessingConsent(boolean dataProcessingConsent) { this.dataProcessingConsent = dataProcessingConsent; }

    public int getTotalStaysCount() { return totalStaysCount; }
    public void setTotalStaysCount(int totalStaysCount) { this.totalStaysCount = totalStaysCount; }

    public BigDecimal getTotalSpentAmount() { return totalSpentAmount; }
    public void setTotalSpentAmount(BigDecimal totalSpentAmount) { this.totalSpentAmount = totalSpentAmount; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
