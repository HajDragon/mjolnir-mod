package io.github.hajdragon.mjolnir;

import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * The hammer a player has thrown. The item is stored on the player, never on the flying entity, so it moves between
 * the inventory and this record inside one save file and can be neither lost nor duplicated.
 */
public record InFlight(ItemStack stack, int slot, UUID hammer) {
	private static final double MAX_DISTANCE = 64.0;

	static final Codec<InFlight> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		ItemStack.CODEC.fieldOf("stack").forGetter(InFlight::stack),
		Codec.INT.fieldOf("slot").forGetter(InFlight::slot),
		UUIDUtil.CODEC.fieldOf("hammer").forGetter(InFlight::hammer)
	).apply(instance, InFlight::new));

	/**
	 * Returns the hammer when its entity is gone for any reason: void, unload, logout, restart or dimension change.
	 * A hammer frozen in a chunk outside the simulation distance counts as gone; it discards itself if it ticks again.
	 */
	static void tick(ServerPlayer player) {
		InFlight flight = player.getAttached(Mjolnir.IN_FLIGHT);

		if (flight != null && !(player.level().getEntity(flight.hammer) instanceof ThrownMjolnir hammer && hammer.closerThan(player, MAX_DISTANCE)
				&& player.level().isPositionEntityTicking(hammer.blockPosition()))) {
			giveBack(player);
		}
	}

	static boolean isCurrent(ServerPlayer player, ThrownMjolnir hammer) {
		InFlight flight = player.getAttached(Mjolnir.IN_FLIGHT);
		return flight != null && flight.hammer.equals(hammer.getUUID());
	}

	/** Keeps the hammer stored while the player is dead or has no free slot; {@link #tick} tries again. */
	static void giveBack(ServerPlayer player) {
		InFlight flight = player.getAttached(Mjolnir.IN_FLIGHT);

		if (flight == null || !player.isAlive()) {
			return;
		}

		Inventory inventory = player.getInventory();
		int slot = inventory.getItem(flight.slot).isEmpty() ? flight.slot : inventory.getFreeSlot();

		if (slot == -1) {
			if (player.level().getGameTime() % 40 == 0) {
				player.sendOverlayMessage(Component.translatable("item.mjolnir.mjolnir.inventory_full"));
			}

			return;
		}

		player.removeAttached(Mjolnir.IN_FLIGHT);
		inventory.setItem(slot, flight.stack.copy());
	}
}
