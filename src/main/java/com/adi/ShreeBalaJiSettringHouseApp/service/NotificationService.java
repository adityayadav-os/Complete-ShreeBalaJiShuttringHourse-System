package com.adi.ShreeBalaJiSettringHouseApp.service;

import com.adi.ShreeBalaJiSettringHouseApp.entity.CustomerEntity;
import com.adi.ShreeBalaJiSettringHouseApp.entity.NotificationEntity;
import com.adi.ShreeBalaJiSettringHouseApp.entity.RecipientType;
import com.adi.ShreeBalaJiSettringHouseApp.entity.ShopSettingsEntity;
import com.adi.ShreeBalaJiSettringHouseApp.exception.ResourceNotFoundException;
import com.adi.ShreeBalaJiSettringHouseApp.repository.NotificationRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepo notificationRepo;

    @Autowired
    private EmailService emailService;

    @Autowired
    private ShopSettingsService shopSettingsService;

    // Used when a message to the customer needs to carry the shop + admin's
    // full contact details (e.g. delivery confirmation)
    public String getShopAndAdminSignature() {
        ShopSettingsEntity settings = shopSettingsService.getSettings();
        return "Shop: " + settings.getShopName() + " | Admin: " + settings.getAdminName() + " (" + settings.getAdminPhone() + ")";
    }

    // Used for: customer registered / customer logged in
    public void notifyAdmin(String message) {
        NotificationEntity notification = new NotificationEntity();
        notification.setRecipientType(RecipientType.ADMIN);
        notification.setMessage(message);
        notificationRepo.save(notification);

        ShopSettingsEntity settings = shopSettingsService.getSettings();
        emailService.sendEmail(settings.getAdminNotificationEmail(), settings.getShopName() + " - Admin Notification", message);
    }

    // Used for: new material request (only dashboard)
    public void notifyAdminDashboardOnly(String message) {
        NotificationEntity notification = new NotificationEntity();
        notification.setRecipientType(RecipientType.ADMIN);
        notification.setMessage(message);
        notificationRepo.save(notification);
    }

    // Used for: order delivered / request rejected / payment update
    public void notifyCustomer(CustomerEntity customer, String message) {
        NotificationEntity notification = new NotificationEntity();
        notification.setRecipientType(RecipientType.CUSTOMER);
        notification.setCustomerEntity(customer);
        notification.setMessage(message);
        notificationRepo.save(notification);

        if (customer.getEmail() != null) {
            ShopSettingsEntity settings = shopSettingsService.getSettings();
            emailService.sendEmail(customer.getEmail(), settings.getShopName() + " - Notification", message);
        }
    }

    public void sendPaymentNotification(String email, double amountPaid, double balance, String mode) {
        String msg = String.format("We have received a payment of ₹%.2f via %s. Your remaining balance is ₹%.2f.\n\n%s",
                amountPaid, mode, balance, getShopAndAdminSignature());
        if (email != null && !email.isEmpty()) {
            ShopSettingsEntity settings = shopSettingsService.getSettings();
            emailService.sendEmail(email, settings.getShopName() + " - Payment Update", msg);
        }
    }

    public List<NotificationEntity> getAdminNotifications() {
        return notificationRepo.findByRecipientTypeOrderByCreatedAtDesc(RecipientType.ADMIN).stream()
                .filter(n -> !n.getMessage().startsWith("Customer logged in:") && !n.getMessage().startsWith("New customer registered:"))
                .collect(java.util.stream.Collectors.toList());
    }

    public List<NotificationEntity> getCustomerNotifications(CustomerEntity customer) {
        return notificationRepo.findByCustomerEntityOrderByCreatedAtDesc(customer);
    }

    public NotificationEntity markAsRead(Long id) {
        NotificationEntity notification = notificationRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id = " + id));
        notification.setRead(true);
        return notificationRepo.save(notification);
    }
}
