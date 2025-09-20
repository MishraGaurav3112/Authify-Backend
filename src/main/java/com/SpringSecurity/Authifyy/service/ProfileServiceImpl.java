package com.SpringSecurity.Authifyy.service;

import com.SpringSecurity.Authifyy.Entity.UserEntity;
import com.SpringSecurity.Authifyy.io.ProfileRequest;
import com.SpringSecurity.Authifyy.io.ProfileResponse;
import com.SpringSecurity.Authifyy.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;


@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService{
    

   private final UserRepository userRepository;
   private final PasswordEncoder passwordEncoder;

   private final EmailService emailService;
    
    
    @Override
    public ProfileResponse createProfile(ProfileRequest request) {

        UserEntity newProfile = convertToUserEntity(request);
        if(!userRepository.existsByEmail(request.getEmail())){
            userRepository.save(newProfile);
            return convertToProfileResponse(newProfile);
        }
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Email Already Exist");

        
    }

    @Override
    public ProfileResponse getProfile(String email) {
        UserEntity existingUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not Found" + email));

        return convertToProfileResponse(existingUser);
    }

    @Override
    public void sendResetOtp(String email) {
        UserEntity existinUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User is not Found " + email));

        // Generate 6 Digit Otp

        String otp = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));

        //calculate Expiry time (Current Time 15 min in milliseconds

        long expiryTime = System.currentTimeMillis() + (15 * 60 * 1000);

        //update Profile Entity

        existinUser.setResetOtp(otp);
        existinUser.setResetOtpExpiredAt(expiryTime);

        // save to database
        userRepository.save(existinUser);


        try{
            //Function :  send Reset otp mail

            emailService.sendResetOtpEmail(existinUser.getEmail(),otp, existinUser.getName());


        } catch (Exception e) {
            throw new RuntimeException("Unable to send Email");
        }


    }

    @Override
    public void resetPassword(String email, String otp, String newPassword) {
        UserEntity existinUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User is not Found " + email));

        if(existinUser.getResetOtp() == null || !existinUser.getResetOtp().equals(otp) ){
            throw  new RuntimeException("Invalid Otp");
        }
        if(existinUser.getResetOtpExpiredAt() < System.currentTimeMillis()){
            throw  new RuntimeException("Otp Expired");
        }

        existinUser.setPassword(passwordEncoder.encode(newPassword));

        existinUser.setResetOtp(null);

        existinUser.setResetOtpExpiredAt(0L);

        userRepository.save(existinUser);

    }

    @Override
    public void sendOtp(String email) {
        UserEntity existinUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User is not Found " + email));

        if(existinUser.getIsAccountVerified() != null && existinUser.getIsAccountVerified()){
            return;
        }

        // Generate 6 Digit Otp

        String otp = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));

        //calculate Expiry time (Current Time 24 hrs in milliseconds

        long expiryTime = System.currentTimeMillis() + (24 * 60 * 60 * 1000);

        // update User Entity

        existinUser.setVerifyOtp(otp);
        existinUser.setVerifyOtpExpiredAt(expiryTime);

        // save to Db
        userRepository.save(existinUser);

        try {
           emailService.sendOtpEmail(existinUser.getEmail(),otp,existinUser.getName());
        } catch (Exception e) {
            throw new RuntimeException("Unable To send Email");
        }

    }

    @Override
    public void verifyOtp(String email, String otp) {
        UserEntity existinUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User is not Found " + email));

        if(existinUser.getVerifyOtp() == null || !existinUser.getVerifyOtp().equals(otp)){
            throw new RuntimeException("Invalid Otp");
        }
        if(existinUser.getVerifyOtpExpiredAt() < System.currentTimeMillis()){
            throw  new RuntimeException("Otp Expired");
        }

        existinUser.setIsAccountVerified(true);
        existinUser.setVerifyOtp(null);
        existinUser.setVerifyOtpExpiredAt(0L);

        userRepository.save(existinUser);

    }


    private ProfileResponse convertToProfileResponse(UserEntity newProfile) {
        return ProfileResponse.builder()
                .name(newProfile.getName())
                .userId(newProfile.getUserId())
                .email(newProfile.getEmail())
                .isAccountVerified(newProfile.getIsAccountVerified())
                .build();

    }


    private UserEntity convertToUserEntity(ProfileRequest request) {

        return UserEntity.builder()
                .email(request.getEmail())
                .userId(UUID.randomUUID().toString())
                .name(request.getName())
                .password(passwordEncoder.encode(request.getPassword()))
                .isAccountVerified(false)
                .resetOtpExpiredAt(0L)
                .verifyOtp(null)
                .verifyOtpExpiredAt(0L)
                .resetOtp(null)
                .build();

    }
}
