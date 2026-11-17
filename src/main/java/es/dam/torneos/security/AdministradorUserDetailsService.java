package es.dam.torneos.security;

import es.dam.torneos.repository.AdministradorRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** Busca al administrador en la base de datos para que Spring Security compruebe su contraseña. */
@Service
public class AdministradorUserDetailsService implements UserDetailsService {

    private final AdministradorRepository repositorio;

    public AdministradorUserDetailsService(AdministradorRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public UserDetails loadUserByUsername(String usuario) throws UsernameNotFoundException {
        return repositorio.findByUsuario(usuario)
                .map(a -> User.withUsername(a.getUsuario())
                        .password(a.getPasswordHash())
                        .roles("ADMIN")
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + usuario));
    }
}
