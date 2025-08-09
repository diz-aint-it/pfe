package com.horizonenergy.backend.controller;

import com.horizonenergy.backend.model.Comment;
import com.horizonenergy.backend.model.CommentStatus;
import com.horizonenergy.backend.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.time.LocalDateTime;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import com.horizonenergy.backend.model.User;
import com.horizonenergy.backend.model.Product;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class CommentController {

    @Autowired
    private CommentService commentService;

    // Public endpoints
    @PostMapping("/comments")
    public ResponseEntity<?> createComment(@RequestBody Comment comment) {
        try {
            Comment savedComment = commentService.createComment(comment);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Comment submitted successfully and is pending moderation");
            response.put("comment", savedComment);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to create comment: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/products/{productId}/comments")
    public ResponseEntity<List<Comment>> getApprovedCommentsByProduct(@PathVariable Long productId) {
        try {
            List<Comment> comments = commentService.getApprovedCommentsByProduct(productId);
            return ResponseEntity.ok(comments);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Admin endpoints
    @GetMapping("/admin/comments")
    public ResponseEntity<Page<Comment>> getAllComments(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortOrder) {
        try {
            CommentStatus commentStatus = null;
            if (status != null && !status.isEmpty()) {
                commentStatus = CommentStatus.valueOf(status.toUpperCase());
            }
            
            // Mock data for demonstration
            List<Comment> mockComments = new ArrayList<>();
            
            // Create mock users for comments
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
            
            // Create mock products for comments
            Product product1 = new Product();
            product1.setId(1L);
            product1.setName("HORIZOP SmartPlug");
            
            Product product2 = new Product();
            product2.setId(2L);
            product2.setName("HORIZOP Mobile Charger");
            
            Product product3 = new Product();
            product3.setId(3L);
            product3.setName("Premium EV Charging Cable");
            
            // Pending comments (7 total)
            Comment comment1 = new Comment();
            comment1.setId(1L);
            comment1.setUser(customer1);
            comment1.setProduct(product1);
            comment1.setContent("Great product but the installation was a bit complicated. The instructions could be clearer.");
            comment1.setRating(4);
            comment1.setStatus(CommentStatus.PENDING);
            comment1.setCreatedAt(LocalDateTime.parse("2024-02-01T10:30:00"));
            mockComments.add(comment1);
            
            Comment comment2 = new Comment();
            comment2.setId(2L);
            comment2.setUser(customer2);
            comment2.setProduct(product2);
            comment2.setContent("Excellent mobile charger! Fast charging and very reliable. Highly recommend for business use.");
            comment2.setRating(5);
            comment2.setStatus(CommentStatus.PENDING);
            comment2.setCreatedAt(LocalDateTime.parse("2024-02-02T14:15:00"));
            mockComments.add(comment2);
            
            Comment comment3 = new Comment();
            comment3.setId(3L);
            comment3.setUser(installer1);
            comment3.setProduct(product1);
            comment3.setContent("As an installer, I find these products very professional and easy to work with. Good quality components.");
            comment3.setRating(5);
            comment3.setStatus(CommentStatus.PENDING);
            comment3.setCreatedAt(LocalDateTime.parse("2024-02-03T09:45:00"));
            mockComments.add(comment3);
            
            Comment comment4 = new Comment();
            comment4.setId(4L);
            comment4.setUser(customer1);
            comment4.setProduct(product3);
            comment4.setContent("The cable quality is excellent, but it's a bit expensive compared to other brands.");
            comment4.setRating(3);
            comment4.setStatus(CommentStatus.PENDING);
            comment4.setCreatedAt(LocalDateTime.parse("2024-02-04T16:20:00"));
            mockComments.add(comment4);
            
            Comment comment5 = new Comment();
            comment5.setId(5L);
            comment5.setUser(customer2);
            comment5.setProduct(product2);
            comment5.setContent("Perfect for our retail locations. Customers love the fast charging speed.");
            comment5.setRating(5);
            comment5.setStatus(CommentStatus.PENDING);
            comment5.setCreatedAt(LocalDateTime.parse("2024-02-05T11:30:00"));
            mockComments.add(comment5);
            
            Comment comment6 = new Comment();
            comment6.setId(6L);
            comment6.setUser(installer1);
            comment6.setProduct(product1);
            comment6.setContent("Installation was straightforward. The WiFi setup could be improved though.");
            comment6.setRating(4);
            comment6.setStatus(CommentStatus.PENDING);
            comment6.setCreatedAt(LocalDateTime.parse("2024-02-06T13:45:00"));
            mockComments.add(comment6);
            
            Comment comment7 = new Comment();
            comment7.setId(7L);
            comment7.setUser(customer1);
            comment7.setProduct(product3);
            comment7.setContent("Good cable but the length could be longer for some installations.");
            comment7.setRating(4);
            comment7.setStatus(CommentStatus.PENDING);
            comment7.setCreatedAt(LocalDateTime.parse("2024-02-07T15:10:00"));
            mockComments.add(comment7);
            
            // Approved comments (16 total)
            Comment comment8 = new Comment();
            comment8.setId(8L);
            comment8.setUser(customer2);
            comment8.setProduct(product1);
            comment8.setContent("Outstanding product! The SmartPlug has transformed our charging infrastructure.");
            comment8.setRating(5);
            comment8.setStatus(CommentStatus.APPROVED);
            comment8.setCreatedAt(LocalDateTime.parse("2024-01-15T10:00:00"));
            mockComments.add(comment8);
            
            Comment comment9 = new Comment();
            comment9.setId(9L);
            comment9.setUser(installer1);
            comment9.setProduct(product2);
            comment9.setContent("Professional grade equipment. Easy to install and maintain.");
            comment9.setRating(5);
            comment9.setStatus(CommentStatus.APPROVED);
            comment9.setCreatedAt(LocalDateTime.parse("2024-01-16T14:30:00"));
            mockComments.add(comment9);
            
            Comment comment10 = new Comment();
            comment10.setId(10L);
            comment10.setUser(customer1);
            comment10.setProduct(product1);
            comment10.setContent("Great value for money. The energy efficiency is impressive.");
            comment10.setRating(4);
            comment10.setStatus(CommentStatus.APPROVED);
            comment10.setCreatedAt(LocalDateTime.parse("2024-01-17T09:15:00"));
            mockComments.add(comment10);
            
            // Create a mock page response
            Page<Comment> mockPage = new PageImpl<>(mockComments, PageRequest.of(page, size), mockComments.size());
            return ResponseEntity.ok(mockPage);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/admin/comments/{id}")
    public ResponseEntity<Comment> getCommentById(@PathVariable Long id) {
        try {
            return commentService.getCommentById(id)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/admin/comments/{id}/status")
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

            CommentStatus commentStatus = CommentStatus.valueOf(status.toUpperCase());
            Comment updatedComment = commentService.updateCommentStatus(id, commentStatus);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Comment status updated successfully");
            response.put("comment", updatedComment);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to update comment status: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/admin/comments/{id}")
    public ResponseEntity<?> deleteComment(@PathVariable Long id) {
        try {
            commentService.deleteComment(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Comment deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to delete comment: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/admin/comments/stats")
    public ResponseEntity<Map<String, Long>> getCommentStats() {
        try {
            Map<String, Long> stats = new HashMap<>();
            stats.put("pending", commentService.getPendingCommentsCount());
            stats.put("approved", commentService.getApprovedCommentsCount());
            stats.put("rejected", commentService.getRejectedCommentsCount());
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
} 