package com.agrilogic.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products")
@EntityListeners(AuditingEntityListener.class)
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Product name is required")
    @Size(min = 2, max = 100, message = "Product name must be between 2 and 100 characters")
    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", length = 1000)
    private String description;

    @NotNull(message = "Category is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private ProductCategory category;

    @NotNull(message = "Variety is required")
    @Column(name = "variety", nullable = false)
    private String variety;

    @NotNull(message = "Available quantity is required")
    @PositiveOrZero(message = "Available quantity must be zero or positive")
    @Column(name = "available_quantity", nullable = false, precision = 10, scale = 3)
    private BigDecimal availableQuantity;

    @NotNull(message = "Unit is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "unit", nullable = false)
    private Unit unit;

    @NotNull(message = "Price per unit is required")
    @Positive(message = "Price per unit must be positive")
    @Column(name = "price_per_unit", nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerUnit;

    @Column(name = "minimum_order_quantity", precision = 10, scale = 3)
    private BigDecimal minimumOrderQuantity;

    @Column(name = "maximum_order_quantity", precision = 10, scale = 3)
    private BigDecimal maximumOrderQuantity;

    @NotNull(message = "Harvest date is required")
    @Column(name = "harvest_date", nullable = false)
    private LocalDate harvestDate;

    @NotNull(message = "Expiry date is required")
    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "quality_grade")
    private QualityGrade qualityGrade;

    @Column(name = "organic_certified")
    private Boolean organicCertified = false;

    @Column(name = "pesticide_free")
    private Boolean pesticideFree = false;

    @Column(name = "storage_conditions")
    private String storageConditions;

    @Enumerated(EnumType.STRING)
    @Column(name = "availability_status", nullable = false)
    private AvailabilityStatus availabilityStatus = AvailabilityStatus.AVAILABLE;

    // AI Quality Assessment
    @Column(name = "ai_quality_score", precision = 5, scale = 2)
    private BigDecimal aiQualityScore;

    @Column(name = "ai_quality_assessment", length = 1000)
    private String aiQualityAssessment;

    // Images
    @ElementCollection
    @CollectionTable(name = "product_images", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "image_url")
    private List<String> imageUrls = new ArrayList<>();

    // Location and logistics
    @Column(name = "pickup_location")
    private String pickupLocation;

    @Column(name = "can_deliver")
    private Boolean canDeliver = true;

    @Column(name = "delivery_radius_km")
    private Integer deliveryRadiusKm;

    // Relationships
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farmer_id", nullable = false)
    private Farmer farmer;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OrderItem> orderItems = new ArrayList<>();

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructors
    public Product() {}

    public Product(String name, ProductCategory category, String variety, 
                   BigDecimal availableQuantity, Unit unit, BigDecimal pricePerUnit,
                   LocalDate harvestDate, LocalDate expiryDate, Farmer farmer) {
        this.name = name;
        this.category = category;
        this.variety = variety;
        this.availableQuantity = availableQuantity;
        this.unit = unit;
        this.pricePerUnit = pricePerUnit;
        this.harvestDate = harvestDate;
        this.expiryDate = expiryDate;
        this.farmer = farmer;
    }

    // Getters and Setters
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ProductCategory getCategory() {
        return category;
    }

    public void setCategory(ProductCategory category) {
        this.category = category;
    }

    public String getVariety() {
        return variety;
    }

    public void setVariety(String variety) {
        this.variety = variety;
    }

    public BigDecimal getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(BigDecimal availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public Unit getUnit() {
        return unit;
    }

    public void setUnit(Unit unit) {
        this.unit = unit;
    }

    public BigDecimal getPricePerUnit() {
        return pricePerUnit;
    }

    public void setPricePerUnit(BigDecimal pricePerUnit) {
        this.pricePerUnit = pricePerUnit;
    }

    public BigDecimal getMinimumOrderQuantity() {
        return minimumOrderQuantity;
    }

    public void setMinimumOrderQuantity(BigDecimal minimumOrderQuantity) {
        this.minimumOrderQuantity = minimumOrderQuantity;
    }

    public BigDecimal getMaximumOrderQuantity() {
        return maximumOrderQuantity;
    }

    public void setMaximumOrderQuantity(BigDecimal maximumOrderQuantity) {
        this.maximumOrderQuantity = maximumOrderQuantity;
    }

    public LocalDate getHarvestDate() {
        return harvestDate;
    }

    public void setHarvestDate(LocalDate harvestDate) {
        this.harvestDate = harvestDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public QualityGrade getQualityGrade() {
        return qualityGrade;
    }

    public void setQualityGrade(QualityGrade qualityGrade) {
        this.qualityGrade = qualityGrade;
    }

    public Boolean getOrganicCertified() {
        return organicCertified;
    }

    public void setOrganicCertified(Boolean organicCertified) {
        this.organicCertified = organicCertified;
    }

    public Boolean getPesticideFree() {
        return pesticideFree;
    }

    public void setPesticideFree(Boolean pesticideFree) {
        this.pesticideFree = pesticideFree;
    }

    public String getStorageConditions() {
        return storageConditions;
    }

    public void setStorageConditions(String storageConditions) {
        this.storageConditions = storageConditions;
    }

    public AvailabilityStatus getAvailabilityStatus() {
        return availabilityStatus;
    }

    public void setAvailabilityStatus(AvailabilityStatus availabilityStatus) {
        this.availabilityStatus = availabilityStatus;
    }

    public BigDecimal getAiQualityScore() {
        return aiQualityScore;
    }

    public void setAiQualityScore(BigDecimal aiQualityScore) {
        this.aiQualityScore = aiQualityScore;
    }

    public String getAiQualityAssessment() {
        return aiQualityAssessment;
    }

    public void setAiQualityAssessment(String aiQualityAssessment) {
        this.aiQualityAssessment = aiQualityAssessment;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public void setPickupLocation(String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public Boolean getCanDeliver() {
        return canDeliver;
    }

    public void setCanDeliver(Boolean canDeliver) {
        this.canDeliver = canDeliver;
    }

    public Integer getDeliveryRadiusKm() {
        return deliveryRadiusKm;
    }

    public void setDeliveryRadiusKm(Integer deliveryRadiusKm) {
        this.deliveryRadiusKm = deliveryRadiusKm;
    }

    public Farmer getFarmer() {
        return farmer;
    }

    public void setFarmer(Farmer farmer) {
        this.farmer = farmer;
    }

    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems = orderItems;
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

    // Utility methods
    public boolean isAvailable() {
        return availabilityStatus == AvailabilityStatus.AVAILABLE && 
               availableQuantity.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isExpired() {
        return expiryDate.isBefore(LocalDate.now());
    }

    public boolean isExpiringSoon(int days) {
        return expiryDate.isBefore(LocalDate.now().plusDays(days));
    }

    public BigDecimal getTotalValue() {
        return availableQuantity.multiply(pricePerUnit);
    }

    public boolean canFulfillOrder(BigDecimal requestedQuantity) {
        if (!isAvailable()) {
            return false;
        }
        
        if (minimumOrderQuantity != null && requestedQuantity.compareTo(minimumOrderQuantity) < 0) {
            return false;
        }
        
        if (maximumOrderQuantity != null && requestedQuantity.compareTo(maximumOrderQuantity) > 0) {
            return false;
        }
        
        return availableQuantity.compareTo(requestedQuantity) >= 0;
    }
}