package com.dad.door;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/** tiny network channel: client asks the server to open one door */
public final class Net {
    private static final String VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(DoorChannelMod.MODID, "main"))
            .networkProtocolVersion(() -> VERSION)
            .clientAcceptedVersions(VERSION::equals)
            .serverAcceptedVersions(VERSION::equals)
            .simpleChannel();

    private Net() {}

    public static void register() {
        CHANNEL.registerMessage(0, OpenDoorMsg.class, OpenDoorMsg::encode, OpenDoorMsg::decode, OpenDoorMsg::handle);
    }

    public static final class OpenDoorMsg {
        private BlockPos pos;

        public OpenDoorMsg() {}

        public OpenDoorMsg(BlockPos pos) {
            this.pos = pos;
        }

        public static void encode(OpenDoorMsg msg, FriendlyByteBuf buf) {
            buf.writeBlockPos(msg.pos);
        }

        public static OpenDoorMsg decode(FriendlyByteBuf buf) {
            return new OpenDoorMsg(buf.readBlockPos());
        }

        public static void handle(OpenDoorMsg msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player == null || msg.pos == null) {
                    return;
                }
                if (!player.blockPosition().closerThan(msg.pos, 2.5D)) {
                    return;                      // too far away, ignore
                }
                BlockState state = player.level().getBlockState(msg.pos);
                if (!state.is(BlockTags.DOORS) || !state.hasProperty(BlockStateProperties.OPEN)) {
                    return;
                }
                boolean wasOpen = state.getValue(BlockStateProperties.OPEN);
                player.level().setBlock(msg.pos, state.setValue(BlockStateProperties.OPEN, !wasOpen), 3);
                player.level().playSound(null, msg.pos,
                        wasOpen ? SoundEvents.WOODEN_DOOR_CLOSE : SoundEvents.WOODEN_DOOR_OPEN,
                        SoundCategory.BLOCKS, 1.0F, 1.0F);
            });
            ctx.get().setPacketHandled(true);
        }
    }
}
