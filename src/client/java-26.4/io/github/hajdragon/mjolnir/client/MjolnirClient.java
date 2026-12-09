package io.github.hajdragon.mjolnir.client;

import io.github.hajdragon.mjolnir.Mjolnir;
import io.github.hajdragon.mjolnir.ThrownMjolnir;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;

public class MjolnirClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Since 26.4 entity renderers live in a client registry keyed by the entity type's id.
		EntityRendererProvider<ThrownMjolnir> provider = ThrownMjolnirRenderer::new;
		Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, Mjolnir.ENTITY_KEY.identifier(), provider);
	}
}
