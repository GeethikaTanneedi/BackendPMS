package com.pms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "tenants")
public class Tenant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String phone;

    @NotBlank
    private String unit;

    @NotNull
    @Column(name = "lease_start")
    private LocalDate leaseStart;

    @NotNull
    @Column(name = "lease_end")
    private LocalDate leaseEnd;

    @NotNull
    @Positive
    @Column(precision = 10, scale = 2)
    private BigDecimal rent;

    @Enumerated(EnumType.STRING)
    private TenantStatus status = TenantStatus.ACTIVE;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id")
    private Property property;

    @OneToMany(mappedBy = "tenant", cascade = CascadeType.ALL)
    private List<Lease> leases;

    @OneToMany(mappedBy = "tenant", cascade = CascadeType.ALL)
    private List<Payment> payments;

    // Constructors
    public Tenant() {}

    public Tenant(String name, String email, String phone, String unit, 
                  LocalDate leaseStart, LocalDate leaseEnd, BigDecimal rent, Property property) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.unit = unit;
        this.leaseStart = leaseStart;
        this.leaseEnd = leaseEnd;
        this.rent = rent;
        this.property = property;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public LocalDate getLeaseStart() { return leaseStart; }
    public void setLeaseStart(LocalDate leaseStart) { this.leaseStart = leaseStart; }

    public LocalDate getLeaseEnd() { return leaseEnd; }
    public void setLeaseEnd(LocalDate leaseEnd) { this.leaseEnd = leaseEnd; }

    public BigDecimal getRent() { return rent; }
    public void setRent(BigDecimal rent) { this.rent = rent; }

    public TenantStatus getStatus() { return status; }
    public void setStatus(TenantStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Property getProperty() { return property; }
    public void setProperty(Property property) { this.property = property; }

    public List<Lease> getLeases() { return leases; }
    public void setLeases(List<Lease> leases) { this.leases = leases; }

    public List<Payment> getPayments() { return payments; }
    public void setPayments(List<Payment> payments) { this.payments = payments; }

    public enum TenantStatus {
        ACTIVE, PENDING, INACTIVE
    }
}