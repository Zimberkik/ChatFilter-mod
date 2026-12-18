# ChatFilter

Forge 1.8.9 / Fabric 1.21.11 - chat filter: regex spam killer, exact match hiding, toxic word replacer with its own GUI.

**Minecraft:** 1.8.9 / 1.21.11 · **Лоадер:** Forge / Fabric

## Что делает

- Regex-фильтр спама — вырезает сообщения по шаблону
- Точное совпадение — прячет конкретные строки целиком
- Замена токсичных слов на свои
- Свой экран настроек (на Fabric — через ModMenu)

## 📦 Готовый файл

| Куда | Файл |
|---|---|
| `1.8.9-forge/bin` | `ChatFilter-3.0.0.jar` |
| `1.21.11-fabric/bin` | `chatfilter-3.0.0.jar` |

## 🚀 Установка

1. Поставить **Forge / Fabric** для Minecraft **1.8.9 / 1.21.11**.
2. Для Fabric нужен **Fabric API** в папке `mods`.
3. Кинуть jar из `bin/` в `.minecraft/mods`.

## 🔨 Сборка

```powershell
cd '1.8.9-forge'
.\gradlew.bat build
```

```powershell
cd '1.21.11-fabric'
.\gradlew.bat build
```

Готовый jar появится в `build/libs/`.

> Нужен JDK: **21** для Fabric 1.21.x, **8** для Forge 1.16.5 и 1.8.9 (там ещё старый Gradle 4.5).

## 🗂 Структура

```
1.8.9-forge/   -> исходники + готовый jar
1.21.11-fabric/   -> исходники + готовый jar
```

## 📄 Лицензия

MIT — делай что хочешь, только сохрани копирайт. См. [LICENSE](LICENSE).

---

Часть коллекции **ZimSoft** → [все проекты](https://github.com/Zimberkik)
