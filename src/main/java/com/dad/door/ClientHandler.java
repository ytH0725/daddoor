package com.dad.door;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Client side: right-click a door, run the 3 s channel, draw the ring and play a
 * lock-picking loop, then ask the server to toggle it.
 */
public class ClientHandler {
    private static final int TOTAL_TICKS = 60;            // 3 seconds
    private static final int RADIUS = 46;

    private static BlockPos target;
    private static int ticks;
    private static boolean opening;

    /** start the channel instead of letting the door toggle instantly (sneak included) */
    @SubscribeEvent
    public void onInteract(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getLevel().isClientSide()) {
            return;
        }
        BlockState state = event.getLevel().getBlockState(event.getPos());
        if (!state.is(BlockTags.DOORS)) {
            return;
        }
        // already channelling this door (or its other half): keep the progress, just cancel the click
        if (ticks > 0 && target != null && event.getPos().closerThan(target, 3.0D)) {
            event.setCanceled(true);
            return;
        }
        opening = !(state.hasProperty(BlockStateProperties.OPEN)
                && state.getValue(BlockStateProperties.OPEN));
        event.setCanceled(true);
        target = event.getPos();
        ticks = TOTAL_TICKS;
        if (opening) {
            // the clip is exactly 3 s long, so it ends the moment the door opens
            event.getLevel().playLocalSound(
                    target.getX() + 0.5D, target.getY() + 0.5D, target.getZ() + 0.5D,
                    ModSounds.UNLOCK.get(), SoundSource.BLOCKS, 0.9F, 1.0F, false);
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ticks <= 0) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || target == null || !player.blockPosition().closerThan(target, 2.5D)) {
            ticks = 0;
            target = null;
            return;
        }
        if (--ticks == 0) {
            Net.CHANNEL.sendToServer(new Net.OpenDoorMsg(target));
            target = null;
        }
    }

    @SubscribeEvent
    public void onRender(RenderGuiEvent.Post event) {
        if (ticks <= 0 || target == null) {
            return;
        }
        GuiGraphics gui = event.getGuiGraphics();
        int cx = gui.guiWidth() / 2;
        int cy = gui.guiHeight() / 2;
        float progress = 1.0F - (ticks / (float) TOTAL_TICKS);

        ring(gui, cx, cy, RADIUS, 0.0F, 1.0F, 0xFF0B0B0B);
        ring(gui, cx, cy, RADIUS, 0.0F, progress, opening ? 0xFFFFC21E : 0xFF5AA9E6);
        String label = (int) (progress * 100) + "%";
        gui.drawCenteredString(Minecraft.getInstance().font, label, cx, cy - 4, 0xFFFFFFFF);
    }

    /** approximate a circle with small squares */
    private static void ring(GuiGraphics gui, int cx, int cy, int radius, float from, float to, int color) {
        int steps = Math.max(1, Math.round(140 * (to - from)));
        for (int i = 0; i < steps; i++) {
            double angle = Math.toRadians(360.0 * (from + (to - from) * i / steps) - 90.0);
            int x = cx + (int) Math.round(Math.cos(angle) * radius);
            int y = cy + (int) Math.round(Math.sin(angle) * radius);
            gui.fill(x - 3, y - 3, x + 3, y + 3, color);
        }
    }
}
