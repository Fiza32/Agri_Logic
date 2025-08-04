package com.agrilogic.repository;

import com.agrilogic.model.Order;
import com.agrilogic.model.OrderStatus;
import com.agrilogic.model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNumber(String orderNumber);
    
    @Query("SELECT o FROM Order o WHERE o.buyer.id = :buyerId")
    List<Order> findByBuyerId(@Param("buyerId") Long buyerId);
    
    @Query("SELECT o FROM Order o WHERE o.farmer.id = :farmerId")
    List<Order> findByFarmerId(@Param("farmerId") Long farmerId);
    
    List<Order> findByOrderStatus(OrderStatus status);
    
    List<Order> findByPaymentStatus(PaymentStatus status);
    
    @Query("SELECT o FROM Order o WHERE o.requestedDeliveryDate = :date")
    List<Order> findByRequestedDeliveryDate(@Param("date") LocalDate date);
    
    @Query("SELECT o FROM Order o WHERE o.requestedDeliveryDate >= :startDate AND o.requestedDeliveryDate <= :endDate")
    List<Order> findByDeliveryDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT o FROM Order o WHERE o.deliveryAddress.city = :city AND o.orderStatus IN :statuses")
    List<Order> findByCityAndStatuses(@Param("city") String city, @Param("statuses") List<OrderStatus> statuses);
    
    @Query("SELECT o FROM Order o WHERE o.deliveryAddress.pincode = :pincode AND o.orderStatus IN :statuses")
    List<Order> findByPincodeAndStatuses(@Param("pincode") String pincode, @Param("statuses") List<OrderStatus> statuses);
    
    @Query("SELECT o FROM Order o WHERE o.createdAt >= :startDate AND o.createdAt <= :endDate")
    List<Order> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.farmer.id = :farmerId AND o.orderStatus = 'COMPLETED'")
    long countCompletedOrdersByFarmer(@Param("farmerId") Long farmerId);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.buyer.id = :buyerId AND o.orderStatus = 'COMPLETED'")
    long countCompletedOrdersByBuyer(@Param("buyerId") Long buyerId);
    
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.farmer.id = :farmerId AND o.paymentStatus = 'PAID'")
    Double getTotalRevenueByFarmer(@Param("farmerId") Long farmerId);
}