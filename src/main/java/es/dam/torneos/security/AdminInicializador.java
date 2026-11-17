package es.dam.torneos.security;

import es.dam.torneos.model.Administrador;
import es.dam.torneos.repository.AdministradorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Al arrancar, si no hay ningún administrador, crea el primero con los datos de configuración. */
@Component
public class AdminInicializador implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInicializador.class);

    private final AdministradorRepository repositorio;
    private final PasswordEncoder encoder;
    private final String usuario;
    private final String password;

    public AdminInicializador(AdministradorRepository repositorio,
                              PasswordEncoder encoder,
                              @Value("${app.admin.usuario:admin}") String usuario,
                              @Value("${app.admin.password:cambia_admin}") String password) {
        this.repositorio = repositorio;
        this.encoder = encoder;
        this.usuario = usuario;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (repositorio.count() == 0) {
            repositorio.save(new Administrador(usuario, encoder.encode(password)));
            log.info("Administrador inicial creado: '{}'", usuario);
        }
    }
}
