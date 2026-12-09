package cl.esucar.tutor.service;

import cl.esucar.tutor.dto.*;
import cl.esucar.tutor.model.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;


import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;



@Service
public class AuthService {

    private final Map<String, UsuarioResponse> usuarios = new HashMap<>();
    private final Map<String, String> hashes = new HashMap<>();
    private final Map<String, Sesion> sesiones = new HashMap<>();

    private final BCryptPasswordEncoder bCryptPasswordEncoder =
            new BCryptPasswordEncoder();
    private Long siguienteId = 1L;

    public synchronized UsuarioResponse registrar(
            RegistroRequest registro
    ){
        String correo = registro.getCorreo()
                .trim()
                .toLowerCase(Locale.ROOT);

        if(usuarios.containsKey(correo)){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya esta registrado.");

        }
        Rol rol;
        if (correo.endsWith("@alumno.esucar.cl")){
            rol = Rol.ESTUDIANTE;
        }else if (correo.endsWith("@profesor.esucar.cl")){
            rol = Rol.PROFESOR;
        }else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El correo no es valido.");
        }

        String hash = bCryptPasswordEncoder.encode(registro.getPassword());

        UsuarioResponse usuario = new UsuarioResponse(
                siguienteId,
                registro.getNombre().trim(),
                correo,
                rol
        );

        usuarios.put(correo, usuario);
        hashes.put(correo, hash);

        siguienteId++;

        return usuario;
    }

    public synchronized LoginResponse iniciarSesion(
            LoginRequest login
    ) {
        String correo = login.getCorreo()
                .trim()
                .toLowerCase(Locale.ROOT);

        UsuarioResponse usuario = usuarios.get(correo);
        String hashGuardado = hashes.get(correo);

        if (usuario == null || hashGuardado == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Correo o contraseña incorrectos"
            );
        }

        boolean passwordCorrecta = bCryptPasswordEncoder.matches(
                login.getPassword(),
                hashGuardado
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

        return new LoginResponse(token, usuario);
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

        UsuarioResponse usuario = usuarios.get(
                sesion.getCorreo()
        );

        if (usuario == null) {
            sesiones.remove(token);

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "La cuenta no está disponible"
            );
        }

        return usuario;
    }

}
