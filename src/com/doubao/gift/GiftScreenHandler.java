package com.doubao.gift;

import net.minecraft.class_1263;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1707;
import net.minecraft.class_1713;
import net.minecraft.class_3222;
import net.minecraft.class_3917;

/**
 * 9x3 新手礼包界面：容器内的展示槽不允许拿取，
 * 只有领取按钮槽位响应点击，玩家背包槽保持原生物品操作。
 */
public class GiftScreenHandler extends class_1707 {
    private final GiftMod mod;
    private final boolean unlimited;

    public GiftScreenHandler(int syncId, class_1661 playerInventory, class_1263 inventory,
                             GiftMod mod, boolean unlimited) {
        super(class_3917.field_17326, syncId, playerInventory, inventory, 3);
        this.mod = mod;
        this.unlimited = unlimited;
    }

    @Override
    public void method_7593(int slot, int button, class_1713 action, class_1657 player) {
        if (slot >= 0 && slot < 27) {
            if (slot == GiftMod.CLAIM_SLOT && player instanceof class_3222 serverPlayer) {
                mod.claim(serverPlayer, unlimited);
            }
            // 不调用 super：展示物品不能被拿走
            return;
        }
        super.method_7593(slot, button, action, player);
    }
}
