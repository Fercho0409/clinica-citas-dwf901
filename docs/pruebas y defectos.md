# Tarea 4 — Pruebas, Calidad y Revisión de Código

**Proyecto:** Sistema de Gestión de Citas para una Clínica (`DWF901`)

**Fase:** IV — Spring, Calidad y Liberación del Producto (Sprint IV)

**Responsable:** LEVI ASAEL VALLE PALMA

**Usuario Git:** LEVIWPALMA

**Fecha de ejecución:** 3 de diciembre de 2026

## 1. Resumen de mi trabajo (para README, Release Notes y defensa)

Me tocó encargarme de la **Tarea 4 — Pruebas y defectos** una vez que las tareas 1, 2 y 3 quedaron integradas. Primero actualicé mi copia local con los cambios del equipo, verifiqué que el proyecto compilara bien (`mvn clean install`) y comprobé que la aplicación arranca en el servidor local con la base de datos ya configurada y en línea (`db.properties` / variables de entorno listas y esquema validado por Hibernate).

A partir de ahí estructuré este documento para llevar registro claro de lo que fui probando en las pantallas JSF, la API REST y los roles (`ADMIN`, `MEDICO`, `RECEPCION`), cubriendo casos positivos, negativos y límite. También dejé documentados los hallazgos de revisión de código, el registro de defectos y los puntos pendientes para la consolidación final de la entrega del 5 de diciembre.

* **Entorno de pruebas:** Apache NetBeans, servidor local (Tomcat), navegador web, cliente HTTP/Postman y base de datos local ya configurada y activa.

* **Estado actual:** Entorno levantando sin errores de conexión ni contexto; pruebas listas para ejecución y registro de evidencias.

## 2. Matriz de Pruebas

### 2.1 Seguridad, Autenticación y Roles (`ADMIN`, `MEDICO`, `RECEPCION`)

| ID | Tipo de Prueba | Categoría | Módulo / Rol | Datos de Entrada / Acción | Resultado Esperado | Resultado Obtenido | Estado |
| ----- | ----- | ----- | ----- | ----- | ----- | ----- | ----- |
| **CP-01** | Funcional | Positivo | Login / `ADMIN` | Iniciar sesión con credenciales válidas de un usuario `ADMIN` activo | Entra al sistema sin errores y carga la vista correspondiente a su perfil | *Pendiente de registrar* | ⏳ |
| **CP-02** | Funcional | Negativo | Login / General | Intentar iniciar sesión con usuario válido y contraseña incorrecta | Rechaza el acceso y muestra mensaje claro en el formulario de login | *Pendiente de registrar* | ⏳ |
| **CP-03** | Integración | Negativo | Rutas protegidas / Sin sesión | Abrir directamente una vista interna (como listado de citas o pacientes) sin haber iniciado sesión | Redirige a la pantalla de inicio de sesión o bloquea el acceso | *Pendiente de registrar* | ⏳ |
| **CP-04** | Aceptación | Negativo | Agenda diaria / `RECEPCION` | Entrar con perfil `RECEPCION` e intentar acceder a la vista de agenda restringida | Deniega el acceso (`403` o pantalla de error/denegación) según las reglas por rol | *Pendiente de registrar* | ⏳ |
| **CP-05** | Integración | Negativo | API REST / Roles | Enviar petición de creación o borrado a un endpoint restringido con un rol sin permiso | Responde con `403 Forbidden` y formato de error consistente | *Pendiente de registrar* | ⏳ |
| **CP-06** | Regresión / Límite | Límite | Login / General | Enviar usuario o contraseña vacíos o solo con espacios en blanco | Bloquea el envío o informa que faltan datos sin tirar error interno del servidor | *Pendiente de registrar* | ⏳ |

### 2.2 Módulo de Pacientes y Médicos (JSF y API REST)

| ID | Tipo de Prueba | Categoría | Módulo / Rol | Datos de Entrada / Acción | Resultado Esperado | Resultado Obtenido | Estado |
| ----- | ----- | ----- | ----- | ----- | ----- | ----- | ----- |
| **CP-07** | Funcional | Positivo | Pacientes / `RECEPCION` o `ADMIN` | Registrar paciente con nombres, apellidos, DUI válido, teléfono, correo y fecha de nacimiento válida | Guarda el registro en la base de datos y aparece en el listado | *Pendiente de registrar* | ⏳ |
| **CP-08** | Regresión | Negativo | Pacientes y Médicos (Web y API) | Intentar registrar con DUI mal formado o dígito verificador inválido | Rechaza la operación con mensaje de validación (`400` en API) y no guarda nada | *Pendiente de registrar* | ⏳ |
| **CP-09** | Regresión | Negativo | Pacientes y Médicos (Web y API) | Intentar guardar un registro usando un DUI que ya existe en el sistema | Bloquea el duplicado y notifica el conflicto (`409` en API) | *Pendiente de registrar* | ⏳ |
| **CP-10** | Integración | Negativo | Médicos / Pacientes | Intentar eliminar un médico o paciente que ya tiene citas asociadas | Impide el borrado y avisa que existen citas relacionadas | *Pendiente de registrar* | ⏳ |
| **CP-11** | Límite | Límite | Pacientes | Probar fecha de nacimiento futura o un año fuera de rango razonable | Rechaza la fecha con aviso claro de validación | *Pendiente de registrar* | ⏳ |
| **CP-12** | Funcional | Límite | Listados y filtros | Buscar con filtro vacío, con espacios o con un texto que no coincide con nadie | Al limpiar muestra los registros; si no hay coincidencias muestra lista vacía sin fallar | *Pendiente de registrar* | ⏳ |

