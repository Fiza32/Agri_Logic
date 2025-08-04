package com.agrilogic.repository;

import com.agrilogic.model.User;
import com.agrilogic.model.UserType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);
    
    Optional<User> findByPhoneNumber(String phoneNumber);
    
    boolean existsByEmail(String email);
    
    boolean existsByPhoneNumber(String phoneNumber);
    
    List<User> findByUserType(UserType userType);
    
    Optional<User> findByVerificationToken(String verificationToken);
    
    @Query("SELECT u FROM User u WHERE u.address.city = :city AND u.userType = :userType")
    List<User> findByAddressCityAndUserType(@Param("city") String city, @Param("userType") UserType userType);
    
    @Query("SELECT u FROM User u WHERE u.address.pincode = :pincode AND u.userType = :userType")
    List<User> findByAddressPincodeAndUserType(@Param("pincode") String pincode, @Param("userType") UserType userType);
}