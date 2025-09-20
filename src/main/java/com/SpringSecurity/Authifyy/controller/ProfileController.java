package com.SpringSecurity.Authifyy.controller;


import com.SpringSecurity.Authifyy.io.ProfileRequest;
import com.SpringSecurity.Authifyy.io.ProfileResponse;
import com.SpringSecurity.Authifyy.service.EmailService;
import com.SpringSecurity.Authifyy.service.ProfileService;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ProfileController {

    private  final ProfileService profileService;

    private final EmailService emailService;


    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ProfileResponse register (@RequestBody ProfileRequest request) throws MessagingException {

        ProfileResponse response = profileService.createProfile(request);

        //Function:  Send Wecolme Email

        emailService.sendWelcomeEmail(response.getEmail(), response.getName());

        return response;


    }

    @GetMapping("/test")
    public String test(){
        return " Auth is Working";
    }

    @GetMapping("/profile")
    public ProfileResponse getProfile(@CurrentSecurityContext(expression = "authentication?.name") String email){

       return profileService.getProfile(email);

    }
}
