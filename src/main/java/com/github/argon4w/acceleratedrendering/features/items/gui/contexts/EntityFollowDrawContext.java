package com.github.argon4w.acceleratedrendering.features.items.gui.contexts;

import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public record EntityFollowDrawContext(
		Matrix4f		transform,
		Matrix3f		normal,
		int				x1,
		int				y1,
		int				x2,
		int				y2,
		int				scale,
		float			yOffset,
		float			angleXComponent,
		float			angleYComponent,
		LivingEntity	entity
) implements IGuiElementContext {

	@Override
	public float range() {
		return 16.0f;
	}
}
