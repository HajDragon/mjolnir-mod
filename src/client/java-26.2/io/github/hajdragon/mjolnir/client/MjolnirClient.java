package io.github.hajdragon.mjolnir.client;

import io.github.hajdragon.mjolnir.Mjolnir;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.entity.EntityRenderers;

public class MjolnirClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityRenderers.register(Mjolnir.ENTITY, ThrownMjolnirRenderer::new);
	}
}
