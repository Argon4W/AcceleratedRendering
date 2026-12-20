package com.github.argon4w.acceleratedrendering.compat.sophisticated.mixins;

import com.github.argon4w.acceleratedrendering.features.items.gui.GuiBatchingController;
import com.github.argon4w.acceleratedrendering.features.mods.ModsFeature;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import net.minecraft.client.gui.GuiGraphics;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(StorageScreenBase.class)
public class StorageScreenBaseMixin {

	@Inject(
			method	= "renderSuper",
			at		= @At("HEAD"),
			remap	= false
	)
	public void startBatching(
			GuiGraphics						guiGraphics,
			int								mouseX,
			int								mouseY,
			float							partialTick,
			CallbackInfo					ci,
			@Share("depth") LocalFloatRef	depth,
			@Share("batch") LocalBooleanRef	batch
	) {
		if (		ModsFeature.isEnabled						()
				&&	ModsFeature.shouldAccelerateSophisticated	()
		) {
			depth.set(0.0f);
			batch.set(GuiBatchingController.INSTANCE.startBatching(guiGraphics));
		}
	}

	@Inject(
			method	= "renderSuper",
			at		= @At(
					value	= "INVOKE",
					target	= "Lnet/minecraftforge/eventbus/api/IEventBus;post(Lnet/minecraftforge/eventbus/api/Event;)Z",
					shift	= At.Shift.BEFORE,
					ordinal	= 1
			),
			remap	= false
	)
	public void flushBatching(
			GuiGraphics						guiGraphics,
			int								mouseX,
			int								mouseY,
			float							partialTick,
			CallbackInfo					ci,
			@Share("depth")	LocalFloatRef	depth,
			@Share("batch")	LocalBooleanRef	batch
	) {
		if (batch.get()) {
			depth.set(GuiBatchingController.INSTANCE.flushBatching(guiGraphics));

			var pose = guiGraphics
					.pose()
					.last()
					.pose();

			var previousDepth = GuiBatchingController.getDepth(pose);

			guiGraphics
					.pose			()
					.last			()
					.pose			()
					.translateLocal	(
							0.0f,
							0.0f,
							depth.get() - previousDepth
					);
		}
	}

	@Inject(
			method	= "renderSuper",
			at		= @At("TAIL"),
			remap	= false
	)
	public void liftGlobalLayer(
			GuiGraphics							guiGraphics,
			int									mouseX,
			int									mouseY,
			float								partialTick,
			CallbackInfo						ci,
			@Share("depth")		LocalFloatRef	depth,
			@Share("batch")		LocalBooleanRef	batch
	) {
		if (batch.get()) {
			var pose = guiGraphics
					.pose()
					.last()
					.pose();

			var previousDepth = GuiBatchingController.getDepth(pose);

			guiGraphics
					.pose			()
					.last			()
					.pose			()
					.translateLocal	(
							0.0f,
							0.0f,
							depth.get() - previousDepth
					);
		}
	}
}
