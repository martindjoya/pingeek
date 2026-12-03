# PinGeek

Tienda en línea de pines y productos geek, desarrollada como aplicación Java con Spring Boot. El proyecto está en evolución: este repositorio contiene el catálogo, registro e inicio de sesión; varias pantallas de roles y pedidos son marcadores para sprints futuros. Consulta el estado y alcance en la [especificación del Sprint 1](specs/001-pingeek/spec.md).

## Tecnologías

- Java 21 y Spring Boot
- Spring MVC y Thymeleaf
- Spring Data JPA y MySQL Connector/J
- Maven Wrapper

## Requisitos

- JDK 21
- Una base de datos compatible con el driver MySQL configurado para la aplicación

Antes de ejecutar, configura localmente la conexión de base de datos mediante propiedades de Spring (`spring.datasource.url`, `spring.datasource.username` y `spring.datasource.password`). No guardes credenciales ni datos reales en el repositorio. El motor MariaDB está propuesto en el plan, pero aún requiere confirmación.

## Ejecutar y probar

Desde la raíz del proyecto, en Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

La aplicación usa el puerto 8080 por defecto. Abre `http://localhost:8080`.

Para ejecutar las pruebas:

```powershell
.\mvnw.cmd test
```

La prueba fuente actualmente visible verifica la carga del contexto; no representa cobertura de todos los criterios del Sprint 1.

## Funcionalidad presente

- Catálogo con búsqueda por nombre, filtro por categoría y paginación.
- Vista de detalle para productos activos.
- Registro e inicio de sesión con contraseñas codificadas mediante BCrypt.
- Datos semilla de 30 productos ficticios distribuidos en cinco categorías.
- Vistas iniciales y control de acceso por roles para algunas rutas.

Las capacidades que aparecen como disponibles en la interfaz pueden seguir siendo marcadores. No se debe asumir que compra, pagos, pedidos o administración estén terminados.

## Documentación del proyecto

- [Constitución y principios](constitution.md)
- [Reglas de trabajo con IA](AGENTS.md)
- [Especificación del MVP 1 / Sprint 1](specs/001-pingeek/spec.md)
- [Plan técnico y ADR](specs/001-pingeek/plan.md)
- [Tareas del Sprint 1](specs/001-pingeek/tasks.md)
- [Matriz de trazabilidad](docs/trazabilidad.md)
- [Bitácora de IA](docs/ia/bitacora.md)

El checklist facilitado marca la base técnica y algunos criterios como verificados, pero HU-02 y HU-03 aún no están cerradas. Las puertas SDD, la revisión cruzada y el cierre del Sprint 1 siguen pendientes. Las reglas de negocio marcadas `[NECESITA ACLARACIÓN]` requieren confirmación del Product Owner.

## Seguridad y privacidad

Usa únicamente datos ficticios en desarrollo. No almacenes números de tarjeta ni códigos de seguridad; cualquier integración de pagos debe seguir el alcance aprobado y la interfaz definida. El tratamiento de datos personales debe revisarse conforme a la Ley 1581 de 2012 y a las decisiones de privacidad aprobadas.
