# Sistema de Gestión de Citas — Clínica

Proyecto de cátedra de **DWF901 — Desarrollo de Aplicaciones con Web Frameworks**
Universidad Don Bosco · Ciclo II 2026

Aplicación Java Web para administrar pacientes, médicos y citas de una clínica.
Se construye por incrementos a lo largo del ciclo: arquitectura MVC con JDBC en la
Fase 1, persistencia con JPA e interfaz JSF en la Fase 2, servicios REST en la
Fase 3 y seguridad por perfiles en la Fase 4.

---

## Integrantes

| # | Nombre | Responsabilidad en Fase 1 | Responsabilidad en Fase 2 |
|---|--------|---------------------------|---------------------------|
| 1 | Dani | Vistas JSP y JSTL | Vistas JSF y plantilla AdminLTE |
| 2 | Levi | Servlets controladores | Managed Beans |
| 3 | Marylin | Clases DAO y acceso a datos | Entidades JPA, validadores e inicio de sesión |
| 4 | Navarro | Diseño de base de datos y script SQL | Tabla de citas y datos de prueba |
| 5 | Fernando | Arquitectura, POJOs, integración, Git y documentación | Arquitectura, reglas de negocio, integración, Git y documentación |

---

## Requisitos

| Herramienta | Versión | Nota |
|-------------|---------|------|
| JDK | 21 (LTS) | Eclipse Adoptium / Temurin |
| Apache NetBeans | 31 | Cualquier IDE con soporte Maven funciona |
| Apache Tomcat | **9.0.121** | Usa el paquete `javax.servlet` |
| MySQL Server | 8.4.11 (LTS) | |
| Maven | Incluido en NetBeans | |
| Hibernate | 5.6.15.Final | Se descarga solo con Maven |
| Mojarra (JSF) | 2.2.20 | Se descarga solo con Maven |
| PrimeFaces | 8.0 | Se descarga solo con Maven |
| AdminLTE | 3.2 | Se carga desde CDN, no requiere instalación |

> **El proyecto usa `javax.servlet` y `javax.persistence`, no `jakarta`.**
> Tomcat 10 o superior **no** ejecutará esta aplicación, y Hibernate 6 tampoco es
> compatible: usa el espacio de nombres `jakarta.persistence`.

### Por qué estas versiones y no otras

Las versiones no son intercambiables. Las tres principales están fijadas por el
servidor sobre el que se despliega:

- **Hibernate 5.6** es la última rama que utiliza `javax.persistence`.
- **Mojarra 2.2** se usa porque JSF 2.3 exige un contenedor CDI, que Tomcat no
  incluye por ser un contenedor de servlets y no un servidor Java EE completo.
  Con la versión 2.3 el despliegue falla con `Unable to find CDI BeanManager`.
- **PrimeFaces 8** se usa porque las versiones posteriores invocan métodos de la
  API de JSF 2.3 que no existen en JSF 2.2.

Además, el `pom.xml` excluye del archivo WAR las bibliotecas `cdi-api`,
`javax.inject` y `jakarta.inject`, que algunas dependencias arrastran de forma
transitiva y que impiden el arranque de JSF sobre Tomcat.

**Antes de cambiar cualquiera de estas versiones, leer esta sección.** Los errores
que produce una incompatibilidad de este tipo no señalan la causa real.

---

## Antes de empezar

**No coloques el proyecto dentro de OneDrive, Google Drive ni Dropbox.**
La sincronización bloquea archivos mientras Maven compila y produce errores como
`Failed to delete ...\target\...` que parecen problemas de código pero no lo son.

Ubicación recomendada: `C:\proyectos\clinica-citas`
Tomcat en una ruta sin espacios ni tildes: `C:\tomcat9`

**Si tienes XAMPP instalado, apaga su MySQL antes de ejecutar el proyecto.**
XAMPP trae su propio servidor MySQL que ocupa el mismo puerto 3306 y no contiene la
base `clinica`. Ver la sección de solución de problemas.

---

## Instalación

### 1. Clonar el repositorio

```bash
git clone https://github.com/Fercho0409/clinica-citas-dwf901.git
cd clinica-citas-dwf901
```

### 2. Verificar que el MySQL correcto esté activo

