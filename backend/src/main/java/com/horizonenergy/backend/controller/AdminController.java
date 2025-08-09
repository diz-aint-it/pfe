package com.horizonenergy.backend.controller;

import com.horizonenergy.backend.model.User;
import com.horizonenergy.backend.model.Product;
import com.horizonenergy.backend.model.Order;
import com.horizonenergy.backend.model.OrderStatus;
import com.horizonenergy.backend.model.Quote;
import com.horizonenergy.backend.model.Reservation;
import com.horizonenergy.backend.service.UserService;
import com.horizonenergy.backend.service.ProductService;
import com.horizonenergy.backend.service.OrderService;
import com.horizonenergy.backend.service.QuoteService;
import com.horizonenergy.backend.service.ReservationService;
import com.horizonenergy.backend.service.CommentService;
import com.horizonenergy.backend.service.SupportRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalDateTime;
import com.horizonenergy.backend.model.Role;
import com.horizonenergy.backend.model.ShippingType;
import com.horizonenergy.backend.model.SupportRequest;
import com.horizonenergy.backend.model.SupportPriority;
import com.horizonenergy.backend.model.SupportCategory;
import java.util.Arrays;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private QuoteService quoteService;

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private SupportRequestService supportRequestService;

    // Dashboard Statistics
    @GetMapping("/dashboard/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            
            // Mock data for demonstration
            stats.put("totalUsers", 15);
            stats.put("totalOrders", 8);
            stats.put("totalProducts", 7);
            stats.put("totalQuotes", 12);
            stats.put("totalReservations", 5);
            stats.put("totalComments", 23);
            stats.put("totalSupportRequests", 9);
            stats.put("totalRevenue", 15499.97); // Sum of completed orders
            stats.put("pendingOrders", 3);
            stats.put("pendingQuotes", 4);
            stats.put("pendingReservations", 2);
            stats.put("pendingComments", 7);
            stats.put("openSupportRequests", 5);
            stats.put("lowStockProducts", 2);
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to get dashboard stats: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // User Management
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        try {
            // Mock data for demonstration
            List<User> mockUsers = new ArrayList<>();
            
            // Admin users
            User admin1 = new User();
            admin1.setId(1L);
            admin1.setFirstName("Admin");
            admin1.setLastName("User");
            admin1.setEmail("admin@horizopenergy.com");
            admin1.setCompanyName("Horizop Energy");
            admin1.setRole(Role.ADMIN);
            admin1.setEmailVerified(true);
            mockUsers.add(admin1);
            
            // Installers
            User installer1 = new User();
            installer1.setId(2L);
            installer1.setFirstName("John");
            installer1.setLastName("Smith");
            installer1.setEmail("john.smith@installer.com");
            installer1.setCompanyName("Smith Electrical Services");
            installer1.setRole(Role.INSTALLER);
            installer1.setInstallerCertificationNumber("CERT-001");
            installer1.setPrimaryServiceArea("London");
            installer1.setYearsOfExperience(8);
            installer1.setEmailVerified(true);
            mockUsers.add(installer1);
            
            User installer2 = new User();
            installer2.setId(3L);
            installer2.setFirstName("Sarah");
            installer2.setLastName("Johnson");
            installer2.setEmail("sarah.johnson@evinstall.com");
            installer2.setCompanyName("EV Install Pro");
            installer2.setRole(Role.INSTALLER);
            installer2.setInstallerCertificationNumber("CERT-002");
            installer2.setPrimaryServiceArea("Manchester");
            installer2.setYearsOfExperience(5);
            installer2.setEmailVerified(true);
            mockUsers.add(installer2);
            
            // Distributors
            User distributor1 = new User();
            distributor1.setId(4L);
            distributor1.setFirstName("Michael");
            distributor1.setLastName("Brown");
            distributor1.setEmail("michael.brown@distributor.com");
            distributor1.setCompanyName("Brown Energy Solutions");
            distributor1.setRole(Role.DISTRIBUTOR);
            distributor1.setPrimaryDistributionRegion("North West");
            distributor1.setEstimatedAnnualSalesVolume("£500,000 - £1,000,000");
            distributor1.setNumberOfActiveClients(45);
            distributor1.setEmailVerified(true);
            mockUsers.add(distributor1);
            
            User distributor2 = new User();
            distributor2.setId(5L);
            distributor2.setFirstName("Emma");
            distributor2.setLastName("Wilson");
            distributor2.setEmail("emma.wilson@energypro.com");
            distributor2.setCompanyName("Energy Pro Distribution");
            distributor2.setRole(Role.DISTRIBUTOR);
            distributor2.setPrimaryDistributionRegion("South East");
            distributor2.setEstimatedAnnualSalesVolume("£1,000,000 - £2,000,000");
            distributor2.setNumberOfActiveClients(78);
            distributor2.setEmailVerified(true);
            mockUsers.add(distributor2);
            
            // Financial Customers
            User customer1 = new User();
            customer1.setId(6L);
            customer1.setFirstName("David");
            customer1.setLastName("Taylor");
            customer1.setEmail("david.taylor@business.com");
            customer1.setCompanyName("Taylor Enterprises");
            customer1.setRole(Role.FINANCIAL_CUSTOMER);
            customer1.setAreaOfInterest("Commercial EV Charging");
            customer1.setEstimatedInvestmentCapital("£50,000 - £100,000");
            customer1.setPreferredContactMethod("Email");
            customer1.setEmailVerified(true);
            mockUsers.add(customer1);
            
            User customer2 = new User();
            customer2.setId(7L);
            customer2.setFirstName("Lisa");
            customer2.setLastName("Anderson");
            customer2.setEmail("lisa.anderson@retail.com");
            customer2.setCompanyName("Anderson Retail Group");
            customer2.setRole(Role.FINANCIAL_CUSTOMER);
            customer2.setAreaOfInterest("Retail EV Infrastructure");
            customer2.setEstimatedInvestmentCapital("£100,000 - £250,000");
            customer2.setPreferredContactMethod("Phone");
            customer2.setEmailVerified(true);
            mockUsers.add(customer2);
            
            // Pending verification users
            User pending1 = new User();
            pending1.setId(8L);
            pending1.setFirstName("Robert");
            pending1.setLastName("Davis");
            pending1.setEmail("robert.davis@newinstaller.com");
            pending1.setCompanyName("Davis Electrical");
            pending1.setRole(Role.INSTALLER);
            pending1.setInstallerCertificationNumber("CERT-003");
            pending1.setPrimaryServiceArea("Birmingham");
            pending1.setYearsOfExperience(3);
            pending1.setEmailVerified(false);
            mockUsers.add(pending1);
            
            return ResponseEntity.ok(mockUsers);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        try {
            Optional<User> user = userService.findById(id);
            return user.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody User updatedUser) {
        try {
            User savedUser = userService.updateUser(id, updatedUser);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "User updated successfully");
            response.put("user", savedUser);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to update user: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "User deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to delete user: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Product Management
    @GetMapping("/products")
    public ResponseEntity<List<Product>> getAllProducts() {
        try {
            List<Product> products = productService.getAllActiveProducts();
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        try {
            Optional<Product> product = productService.getProductById(id);
            return product.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Order Management
    @GetMapping("/orders")
    public ResponseEntity<List<Order>> getAllOrders() {
        try {
            // Mock data for demonstration
            List<Order> mockOrders = new ArrayList<>();
            
            // Create mock users for orders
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
            
            // Completed orders
            Order order1 = new Order();
            order1.setId(1L);
            order1.setUser(customer1);
            order1.setTotalAmount(new BigDecimal("649.00"));
            order1.setStatus(OrderStatus.DELIVERED);
            order1.setPaymentStatus("COMPLETED");
            order1.setShippingAddress("123 Business St, London");
            order1.setShippingCity("London");
            order1.setShippingState("England");
            order1.setShippingZipCode("SW1A 1AA");
            order1.setShippingCountry("UK");
            order1.setShippingType(ShippingType.STANDARD);
            order1.setShippingCost(new BigDecimal("15.00"));
            order1.setPaymentMethod("Credit Card");
            order1.setTrackingNumber("TRK001234");
            order1.setCreatedAt(LocalDateTime.parse("2024-01-15T10:30:00"));
            mockOrders.add(order1);
            
            Order order2 = new Order();
            order2.setId(2L);
            order2.setUser(customer2);
            order2.setTotalAmount(new BigDecimal("899.99"));
            order2.setStatus(OrderStatus.DELIVERED);
            order2.setPaymentStatus("COMPLETED");
            order2.setShippingAddress("456 Retail Ave, Manchester");
            order2.setShippingCity("Manchester");
            order2.setShippingState("England");
            order2.setShippingZipCode("M1 1AA");
            order2.setShippingCountry("UK");
            order2.setShippingType(ShippingType.EXPRESS);
            order2.setShippingCost(new BigDecimal("35.00"));
            order2.setPaymentMethod("PayPal");
            order2.setTrackingNumber("TRK001235");
            order2.setCreatedAt(LocalDateTime.parse("2024-01-20T14:15:00"));
            mockOrders.add(order2);
            
            Order order3 = new Order();
            order3.setId(3L);
            order3.setUser(customer1);
            order3.setTotalAmount(new BigDecimal("199.99"));
            order3.setStatus(OrderStatus.SHIPPED);
            order3.setPaymentStatus("COMPLETED");
            order3.setShippingAddress("123 Business St, London");
            order3.setShippingCity("London");
            order3.setShippingState("England");
            order3.setShippingZipCode("SW1A 1AA");
            order3.setShippingCountry("UK");
            order3.setShippingType(ShippingType.STANDARD);
            order3.setShippingCost(new BigDecimal("10.00"));
            order3.setPaymentMethod("Credit Card");
            order3.setTrackingNumber("TRK001236");
            order3.setCreatedAt(LocalDateTime.parse("2024-02-01T09:45:00"));
            mockOrders.add(order3);
            
            Order order4 = new Order();
            order4.setId(4L);
            order4.setUser(customer2);
            order4.setTotalAmount(new BigDecimal("249.99"));
            order4.setStatus(OrderStatus.CONFIRMED);
            order4.setPaymentStatus("COMPLETED");
            order4.setShippingAddress("456 Retail Ave, Manchester");
            order4.setShippingCity("Manchester");
            order4.setShippingState("England");
            order4.setShippingZipCode("M1 1AA");
            order4.setShippingCountry("UK");
            order4.setShippingType(ShippingType.STANDARD);
            order4.setShippingCost(new BigDecimal("10.00"));
            order4.setPaymentMethod("Bank Transfer");
            order4.setCreatedAt(LocalDateTime.parse("2024-02-05T16:20:00"));
            mockOrders.add(order4);
            
            Order order5 = new Order();
            order5.setId(5L);
            order5.setUser(customer1);
            order5.setTotalAmount(new BigDecimal("299.99"));
            order5.setStatus(OrderStatus.PENDING);
            order5.setPaymentStatus("PENDING");
            order5.setShippingAddress("123 Business St, London");
            order5.setShippingCity("London");
            order5.setShippingState("England");
            order5.setShippingZipCode("SW1A 1AA");
            order5.setShippingCountry("UK");
            order5.setShippingType(ShippingType.EXPRESS);
            order5.setShippingCost(new BigDecimal("25.00"));
            order5.setPaymentMethod("Credit Card");
            order5.setCreatedAt(LocalDateTime.parse("2024-02-10T11:30:00"));
            mockOrders.add(order5);
            
            return ResponseEntity.ok(mockOrders);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        try {
            Optional<Order> order = orderService.getOrderById(id);
            return order.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/orders/{id}/status")
    public ResponseEntity<?> updateOrderStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String status = request.get("status");
            if (status == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Status is required");
                return ResponseEntity.badRequest().body(error);
            }

            OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
            Order updatedOrder = orderService.updateOrderStatus(id, orderStatus);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Order status updated successfully");
            response.put("order", updatedOrder);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to update order status: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Payment Status Management
    @PutMapping("/orders/{id}/payment-status")
    public ResponseEntity<?> updatePaymentStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String paymentStatus = request.get("paymentStatus");
            if (paymentStatus == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Payment status is required");
                return ResponseEntity.badRequest().body(error);
            }

            // Mock order update
            Order mockOrder = new Order();
            mockOrder.setId(id);
            mockOrder.setPaymentStatus(paymentStatus);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Payment status updated successfully");
            response.put("order", mockOrder);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to update payment status: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Quote Management
    @GetMapping("/quotes")
    public ResponseEntity<List<Quote>> getAllQuotes() {
        try {
            // Mock data for demonstration
            List<Quote> mockQuotes = new ArrayList<>();
            
            Quote quote1 = new Quote();
            quote1.setId(1L);
            quote1.setFirstName("James");
            quote1.setLastName("Wilson");
            quote1.setEmail("james.wilson@business.com");
            quote1.setPhoneNumber("+44 20 7123 4567");
            quote1.setPostcode("SW1A 1AA");
            quote1.setHouseNumber("123");
            quote1.setPlaceName("London");
            quote1.setBusinessOrPrivate("Business");
            quote1.setWallOrPost("Wall");
            quote1.setDynamicLoadBalancing("Yes");
            quote1.setNumberOfCars("3");
            quote1.setDistanceToMeter("15m");
            quote1.setMeterBoxAppearance("Modern");
            quote1.setHasWifi("Yes");
            quote1.setStatus("PENDING");
            quote1.setEstimatedPrice("£2,500");
            quote1.setCreatedAt(LocalDateTime.parse("2024-01-10T09:00:00"));
            mockQuotes.add(quote1);
            
            Quote quote2 = new Quote();
            quote2.setId(2L);
            quote2.setFirstName("Emma");
            quote2.setLastName("Thompson");
            quote2.setEmail("emma.thompson@retail.com");
            quote2.setPhoneNumber("+44 161 234 5678");
            quote2.setPostcode("M1 1AA");
            quote2.setHouseNumber("456");
            quote2.setPlaceName("Manchester");
            quote2.setBusinessOrPrivate("Business");
            quote2.setWallOrPost("Post");
            quote2.setDynamicLoadBalancing("No");
            quote2.setNumberOfCars("5");
            quote2.setDistanceToMeter("25m");
            quote2.setMeterBoxAppearance("Traditional");
            quote2.setHasWifi("Yes");
            quote2.setStatus("APPROVED");
            quote2.setEstimatedPrice("£4,200");
            quote2.setCreatedAt(LocalDateTime.parse("2024-01-15T14:30:00"));
            mockQuotes.add(quote2);
            
            Quote quote3 = new Quote();
            quote3.setId(3L);
            quote3.setFirstName("Michael");
            quote3.setLastName("Brown");
            quote3.setEmail("michael.brown@hotel.com");
            quote3.setPhoneNumber("+44 121 345 6789");
            quote3.setPostcode("B1 1AA");
            quote3.setHouseNumber("789");
            quote3.setPlaceName("Birmingham");
            quote3.setBusinessOrPrivate("Business");
            quote3.setWallOrPost("Wall");
            quote3.setDynamicLoadBalancing("Yes");
            quote3.setNumberOfCars("8");
            quote3.setDistanceToMeter("30m");
            quote3.setMeterBoxAppearance("Modern");
            quote3.setHasWifi("Yes");
            quote3.setStatus("PENDING");
            quote3.setEstimatedPrice("£6,800");
            quote3.setCreatedAt(LocalDateTime.parse("2024-01-20T11:15:00"));
            mockQuotes.add(quote3);
            
            return ResponseEntity.ok(mockQuotes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/quotes/{id}")
    public ResponseEntity<Quote> getQuoteById(@PathVariable Long id) {
        try {
            Optional<Quote> quote = quoteService.getQuoteById(id);
            return quote.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/quotes/{id}")
    public ResponseEntity<?> updateQuote(@PathVariable Long id, @RequestBody Quote updatedQuote) {
        try {
            Quote savedQuote = quoteService.updateQuote(id, updatedQuote);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Quote updated successfully");
            response.put("quote", savedQuote);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to update quote: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Reservation Management
    @GetMapping("/reservations")
    public ResponseEntity<List<Reservation>> getAllReservations() {
        try {
            // Mock data for demonstration
            List<Reservation> mockReservations = new ArrayList<>();
            
            Reservation reservation1 = new Reservation();
            reservation1.setId(1L);
            reservation1.setFirstName("Sarah");
            reservation1.setLastName("Johnson");
            reservation1.setEmail("sarah.johnson@business.com");
            reservation1.setPhoneNumber("+44 20 7123 4567");
            reservation1.setCompanyName("Johnson Enterprises");
            reservation1.setProductName("HORIZOP SmartPlug");
            reservation1.setProductType("SMART_PLUG");
            reservation1.setEstimatedPrice(649.00);
            reservation1.setStatus("PENDING");
            reservation1.setRequestedDeliveryDate(LocalDateTime.parse("2024-03-15T00:00:00"));
            reservation1.setDeliveryAddress("123 Business St, London, SW1A 1AA");
            reservation1.setSpecialRequirements("Installation required");
            reservation1.setCreatedAt(LocalDateTime.parse("2024-02-01T10:00:00"));
            mockReservations.add(reservation1);
            
            Reservation reservation2 = new Reservation();
            reservation2.setId(2L);
            reservation2.setFirstName("David");
            reservation2.setLastName("Miller");
            reservation2.setEmail("david.miller@retail.com");
            reservation2.setPhoneNumber("+44 161 234 5678");
            reservation2.setCompanyName("Miller Retail Group");
            reservation2.setProductName("HORIZOP FastPlug DC Charger");
            reservation2.setProductType("FAST_PLUG");
            reservation2.setEstimatedPrice(129999.00);
            reservation2.setStatus("CONFIRMED");
            reservation2.setRequestedDeliveryDate(LocalDateTime.parse("2024-04-01T00:00:00"));
            reservation2.setDeliveryAddress("456 Retail Ave, Manchester, M1 1AA");
            reservation2.setSpecialRequirements("Professional installation and training required");
            reservation2.setCreatedAt(LocalDateTime.parse("2024-02-05T14:30:00"));
            mockReservations.add(reservation2);
            
            Reservation reservation3 = new Reservation();
            reservation3.setId(3L);
            reservation3.setFirstName("Emma");
            reservation3.setLastName("Wilson");
            reservation3.setEmail("emma.wilson@hotel.com");
            reservation3.setPhoneNumber("+44 121 345 6789");
            reservation3.setCompanyName("Wilson Hotel Chain");
            reservation3.setProductName("HORIZOP Mobile Charger");
            reservation3.setProductType("MOBILE_CHARGER");
            reservation3.setEstimatedPrice(899.99);
            reservation3.setStatus("PENDING");
            reservation3.setRequestedDeliveryDate(LocalDateTime.parse("2024-03-20T00:00:00"));
            reservation3.setDeliveryAddress("789 Hotel St, Birmingham, B1 1AA");
            reservation3.setSpecialRequirements("Multiple units needed");
            reservation3.setCreatedAt(LocalDateTime.parse("2024-02-10T09:15:00"));
            mockReservations.add(reservation3);
            
            return ResponseEntity.ok(mockReservations);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/reservations/{id}")
    public ResponseEntity<Reservation> getReservationById(@PathVariable Long id) {
        try {
            Optional<Reservation> reservation = reservationService.getReservationById(id);
            return reservation.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/reservations/{id}")
    public ResponseEntity<?> updateReservation(@PathVariable Long id, @RequestBody Reservation updatedReservation) {
        try {
            Reservation savedReservation = reservationService.updateReservation(id, updatedReservation);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Reservation updated successfully");
            response.put("reservation", savedReservation);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to update reservation: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Notification endpoints
    @PostMapping("/notifications/send")
    public ResponseEntity<?> sendNotification(@RequestBody Map<String, Object> request) {
        try {
            // In a real implementation, you'd have a notification service
            Map<String, String> response = new HashMap<>();
            response.put("message", "Notification sent successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to send notification: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/notifications/bulk-send")
    public ResponseEntity<?> sendBulkNotification(@RequestBody Map<String, Object> request) {
        try {
            // In a real implementation, you'd have a notification service
            Map<String, String> response = new HashMap<>();
            response.put("message", "Bulk notifications sent successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to send bulk notifications: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Support Request Priority and Category Updates
    @PutMapping("/support-requests/{id}/priority")
    public ResponseEntity<?> updateSupportRequestPriority(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String priority = request.get("priority");
            if (priority == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Priority is required");
                return ResponseEntity.badRequest().body(error);
            }

            // Mock support request update
            SupportRequest mockRequest = new SupportRequest();
            mockRequest.setId(id);
            mockRequest.setPriority(SupportPriority.valueOf(priority.toUpperCase()));
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Priority updated successfully");
            response.put("supportRequest", mockRequest);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to update priority: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/support-requests/{id}/category")
    public ResponseEntity<?> updateSupportRequestCategory(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String category = request.get("category");
            if (category == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Category is required");
                return ResponseEntity.badRequest().body(error);
            }

            // Mock support request update
            SupportRequest mockRequest = new SupportRequest();
            mockRequest.setId(id);
            mockRequest.setCategory(SupportCategory.valueOf(category.toUpperCase()));
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Category updated successfully");
            response.put("supportRequest", mockRequest);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to update category: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Enhanced Dashboard Statistics
    @GetMapping("/dashboard/enhanced-stats")
    public ResponseEntity<Map<String, Object>> getEnhancedDashboardStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            
            // Enhanced mock data
            stats.put("totalUsers", 15);
            stats.put("totalOrders", 8);
            stats.put("totalProducts", 7);
            stats.put("totalQuotes", 12);
            stats.put("totalReservations", 5);
            stats.put("totalComments", 23);
            stats.put("totalSupportRequests", 9);
            stats.put("totalRevenue", 15499.97);
            stats.put("pendingOrders", 3);
            stats.put("pendingQuotes", 4);
            stats.put("pendingReservations", 2);
            stats.put("pendingComments", 7);
            stats.put("openSupportRequests", 5);
            stats.put("lowStockProducts", 2);
            
            // Additional statistics
            stats.put("monthlyRevenue", 12450.00);
            stats.put("monthlyOrders", 45);
            stats.put("monthlyUsers", 23);
            stats.put("averageOrderValue", 275.55);
            stats.put("topSellingProducts", Arrays.asList("SmartPlug", "FastPlug", "Mobile Charger"));
            stats.put("recentActivity", Arrays.asList(
                "New order #1234 received",
                "Support ticket #567 resolved",
                "New user registration",
                "Product stock updated"
            ));
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to get enhanced dashboard stats: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
} 