### 2.3 Módulo de Citas y Agenda Diaria

| ID | Tipo de Prueba | Categoría | Módulo / Rol | Datos de Entrada / Acción | Resultado Esperado | Resultado Obtenido | Estado |
| ----- | ----- | ----- | ----- | ----- | ----- | ----- | ----- |
| **CP-13** | Funcional | Positivo | Citas | Agendar una cita con paciente, médico, especialidad y fecha/hora futura disponible | Crea la cita en estado inicial programado (`201` en API si aplica) | *Pendiente de registrar* | ⏳ |
| **CP-14** | Regresión | Negativo | Citas | Intentar agendar otra cita vigente para el mismo médico en la misma fecha y hora | Rechaza el empalme de horario (`409` en API) y conserva solo la cita válida | *Pendiente de registrar* | ⏳ |
| **CP-15** | Regresión | Negativo | Citas | Intentar agendar una cita en una fecha o hora que ya pasó | Bloquea el registro con mensaje indicando que no se permiten fechas/horas pasadas | *Pendiente de registrar* | ⏳ |
| **CP-16** | Funcional | Positivo | Citas | Reprogramar una cita activa hacia otra fecha/hora libre del mismo médico | Actualiza el horario y cambia el estado a reprogramada sin duplicar registros | *Pendiente de registrar* | ⏳ |
| **CP-17** | Regresión | Positivo | Citas | Cancelar una cita programada y luego agendar otra en ese mismo horario y médico | Marca la anterior como cancelada y permite usar el horario liberado | *Pendiente de registrar* | ⏳ |
| **CP-18** | Límite | Límite | Citas | Intentar editar o cambiar de estado una cita que ya está atendida o cancelada | Bloquea la modificación (`409` en API) para proteger el historial | *Pendiente de registrar* | ⏳ |
| **CP-19** | Aceptación | Positivo | Agenda diaria / `MEDICO` o `ADMIN` | Consultar la agenda de un médico para una fecha específica en pantalla y en la API | Muestra las citas de ese día ordenadas por hora con su estado actual | *Pendiente de registrar* | ⏳ |

### 2.4 Manejo de Errores (Pantallas y API REST)

| ID | Tipo de Prueba | Categoría | Módulo / Rol | Datos de Entrada / Acción | Resultado Esperado | Resultado Obtenido | Estado |
| ----- | ----- | ----- | ----- | ----- | ----- | ----- | ----- |
| **CP-20** | Integración | Negativo | Web / Errores | Entrar a una ruta de la aplicación que no existe | Muestra la página de error centralizada sin exponer trazas técnicas al usuario | *Pendiente de registrar* | ⏳ |
| **CP-21** | Integración | Negativo | API REST / Errores | Pedir un ID inexistente (`404`) o enviar datos inválidos (`400`) en un endpoint | Devuelve respuesta JSON uniforme con el código HTTP correspondiente | *Pendiente de registrar* | ⏳ |

## 3. Registro de Defectos y Evidencias

| ID | Prioridad | Módulo / Componente | Caso Asociado | Pasos para Reproducir | Resultado Esperado vs. Obtenido | Estado | Evidencia de Corrección |
| ----- | ----- | ----- | ----- | ----- | ----- | ----- | ----- |
| *Sin defectos registrados aún* | — | — | — | — | — | — | — |

## 4. Revisión de Código

* **Advertencia de compilación en `SecurityConfig.java`:** Durante `mvn clean install` se reporta uso de API obsoleta (`uses or overrides a deprecated API`). Conviene revisar las configuraciones de seguridad vigentes y limpiar cualquier método marcado como *deprecated* en una mejora posterior.
* **Ausencia de pruebas automatizadas en el build:** Maven indica `No tests to run` en `surefire`; toda la verificación de esta fase se respalda mediante pruebas funcionales, de integración, regresión y aceptación sobre el despliegue y evidencias documentadas.
* **Limpieza de código legado y configuración:** Verificar que no queden clases o vistas antiguas sin uso de etapas anteriores ni archivos sensibles expuestos fuera de `.gitignore`.

## 5. Cierre y Pendientes para la Entrega (5 de diciembre de 2026)

* Completar los resultados reales y capturas/respuestas de evidencia para cada caso de prueba ejecutado.
* Registrar y dar seguimiento a cualquier defecto encontrado durante las pruebas hasta su verificación final.
* Compartir este reporte con el encargado de consolidación final (README, manuales, guía API, Release Notes y PDF de evidencias) y realizar `commit` / `push` con el usuario **LEVIWPALMA**.
