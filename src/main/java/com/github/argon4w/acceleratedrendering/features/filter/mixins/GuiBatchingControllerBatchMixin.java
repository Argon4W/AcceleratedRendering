package com.github.argon4w.acceleratedrendering.features.filter.mixins;

import com.github.argon4w.acceleratedrendering.features.filter.IFilterBatch;
import com.github.argon4w.acceleratedrendering.features.items.gui.GuiBatchingController;
import com.github.argon4w.acceleratedrendering.features.items.gui.contexts.ItemDrawContext;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(GuiBatchingController.Batch.class)
public class GuiBatchingControllerBatchMixin implements IFilterBatch {

	@Unique private final List<ItemDrawContext> filteredFlatItemDrawContexts	= new ReferenceArrayList<>();
	@Unique private final List<ItemDrawContext> filteredBlockItemDrawContexts	= new ReferenceArrayList<>();

	@Inject(
			method	= "reset",
			at		= @At("TAIL"),
			remap	= false
	)
	public void onReset(CallbackInfo ci) {
		filteredFlatItemDrawContexts	.clear();
		filteredBlockItemDrawContexts	.clear();
	}

	@Unique
	@Override
	public List<ItemDrawContext> getFilteredFlatItemDrawContexts() {
		return filteredFlatItemDrawContexts;
	}

	@Unique
	@Override
	public List<ItemDrawContext> getFilteredBlockItemDrawContexts() {
		return filteredBlockItemDrawContexts;
	}
}
