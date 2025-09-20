package com.SpringSecurity.Authifyy.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.hibernate.sql.Template;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    private final TemplateEngine templateEngine;

    @Value("${spring.mail.properties.mail.smtp.from}")
    private String fromMail;

//    public void sendWelcomeEmail(String tomail, String name){
//
//        SimpleMailMessage message = new SimpleMailMessage();
//
//        message.setFrom(fromMail);
//        message.setTo(tomail);
//        message.setText("Hello "+name+",\n\n Thanks for registering with us!\n\nRegards, \n Authify Team  ");
//
//        mailSender.send(message);
//
//    }

//    public void sendResetOtpEmail(String toEmail,  String otp){
//
//        SimpleMailMessage message = new SimpleMailMessage();
//
//        message.setFrom(fromMail);
//        message.setTo(toEmail);
//        message.setSubject("Password Reset OTP");
//        message.setText("Your Otp For Reseting Your Password is " + otp + " Use This Otp To Proceed With Reset Your  Password Within  15 Minutes");
//        mailSender.send(message);
//    }
//
//    public void sentOtpEmail(String toEmail, String otp){
//
//        SimpleMailMessage message = new SimpleMailMessage();
//        message.setFrom(fromMail);
//        message.setTo(toEmail);
//        message.setSubject("Acooutnt  verification OTP");
//        message.setText("Your Otp  " + otp + " Use This Otp To verify your Accounts");
//        mailSender.send(message);
//
//
//    }


    public void sendWelcomeEmail(String toEmail, String name) throws MessagingException {
        Context context = new Context();
        context.setVariable("name", name);

        String process = templateEngine.process("welcome-email", context);

        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);

        helper.setFrom(fromMail);
        helper.setTo(toEmail);
        helper.setSubject("🎉 Welcome to Authify!");
        helper.setText(process, true);

        mailSender.send(mimeMessage);
    }


    public void sendOtpEmail(String toEmail, String otp, String name) throws MessagingException {
        Context context = new Context();
        context.setVariable("name", name);
        context.setVariable("otp", otp);

        String process = templateEngine.process("verify-email", context);

        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);

        helper.setFrom(fromMail);
        helper.setTo(toEmail);
        helper.setSubject("Account Verification OTP");
        helper.setText(process, true);

        mailSender.send(mimeMessage);
    }

    public void sendResetOtpEmail(String toEmail, String otp, String name) throws MessagingException {
        Context context = new Context();
        context.setVariable("name", name);
        context.setVariable("otp", otp);

        String process = templateEngine.process("password-reset-email", context);

        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);

        helper.setFrom(fromMail);
        helper.setTo(toEmail);
        helper.setSubject("Password Reset Request");
        helper.setText(process, true);

        mailSender.send(mimeMessage);
    }



}
