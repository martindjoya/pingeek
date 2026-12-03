# Tareas trazables — Sprint 1

Versión: 1.0  
Estado: 14 tarjetas planificadas; asignaciones nominales pendientes.

**Convenciones:** responsables y validadores son campos por asignar con el equipo/PO; no son nombres reales. Cada validador debe ser una persona distinta del implementador. Los estados de criterios reflejan el checklist facilitado; el estado de cada tarjeta es una lectura de planificación y no sustituye la revisión o cierre formal.

| ID | Tarjeta | Responsable | Valida (distinto) | Depende de | Criterio / requisito | Estado actual |
|---|---|---|---|---|---|---|
| T001 | Confirmar esqueleto técnico y datos semilla del catálogo | [PENDIENTE DE ASIGNAR] | [PENDIENTE DE ASIGNAR] | — | Base MVP; 30 productos/5 categorías | Verificado [x] según checklist |
| T002 | Mostrar catálogo y estado vacío | [PENDIENTE DE ASIGNAR] | [PENDIENTE DE ASIGNAR] | T001 | AC-001.1, AC-001.2 / REQ-PIN-001 | Criterios [x] |
| T003 | Consultar detalle de producto activo | [PENDIENTE DE ASIGNAR] | [PENDIENTE DE ASIGNAR] | T001 | AC-002.1 / REQ-PIN-002 | Criterio [x] |
| T004 | Buscar productos por texto | [PENDIENTE DE ASIGNAR] | [PENDIENTE DE ASIGNAR] | T002 | AC-003.1 / REQ-PIN-003 | Criterio [x] |
| T005 | Filtrar por categoría y navegar páginas | [PENDIENTE DE ASIGNAR] | [PENDIENTE DE ASIGNAR] | T002 | AC-003.2, AC-004.1, AC-004.2 / REQ-PIN-003..004 | Criterios [x] |
| T006 | Registrar cuenta de cliente | [PENDIENTE DE ASIGNAR] | [PENDIENTE DE ASIGNAR] | — | AC-005.1 / REQ-PIN-005 | Criterio [x]; cierre HU-02 pendiente |
| T007 | Validar registro incompleto o duplicado | [PENDIENTE DE ASIGNAR] | [PENDIENTE DE ASIGNAR] | T006 | AC-005.2 / REQ-PIN-005 | Criterio [x]; cierre HU-02 pendiente |
| T008 | Iniciar sesión y dirigir según rol | [PENDIENTE DE ASIGNAR] | [PENDIENTE DE ASIGNAR] | T006 | AC-006.1 / REQ-PIN-006 | Criterio [x]; cierre HU-02 pendiente |
| T009 | Denegar acceso con credenciales inválidas o cuenta inactiva | [PENDIENTE DE ASIGNAR] | [PENDIENTE DE ASIGNAR] | T008 | AC-006.2 / REQ-PIN-006 | Criterio [x]; cierre HU-02 pendiente |
| T010 | Definir y validar acceso del cliente por rol | [PENDIENTE DE ASIGNAR] | [PENDIENTE DE ASIGNAR] | T008 | AC-007.1, AC-007.2 / REQ-PIN-007 | Parcial: AC-007.1 [x], AC-007.2 [ ] |
| T011 | Confirmar navegación pública y acceso a detalle | [PENDIENTE DE ASIGNAR] | [PENDIENTE DE ASIGNAR] | T002, T003 | AC-008.1, AC-008.2 / REQ-PIN-008 | Criterios [x] |
| T012 | Aclarar y especificar flujo de cliente HU-03 | [PENDIENTE DE ASIGNAR] | [PENDIENTE DE ASIGNAR] | — | AC-009.1, AC-009.2 / REQ-PIN-009 | Pendiente [ ]; requiere PO |
| T013 | Aprobar NFR, privacidad y reglas RN-01..RN-12 | [PENDIENTE DE ASIGNAR] | [PENDIENTE DE ASIGNAR] | T012 | NFR-PIN-001..004; RN-01..RN-12 | Pendiente [ ]; NFR-001 [x], resto indicado en spec |
| T014 | Completar trazabilidad, puertas SDD, revisión cruzada y cierre | [PENDIENTE DE ASIGNAR] | [PENDIENTE DE ASIGNAR] | T002, T003, T004, T005, T006, T007, T008, T009, T010, T011, T012, T013 | Matriz, pruebas, cierre de HU y Sprint | Pendiente [ ] |

## Criterios de gestión

- No marcar una tarjeta como cerrada hasta tener evidencia vinculada, revisión por otra persona y las condiciones de cierre de historia satisfechas.
- Los IDs son estables. Si la planificación aprobada original difiere, comparar y corregir con PO antes de usar esta tabla como baseline.
- Las dependencias son propuestas de secuencia técnica; revisar con el equipo antes de comprometerlas en Scrum.
- Ninguna asignación se ha confirmado. Sustituir marcadores con roles/nombres de trabajo aprobados, sin incluir datos personales no necesarios.
