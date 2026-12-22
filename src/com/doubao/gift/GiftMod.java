package com.doubao.gift;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.class_1277;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1703;
import net.minecraft.class_1799;
import net.minecraft.class_2168;
import net.minecraft.class_2170;
import net.minecraft.class_2378;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3222;
import net.minecraft.class_3324;
import net.minecraft.class_3908;
import net.minecraft.class_7923;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GiftMod implements ModInitializer {
    public static final String MOD_ID = "starter-gift";
    public static final int CLAIM_SLOT = 22;
    public static final int ADMIN_PERMISSION_LEVEL = 2;

    private static final Path CONFIG_DIR = Paths.get("config");
    private static final Path DATA_FILE = CONFIG_DIR.resolve("starter-gift.properties");

    private static final class_2561 TITLE = class_2561.method_43470("新手礼包");

    // 0-3 盔甲四件，4-7 铁制工具
    private static final String[] KIT = {
            "iron_helmet", "iron_chestplate", "iron_leggings", "iron_boots",
            "iron_pickaxe", "iron_sword", "iron_axe", "iron_shovel"
    };
    private static final int[] ARMOR_SLOTS = {2, 3, 4, 5};
    private static final int[] TOOL_SLOTS = {11, 12, 13, 14};

    private final java.util.Set<UUID> claimed = ConcurrentHashMap.newKeySet();

    @Override
    public void onInitialize() {
        load();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(class_2170.method_9247("gift")
                        .executes(ctx -> {
                            class_2168 source = ctx.getSource();
                            openGift(source.method_9207(), source.method_9259(ADMIN_PERMISSION_LEVEL));
                            return 1;
                        })
                        .then(class_2170.method_9247("reset")
                                .requires(source -> source.method_9259(ADMIN_PERMISSION_LEVEL))
                                .executes(ctx -> {
                                    resetSelf(ctx.getSource().method_9207());
                                    return 1;
                                })
                                .then(class_2170.method_9244("name", StringArgumentType.word())
                                        .executes(ctx -> {
                                            class_2168 source = ctx.getSource();
                                            resetNamed(source, source.method_9207(),
                                                    StringArgumentType.getString(ctx, "name"));
                                            return 1;
                                        })))));

        System.out.println("[" + MOD_ID + "] loaded: /gift command and starter kit ready (admins can claim repeatedly).");
    }

    /** 按 K 或执行 /gift 时调用：普通玩家未领取才打开页面；管理员始终可打开。 */
    public void openGift(class_3222 player, boolean admin) {
        if (player == null) {
            return;
        }
        UUID id = player.method_5667();
        if (!admin && claimed.contains(id)) {
            player.method_43496(text("§c你已经领取过新手礼包，无法再次打开。"));
            return;
        }

        class_1277 inventory = buildInventory(admin);
        class_3908 factory = new class_3908() {
            @Override
            public class_2561 method_5476() {
                return TITLE;
            }

            @Override
            public class_1703 createMenu(int syncId, class_1661 playerInventory, class_1657 player) {
                return new GiftScreenHandler(syncId, playerInventory, inventory, GiftMod.this, admin);
            }
        };
        player.method_17355(factory);
    }

    /** 点击领取按钮时调用。管理员不写一次性记录，且领取后不关闭界面，可连续点击。 */
    public void claim(class_3222 player, boolean admin) {
        if (player == null) {
            return;
        }
        UUID id = player.method_5667();
        if (!admin && claimed.contains(id)) {
            player.method_7346();
            return;
        }

        giveKit(player);

        if (admin) {
            player.method_43496(text("§a管理员领取成功：界面保持打开，可继续点击按钮无限领取。"));
            return;
        }

        claimed.add(id);
        save();
        player.method_7346();
        player.method_43496(text("§a新手礼包已放入背包：铁盔甲四件，以及铁镐、铁剑、铁斧、铁铲。背包已满时，剩余物品掉在脚下。"));
    }

    private void giveKit(class_3222 player) {
        class_1661 inventory = player.method_31548();
        for (String itemId : KIT) {
            class_1799 stack = new class_1799(asItem(itemId));
            boolean fullyInserted = inventory.method_7394(stack);
            if (!fullyInserted) {
                // 背包放不下的剩余部分掉在玩家脚下，避免吞物品。
                player.method_7329(stack, false, false);
            }
        }
    }

    private void resetSelf(class_3222 player) {
        claimed.remove(player.method_5667());
        save();
        player.method_43496(text("§e已清除你的新手礼包领取记录，可再次按 K 或输入 /gift 领取。"));
    }

    private void resetNamed(class_2168 source, class_3222 executor, String name) {
        var server = source.method_9211();
        class_3324 playerManager = server.method_3760();
        boolean found = false;
        for (class_3222 target : playerManager.method_14571()) {
            if (target.method_5477().getString().equalsIgnoreCase(name)) {
                claimed.remove(target.method_5667());
                target.method_43496(text("§e管理员已重置你的新手礼包领取记录。"));
                found = true;
            }
        }
        save();
        if (found) {
            executor.method_43496(text("§a已重置在线玩家 " + name + " 的领取记录。"));
        } else {
            executor.method_43496(text("§c没有找到在线玩家 " + name + "（目前只支持重置在线玩家）。"));
        }
    }

    private class_1277 buildInventory(boolean admin) {
        class_1277 inventory = new class_1277(27);
        for (int i = 0; i < 27; i++) {
            inventory.method_5447(i, namedPane("gray_stained_glass_pane", " "));
        }
        for (int i = 0; i < ARMOR_SLOTS.length; i++) {
            inventory.method_5447(ARMOR_SLOTS[i], kitStack(KIT[i]));
        }
        for (int i = 0; i < TOOL_SLOTS.length; i++) {
            inventory.method_5447(TOOL_SLOTS[i], kitStack(KIT[4 + i]));
        }
        String buttonName = admin
                ? "§a§l点击领取（管理员可无限领取）"
                : "§a§l点击领取新手礼包";
        inventory.method_5447(CLAIM_SLOT, namedPane("lime_stained_glass_pane", buttonName));
        return inventory;
    }

    private class_1799 kitStack(String itemId) {
        return new class_1799(asItem(itemId));
    }

    private class_1799 namedPane(String itemId, String name) {
        class_1799 stack = new class_1799(asItem(itemId));
        stack.method_7977(text(name));
        return stack;
    }

    private static class_2561 text(String value) {
        return class_2561.method_43470(value);
    }

    private static net.minecraft.class_1935 asItem(String id) {
        class_2378 registry = (class_2378) (Object) class_7923.field_41178;
        Object item = registry.method_10223(new class_2960("minecraft", id));
        return (net.minecraft.class_1935) item;
    }

    private void load() {
        try {
            Files.createDirectories(CONFIG_DIR);
            if (!Files.exists(DATA_FILE)) {
                return;
            }
            Properties props = new Properties();
            try (Reader reader = Files.newBufferedReader(DATA_FILE, StandardCharsets.UTF_8)) {
                props.load(reader);
            }
            for (String key : props.stringPropertyNames()) {
                if (key.startsWith("claimed.")) {
                    try {
                        claimed.add(UUID.fromString(key.substring("claimed.".length())));
                    } catch (IllegalArgumentException ignored) {
                        // 跳过损坏的 UUID 行
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[" + MOD_ID + "] load failed: " + e.getMessage());
        }
    }

    private void save() {
        try {
            Files.createDirectories(CONFIG_DIR);
            Properties props = new Properties();
            long now = System.currentTimeMillis();
            for (UUID id : claimed) {
                props.setProperty("claimed." + id, Long.toString(now));
            }
            try (Writer writer = Files.newBufferedWriter(DATA_FILE, StandardCharsets.UTF_8)) {
                props.store(writer, "Starter gift claimed UUIDs");
            }
        } catch (Exception e) {
            System.err.println("[" + MOD_ID + "] save failed: " + e.getMessage());
        }
    }
}
