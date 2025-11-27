package com.pms.controller;

import com.pms.model.Payment;
import com.pms.model.Payment.PaymentStatus;
import com.pms.model.Property;
import com.pms.model.Tenant;
import com.pms.repository.PaymentRepository;
import com.pms.repository.PropertyRepository;
import com.pms.repository.TenantRepository;
import com.pms.service.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private TenantRepository tenantRepository;
    
    @Autowired
    private PropertyRepository propertyRepository;

    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments(Authentication authentication,
                                                      @RequestParam(required = false) PaymentStatus status) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        List<Payment> payments = paymentRepository.findPaymentsWithFilters(userPrincipal.getId(), status);
        return ResponseEntity.ok(payments);
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, BigDecimal>> getPaymentStats(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        
        Map<String, BigDecimal> stats = new HashMap<>();
        stats.put("totalRevenue", paymentRepository.getTotalAmountByOwnerAndStatus(userPrincipal.getId(), PaymentStatus.PAID));
        stats.put("pendingAmount", paymentRepository.getTotalAmountByOwnerAndStatus(userPrincipal.getId(), PaymentStatus.PENDING));
        stats.put("overdueAmount", paymentRepository.getTotalAmountByOwnerAndStatus(userPrincipal.getId(), PaymentStatus.OVERDUE));
        
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPaymentById(@PathVariable Long id, Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<Payment> payment = paymentRepository.findById(id);
        
        if (payment.isPresent() && payment.get().getProperty().getOwner().getId().equals(userPrincipal.getId())) {
            return ResponseEntity.ok(payment.get());
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<Payment> createPayment(@Valid @RequestBody Payment payment, Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        
        // Verify tenant and property ownership
        if (payment.getTenant() != null && payment.getProperty() != null) {
            Optional<Tenant> tenant = tenantRepository.findById(payment.getTenant().getId());
            Optional<Property> property = propertyRepository.findById(payment.getProperty().getId());
            
            if (tenant.isPresent() && property.isPresent() && 
                property.get().getOwner().getId().equals(userPrincipal.getId())) {
                payment.setTenant(tenant.get());
                payment.setProperty(property.get());
                Payment savedPayment = paymentRepository.save(payment);
                return ResponseEntity.ok(savedPayment);
            }
        }
        return ResponseEntity.badRequest().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Payment> updatePayment(@PathVariable Long id, 
                                               @Valid @RequestBody Payment paymentDetails,
                                               Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<Payment> paymentOpt = paymentRepository.findById(id);
        
        if (paymentOpt.isPresent() && paymentOpt.get().getProperty().getOwner().getId().equals(userPrincipal.getId())) {
            Payment payment = paymentOpt.get();
            payment.setAmount(paymentDetails.getAmount());
            payment.setDueDate(paymentDetails.getDueDate());
            payment.setPaidDate(paymentDetails.getPaidDate());
            payment.setStatus(paymentDetails.getStatus());
            payment.setPaymentMethod(paymentDetails.getPaymentMethod());
            payment.setNotes(paymentDetails.getNotes());
            
            Payment updatedPayment = paymentRepository.save(payment);
            return ResponseEntity.ok(updatedPayment);
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}/mark-paid")
    public ResponseEntity<Payment> markPaymentAsPaid(@PathVariable Long id, Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<Payment> paymentOpt = paymentRepository.findById(id);
        
        if (paymentOpt.isPresent() && paymentOpt.get().getProperty().getOwner().getId().equals(userPrincipal.getId())) {
            Payment payment = paymentOpt.get();
            payment.setStatus(PaymentStatus.PAID);
            payment.setPaidDate(LocalDate.now());
            
            Payment updatedPayment = paymentRepository.save(payment);
            return ResponseEntity.ok(updatedPayment);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePayment(@PathVariable Long id, Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<Payment> payment = paymentRepository.findById(id);
        
        if (payment.isPresent() && payment.get().getProperty().getOwner().getId().equals(userPrincipal.getId())) {
            paymentRepository.delete(payment.get());
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}