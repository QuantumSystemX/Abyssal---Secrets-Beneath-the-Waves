package dev.quantum.abyssal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;

/** A short-range sonar tool that locates the nearest Forgotten Sanctuary. */
public final class EchoCompassItem extends Item {
    private static final TagKey<Structure> TARGETS = TagKey.create(
        Registries.STRUCTURE,
        Identifier.fromNamespaceAndPath(Abyssal.MOD_ID, "echo_compass_targets")
    );

    public EchoCompassItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) {
            BlockPos target = serverLevel.findNearestMapStructure(TARGETS, player.blockPosition(), 16, false);
            if (target == null) {
                player.displayClientMessage(Component.translatable("item.abyssal.echo_compass.not_found"), true);
            } else {
                player.displayClientMessage(
                    Component.translatable("item.abyssal.echo_compass.found", target.getX(), target.getY(), target.getZ()),
                    true
                );
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