Antes de cargar la base, confirmar qué servidor está escuchando en el puerto 3306:

```powershell
Get-Process -Id (Get-NetTCPConnection -LocalPort 3306 -State Listen).OwningProcess | Select-Object ProcessName, Path
```

La ruta debe apuntar a `C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqld.exe`.
Si apunta a una carpeta de XAMPP, seguir los pasos de la sección de problemas frecuentes.

### 3. Crear y cargar la base de datos

La base se llama **`clinica`** y las tablas están en plural: `pacientes`, `medicos`,
`especialidades`, `citas` y `usuarios`.

El script `clinicafinal.sql` crea la base, las tablas y carga datos de prueba
(5 especialidades, 10 pacientes, 5 médicos, 12 citas y el usuario administrador).

> **El script comienza con `DROP DATABASE IF EXISTS clinica`.**
> Ejecutarlo borra todo lo que haya en la base, incluidos los registros creados
> durante las pruebas.

**Importante — cómo importarlo sin dañar las tildes:**

```bash
mysql -u root -p --default-character-set=utf8mb4 -e "source C:/ruta/completa/clinicafinal.sql"
```

Con **barras hacia adelante** en la ruta.

Si se importa de otra forma desde PowerShell, los acentos se corrompen y los nombres
aparecen como `Mart?nez`. El archivo está bien; el problema es la codificación de la
consola de Windows.

Para verificar que quedó correcto:

```sql
SELECT HEX(nombres) FROM clinica.pacientes WHERE id_paciente = 3;
```

Debe devolver `4A6F73C3A9` (los bytes `C3A9` son la `é` en UTF-8).

### 4. Configurar las credenciales

Las credenciales **no están en el código ni en el repositorio** (DT-07, resuelta en
la Fase 4). Cada quien crea su propio archivo local:

1. Copiar `src/main/resources/db.properties.example` como
   `src/main/resources/db.properties` (misma carpeta).
2. Poner la contraseña de su MySQL local en `db.password`.

`db.properties` está en el `.gitignore`: **no se sube**. Si falta, la aplicación no
arranca y el registro de Tomcat indica qué dato falta y dónde ponerlo.

En el servidor se pueden usar variables de entorno en lugar del archivo; tienen
prioridad sobre él:

| Variable | Equivale a |
|----------|------------|
| `CLINICA_DB_URL` | `db.url` |
| `CLINICA_DB_USUARIO` | `db.usuario` |
| `CLINICA_DB_PASSWORD` | `db.password` |
| `CLINICA_CONFIG` | ruta a un `.properties` externo, fuera de la aplicación |

Quien lee estos valores es `config/ConfiguracionBD`, y `JPAUtil` se los pasa a JPA al
crear la fábrica de `EntityManager`.

### 5. Configurar el IDE

1. Registrar el JDK 21 en **Tools → Java Platforms → Add Platform**
2. Registrar Tomcat 9 en la pestaña **Services** (usuario y contraseña: `admin` / `admin`)
3. En **Properties → Build → Compile**, seleccionar **JDK 21** como Java Platform

### 6. Ejecutar

Clic derecho en el proyecto → **Clean and Build**, luego `F6`.

La primera compilación tarda más de lo normal porque Maven descarga Hibernate, JSF
y PrimeFaces con sus dependencias.

La aplicación abre en `http://localhost:8080/clinica-citas/` y redirige al inicio de
sesión. Todas las pantallas están protegidas por un filtro: sin sesión iniciada no se
accede a ninguna.

**Credenciales iniciales**

| Usuario | Contraseña | Rol |
|---------|------------|-----|
| `admin@clinica.com` | `admin123` | ADMIN |

Una vez dentro:

- Pacientes: `http://localhost:8080/clinica-citas/views/pacientes/listado.xhtml`
- Médicos: `http://localhost:8080/clinica-citas/views/medicos/listado.xhtml`
- Citas: `http://localhost:8080/clinica-citas/views/citas/listado.xhtml`

> Si la tabla `usuarios` está vacía no es posible iniciar sesión, y como el filtro
> protege todas las rutas, **ninguna pantalla resulta accesible**. El script de base
> de datos ya crea el usuario administrador; si se cargó una versión anterior del
> script, volver a importarlo.

