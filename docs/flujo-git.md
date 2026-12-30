# Flujo de commits y PR

## Ramas (una por funcionalidad, desde main actualizada)
| Fase | Rama |
|---|---|
| 0 | chore/esqueleto |
| 1 | feat/auth-errores |
| 2 | feat/productos |
| 3 | feat/compras |
| 4 | feat/nomina |
| 5 | feat/frontend-<funcionalidad> |
| 6 | feat/usuarios |
| 7 | docs/entrega |
| 8 | docs/entrega |

El kit inicial (AGENTS.md, skills, docs) es el primer commit, directo en main.

## Al terminar una funcionalidad
1. Ejecutar `./mvnw verify` o `ng build` y mostrar el resultado. Si falla, no seguir.
2. Revisar `git status` y el diff: sin secretos, `.env` ni archivos generados.
3. **Pedir aprobación de commits**: listar mensaje y archivos de cada uno. Separar por
   cambio lógico (migración, lógica, pruebas), sin un único commit gigante.
4. Con la aprobación, hacer los commits.
5. **Pedir aprobación del PR**: mostrar título y descripción.
6. Con la aprobación: `git push -u origin <rama>` y `gh pr create --base main`.
7. El autor revisa y hace el merge. El agente no hace merge.
8. Tras el merge: `git switch main && git pull` antes de la siguiente fase.

## Mensajes (Conventional Commits)
    feat(purchasing): registra compra en una transacción
    test(purchasing): verifica rollback ante fallo intermedio

## Plantilla de PR
    ## Qué cambia
    ## Punto del núcleo que cubre
    ## Cómo probarlo
    ## Resultado de las pruebas
    ## Pendiente

## Prohibido
Squash, rebase o amend de lo publicado, force push y commits directos a main después
del primero. El merge es siempre con **merge commit**, para conservar el historial.
