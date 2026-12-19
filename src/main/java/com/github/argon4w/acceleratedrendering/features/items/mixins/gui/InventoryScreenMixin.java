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

	@WrapMethod(method = "renderEntityInInventoryFollowsAngle")
	private static void renderEntityInInventoryFollowsAngleFast(
			GuiGraphics		guiGraphics,
			int				x1,
			int				y1,
			int				x2,
			int				y2,
			int				scale,
			float			yOffset,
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
					x1,
					y1,
					x2,
					y2,
					scale,
					yOffset,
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
				x1,
				y1,
				x2,
				y2,
				scale,
				yOffset,
				angleXComponent,
				angleYComponent,
				entity
		);
	}

	@WrapMethod(method = "renderEntityInInventory")
	private static void renderEntityInInventoryFast(
			GuiGraphics		guiGraphics,
			float			x,
			float			y,
			float			scale,
			Vector3f		translate,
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
					translate,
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
				translate,
				pose,
				cameraOrientation,
				entity
		);
	}
}