---

## Estructura del proyecto

```
src/main/java/sv/edu/udb/clinica/
├── modelo/         Cita, Especialidad, EstadoCita, Medico, Paciente, Usuario
│                   Entidades JPA
├── dao/            CitaDAO, EspecialidadDAO, MedicoDAO, PacienteDAO, UsuarioDAO
│                   Acceso a datos con JPQL
├── controlador/    AgendaBean, CitaBean, MedicoBean,
│                   PacienteBean, PaginaErrorBean          Managed Beans
├── config/         ConfiguracionBD    lee las credenciales fuera del código
│                   SecurityConfig     reglas de Spring Security por rol
├── security/       CustomUserDetailsService  carga usuarios desde MySQL
├── error/          ManejadorExcepciones(+Factory)  errores de las pantallas
│                   Mensajes           mensajes comunes de los Managed Beans
├── validator/      DuiValidator, EmailValidator,
│                   FechaNacimientoValidator, TelefonoValidator
└── util/           JPAUtil                fábrica de EntityManager
                    EspecialidadConverter  conversor JSF

src/main/resources/
├── db.properties.example    Modelo de configuración (copiar como db.properties)
└── META-INF/
    └── persistence.xml      Unidad de persistencia, sin credenciales

src/main/webapp/
├── login.xhtml
├── error.xhtml              Página de error común (403, 404, 500, sesión expirada)
├── WEB-INF/faces-config.xml Registro del manejador de excepciones
├── WEB-INF/templates/
│   └── layout.xhtml         Plantilla común (AdminLTE)
└── views/
    ├── pacientes/listado.xhtml
    ├── medicos/listado.xhtml
    └── citas/listado.xhtml

clinicafinal.sql    Script de creación y datos de prueba
docs/               Product Backlog y documentación del proyecto
```

### Separación de responsabilidades

- Las **vistas** solo muestran información. No acceden a datos.
- Los **Managed Beans** reciben las acciones del usuario, aplican las reglas de
  negocio y coordinan. No escriben consultas.
- La **capa de acceso a datos** es la única que consulta la base, mediante JPQL con
  parámetros nombrados.
- Las **entidades** representan las tablas y sus relaciones.

### Configuración de la persistencia

La unidad de persistencia usa `RESOURCE_LOCAL` porque Tomcat no administra
transacciones. Cada operación de escritura abre su propia transacción y la deshace
si algo falla.

El `persistence.xml` enumera las cinco entidades y no contiene datos de conexión:
esos los agrega `JPAUtil` al arrancar (ver sección 4).

`hibernate.hbm2ddl.auto` está en `validate` (DT-08): Hibernate **no modifica** el
esquema, solo comprueba al arrancar que cada tabla y columna exista. Si falta algo,
la aplicación no inicia y el registro dice qué columna falta. El esquema se cambia
únicamente con `clinicafinal.sql`.

### Manejo de errores en las pantallas

Sigue el mismo criterio que `ManejadorErrores` en la API: el usuario nunca ve el
rastro de una excepción ni mensajes internos de Hibernate.

- Los errores previstos (DUI duplicado, horario ocupado) los muestra cada Managed
  Bean con `Mensajes.error(...)`.
- Los imprevistos dentro de un `catch` se informan con
  `Mensajes.errorInesperado("No se pudo guardar la cita", ex)`: el detalle completo
  va al registro de Tomcat con un código de seis caracteres, y en pantalla solo
  aparece la acción que falló y ese código.
- Lo que escapa de un Managed Bean lo atiende `ManejadorExcepciones` y lleva a
  `error.xhtml` con el código de referencia. Si la pantalla caducó
  (`ViewExpiredException`), explica que la sesión expiró.
- Las `<error-page>` de `web.xml` llevan los 403, 404 y 500 de Tomcat a la misma
  página.
- `PROJECT_STAGE` está en `Production`. Para depurar en local se puede cambiar a
  `Development` sin subir ese cambio.

Para encontrar un error reportado por un usuario, buscar `[ref XXXXXX]` en el
registro de Tomcat (en NetBeans, pestaña **Output → Tomcat**).

