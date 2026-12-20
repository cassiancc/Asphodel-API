package cc.cassian.asphodel.util;

import com.mojang.datafixers.util.Either;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
//? if >26 {
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
//?}

//? fabric
@net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
public record TintAndSprite(Either<SpriteId, TextureAtlasSprite> potentialSprite, int tint) {

	public TextureAtlasSprite getSprite(SpriteGetter getter) {
		return potentialSprite.map(getter::get, sprite -> sprite);
	}

	//? if =1.21.1 {
	/*public TextureAtlasSprite getSprite() {
		var getter = new SpriteGetter(Minecraft.getInstance());
		return getSprite(getter);
	}
	*///?}

	int getTint() {
		return tint;
	}

	//? if <26 {
	/*public record SpriteId(Identifier atlas, Identifier id) {

	}

	public record SpriteGetter(Minecraft minecraft) {
		TextureAtlasSprite get(SpriteId id) {
			return minecraft.getTextureAtlas(id.atlas()).apply(id.id());
		}
	}
	*///?}
}
