package io.github.hajdragon.mjolnir;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

public class MjolnirItem extends Item {
	private static final int CHARGE_TICKS = 10;
	private static final float THROW_SPEED = 1.6F;

	public MjolnirItem(Properties properties) {
		super(properties);
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return ItemUseAnimation.TRIDENT;
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity user) {
		return 72000;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		// One hammer in the air per player: InFlight holds a single item.
		if (player.hasAttached(Mjolnir.IN_FLIGHT)) {
			return InteractionResult.FAIL;
		}

		player.startUsingItem(hand);
		return InteractionResult.CONSUME;
	}

	@Override
	public boolean releaseUsing(ItemStack stack, Level level, LivingEntity user, int remainingTime) {
		if (!(user instanceof Player player) || this.getUseDuration(stack, user) - remainingTime < CHARGE_TICKS || player.hasAttached(Mjolnir.IN_FLIGHT)) {
			return false;
		}

		if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer) {
			int slot = player.getUsedItemHand() == InteractionHand.MAIN_HAND ? player.getInventory().getSelectedSlot() : Inventory.SLOT_OFFHAND;
			ThrownMjolnir hammer = new ThrownMjolnir(serverLevel, player, stack);
			player.setAttached(Mjolnir.IN_FLIGHT, new InFlight(stack.copyAndClear(), slot, hammer.getUUID()));
			Projectile.spawnProjectile(hammer, serverLevel, hammer.getItem(), h -> h.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, THROW_SPEED, 0.0F));
			level.playSound(null, hammer, SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 0.8F);
			player.awardStat(Stats.ITEM_USED.get(this));
		}

		return true;
	}
}
