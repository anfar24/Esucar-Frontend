package cl.esucar.tutor.service;

import cl.esucar.tutor.dto.*;
import cl.esucar.tutor.model.Usuario;
import cl.esucar.tutor.repository.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PasswordResetService {
    private static final String MENSAJE =
            "Si el correo está registrado, recibirás instrucciones para recuperar tu contraseña";
    private final UsuarioRepository usuarios;
    private final BCryptPasswordEncoder encoder;
    private final AuthService auth;
    private final PasswordResetDelivery delivery;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();
    // Un código por cuenta. Guardamos SHA-256, nunca el código en texto claro.
    private final Map<Long, Desafio> desafios = new HashMap<>();
    private record Desafio(String hash, String correo, String passwordHash,
                           Instant emitido, Instant vence) { }

    public PasswordResetService(UsuarioRepository usuarios, BCryptPasswordEncoder encoder,
                                AuthService auth, PasswordResetDelivery delivery, Clock clock) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.auth = auth;
        this.delivery = delivery;
        this.clock = clock;
    }

    public synchronized RecuperacionResponse solicitar(RecuperarPasswordRequest datos) {
        delivery.comprobarConfiguracion();
        Instant ahora = clock.instant();
        desafios.entrySet().removeIf(e -> !ahora.isBefore(e.getValue().vence()));
        String correo = datos.correo().trim().toLowerCase(Locale.ROOT);
        Usuario usuario = usuarios.findByCorreo(correo).orElse(null);
        if (usuario == null) return RecuperacionResponse.generica(MENSAJE);
        Desafio anterior = desafios.get(usuario.getId());
        if (anterior != null && ahora.isBefore(anterior.emitido().plusSeconds(60))) {
            return RecuperacionResponse.generica(MENSAJE);
        }
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        desafios.remove(usuario.getId());
        if (delivery.enviar(correo, token)) {
            Instant vence = ahora.plus(Duration.ofMinutes(15));
            desafios.put(usuario.getId(), new Desafio(sha256(token), correo,
                    usuario.getPasswordHash(), ahora, vence));
            if (delivery.simulacion()) {
                return new RecuperacionResponse(
                        "SIMULACIÓN: usa el código de prueba mostrado en la app", token, vence);
            }
        }
        // Misma respuesta incluso si la cuenta no existe o falló la entrega SMTP.
        return RecuperacionResponse.generica(MENSAJE);
    }

    @Transactional
    public synchronized MensajeResponse restablecer(RestablecerPasswordRequest datos) {
        PasswordPolicy.validar(datos.passwordNueva());
        String hash = sha256(datos.token());
        var entrada = desafios.entrySet().stream()
                .filter(e -> e.getValue().hash().equals(hash)).findFirst()
                .orElseThrow(this::codigoInvalido);
        Long id = entrada.getKey();
        Desafio desafio = entrada.getValue();
        if (!clock.instant().isBefore(desafio.vence())) {
            desafios.remove(id);
            throw codigoInvalido();
        }
        Usuario usuario = usuarios.buscarParaActualizar(id).orElse(null);
        if (usuario == null || !usuario.getCorreo().equals(desafio.correo())
                || !usuario.getPasswordHash().equals(desafio.passwordHash())) {
            desafios.remove(id);
            throw codigoInvalido();
        }
        if (encoder.matches(datos.passwordNueva(), usuario.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La contraseña nueva debe ser diferente de la actual");
        }
        usuario.cambiarPasswordHash(encoder.encode(datos.passwordNueva()));
        usuarios.saveAndFlush(usuario);
        desafios.remove(id);
        auth.invalidarSesiones(usuario.getCorreo());
        return new MensajeResponse("Contraseña restablecida. Inicia sesión con tu nueva contraseña");
    }

    private ResponseStatusException codigoInvalido() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "El código no es válido o ya venció. Solicita uno nuevo");
    }

    private String sha256(String texto) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(texto.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no está disponible", e);
        }
    }
}
