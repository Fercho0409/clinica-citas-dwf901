package sv.edu.udb.clinica.dao;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import sv.edu.udb.clinica.modelo.Usuario;
import sv.edu.udb.clinica.util.JPAUtil;

/**
 * Acceso a datos de usuarios.
 *
 * Usa la fabrica comun de JPAUtil en lugar de crear su propio
 * EntityManagerFactory (DT-14): antes se abrian dos fabricas y dos grupos
 * de conexiones contra la misma base.
 */
public class UsuarioDAO {

    /**
     * Devuelve el usuario activo con ese nombre de usuario, o null si no
     * existe. Lo usa CustomUserDetailsService (Spring Security), que se
     * encarga de comparar la contrasena con BCrypt.
     *
     * Un fallo de la base (por ejemplo, MySQL apagado) no se convierte en
     * null: se propaga, para no confundirlo con "usuario inexistente".
     * Spring Security lo atiende como error de autenticacion.
     */
    public Usuario buscarPorNombreUsuario(String username) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createNamedQuery("Usuario.buscarPorNombreUsuario", Usuario.class)
                     .setParameter("usuario", username)
                     .getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }
}
