package com.horizonenergy.backend.service;

import com.horizonenergy.backend.model.Quote;
import com.horizonenergy.backend.model.QuoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class QuoteService {
    
    @Autowired
    private QuoteRepository quoteRepository;
    
    @Autowired
    private EmailService emailService;
    
    public Quote createQuote(Quote quote) {
        Quote savedQuote = quoteRepository.save(quote);
        
        // Send email to customer
        sendCustomerEmail(savedQuote);
        
        // Send notification to admin
        sendAdminNotification(savedQuote);
        
        return savedQuote;
    }
    
    public List<Quote> getAllQuotes() {
        return quoteRepository.findAll();
    }
    
    public Optional<Quote> getQuoteById(Long id) {
        return quoteRepository.findById(id);
    }
    
    public Quote updateQuote(Long id, Quote quoteDetails) {
        Optional<Quote> optionalQuote = quoteRepository.findById(id);
        if (optionalQuote.isPresent()) {
            Quote quote = optionalQuote.get();
            quote.setStatus(quoteDetails.getStatus());
            quote.setEstimatedPrice(quoteDetails.getEstimatedPrice());
            quote.setNotes(quoteDetails.getNotes());
            quote.setUpdatedAt(java.time.LocalDateTime.now());
            return quoteRepository.save(quote);
        }
        return null;
    }
    
    public List<Quote> getQuotesByStatus(String status) {
        return quoteRepository.findByStatus(status);
    }
    
    public List<Quote> searchQuotes(String searchTerm) {
        return quoteRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(searchTerm, searchTerm);
    }
    
    private void sendCustomerEmail(Quote quote) {
        String subject = "Your Quote Request - HORIZOP Energy";
        String htmlContent = generateCustomerEmailTemplate(quote);
        
        try {
            emailService.sendEmail(quote.getEmail(), subject, htmlContent);
        } catch (Exception e) {
            System.err.println("Failed to send customer email: " + e.getMessage());
        }
    }
    
    private void sendAdminNotification(Quote quote) {
        String subject = "New Quote Request - " + quote.getFirstName() + " " + quote.getLastName();
        String htmlContent = generateAdminEmailTemplate(quote);
        
        try {
            // Send to admin email (you can configure this in application.properties)
            emailService.sendEmail("admin@horizopenergy.com", subject, htmlContent);
        } catch (Exception e) {
            System.err.println("Failed to send admin notification: " + e.getMessage());
        }
    }
    
    private String generateCustomerEmailTemplate(Quote quote) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <title>Quote Request Confirmation</title>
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
                        <h2>Quote Request Confirmation</h2>
                    </div>
                    <div class="content">
                        <p>Dear <span class="highlight">%s %s</span>,</p>
                        <p>Thank you for your quote request! We have received your inquiry and our team will review your requirements.</p>
                        
                        <div class="details">
                            <h3>Your Quote Details:</h3>
                            <p><strong>Quote ID:</strong> #%d</p>
                            <p><strong>Contact:</strong> %s %s</p>
                            <p><strong>Email:</strong> %s</p>
                            <p><strong>Phone:</strong> %s</p>
                            <p><strong>Address:</strong> %s %s, %s</p>
                            <p><strong>Project Type:</strong> %s</p>
                            <p><strong>Number of Cars:</strong> %s</p>
                            <p><strong>Installation Type:</strong> %s</p>
                            <p><strong>Distance to Meter:</strong> %s</p>
                            <p><strong>Dynamic Load Balancing:</strong> %s</p>
                            <p><strong>Wi-Fi Available:</strong> %s</p>
                            <p><strong>Meter Box Type:</strong> %s</p>
                            <p><strong>Additional Remarks:</strong> %s</p>
                        </div>
                        
                        <p>Our specialist will contact you within <span class="highlight">24 hours</span> to discuss your requirements and provide a detailed quote.</p>
                        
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
                quote.getFirstName(), quote.getLastName(),
                quote.getId(),
                quote.getFirstName(), quote.getLastName(),
                quote.getEmail(),
                quote.getPhoneNumber(),
                quote.getHouseNumber(), quote.getPostcode(), quote.getPlaceName(),
                quote.getBusinessOrPrivate(),
                quote.getNumberOfCars(),
                quote.getWallOrPost(),
                quote.getDistanceToMeter(),
                quote.getDynamicLoadBalancing(),
                quote.getHasWifi(),
                quote.getMeterBoxAppearance(),
                quote.getRemarks() != null ? quote.getRemarks() : "None"
            );
    }
    
    private String generateAdminEmailTemplate(Quote quote) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <title>New Quote Request</title>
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
                        <h1>New Quote Request</h1>
                        <h2>Requires Immediate Attention</h2>
                    </div>
                    <div class="content">
                        <p>A new quote request has been submitted and requires your review.</p>
                        
                        <div class="details">
                            <h3>Quote Details:</h3>
                            <p><strong>Quote ID:</strong> #%d</p>
                            <p><strong>Customer:</strong> %s %s</p>
                            <p><strong>Email:</strong> %s</p>
                            <p><strong>Phone:</strong> %s</p>
                            <p><strong>Address:</strong> %s %s, %s</p>
                            <p><strong>Project Type:</strong> %s</p>
                            <p><strong>Number of Cars:</strong> %s</p>
                            <p><strong>Installation Type:</strong> %s</p>
                            <p><strong>Distance to Meter:</strong> %s</p>
                            <p><strong>Dynamic Load Balancing:</strong> %s</p>
                            <p><strong>Wi-Fi Available:</strong> %s</p>
                            <p><strong>Meter Box Type:</strong> %s</p>
                            <p><strong>Additional Remarks:</strong> %s</p>
                            <p><strong>Submitted:</strong> %s</p>
                        </div>
                        
                        <p>Please review this quote request and contact the customer within 24 hours.</p>
                    </div>
                    <div class="footer">
                        <p>This is an automated notification from the HORIZOP Energy system.</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(
                quote.getId(),
                quote.getFirstName(), quote.getLastName(),
                quote.getEmail(),
                quote.getPhoneNumber(),
                quote.getHouseNumber(), quote.getPostcode(), quote.getPlaceName(),
                quote.getBusinessOrPrivate(),
                quote.getNumberOfCars(),
                quote.getWallOrPost(),
                quote.getDistanceToMeter(),
                quote.getDynamicLoadBalancing(),
                quote.getHasWifi(),
                quote.getMeterBoxAppearance(),
                quote.getRemarks() != null ? quote.getRemarks() : "None",
                quote.getCreatedAt().toString()
            );
    }
} 