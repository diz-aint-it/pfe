package com.horizonenergy.backend.controller;

import com.horizonenergy.backend.model.Comment;
import com.horizonenergy.backend.model.SupportRequest;
import com.horizonenergy.backend.model.Partner;
import com.horizonenergy.backend.model.PartnerStatus;
import com.horizonenergy.backend.model.CommentStatus;
import com.horizonenergy.backend.model.SupportStatus;
import com.horizonenergy.backend.model.SupportPriority;
import com.horizonenergy.backend.model.SupportCategory;
import com.horizonenergy.backend.service.CommentService;
import com.horizonenergy.backend.service.SupportRequestService;
import com.horizonenergy.backend.service.PartnerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/moderator")
@CrossOrigin(origins = "*")
public class ModeratorController {

    @Autowired
    private CommentService commentService;

    @Autowired
    private SupportRequestService supportRequestService;

    @Autowired
    private PartnerService partnerService;

    // Dashboard Statistics for Moderators
    @GetMapping("/dashboard/stats")
    public ResponseEntity<Map<String, Object>> getModeratorDashboardStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            
            // Mock data for demonstration
            stats.put("pendingComments", 7);
            stats.put("totalComments", 23);
            stats.put("openSupportRequests", 5);
            stats.put("totalSupportRequests", 9);
            stats.put("pendingPartners", 3);
            stats.put("totalPartners", 8);
            stats.put("recentActivity", List.of(
                "New comment submitted",
                "Support ticket #567 resolved",
                "Partner application approved",
                "Comment flagged for review"
            ));
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to get moderator dashboard stats: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Comment Management
    @GetMapping("/comments")
    public ResponseEntity<List<Comment>> getAllComments() {
        try {
            // Mock data for demonstration
            List<Comment> mockComments = new ArrayList<>();
            
            // Create mock comments
            Comment comment1 = new Comment();
            comment1.setId(1L);
            comment1.setContent("Great product! Highly recommended.");
            comment1.setStatus(CommentStatus.PENDING);
            comment1.setCreatedAt(LocalDateTime.now().minusDays(1));
            
            Comment comment2 = new Comment();
            comment2.setId(2L);
            comment2.setContent("Excellent service and fast delivery.");
            comment2.setStatus(CommentStatus.APPROVED);
            comment2.setCreatedAt(LocalDateTime.now().minusDays(2));
            
            mockComments.add(comment1);
            mockComments.add(comment2);
            
            return ResponseEntity.ok(mockComments);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/comments/{id}/status")
    public ResponseEntity<?> updateCommentStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String status = request.get("status");
            if (status == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Status is required");
                return ResponseEntity.badRequest().body(error);
            }

            // Mock comment update
            Comment mockComment = new Comment();
            mockComment.setId(id);
            mockComment.setStatus(CommentStatus.valueOf(status.toUpperCase()));
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Comment status updated successfully");
            response.put("comment", mockComment);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to update comment status: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<?> deleteComment(@PathVariable Long id) {
        try {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Comment deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to delete comment: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Support Request Management
    @GetMapping("/support-requests")
    public ResponseEntity<List<SupportRequest>> getAllSupportRequests() {
        try {
            // Mock data for demonstration
            List<SupportRequest> mockRequests = new ArrayList<>();
            
            // Create mock support requests
            SupportRequest request1 = new SupportRequest();
            request1.setId(1L);
            request1.setSubject("Technical Issue with Installation");
            request1.setStatus(SupportStatus.OPEN);
            request1.setPriority(SupportPriority.HIGH);
            request1.setCategory(SupportCategory.TECHNICAL);
            request1.setCreatedAt(LocalDateTime.now().minusDays(1));
            
            SupportRequest request2 = new SupportRequest();
            request2.setId(2L);
            request2.setSubject("Billing Question");
            request2.setStatus(SupportStatus.IN_PROGRESS);
            request2.setPriority(SupportPriority.MEDIUM);
            request2.setCategory(SupportCategory.BILLING);
            request2.setCreatedAt(LocalDateTime.now().minusDays(2));
            
            mockRequests.add(request1);
            mockRequests.add(request2);
            
            return ResponseEntity.ok(mockRequests);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/support-requests/{id}")
    public ResponseEntity<?> updateSupportRequest(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String status = request.get("status");
            String priority = request.get("priority");
            String category = request.get("category");
            
            // Mock support request update
            SupportRequest mockRequest = new SupportRequest();
            mockRequest.setId(id);
            if (status != null) mockRequest.setStatus(SupportStatus.valueOf(status.toUpperCase()));
            if (priority != null) mockRequest.setPriority(SupportPriority.valueOf(priority.toUpperCase()));
            if (category != null) mockRequest.setCategory(SupportCategory.valueOf(category.toUpperCase()));
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Support request updated successfully");
            response.put("supportRequest", mockRequest);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to update support request: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Partner Application Management
    @GetMapping("/partners")
    public ResponseEntity<List<Partner>> getAllPartners() {
        try {
            List<Partner> partners = partnerService.getAllPartners();
            return ResponseEntity.ok(partners);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/partners/pending")
    public ResponseEntity<List<Partner>> getPendingPartners() {
        try {
            List<Partner> partners = partnerService.getPartnersByStatus(PartnerStatus.PENDING);
            return ResponseEntity.ok(partners);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/partners/{id}/status")
    public ResponseEntity<?> updatePartnerStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String statusStr = request.get("status");
            String adminNotes = request.get("adminNotes");
            Long reviewedById = Long.parseLong(request.get("reviewedBy"));

            if (statusStr == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Status is required");
                return ResponseEntity.badRequest().body(error);
            }

            PartnerStatus status = PartnerStatus.valueOf(statusStr.toUpperCase());
            
            // Mock partner update
            Partner mockPartner = new Partner();
            mockPartner.setId(id);
            mockPartner.setStatus(status);
            mockPartner.setAdminNotes(adminNotes);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Partner status updated successfully");
            response.put("partner", mockPartner);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to update partner status: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
} 