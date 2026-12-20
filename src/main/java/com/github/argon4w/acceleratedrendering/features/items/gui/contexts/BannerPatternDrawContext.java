package com.github.argon4w.acceleratedrendering.features.items.gui.contexts;

import com.mojang.datafixers.util.Pair;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Holder;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BannerPattern;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.List;

public record BannerPatternDrawContext(
		Matrix4f									transform,
		Matrix3f									normal,
		int											packedLight,
		int											packedOverlay,
		ModelPart									flagPart,
		Material									flagMaterial,
		boolean										banner,
		List<Pair<Holder<BannerPattern>, DyeColor>>	patterns,
		boolean										glint,
		float										flagX,
		float										flagY,
		float										flagZ,
		float										flagXRot,
		float										flagYRot,
		float										flagZRot
) implements IGuiElementContext {

	@Override
	public float range() {
		return 16.0f;
	}
}
