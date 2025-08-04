package com.agrilogic.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "farmers")
@PrimaryKeyJoinColumn(name = "user_id")
public class Farmer extends User {

    @NotBlank(message = "Farm name is required")
    @Size(min = 2, max = 100, message = "Farm name must be between 2 and 100 characters")
    @Column(name = "farm_name", nullable = false)
    private String farmName;

    @NotNull(message = "Farm size is required")
    @PositiveOrZero(message = "Farm size must be zero or positive")
    @Column(name = "farm_size_acres", nullable = false, precision = 10, scale = 2)
    private BigDecimal farmSizeAcres;

    @Enumerated(EnumType.STRING)
    @Column(name = "farming_type")
    private FarmingType farmingType;

    @Column(name = "farming_experience_years")
    private Integer farmingExperienceYears;

    @Column(name = "bank_account_number")
    private String bankAccountNumber;

    @Column(name = "bank_ifsc_code")
    private String bankIfscCode;

    @Column(name = "bank_name")
    private String bankName;

    @Column(name = "account_holder_name")
    private String accountHolderName;

    @Column(name = "government_id_type")
    private String governmentIdType;

    @Column(name = "government_id_number")
    private String governmentIdNumber;

    @Column(name = "is_government_id_verified")
    private Boolean isGovernmentIdVerified = false;

    @Column(name = "certification_details", length = 1000)
    private String certificationDetails;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status")
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    // Rating and reputation
    @Column(name = "average_rating", precision = 3, scale = 2)
    private BigDecimal averageRating;

    @Column(name = "total_ratings")
    private Integer totalRatings = 0;

    @Column(name = "total_orders_completed")
    private Integer totalOrdersCompleted = 0;

    @Column(name = "total_revenue", precision = 15, scale = 2)
    private BigDecimal totalRevenue = BigDecimal.ZERO;

    // Relationships
    @OneToMany(mappedBy = "farmer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Product> products = new ArrayList<>();

    @OneToMany(mappedBy = "farmer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Order> orders = new ArrayList<>();

    // Constructors
    public Farmer() {
        super();
        setUserType(UserType.FARMER);
    }

    public Farmer(String firstName, String lastName, String email, String phoneNumber, 
                  String password, String farmName, BigDecimal farmSizeAcres) {
        super(firstName, lastName, email, phoneNumber, password, UserType.FARMER);
        this.farmName = farmName;
        this.farmSizeAcres = farmSizeAcres;
    }

    // Getters and Setters
    public String getFarmName() {
        return farmName;
    }

    public void setFarmName(String farmName) {
        this.farmName = farmName;
    }

    public BigDecimal getFarmSizeAcres() {
        return farmSizeAcres;
    }

    public void setFarmSizeAcres(BigDecimal farmSizeAcres) {
        this.farmSizeAcres = farmSizeAcres;
    }

    public FarmingType getFarmingType() {
        return farmingType;
    }

    public void setFarmingType(FarmingType farmingType) {
        this.farmingType = farmingType;
    }

    public Integer getFarmingExperienceYears() {
        return farmingExperienceYears;
    }

    public void setFarmingExperienceYears(Integer farmingExperienceYears) {
        this.farmingExperienceYears = farmingExperienceYears;
    }

    public String getBankAccountNumber() {
        return bankAccountNumber;
    }

    public void setBankAccountNumber(String bankAccountNumber) {
        this.bankAccountNumber = bankAccountNumber;
    }

    public String getBankIfscCode() {
        return bankIfscCode;
    }

    public void setBankIfscCode(String bankIfscCode) {
        this.bankIfscCode = bankIfscCode;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public void setAccountHolderName(String accountHolderName) {
        this.accountHolderName = accountHolderName;
    }

    public String getGovernmentIdType() {
        return governmentIdType;
    }

    public void setGovernmentIdType(String governmentIdType) {
        this.governmentIdType = governmentIdType;
    }

    public String getGovernmentIdNumber() {
        return governmentIdNumber;
    }

    public void setGovernmentIdNumber(String governmentIdNumber) {
        this.governmentIdNumber = governmentIdNumber;
    }

    public Boolean getIsGovernmentIdVerified() {
        return isGovernmentIdVerified;
    }

    public void setIsGovernmentIdVerified(Boolean governmentIdVerified) {
        isGovernmentIdVerified = governmentIdVerified;
    }

    public String getCertificationDetails() {
        return certificationDetails;
    }

    public void setCertificationDetails(String certificationDetails) {
        this.certificationDetails = certificationDetails;
    }

    public VerificationStatus getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(VerificationStatus verificationStatus) {
        this.verificationStatus = verificationStatus;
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

    public Integer getTotalOrdersCompleted() {
        return totalOrdersCompleted;
    }

    public void setTotalOrdersCompleted(Integer totalOrdersCompleted) {
        this.totalOrdersCompleted = totalOrdersCompleted;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public List<Product> getProducts() {
        return products;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders;
    }

    // Utility methods
    public boolean isFullyVerified() {
        return isVerified() && 
               Boolean.TRUE.equals(isGovernmentIdVerified) && 
               verificationStatus == VerificationStatus.VERIFIED;
    }

    public boolean hasBankDetails() {
        return bankAccountNumber != null && bankIfscCode != null && 
               bankName != null && accountHolderName != null;
    }
}