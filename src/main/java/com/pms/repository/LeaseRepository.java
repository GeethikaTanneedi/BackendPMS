package com.pms.repository;

import com.pms.model.Lease;
import com.pms.model.Lease.LeaseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LeaseRepository extends JpaRepository<Lease, Long> {
    List<Lease> findByTenantId(Long tenantId);
    List<Lease> findByPropertyId(Long propertyId);
    List<Lease> findByStatus(LeaseStatus status);
    
    @Query("SELECT l FROM Lease l WHERE l.property.owner.id = :ownerId")
    List<Lease> findByPropertyOwnerId(@Param("ownerId") Long ownerId);
    
    @Query("SELECT l FROM Lease l WHERE l.property.owner.id = :ownerId AND " +
           "(:status IS NULL OR l.status = :status)")
    List<Lease> findLeasesWithFilters(@Param("ownerId") Long ownerId,
                                     @Param("status") LeaseStatus status);
}