package com.horizonenergy.backend.service;

import com.horizonenergy.backend.model.Reservation;
import com.horizonenergy.backend.model.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ReservationService {
    
    @Autowired
    private ReservationRepository reservationRepository;
    
    @Autowired
    private EmailService emailService;
    
    public Reservation createReservation(Reservation reservation) {
        Reservation savedReservation = reservationRepository.save(reservation);
        
        // Send email to customer
        sendCustomerEmail(savedReservation);
        
        // Send notification to admin
        sendAdminNotification(savedReservation);
        
        return savedReservation;
    }
    
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }
    
    public Optional<Reservation> getReservationById(Long id) {
        return reservationRepository.findById(id);
    }
    
    public Reservation updateReservation(Long id, Reservation reservationDetails) {
        Optional<Reservation> optionalReservation = reservationRepository.findById(id);
        if (optionalReservation.isPresent()) {
            Reservation reservation = optionalReservation.get();
            reservation.setStatus(reservationDetails.getStatus());
            reservation.setNotes(reservationDetails.getNotes());
            reservation.setUpdatedAt(java.time.LocalDateTime.now());
            return reservationRepository.save(reservation);
        }
        return null;
    }
    
    public List<Reservation> getReservationsByStatus(String status) {
        return reservationRepository.findByStatus(status);
    }
    
    public List<Reservation> getReservationsByProductType(String productType) {
        return reservationRepository.findByProductType(productType);
    }
    
    public List<Reservation> searchReservations(String searchTerm) {
        return reservationRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(searchTerm, searchTerm);
    }
    
    private void sendCustomerEmail(Reservation reservation) {
        String subject = "Product Reservation Confirmation - HORIZOP Energy";
        String htmlContent = generateCustomerEmailTemplate(reservation);
        
        try {
            emailService.sendEmail(reservation.getEmail(), subject, htmlContent);
        } catch (Exception e) {
            System.err.println("Failed to send customer email: " + e.getMessage());
        }
    }
    
    private void sendAdminNotification(Reservation reservation) {
        String subject = "New Product Reservation - " + reservation.getFirstName() + " " + reservation.getLastName();
        String htmlContent = generateAdminEmailTemplate(reservation);
        
        try {
            emailService.sendEmail("admin@horizopenergy.com", subject, htmlContent);
        } catch (Exception e) {
            System.err.println("Failed to send admin notification: " + e.getMessage());
        }
    }
    
    private String generateCustomerEmailTemplate(Reservation reservation) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <title>Reservation Confirmation</title>
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background-color: #1e3a8a; color: white; padding: 20px; text-align: center; }
                    .content { padding: 20px; background-color: #f9f9f9; }
                    .details { background-color: white; padding: 20px; margin: 20px 0; border-radius: 5px; }
                    .footer { text-align: center; padding: 20px; color: #666; }
                    .highlight { color: #f59e0b; font-weight: bold; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>HORIZOP Energy</h1>
                        <h2>Product Reservation Confirmation</h2>
                    </div>
                    <div class="content">
                        <p>Dear <span class="highlight">%s %s</span>,</p>
                        <p>Thank you for your product reservation! We have received your request and our team will review it.</p>
                        
                        <div class="details">
                            <h3>Reservation Details:</h3>
                            <p><strong>Reservation ID:</strong> #%d</p>
                            <p><strong>Product:</strong> %s</p>
                            <p><strong>Product Type:</strong> %s</p>
                            <p><strong>Estimated Price:</strong> €%.2f</p>
                            <p><strong>Contact:</strong> %s %s</p>
                            <p><strong>Email:</strong> %s</p>
                            <p><strong>Phone:</strong> %s</p>
                            <p><strong>Company:</strong> %s</p>
                            <p><strong>Delivery Address:</strong> %s</p>
                            <p><strong>Requested Delivery:</strong> %s</p>
                            <p><strong>Special Requirements:</strong> %s</p>
                        </div>
                        
                        <p>Our team will contact you within <span class="highlight">24 hours</span> to confirm your reservation and discuss next steps.</p>
                        
                        <p>If you have any questions, please don't hesitate to contact us at <span class="highlight">+123 456 7890</span>.</p>
                    </div>
                    <div class="footer">
                        <p>Best regards,<br>The HORIZOP Energy Team</p>
                        <p>© 2024 HORIZOP Energy. All rights reserved.</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(
                reservation.getFirstName(), reservation.getLastName(),
                reservation.getId(),
                reservation.getProductName(),
                reservation.getProductType(),
                reservation.getEstimatedPrice(),
                reservation.getFirstName(), reservation.getLastName(),
                reservation.getEmail(),
                reservation.getPhoneNumber(),
                reservation.getCompanyName(),
                reservation.getDeliveryAddress(),
                reservation.getRequestedDeliveryDate() != null ? reservation.getRequestedDeliveryDate().toString() : "Not specified",
                reservation.getSpecialRequirements() != null ? reservation.getSpecialRequirements() : "None"
            );
    }
    
    private String generateAdminEmailTemplate(Reservation reservation) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <title>New Product Reservation</title>
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background-color: #dc2626; color: white; padding: 20px; text-align: center; }
                    .content { padding: 20px; background-color: #f9f9f9; }
                    .details { background-color: white; padding: 20px; margin: 20px 0; border-radius: 5px; }
                    .footer { text-align: center; padding: 20px; color: #666; }
                    .highlight { color: #dc2626; font-weight: bold; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>New Product Reservation</h1>
                        <h2>Requires Immediate Attention</h2>
                    </div>
                    <div class="content">
                        <p>A new product reservation has been submitted and requires your review.</p>
                        
                        <div class="details">
                            <h3>Reservation Details:</h3>
                            <p><strong>Reservation ID:</strong> #%d</p>
                            <p><strong>Customer:</strong> %s %s</p>
                            <p><strong>Email:</strong> %s</p>
                            <p><strong>Phone:</strong> %s</p>
                            <p><strong>Company:</strong> %s</p>
                            <p><strong>Product:</strong> %s</p>
                            <p><strong>Product Type:</strong> %s</p>
                            <p><strong>Product Variant:</strong> %s</p>
                            <p><strong>Estimated Price:</strong> €%.2f</p>
                            <p><strong>Delivery Address:</strong> %s</p>
                            <p><strong>Requested Delivery:</strong> %s</p>
                            <p><strong>Special Requirements:</strong> %s</p>
                            <p><strong>Submitted:</strong> %s</p>
                        </div>
                        
                        <p>Please review this reservation and contact the customer within 24 hours.</p>
                    </div>
                    <div class="footer">
                        <p>This is an automated notification from the HORIZOP Energy system.</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(
                reservation.getId(),
                reservation.getFirstName(), reservation.getLastName(),
                reservation.getEmail(),
                reservation.getPhoneNumber(),
                reservation.getCompanyName(),
                reservation.getProductName(),
                reservation.getProductType(),
                reservation.getProductVariant() != null ? reservation.getProductVariant() : "Standard",
                reservation.getEstimatedPrice(),
                reservation.getDeliveryAddress(),
                reservation.getRequestedDeliveryDate() != null ? reservation.getRequestedDeliveryDate().toString() : "Not specified",
                reservation.getSpecialRequirements() != null ? reservation.getSpecialRequirements() : "None",
                reservation.getCreatedAt().toString()
            );
    }
} 