### Relaciones entre entidades

Las uniones ya no se escriben a mano. La entidad `Cita` declara sus relaciones:

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "id_paciente", nullable = false)
private Paciente paciente;
```

La carga diferida evita traer datos que quizá no se usen, pero puede provocar una
consulta por cada fila al recorrer una lista. Por eso las consultas de listado piden
las relaciones resueltas desde el inicio con `JOIN FETCH`.

---

## Funcionalidad implementada

**Pacientes** — listar, crear, editar, eliminar, con búsqueda AJAX por nombre o DUI.

**Médicos** — listar, crear, editar, eliminar, con selección de especialidad desde
lista desplegable y búsqueda AJAX.

**Citas** — agendar, editar, marcar como atendida y cancelar, con filtros AJAX por
texto, médico y estado.

**Reglas de negocio del agendamiento**

- Un médico no puede tener dos citas vigentes en la misma fecha y hora.
- Solo las citas en estado `PROGRAMADA` o `REPROGRAMADA` ocupan el horario; al
  cancelar una cita, el horario vuelve a quedar disponible.
- No se permite agendar en una fecha u hora ya transcurrida.
- Cancelar **no** elimina la cita: cambia su estado y conserva el historial.

**Agenda del día** — pantalla propia que muestra las citas de un médico en una fecha,
con botones para moverse al día anterior o siguiente y un recuento por estado. Es la
vista que pedía HU-14.

**Servicios REST de citas** — las mismas operaciones de las pantallas, publicadas
para que las consuma un cliente externo.

| Operación | Ruta | Resultado |
|-----------|------|-----------|
| Listar | `GET /api/citas` | 200. Admite filtrar por `idPaciente`, `idMedico`, `fecha` y `estado` |
| Consultar una | `GET /api/citas/{id}` | 200, o 404 si no existe |
| Agenda de un médico | `GET /api/citas/agenda?idMedico=&fecha=` | 200 |
| Agendar | `POST /api/citas` | 201 con la dirección de la cita creada |
| Reprogramar | `PUT /api/citas/{id}` | 200. Si cambia la fecha o la hora, el estado pasa a `REPROGRAMADA` |
| Cancelar | `PATCH /api/citas/{id}/cancelar` | 200 |
| Marcar atendida | `PATCH /api/citas/{id}/atender` | 200 |

Los errores salen siempre con la misma forma: un código, un título y un mensaje que
puede mostrarse tal cual al usuario. Se responde 400 cuando los datos vienen mal
escritos —con el detalle de cada campo—, 404 cuando no existe lo que se pide y 409
cuando la petición está bien escrita pero choca con una regla de negocio, como
agendar en una hora que el médico ya tiene ocupada.

Las reglas son las mismas que aplican las pantallas y el acceso a datos es el mismo
`CitaDAO`: la API no duplica la lógica, solo la expone.

**Registro de los servicios** — `ApiApplication` enumera las clases que componen la
API. Un recurso nuevo debe agregarse a esa lista o no queda publicado, aunque tenga
su `@Path`.

**Validadores**

| Validador | Comprueba |
|-----------|-----------|
| `duiValidator` | Formato del documento y su dígito verificador |
| `emailValidator` | Dirección de correo bien formada |
| `telefonoValidator` | Formato del número telefónico |
| `fechaNacimientoValidator` | Fecha coherente, ni futura ni excesivamente antigua |

**Control de acceso** — Spring Security (`SecurityConfig`) protege todas las rutas
y aplica los permisos por rol (ADMIN, MEDICO, RECEPCION). Las contraseñas se
verifican con BCrypt. Sin sesión iniciada, cualquier pantalla redirige al login; un
acceso no permitido termina en la página de error con el código 403.

---

## Convenciones de trabajo

- La rama `main` se mantiene siempre estable.
- Cada tarea se desarrolla en su propia rama: `feature/dao-paciente`, `feature/vista-medico`.
- Los cambios entran a `main` mediante Pull Request.
- Commits descriptivos en español, en imperativo.
- Cada integrante sube su propio trabajo. El historial de commits es parte de la evaluación.

Antes del primer commit, configurar la identidad con el correo de la cuenta de GitHub:

```bash
git config --global user.name "Nombre Apellido"
git config --global user.email "correo@ejemplo.com"
```

Si el correo no coincide, los commits no se acreditan al autor.

> **Al trabajar en ramas, `git branch` solo muestra las locales.** Para ver el
> trabajo que los demás ya publicaron hay que descargar primero las referencias
> remotas:
>
> ```bash
> git fetch --all
> git branch -r
> ```
>
> Sin ese `fetch`, el trabajo de los compañeros parece no existir.

---

## Solución de problemas frecuentes

### Entorno y base de datos

| Síntoma | Causa | Solución |
|---------|-------|----------|
| `Access denied for user 'root'@'localhost'` | El MySQL de XAMPP ocupa el puerto 3306 | Ver la sección siguiente |
| `Failed to delete ...\target\...` | El proyecto está en OneDrive | Mover a `C:\proyectos` |
| Nombres con `?` o caracteres raros | Script importado sin `--default-character-set=utf8mb4` | Reimportar con el comando de la sección 3 |
| `Public Key Retrieval is not allowed` | Configuración de MySQL 8.4 | Ya incluido en la URL de `db.properties.example` |
| `Falta configuracion de la base de datos: db.url ...` | No existe `src/main/resources/db.properties` | Copiarlo desde `db.properties.example` (sección 4) |
| `Schema-validation: missing column [...]` o `missing table [...]` | La base local no coincide con las entidades (`validate`) | Reimportar `clinicafinal.sql` |
| Pantalla "Ocurrió un error inesperado" con un código | Excepción no controlada | Buscar `[ref CODIGO]` en el registro de Tomcat |
| `Unable to create requested service [JdbcEnvironment]` | Hibernate no logró conectar | El error real está al final del seguimiento, normalmente es la contraseña o el puerto |
| Ninguna pantalla carga, todo redirige al login | La tabla `usuarios` está vacía | Reimportar el script de base de datos |

### Arranque de JSF y PrimeFaces

| Síntoma | Causa | Solución |
|---------|-------|----------|
| `Unable to find CDI BeanManager` | Mojarra 2.3 requiere CDI, que Tomcat no tiene | Fijar Mojarra en 2.2.20 |
| `NoSuchMethodError: Application.addSearchKeywordResolver` | PrimeFaces 12 invoca métodos de JSF 2.3 | Fijar PrimeFaces en 8.0 |
| `The entity "copy" was referenced, but not declared` | Facelets procesa XML estricto | Usar `&#169;` en lugar de `&copy;` |
| Los botones aparecen sin icono | La hoja de estilos de PrimeIcons no se carga | Usar iconos de Font Awesome (`fas fa-...`), que ya trae AdminLTE |

