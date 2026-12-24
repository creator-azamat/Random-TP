package com.azamat.randomtp32;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Random;

@Mod(RandomTp32Mod.MODID)
public class RandomTp32Mod {
    public static final String MODID = "randomtp32";
    private static final int INTERVAL_TICKS = 2400; // 2 daqiqa (20 tick = 1 soniya)
    private static final int RADIUS_BLOCKS = 256;   // 16 chunk radius = 32x32 chunk

    private int tickCounter = 0;
    private final Random random = new Random();

    public RandomTp32Mod() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.getServer().getPlayerCount() == 0) return;

        tickCounter++;
        int remainingTicks = INTERVAL_TICKS - tickCounter;

        // Oxirgi 5 soniyada actionbar ogohlantirish
        if (remainingTicks <= 100 && remainingTicks > 0 && remainingTicks % 20 == 0) {
            int secondsLeft = remainingTicks / 20;
            Component msg = Component.literal("Teleportga " + secondsLeft + " soniya qoldi!")
                    .withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD);

            for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
                player.displayClientMessage(msg, true);
                player.level().playSound(null, player.blockPosition(),
                        SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.PLAYERS, 0.8f, 1.2f);
            }
        }

        // Vaqt tugaganda teleport qilish
        if (tickCounter >= INTERVAL_TICKS) {
            tickCounter = 0;
            for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
                teleportRandomlyIn32Chunks(player);
            }
        }
    }

    private void teleportRandomlyIn32Chunks(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        int baseX = player.getBlockX();
        int baseZ = player.getBlockZ();

        int targetX = baseX;
        int targetZ = baseZ;
        int targetY = player.getBlockY();

        // Xavfsiz joy topish uchun maksimal 20 marta urinib ko'ramiz
        for (int attempt = 0; attempt < 20; attempt++) {
            int offsetX = random.nextInt(RADIUS_BLOCKS * 2 + 1) - RADIUS_BLOCKS;
            int offsetZ = random.nextInt(RADIUS_BLOCKS * 2 + 1) - RADIUS_BLOCKS;

            int testX = baseX + offsetX;
            int testZ = baseZ + offsetZ;

            int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, testX, testZ);
            BlockPos groundPos = new BlockPos(testX, surfaceY - 1, testZ);

            if (!level.getBlockState(groundPos).is(Blocks.LAVA)
                    && !level.getBlockState(groundPos).is(Blocks.FIRE)
                    && surfaceY > level.getMinBuildHeight()) {
                targetX = testX;
                targetZ = testZ;
                targetY = surfaceY;
                break;
            }
        }

        player.teleportTo(level, targetX + 0.5, targetY + 0.1, targetZ + 0.5,
                player.getYRot(), player.getXRot());

        level.playSound(null, player.blockPosition(),
                SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.0f);

        player.displayClientMessage(
                Component.literal("Teleport!").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD),
                true
        );
    }
}
