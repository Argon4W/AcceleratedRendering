package com.github.argon4w.acceleratedrendering.features.items.mixins.gui;

import com.github.argon4w.acceleratedrendering.core.CoreFeature;
import com.github.argon4w.acceleratedrendering.features.items.gui.GuiBatchingController;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Holder;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BannerPattern;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;

@Mixin(BannerRenderer.class)
public class BannerRendererMixin {

	@WrapMethod(method = "renderPatterns(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/model/geom/ModelPart;Lnet/minecraft/client/resources/model/Material;ZLjava/util/List;Z)V")
	private static void renderPatternsFast(
			PoseStack									poseStack,
			MultiBufferSource							buffer,
			int											packedLight,
			int											packedOverlay,
			ModelPart									flagPart,
			Material									flagMaterial,
			boolean										banner,
			List<Pair<Holder<BannerPattern>, DyeColor>>	patterns,
			boolean										glint,
			Operation<Void>								original
	) {
		if (		!	CoreFeature.isLoaded				()
				||	!	CoreFeature.isGuiBatching			()
				||		CoreFeature.shouldByPassGuiBatching	()
		) {
			original.call(
					poseStack,
					buffer,
					packedLight,
					packedOverlay,
					flagPart,
					flagMaterial,
					banner,
					patterns,
					glint
			);
			return;
		}

		var last = poseStack.last();

		GuiBatchingController.INSTANCE.submitBannerPattern(
				last.pose	(),
				last.normal	(),
				packedLight,
				packedOverlay,
				flagPart,
				flagMaterial,
				banner,
				patterns,
				glint
		);
	}
}
