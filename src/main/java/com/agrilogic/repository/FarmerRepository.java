package com.agrilogic.repository;

import com.agrilogic.model.Farmer;
import com.agrilogic.model.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface FarmerRepository extends JpaRepository<Farmer, Long> {

    List<Farmer> findByVerificationStatus(VerificationStatus status);
    
    @Query("SELECT f FROM Farmer f WHERE f.address.city = :city AND f.verificationStatus = 'VERIFIED'")
    List<Farmer> findVerifiedFarmersByCity(@Param("city") String city);
    
    @Query("SELECT f FROM Farmer f WHERE f.address.pincode = :pincode AND f.verificationStatus = 'VERIFIED'")
    List<Farmer> findVerifiedFarmersByPincode(@Param("pincode") String pincode);
    
    @Query("SELECT f FROM Farmer f WHERE f.averageRating >= :minRating AND f.verificationStatus = 'VERIFIED'")
    List<Farmer> findByMinimumRating(@Param("minRating") BigDecimal minRating);
    
    @Query("SELECT f FROM Farmer f WHERE f.farmSizeAcres >= :minSize AND f.farmSizeAcres <= :maxSize")
    List<Farmer> findByFarmSizeRange(@Param("minSize") BigDecimal minSize, @Param("maxSize") BigDecimal maxSize);
    
    @Query("SELECT COUNT(f) FROM Farmer f WHERE f.verificationStatus = 'VERIFIED' AND f.address.city = :city")
    long countVerifiedFarmersByCity(@Param("city") String city);
}