package com.dad.door;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** draws the Dark and Darker style rarity badge after the item name */
public class TooltipHandler {
    private static final String[] NAMES = {
            "粗糙", "普通", "优秀", "罕见", "史诗", "传说", "独特", "神器"
    };
    private static final ChatFormatting[] COLORS = {
            ChatFormatting.DARK_GRAY, ChatFormatting.WHITE, ChatFormatting.GREEN, ChatFormatting.BLUE,
            ChatFormatting.LIGHT_PURPLE, ChatFormatting.GOLD, ChatFormatting.DARK_PURPLE, ChatFormatting.RED
    };

    @SubscribeEvent
    public void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) {
            return;
        }
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains("dad_rarity")) {
            return;
        }
        int index = tag.getInt("dad_rarity");
        if (index < 0 || index >= NAMES.length) {
            return;
        }
        List<Component> lines = event.getToolTip();
        if (lines.isEmpty()) {
            return;
        }
        MutableComponent badge = Component.literal("  [" + NAMES[index] + "]").withStyle(COLORS[index]);
        lines.set(0, lines.get(0).copy().append(badge));
    }
}
