package cc.cassian.asphodel.stagnants;

import cc.cassian.asphodel.stagnants.util.StagnantFluid;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.alchemy.PotionContents;

public class PotionStagnantFluid extends StagnantFluid {
	private PotionContents contents;

	public PotionStagnantFluid() {
		super(Identifier.withDefaultNamespace("potion"), -1, DataComponentPatch.EMPTY, Identifier.withDefaultNamespace("blocks/water_still"));
		this.contents = PotionContents.EMPTY;
	}

	@Override
	public Integer getTint() {
		return contents.getColor();
	}

	public PotionContents getContents() {
		return contents;
	}

	public void setContents(PotionContents contents) {
		this.contents = contents;
	}
}
