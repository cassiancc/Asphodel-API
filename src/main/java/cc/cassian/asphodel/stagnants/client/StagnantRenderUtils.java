package cc.cassian.asphodel.stagnants.client;

import cc.cassian.asphodel.stagnants.util.StagnantFluid;
import cc.cassian.asphodel.stagnants.util.StagnantFluidStack;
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

	public static TintAndSprite getSprite(StagnantFluidStack fluid) {
		if (fluid.getFluid().getFluid() != null) {
			return FluidRendererUtils.getSprite(fluid.getFluid().getFluid(), fluid.getComponentsPatch());
		}
		return new TintAndSprite(Either.left(new SpriteId(TextureAtlas.LOCATION_BLOCKS, fluid.getFluid().getTexturePath())), fluid.getTint());
	}
}
