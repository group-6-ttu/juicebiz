package com.juicebiz.service;

import com.juicebiz.entity.JuiceOrder;
import com.juicebiz.entity.JuiceOrderStatus;
import com.juicebiz.entity.User;
import com.juicebiz.entity.UserRole;
import com.juicebiz.repository.UserRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Sends all notification emails for JuiceBiz (welcome, order created, payment received, status updates).
 * - Configure Gmail SMTP in application.properties; set juicebiz.mail.enabled=true to send. If disabled, methods no-op.
 * - If send fails (e.g. network), we log and do not throw so the main flow (order, payment, etc.) is not broken.
 * - All public notification methods are @Async: the HTTP response returns immediately and the actual SMTP send runs in a background thread. See LEARNING.md for when each email is sent and how payment email copy depends on order status.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final UserRepository userRepository;

    @Value("${juicebiz.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${juicebiz.mail.from:}")
    private String fromAddress;

    public EmailService(JavaMailSender mailSender, UserRepository userRepository) {
        this.mailSender = mailSender;
        this.userRepository = userRepository;
    }

    /** Send plain-text email. No-op if mail disabled or to is blank. Exceptions are caught and logged. */
    public void sendMail(String to, String subject, String body) {
        if (!mailEnabled || fromAddress == null || fromAddress.isBlank()) return;
        if (to == null || to.isBlank()) return;
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(fromAddress);
            msg.setTo(to.trim());
            msg.setSubject(subject);
            msg.setText(body);
            mailSender.send(msg);
            log.debug("Email sent to {}: {}", to, subject);
        } catch (Exception e) {
            log.warn("Failed to send email to {}: {} - {}", to, subject, e.getMessage());
        }
    }

    /** Send email with CC list. No-op if mail disabled or to is blank. */
    public void sendMailWithCc(String to, String[] cc, String subject, String body) {
        if (!mailEnabled || fromAddress == null || fromAddress.isBlank()) return;
        if (to == null || to.isBlank()) return;
        if (cc == null || cc.length == 0) {
            sendMail(to, subject, body);
            return;
        }
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(to.trim());
            helper.setCc(cc);
            helper.setSubject(subject);
            helper.setText(body, false);
            mailSender.send(msg);
            log.debug("Email sent to {} (cc {}): {}", to, cc.length, subject);
        } catch (MessagingException e) {
            log.warn("Failed to send email with cc to {}: {} - {}", to, subject, e.getMessage());
        }
    }

    private List<String> getAdminEmails() {
        return userRepository.findByRole(UserRole.ADMIN).stream()
                .map(User::getEmail)
                .filter(e -> e != null && !e.isBlank())
                .collect(Collectors.toList());
    }

    // --- Notification helpers (plan matrix). All run async so API responds without waiting for SMTP. ---

    /** 1. Customer creates account: welcome email. */
    @Async
    public void sendWelcome(String toEmail, String fullName) {
        String subject = "Welcome to JuiceBiz";
        String body = "Hi " + (fullName != null ? fullName : "there") + ",\n\nWelcome! You can log in with this email and track your orders at any time.\n\nThanks,\nJuiceBiz";
        sendMail(toEmail, subject, body);
    }

    /** 2. Order created: tell customer to pay half before work starts. */
    @Async
    public void sendOrderCreatedPayHalf(String customerEmail, String orderNumber, BigDecimal totalAmount, String deliveryDate) {
        String total = totalAmount != null ? totalAmount.setScale(2, java.math.RoundingMode.HALF_UP).toString() : "0";
        String subject = "Order #" + orderNumber + " – payment required";
        String body = "Your order #" + orderNumber + " has been placed.\n\nTotal: GHS " + total + "\nDelivery date: " + deliveryDate + "\n\nPlease pay at least 50% of the order total before we can start work. You can pay from your dashboard or order details.\n\nJuiceBiz";
        sendMail(customerEmail, subject, body);
    }

    /** 2b. Order created: notify all admins (CC). */
    @Async
    public void sendOrderCreatedNotifyAdmins(String orderNumber, String customerName, String customerEmail, BigDecimal totalAmount, String deliveryDate) {
        List<String> admins = getAdminEmails();
        if (admins.isEmpty()) return;
        String total = totalAmount != null ? totalAmount.setScale(2, java.math.RoundingMode.HALF_UP).toString() : "0";
        String subject = "New order #" + orderNumber;
        String body = "New juice order received.\n\nOrder #: " + orderNumber + "\nCustomer: " + customerName + " (" + customerEmail + ")\nTotal: GHS " + total + "\nDelivery date: " + deliveryDate + "\n\nJuiceBiz Admin";
        String to = admins.get(0);
        String[] cc = admins.size() > 1 ? admins.subList(1, admins.size()).toArray(new String[0]) : new String[0];
        sendMailWithCc(to, cc, subject, body);
    }

    /**
     * 3a. Customer paid half or more: notify admins. Copy depends on order status
     * (e.g. "work should begin" only when order is still PENDING/PARTIAL_PAID).
     */
    @Async
    public void sendPaymentReceivedNotifyAdmins(String orderNumber, String customerName, JuiceOrderStatus orderStatus) {
        String subject;
        String body;
        if (orderStatus == JuiceOrderStatus.PENDING || orderStatus == JuiceOrderStatus.PARTIAL_PAID) {
            subject = "Order #" + orderNumber + " – work should begin";
            body = "Customer has paid at least 50% for order #" + orderNumber + " (" + customerName + "). You can now start production.\n\nJuiceBiz Admin";
        } else if (orderStatus == JuiceOrderStatus.IN_PRODUCTION) {
            subject = "Order #" + orderNumber + " – payment received";
            body = "Payment received for order #" + orderNumber + " (" + customerName + "). Order is in production.\n\nJuiceBiz Admin";
        } else if (orderStatus == JuiceOrderStatus.READY) {
            subject = "Order #" + orderNumber + " – payment received";
            body = "Payment received for order #" + orderNumber + " (" + customerName + "). Order is ready.\n\nJuiceBiz Admin";
        } else {
            subject = "Order #" + orderNumber + " – payment received";
            body = "Payment received for order #" + orderNumber + " (" + customerName + "). Order status: " + orderStatus + ".\n\nJuiceBiz Admin";
        }
        for (String adminEmail : getAdminEmails()) {
            sendMail(adminEmail, subject, body);
        }
    }

    /**
     * 3b. Customer paid half or more: notify customer. Copy depends on order status
     * (e.g. "work will start soon" only when order is still PENDING/PARTIAL_PAID; not after READY).
     */
    @Async
    public void sendPaymentReceivedNotifyCustomer(String customerEmail, String orderNumber, JuiceOrderStatus orderStatus) {
        String subject;
        String body;
        if (orderStatus == JuiceOrderStatus.PENDING || orderStatus == JuiceOrderStatus.PARTIAL_PAID) {
            subject = "Order #" + orderNumber + " – we're starting work";
            body = "Thank you for your payment. We have received at least 50% for order #" + orderNumber + ". Work will start soon.\n\nJuiceBiz";
        } else if (orderStatus == JuiceOrderStatus.IN_PRODUCTION) {
            subject = "Order #" + orderNumber + " – payment received";
            body = "Thank you for your payment. We've received it for order #" + orderNumber + ", which is currently in production. We'll notify you when it's ready.\n\nJuiceBiz";
        } else if (orderStatus == JuiceOrderStatus.READY) {
            subject = "Order #" + orderNumber + " – payment received";
            body = "Thank you for your payment for order #" + orderNumber + ". Your order is ready.\n\nJuiceBiz";
        } else {
            subject = "Order #" + orderNumber + " – payment received";
            body = "Thank you for your payment for order #" + orderNumber + ".\n\nJuiceBiz";
        }
        sendMail(customerEmail, subject, body);
    }

    /** 4. Admin set status IN_PRODUCTION: notify customer. */
    @Async
    public void sendStatusInProduction(String customerEmail, String orderNumber) {
        String subject = "Order #" + orderNumber + " – in production";
        String body = "Your order #" + orderNumber + " is now in production. We'll notify you when it's ready.\n\nJuiceBiz";
        sendMail(customerEmail, subject, body);
    }

    /** 5. Admin set status READY: tell customer to complete payment or that order is being delivered. */
    @Async
    public void sendStatusReady(String customerEmail, String orderNumber, boolean paidInFull) {
        String subject = "Order #" + orderNumber + " – ready";
        String body = paidInFull
                ? "Your order #" + orderNumber + " is ready and is being delivered. Thank you!\n\nJuiceBiz"
                : "Your order #" + orderNumber + " is ready. Please complete payment before delivery. You can pay from your dashboard or order details.\n\nJuiceBiz";
        sendMail(customerEmail, subject, body);
    }

    /** 6. Admin set status DELIVERED: thank customer. */
    @Async
    public void sendStatusDelivered(String customerEmail, String orderNumber) {
        String subject = "Order #" + orderNumber + " – thank you";
        String body = "Your order #" + orderNumber + " has been delivered. Thank you for patronizing us! We hope to serve you again.\n\nJuiceBiz";
        sendMail(customerEmail, subject, body);
    }
}
