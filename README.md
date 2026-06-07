# LiteControlPets

A lightweight Minecraft plugin that adds convenient management for tamed pets without changing core gameplay.  
It works with vanilla taming mechanics and simply gives you tools to organize, control, and revive your pets.

## Features

- **Pet inventory** – GUI to view and manage all your tamed pets  
- **Batch actions** – apply mode, sit/stand, teleport, heal, or free multiple pets at once  
- **Behavior modes** – Passive, Neutral, Aggressive (per pet)  
- **Attack targeting** – set explicit targets (players, mobs) or station pets to guard an area  
- **Friendly / trusted players** – pets won’t attack certain players  
- **Store & withdraw** – temporarily remove a pet from the world and summon it back later  
- **Revive dead pets** – using a configurable item (e.g., Nether Star)  
- **Heal pets** – pay XP to restore health (full or 1 HP)  
- **Rename and customize** – change name via chat, reset to default, pick name color, change GUI icon  
- **Creeper behavior** – per‑pet setting: Neutral (attack if owner attacks), Flee, or Ignore  
- **Happy Ghast incubation** – track placed Dried Ghast blocks and automatically register a hatched Ghastling as a pet  
- **Pet data stored in JSON** – safe and easy to backup (`playerdata/` folder)  
- **Admin override** – `/petadmin <player>` to open another player’s pet GUI  

## Commands

| Command | Permission | Description |
|---------|------------|-------------|
| `/pets` | `litecontrolpets.use` | Opens the main pet management GUI |
| `/pets reload` | `litecontrolpets.reload` | Reloads config and language files |
| `/petadmin <player>` | `litecontrolpets.admin` | Opens the pet GUI of another online/offline player |
| `/pet station [radius]` | `litecontrolpets.use` | Stations **all** your pets at your current location (default radius 10) |
| `/pet unstation` | `litecontrolpets.use` | Removes station from all your pets |
| `/pet target <player\|mob>` | `litecontrolpets.use` | Sets a target for **all** your pets (player name or look‑at mob) |
| `/pet untarget` | `litecontrolpets.use` | Clears explicit targets for all your pets |
| `/pet store` | `litecontrolpets.use` | Opens a GUI to store active pets (despawn them safely) |
| `/pet withdraw` | `litecontrolpets.use` | Opens a GUI to withdraw stored pets |

## Permissions

| Permission | Default | Description |
|------------|---------|-------------|
| `litecontrolpets.use` | true | Use `/pets` and all basic features |
| `litecontrolpets.reload` | op | Use `/pets reload` |
| `litecontrolpets.admin` | op | Use `/petadmin` and bypass ride/access restrictions |

## Configuration

The `config.yml` is created automatically on first run.

```yaml
# Legacy Ocelot taming (pre-1.14 behavior)
legacy-ocelot-taming: false

# Quick GUI access: shift + double right‑click on your pet
quick-gui-shift-click: true

# Item required to revive a dead pet
revive-item-material: NETHER_STAR
revive-item-amount: 1
revive-item-require-mainhand: true

# XP cost per 1 HP healed (using the GUI heal button)
heal-cost-xp: 100

# Debug logs (for troubleshooting)
debug: false
```

## Language

All messages and GUI texts are in `language.yml`.  
You can edit it freely – the plugin will add new keys automatically when you update.

## Installation

1. Download the `LiteControlPets.jar`  
2. Place it in your server’s `plugins/` folder  
3. Restart the server (or use a plugin manager like PlugMan)  
4. Optional: adjust `config.yml` and `language.yml` to your liking  

No database setup needed – pet data is stored per player in JSON files inside `plugins/LiteControlPets/playerdata/`.

## How it works (briefly)

- When you tame an animal, the plugin automatically registers it.  
- The pet’s permanent ID is saved and used to generate default names (e.g., *Wolf #42*).  
- You can change the name, favourite, mode, and trusted friends via the GUI.  
- Stored pets are saved with full metadata (health, equipment, variants, etc.) and can be withdrawn later.  
- If a pet dies, its record is kept as “dead”. You can revive it with the configured item.  
- Happy Ghasts: When you place a Dried Ghast block, the plugin tracks it. When it hatches (waterlogged and random ticks), the baby Happy Ghast becomes your pet automatically.

## Notes

- This is a **quality‑of‑life plugin** – it does not change how taming works, how mobs behave, or add new items.  
- All features are optional; you can ignore the GUI and your pets will behave exactly as in vanilla.