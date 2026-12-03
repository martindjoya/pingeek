# Plan técnico — PinGeek / Sprint 1

Versión: 1.0  
Estado: propuesta pendiente de revisión cruzada y aprobación del PO.

## 1. Base técnica observada

- Java 21 y Spring Boot declarados en `pom.xml`; Spring MVC, Thymeleaf, Bean Validation, Spring Data JPA y conector MySQL.
- Código actual bajo `com.pingeek.pingeek`, organizado en `controller`, `model`, `repository` y `config`.
- Persistencia JPA observada en `Usuario`, `Producto`, `Categoria`; relación `Producto` → `Categoria`; el rol actual es un enum.
- Interfaces actuales de repositorio: `UsuarioRepository`, `ProductoRepository`, `CategoriaRepository`.
- No se afirma que la arquitectura objetivo de dominio/capas esté ya implementada.

## 2. Arquitectura objetivo

Mantener un único despliegue Spring Boot organizado por dominio y capas:

1. **Presentación:** controladores MVC y vistas Thymeleaf; validación de entradas en el límite.
2. **Aplicación:** servicios de casos de uso (por introducir cuando el alcance aprobado lo requiera); orquestación sin reglas de negocio en controladores.
3. **Dominio:** conceptos/reglas de catálogo, identidad/roles y, en incrementos posteriores, compra/pedido e inventario.
4. **Persistencia e integración:** repositorios JPA, configuración externa y adaptadores de servicios. El dominio no debe depender de una pasarela concreta.

Organización sugerida a futuro: paquetes/módulos `catalogo`, `identidad`, `inventario`, `pedidos` y `pagos`, cada uno con límites internos claros. Es una propuesta, no una descripción de paquetes ya existentes. No separar a microservicios en el MVP sin una decisión registrada.

## 3. Modelo de datos inicial

### Entidades observadas

| Entidad | Campos observados | Relación / notas |
|---|---|---|
| `Categoria` | `id`, `nombre` | Tabla `categorias`; identificador generado. |
| `Producto` | `id`, `nombre`, `descripcion`, `precio` entero, `stock`, `imagen`, `activo` | Tabla `productos`; relación `ManyToOne` a `Categoria`. |
| `Usuario` | `id`, `nombre`, `correo`, `clave`, `rol`, `activo` | Tabla `usuarios`; correo único; `rol` persistido como texto. `clave` debe contener solo hash BCrypt. |

### Posible evolución — no implementada ni aprobada

La necesidad de `Pedido`, `DetallePedido`, estados de pedido, dirección, eventos de inventario, auditoría y referencia de transacción debe decidirse con el PO al aclarar RN-03 y RN-05..RN-12. No guardar datos completos de tarjeta ni códigos de seguridad. La política de persistencia/retención y el modelo mínimo de datos personales requieren revisión de privacidad.

## 4. Decisiones de arquitectura (ADR)

### ADR-001 — Monolito modular

- **Estado:** propuesta aceptada como dirección inicial; formalización pendiente.
- **Contexto:** MVP pequeño, un repositorio y un despliegue reducen complejidad operativa.
- **Decisión:** conservar Spring Boot como monolito modular con límites por dominio y capas; no introducir microservicios sin evidencia y decisión explícita.
- **Consecuencias:** despliegue y transacciones simples; se deben vigilar dependencias entre dominios y evitar lógica de negocio en controladores.

### ADR-002 — MariaDB y JPA

- **Estado:** JPA comprobado; MariaDB pendiente de confirmación del entorno/PO.
- **Contexto:** las entidades y repositorios actuales usan Jakarta Persistence/Spring Data JPA. El proyecto declara conector MySQL; el archivo de propiedades contiene configuración local de una base compatible MySQL, por lo que este plan no copia ni documenta sus valores.
- **Decisión propuesta:** mantener JPA como abstracción de persistencia y confirmar MariaDB como motor destino antes de ajustar dialecto, driver, esquema y pruebas.
- **Consecuencias:** pruebas de integración deben ejecutarse contra el motor objetivo; revisar migraciones/esquema y compatibilidad antes del cierre. No asumir MariaDB ya configurado.

### ADR-003 — Seguridad, roles y BCrypt

- **Estado:** BCrypt y roles básicos observados; NFR-PIN-002 y autorización formal permanecen pendientes según checklist.
- **Contexto:** `AuthController` codifica/valida claves con BCrypt; `Rol` enumera `CLIENTE`, `GESTOR`, `INVENTARIO`, `DESPACHADOR`, `ADMIN`; `AccesoInterceptor` comprueba el rol en rutas protegidas. La prueba visible no valida seguridad y no se observó configuración de Spring Security.
- **Decisión propuesta:** conservar hash BCrypt, almacenar nunca claves en claro, denegar por defecto recursos protegidos y validar autorización con pruebas por rol. Confirmar configuración de sesión, CSRF, límites de intentos y requisitos de contraseñas con PO/equipo de seguridad.
- **Consecuencias:** pruebas específicas de login y acceso por rol y revisión de seguridad necesarias antes de declarar esta decisión verificada. No incluir ni repetir credenciales semilla.

### ADR-004 — Pasarela de pago simulada detrás de interfaz

- **Estado:** propuesta para un incremento futuro; no verificada en código.
- **Contexto:** no debe acoplarse el dominio a un proveedor y PinGeek no debe almacenar datos de tarjeta.
- **Decisión propuesta:** definir una interfaz de pago y adaptador simulado para pruebas/desarrollo solo después de que el PO confirme el flujo comercial, estados y reglas. En producción, integrar un proveedor autorizado sin manejar directamente credenciales de tarjeta.
- **Consecuencias:** definir idempotencia, resultado aprobado/rechazado, manejo de fallos y datos mínimos de referencia antes de implementar. No hay hoy evidencia de interfaz ni pasarela.

## 5. Plan del Sprint 1

1. Confirmar texto de HU-01..HU-03, criterios y reglas pendientes con PO.
2. Mantener el esqueleto y catálogo semilla como base verificada; comprobar los criterios de catálogo con evidencia trazable.
3. Completar validación independiente del registro, login y reglas por rol; no cerrar HU-02 solo por los checks individuales.
4. Aclarar y completar los criterios pendientes de HU-03; evitar considerar pantallas futuras como flujos funcionales.
5. Aprobar NFR y reglas de negocio; ejecutar las pruebas que correspondan y registrar artefactos/resultados.
6. Completar documentación SDD, matriz de trazabilidad, revisión cruzada y checklist de cierre de Sprint.

Las 14 tarjetas, responsables provisionales, dependencias, referencias y estado informado se encuentran en [tasks.md](tasks.md). Los datos reales de asignación y evidencia no se conocen; no inventarlos.
