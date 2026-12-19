package com.github.argon4w.acceleratedrendering.core.backends.states.scissors;

import com.github.argon4w.acceleratedrendering.core.backends.states.IBindingState;

public interface IScissorBindingState extends IBindingState {

	int		getScissorX		();
	int		getScissorY		();
	int		getScissorWidth	();
	int		getScissorHeight();
	boolean	isScissorEnabled();
}
