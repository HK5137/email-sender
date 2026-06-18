package com.emailsender.controller;

import com.emailsender.model.EmailRequest;
import com.emailsender.model.EmailSummary;
import com.emailsender.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class EmailController {

    @Autowired
    private EmailService emailService;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("emailRequest", new EmailRequest());
        return "index";
    }

    @PostMapping("/send")
    public String sendEmails(@ModelAttribute EmailRequest emailRequest, Model model) {
        // Run the email sending service
        EmailSummary summary = emailService.sendEmails(emailRequest);
        
        // Expose both the results summary and the original request (for preserving form data)
        model.addAttribute("summary", summary);
        
        // Remove attachment from the request we pass back to avoid issues re-rendering multi-part files
        EmailRequest preservedRequest = new EmailRequest();
        preservedRequest.setRecipients(emailRequest.getRecipients());
        preservedRequest.setSubject(emailRequest.getSubject());
        preservedRequest.setBody(emailRequest.getBody());
        
        model.addAttribute("emailRequest", preservedRequest);
        
        return "index";
    }
}
