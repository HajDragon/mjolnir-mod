package io.github.hajdragon.mjolnir.test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import io.github.hajdragon.mjolnir.InFlight;
import io.github.hajdragon.mjolnir.Mjolnir;
import io.github.hajdragon.mjolnir.ThrownMjolnir;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;

public class MjolnirGameTest {
	@GameTest
	public void itemStats(GameTestHelper helper) {
		ItemStack hammer = new ItemStack(Mjolnir.ITEM);
		ItemAttributeModifiers modifiers = hammer.get(DataComponents.ATTRIBUTE_MODIFIERS);
		helper.assertValueEqual(modifiers.compute(Attributes.ATTACK_DAMAGE, 1.0, EquipmentSlot.MAINHAND), 12.0, "attack damage");
		helper.assertTrue(modifiers.compute(Attributes.ATTACK_SPEED, 4.0, EquipmentSlot.MAINHAND) < 1.0, "swing should be slow");
		helper.assertFalse(hammer.isDamageableItem(), "must be unbreakable");
		helper.assertTrue(hammer.has(DataComponents.DAMAGE_RESISTANT), "must be fire resistant");
		helper.assertValueEqual(hammer.getRarity(), Rarity.EPIC, "rarity");
		helper.succeed();
	}

	@GameTest
	public void recipe(GameTestHelper helper) {
		ItemStack i = new ItemStack(Items.IRON_BLOCK);
		ItemStack n = new ItemStack(Items.NETHER_STAR);
		ItemStack s = new ItemStack(Items.STICK);
		CraftingInput input = CraftingInput.of(3, 3, List.of(i, n, i, i, s, i, i, s, ItemStack.EMPTY));
		ItemStack result = helper.getLevel().recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel())
			.map(recipe -> recipe.value().assemble(input)).orElse(ItemStack.EMPTY);
		helper.assertTrue(result.is(Mjolnir.ITEM), "recipe should craft Mjolnir");
		helper.succeed();
	}

	@GameTest(maxTicks = 100)
	public void hitsBlockAndReturnsToSameSlot(GameTestHelper helper) {
		ServerPlayer player = thrower(helper, 4);
		helper.setBlock(new BlockPos(4, 7, 4), Blocks.STONE);
		throwHammer(helper, player);
		helper.assertValueEqual(hammers(player), 0, "hammers in inventory while flying");
		helper.runAfterDelay(30, () -> {
			helper.assertTrue(player.getInventory().getItem(4).is(Mjolnir.ITEM), "hammer should be back in slot 4");
			finish(helper, player);
		});
	}

	@GameTest(maxTicks = 100)
	public void hitsEntityForTwelveDamage(GameTestHelper helper) {
		ServerPlayer player = thrower(helper, 0);
		IronGolem golem = helper.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM, new BlockPos(4, 5, 4));
		golem.setNoGravity(true);
		float health = golem.getHealth();
		// Keep lightning on cooldown to measure the hammer alone.
		player.setAttached(Mjolnir.LIGHTNING_READY_AT, Long.MAX_VALUE);
		throwHammer(helper, player);
		helper.runAfterDelay(30, () -> {
			helper.assertValueEqual(health - golem.getHealth(), 12.0F, "damage dealt");
			finish(helper, player);
		});
	}

	@GameTest(maxTicks = 100, skyAccess = true)
	public void returnsAfter32Blocks(GameTestHelper helper) {
		ServerPlayer player = thrower(helper, 0);
		ThrownMjolnir hammer = throwHammer(helper, player);
		double start = hammer.getY();
		double[] highest = {start};
		helper.onEachTick(() -> highest[0] = Math.max(highest[0], hammer.getY()));
		helper.runAfterDelay(60, () -> {
			helper.assertTrue(highest[0] - start >= 32.0 && highest[0] - start < 34.0, "range was " + (highest[0] - start));
			finish(helper, player);
		});
	}

	@GameTest(maxTicks = 100)
	public void usesAnotherSlotWhenTheOldOneIsTaken(GameTestHelper helper) {
		ServerPlayer player = thrower(helper, 0);
		throwHammer(helper, player);
		player.getInventory().setItem(0, new ItemStack(Items.DIRT));
		helper.runAfterDelay(60, () -> {
			helper.assertTrue(player.getInventory().getItem(0).is(Items.DIRT), "slot 0 must not be overwritten");
			finish(helper, player);
		});
	}

	@GameTest(maxTicks = 140)
	public void waitsWhileInventoryIsFull(GameTestHelper helper) {
		ServerPlayer player = thrower(helper, 0);
		throwHammer(helper, player);

		for (int slot = 0; slot < 36; slot++) {
			player.getInventory().setItem(slot, new ItemStack(Items.DIRT));
		}

		helper.runAfterDelay(60, () -> {
			helper.assertValueEqual(hammers(player), 0, "hammers while full");
			helper.assertTrue(player.hasAttached(Mjolnir.IN_FLIGHT), "hammer must be kept");
			player.getInventory().setItem(20, ItemStack.EMPTY);
			helper.runAfterDelay(2, () -> {
				helper.assertTrue(player.getInventory().getItem(20).is(Mjolnir.ITEM), "hammer should take the freed slot");
				finish(helper, player);
			});
		});
	}

	@GameTest(maxTicks = 100)
	public void survivesEntityRemoval(GameTestHelper helper) {
		// Void, /kill and chunk unload all end with the entity being removed.
		ServerPlayer player = thrower(helper, 0);
		throwHammer(helper, player).discard();
		helper.runAfterDelay(2, () -> finish(helper, player));
	}

	@GameTest(maxTicks = 100)
	public void survivesTheVoid(GameTestHelper helper) {
		ServerPlayer player = thrower(helper, 0);
		ThrownMjolnir hammer = throwHammer(helper, player);
		hammer.setPos(hammer.getX(), helper.getLevel().getMinY() - 100, hammer.getZ());
		helper.runAfterDelay(3, () -> finish(helper, player));
	}

	@GameTest(maxTicks = 100)
	public void survivesOwnerDeath(GameTestHelper helper) {
		ServerPlayer player = thrower(helper, 0);
		ThrownMjolnir hammer = throwHammer(helper, player);
		player.setHealth(0.0F);
		player.die(player.damageSources().genericKill());
		helper.runAfterDelay(5, () -> {
			helper.assertTrue(hammer.isRemoved(), "hammer should stop flying");
			helper.assertValueEqual(hammers(player), 0, "hammers on the dead player");
			ServerPlayer respawned = helper.getLevel().getServer().getPlayerList().respawn(player, false, Entity.RemovalReason.KILLED);
			helper.runAfterDelay(2, () -> finish(helper, respawned));
		});
	}

	@GameTest(maxTicks = 100)
	public void survivesDimensionChange(GameTestHelper helper) {
		ServerPlayer player = thrower(helper, 0);
		ThrownMjolnir hammer = throwHammer(helper, player);
		ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
		player.teleportTo(nether, 0.5, 100.0, 0.5, Set.of(), 0.0F, 0.0F, true);
		helper.runAfterDelay(5, () -> {
			helper.assertTrue(player.level() == nether, "player should be in the Nether");
			helper.assertTrue(hammer.isRemoved(), "old hammer should be gone");
			finish(helper, player);
		});
	}

	@GameTest(maxTicks = 100)
	public void survivesLeavingTheEnd(GameTestHelper helper) {
		// The End exit portal replaces the player object instead of teleporting it.
		ServerPlayer player = thrower(helper, 0);
		throwHammer(helper, player);
		ServerPlayer respawned = helper.getLevel().getServer().getPlayerList().respawn(player, true, Entity.RemovalReason.CHANGED_DIMENSION);
		helper.runAfterDelay(60, () -> finish(helper, respawned));
	}

	@GameTest(maxTicks = 100)
	public void offhandThrowReturnsToOffhand(GameTestHelper helper) {
		ServerPlayer player = thrower(helper, 0);
		player.setItemInHand(InteractionHand.OFF_HAND, player.getMainHandItem().copyAndClear());
		throwHammer(helper, player, InteractionHand.OFF_HAND);
		helper.assertTrue(player.getOffhandItem().isEmpty(), "offhand should be empty while flying");
		helper.runAfterDelay(60, () -> {
			helper.assertTrue(player.getOffhandItem().is(Mjolnir.ITEM), "hammer should be back in the offhand");
			finish(helper, player);
		});
	}

	@GameTest(maxTicks = 100)
	public void survivesLogoutAndRestart(GameTestHelper helper) {
		ServerPlayer player = thrower(helper, 0);
		ThrownMjolnir hammer = throwHammer(helper, player);
		TagValueOutput saved = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
		player.saveWithoutId(saved);
		helper.getLevel().getServer().getPlayerList().remove(player);
		helper.assertFalse(hammer.save(TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess())), "the flying hammer must never be saved with the world");
		helper.runAfterDelay(3, () -> {
			helper.assertTrue(hammer.isRemoved(), "hammer should stop flying");
			ServerPlayer loaded = helper.makeMockServerPlayerInLevel();
			loaded.load(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), saved.buildResult()));
			helper.assertTrue(loaded.hasAttached(Mjolnir.IN_FLIGHT), "flight should be in the player's save data");
			helper.runAfterDelay(2, () -> finish(helper, loaded));
		});
	}

	@GameTest(maxTicks = 200)
	public void lightningHasFiveSecondCooldown(GameTestHelper helper) {
		ServerPlayer player = thrower(helper, 0);
		IronGolem golem = helper.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM, new BlockPos(4, 5, 4));
		golem.setNoGravity(true);
		Set<UUID> bolts = new HashSet<>();
		helper.onEachTick(() -> helper.getEntities(EntityTypes.LIGHTNING_BOLT).forEach(bolt -> bolts.add(bolt.getUUID())));
		throwHammer(helper, player);
		helper.runAfterDelay(40, () -> {
			helper.assertValueEqual(bolts.size(), 1, "bolts after the first hit");
			throwHammer(helper, player);
		});
		helper.runAfterDelay(80, () -> {
			helper.assertValueEqual(bolts.size(), 1, "bolts after a hit during the cooldown");
			helper.assertTrue(golem.getHealth() < golem.getMaxHealth() - 20.0F, "the second throw should still hit");
		});
		helper.runAfterDelay(115, () -> throwHammer(helper, player));
		helper.runAfterDelay(155, () -> {
			helper.assertValueEqual(bolts.size(), 2, "bolts after the cooldown");
			finish(helper, player);
		});
	}

	@GameTest(maxTicks = 100)
	public void blockHitHasNoLightning(GameTestHelper helper) {
		ServerPlayer player = thrower(helper, 0);
		helper.setBlock(new BlockPos(4, 7, 4), Blocks.STONE);
		helper.onEachTick(() -> helper.assertEntityNotPresent(EntityTypes.LIGHTNING_BOLT));
		throwHammer(helper, player);
		helper.runAfterDelay(30, () -> finish(helper, player));
	}

	/** A player at the bottom of the test area, looking straight up, with one hammer in the given hotbar slot. */
	private static ServerPlayer thrower(GameTestHelper helper, int slot) {
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		Vec3 pos = helper.absoluteVec(new Vec3(4.5, 1.0, 4.5));
		player.snapTo(pos.x, pos.y, pos.z, 0.0F, -90.0F);
		player.getInventory().setSelectedSlot(slot);
		player.getInventory().setItem(slot, new ItemStack(Mjolnir.ITEM));
		return player;
	}

	private static ThrownMjolnir throwHammer(GameTestHelper helper, ServerPlayer player) {
		return throwHammer(helper, player, InteractionHand.MAIN_HAND);
	}

	private static ThrownMjolnir throwHammer(GameTestHelper helper, ServerPlayer player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		stack.use(helper.getLevel(), player, hand);
		stack.releaseUsing(helper.getLevel(), player, stack.getUseDuration(player) - 20);
		player.stopUsingItem();
		InFlight flight = player.getAttached(Mjolnir.IN_FLIGHT);
		helper.assertTrue(flight != null, "hammer should be thrown");
		return (ThrownMjolnir) helper.getLevel().getEntity(flight.hammer());
	}

	private static int hammers(ServerPlayer player) {
		return player.getInventory().countItem(Mjolnir.ITEM);
	}

	/** Every scenario must end with exactly one hammer, back in the inventory. */
	private static void finish(GameTestHelper helper, ServerPlayer player) {
		helper.assertValueEqual(hammers(player), 1, "hammers at the end");
		helper.assertFalse(player.hasAttached(Mjolnir.IN_FLIGHT), "nothing should be in flight");
		helper.assertItemEntityNotPresent(Mjolnir.ITEM);
		helper.getLevel().getServer().getPlayerList().remove(player);
		helper.succeed();
	}
}
