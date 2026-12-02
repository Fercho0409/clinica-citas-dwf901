package sv.edu.udb.clinica.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import sv.edu.udb.clinica.security.CustomUserDetailsService;

@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    /*
     * Servicio que obtiene los usuarios
     * almacenados en MySQL.
     */
    @Bean
    @Override
    public CustomUserDetailsService userDetailsService() {
        return new CustomUserDetailsService();
    }

    /*
     * DT-09
     *
     * Las contraseñas se verifican mediante BCrypt.
     * La base de datos almacena únicamente el hash.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    /*
     * Configuración de autenticación.
     */
    @Override
    protected void configure(AuthenticationManagerBuilder auth)
            throws Exception {

        auth
            .userDetailsService(userDetailsService())
            .passwordEncoder(passwordEncoder());
    }

    /*
     * HU-19
     *
     * Configuración de autorización según los perfiles:
     *
     * ADMIN
     * MEDICO
     * RECEPCION
     */
    @Override
    protected void configure(HttpSecurity http)
            throws Exception {

        http
            .authorizeRequests()

                /*
                 * ==========================================
                 * RECURSOS PUBLICOS
                 * ==========================================
                 */

                .antMatchers(
                    "/login.xhtml",
                    "/error.xhtml",
                    "/javax.faces.resource/**",
                    "/resources/**"
                )
                .permitAll()


                /*
                 * ==========================================
                 * API - ESPECIALIDADES
                 * ==========================================
                 *
                 * Los tres perfiles pueden consultar.
                 */

                .antMatchers(
                    HttpMethod.GET,
                    "/api/especialidades/**"
                )
                .hasAnyRole(
                    "ADMIN",
                    "MEDICO",
                    "RECEPCION"
                )

                /*
                 * Solo ADMIN puede modificar
                 * especialidades mediante la API.
                 */
                .antMatchers(
                    HttpMethod.POST,
                    "/api/especialidades/**"
                )
                .hasRole("ADMIN")

                .antMatchers(
                    HttpMethod.PUT,
                    "/api/especialidades/**"
                )
                .hasRole("ADMIN")

                .antMatchers(
                    HttpMethod.DELETE,
                    "/api/especialidades/**"
                )
                .hasRole("ADMIN")


                /*
                 * ==========================================
                 * API - MEDICOS
                 * ==========================================
                 *
                 * ADMIN, MEDICO y RECEPCION
                 * pueden consultar médicos.
                 */

                .antMatchers(
                    HttpMethod.GET,
                    "/api/medicos/**"
                )
                .hasAnyRole(
                    "ADMIN",
                    "MEDICO",
                    "RECEPCION"
                )

                /*
                 * Solo ADMIN puede crear,
                 * modificar o eliminar médicos.
                 */

                .antMatchers(
                    HttpMethod.POST,
                    "/api/medicos/**"
                )
                .hasRole("ADMIN")

                .antMatchers(
                    HttpMethod.PUT,
                    "/api/medicos/**"
                )
                .hasRole("ADMIN")

                .antMatchers(
                    HttpMethod.DELETE,
                    "/api/medicos/**"
                )
                .hasRole("ADMIN")


                /*
                 * ==========================================
                 * API - PACIENTES
                 * ==========================================
                 *
                 * Los tres perfiles pueden consultar.
                 */

                .antMatchers(
                    HttpMethod.GET,
                    "/api/pacientes/**"
                )
                .hasAnyRole(
                    "ADMIN",
                    "MEDICO",
                    "RECEPCION"
                )

                /*
                 * ADMIN y RECEPCION pueden
                 * registrar pacientes.
                 */

                .antMatchers(
                    HttpMethod.POST,
                    "/api/pacientes/**"
                )
                .hasAnyRole(
                    "ADMIN",
                    "RECEPCION"
                )

                /*
                 * ADMIN y RECEPCION pueden
                 * modificar pacientes.
                 */

                .antMatchers(
                    HttpMethod.PUT,
                    "/api/pacientes/**"
                )
                .hasAnyRole(
                    "ADMIN",
                    "RECEPCION"
                )

                /*
                 * Solo ADMIN puede eliminar pacientes.
                 *
                 * Esta restricción es deliberadamente
                 * más fuerte para una operación destructiva.
                 */

                .antMatchers(
                    HttpMethod.DELETE,
                    "/api/pacientes/**"
                )
                .hasRole("ADMIN")


                /*
                 * ==========================================
                 * PAGINAS JSF
                 * ==========================================
                 */

                /*
                 * Pacientes pueden ser consultados
                 * por los tres roles.
                 */
                .antMatchers(
                    "/views/pacientes/**"
                )
                .hasAnyRole(
                    "ADMIN",
                    "MEDICO",
                    "RECEPCION"
                )

                /*
                 * Las páginas de médicos son visibles
                 * para los perfiles autenticados.
                 */
                .antMatchers(
                    "/views/medicos/**"
                )
                .hasAnyRole(
                    "ADMIN",
                    "MEDICO",
                    "RECEPCION"
                )

                /*
                 * Citas accesibles por los tres perfiles.
                 */
                .antMatchers(
                    "/views/citas/listado.xhtml"
                )
                .hasAnyRole(
                    "ADMIN",
                    "MEDICO",
                    "RECEPCION"
                )

                /*
                 * La agenda del día corresponde
                 * a ADMIN y MEDICO.
                 *
                 * RECEPCION no podrá acceder incluso
                 * escribiendo manualmente la URL.
                 */
                .antMatchers(
                    "/views/citas/agenda.xhtml"
                )
                .hasAnyRole(
                    "ADMIN",
                    "MEDICO"
                )


                /*
                 * ==========================================
                 * RESTO DE LA APLICACION
                 * ==========================================
                 */

                .anyRequest()
                .authenticated()


            /*
             * ==============================================
             * LOGIN
             * ==============================================
             */
            .and()

                .formLogin()

                .loginPage(
                    "/login.xhtml"
                )

                .loginProcessingUrl(
                    "/login"
                )

                .usernameParameter(
                    "usuario"
                )

                .passwordParameter(
                    "clave"
                )

                .defaultSuccessUrl(
                    "/views/pacientes/listado.xhtml",
                    true
                )

                .failureUrl(
                    "/login.xhtml?error=true"
                )

                .permitAll()


            /*
             * ==============================================
             * LOGOUT
             * ==============================================
             */
            .and()

                .logout()

                .logoutUrl(
                    "/logout"
                )

                .logoutSuccessUrl(
                    "/login.xhtml?logout=true"
                )

                .invalidateHttpSession(true)

                .deleteCookies(
                    "JSESSIONID"
                )

                .permitAll()


            /*
             * ==============================================
             * CSRF
             * ==============================================
             *
             * Se mantiene deshabilitado por compatibilidad
             * con la integración actual JSF + Jersey.
             *
             * En un entorno productivo debe implementarse
             * protección CSRF.
             */
            .and()

                .csrf()
                .disable();
    }
}