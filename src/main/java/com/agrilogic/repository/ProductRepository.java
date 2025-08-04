package com.agrilogic.repository;

import com.agrilogic.model.Product;
import com.agrilogic.model.ProductCategory;
import com.agrilogic.model.AvailabilityStatus;
import com.agrilogic.model.QualityGrade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategory(ProductCategory category);
    
    List<Product> findByAvailabilityStatus(AvailabilityStatus status);
    
    @Query("SELECT p FROM Product p WHERE p.farmer.id = :farmerId")
    List<Product> findByFarmerId(@Param("farmerId") Long farmerId);
    
    @Query("SELECT p FROM Product p WHERE p.category = :category AND p.availabilityStatus = 'AVAILABLE' AND p.farmer.address.city = :city")
    List<Product> findAvailableProductsByCategoryAndCity(@Param("category") ProductCategory category, @Param("city") String city);
    
    @Query("SELECT p FROM Product p WHERE p.category = :category AND p.availabilityStatus = 'AVAILABLE' AND p.farmer.address.pincode = :pincode")
    List<Product> findAvailableProductsByCategoryAndPincode(@Param("category") ProductCategory category, @Param("pincode") String pincode);
    
    @Query("SELECT p FROM Product p WHERE p.pricePerUnit >= :minPrice AND p.pricePerUnit <= :maxPrice AND p.availabilityStatus = 'AVAILABLE'")
    List<Product> findByPriceRange(@Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice);
    
    @Query("SELECT p FROM Product p WHERE p.organicCertified = true AND p.availabilityStatus = 'AVAILABLE'")
    List<Product> findOrganicProducts();
    
    @Query("SELECT p FROM Product p WHERE p.expiryDate <= :date")
    List<Product> findProductsExpiringBefore(@Param("date") LocalDate date);
    
    @Query("SELECT p FROM Product p WHERE p.expiryDate >= :startDate AND p.expiryDate <= :endDate")
    List<Product> findProductsExpiringBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT p FROM Product p WHERE p.qualityGrade = :grade AND p.availabilityStatus = 'AVAILABLE'")
    List<Product> findByQualityGrade(@Param("grade") QualityGrade grade);
    
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR LOWER(p.variety) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Product> searchProducts(@Param("searchTerm") String searchTerm);
    
    @Query("SELECT p FROM Product p WHERE p.category = :category AND p.availabilityStatus = 'AVAILABLE' AND p.availableQuantity >= :minQuantity")
    List<Product> findByCategoryAndMinimumQuantity(@Param("category") ProductCategory category, @Param("minQuantity") BigDecimal minQuantity);
}