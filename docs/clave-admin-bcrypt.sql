-- Fase 4, tarea 2: la clave del administrador queda cifrada con BCrypt.
-- La columna se amplia porque un hash de BCrypt ocupa 60 caracteres.
-- La contrasena para entrar sigue siendo la misma: admin123
ALTER TABLE usuarios MODIFY clave VARCHAR(100) NOT NULL;

UPDATE usuarios
   SET clave = '$2a$10$JNzCjEzq70MzGiAbfwjoAegIJAHLd7/iWTCgeXzCeufpmGsOTHwIq'
 WHERE nombre_usuario = 'admin@clinica.com';

SELECT id_usuario, nombre_usuario, clave, rol FROM usuarios;