package cc.cassian.asphodel.stagnants;

import cc.cassian.asphodel.stagnants.util.Stagnant;
import cc.cassian.asphodel.stagnants.util.StagnantStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;

public class StagnantPotion extends Stagnant {

	public StagnantPotion() {
		super(Identifier.withDefaultNamespace("potion"), -1, Identifier.withDefaultNamespace("blocks/water_still"));
	}

	@Override
	public Integer getTint(StagnantStack stack) {
		return stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getColor();
	}

	@Override
	public Component getName(StagnantStack stack) {
		var potionContents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
		return potionContents.getName(Items.POTION.getDescriptionId() + ".effect.");
	}
}
