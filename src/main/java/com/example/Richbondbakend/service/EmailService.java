package com.example.Richbondbakend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender emailSender;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Value("${app.mobile-url:http://localhost:8081}")
    private String mobileUrl;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.company-name:Richbond}")
    private String companyName;

    @Value("${app.support-email:richbondsup@gmail.com}")
    private String supportEmail;

    public void sendPasswordResetEmail(String to, String token) {
        try {
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(companyName + " - Réinitialisation de mot de passe");
            
            // Utilisateur normal → Web (port 4200)
            String resetLink = frontendUrl + "/reset-password?token=" + token;
            String mobileResetLink = mobileUrl + "/reset-password?token=" + token;
            
            String htmlContent = generatePasswordResetEmailHTML(
                "Utilisateur", 
                resetLink, 
                mobileResetLink,
                "24 heures",
                "web" // Type utilisateur
            );
            
            helper.setText(htmlContent, true);
            emailSender.send(message);
            
            System.out.println("✅ Email de reset utilisateur normal envoyé avec succès à: " + to);
            System.out.println("🌐 Lien principal: " + resetLink);
            System.out.println("📱 Lien mobile: " + mobileResetLink);
            
        } catch (MessagingException e) {
            System.err.println("❌ ERREUR SMTP: " + e.getMessage());
            System.err.println("🔍 Détails de l'erreur: " + e.getClass().getSimpleName());
            if (e.getCause() != null) {
                System.err.println("🔍 Cause: " + e.getCause().getMessage());
            }
            throw new RuntimeException("Erreur lors de l'envoi de l'email: " + e.getMessage());
        }
    }

    public void sendSuperviseurPasswordResetEmail(String to, String token, String nom, String prenom) {
        try {
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(companyName + " - Réinitialisation de mot de passe Superviseur");
            
            // Superviseur → Mobile (port 8081) en priorité
            String mobileResetLink = mobileUrl + "/reset-password?token=" + token;
            String webResetLink = frontendUrl + "/reset-password?token=" + token;
            
            String htmlContent = generatePasswordResetEmailHTML(
                prenom + " " + nom, 
                webResetLink, 
                mobileResetLink,
                "24 heures",
                "mobile" // Type utilisateur
            );
            
            helper.setText(htmlContent, true);
            emailSender.send(message);
            
            System.out.println("✅ Email de reset superviseur envoyé avec succès à: " + to);
            System.out.println("📱 Lien principal (mobile): " + mobileResetLink);
            System.out.println("🌐 Lien secondaire (web): " + webResetLink);
            
        } catch (MessagingException e) {
            System.err.println("❌ ERREUR SMTP pour superviseur: " + e.getMessage());
            System.err.println("🔍 Détails de l'erreur: " + e.getClass().getSimpleName());
            if (e.getCause() != null) {
                System.err.println("🔍 Cause: " + e.getCause().getMessage());
            }
            throw new RuntimeException("Erreur d'envoi d'email pour superviseur: " + e.getMessage());
        }
    }

    public void sendMerchandiseurPasswordResetEmail(String to, String token, String nom, String prenom) {
        try {
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(companyName + " - Réinitialisation de mot de passe Merchandiseur");
            
            // Merchandiseur → Mobile (port 8081) en priorité
            String mobileResetLink = mobileUrl + "/reset-password?token=" + token;
            String webResetLink = frontendUrl + "/reset-password?token=" + token;
            
            String htmlContent = generatePasswordResetEmailHTML(
                prenom + " " + nom, 
                webResetLink, 
                mobileResetLink,
                "24 heures",
                "mobile" // Type utilisateur
            );
            
            helper.setText(htmlContent, true);
            emailSender.send(message);
            
            System.out.println("✅ Email de reset merchandiseur envoyé avec succès à: " + to);
            System.out.println("📱 Lien principal (mobile): " + mobileResetLink);
            System.out.println("🌐 Lien secondaire (web): " + webResetLink);
            
        } catch (MessagingException e) {
            System.err.println("❌ ERREUR SMTP pour merchandiseur: " + e.getMessage());
            System.err.println("🔍 Détails de l'erreur: " + e.getClass().getSimpleName());
            if (e.getCause() != null) {
                System.err.println("🔍 Cause: " + e.getCause().getMessage());
            }
            throw new RuntimeException("Erreur lors de l'envoi de l'email merchandiseur: " + e.getMessage());
        }
    }

    private String generatePasswordResetEmailHTML(String nom, String webResetLink, String mobileResetLink, String validite, String userType) {
        String currentDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm"));
        
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>");
        html.append("<html lang=\"fr\">");
        html.append("<head>");
        html.append("<meta charset=\"UTF-8\">");
        html.append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
        html.append("<title>Réinitialisation de mot de passe</title>");
        html.append("<style>");
        html.append("body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }");
        html.append(".container { max-width: 600px; margin: 0 auto; padding: 20px; }");
        html.append(".header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 30px; text-align: center; border-radius: 10px 10px 0 0; }");
        html.append(".content { background: #f9f9f9; padding: 30px; border-radius: 0 0 10px 10px; }");
        html.append(".btn { display: inline-block; padding: 15px 30px; background: #667eea; color: white; text-decoration: none; border-radius: 5px; margin: 20px 0; font-weight: bold; }");
        html.append(".btn:hover { background: #5a6fd8; }");
        html.append(".mobile-btn { background: #28a745; margin-left: 10px; }");
        html.append(".mobile-btn:hover { background: #218838; }");
        html.append(".web-btn { background: #17a2b8; margin-left: 10px; }");
        html.append(".web-btn:hover { background: #138496; }");
        html.append(".footer { text-align: center; margin-top: 30px; padding-top: 20px; border-top: 1px solid #ddd; color: #666; }");
        html.append(".warning { background: #fff3cd; border: 1px solid #ffeaa7; padding: 15px; border-radius: 5px; margin: 20px 0; }");
        html.append(".info { background: #d1ecf1; border: 1px solid #bee5eb; padding: 15px; border-radius: 5px; margin: 20px 0; }");
        html.append(".primary-info { background: #d4edda; border: 1px solid #c3e6cb; padding: 15px; border-radius: 5px; margin: 20px 0; }");
        html.append("</style>");
        html.append("</head>");
        html.append("<body>");
        html.append("<div class=\"container\">");
        html.append("<div class=\"header\">");
        html.append("<h1>🔐 Réinitialisation de mot de passe</h1>");
        html.append("<p>Plateforme ").append(companyName).append("</p>");
        html.append("</div>");
        html.append("<div class=\"content\">");
        html.append("<h2>Bonjour ").append(nom).append(",</h2>");
        html.append("<p>Vous avez demandé la réinitialisation de votre mot de passe sur la plateforme <strong>").append(companyName).append("</strong>.</p>");
        
        // Affichage différent selon le type d'utilisateur
        if ("mobile".equals(userType)) {
            // Superviseur/Merchandiseur → Mobile en priorité
            html.append("<div class=\"primary-info\">");
            html.append("<strong>📱 RECOMMANDÉ - Application Mobile :</strong><br>");
            html.append("<a href=\"").append(mobileResetLink).append("\" class=\"btn mobile-btn\">Réinitialiser sur Mobile</a>");
            html.append("</div>");
            html.append("<div class=\"info\">");
            html.append("<strong>💻 Alternative - Navigateur Web :</strong><br>");
            html.append("<a href=\"").append(webResetLink).append("\" class=\"btn web-btn\">Réinitialiser sur Web</a>");
            html.append("</div>");
        } else {
            // Utilisateur normal → Web en priorité
            html.append("<div class=\"primary-info\">");
            html.append("<strong>💻 RECOMMANDÉ - Navigateur Web :</strong><br>");
            html.append("<a href=\"").append(webResetLink).append("\" class=\"btn web-btn\">Réinitialiser sur Web</a>");
            html.append("</div>");
            html.append("<div class=\"info\">");
            html.append("<strong>📱 Alternative - Application Mobile :</strong><br>");
            html.append("<a href=\"").append(mobileResetLink).append("\" class=\"btn mobile-btn\">Réinitialiser sur Mobile</a>");
            html.append("</div>");
        }
        
        html.append("<div class=\"warning\">");
        html.append("<strong>⚠️ Important :</strong>");
        html.append("<ul>");
        html.append("<li>Ce lien est valable pendant <strong>").append(validite).append("</strong></li>");
        html.append("<li>Ne partagez jamais ce lien avec qui que ce soit</li>");
        html.append("<li>Si vous n'avez pas demandé cette réinitialisation, ignorez cet email</li>");
        html.append("</ul>");
        html.append("</div>");
        html.append("<p><strong>Date de la demande :</strong> ").append(currentDate).append("</p>");
        html.append("<p>Si vous rencontrez des difficultés, contactez notre équipe support :</p>");
        html.append("<p><strong>📧 Support :</strong> <a href=\"mailto:").append(supportEmail).append("\">").append(supportEmail).append("</a></p>");
        html.append("</div>");
        html.append("<div class=\"footer\">");
        html.append("<p>© ").append(LocalDateTime.now().getYear()).append(" ").append(companyName).append(". Tous droits réservés.</p>");
        html.append("<p>Cet email a été envoyé automatiquement, merci de ne pas y répondre.</p>");
        html.append("</div>");
        html.append("</div>");
        html.append("</body>");
        html.append("</html>");
        
        return html.toString();
    }

    // Méthode de fallback pour les clients qui ne supportent pas HTML
    public void sendPasswordResetEmailFallback(String to, String token) {
        try {
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(companyName + " - Réinitialisation de mot de passe");
            
            String resetLink = frontendUrl + "/reset-password?token=" + token;
            String mobileResetLink = mobileUrl + "/reset-password?token=" + token;
            
            StringBuilder textContent = new StringBuilder();
            textContent.append("Bonjour,\n\n");
            textContent.append("Vous avez demandé la réinitialisation de votre mot de passe sur la plateforme ").append(companyName).append(".\n\n");
            textContent.append("LIENS DE RÉINITIALISATION :\n\n");
            textContent.append("💻 Navigateur Web (RECOMMANDÉ) :\n");
            textContent.append(resetLink).append("\n\n");
            textContent.append("📱 Application Mobile :\n");
            textContent.append(mobileResetLink).append("\n\n");
            textContent.append("⚠️ IMPORTANT :\n");
            textContent.append("- Ce lien est valable pendant 24 heures\n");
            textContent.append("- Ne partagez jamais ce lien\n");
            textContent.append("- Si vous n'avez pas demandé cette réinitialisation, ignorez cet email\n\n");
            textContent.append("Support : ").append(supportEmail).append("\n\n");
            textContent.append("Cordialement,\n");
            textContent.append("L'équipe ").append(companyName).append("\n");
            
            helper.setText(textContent.toString(), false);
            emailSender.send(message);
            
        } catch (MessagingException e) {
            System.err.println("❌ ERREUR SMTP fallback: " + e.getMessage());
            throw new RuntimeException("Erreur lors de l'envoi de l'email fallback: " + e.getMessage());
        }
    }
}