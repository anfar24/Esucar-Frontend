package cl.esucar.tutor.service;

import cl.esucar.tutor.dto.*;
import cl.esucar.tutor.model.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import cl.esucar.tutor.repository.UsuarioRepository;


import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;



@Service
public class AuthService {
    private final UsuarioRepository usuarioRepository;

    private final Map<String, Sesion> sesiones = new HashMap<>();

    private final BCryptPasswordEncoder bCryptPasswordEncoder =
            new BCryptPasswordEncoder();

    public AuthService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public synchronized UsuarioResponse registrar(
            RegistroRequest registro
    ) {
        String correo = registro.getCorreo()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (usuarioRepository.existsByCorreo(correo)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El correo ya está registrado"
            );
        }

        Rol rol;

        if (correo.endsWith("@alumno.esucar.cl")) {
            rol = Rol.ESTUDIANTE;
        } else if (correo.endsWith("@profesor.esucar.cl")) {
            rol = Rol.PROFESOR;
        } else {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El correo no es válido"
            );
        }

        String hash = bCryptPasswordEncoder.encode(
                registro.getPassword()
        );

        Usuario usuario = new Usuario(
                registro.getNombre().trim(),
                correo,
                hash,
                rol
        );

        Usuario guardado = usuarioRepository.save(usuario);

        return new UsuarioResponse(
                guardado.getId(),
                guardado.getNombre(),
                guardado.getCorreo(),
                guardado.getRol()
        );
    }

    public synchronized LoginResponse iniciarSesion(
            LoginRequest login
    ) {
        String correo = login.getCorreo()
                .trim()
                .toLowerCase(Locale.ROOT);

        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Correo o contraseña incorrectos"
                ));

        boolean passwordCorrecta = bCryptPasswordEncoder.matches(
                login.getPassword(),
                usuario.getPasswordHash()
        );

        if (!passwordCorrecta) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Correo o contraseña incorrectos"
            );
        }

        Instant ahora = Instant.now();

        sesiones.entrySet().removeIf(
                entrada -> !ahora.isBefore(
                        entrada.getValue().getVenceEn()
                )
        );

        String token = UUID.randomUUID().toString();

        Instant venceEn = ahora.plus(
                Duration.ofHours(2)
        );

        Sesion sesion = new Sesion(correo, venceEn);

        sesiones.put(token, sesion);

        UsuarioResponse respuesta = new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol()
        );

        return new LoginResponse(token, respuesta);
    }
    public synchronized UsuarioResponse obtenerUsuario(
            String autorizacion
    ) {
        if (autorizacion == null
                || !autorizacion.startsWith("Bearer ")) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Debes iniciar sesión"
            );
        }

        String token = autorizacion.substring(7).trim();

        Sesion sesion = sesiones.get(token);

        if (sesion == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "La sesión no es válida"
            );
        }

        if (!Instant.now().isBefore(sesion.getVenceEn())) {
            sesiones.remove(token);

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "La sesión venció. Inicia sesión nuevamente"
            );
        }

        Usuario usuario = usuarioRepository
                .findByCorreo(sesion.getCorreo())
                .orElse(null);

        if (usuario == null) {
            sesiones.remove(token);

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "La cuenta no está disponible"
            );
        }

        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol()
        );
    }

}
