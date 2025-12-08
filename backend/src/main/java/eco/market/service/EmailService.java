package eco.market.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @org.springframework.beans.factory.annotation.Value("${app.frontend.url}")
    private String frontendUrl;

    public void enviarEmailBienvenida(String email, String nombre, String token) {
        try {
            System.out.println("Intentando enviar email de bienvenida a: " + email);
            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setTo(email);
            mensaje.setSubject("¡Bienvenido a EcoMarket! - Verifica tu cuenta");
            mensaje.setText("Hola " + nombre + ",\n\n" +
                    "¡Bienvenido a EcoMarket! Tu cuenta ha sido creada exitosamente.\n" +
                    "Para activar tu cuenta, por favor haz clic en el siguiente enlace:\n\n" +
                    frontendUrl + "/verify?token=" + token + "\n\n" +
                    "Si no has creado esta cuenta, por favor ignora este mensaje.\n\n" +
                    "Saludos,\nEl equipo de EcoMarket");

            mailSender.send(mensaje);
            System.out.println("Email enviado exitosamente a: " + email);
        } catch (Exception e) {
            System.err.println("ERROR CRÍTICO enviando email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void enviarConfirmacionPedido(String email, String nombre, String numeroPedido) {
        try {
            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setTo(email);
            mensaje.setSubject("Confirmación de Pedido - EcoMarket");
            mensaje.setText("Hola " + nombre + ",\n\n" +
                    "Tu pedido #" + numeroPedido + " ha sido confirmado exitosamente.\n" +
                    "Te notificaremos cuando tu pedido sea enviado.\n\n" +
                    "¡Gracias por tu compra!\n\n" +
                    "Saludos,\nEl equipo de EcoMarket");

            mailSender.send(mensaje);
        } catch (Exception e) {
            System.err.println("Error enviando email: " + e.getMessage());
        }
    }
}