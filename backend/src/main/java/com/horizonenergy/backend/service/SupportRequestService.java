package com.horizonenergy.backend.service;

import com.horizonenergy.backend.model.SupportRequest;
import com.horizonenergy.backend.model.SupportRequestRepository;
import com.horizonenergy.backend.model.SupportStatus;
import com.horizonenergy.backend.model.SupportPriority;
import com.horizonenergy.backend.model.SupportCategory;
import com.horizonenergy.backend.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class SupportRequestService {
    
    @Autowired
    private SupportRequestRepository supportRequestRepository;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private EmailService emailService;

    public Page<SupportRequest> getAllSupportRequests(String search, SupportStatus status, 
                                                     SupportPriority priority, SupportCategory category,
                                                     int page, int size, String sortBy, String sortOrder) {
        Pageable pageable = PageRequest.of(page, size, 
            Sort.by(sortOrder.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy));
        
        if (search != null && !search.trim().isEmpty() || status != null || priority != null || category != null) {
            return supportRequestRepository.findBySearchAndFilters(search, status, priority, category, pageable);
        }
        
        return supportRequestRepository.findAll(pageable);
    }

    public Optional<SupportRequest> getSupportRequestById(Long id) {
        return supportRequestRepository.findById(id);
    }

    @Transactional
    public SupportRequest createSupportRequest(SupportRequest supportRequest) {
        supportRequest.setCreatedAt(LocalDateTime.now());
        supportRequest.setStatus(SupportStatus.OPEN);
        
        SupportRequest savedRequest = supportRequestRepository.save(supportRequest);
        
        // Send confirmation email to user
        try {
            emailService.sendSupportRequestConfirmation(savedRequest);
        } catch (Exception e) {
            System.err.println("Failed to send support request confirmation: " + e.getMessage());
        }
        
        // Send notification to admin about new support request
        try {
            emailService.sendSupportRequestNotification(savedRequest);
        } catch (Exception e) {
            System.err.println("Failed to send support request notification: " + e.getMessage());
        }
        
        return savedRequest;
    }

    @Transactional
    public SupportRequest updateSupportRequest(Long requestId, SupportRequest updatedRequest) {
        Optional<SupportRequest> requestOpt = supportRequestRepository.findById(requestId);
        if (requestOpt.isPresent()) {
            SupportRequest existingRequest = requestOpt.get();
            
            // Update fields
            if (updatedRequest.getSubject() != null) {
                existingRequest.setSubject(updatedRequest.getSubject());
            }
            if (updatedRequest.getDescription() != null) {
                existingRequest.setDescription(updatedRequest.getDescription());
            }
            if (updatedRequest.getPriority() != null) {
                existingRequest.setPriority(updatedRequest.getPriority());
            }
            if (updatedRequest.getStatus() != null) {
                existingRequest.setStatus(updatedRequest.getStatus());
            }
            if (updatedRequest.getCategory() != null) {
                existingRequest.setCategory(updatedRequest.getCategory());
            }
            if (updatedRequest.getResolution() != null) {
                existingRequest.setResolution(updatedRequest.getResolution());
            }
            
            existingRequest.setUpdatedAt(LocalDateTime.now());
            
            SupportRequest savedRequest = supportRequestRepository.save(existingRequest);
            
            // Send status update notification to user
            try {
                emailService.sendSupportRequestStatusUpdate(savedRequest);
            } catch (Exception e) {
                System.err.println("Failed to send support request status update: " + e.getMessage());
            }
            
            return savedRequest;
        }
        throw new RuntimeException("Support request not found with id: " + requestId);
    }

    @Transactional
    public SupportRequest assignSupportRequest(Long requestId, Long assignedToId) {
        Optional<SupportRequest> requestOpt = supportRequestRepository.findById(requestId);
        Optional<User> userOpt = userService.findById(assignedToId);
        
        if (requestOpt.isPresent() && userOpt.isPresent()) {
            SupportRequest request = requestOpt.get();
            User assignedUser = userOpt.get();
            
            request.setAssignedTo(assignedUser);
            request.setStatus(SupportStatus.IN_PROGRESS);
            request.setUpdatedAt(LocalDateTime.now());
            
            SupportRequest savedRequest = supportRequestRepository.save(request);
            
            // Send assignment notification
            try {
                emailService.sendSupportRequestAssignment(savedRequest);
            } catch (Exception e) {
                System.err.println("Failed to send support request assignment: " + e.getMessage());
            }
            
            return savedRequest;
        }
        throw new RuntimeException("Support request or user not found");
    }

    public Page<SupportRequest> getSupportRequestsByUser(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return supportRequestRepository.findByUserId(userId, pageable);
    }

    public Page<SupportRequest> getSupportRequestsByStatus(SupportStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return supportRequestRepository.findByStatus(status, pageable);
    }

    public Page<SupportRequest> getSupportRequestsByAssignedTo(Long assignedToId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return supportRequestRepository.findByAssignedToId(assignedToId, pageable);
    }

    public long getOpenSupportRequestsCount() {
        return supportRequestRepository.countByStatus(SupportStatus.OPEN);
    }

    public long getInProgressSupportRequestsCount() {
        return supportRequestRepository.countByStatus(SupportStatus.IN_PROGRESS);
    }

    public long getResolvedSupportRequestsCount() {
        return supportRequestRepository.countByStatus(SupportStatus.RESOLVED);
    }

    public long getUrgentOpenSupportRequestsCount() {
        return supportRequestRepository.countByStatusAndPriority(SupportStatus.OPEN, SupportPriority.URGENT);
    }
} 