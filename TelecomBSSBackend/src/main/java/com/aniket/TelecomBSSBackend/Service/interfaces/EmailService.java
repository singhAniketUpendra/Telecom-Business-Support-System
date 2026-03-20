package com.aniket.TelecomBSSBackend.Service.interfaces;

public interface EmailService {
    void sendBillGeneratedEmail(String to, String subject, String body);
}
