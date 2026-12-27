package com.spearswapper;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import net.minecraft.util.Identifier;

public class SpearSwapperClient implements ClientModInitializer {
    private static KeyBinding swapKey;
    private static int previousSlot = -1;

    @Override
    public void onInitializeClient() {
        swapKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.spearswapper.swap",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                KeyBinding.Category.create(Identifier.of("spearswapper", "general"))

        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (swapKey.wasPressed()) {
                handleSpearSwap(client.player.getInventory(), client);
            }
        });
    }

    private void handleSpearSwap(PlayerInventory inv, MinecraftClient client) {
        int currentSlot = inv.getSelectedSlot();

        if (isSpear(inv.getStack(currentSlot)) && previousSlot != -1) {
            inv.setSelectedSlot(previousSlot);
            previousSlot = -1;
            return;
        }

        int spearSlot = findSpearInHotbar(inv);
        if (spearSlot != -1) {
            previousSlot = currentSlot;
            inv.setSelectedSlot(spearSlot);
        } else if (client.player != null) {
            client.player.sendMessage(Text.literal("§cNo spear found in hotbar!"), true);
        }
    }

    private int findSpearInHotbar(PlayerInventory inv) {
        for (int i = 0; i < 9; i++) {
            if (isSpear(inv.getStack(i))) {
                return i;
            }
        }
        return -1;
    }

    private boolean isSpear(ItemStack stack) {
        if (stack.isEmpty()) return false;
        String itemName = stack.getItem().toString().toLowerCase();
        return stack.isOf(Items.TRIDENT) || itemName.contains("spear");
    }
}
