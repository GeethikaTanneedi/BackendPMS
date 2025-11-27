package com.pms.repository;

import com.pms.model.Payment;
import com.pms.model.Payment.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByTenantId(Long tenantId);
    List<Payment> findByPropertyId(Long propertyId);
    List<Payment> findByStatus(PaymentStatus status);
    
    @Query("SELECT p FROM Payment p WHERE p.property.owner.id = :ownerId")
    List<Payment> findByPropertyOwnerId(@Param("ownerId") Long ownerId);
    
    @Query("SELECT p FROM Payment p WHERE p.property.owner.id = :ownerId AND " +
           "(:status IS NULL OR p.status = :status)")
    List<Payment> findPaymentsWithFilters(@Param("ownerId") Long ownerId,
                                         @Param("status") PaymentStatus status);
    
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.property.owner.id = :ownerId AND p.status = :status")
    BigDecimal getTotalAmountByOwnerAndStatus(@Param("ownerId") Long ownerId, @Param("status") PaymentStatus status);
}