package cl.duoc.MovilUsuarios.config;

import cl.duoc.MovilUsuarios.model.Usuario;
import cl.duoc.MovilUsuarios.repository.UsuarioRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DatosIniciales implements ApplicationRunner {

    private final UsuarioRepository usuarios;

    public DatosIniciales(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (usuarios.count() > 0) {
            return;
        }
        usuarios.save(new Usuario("Pedro Rojas", "OPERARIO", "operario", "1234"));
        usuarios.save(new Usuario("Carla Soto", "SUPERVISOR", "supervisor", "1234"));
        usuarios.save(new Usuario("Andrés Mena", "JEFATURA", "jefatura", "1234"));
        usuarios.save(new Usuario("Luis Vega", "EMPLEADO", "empleado", "1234"));
    }
}
