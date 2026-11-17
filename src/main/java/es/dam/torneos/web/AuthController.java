package es.dam.torneos.web;

import java.security.Principal;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    /**
     * Sirve para comprobar las credenciales: la app JavaFX envía usuario y contraseña (HTTP Basic).
     * Sin credenciales válidas, Spring Security responde 401 antes de llegar aquí.
     */
    @PostMapping("/login")
    public Map<String, String> login(Principal principal) {
        return Map.of("usuario", principal.getName());
    }
}
