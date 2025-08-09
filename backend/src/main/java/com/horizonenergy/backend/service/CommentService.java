package com.horizonenergy.backend.service;

import com.horizonenergy.backend.model.Comment;
import com.horizonenergy.backend.model.CommentRepository;
import com.horizonenergy.backend.model.CommentStatus;
import com.horizonenergy.backend.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CommentService {
    
    @Autowired
    private CommentRepository commentRepository;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private EmailService emailService;

    public Page<Comment> getAllComments(String search, CommentStatus status, int page, int size, String sortBy, String sortOrder) {
        Pageable pageable = PageRequest.of(page, size, 
            Sort.by(sortOrder.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy));
        
        if (search != null && !search.trim().isEmpty() || status != null) {
            return commentRepository.findBySearchAndStatus(search, status, pageable);
        }
        
        return commentRepository.findAll(pageable);
    }

    public Optional<Comment> getCommentById(Long id) {
        return commentRepository.findById(id);
    }

    @Transactional
    public Comment createComment(Comment comment) {
        comment.setCreatedAt(LocalDateTime.now());
        comment.setStatus(CommentStatus.PENDING); // All comments start as pending for moderation
        
        Comment savedComment = commentRepository.save(comment);
        
        // Send notification to admin about new comment
        try {
            emailService.sendCommentModerationNotification(savedComment);
        } catch (Exception e) {
            // Log error but don't fail comment creation
            System.err.println("Failed to send comment moderation notification: " + e.getMessage());
        }
        
        return savedComment;
    }

    @Transactional
    public Comment updateCommentStatus(Long commentId, CommentStatus status) {
        Optional<Comment> commentOpt = commentRepository.findById(commentId);
        if (commentOpt.isPresent()) {
            Comment comment = commentOpt.get();
            comment.setStatus(status);
            comment.setUpdatedAt(LocalDateTime.now());
            
            Comment updatedComment = commentRepository.save(comment);
            
            // Send notification to user about comment status change
            try {
                emailService.sendCommentStatusUpdateNotification(updatedComment);
            } catch (Exception e) {
                System.err.println("Failed to send comment status update notification: " + e.getMessage());
            }
            
            return updatedComment;
        }
        throw new RuntimeException("Comment not found with id: " + commentId);
    }

    @Transactional
    public void deleteComment(Long commentId) {
        commentRepository.deleteById(commentId);
    }

    public List<Comment> getApprovedCommentsByProduct(Long productId) {
        return commentRepository.findApprovedCommentsByProductId(productId);
    }

    public Page<Comment> getCommentsByUser(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return commentRepository.findByUserId(userId, pageable);
    }

    public Page<Comment> getCommentsByStatus(CommentStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return commentRepository.findByStatus(status, pageable);
    }

    public long getPendingCommentsCount() {
        return commentRepository.countByStatus(CommentStatus.PENDING);
    }

    public long getApprovedCommentsCount() {
        return commentRepository.countByStatus(CommentStatus.APPROVED);
    }

    public long getRejectedCommentsCount() {
        return commentRepository.countByStatus(CommentStatus.REJECTED);
    }
} 