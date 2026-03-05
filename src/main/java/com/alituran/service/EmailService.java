package com.alituran.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class EmailService {


    private final JavaMailSender mailSender;


    public void sendPriceDropAlert(String toMail, String productName,
                                   BigDecimal oldPrice,BigDecimal newPrice,String url) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toMail);
        message.setSubject("Price Drop Alert: " + productName);
        message.setFrom("harroverrr@gmail.com");
         String emailText = "Great news!\n\n" +
                "The price of the item you are tracking, '" + productName + "', has just dropped.\n\n" +
                "Previous Price: " + oldPrice + " TL\n" +
                "New Price: " + newPrice + " TL\n\n" +
                "Click the link below to view the item:\n" + url;
         message.setText(emailText);
         mailSender.send(message);
    }


}
