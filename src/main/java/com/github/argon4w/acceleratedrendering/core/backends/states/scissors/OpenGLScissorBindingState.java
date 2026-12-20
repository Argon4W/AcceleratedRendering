package com.github.argon4w.acceleratedrendering.core.backends.states.scissors;

import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.system.MemoryUtil;

import java.nio.IntBuffer;

import static org.lwjgl.opengl.GL46.*;

public class OpenGLScissorBindingState implements IScissorBindingState {

	private final	IntBuffer	bindingScissor;

	private			boolean		enabled;
	private			boolean		recorded;

	public OpenGLScissorBindingState() {
		this.bindingScissor	= MemoryUtil.memAllocInt(4);
		this.enabled		= false;
		this.recorded		= false;
	}

	@Override
	public void capture(GuiGraphics graphics) {
		glGetIntegerv				(GL_SCISSOR_BOX, bindingScissor);
		enabled		= glIsEnabled	(GL_SCISSOR_TEST);
		recorded	= true;
	}

	@Override
	public void restore() {
		if (!recorded) {
			return;
		}

		if (enabled) {
			glEnable	(GL_SCISSOR_TEST);
			glScissor	(
					bindingScissor.get(0),
					bindingScissor.get(1),
					bindingScissor.get(2),
					bindingScissor.get(3)
			);
		} else {
			glDisable(GL_SCISSOR_TEST);
		}

		recorded = false;
	}

	@Override
	public int getScissorX() {
		return bindingScissor.get(0);
	}

	@Override
	public int getScissorY() {
		return bindingScissor.get(1);
	}

	@Override
	public int getScissorWidth() {
		return bindingScissor.get(2);
	}

	@Override
	public int getScissorHeight() {
		return bindingScissor.get(3);
	}

	@Override
	public boolean isScissorEnabled() {
		return enabled;
	}

	@Override
	public void delete() {
		MemoryUtil.memFree(bindingScissor);
		recorded = false;
	}
}
