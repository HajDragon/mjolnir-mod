package io.github.hajdragon.mjolnir.test;

import java.util.List;

import io.github.hajdragon.mjolnir.Mjolnir;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;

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
}
