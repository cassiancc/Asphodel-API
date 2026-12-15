package cc.cassian.asphodel.util;


import com.mojang.datafixers.util.Either;
//? fabric {
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
//?}
import net.minecraft.client.Minecraft;
//? if >26 {
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.FluidModel;
//?}
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
//? neoforge {
/*import net.neoforged.neoforge.fluids.FluidStack;
*///?}

//? fabric
@net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
public class FluidRendererUtils {
	public static TintAndSprite getSprite(Fluid fluid, DataComponentPatch components) {
		TextureAtlasSprite sprite = null;
		//? if >26 {
		FluidModel fluidModel = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid.defaultFluidState());
		sprite = fluidModel.stillMaterial().sprite();
		var tint = getColor(fluid, components, fluidModel);
		//?} else {
        /*//? fabric
        sprite = FluidVariantRendering.getSprite(FluidVariant.of(fluid));
        if (sprite == null) {
            sprite = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(fluid.defaultFluidState().createLegacyBlock()).getParticleIcon();
        }
		var tint = getColor(fluid);
		*///?}
		return new TintAndSprite(Either.right(sprite), tint);
	}

	//? if >26 {
	private static int getColor(Fluid fluid, DataComponentPatch components, FluidModel fluidModel) {
		//? fabric {
		var handler = FluidVariantRendering.getHandler(fluid);
		if (handler != null) {
			return handler.getColor(FluidVariant.of(fluid, components), null, null);
		}
		BlockTintSource blockTintSource = fluidModel.tintSource();
		if (blockTintSource != null) {
			return blockTintSource.color(fluid.defaultFluidState().createLegacyBlock());
		}
		//?} else {
        /*var fluidTintSource = fluidModel.fluidTintSource();
        if (fluidTintSource != null) {
            return fluidTintSource.colorAsStack(new FluidStack(fluid, 1000, components));
        }
        *///?}
		return -1;
	}
	//?} else {
    /*private static int getColor(Fluid fluid) {
        //? fabric {
        var handler = FluidVariantRendering.getHandler(fluid);
        if (handler != null) {
            return handler.getColor(FluidVariant.of(fluid), null, null);
        }
        return FluidVariantRendering.getColor(FluidVariant.of(fluid));
        //?} else {
        /^return fluid == Fluids.WATER ? Minecraft.getInstance().level.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.PLAINS).value().getWaterColor() : -1;
        ^///?}
    }
    *///?}
}
