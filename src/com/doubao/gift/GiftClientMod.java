package com.doubao.gift;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.class_310;
import org.lwjgl.glfw.GLFW;

/**
 * 客户端入口：仅在游戏内（没有打开任何界面）时检测 K 键按下沿，
 * 以静默命令包发送 /gift，由服务端统一判断能否打开礼包页面。
 */
public class GiftClientMod implements ClientModInitializer {
    private static boolean wasDown = false;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
        System.out.println("[starter-gift] client hook loaded: press K in game to open the starter kit.");
    }

    private void onClientTick(class_310 mc) {
        if (mc.field_1755 != null || mc.field_1724 == null) {
            wasDown = false;
            return;
        }

        long handle = mc.method_22683().method_4490();
        boolean down = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_K) == GLFW.GLFW_PRESS;
        if (down && !wasDown) {
            mc.field_1724.field_3944.method_45730("gift");
        }
        wasDown = down;
    }
}
