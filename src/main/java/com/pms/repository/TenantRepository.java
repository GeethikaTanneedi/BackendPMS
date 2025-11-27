package com.pms.repository;

import com.pms.model.Tenant;
import com.pms.model.Tenant.TenantStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TenantRepository extends JpaRepository<Tenant, Long> {
    List<Tenant> findByPropertyId(Long propertyId);
    List<Tenant> findByStatus(TenantStatus status);
    
    @Query("SELECT t FROM Tenant t WHERE t.property.owner.id = :ownerId")
    List<Tenant> findByPropertyOwnerId(@Param("ownerId") Long ownerId);
    
    @Query("SELECT t FROM Tenant t WHERE t.property.owner.id = :ownerId AND " +
           "(:name IS NULL OR LOWER(t.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:status IS NULL OR t.status = :status)")
    List<Tenant> findTenantsWithFilters(@Param("ownerId") Long ownerId,
                                       @Param("name") String name,
                                       @Param("status") TenantStatus status);
}