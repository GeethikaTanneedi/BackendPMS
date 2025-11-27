package com.pms.controller;

import com.pms.model.Property;
import com.pms.model.Tenant;
import com.pms.model.Tenant.TenantStatus;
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
@RequestMapping("/api/tenants")
public class TenantController {
    
    @Autowired
    private TenantRepository tenantRepository;
    
    @Autowired
    private PropertyRepository propertyRepository;

    @GetMapping
    public ResponseEntity<List<Tenant>> getAllTenants(Authentication authentication,
                                                    @RequestParam(required = false) String name,
                                                    @RequestParam(required = false) TenantStatus status) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        List<Tenant> tenants = tenantRepository.findTenantsWithFilters(
            userPrincipal.getId(), name, status);
        return ResponseEntity.ok(tenants);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Tenant> getTenantById(@PathVariable Long id, Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<Tenant> tenant = tenantRepository.findById(id);
        
        if (tenant.isPresent() && tenant.get().getProperty().getOwner().getId().equals(userPrincipal.getId())) {
            return ResponseEntity.ok(tenant.get());
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<Tenant> createTenant(@Valid @RequestBody Tenant tenant, Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        
        // Verify property ownership
        if (tenant.getProperty() != null) {
            Optional<Property> property = propertyRepository.findById(tenant.getProperty().getId());
            if (property.isPresent() && property.get().getOwner().getId().equals(userPrincipal.getId())) {
                tenant.setProperty(property.get());
                Tenant savedTenant = tenantRepository.save(tenant);
                return ResponseEntity.ok(savedTenant);
            }
        }
        return ResponseEntity.badRequest().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Tenant> updateTenant(@PathVariable Long id, 
                                             @Valid @RequestBody Tenant tenantDetails,
                                             Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<Tenant> tenantOpt = tenantRepository.findById(id);
        
        if (tenantOpt.isPresent() && tenantOpt.get().getProperty().getOwner().getId().equals(userPrincipal.getId())) {
            Tenant tenant = tenantOpt.get();
            tenant.setName(tenantDetails.getName());
            tenant.setEmail(tenantDetails.getEmail());
            tenant.setPhone(tenantDetails.getPhone());
            tenant.setUnit(tenantDetails.getUnit());
            tenant.setLeaseStart(tenantDetails.getLeaseStart());
            tenant.setLeaseEnd(tenantDetails.getLeaseEnd());
            tenant.setRent(tenantDetails.getRent());
            tenant.setStatus(tenantDetails.getStatus());
            
            Tenant updatedTenant = tenantRepository.save(tenant);
            return ResponseEntity.ok(updatedTenant);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTenant(@PathVariable Long id, Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<Tenant> tenant = tenantRepository.findById(id);
        
        if (tenant.isPresent() && tenant.get().getProperty().getOwner().getId().equals(userPrincipal.getId())) {
            tenantRepository.delete(tenant.get());
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}