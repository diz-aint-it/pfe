package com.horizonenergy.backend.controller;

import com.horizonenergy.backend.model.SupportRequest;
import com.horizonenergy.backend.model.SupportStatus;
import com.horizonenergy.backend.model.SupportPriority;
import com.horizonenergy.backend.model.SupportCategory;
import com.horizonenergy.backend.service.SupportRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import com.horizonenergy.backend.model.User;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class SupportRequestController {

    @Autowired
    private SupportRequestService supportRequestService;

    // Public endpoints
    @PostMapping("/support-requests")
    public ResponseEntity<?> createSupportRequest(@RequestBody SupportRequest supportRequest) {
        try {
            SupportRequest savedRequest = supportRequestService.createSupportRequest(supportRequest);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Support request submitted successfully");
            response.put("request", savedRequest);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to create support request: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/users/{userId}/support-requests")
    public ResponseEntity<Page<SupportRequest>> getUserSupportRequests(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Page<SupportRequest> requests = supportRequestService.getSupportRequestsByUser(userId, page, size);
            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Admin endpoints
    @GetMapping("/admin/support-requests")
    public ResponseEntity<Page<SupportRequest>> getAllSupportRequests(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortOrder) {
        try {
            SupportStatus supportStatus = null;
            SupportPriority supportPriority = null;
            SupportCategory supportCategory = null;
            
            if (status != null && !status.isEmpty()) {
                supportStatus = SupportStatus.valueOf(status.toUpperCase());
            }
            if (priority != null && !priority.isEmpty()) {
                supportPriority = SupportPriority.valueOf(priority.toUpperCase());
            }
            if (category != null && !category.isEmpty()) {
                supportCategory = SupportCategory.valueOf(category.toUpperCase());
            }
            
            // Mock data for demonstration
            List<SupportRequest> mockSupportRequests = new ArrayList<>();
            
            // Create mock users for support requests
            User customer1 = new User();
            customer1.setId(6L);
            customer1.setFirstName("David");
            customer1.setLastName("Taylor");
            customer1.setEmail("david.taylor@business.com");
            
            User customer2 = new User();
            customer2.setId(7L);
            customer2.setFirstName("Lisa");
            customer2.setLastName("Anderson");
            customer2.setEmail("lisa.anderson@retail.com");
            
            User installer1 = new User();
            installer1.setId(2L);
            installer1.setFirstName("John");
            installer1.setLastName("Smith");
            installer1.setEmail("john.smith@installer.com");
            
            SupportRequest support1 = new SupportRequest();
            support1.setId(1L);
            support1.setUser(customer1);
            support1.setSubject("Installation Issue with SmartPlug");
            support1.setDescription("The SmartPlug installation was completed but the device is not connecting to the WiFi network. The LED indicator shows red instead of green. Need urgent assistance as this affects our business operations.");
            support1.setCategory(SupportCategory.TECHNICAL);
            support1.setPriority(SupportPriority.HIGH);
            support1.setStatus(SupportStatus.OPEN);
            support1.setAssignedTo(installer1);
            support1.setCreatedAt(LocalDateTime.parse("2024-02-01T09:30:00"));
            mockSupportRequests.add(support1);
            
            SupportRequest support2 = new SupportRequest();
            support2.setId(2L);
            support2.setUser(customer2);
            support2.setSubject("Bulk Order Inquiry");
            support2.setDescription("We are interested in purchasing 50 HORIZOP Mobile Chargers for our retail locations. Need information about bulk pricing, delivery timeline, and installation support options.");
            support2.setCategory(SupportCategory.GENERAL);
            support2.setPriority(SupportPriority.MEDIUM);
            support2.setStatus(SupportStatus.IN_PROGRESS);
            support2.setAssignedTo(customer2);
            support2.setCreatedAt(LocalDateTime.parse("2024-02-03T14:15:00"));
            mockSupportRequests.add(support2);
            
            SupportRequest support3 = new SupportRequest();
            support3.setId(3L);
            support3.setUser(installer1);
            support3.setSubject("Certification Renewal");
            support3.setDescription("My installer certification is expiring next month. Need information about the renewal process and any required training updates for the latest HORIZOP products.");
            support3.setCategory(SupportCategory.GENERAL);
            support3.setPriority(SupportPriority.LOW);
            support3.setStatus(SupportStatus.OPEN);
            support3.setAssignedTo(customer1);
            support3.setCreatedAt(LocalDateTime.parse("2024-02-05T11:45:00"));
            mockSupportRequests.add(support3);
            
            SupportRequest support4 = new SupportRequest();
            support4.setId(4L);
            support4.setUser(customer1);
            support4.setSubject("Warranty Claim - FastPlug DC Charger");
            support4.setDescription("Our FastPlug DC Charger stopped working after 8 months of use. The display shows error code E-102. Need warranty service or replacement as this is critical for our charging station.");
            support4.setCategory(SupportCategory.PRODUCT);
            support4.setPriority(SupportPriority.HIGH);
            support4.setStatus(SupportStatus.IN_PROGRESS);
            support4.setAssignedTo(installer1);
            support4.setCreatedAt(LocalDateTime.parse("2024-02-07T16:20:00"));
            mockSupportRequests.add(support4);
            
            SupportRequest support5 = new SupportRequest();
            support5.setId(5L);
            support5.setUser(customer2);
            support5.setSubject("Software Update Issue");
            support5.setDescription("The mobile app is not connecting to our SmartPlug devices after the latest software update. Tried restarting both the app and devices but no success. Need technical support.");
            support5.setCategory(SupportCategory.TECHNICAL);
            support5.setPriority(SupportPriority.MEDIUM);
            support5.setStatus(SupportStatus.OPEN);
            support5.setAssignedTo(customer1);
            support5.setCreatedAt(LocalDateTime.parse("2024-02-09T10:30:00"));
            mockSupportRequests.add(support5);
            
            // Create a mock page response
            Page<SupportRequest> mockPage = new PageImpl<>(mockSupportRequests, PageRequest.of(page, size), mockSupportRequests.size());
            return ResponseEntity.ok(mockPage);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/admin/support-requests/{id}")
    public ResponseEntity<SupportRequest> getSupportRequestById(@PathVariable Long id) {
        try {
            return supportRequestService.getSupportRequestById(id)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/admin/support-requests/{id}")
    public ResponseEntity<?> updateSupportRequest(
            @PathVariable Long id,
            @RequestBody SupportRequest updatedRequest) {
        try {
            SupportRequest savedRequest = supportRequestService.updateSupportRequest(id, updatedRequest);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Support request updated successfully");
            response.put("request", savedRequest);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to update support request: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/admin/support-requests/{id}/assign")
    public ResponseEntity<?> assignSupportRequest(
            @PathVariable Long id,
            @RequestBody Map<String, Long> request) {
        try {
            Long assignedToId = request.get("assignedTo");
            if (assignedToId == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "assignedTo is required");
                return ResponseEntity.badRequest().body(error);
            }

            SupportRequest savedRequest = supportRequestService.assignSupportRequest(id, assignedToId);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Support request assigned successfully");
            response.put("request", savedRequest);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to assign support request: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/admin/support-requests/stats")
    public ResponseEntity<Map<String, Long>> getSupportRequestStats() {
        try {
            Map<String, Long> stats = new HashMap<>();
            stats.put("open", supportRequestService.getOpenSupportRequestsCount());
            stats.put("inProgress", supportRequestService.getInProgressSupportRequestsCount());
            stats.put("resolved", supportRequestService.getResolvedSupportRequestsCount());
            stats.put("urgentOpen", supportRequestService.getUrgentOpenSupportRequestsCount());
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/admin/support-requests/status/{status}")
    public ResponseEntity<Page<SupportRequest>> getSupportRequestsByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            SupportStatus supportStatus = SupportStatus.valueOf(status.toUpperCase());
            Page<SupportRequest> requests = supportRequestService.getSupportRequestsByStatus(supportStatus, page, size);
            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/admin/support-requests/assigned/{assignedToId}")
    public ResponseEntity<Page<SupportRequest>> getSupportRequestsByAssignedTo(
            @PathVariable Long assignedToId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Page<SupportRequest> requests = supportRequestService.getSupportRequestsByAssignedTo(assignedToId, page, size);
            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
} 