### Vistas y persistencia

| Síntoma | Causa | Solución |
|---------|-------|----------|
| `The button/link/text component needs to have a Form in its ancestry` | El `</h:form>` cierra antes de la tabla | Mover el cierre después de `</p:dataTable>` |
| `Cannot find component for expression "..."` | Identificador relativo dentro de un `p:dataTable`, que es un contenedor de nombres propio | Usar identificadores absolutos: `:formCitas:dt-citas` |
| `No se ha podido convertir ... en una cadena` | `f:convertDateTime type="localDate"` solo existe en JSF 2.3 | Exponer la fecha ya formateada desde la entidad |
| `wrong column type ...; found [int], but expecting [bigint]` | El tipo del identificador en la entidad no coincide con la columna | Usar `Integer` cuando la columna es `INT` |
| `cannot find symbol: method setXxx` tras renombrar un atributo | Quedaron referencias al nombre anterior | Buscar y reemplazar **con distinción de mayúsculas activada** |

### Conflicto con XAMPP

XAMPP incluye su propio servidor MySQL, que ocupa el puerto 3306 y no contiene la base
`clinica`. Su usuario `root` no tiene contraseña, así que la aplicación recibe
`Access denied for user 'root'@'localhost' (using password: YES)`.

El proceso de XAMPP puede seguir activo aunque su panel de control lo muestre detenido.

**1. Identificar qué proceso ocupa el puerto:**

```powershell
Get-Process -Id (Get-NetTCPConnection -LocalPort 3306 -State Listen).OwningProcess | Select-Object Id, ProcessName, Path
```

