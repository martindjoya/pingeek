# Constitución de PinGeek

Versión: 1.0  
Estado: borrador para revisión humana y aprobación del Product Owner (PO).

## 1. Propósito y alcance

PinGeek es una tienda en línea de pines y productos geek. El proyecto busca entregar el producto incrementalmente con Scrum y **Spec-Driven Development (SDD)**: primero se acuerdan requisitos y criterios verificables; después se planifica, implementa, prueba y registra la evidencia.

El MVP contempla catálogo de productos, cuenta y acceso por roles, y los flujos comerciales que se prioricen con el PO. El Sprint 1 documentado en [specs/001-pingeek/spec.md](specs/001-pingeek/spec.md) se limita a HU-01, HU-02 y HU-03 y conserva exactamente los estados indicados en el checklist suministrado para esta documentación.

## 2. Objetivos y no-objetivos

**Objetivos**

- Facilitar la exploración de productos originales de PinGeek y la compra segura, sujeto a priorización y confirmación de las historias.
- Mantener una arquitectura sencilla que permita evolucionar por dominios sin separar el despliegue en microservicios prematuramente.
- Proteger los datos personales, las credenciales y la información de pago.
- Mantener trazabilidad entre historias, requisitos, criterios, pruebas y tareas.

**No-objetivos o límites explícitos**

- No reproducir personajes, logotipos, arte, marcas ni otros activos de terceros sin autorización. El catálogo debe usar diseño propio y contenido ficticio o autorizado.
- No almacenar ni procesar directamente números de tarjeta, códigos de seguridad ni credenciales financieras.
- No dar por implementadas funciones futuras (p. ej., gestión real de pedidos, auditoría o pagos) porque existan rutas o pantallas de marcador.
- No convertir decisiones pendientes de negocio en comportamiento definitivo sin aprobación del PO.

## 3. Principios

1. **Spec antes del cambio:** toda modificación de producto debe enlazar a una historia, requisito y criterio aprobado. La IA no cambia la especificación ni decide producto por sí sola.
2. **Privacidad desde el diseño:** aplicar minimización, finalidad, acceso restringido, retención definida y manejo seguro conforme a la Ley 1581 de 2012 y normas aplicables. La interpretación legal debe validarse con el responsable competente; este documento no constituye asesoría jurídica.
3. **Datos de pago:** usar una pasarela externa o simulada detrás de una interfaz. PinGeek no conserva datos de tarjeta. Definir con el PO qué datos mínimos de transacción sí se pueden guardar.
4. **Monolito modular:** desplegar inicialmente como una aplicación Java/Spring Boot, con límites por dominio y dependencias explícitas. Evitar acoplamientos que impidan separar módulos si el crecimiento lo justifica.
5. **Calidad verificable:** cada criterio debe tener prueba automatizada o manual identificable; los resultados deben ser reproducibles y no declararse verificados sin evidencia.
6. **Trazabilidad:** conservar IDs `REQ-PIN-###`, `AC-###.#` y `T###` estables. Documentar cambios de estado, excepciones y decisiones.
7. **Revisión por cuatro ojos:** quien implementa no valida su propio cambio. Otra persona revisa el diff, la especificación relacionada y la evidencia antes de aceptar.
8. **Datos seguros en desarrollo:** emplear fixtures ficticios, sin información personal real, credenciales ni secretos en documentación, código o registros.
9. **Transparencia:** diferenciar lo observado en el código de lo planeado, lo verificado por checklist y lo pendiente de confirmación.

## 4. Arquitectura y calidad

La arquitectura objetivo es un monolito modular con separación por dominios y capas (presentación, aplicación, dominio y persistencia). La estructura actual comprobada es un punto de partida Spring MVC en `com.pingeek.pingeek`, con paquetes `controller`, `model`, `repository` y `config`; no se debe describirla como módulos de dominio ya implementados.

Los cambios deben ser pequeños, coherentes con la especificación, validados con pruebas adecuadas y revisados. No se acepta una puerta SDD como aprobada si faltan trazabilidad, evidencia o una validación independiente. El estado actual de las puertas del Sprint 1 sigue pendiente.

## 5. Gobierno de la constitución

El PO aprueba alcance, reglas de negocio y criterios. El equipo puede proponer opciones, pero las decisiones pendientes se registran como `[PENDIENTE DE CONFIRMAR CON PO]` o `[NECESITA ACLARACIÓN]`. Modificar estos principios requiere revisión del equipo y registro de la decisión.
