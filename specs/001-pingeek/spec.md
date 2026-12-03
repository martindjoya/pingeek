# Especificación de PinGeek — MVP 1 / Sprint 1

Versión: 1.0  
Estado: borrador de trabajo; requiere revisión cruzada y aprobación del PO.  
Fecha: 2026-12-03

> **Lectura del estado:** las marcas `[x]` y `[ ]` reproducen el checklist de Sprint 1 proporcionado para esta documentación; no significan que esta tarea haya vuelto a ejecutar pruebas. Las descripciones de criterios ausentes del repositorio son una redacción provisional y deben cotejarse con el checklist original y confirmarse con el PO. Los hechos del código se distinguen de los requisitos objetivo.

## 1. Visión y alcance

PinGeek es una tienda en línea de pines y productos geek, construida como monolito modular Java 21 / Spring Boot. El MVP busca habilitar exploración de catálogo, acceso de usuarios y el flujo de cliente priorizado para el primer incremento. El objetivo del Sprint 1 es establecer la base y verificar HU-01 a HU-03; la lista de chequeo aún no declara cerradas HU-02 ni HU-03.

**Fuera del alcance verificable de este Sprint:** capacidades comerciales o administrativas que solo tengan pantallas de marcador, pagos reales, almacenamiento de tarjeta y decisiones de negocio no aprobadas. La existencia de una ruta no demuestra la implementación de la funcionalidad asociada.

### Evidencia observada en el repositorio

- `pom.xml` declara Java 21, Spring Boot, Spring MVC, Thymeleaf, validación, Spring Data JPA y el conector MySQL.
- Paquete raíz actual: `com.pingeek.pingeek`. Clases observadas: `controller.AuthController`, `controller.CatalogoController`, `controller.PanelController`; modelos `model.Usuario`, `Producto`, `Categoria`, `Rol`; repositorios JPA correspondientes; configuración `config.DataLoader`, `AccesoInterceptor`, `WebConfig`.
- `DataLoader` crea cinco categorías y seis productos de diseño textual ficticio por categoría (30 productos); también incluye usuarios semilla. No reproducir sus datos de acceso aquí.
- Rutas observadas: `/`, `/catalogo`, `/producto/{id}`, `/login`, `/registro`, `/inicio`, `/logout`, `/cliente/pedidos`, `/gestor/productos`, `/inventario/stock`, `/despacho/pedidos`, `/admin/inventario`, `/admin/pedidos`, `/admin/auditoria`. Varias vistas del panel declaran explícitamente capacidades para sprints futuros.
- La única prueba fuente visible es `PingeekApplicationTests.contextLoads()`. No constituye evidencia automatizada de cada criterio de aceptación.
- El código observado usa BCrypt para codificar y comparar claves y un interceptor MVC para comprobar roles en rutas de panel. No se encontró configuración de Spring Security ni evidencia de pruebas de autorización.
- El repositorio configura persistencia compatible con MySQL; MariaDB como servidor objetivo aún debe confirmarse.

## 2. Historias de usuario del MVP 1

Los enunciados siguientes resumen el alcance y son provisionales cuando no hay texto de historia original disponible.

### HU-01 — Explorar el catálogo `[x]` (historia según checklist)

Como visitante, quiero explorar, buscar y consultar productos para encontrar productos de PinGeek que me interesen.

| Requisito | Enunciado EARS | Criterio Given / When / Then | Estado checklist |
|---|---|---|---|
| REQ-PIN-001 | Cuando un visitante solicite el catálogo, el sistema deberá mostrar productos activos con nombre, precio e indicación de disponibilidad. | **AC-001.1** Dado que existen productos activos, cuando se abre el catálogo, entonces se muestran sus datos resumidos y su disponibilidad. | [x] |
| REQ-PIN-001 | Cuando no haya productos que mostrar, el sistema deberá informar que no se encontraron productos. | **AC-001.2** Dado que la búsqueda no encuentra productos activos, cuando se muestra el resultado, entonces se presenta un estado vacío entendible. | [x] |
| REQ-PIN-002 | Cuando se solicite un producto activo por identificador, el sistema deberá mostrar su detalle; si no existe o está inactivo, deberá volver al catálogo. | **AC-002.1** Dado un producto activo / inexistente o inactivo, cuando se solicita su detalle, entonces se muestra el detalle / se redirige al catálogo respectivamente. | [x] |
| REQ-PIN-003 | Cuando se envíe una búsqueda textual, el sistema deberá limitar el catálogo a los productos que coincidan con el texto. | **AC-003.1** Dado un catálogo con nombres distintos, cuando se busca un texto, entonces los resultados coincidentes se muestran y los restantes se excluyen. | [x] |
| REQ-PIN-003 | Cuando se seleccione una categoría, el sistema deberá filtrar los productos por esa categoría. | **AC-003.2** Dado un catálogo con más de una categoría, cuando se selecciona una, entonces se muestran solo productos de esa categoría. | [x] |
| REQ-PIN-004 | Cuando haya más resultados que los permitidos por página, el sistema deberá permitir navegar entre páginas y conservar los filtros activos. | **AC-004.1** Dado un resultado paginado, cuando se avanza o retrocede, entonces se muestra la página correspondiente. | [x] |
| REQ-PIN-004 | Cuando se navegue por resultados filtrados, el sistema deberá conservar los parámetros de búsqueda y categoría. | **AC-004.2** Dado que hay filtros activos, cuando se cambia de página, entonces los filtros siguen aplicados. | [x] |

