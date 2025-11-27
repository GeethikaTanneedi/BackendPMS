package com.pms.controller;

import com.pms.model.Property;
import com.pms.model.Property.PropertyStatus;
import com.pms.model.User;
import com.pms.repository.PropertyRepository;
import com.pms.repository.UserRepository;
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
@RequestMapping("/api/properties")
public class PropertyController {
    
    @Autowired
    private PropertyRepository propertyRepository;
    
    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<Property>> getAllProperties(Authentication authentication,
                                                         @RequestParam(required = false) String name,
                                                         @RequestParam(required = false) String type,
                                                         @RequestParam(required = false) PropertyStatus status) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        List<Property> properties = propertyRepository.findPropertiesWithFilters(
            userPrincipal.getId(), name, type, status);
        return ResponseEntity.ok(properties);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Property> getPropertyById(@PathVariable Long id, Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<Property> property = propertyRepository.findById(id);
        
        if (property.isPresent() && property.get().getOwner().getId().equals(userPrincipal.getId())) {
            return ResponseEntity.ok(property.get());
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<Property> createProperty(@Valid @RequestBody Property property, Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        User owner = userRepository.findById(userPrincipal.getId()).orElseThrow();
        
        property.setOwner(owner);
        Property savedProperty = propertyRepository.save(property);
        return ResponseEntity.ok(savedProperty);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Property> updateProperty(@PathVariable Long id, 
                                                 @Valid @RequestBody Property propertyDetails,
                                                 Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<Property> propertyOpt = propertyRepository.findById(id);
        
        if (propertyOpt.isPresent() && propertyOpt.get().getOwner().getId().equals(userPrincipal.getId())) {
            Property property = propertyOpt.get();
            property.setName(propertyDetails.getName());
            property.setAddress(propertyDetails.getAddress());
            property.setType(propertyDetails.getType());
            property.setUnits(propertyDetails.getUnits());
            property.setRent(propertyDetails.getRent());
            property.setStatus(propertyDetails.getStatus());
            property.setImage(propertyDetails.getImage());
            
            Property updatedProperty = propertyRepository.save(property);
            return ResponseEntity.ok(updatedProperty);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProperty(@PathVariable Long id, Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<Property> property = propertyRepository.findById(id);
        
        if (property.isPresent() && property.get().getOwner().getId().equals(userPrincipal.getId())) {
            propertyRepository.delete(property.get());
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}