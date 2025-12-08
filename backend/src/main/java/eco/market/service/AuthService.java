package eco.market.service;

import eco.market.dto.*;
import eco.market.entity.*;
import eco.market.repository.*;
import eco.market.config.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private NotificacionService notificacionService;

    @Autowired
    private EmailService emailService;

    public AuthResponse registrarUsuario(RegistroRequest request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        // Determinar rol (por defecto COMPRADOR)
        String nombreRol = request.getRol() != null && !request.getRol().isEmpty() ? request.getRol().toUpperCase()
                : "COMPRADOR";

        // Validar que sea un rol permitido
        if (!nombreRol.equals("COMPRADOR") && !nombreRol.equals("VENDEDOR") && !nombreRol.equals("ADMIN")) {
            throw new RuntimeException("Rol no válido. Debe ser COMPRADOR, VENDEDOR o ADMIN");
        }

        Rol rolAsignado = rolRepository.findByNombreRol(nombreRol)
                .orElseThrow(() -> new RuntimeException("Rol " + nombreRol + " no encontrado"));

        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre());
        usuario.setApellido(request.getApellido());
        usuario.setEmail(request.getEmail());
        usuario.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        usuario.setTelefono(request.getTelefono());
        usuario.setDireccion(request.getDireccion());
        usuario.setCiudad(request.getCiudad());
        usuario.setPais(request.getPais());
        usuario.setCodigoPostal(request.getCodigoPostal());
        usuario.setRol(rolAsignado);

        // Generar token de verificación
        String verificationToken = java.util.UUID.randomUUID().toString();
        usuario.setVerificationToken(verificationToken);

        usuario = usuarioRepository.save(usuario);

        // Enviar notificación de bienvenida
        notificacionService.crearNotificacion(
                usuario.getUsuarioId(),
                "¡Bienvenido a EcoMarket!",
                "Tu cuenta ha sido creada exitosamente. Por favor verifica tu email.",
                Notificacion.TipoNotificacion.sistema);

        // Enviar email de confirmación con link
        emailService.enviarEmailBienvenida(usuario.getEmail(), usuario.getNombre(), verificationToken);

        String token = jwtUtil.generateToken(usuario.getEmail());

        return new AuthResponse(token, usuario.getUsuarioId(), usuario.getEmail(),
                usuario.getNombre(), usuario.getRol().getNombreRol());
    }

    public AuthResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Credenciales inválidas"));

        if (!passwordEncoder.matches(request.getPassword(), usuario.getPasswordHash())) {
            throw new RuntimeException("Credenciales inválidas");
        }

        if (!usuario.getEstaActivo()) {
            throw new RuntimeException("Cuenta desactivada");
        }

        if (!usuario.getEsVerificado()) {
            throw new RuntimeException("Cuenta no verificada. Por favor revisa tu email.");
        }

        String token = jwtUtil.generateToken(usuario.getEmail());

        return new AuthResponse(token, usuario.getUsuarioId(), usuario.getEmail(),
                usuario.getNombre(), usuario.getRol().getNombreRol());
    }

    public void verificarCuenta(String token) {
        Usuario usuario = usuarioRepository.findByVerificationToken(token)
                .orElseThrow(() -> new RuntimeException("Token de verificación inválido"));

        usuario.setEsVerificado(true);
        usuario.setVerificationToken(null); // Consumir el token
        usuarioRepository.save(usuario);
    }
}