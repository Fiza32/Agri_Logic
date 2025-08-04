package com.agrilogic.repository;

import com.agrilogic.model.DemandRequest;
import com.agrilogic.model.DemandRequestStatus;
import com.agrilogic.model.ProductCategory;
import com.agrilogic.model.UrgencyLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DemandRequestRepository extends JpaRepository<DemandRequest, Long> {

    @Query("SELECT d FROM DemandRequest d WHERE d.buyer.id = :buyerId")
    List<DemandRequest> findByBuyerId(@Param("buyerId") Long buyerId);
    
    List<DemandRequest> findByStatus(DemandRequestStatus status);
    
    List<DemandRequest> findByProductCategory(ProductCategory category);
    
    List<DemandRequest> findByUrgencyLevel(UrgencyLevel urgencyLevel);
    
    @Query("SELECT d FROM DemandRequest d WHERE d.requiredByDate >= :startDate AND d.requiredByDate <= :endDate")
    List<DemandRequest> findByRequiredDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT d FROM DemandRequest d WHERE d.status = 'OPEN' AND (d.expiresAt IS NULL OR d.expiresAt > :currentTime)")
    List<DemandRequest> findActiveDemandRequests(@Param("currentTime") LocalDateTime currentTime);
    
    @Query("SELECT d FROM DemandRequest d WHERE d.productCategory = :category AND d.status = 'OPEN' AND (d.expiresAt IS NULL OR d.expiresAt > :currentTime)")
    List<DemandRequest> findActiveDemandRequestsByCategory(@Param("category") ProductCategory category, @Param("currentTime") LocalDateTime currentTime);
    
    @Query("SELECT d FROM DemandRequest d WHERE LOWER(d.deliveryLocation) LIKE LOWER(CONCAT('%', :location, '%')) AND d.status = 'OPEN'")
    List<DemandRequest> findByDeliveryLocationContaining(@Param("location") String location);
    
    @Query("SELECT d FROM DemandRequest d WHERE d.organicPreferred = true AND d.status = 'OPEN'")
    List<DemandRequest> findOrganicPreferredRequests();
    
    @Query("SELECT d FROM DemandRequest d WHERE d.urgencyLevel IN ('HIGH', 'URGENT', 'CRITICAL') AND d.status = 'OPEN'")
    List<DemandRequest> findHighPriorityRequests();
}