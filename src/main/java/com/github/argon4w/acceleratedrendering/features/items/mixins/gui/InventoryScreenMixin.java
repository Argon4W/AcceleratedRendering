package com.github.argon4w.acceleratedrendering.features.items.mixins.gui;

import com.github.argon4w.acceleratedrendering.core.CoreFeature;
import com.github.argon4w.acceleratedrendering.core.buffers.accelerated.builders.BufferSourceExtension;
import com.github.argon4w.acceleratedrendering.features.items.gui.GuiBatchingController;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import lombok.experimental.ExtensionMethod;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;

@ExtensionMethod(BufferSourceExtension	.class)
@Mixin			(InventoryScreen		.class)
public class InventoryScreenMixin {

	@WrapMethod(
			method	= "renderEntityInInventoryFollowsAngle",
			remap	= false
	)
	private static void renderEntityInInventoryFollowsAngleFast(
			GuiGraphics		guiGraphics,
			int				x,
			int				y,
			int				scale,
			float			angleXComponent,
			float			angleYComponent,
			LivingEntity	entity,
			Operation<Void>	original
	) {
		if (		!	CoreFeature.isLoaded				()
				||	!	CoreFeature.isGuiBatching			()
				||		CoreFeature.shouldByPassGuiBatching	()
		) {
			original.call(
					guiGraphics,
					x,
					y,
					scale,
					angleXComponent,
					angleYComponent,
					entity
			);
			return;
		}

		var last = guiGraphics.pose().last();

		GuiBatchingController.INSTANCE.submitEntityFollow(
				last.pose	(),
				last.normal	(),
				x,
				y,
				scale,
				angleXComponent,
				angleYComponent,
				entity
		);
	}

	@WrapMethod(method = "renderEntityInInventory")
	private static void renderEntityInInventoryFast(
			GuiGraphics		guiGraphics,
			int				x,
			int				y,
			int				scale,
			Quaternionf		pose,
			Quaternionf		cameraOrientation,
			LivingEntity	entity,
			Operation<Void>	original
	) {
		if (		!	CoreFeature.isLoaded				()
				||	!	CoreFeature.isGuiBatching			()
				||		CoreFeature.shouldByPassGuiBatching	()
		) {
			original.call(
					guiGraphics,
					x,
					y,
					scale,
					pose,
					cameraOrientation,
					entity
			);
			return;
		}

		var last = guiGraphics.pose().last();

		GuiBatchingController.INSTANCE.submitEntity(
				last.pose	(),
				last.normal	(),
				x,
				y,
				scale,
				pose,
				cameraOrientation,
				entity
		);
	}
}
