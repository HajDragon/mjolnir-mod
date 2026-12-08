package io.github.hajdragon.mjolnir.test;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.hajdragon.mjolnir.Mjolnir;
import io.github.hajdragon.mjolnir.ThrownMjolnir;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;

public class MjolnirClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		TestWorldSave save;

		try (TestSingleplayerContext game = context.worldBuilder().create()) {
			save = game.getWorldSave();
			game.getServer().runCommand("gamemode survival @a");
			game.getServer().runCommand("give @a mjolnir:mjolnir");
			game.getServer().runCommand("execute at @p run summon item ~1 ~1 ~4 {Item:{id:\"mjolnir:mjolnir\"},PickupDelay:32767}");
			context.waitTicks(40);
			context.takeScreenshot("first-person");

			context.runOnClient(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
			context.waitTicks(5);
			context.takeScreenshot("third-person");
			context.runOnClient(mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));

			context.setScreen(() -> new InventoryScreen(Minecraft.getInstance().player));
			context.waitTicks(5);
			context.takeScreenshot("inventory");
			context.setScreen(() -> null);

			game.getServer().runCommand("execute at @p run summon iron_golem ~ ~ ~12 {NoAI:1b}");
			context.getInput().lookAt(0.0F, 0.0F);
			context.waitTicks(10);
			context.getInput().holdMouse(InputConstants.MOUSE_BUTTON_RIGHT);
			context.waitTicks(20);
			context.takeScreenshot("charging");
			context.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_RIGHT);
			context.waitFor(mc -> !mc.level.getEntitiesOfClass(ThrownMjolnir.class, mc.player.getBoundingBox().inflate(40.0)).isEmpty());
			context.waitTicks(2);
			context.takeScreenshot("thrown");
			context.waitFor(mc -> !mc.level.getEntitiesOfClass(LightningBolt.class, mc.player.getBoundingBox().inflate(40.0)).isEmpty());
			context.takeScreenshot("lightning");
			context.waitFor(mc -> mc.player.getMainHandItem().is(Mjolnir.ITEM));
			context.waitTicks(10);
			context.takeScreenshot("returned");

			float golemHealth = game.getServer().computeOnServer(server -> server.overworld().getEntities(EntityTypes.IRON_GOLEM, golem -> true).getFirst().getHealth());

			if (golemHealth > 88.0F) {
				throw new AssertionError("Golem should have taken at least 12 damage, health is " + golemHealth);
			}

			context.runOnClient(mc -> {
				CreativeModeTabs.tryRebuildTabContents(mc.level.enabledFeatures(), false, mc.level.registryAccess());

				if (!BuiltInRegistries.CREATIVE_MODE_TAB.getValueOrThrow(CreativeModeTabs.COMBAT).contains(new ItemStack(Mjolnir.ITEM))) {
					throw new AssertionError("Mjolnir is missing from the Combat tab");
				}
			});

			// Leave the world while the hammer is in the air.
			context.getInput().lookAt(0.0F, -90.0F);
			context.getInput().holdMouseFor(InputConstants.MOUSE_BUTTON_RIGHT, 20);
			context.waitFor(mc -> mc.player.getMainHandItem().isEmpty());
		}

		try (TestSingleplayerContext game = save.open()) {
			context.waitTicks(10);
			int hammers = game.getServer().computeOnServer(server -> server.getPlayerList().getPlayers().getFirst().getInventory().countItem(Mjolnir.ITEM));

			if (hammers != 1) {
				throw new AssertionError("Expected 1 hammer after reopening the world, found " + hammers);
			}
		}
	}
}
