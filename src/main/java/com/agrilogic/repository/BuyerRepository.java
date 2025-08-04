package com.agrilogic.repository;

import com.agrilogic.model.Buyer;
import com.agrilogic.model.BusinessType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface BuyerRepository extends JpaRepository<Buyer, Long> {

    List<Buyer> findByBusinessType(BusinessType businessType);
    
    @Query("SELECT b FROM Buyer b WHERE b.address.city = :city AND b.isBusinessVerified = true")
    List<Buyer> findVerifiedBuyersByCity(@Param("city") String city);
    
    @Query("SELECT b FROM Buyer b WHERE b.averageRating >= :minRating AND b.isBusinessVerified = true")
    List<Buyer> findByMinimumRating(@Param("minRating") BigDecimal minRating);
    
    @Query("SELECT b FROM Buyer b WHERE b.creditLimit >= :minCreditLimit")
    List<Buyer> findByMinimumCreditLimit(@Param("minCreditLimit") BigDecimal minCreditLimit);
    
    @Query("SELECT COUNT(b) FROM Buyer b WHERE b.isBusinessVerified = true AND b.address.city = :city")
    long countVerifiedBuyersByCity(@Param("city") String city);
    
    List<Buyer> findByGstNumber(String gstNumber);
}