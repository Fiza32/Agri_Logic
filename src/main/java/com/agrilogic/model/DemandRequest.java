package com.agrilogic.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "demand_requests")
@EntityListeners(AuditingEntityListener.class)
public class DemandRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id", nullable = false)
    private Buyer buyer;

    @NotNull(message = "Product category is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "product_category", nullable = false)
    private ProductCategory productCategory;

    @NotBlank(message = "Product name is required")
    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(name = "variety")
    private String variety;

    @NotNull(message = "Required quantity is required")
    @Positive(message = "Required quantity must be positive")
    @Column(name = "required_quantity", nullable = false, precision = 10, scale = 3)
    private BigDecimal requiredQuantity;

    @NotNull(message = "Unit is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "unit", nullable = false)
    private Unit unit;

    @Column(name = "max_price_per_unit", precision = 10, scale = 2)
    private BigDecimal maxPricePerUnit;

    @Column(name = "preferred_quality_grade")
    @Enumerated(EnumType.STRING)
    private QualityGrade preferredQualityGrade;

    @Column(name = "organic_preferred")
    private Boolean organicPreferred = false;

    @NotNull(message = "Required by date is required")
    @Column(name = "required_by_date", nullable = false)
    private LocalDate requiredByDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "urgency_level")
    private UrgencyLevel urgencyLevel = UrgencyLevel.NORMAL;

    @Column(name = "delivery_location")
    private String deliveryLocation;

    @Column(name = "special_requirements", length = 1000)
    private String specialRequirements;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private DemandRequestStatus status = DemandRequestStatus.OPEN;

    @Column(name = "matched_orders_count")
    private Integer matchedOrdersCount = 0;

    @Column(name = "fulfilled_quantity", precision = 10, scale = 3)
    private BigDecimal fulfilledQuantity = BigDecimal.ZERO;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    // Constructors
    public DemandRequest() {}

    public DemandRequest(Buyer buyer, ProductCategory productCategory, String productName,
                        BigDecimal requiredQuantity, Unit unit, LocalDate requiredByDate) {
        this.buyer = buyer;
        this.productCategory = productCategory;
        this.productName = productName;
        this.requiredQuantity = requiredQuantity;
        this.unit = unit;
        this.requiredByDate = requiredByDate;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Buyer getBuyer() {
        return buyer;
    }

    public void setBuyer(Buyer buyer) {
        this.buyer = buyer;
    }

    public ProductCategory getProductCategory() {
        return productCategory;
    }

    public void setProductCategory(ProductCategory productCategory) {
        this.productCategory = productCategory;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getVariety() {
        return variety;
    }

    public void setVariety(String variety) {
        this.variety = variety;
    }

    public BigDecimal getRequiredQuantity() {
        return requiredQuantity;
    }

    public void setRequiredQuantity(BigDecimal requiredQuantity) {
        this.requiredQuantity = requiredQuantity;
    }

    public Unit getUnit() {
        return unit;
    }

    public void setUnit(Unit unit) {
        this.unit = unit;
    }

    public BigDecimal getMaxPricePerUnit() {
        return maxPricePerUnit;
    }

    public void setMaxPricePerUnit(BigDecimal maxPricePerUnit) {
        this.maxPricePerUnit = maxPricePerUnit;
    }

    public QualityGrade getPreferredQualityGrade() {
        return preferredQualityGrade;
    }

    public void setPreferredQualityGrade(QualityGrade preferredQualityGrade) {
        this.preferredQualityGrade = preferredQualityGrade;
    }

    public Boolean getOrganicPreferred() {
        return organicPreferred;
    }

    public void setOrganicPreferred(Boolean organicPreferred) {
        this.organicPreferred = organicPreferred;
    }

    public LocalDate getRequiredByDate() {
        return requiredByDate;
    }

    public void setRequiredByDate(LocalDate requiredByDate) {
        this.requiredByDate = requiredByDate;
    }

    public UrgencyLevel getUrgencyLevel() {
        return urgencyLevel;
    }

    public void setUrgencyLevel(UrgencyLevel urgencyLevel) {
        this.urgencyLevel = urgencyLevel;
    }

    public String getDeliveryLocation() {
        return deliveryLocation;
    }

    public void setDeliveryLocation(String deliveryLocation) {
        this.deliveryLocation = deliveryLocation;
    }

    public String getSpecialRequirements() {
        return specialRequirements;
    }

    public void setSpecialRequirements(String specialRequirements) {
        this.specialRequirements = specialRequirements;
    }

    public DemandRequestStatus getStatus() {
        return status;
    }

    public void setStatus(DemandRequestStatus status) {
        this.status = status;
    }

    public Integer getMatchedOrdersCount() {
        return matchedOrdersCount;
    }

    public void setMatchedOrdersCount(Integer matchedOrdersCount) {
        this.matchedOrdersCount = matchedOrdersCount;
    }

    public BigDecimal getFulfilledQuantity() {
        return fulfilledQuantity;
    }

    public void setFulfilledQuantity(BigDecimal fulfilledQuantity) {
        this.fulfilledQuantity = fulfilledQuantity;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    // Utility methods
    public boolean isActive() {
        return status == DemandRequestStatus.OPEN && 
               (expiresAt == null || expiresAt.isAfter(LocalDateTime.now()));
    }

    public boolean isFullyFulfilled() {
        return fulfilledQuantity != null && 
               fulfilledQuantity.compareTo(requiredQuantity) >= 0;
    }

    public BigDecimal getRemainingQuantity() {
        if (fulfilledQuantity == null) {
            return requiredQuantity;
        }
        return requiredQuantity.subtract(fulfilledQuantity);
    }

    public void addFulfilledQuantity(BigDecimal quantity) {
        if (fulfilledQuantity == null) {
            fulfilledQuantity = BigDecimal.ZERO;
        }
        fulfilledQuantity = fulfilledQuantity.add(quantity);
        
        if (isFullyFulfilled()) {
            status = DemandRequestStatus.FULFILLED;
        } else if (fulfilledQuantity.compareTo(BigDecimal.ZERO) > 0) {
            status = DemandRequestStatus.PARTIALLY_FULFILLED;
        }
    }
}