### HU-02 — Crear cuenta e iniciar sesión `[ ]` (historia aún sin cierre completo)

Como cliente o usuario con rol, quiero registrarme o iniciar sesión para acceder a las funciones permitidas para mi cuenta. El alcance detallado de HU-02 debe confirmarse contra la historia original.

| Requisito | Enunciado EARS | Criterio Given / When / Then | Estado checklist |
|---|---|---|---|
| REQ-PIN-005 | Cuando un visitante envíe un registro válido, el sistema deberá crear una cuenta de cliente; deberá rechazar datos obligatorios ausentes y un correo duplicado. | **AC-005.1** Dado un registro válido, cuando se envía, entonces se crea la cuenta y se continúa al acceso. | [x] |
| REQ-PIN-005 | Cuando falten datos obligatorios o el correo ya esté registrado, el sistema deberá informar el error sin crear otra cuenta. | **AC-005.2** Dado un registro incompleto o duplicado, cuando se envía, entonces se muestra un error y no se crea una cuenta duplicada. | [x] |
| REQ-PIN-006 | Cuando un usuario envíe credenciales correctas de una cuenta activa, el sistema deberá iniciar sesión y dirigirlo según el rol asignado. | **AC-006.1** Dado un usuario activo con credenciales correctas, cuando inicia sesión, entonces se establece su sesión y se dirige al destino del rol. | [x] |
| REQ-PIN-006 | Cuando las credenciales sean incorrectas o la cuenta esté inactiva, el sistema deberá denegar el acceso sin revelar cuál dato falló. | **AC-006.2** Dado un intento inválido, cuando se inicia sesión, entonces el acceso se deniega con un mensaje genérico. | [x] |

**Cierre HU-02:** permanece `[ ]` aunque sus cuatro criterios figuren `[x]`; falta cierre formal/validación integral según el checklist y revisión independiente.

### HU-03 — Acceder a funciones de cliente `[ ]` (historia aún sin cierre completo)

El enunciado y el alcance exactos de HU-03 no están en los archivos existentes. La tabla conserva los IDs/estados suministrados; la redacción es un borrador de requisitos de acceso y flujo de cliente, no una afirmación de que haya carrito o compra implementados. **Confirmar la historia y los criterios con el PO.**

| Requisito | Enunciado EARS provisional | Criterio Given / When / Then provisional | Estado checklist |
|---|---|---|---|
| REQ-PIN-007 | Cuando el usuario solicite una función exclusiva de su rol, el sistema deberá permitirla únicamente si su sesión y rol son válidos. | **AC-007.1** Dado un usuario autenticado con rol permitido, cuando solicita una función autorizada, entonces puede acceder. | [x] |
| REQ-PIN-007 | Cuando un usuario no autenticado o de otro rol solicite una función restringida, el sistema deberá impedir el acceso. | **AC-007.2** Dado un usuario sin sesión o con rol distinto, cuando solicita la función, entonces se le deniega o redirige el acceso. | [ ] |
| REQ-PIN-008 | Cuando el cliente abra el área pública del MVP, el sistema deberá presentarle la navegación y el contenido disponible sin exigir una cuenta para explorar el catálogo. | **AC-008.1** Dado un visitante, cuando abre el catálogo, entonces puede explorarlo sin iniciar sesión. | [x] |
| REQ-PIN-008 | Cuando un producto no esté disponible para consulta, el sistema deberá evitar presentar un detalle válido de ese producto. | **AC-008.2** Dado un producto inexistente o inactivo, cuando se solicita el detalle, entonces no se muestra como producto disponible. | [x] |
| REQ-PIN-009 | Cuando se defina el flujo comercial de cliente, el sistema deberá aplicar las reglas de negocio aprobadas y presentar el resultado de forma comprensible. | **AC-009.1** Dado el flujo de cliente aprobado por el PO, cuando se completa el paso definido, entonces el sistema muestra el resultado esperado. | [ ] |
| REQ-PIN-009 | Cuando ocurra un error o condición no permitida en ese flujo, el sistema deberá impedir una operación inconsistente e informar al usuario. | **AC-009.2** Dada una condición de error definida por el PO, cuando ocurre, entonces la operación no se confirma y se informa el motivo. | [ ] |

