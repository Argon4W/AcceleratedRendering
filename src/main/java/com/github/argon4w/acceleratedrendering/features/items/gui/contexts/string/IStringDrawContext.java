package com.github.argon4w.acceleratedrendering.features.items.gui.contexts.string;

import com.github.argon4w.acceleratedrendering.features.items.gui.contexts.IGuiElementContext;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix3f;

public interface IStringDrawContext extends IGuiElementContext {

	Matrix3f NORMAL = new Matrix3f().identity();

	void drawString(MultiBufferSource buffer);

	@Override
	default float range() {
		return 0.1f;
	}

	@Override
	default Matrix3f normal() {
		return NORMAL;
	}
}
