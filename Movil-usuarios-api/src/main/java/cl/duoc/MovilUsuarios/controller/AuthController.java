package cl.duoc.MovilUsuarios.controller;

import cl.duoc.MovilUsuarios.dto.LoginRequest;
import cl.duoc.MovilUsuarios.dto.RecuperarRequest;
import cl.duoc.MovilUsuarios.dto.RegistroRequest;
import cl.duoc.MovilUsuarios.dto.VerificarRequest;
import cl.duoc.MovilUsuarios.model.Usuario;
import cl.duoc.MovilUsuarios.repository.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioRepository usuarios;

    public AuthController(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @PostMapping("/login")
    public Usuario login(@Valid @RequestBody LoginRequest solicitud) {
        return usuarios.findByUsuarioIgnoreCase(solicitud.usuario().trim())
                .filter(usuario -> usuario.getClave().equals(solicitud.clave()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Usuario o clave incorrectos"));
    }

    @PostMapping("/verificar")
    public Usuario verificar(@Valid @RequestBody VerificarRequest solicitud) {
        return buscarPorIdentidad(solicitud.usuario(), solicitud.nombre());
    }

    @PostMapping("/recuperar")
    public Usuario recuperar(@Valid @RequestBody RecuperarRequest solicitud) {
        Usuario usuario = buscarPorIdentidad(solicitud.usuario(), solicitud.nombre());
        usuario.setClave(solicitud.nuevaClave());
        return usuarios.save(usuario);
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario registro(@Valid @RequestBody RegistroRequest solicitud) {
        String nombreUsuario = solicitud.usuario().trim();
        if (nombreUsuario.length() < 3) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El usuario debe tener al menos 3 caracteres");
        }
        if (usuarios.existsByUsuarioIgnoreCase(nombreUsuario)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese nombre");
        }
        Usuario nuevo = new Usuario(
                solicitud.nombre().trim(),
                solicitud.rol(),
                nombreUsuario,
                solicitud.clave());
        return usuarios.save(nuevo);
    }

    private Usuario buscarPorIdentidad(String nombreUsuario, String nombreCompleto) {
        return usuarios.findByUsuarioIgnoreCase(nombreUsuario.trim())
                .filter(u -> u.getNombre().trim().equalsIgnoreCase(nombreCompleto.trim()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Los datos no coinciden con ninguna cuenta"));
    }
}
