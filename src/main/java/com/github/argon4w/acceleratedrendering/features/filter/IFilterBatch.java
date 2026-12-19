package com.github.argon4w.acceleratedrendering.features.filter;

import com.github.argon4w.acceleratedrendering.features.items.gui.contexts.ItemDrawContext;

import java.util.List;

public interface IFilterBatch {

	List<ItemDrawContext> getFilteredFlatItemDrawContexts	();
	List<ItemDrawContext> getFilteredBlockItemDrawContexts	();
}
