package com.mikheil.lore.service.mail;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MailService {
    private final JavaMailSender javaMailSender;

    @Value("${spring.mail.properties.mail.smtp.from}")
    private String fromMail;

    public void sendResetOtpMail(String toMail, String otp){
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromMail);
        message.setTo(toMail);
        message.setSubject("Password Reset");
        message.setText("Your Code for resetting password is: " + otp + "/n Use this code to proceed with preset." );
        javaMailSender.send(message);
    }

    public void sendVerificationOtpMail(String toMail, String name, String otp){
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromMail);
        message.setTo(toMail);
        message.setSubject("Welcome to our DarkSouls");
        message.setText("Greetings, " + name +
                ", the way I see it, our fates appear to be intertwined!\n" +
                "In a land brimming with Hollows, could that really be mere chance?\n" +
                "So, what do you say? Why not verify your account with this code: " + otp + "\n And help one another on this lonely journey?\n");
        javaMailSender.send(message);
    }
}
