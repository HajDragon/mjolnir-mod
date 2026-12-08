package io.github.hajdragon.mjolnir.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

public class MjolnirClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext game = context.worldBuilder().create()) {
			game.getServer().runCommand("gamemode survival @a");
			game.getServer().runCommand("give @a mjolnir:mjolnir");
			game.getServer().runCommand("execute at @p run summon item ~1 ~1 ~4 {Item:{id:\"mjolnir:mjolnir\"},PickupDelay:32767}");
			context.waitTicks(40);
			context.takeScreenshot("first-person");

			context.runOnClient(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
			context.waitTicks(5);
			context.takeScreenshot("third-person");
			context.runOnClient(mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));

			context.setScreen(() -> new InventoryScreen(net.minecraft.client.Minecraft.getInstance().player));
			context.waitTicks(5);
			context.takeScreenshot("inventory");
			context.setScreen(() -> null);
		}
	}
}
