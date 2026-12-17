package cc.cassian.asphodel.stagnants;

import cc.cassian.asphodel.stagnants.util.Stagnant;
import cc.cassian.asphodel.stagnants.util.StagnantConstants;
import cc.cassian.asphodel.stagnants.util.StagnantStack;
import cc.cassian.asphodel.stagnants.util.Stagnants;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.material.Fluids;

public class StagnantPotion extends Stagnant {

	public StagnantPotion() {
		super(new Properties(Identifier.withDefaultNamespace("potion")).texture(Identifier.withDefaultNamespace("block/water_still")).particle(ParticleTypes.SPLASH));
	}

	public static StagnantStack create(PotionContents insertedPotion) {
		return new StagnantStack(Stagnants.POTION, StagnantConstants.BOTTLE, DataComponentPatch.builder().set(DataComponents.POTION_CONTENTS, insertedPotion).build());
	}

	public static StagnantStack create(Holder<Potion> insertedPotion) {
		return create(new PotionContents(insertedPotion));
	}

	@Override
	public Integer getTint(StagnantStack stack) {
		return stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getColor();
	}

	@Override
	public Component getName(StagnantStack stack) {
		//? if >26 {
		var potionContents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
		if (potionContents.potion().isPresent() && potionContents.customEffects().isEmpty() && potionContents.potion().orElseThrow().equals(Potions.WATER) && potionContents.customName().isEmpty()) {
			return Component.translatable("block.minecraft.water");
		}
		return potionContents.getName(Items.POTION.getDescriptionId() + ".effect.");
		//?} else {
		/*return Component.translatable(getDescriptionId(stack));
		*///?}
	}

	//? if <26 {
	/*@Override
	public String getDescriptionId(StagnantStack stack) {
		var potionContents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
		return Potion.getName(potionContents.potion(), Items.POTION.getDescriptionId() + ".effect.");
	}
	*///?}
}
