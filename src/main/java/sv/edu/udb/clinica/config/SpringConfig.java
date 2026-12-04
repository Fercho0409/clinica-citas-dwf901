package sv.edu.udb.clinica.config;

import javax.persistence.EntityManagerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Configuración de Spring para la aplicación.
 *
 * Sustituye al archivo XML de configuración que se usaba
 * tradicionalmente: la clase lleva @Configuration y Spring la lee al
 * arrancar. El web.xml solo necesita saber su nombre.
 *
 * Junto a esta clase se carga SecurityConfig, que aporta la
 * autenticación y los permisos. Las dos están nombradas en el
 * web.xml y Spring arma un solo contenedor con todo.
 *
 * ===================================================================
 *  Qué hace cada anotación
 * ===================================================================
 *
 * @Configuration
 *      Marca la clase como fuente de configuración. Los métodos
 *      anotados con @Bean de aquí adentro producen objetos que Spring
 *      guarda y entrega a quien los necesite.
 *
 * @ComponentScan
 *      Le indica en qué paquetes buscar las clases anotadas con
 *      @Repository, @Service o @Component. Se nombran solo los
 *      paquetes que van a tenerlas, en lugar del paquete raíz, para
 *      que Spring no recorra las vistas ni los controladores de JSF,
 *      que siguen administrados por el servidor.
 *
 * @EnableTransactionManagement
 *      Activa el manejo de transacciones por anotación. A partir de
 *      aquí, un método marcado con @Transactional abre la transacción
 *      al entrar, la confirma al salir bien y la deshace si se lanza
 *      una excepción. Eso reemplaza el begin/commit/rollback que antes
 *      se escribía a mano en cada método de los DAO.
 */
@Configuration
@ComponentScan({
    "sv.edu.udb.clinica.config",
    "sv.edu.udb.clinica.dao",
    "sv.edu.udb.clinica.servicio"
})
@EnableTransactionManagement
public class SpringConfig {

    /**
     * Fábrica de conexiones a la base de datos.
     *
     * Se usa LocalEntityManagerFactoryBean, que lee el persistence.xml
     * y respeta la unidad "clinicaPU". Se eligió esta forma, y no
     * declarar la conexión dentro de Spring, para que la configuración
     * de la base siga estando en un solo lugar: si mañana cambia el
     * servidor, se toca un archivo y no dos.
     *
     * ===============================================================
     *  Por qué hace falta la segunda línea
     * ===============================================================
     *
     * El persistence.xml ya no lleva la dirección de la base, el
     * usuario ni la contraseña: se sacaron de ahí porque ese archivo
     * se sube al repositorio y las credenciales no deben versionarse.
     * Esa fue la deuda DT-07, resuelta en la tarea 3.
     *
     * Ahora esos datos los lee ConfiguracionBD, de un archivo externo
     * o de variables de entorno, y hay que entregárselos a la fábrica
     * en el momento de construirla. Si no se hace, Hibernate arranca
     * pero no sabe a dónde conectarse y falla con el mensaje
     * "The application must supply JDBC connections".
     *
     * Esta línea es, en concreto, el punto donde se encuentran las dos
     * tareas: la configuración de Spring usa la carga de credenciales
     * que hizo la tarea 3, en lugar de tener su propia copia.
     */
    @Bean
    public LocalEntityManagerFactoryBean entityManagerFactory() {
        LocalEntityManagerFactoryBean fabrica = new LocalEntityManagerFactoryBean();
        fabrica.setPersistenceUnitName("clinicaPU");
        fabrica.setJpaPropertyMap(ConfiguracionBD.cargar().comoPropiedadesJpa());
        return fabrica;
    }

    /**
     * Responsable de abrir, confirmar y deshacer las transacciones.
     *
     * Es lo que hace funcionar a @Transactional. Recibe la fábrica de
     * arriba: Spring se da cuenta solo de que debe pasársela, porque es
     * el único objeto de ese tipo que conoce. Eso es inyección de
     * dependencias: el método no va a buscar lo que necesita, se lo
     * entregan.
     */
    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory fabrica) {
        return new JpaTransactionManager(fabrica);
    }
}