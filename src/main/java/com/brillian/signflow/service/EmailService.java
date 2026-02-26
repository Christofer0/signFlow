package com.brillian.signflow.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.brillian.signflow.model.entities.Request;


@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Async
    public void sendStatusChangeEmail(Request request) {

        String email = request.getStudent().getUser().getEmail();
        String status = request.getStatus().name();

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Update Status Request");
        message.setText(
                "Halo,\n\n" +
                "Status request Anda telah berubah menjadi: " + status + "\n\n" +
                "Terima kasih."
        );

        mailSender.send(message);
    }
}


