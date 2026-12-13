# AutoInvisible

A client-side Fabric mod that watches your hotbar and automatically drinks an invisibility potion when the effect expires or is missing.

No need to watch a timer mid-fight: as long as a potion is in your hotbar, the mod keeps your invisibility up.

---

## What it does

- **Watches the hotbar** — checks slots 1–9 for an invisibility potion.
- **Drinks ahead of time** — when the effect is missing or has less than **12 seconds** left.
- **Handles normal and long potions** — `Potion of Invisibility` (3:00) and `Long Invisibility` (8:00).
- **Stays out of the way** — while the effect lasts longer than 12 seconds, the mod does nothing.
- **Never interrupts other actions** — it will not start drinking if you are already using an item (food, another potion).
- **No spamming** — a 3-second pause after each attempt.
- **Toggle keybind** — assign one under `Options → Controls → AutoInvisible` (unbound by default). Press it to enable or disable the mod; the state is shown in the action bar.

## How it works

| Step | What happens |
|---|---|
| 1 | The mod looks for an invisibility potion in the hotbar |
| 2 | It checks the effect: missing or 12 seconds or less |
| 3 | It selects the potion slot and uses the potion |
| 4 | It waits 3 seconds and checks the effect again |

In 1.21.x the mod does not drink while an inventory or chat screen is open, so it never gets in your way. In 26.3 there is no such check: the mod keeps working even when the game window is not focused.

## Why you need it

Invisibility matters in PvP and on servers where griefing is common. The effect often runs out at the worst possible moment — the mod drinks the next potion in advance, so you never have to watch the timer.

## Supported versions

| Minecraft | Fabric Loader | Java |
|---|---|---|
| 1.21.4 | 0.16+ | 21+ |
| 1.21.11 | 0.16+ | 21+ |
| 26.3 | 0.16+ | 25 |

Download the jar that matches your game version.

## Installation

1. Install **Fabric Loader** for your Minecraft version.
2. Download **Fabric API** and put it in the `mods` folder.
3. Put `autoinvisible-1.0.1.jar` into `.minecraft/mods`.
4. Launch the game and place an invisibility potion in your hotbar.

The mod is client-side — you do not need to install it on the server.

## FAQ

**Where should the potion be?**
In the hotbar (slots 1–9). The mod does not take potions from the inventory.

**Are splash and lingering potions supported?**
No. The mod only drinks regular potions that a player can drink.

**Can I change the 12-second threshold?**
Not in the current version — the value is hardcoded.

**Does it work if the effect is completely gone?**
Yes, it will drink a potion as soon as one appears in the hotbar.

**Is this cheating?**
The mod does not bypass anti-cheat and does not change game behaviour — it uses a potion the way a player would. However, automation may violate the rules of a specific server: check the rules before using it.

## Disclaimer

Automatic item use may violate the rules of some servers. Use the mod at your own risk and only where it is allowed.

---

## Русский

Клиентский Fabric-мод, который следит за хотбаром и сам выпивает зелье невидимости, когда эффект заканчивается или пропадает.

Не нужно отвлекаться на таймер посреди боя: мод держит невидимость включённой, пока зелье лежит в хотбаре.

### Что делает мод

- **Следит за хотбаром** — проверяет слоты 1–9 на зелье невидимости.
- **Пьёт заранее** — когда эффекта нет или осталось меньше **12 секунд**.
- **Пьёт обычные и длинные зелья** — `Potion of Invisibility` (3:00) и `Long Invisibility` (8:00).
- **Не мешает** — пока эффект длится дольше 12 секунд, мод ничего не трогает.
- **Не прерывает другие действия** — не начинает питьё, если вы уже используете предмет (еда, другое зелье).
- **Без спама** — после попытки пауза 3 секунды.
- **Кнопка включения/выключения** — назначается в `Настройки → Управление → AutoInvisible` (по умолчанию не назначена). Состояние показывается над хотбаром.

### Как это работает

| Шаг | Что происходит |
|---|---|
| 1 | Мод ищет зелье невидимости в хотбаре |
| 2 | Проверяет эффект: нет или осталось ≤ 12 секунд |
| 3 | Выбирает слот с зельем и использует его |
| 4 | Ждёт 3 секунды и снова проверяет эффект |

В версиях 1.21.x мод не пьёт при открытом инвентаре или чате — чтобы не мешать. В 26.3 такой проверки нет: мод работает, даже если вы отошли от окна.

### Зачем это нужно

Невидимость часто нужна в PvP и на серверах с гриферством. Эффект заканчивается в самый неподходящий момент — мод выпивает следующее зелье заранее, и вам не приходится следить за таймером.

### Поддерживаемые версии

| Minecraft | Fabric Loader | Java |
|---|---|---|
| 1.21.4 | 0.16+ | 21+ |
| 1.21.11 | 0.16+ | 21+ |
| 26.3 | 0.16+ | 25 |

### Установка

1. Установите **Fabric Loader** для нужной версии Minecraft.
2. Скачайте **Fabric API** и положите его в папку `mods`.
3. Положите `autoinvisible-1.0.1.jar` в `.minecraft/mods`.
4. Запустите игру и положите зелье невидимости в хотбар.

### Дисклеймер

Автоматическое использование предметов может нарушать правила отдельных серверов. Используйте мод на свой риск и только там, где это разрешено.
