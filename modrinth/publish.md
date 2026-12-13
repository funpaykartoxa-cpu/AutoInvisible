# Публикация AutoInvisible

## Проект

| Поле | Значение |
|---|---|
| Название | AutoInvisible |
| Slug | `auto-invisible` (slug `autoinvisible` занят) |
| Project ID | `PzhLD7Ku` |
| URL | https://modrinth.com/mod/auto-invisible |
| Статус | processing (отправлен на проверку, `in_review=true`) |
| Тип | mod, Fabric, client-only |
| Категории | utility + game-mechanics |
| Лицензия | MIT |
| Иконка | 512×512 PNG |
| Обложка | `modrinth/cover.png` 1280×720, featured в галерее |
| Язык | сводка и описание — английский первым, русский ниже |
| Исходники | https://github.com/funpaykartoxa-cpu/AutoInvisible |
| Issues | https://github.com/funpaykartoxa-cpu/AutoInvisible/issues |

## Версии 1.0.0

| Minecraft | Version ID | Файл |
|---|---|---|
| 1.21.4 | `qYrDo8pk` | `autoinvisible-1.0.0.jar` (4 367 B) |
| 1.21.11 | `rULuR9XQ` | `autoinvisible-1.0.0.jar` (4 376 B) |
| 26.3 | `kD5VGfWH` | `autoinvisible-1.0.0.jar` (4 464 B) |

Среда всех версий — `client_only`, тип — release, зависимость — Fabric API (`required`, проект `P7dR8mSH`).

## Обновление версии

1. Поднять `mod_version` в `gradle.properties` нужной папки.
2. Собрать: `./gradlew clean build` → `build/libs/autoinvisible-<версия>.jar`.
3. Загрузить через `POST /v2/version` (multipart: `data` JSON + `file`), `project_id=PzhLD7Ku`, `environment=client_only`, зависимость Fabric API.
4. При необходимости обновить описание: `PATCH /v2/project/PzhLD7Ku`.

## Чек-лист публикации

- [x] Проект создан на Modrinth, slug `auto-invisible`, название AutoInvisible
- [x] Иконка 512×512 загружена
- [x] Описание RU + EN в `modrinth/description.md`
- [x] Категории: `utility`, `game-mechanics`
- [x] Environment: client-only, сервер не требуется
- [x] Лицензия MIT (в проекте, в `LICENSE` и в `fabric.mod.json`)
- [x] Три версии: 1.21.4 / 1.21.11 / 26.3, Fabric, release
- [x] Fabric API указан обязательной зависимостью во всех версиях
- [x] Сборка `clean build` успешна для всех трёх версий
- [x] GitHub-репозиторий public с README, LICENSE и .gitignore
- [x] В проекте Modrinth указаны Source и Issues
- [x] Сводка на английском (требование модерации)
- [x] Описание: английский перевод первым, русский ниже
- [x] Обложка 1280×720 загружена как featured
- [x] Маркировка контента проверена (AI content: code/assets/text)
- [x] Проект отправлен на проверку (`in_review=true`, статус processing)
- [ ] Публичная страница откроется после одобрения модерацией
