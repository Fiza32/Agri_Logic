package com.agrilogic.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "buyers")
@PrimaryKeyJoinColumn(name = "user_id")
public class Buyer extends User {

    @NotBlank(message = "Business name is required")
    @Size(min = 2, max = 100, message = "Business name must be between 2 and 100 characters")
    @Column(name = "business_name", nullable = false)
    private String businessName;

    @Enumerated(EnumType.STRING)
    @Column(name = "business_type")
    private BusinessType businessType;

    @Column(name = "gst_number")
    private String gstNumber;

    @Column(name = "business_license_number")
    private String businessLicenseNumber;

    @Column(name = "is_business_verified")
    private Boolean isBusinessVerified = false;

    @Column(name = "business_description", length = 1000)
    private String businessDescription;

    @Column(name = "website_url")
    private String websiteUrl;

    @Column(name = "business_hours")
    private String businessHours;

    @Column(name = "average_monthly_orders")
    private Integer averageMonthlyOrders;

    @Column(name = "preferred_delivery_time")
    private String preferredDeliveryTime;

    // Payment preferences
    @Column(name = "payment_terms")
    private String paymentTerms;

    @Column(name = "credit_limit", precision = 15, scale = 2)
    private BigDecimal creditLimit;

    @Column(name = "current_credit_used", precision = 15, scale = 2)
    private BigDecimal currentCreditUsed = BigDecimal.ZERO;

    // Rating and order history
    @Column(name = "average_rating", precision = 3, scale = 2)
    private BigDecimal averageRating;

    @Column(name = "total_ratings")
    private Integer totalRatings = 0;

    @Column(name = "total_orders_placed")
    private Integer totalOrdersPlaced = 0;

    @Column(name = "total_amount_spent", precision = 15, scale = 2)
    private BigDecimal totalAmountSpent = BigDecimal.ZERO;

    // Relationships
    @OneToMany(mappedBy = "buyer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Order> orders = new ArrayList<>();

    @OneToMany(mappedBy = "buyer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<DemandRequest> demandRequests = new ArrayList<>();

    // Constructors
    public Buyer() {
        super();
        setUserType(UserType.BUYER);
    }

    public Buyer(String firstName, String lastName, String email, String phoneNumber, 
                 String password, String businessName, BusinessType businessType) {
        super(firstName, lastName, email, phoneNumber, password, UserType.BUYER);
        this.businessName = businessName;
        this.businessType = businessType;
    }

    // Getters and Setters
    public String getBusinessName() {
        return businessName;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    public BusinessType getBusinessType() {
        return businessType;
    }

    public void setBusinessType(BusinessType businessType) {
        this.businessType = businessType;
    }

    public String getGstNumber() {
        return gstNumber;
    }

    public void setGstNumber(String gstNumber) {
        this.gstNumber = gstNumber;
    }

    public String getBusinessLicenseNumber() {
        return businessLicenseNumber;
    }

    public void setBusinessLicenseNumber(String businessLicenseNumber) {
        this.businessLicenseNumber = businessLicenseNumber;
    }

    public Boolean getIsBusinessVerified() {
        return isBusinessVerified;
    }

    public void setIsBusinessVerified(Boolean businessVerified) {
        isBusinessVerified = businessVerified;
    }

    public String getBusinessDescription() {
        return businessDescription;
    }

    public void setBusinessDescription(String businessDescription) {
        this.businessDescription = businessDescription;
    }

    public String getWebsiteUrl() {
        return websiteUrl;
    }

    public void setWebsiteUrl(String websiteUrl) {
        this.websiteUrl = websiteUrl;
    }

    public String getBusinessHours() {
        return businessHours;
    }

    public void setBusinessHours(String businessHours) {
        this.businessHours = businessHours;
    }

    public Integer getAverageMonthlyOrders() {
        return averageMonthlyOrders;
    }

    public void setAverageMonthlyOrders(Integer averageMonthlyOrders) {
        this.averageMonthlyOrders = averageMonthlyOrders;
    }

    public String getPreferredDeliveryTime() {
        return preferredDeliveryTime;
    }

    public void setPreferredDeliveryTime(String preferredDeliveryTime) {
        this.preferredDeliveryTime = preferredDeliveryTime;
    }

    public String getPaymentTerms() {
        return paymentTerms;
    }

    public void setPaymentTerms(String paymentTerms) {
        this.paymentTerms = paymentTerms;
    }

    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    public void setCreditLimit(BigDecimal creditLimit) {
        this.creditLimit = creditLimit;
    }

    public BigDecimal getCurrentCreditUsed() {
        return currentCreditUsed;
    }

    public void setCurrentCreditUsed(BigDecimal currentCreditUsed) {
        this.currentCreditUsed = currentCreditUsed;
    }

    public BigDecimal getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(BigDecimal averageRating) {
        this.averageRating = averageRating;
    }

    public Integer getTotalRatings() {
        return totalRatings;
    }

    public void setTotalRatings(Integer totalRatings) {
        this.totalRatings = totalRatings;
    }

    public Integer getTotalOrdersPlaced() {
        return totalOrdersPlaced;
    }

    public void setTotalOrdersPlaced(Integer totalOrdersPlaced) {
        this.totalOrdersPlaced = totalOrdersPlaced;
    }

    public BigDecimal getTotalAmountSpent() {
        return totalAmountSpent;
    }

    public void setTotalAmountSpent(BigDecimal totalAmountSpent) {
        this.totalAmountSpent = totalAmountSpent;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders;
    }

    public List<DemandRequest> getDemandRequests() {
        return demandRequests;
    }

    public void setDemandRequests(List<DemandRequest> demandRequests) {
        this.demandRequests = demandRequests;
    }

    // Utility methods
    public boolean isFullyVerified() {
        return isVerified() && Boolean.TRUE.equals(isBusinessVerified);
    }

    public BigDecimal getAvailableCredit() {
        if (creditLimit == null) {
            return BigDecimal.ZERO;
        }
        return creditLimit.subtract(currentCreditUsed != null ? currentCreditUsed : BigDecimal.ZERO);
    }

    public boolean canPlaceOrder(BigDecimal orderAmount) {
        return getAvailableCredit().compareTo(orderAmount) >= 0;
    }
}