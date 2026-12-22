# Starter Gift (K Menu)

A Fabric mod for **Minecraft 1.20.1** that adds a *Starter Gift* screen — press **K** to open it and claim an iron starter kit.

## Features

- **K key** opens the "新手礼包" (Starter Gift) screen: a 9×3 chest-style menu with the full iron kit — iron helmet, chestplate, leggings, boots, plus iron pickaxe, sword, axe and shovel.
- Click the **green glass pane** button to claim (button text: "点击领取新手礼包").
- Normal players can claim **once**. The claim state is saved in `config/starter-gift.properties` on the server.
- **OP level 2+** (administrators) can claim **repeatedly** — the screen stays open and the button turns into "点击领取（管理员可无限领取）".
- If the inventory is full, leftover items are dropped at the player's feet.
- Command: `/gift` — same as pressing K. Also includes admin helpers to reset a player's claim record.

## 中文说明

- 进游戏按 **K** 打开“新手礼包”界面（9×3 箱子样式），点击绿色玻璃板按钮领取：铁盔甲四件 + 铁镐、铁剑、铁斧、铁铲。
- 普通玩家只能领一次；OP 权限等级 2 以上管理员可无限领取。
- 背包满了掉在脚下。
- 输入 `/gift` 也能打开礼包界面；管理员可用命令重置领取记录。

## Requirements

- Minecraft **1.20.1**
- Fabric Loader **≥ 0.20.1**
- Fabric API

## Installation

1. Install Fabric Loader for Minecraft 1.20.1.
2. Put `starter-gift-1.1.0.jar` and Fabric API into your `mods` folder.
3. On a server, put the same jar into the server's `mods` folder.
4. Launch the game and press **K**.

## Download

- CurseForge: https://www.curseforge.com/minecraft/mc-mods/starter-gift

- [Releases](../../releases) — `starter-gift-1.1.0.jar`
- Or download the jar directly from this repository.

## Source layout

```
src/com/doubao/gift/GiftMod.java           — server-side logic, claim persistence, /gift command
src/com/doubao/gift/GiftClientMod.java     — client key binding (K) and screen opening
src/com/doubao/gift/GiftScreenHandler.java — the 9×3 menu handler
fabric.mod.json                            — Fabric metadata
```

## License

MIT — see [LICENSE](LICENSE).