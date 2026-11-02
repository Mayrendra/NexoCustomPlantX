# 🌿 NexoCustomPlantX-1.0

![Java](https://img.shields.io/badge/Java-21%20--%2025%2B-blue)
![Minecraft](https://img.shields.io/badge/Minecraft-1.21.x%20--%2026.x-green)
![Nexo](https://img.shields.io/badge/Nexo-1.29.1%2B-brightgreen)
![WorldGuard](https://img.shields.io/badge/WorldGuard-Supported-orange)
![Author](https://img.shields.io/badge/Author-By%20Rendra-purple)

**NexoCustomPlantX** is an enterprise-grade Minecraft Spigot/Paper botany plugin engineered for zero TPS loss, asynchronous caching, and deep integration with **Nexo 1.29.1+**, **WorldGuard**, and **Vault**.

---

## 🌟 Core Features & Mechanics

### 1. The 6 Botanical Crops & Dishes
| Crop | Seed Source (Foraging) | Cooked Dish | 5-Minute Active Buff |
| :--- | :--- | :--- | :--- |
| **Golden Wheat** | Breaking grass in Plains (`SHORT_GRASS`, `TALL_GRASS`) | **Golden Bread** | **Haste II** (Accelerated mining speed) |
| **Sunberry** | Breaking dead bushes in Desert (`DEAD_BUSH`) | **Sunberry Pie** | **Regeneration II** (Vitality & absorption) |
| **Glowmelon** | Foraging moss & azalea flora in Lush Caves | **Glowmelon Slice** | **Night Vision** (Clarity in dark caverns) |
| **Ember Pepper** | Slaying hot biome monsters (Husk, Blaze, Magma Cube) | **Ember Stew** | **Fire Resistance** (Immunity to fire & lava) |
| **Frostmint** | Foraging snow and ferns in Tundra & Snowy Taiga | **Frostmint Tea** | **Speed II** (Swift movement) |
| **Crystal Corn** | Slaying Nether monsters (Piglin, Wither Skeleton) *(Rare)* | **Crystal Popcorn** | **Nether Greed** (+50% Vault coins & bonus mob drops) |

### 2. Vital Game Rules
* **Single Active Buff Law:** Only **one** botanical food buff can be active at any time. Consuming a new dish immediately replaces any existing active buff.
* **Combat & Duel Cancellation:** Entering combat, engaging in PvP, or participating in a duel immediately removes active food buffs to ensure balanced gameplay.
* **Gem Fusion Catalyst:** Every harvested crop serves as a botanical catalyst in the Gem Fusion Altar to forge enchanted gemstones (`Amber Haste Gem`, `Solar Vitality Gem`, etc.).

---

## 🌍 The 5 Custom Themed Worlds

| World Name | Theme & Generator | Vanilla Foliage & Trees | Native Crops |
| :--- | :--- | :--- | :--- |
| **`plantx_plains`** | Golden Plains | Vanilla Oak, Birch & wildflowers | Golden Wheat |
| **`plantx_desert`** | Sun Oasis | Sand dunes, palm shrubs & dead bushes | Sunberry |
| **`plantx_lush`** | Verdant Glow Caverns | Vanilla Azalea trees & moss carpets | Glowmelon |
| **`plantx_tundra`** | Glacial Frost Tundra | Vanilla Spruce, Pine & snowdrifts | Frostmint |
| **`plantx_ember`** | Ember Caldera & Spire | Basalt crags, magma springs & fungi | Ember Pepper & Crystal Corn |

> 🎬 **2K 60FPS Video Rendering:** Pre-made presets for **Chunky** (`world_cinematic/Chunky_2k_preset.json`) and **ReplayMod** (`world_cinematic/ReplayMod_camera_path.json`) are included for 2K cinematics of these worlds.

---

## 🎮 Commands & Permissions

### Player Command: `/botany` (Aliases: `/plants`, `/crops`, `/farm`)
*Permission: `nexocustomplantx.use` (Default: true)*

* `/botany` or `/botany menu` — Opens the Botanical Sanctuary Hub GUI.
* `/botany worlds` — Opens the 5 Realms Teleportation GUI.
* `/botany guide` — Opens the Interactive Botanist Encyclopedia GUI (modern replacement for guide books).
* `/botany gemfuse` — Opens the Gem Fusion Altar GUI.
* `/botany buff` — Checks your active food buff status and remaining seconds.

### Admin Command: `/ncpadmin` (Aliases: `/plantsadmin`, `/botanyadmin`)
*Permission: `nexocustomplantx.admin` (Default: OP)*

* `/ncpadmin reload` — Hot-reloads all configs, messages, GUIs, and gem recipes.
* `/ncpadmin give <player> <item_id> [amount]` — Grants seeds, crops, or dishes.
* `/ncpadmin world <create|tp> <world_type>` — Generates or teleports to one of the 5 custom worlds.
* `/ncpadmin buff <player> <buff_id> [duration]` — Applies or tests a botanical buff on a player.
* `/ncpadmin version` — Displays plugin metadata, Java runtime version, and hook statuses.

---

## 📦 Nexo 1.29.1 Installation

1. Copy `build/NexoCustomPlantX-1.0.jar` into your server's `plugins/` directory.
2. Copy the files inside `nexo_pack/items/` into your `plugins/Nexo/items/` folder:
   - `custom_crops.yml`
   - `custom_foods.yml`
   - `gem_fusing.yml`
3. Merge `nexo_pack/pack/assets/` into your server's resource pack.
4. Run `/nexo reload` and `/ncpadmin reload`.

---

## 🚀 Performance & Zero TPS Drop Architecture
* **Non-blocking Startup:** No heavy world scanning or thread freezing during server boot.
* **Event Optimization:** High-priority listeners with `ignoreCancelled = true` prevent unnecessary overhead.
* **Lightweight Tickers:** Active player buffs run on a 1-second timestamp check utilizing `ConcurrentHashMap`.
* **Reflection-Safe Hooks:** Soft dependencies on Nexo, WorldGuard, and Vault ensure compatibility across versions without crash loops.
