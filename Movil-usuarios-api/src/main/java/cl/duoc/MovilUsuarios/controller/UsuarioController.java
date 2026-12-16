package cl.duoc.MovilUsuarios.controller;

import cl.duoc.MovilUsuarios.dto.PerfilRequest;
import cl.duoc.MovilUsuarios.model.Usuario;
import cl.duoc.MovilUsuarios.repository.UsuarioRepository;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioRepository usuarios;

    public UsuarioController(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping
    public List<Usuario> listar() {
        return usuarios.findAll();
    }

    @GetMapping("/{id}")
    public Usuario obtener(@PathVariable Long id) {
        return usuarios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "El usuario no existe"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario crear(@Valid @RequestBody Usuario usuario) {
        if (usuarios.existsByUsuarioIgnoreCase(usuario.getUsuario().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese nombre");
        }
        usuario.setId(null);
        usuario.setUsuario(usuario.getUsuario().trim());
        return usuarios.save(usuario);
    }

    @PutMapping("/{id}")
    public Usuario actualizar(@PathVariable Long id, @Valid @RequestBody Usuario datos) {
        Usuario existente = obtener(id);
        String nuevoUsuario = datos.getUsuario().trim();
        boolean cambioNombre = !existente.getUsuario().equalsIgnoreCase(nuevoUsuario);
        if (cambioNombre && usuarios.existsByUsuarioIgnoreCase(nuevoUsuario)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese nombre");
        }
        existente.setNombre(datos.getNombre());
        existente.setRol(datos.getRol());
        existente.setUsuario(nuevoUsuario);
        existente.setClave(datos.getClave());
        return usuarios.save(existente);
    }

    @PutMapping("/{id}/perfil")
    public Usuario actualizarPerfil(@PathVariable Long id, @Valid @RequestBody PerfilRequest solicitud) {
        Usuario existente = obtener(id);
        existente.setNombre(solicitud.nombre().trim());
        if (solicitud.clave() != null && !solicitud.clave().isBlank()) {
            existente.setClave(solicitud.clave());
        }
        return usuarios.save(existente);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        usuarios.delete(obtener(id));
    }
}
