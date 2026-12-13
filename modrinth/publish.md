# Публикация AutoInvisible на Modrinth

## Проект

| Поле | Значение |
|---|---|
| Название | AutoInvisible |
| Slug | `auto-invisible` (slug `autoinvisible` занят) |
| Project ID | `PzhLD7Ku` |
| URL | https://modrinth.com/mod/auto-invisible |
| Статус | draft (заявка на публикацию отправлена) |
| Тип | mod, Fabric, client-only |
| Категории | utility + game-mechanics |
| Лицензия | MIT |

## Версии 1.0.0

| Minecraft | Version ID | Файл |
|---|---|---|
| 1.21.4 | `VwDcpm4V` | `autoinvisible-1.0.0.jar` (6 550 B) |
| 1.21.11 | `pM9ejISl` | `autoinvisible-1.0.0.jar` (6 559 B) |
| 26.3 | `mR4X9SB6` | `autoinvisible-1.0.0.jar` (3 705 B) |

Среда всех версий — `client_only`, тип — release.

## Обновление версии

1. Поднять `mod_version` в `gradle.properties` нужной папки.
2. Собрать: `./gradlew build` → `build/libs/autoinvisible-<версия>.jar`.
3. Загрузить через `POST /v2/version` (multipart: `data` JSON + `file`), `project_id=PzhLD7Ku`, `environment=client_only`.
4. При необходимости обновить описание: `PATCH /v2/project/PzhLD7Ku`.
