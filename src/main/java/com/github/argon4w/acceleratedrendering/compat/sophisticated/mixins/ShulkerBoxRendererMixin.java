package com.github.argon4w.acceleratedrendering.compat.sophisticated.mixins;

import com.github.argon4w.acceleratedrendering.core.CoreFeature;
import com.github.argon4w.acceleratedrendering.features.mods.ModsFeature;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.ShulkerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.Material;
import net.p3pp3rf1y.sophisticatedstorage.client.StorageTextureManager;
import net.p3pp3rf1y.sophisticatedstorage.client.render.ChestRenderer;
import net.p3pp3rf1y.sophisticatedstorage.client.render.ShulkerBoxRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Pseudo
@Mixin(ShulkerBoxRenderer.class)
public class ShulkerBoxRendererMixin {

	@WrapOperation(
			method	= "render(Lnet/p3pp3rf1y/sophisticatedstorage/block/ShulkerBoxBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IIZ)V",
			at		= @At(
					value	= "INVOKE",
					target	= "Lnet/p3pp3rf1y/sophisticatedstorage/client/render/ShulkerBoxRenderer;renderTintedModel(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IIILnet/minecraft/client/resources/model/Material;)V",
					ordinal	= 0
			),
			remap	= false
	)
	public void onRenderMainColor(
			ShulkerBoxRenderer	instance,
			PoseStack			poseStack,
			MultiBufferSource	bufferSource,
			int					packedLight,
			int					packedOverlay,
			int					mainColor,
			Material			material,
			Operation<Void>		original
	) {
		var pass =	CoreFeature.isLoaded						()
				&&	ModsFeature.isEnabled						()
				&&	ModsFeature.shouldAccelerateSophisticated	();

		if (pass) {
			CoreFeature.forceAddDefaultLayer(50);
		}

		original.call(
				instance,
				poseStack,
				bufferSource,
				packedLight,
				packedOverlay,
				mainColor,
				material
		);

		if (pass) {
			CoreFeature.resetDefaultLayer();
		}
	}

	@WrapOperation(
			method	= "render(Lnet/p3pp3rf1y/sophisticatedstorage/block/ShulkerBoxBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IIZ)V",
			at		= @At(
					value	= "INVOKE",
					target	= "Lnet/p3pp3rf1y/sophisticatedstorage/client/render/ShulkerBoxRenderer;renderTintedModel(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IIILnet/minecraft/client/resources/model/Material;)V",
					ordinal	= 1
			),
			remap	= false
	)
	public void onRenderAccentColor(
			ShulkerBoxRenderer	instance,
			PoseStack			poseStack,
			MultiBufferSource	bufferSource,
			int					packedLight,
			int					packedOverlay,
			int					mainColor,
			Material			material,
			Operation<Void>		original
	) {
		var pass =	CoreFeature.isLoaded						()
				&&	ModsFeature.isEnabled						()
				&&	ModsFeature.shouldAccelerateSophisticated	();

		if (pass) {
			CoreFeature.forceAddDefaultLayer(51);
		}

		original.call(
				instance,
				poseStack,
				bufferSource,
				packedLight,
				packedOverlay,
				mainColor,
				material
		);

		if (pass) {
			CoreFeature.resetDefaultLayer();
		}
	}

	@WrapOperation(
			method	= "render(Lnet/p3pp3rf1y/sophisticatedstorage/block/ShulkerBoxBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IIZ)V",
			at		= @At(
					value	= "INVOKE",
					target	= "Lnet/minecraft/client/model/ShulkerModel;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;IIFFFF)V",
					ordinal	= 1
			),
			remap	= false
	)
	public void onRenderTier(
			ShulkerModel<?>	instance,
			PoseStack		poseStack,
			VertexConsumer	vertexConsumer,
			int				packedLight,
			int				packedOverlay,
			float			red,
			float			green,
			float			blue,
			float			alpha,
			Operation<Void>	original
	) {
		var pass =	CoreFeature.isLoaded						()
				&&	ModsFeature.isEnabled						()
				&&	ModsFeature.shouldAccelerateSophisticated	();

		if (pass) {
			CoreFeature.forceAddDefaultLayer(52);
		}

		original.call(
				instance,
				poseStack,
				vertexConsumer,
				packedLight,
				packedOverlay,
				red,
				green,
				blue,
				alpha
		);

		if (pass) {
			CoreFeature.resetDefaultLayer();
		}
	}

	@WrapOperation(
			method	= "render(Lnet/p3pp3rf1y/sophisticatedstorage/block/ShulkerBoxBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IIZ)V",
			at		= @At(
					value	= "INVOKE",
					target	= "Lnet/minecraft/client/model/ShulkerModel;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;IIFFFF)V",
					ordinal	= 2
			),
			remap	= false
	)
	public void onRenderHiddenTier(
			ShulkerModel<?>	instance,
			PoseStack		poseStack,
			VertexConsumer	vertexConsumer,
			int				packedLight,
			int				packedOverlay,
			float			red,
			float			green,
			float			blue,
			float			alpha,
			Operation<Void>	original
	) {
		var pass =	CoreFeature.isLoaded						()
				&&	ModsFeature.isEnabled						()
				&&	ModsFeature.shouldAccelerateSophisticated	();

		if (pass) {
			CoreFeature.forceAddDefaultLayer(52);
		}

		original.call(
				instance,
				poseStack,
				vertexConsumer,
				packedLight,
				packedOverlay,
				red,
				green,
				blue,
				alpha
		);

		if (pass) {
			CoreFeature.resetDefaultLayer();
		}
	}
}
