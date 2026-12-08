package io.github.hajdragon.mjolnir;

import com.mojang.serialization.Codec;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public class Mjolnir implements ModInitializer {
	public static final String MOD_ID = "mjolnir";
	public static final float DAMAGE = 12.0F;

	public static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, id("mjolnir"));
	public static final Item ITEM = Registry.register(BuiltInRegistries.ITEM, ITEM_KEY, new MjolnirItem(new Item.Properties()
		.setId(ITEM_KEY)
		.stacksTo(1)
		.rarity(Rarity.EPIC)
		.fireResistant()
		.component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
		.component(DataComponents.TOOL, TridentItem.createToolProperties())
		.attributes(ItemAttributeModifiers.builder()
			// Players have 1 base damage and 4 base attack speed, so this gives 12 damage at 0.8 swings per second.
			.add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, DAMAGE - 1.0F, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
			.add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -3.2, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
			.build())));

	public static final ResourceKey<EntityType<?>> ENTITY_KEY = ResourceKey.create(Registries.ENTITY_TYPE, id("mjolnir"));
	public static final EntityType<ThrownMjolnir> ENTITY = Registry.register(BuiltInRegistries.ENTITY_TYPE, ENTITY_KEY,
		EntityType.Builder.<ThrownMjolnir>of(ThrownMjolnir::new, MobCategory.MISC)
			.sized(0.6F, 0.6F)
			.noLootTable()
			.noSave()
			.noSummon()
			.fireImmune()
			.clientTrackingRange(6)
			.updateInterval(1)
			.build(ENTITY_KEY));

	// Registered here, at startup: saved player data drops attachment types that are not registered yet.
	public static final AttachmentType<InFlight> IN_FLIGHT = AttachmentRegistry.create(id("in_flight"), builder -> builder.persistent(InFlight.CODEC).copyOnDeath());
	/** Game time at which the player's next thrown hit may strike lightning again. */
	public static final AttachmentType<Long> LIGHTNING_READY_AT = AttachmentRegistry.create(id("lightning_ready_at"), builder -> builder.persistent(Codec.LONG).copyOnDeath());

	@Override
	public void onInitialize() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(output -> output.insertAfter(Items.MACE, ITEM));
		ServerTickEvents.END_SERVER_TICK.register(server -> server.getPlayerList().getPlayers().forEach(InFlight::tick));
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
