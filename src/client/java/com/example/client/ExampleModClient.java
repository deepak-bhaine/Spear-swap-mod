package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class ExampleModClient implements ClientModInitializer {
    private static KeyMapping toggleKey;
    private static boolean enabled = true;
    private static boolean wasDown = false;
    private static int returnSlot = -1;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("spearswap", "main"));
        toggleKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.spearswap.toggle", InputConstants.KEY_Y, category));
        ClientTickEvents.START_CLIENT_TICK.register(ExampleModClient::startTick);
        ClientTickEvents.END_CLIENT_TICK.register(ExampleModClient::endTick);
    }

    private static boolean isSpear(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().endsWith("_spear");
    }

    private static void startTick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null) {
            wasDown = false;
            return;
        }

        while (toggleKey.consumeClick()) {
            enabled = !enabled;
            player.displayClientMessage(
                    Component.literal("Spear Swap: " + (enabled ? "ON" : "OFF"))
                            .withStyle(ChatFormatting.GREEN), true);
        }

        if (!enabled || mc.screen != null) {
            wasDown = false;
            return;
        }

        boolean down = mc.options.keyAttack.isDown();
        boolean justPressed = down && !wasDown;
        wasDown = down;
        if (!justPressed) return;

        int current = player.getInventory().getSelectedSlot();
        if (isSpear(player.getInventory().getItem(current))) return;

        for (int i = 0; i < 9; i++) {
            if (isSpear(player.getInventory().getItem(i))) {
                returnSlot = current;
                player.getInventory().setSelectedSlot(i);
                return;
            }
        }
    }

    private static void endTick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null) {
            returnSlot = -1;
            return;
        }
        if (returnSlot != -1) {
            player.getInventory().setSelectedSlot(returnSlot);
            returnSlot = -1;
        }
    }
}
