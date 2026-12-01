package sv.edu.udb.clinica.security;

import java.util.Locale;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import sv.edu.udb.clinica.dao.UsuarioDAO;
import sv.edu.udb.clinica.entity.Usuario;

public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioDAO usuarioDAO;

    public CustomUserDetailsService() {
        this.usuarioDAO = new UsuarioDAO();
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        Usuario usuario = usuarioDAO.buscarPorNombreUsuario(username);

        if (usuario == null) {
            throw new UsernameNotFoundException(
                    "Usuario no encontrado: " + username
            );
        }

        String rol = usuario.getRol();

        if (rol == null || rol.trim().isEmpty()) {
            throw new UsernameNotFoundException(
                    "El usuario no tiene un rol asignado"
            );
        }

        rol = rol.trim().toUpperCase(Locale.ROOT);

        /*
         * Evita generar ROLE_ROLE_ADMIN si en la base
         * el rol ya está almacenado con el prefijo ROLE_.
         */
        if (rol.startsWith("ROLE_")) {
            rol = rol.substring(5);
        }

        return User.builder()
                .username(usuario.getNombreUsuario())
                .password(usuario.getClave())
                .roles(rol)
                .disabled(!Boolean.TRUE.equals(usuario.getActivo()))
                .build();
    }
}