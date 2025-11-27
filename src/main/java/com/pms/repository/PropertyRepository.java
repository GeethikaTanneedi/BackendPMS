package com.pms.repository;

import com.pms.model.Property;
import com.pms.model.Property.PropertyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {
    List<Property> findByOwnerId(Long ownerId);
    List<Property> findByStatus(PropertyStatus status);
    List<Property> findByType(String type);
    
    @Query("SELECT p FROM Property p WHERE p.owner.id = :ownerId AND " +
           "(:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:type IS NULL OR p.type = :type) AND " +
           "(:status IS NULL OR p.status = :status)")
    List<Property> findPropertiesWithFilters(@Param("ownerId") Long ownerId,
                                           @Param("name") String name,
                                           @Param("type") String type,
                                           @Param("status") PropertyStatus status);
}