**2. Si la ruta apunta a XAMPP, detenerlo** desde su panel de control. Si el panel ya lo
muestra apagado, terminar el proceso con el identificador que devolvió el comando anterior:

```powershell
Stop-Process -Id <ID> -Force
```

**3. Iniciar el servicio correcto**, en PowerShell **como administrador**:

```powershell
Start-Service MySQL84
```

**4. Confirmar** repitiendo el comando del paso 1. La ruta debe ser
`C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqld.exe`.

Para usar ambos servidores a la vez, cambiar el puerto del MySQL de XAMPP a 3307 en su
archivo `my.ini`.

---

### Servicios REST

**Error 500 al abrir cualquier ruta `/api`, con el mensaje `Unsupported class file
major version 65`.** Jersey 2.35 trae una copia interna de ASM que solo entiende
clases compiladas hasta Java 17, y el proyecto compila con Java 21. El `web.xml` ya
no le pide buscar los recursos por su cuenta: se los entrega enumerados en
`ApiApplication`.

**Un endpoint responde 404 aunque la clase existe y tiene su `@Path`.** Falta
agregarla a `ApiApplication`.

---

## Deuda técnica

Pendientes conocidos. El detalle completo está en `docs/product-backlog.md`.

- Las contraseñas de los usuarios se guardan en texto plano.
- Los DUI del script de datos de prueba no superan la validación del dígito
  verificador, por lo que esos registros no pueden reeditarse sin corregir el documento.
- Las reglas del agendamiento están escritas dos veces: en `CitaBean`, para las
  pantallas, y en `CitaRecurso`, para la API. Un cambio de regla hay que hacerlo en
  los dos lados.
- `ApiApplication` lleva la lista de recursos a mano. Es lo que permite arrancar con
  Java 21, pero obliga a recordar ese paso al agregar un servicio nuevo.

---

## Estado

**Fase 1 — Fundamentos Java Web y Arquitectura MVC** · Entregada
Septiembre de 2026 · 20% de la nota

- [x] Configuración del proyecto y repositorio
- [x] Base de datos MySQL y script de creación
- [x] POJOs del modelo
- [x] Conexión con configuración externa
- [x] DAOs con consultas parametrizadas
- [x] Servlets controladores
- [x] Vistas JSP con JSTL
- [x] CRUD completo de pacientes y médicos
- [x] Validaciones de cliente y servidor
- [x] PDF de evidencias

**Fase 2 — Persistencia Empresarial e Integración JSF** · Entregada
18 de octubre de 2026 · 25% de la nota

- [x] Configuración de Hibernate y la unidad de persistencia
- [x] Entidades JPA con sus relaciones
- [x] Operaciones CRUD con JPA y transacciones
- [x] Tabla de citas y datos de prueba
- [x] Managed Beans
- [x] Vistas JSF sobre AdminLTE
- [x] Reglas de negocio del agendamiento
- [x] Validadores, convertidores y operaciones AJAX
- [x] Control de acceso mediante inicio de sesión
- [x] PDF de evidencias
- [x] HU-14: pantalla de agenda diaria del médico

**Fase 3 — Servicios REST e Integración de Clientes** · En curso
25% de la nota

- [x] Dependencias de Jersey y configuración del servlet de la API
- [x] Servicios REST de pacientes, médicos y especialidades
- [x] Servicios REST de citas y agenda diaria
- [x] Objetos de transferencia para no exponer las entidades
- [x] Manejo centralizado de errores con códigos HTTP
- [x] Pantalla de agenda diaria del médico (HU-14)
- [x] Permisos de origen cruzado para el cliente externo
- [ ] Cliente web en React consumiendo la API
- [ ] PDF de evidencias

### Alcance

La Fase 1 cubrió los módulos de **pacientes** y **médicos** con JDBC.
La Fase 2 incorpora el módulo de **citas**, migra la persistencia a JPA, implementa
la interfaz con JSF sobre la plantilla AdminLTE —solicitada durante la defensa
anterior— y agrega control de acceso.
La Fase 3 publica esas operaciones como servicios REST y agrega un cliente web
independiente que las consume.
