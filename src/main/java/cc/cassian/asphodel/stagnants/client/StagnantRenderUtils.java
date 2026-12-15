package cc.cassian.asphodel.stagnants.client;

import cc.cassian.asphodel.stagnants.StagnantFluid;
import cc.cassian.asphodel.stagnants.util.StagnantStack;
import cc.cassian.asphodel.util.FluidRendererUtils;
import cc.cassian.asphodel.util.TintAndSprite;
import com.mojang.datafixers.util.Either;
import net.minecraft.client.renderer.texture.TextureAtlas;
//? if >26 {
import net.minecraft.client.resources.model.sprite.SpriteId;
//?} else {
/*import cc.cassian.asphodel.util.TintAndSprite.SpriteId;
*///?}

public class StagnantRenderUtils {

	public static TintAndSprite getSprite(StagnantStack fluid) {
		if (fluid.getStagnant() instanceof StagnantFluid stagnantFluid) {
			return FluidRendererUtils.getSprite(stagnantFluid.getFluid(), fluid.getComponentsPatch());
		}
		return new TintAndSprite(Either.left(new SpriteId(TextureAtlas.LOCATION_BLOCKS, fluid.getStagnant().getTexturePath())), fluid.getTint());
	}
}
