package com.pms.controller;

import com.pms.model.Lease;
import com.pms.model.Lease.LeaseStatus;
import com.pms.model.Property;
import com.pms.model.Tenant;
import com.pms.repository.LeaseRepository;
import com.pms.repository.PropertyRepository;
import com.pms.repository.TenantRepository;
import com.pms.service.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/leases")
public class LeaseController {
    
    @Autowired
    private LeaseRepository leaseRepository;
    
    @Autowired
    private TenantRepository tenantRepository;
    
    @Autowired
    private PropertyRepository propertyRepository;

    @GetMapping
    public ResponseEntity<List<Lease>> getAllLeases(Authentication authentication,
                                                  @RequestParam(required = false) LeaseStatus status) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        List<Lease> leases = leaseRepository.findLeasesWithFilters(userPrincipal.getId(), status);
        return ResponseEntity.ok(leases);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Lease> getLeaseById(@PathVariable Long id, Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<Lease> lease = leaseRepository.findById(id);
        
        if (lease.isPresent() && lease.get().getProperty().getOwner().getId().equals(userPrincipal.getId())) {
            return ResponseEntity.ok(lease.get());
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<Lease> createLease(@Valid @RequestBody Lease lease, Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        
        // Verify tenant and property ownership
        if (lease.getTenant() != null && lease.getProperty() != null) {
            Optional<Tenant> tenant = tenantRepository.findById(lease.getTenant().getId());
            Optional<Property> property = propertyRepository.findById(lease.getProperty().getId());
            
            if (tenant.isPresent() && property.isPresent() && 
                property.get().getOwner().getId().equals(userPrincipal.getId())) {
                lease.setTenant(tenant.get());
                lease.setProperty(property.get());
                Lease savedLease = leaseRepository.save(lease);
                return ResponseEntity.ok(savedLease);
            }
        }
        return ResponseEntity.badRequest().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Lease> updateLease(@PathVariable Long id, 
                                           @Valid @RequestBody Lease leaseDetails,
                                           Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<Lease> leaseOpt = leaseRepository.findById(id);
        
        if (leaseOpt.isPresent() && leaseOpt.get().getProperty().getOwner().getId().equals(userPrincipal.getId())) {
            Lease lease = leaseOpt.get();
            lease.setStartDate(leaseDetails.getStartDate());
            lease.setEndDate(leaseDetails.getEndDate());
            lease.setMonthlyRent(leaseDetails.getMonthlyRent());
            lease.setSecurityDeposit(leaseDetails.getSecurityDeposit());
            lease.setStatus(leaseDetails.getStatus());
            lease.setTerms(leaseDetails.getTerms());
            
            Lease updatedLease = leaseRepository.save(lease);
            return ResponseEntity.ok(updatedLease);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteLease(@PathVariable Long id, Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<Lease> lease = leaseRepository.findById(id);
        
        if (lease.isPresent() && lease.get().getProperty().getOwner().getId().equals(userPrincipal.getId())) {
            leaseRepository.delete(lease.get());
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}