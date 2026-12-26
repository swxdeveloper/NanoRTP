# NanoRTP

Телепортация игроков по серверу: ближний RTP, дальний RTP и RTP рядом с случайным игроком.

## Что делает

- `/rtp` — телепорт на безопасную случайную точку поблизости (радиус `near.min-radius..max-radius`, по умолчанию 300–1500).
- `/rtpfar` — телепорт далеко (радиус `far.min-radius..max-radius`, по умолчанию 1500–3000).
- `/rtpregion` — телепорт рядом с случайным онлайн-игроком (`region.radius` от него, не меньше `region.min-distance`).
- Откат неудачных попыток (`settings.max-attempts`) и кулдаун между телепортами (`settings.cooldown-seconds`).
- Ограничение только безопасных миров (`enabled-worlds`) — без падений: поиск безопасной точки в горизонтальной плоскости.
- `/nanortp reload` — перечитывает config.yml без рестарта сервера.

## Структура проекта

```
NanoRTP/
├── pom.xml
├── proguard.conf               (правила обфускации ProGuard)
└── src/main/
    ├── java/me/swx/nanortp/
    │   ├── NanoRTP.java               (главный класс)
    │   ├── command/                   (/rtp, /rtpfar, /rtpregion, /nanortp)
    │   ├── config/ConfigManager.java  (конфиг)
    │   ├── teleport/CooldownManager.java, TeleportManager.java
    │   └── util/MessageUtil.java
    └── resources/
        ├── plugin.yml
        └── config.yml
```

## Сборка

Нужны: JDK 16+ и Maven. Проект дополнительно обфусцирован через ProGuard.

1. Соберите Spigot API для 1.16.5 (или скачайте нужную версию):
   ```
   java -jar BuildTools.jar --rev 1.16.5
   ```
2. В папке проекта:
   ```
   mvn clean package
   ```
3. Готовый плагин: `target/NanoRTP.jar` — киньте в папку `plugins/` сервера.

## Настройка

Все параметры — в `plugins/NanoRTP/config.yml`:

- `settings.cooldown-seconds` — кулдаун между телепортами (по умолчанию `15`).
- `settings.max-attempts` — максимум попыток поиска безопасной точки (по умолчанию `5`).
- `near.min-radius` / `near.max-radius` / `enabled-worlds` — ближняя телепортация (по умолчанию 300–1500, мир `world`).
- `far.min-radius` / `far.max-radius` / `enabled-worlds` — дальняя телепортация (по умолчанию 1500–3000).
- `region.min-distance` / `region.radius` / `enabled-worlds` — RTP рядом с игроком (по умолчанию 20–200).
- `messages.*` — тексты (`prefix`, `teleporting`, `teleported`, `cooldown`, `no-safe-location` и др.), `&`-цвета и плейсхолдеры `{x} {y} {z} {world} {player} {time}`.

## Команды и права

| Команда | Описание | Право |
|---------|----------|-------|
| `/rtp` | Ближний RTP | `nanortp.rtp` |
| `/rtpfar` | Дальний RTP | `nanortp.rtp.far` |
| `/rtpregion` | RTP рядом с случайным игроком | `nanortp.rtp.region` |
| `/nanortp reload` | Перечитать config.yml | `nanortp.admin` |

`nanortp.*` выдаёт полный доступ (по умолчанию операторам); отдельно `nanortp.bypass.cooldown` — обход кулдауна.
