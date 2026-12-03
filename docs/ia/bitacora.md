# Bitácora de asistencia de IA

## Entrada inicial — documentación de Sprint 1

- **Fecha:** 2026-12-03
- **Solicitud:** generar/organizar la constitución, reglas para IA, especificación MVP 1/Sprint 1, plan técnico/ADRs, 14 tareas, matriz de trazabilidad y esta bitácora.
- **Límites solicitados:** no revelar secretos ni datos reales; no modificar `src/main` ni `src/test`; respetar los estados del checklist indicados por el usuario.
- **Inspección realizada:** se revisaron `pom.xml`, las clases de controladores, modelos, repositorios y configuración bajo `src/main/java/com/pingeek/pingeek`, la prueba fuente bajo `src/test`, la plantilla del catálogo y `HELP.md`. No se encontró en el repositorio la checklist original ni documentación de las historias.
- **Hechos de código usados:** Java 21; Spring MVC/Thymeleaf/JPA; catálogo y rutas observadas; entidades `Usuario`, `Producto`, `Categoria`; roles y BCrypt; carga semilla de 30 productos en cinco categorías. Las vistas de panel identifican ciertas funciones como futuras. La prueba fuente visible solo carga el contexto.
- **Archivos preparados:** `constitution.md`, `AGENTS.md`, `specs/001-pingeek/spec.md`, `specs/001-pingeek/plan.md`, `specs/001-pingeek/tasks.md`, `docs/trazabilidad.md` y `docs/ia/bitacora.md`.
- **Qué se acepta de momento:** estructura documental y mapeo preliminar de requisitos/criterios/tareas, siempre sujeto a revisión; marcas de estado copiadas del checklist descrito por el usuario, no re-ejecutadas.
- **Qué revisó la IA:** concordancia de nombres/rutas con código inspeccionado y distinción entre observaciones de código, estados suministrados y propuestas.
- **Pendiente de otra persona:** revisar el diff completo, descripciones propuestas de Given/When/Then, mapeo tareas↔criterios, dependencias y evidencias; comprobar que no haya afirmaciones no respaldadas. La validación debe hacerla alguien distinto de quien realice cualquier cambio posterior.
- **Pendiente del PO:** confirmar texto original de HU-01..HU-03 y especialmente HU-03/AC-007..009; reglas RN-01..RN-12; NFR-PIN-004 y sus umbrales; alcance de datos personales y reglas de privacidad; confirmar MariaDB como motor; confirmar responsables, validadores y las 14 tarjetas contra la planificación oficial.
- **Puertas y cierre:** documentación, puertas SDD, matriz definitiva, revisión cruzada y cierre de Sprint permanecen `[ ]`. HU-02 conserva cierre `[ ]` aunque los cuatro AC individuales estén `[x]`; HU-03 sigue `[ ]`.
- **Seguridad:** no se incorporaron credenciales, cadenas de conexión ni datos personales reales. Los valores sensibles de configuración/fixtures se omitieron deliberadamente.
- **Validación ejecutada en esta entrada:** inspección de archivos; no se ejecutaron pruebas ni build porque el cambio es exclusivamente documental.