**Cierre HU-03:** `[ ]`. Los criterios pendientes y el propio alcance requieren aclaración; no asumir carrito, pedidos, pagos u otra conducta sin aprobación.

## 3. Requisitos no funcionales

| ID | Requisito | Estado | Evidencia / pendiente |
|---|---|---|---|
| NFR-PIN-001 | El sistema deberá presentar mensajes comprensibles para estados vacíos, errores de validación y operaciones no permitidas. | [x] | Estado provisto por el checklist. No se ha vuelto a ejecutar una revisión de usabilidad en esta tarea documental. |
| NFR-PIN-002 | El sistema deberá almacenar contraseñas usando BCrypt y nunca en texto plano. | [ ] | BCrypt aparece en el código observado; la verificación formal de seguridad y de criterios permanece pendiente según checklist. |
| NFR-PIN-003 | El sistema deberá proteger los datos personales conforme a la Ley 1581 de 2012, recolectar solo lo necesario y no almacenar datos de tarjeta. | [ ] | Aprobación de privacidad, tratamiento, retención, derechos y alcance legal pendiente. |
| NFR-PIN-004 | El sistema deberá cumplir una meta acordada de disponibilidad, rendimiento y compatibilidad en el entorno objetivo. | [ ] | Umbrales, navegadores/dispositivos y método de prueba: `[PENDIENTE DE CONFIRMAR CON PO]`. No inferir objetivos cuantitativos. |

## 4. Reglas de negocio RN-01 a RN-12

Las reglas de la Tabla 12 no están presentes en la documentación del repositorio inspeccionada. Se registran como preguntas pendientes, no como decisiones tomadas. Todas requieren aclaración con el PO antes de implementar o aceptar flujos relacionados.

| Regla | Tema a definir (no es decisión vigente) | Estado |
|---|---|---|
| RN-01 | Cómo se determina el precio final y cómo se muestran moneda, descuentos e impuestos. | [NECESITA ACLARACIÓN] |
| RN-02 | Si se permiten descuentos/promociones y cómo se combinan. | [NECESITA ACLARACIÓN] |
| RN-03 | Cuándo y cómo se descuenta o reserva stock. | [NECESITA ACLARACIÓN] |
| RN-04 | Qué ocurre ante stock cero, stock insuficiente o cambios concurrentes. | [NECESITA ACLARACIÓN] |
| RN-05 | Límites de unidades por producto y tamaño de una compra. | [NECESITA ACLARACIÓN] |
| RN-06 | Datos mínimos de cliente y dirección requeridos para una compra. | [NECESITA ACLARACIÓN] |
| RN-07 | Métodos de pago admitidos; alcance y estados de la pasarela simulada. | [NECESITA ACLARACIÓN] |
| RN-08 | Cuándo una compra se considera confirmada y qué comprobante se presenta. | [NECESITA ACLARACIÓN] |
| RN-09 | Estados y transiciones válidas del pedido y roles que pueden ejecutarlas. | [NECESITA ACLARACIÓN] |
| RN-10 | Política y plazo de cancelación, devolución y reembolso. | [NECESITA ACLARACIÓN] |
| RN-11 | Tarifas, cobertura y cálculo de despacho/entrega. | [NECESITA ACLARACIÓN] |
| RN-12 | Plazo y condiciones de conservación de registros, datos personales y auditoría. | [NECESITA ACLARACIÓN] |

## 5. Puertas SDD y verificación del Sprint 1

| Elemento | Estado actual |
|---|---|
| Esqueleto técnico y aproximadamente 30 productos ficticios en cinco categorías | [x] verificado |
| HU-01 y sus criterios listados | [x] según checklist |
| HU-02 y sus criterios individuales | Criterios [x]; historia [ ] sin cierre completo |
| HU-03 | AC-007.1, AC-008.1 y AC-008.2 [x]; AC-007.2, AC-009.1 y AC-009.2 [ ]; historia [ ] |
| NFR-PIN-001 | [x] |
| NFR-PIN-002, NFR-PIN-003 y aclaraciones de RN-01..RN-12 | [ ] |
| Documentación, puertas SDD, trazabilidad y revisión cruzada | [ ] |
| Cierre del Sprint 1 | [ ] |

El estado reportado no sustituye la evidencia concreta de prueba. Registrar tipo de prueba, identificador/ubicación, resultado y validador en [docs/trazabilidad.md](../../docs/trazabilidad.md). Persona que implementa y persona que valida deben ser distintas.
