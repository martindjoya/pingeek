# Reglas de trabajo con IA para PinGeek

## Autoridad y especificación

- La especificación aprobada por el PO es la fuente de verdad del producto. La IA puede señalar ambigüedades y proponer alternativas; **no puede cambiar la spec, inventar reglas ni decidir por el PO**.
- Antes de pedir implementación, indicar la tarea `T###` y el criterio de aceptación `AC-###.#` (y requisito `REQ-PIN-###` cuando aplique). Si falta esa referencia, pedir aclaración o limitarse a análisis/documentación.
- Si el código parece contradecir la spec, registrar la discrepancia y proponerla al PO; no alterar silenciosamente ninguno de los dos.
- Marcar lo que no se pudo comprobar en código como `[NO VERIFICADO EN CÓDIGO]` y las decisiones de producto como `[PENDIENTE DE CONFIRMAR CON PO]` o `[NECESITA ACLARACIÓN]`.

## Seguridad y privacidad

- No incluir secretos, credenciales reales, cadenas de conexión sensibles ni datos personales reales en prompts, código, commits, pruebas, documentación o bitácoras.
- Usar datos ficticios y marcadores inequívocos. No copiar a la documentación valores sensibles de archivos de configuración.
- No almacenar números de tarjeta ni códigos de seguridad. Las integraciones de pago deben respetar la interfaz y el alcance aprobados.
- Tratar los datos personales con minimización y de acuerdo con las decisiones de privacidad aprobadas y la Ley 1581 de 2012.

## Implementación y revisión

- Mantener el cambio dentro de la tarea; no editar `src/main` o `src/test` en tareas exclusivamente documentales.
- La IA debe resumir los archivos cambiados, las comprobaciones realizadas y las limitaciones. No afirmar pruebas ejecutadas o criterios cubiertos sin evidencia.
- Aplicar el principio de los cuatro ojos: quien hace el cambio no lo valida. Una persona distinta revisa el diff, la correspondencia con tarea/spec y resultados de pruebas antes de aceptar o cerrar la tarjeta.
- No cerrar una historia solo porque sus criterios individuales figuren marcados: confirmar también las condiciones de cierre acordadas y la validación independiente.

## Registro y escalamiento

- Registrar en [docs/ia/bitacora.md](docs/ia/bitacora.md) el propósito de la asistencia de IA, los cambios aceptados/revisados, la evidencia y lo que falta revisar.
- Convertir supuestos, contradicciones y reglas incompletas en preguntas o sugerencias explícitas para el PO; no completarlas por inferencia.
- Mantener la matriz [docs/trazabilidad.md](docs/trazabilidad.md) sincronizada con la especificación, tareas y pruebas.
- Antes de commit, revisar el diff completo y confirmar que no se agregaron secretos, datos reales, cambios fuera de alcance ni archivos fuente en una tarea de documentación.
