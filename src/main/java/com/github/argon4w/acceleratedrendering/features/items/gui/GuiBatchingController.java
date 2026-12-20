package com.github.argon4w.acceleratedrendering.features.items.gui;

import com.github.argon4w.acceleratedrendering.core.CoreBuffers;
import com.github.argon4w.acceleratedrendering.core.CoreFeature;
import com.github.argon4w.acceleratedrendering.core.CoreStates;
import com.github.argon4w.acceleratedrendering.core.buffers.accelerated.builders.BufferSourceExtension;
import com.github.argon4w.acceleratedrendering.core.buffers.accelerated.builders.VertexConsumerExtension;
import com.github.argon4w.acceleratedrendering.core.buffers.accelerated.layers.LayerDrawType;
import com.github.argon4w.acceleratedrendering.core.utils.PoseStackExtension;
import com.github.argon4w.acceleratedrendering.core.utils.RenderTypeUtils;
import com.github.argon4w.acceleratedrendering.features.items.AcceleratedItemRenderingFeature;
import com.github.argon4w.acceleratedrendering.features.items.gui.contexts.*;
import com.github.argon4w.acceleratedrendering.features.items.gui.contexts.string.IStringDrawContext;
import com.github.argon4w.acceleratedrendering.features.items.gui.renderers.AcceleratedBlitRenderer;
import com.github.argon4w.acceleratedrendering.features.items.gui.renderers.AcceleratedFillRenderer;
import com.github.argon4w.acceleratedrendering.features.items.gui.renderers.AcceleratedGradientRenderer;
import com.mojang.blaze3d.platform.Lighting;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import lombok.Getter;
import lombok.experimental.ExtensionMethod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.neoforged.neoforge.client.ItemDecoratorHandler;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryStack;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.TreeMap;

import static org.lwjgl.opengl.GL46.*;

@ExtensionMethod({
		VertexConsumerExtension	.class,
		BufferSourceExtension	.class,
		PoseStackExtension		.class,
})
public class GuiBatchingController {

	public static	final GuiBatchingController	INSTANCE	= new GuiBatchingController();

	private			final HashMap<Range, Batch>	rangeBatches;
	private			final TreeMap<Float, Layer>	depthLayers;

	private GuiBatchingController() {
		this.rangeBatches	= new LinkedHashMap	<>();
		this.depthLayers	= new TreeMap		<>();
	}

	public boolean startBatching(GuiGraphics graphics) {
		if (		graphics.bufferSource().getAcceleratable()	.isBufferSourceAcceleratable		()
				&&	AcceleratedItemRenderingFeature				.isEnabled							()
				&&	AcceleratedItemRenderingFeature				.shouldUseAcceleratedPipeline		()
				&&	AcceleratedItemRenderingFeature				.shouldAccelerateInGui				()
				&&	AcceleratedItemRenderingFeature				.shouldUseGuiItemBatching			()
				&&	CoreFeature									.isLoaded							()
				&&	CoreFeature									.shouldForceAccelerateTranslucent	()
				&& !CoreFeature									.isGuiBatching						()
		) {
			CoreFeature.setGuiBatching();

			return true;
		}

		return false;
	}

	@SuppressWarnings("UnstableApiUsage")
	public float flushBatching(GuiGraphics graphics) {
		if (CoreFeature.isGuiBatching()) {
			CoreFeature.resetGuiBatching();

			if (depthLayers.isEmpty()) {
				return 0.0f;
			}

			var itemRenderer	= Minecraft.getInstance()	.getItemRenderer();
			var bufferSource	= graphics					.bufferSource	();
			var poseStack		= graphics					.pose			();
			var lastShift		= 0.0f;

			for (var depthLayer : depthLayers.values()) {
				var layerElements	= depthLayer	.getLayerItems	();
				var layerDepth		= depthLayer	.getLayerDepth	();
				var upperDepth		= depthLayers	.higherKey		(layerDepth);
				var offset			= 0.0f;
				var step			= 0.1f;

				if (upperDepth != null) {
					step = (upperDepth - layerDepth) / layerElements.size();
				}

				for (var element : layerElements) {
					element.transform().translateLocal(
							0.0f,
							0.0f,
							lastShift + offset
					);

					offset += step;
				}

				lastShift += depthLayer.getLayerRange();
			}

			var flushRange = Range.capture();

			for (var batch : rangeBatches.values()) {
				CoreFeature.setRenderingGui();

				var range						= batch.getRange					();
				var bannerPatternDrawContexts	= batch.getBannerPatternDrawContexts();
				var entityDrawContexts			= batch.getEntityDrawContexts		();
				var entityFollowDrawContexts	= batch.getEntityFollowDrawContexts	();
				var blitDrawContexts			= batch.getBlitDrawContexts			();
				var fillDrawContexts			= batch.getFillDrawContexts			();
				var gradientDrawContexts		= batch.getGradientDrawContexts		();
				var stringDrawContexts			= batch.getStringDrawContexts		();
				var flatItemDrawContexts		= batch.getFlatItemDrawContexts		();
				var blockItemDrawContexts		= batch.getBlockItemDrawContexts	();
				var decoratorDrawContexts		= batch.getDecoratorDrawContexts	();
				var highlightDrawContexts		= batch.getHighlightDrawContexts	();
				var tooltipDrawContexts			= batch.getTooltipDrawContexts		();

				range.set();

				CoreFeature.forceSetDefaultLayer				(10000);
				CoreFeature.forceSetDefaultLayerBeforeFunction	(Lighting::setupForEntityInInventory);
				CoreFeature.forceSetDefaultLayerAfterFunction	(Lighting::setupFor3DItems);

				for (int index = 0, size = entityDrawContexts.size(); index < size; index ++) {
					var context = entityDrawContexts.get(index);

					poseStack.pushPose();
					poseStack.withPose(context.transform(), context.normal());

					InventoryScreen.renderEntityInInventory(
							graphics,
							context.x					(),
							context.y					(),
							context.scale				(),
							context.translate			(),
							context.pose				(),
							context.cameraOrientation	(),
							context.entity				()
					);

					poseStack.popPose();
				}

				for (int index = 0, size = entityFollowDrawContexts.size(); index < size; index ++) {
					var context = entityFollowDrawContexts.get(index);

					poseStack.pushPose();
					poseStack.withPose(context.transform(), context.normal());

					InventoryScreen.renderEntityInInventoryFollowsAngle(
							graphics,
							context.x1				(),
							context.y1				(),
							context.x2				(),
							context.y2				(),
							context.scale			(),
							context.yOffset			(),
							context.angleXComponent	(),
							context.angleYComponent	(),
							context.entity			()
					);

					poseStack.popPose();
				}

				CoreFeature.resetDefaultLayer				();
				CoreFeature.resetDefaultLayerBeforeFunction	();
				CoreFeature.resetDefaultLayerAfterFunction	();

				for (int index = 0, size = blitDrawContexts.size(); index < size; index ++) {
					var context = blitDrawContexts.get(index);

					var extension = graphics.bufferSource().getBuffer(GuiRenderTypes.blit(context.atlasLocation())).getAccelerated();

					if (extension.isAccelerated()) {
						extension.doRender(
								AcceleratedBlitRenderer.INSTANCE,
								context,
								context.transform	(),
								context.normal		(),
								context.blitLight	(),
								context.blitOverlay	(),
								context.blitColor	()
						);
					}
				}

				for (int index = 0, size = fillDrawContexts.size(); index < size; index ++) {
					var context = fillDrawContexts.get(index);

					var extension = graphics.bufferSource().getBuffer(context.renderType()).getAccelerated();

					if (extension.isAccelerated()) {
						extension.doRender(
								AcceleratedFillRenderer.INSTANCE,
								context,
								context.transform	(),
								context.normal		(),
								context.light		(),
								context.overlay		(),
								context.color		()
						);
					}
				}

				for (int index = 0, size = gradientDrawContexts.size(); index < size; index ++) {
					var context = gradientDrawContexts.get(index);

					var extension = graphics.bufferSource().getBuffer(context.renderType()).getAccelerated();

					if (extension.isAccelerated()) {
						extension.doRender(
								AcceleratedGradientRenderer.INSTANCE,
								context,
								context.transform	(),
								context.normal		(),
								context.light		(),
								context.overlay		(),
								-1
						);
					}
				}

				for (int index = 0, size = stringDrawContexts.size(); index < size; index ++) {
					stringDrawContexts.get(index).drawString(graphics.bufferSource());
				}

				Lighting	.setupForFlatItems					();
				CoreFeature	.forceSetDefaultLayer				(1);
				CoreFeature	.forceSetDefaultLayerBeforeFunction	(Lighting::setupForFlatItems);
				CoreFeature	.forceSetDefaultLayerAfterFunction	(Lighting::setupFor3DItems);

				for (int index = 0, size = bannerPatternDrawContexts.size(); index < size; index ++) {
					var context = bannerPatternDrawContexts.get(index);

					poseStack.pushPose();
					poseStack.withPose(context.transform(), context.normal());

					var flagPart = context.flagPart();

					flagPart.x = context.flagX();
					flagPart.y = context.flagY();
					flagPart.z = context.flagZ();

					flagPart.xRot = context.flagXRot();
					flagPart.yRot = context.flagYRot();
					flagPart.zRot = context.flagZRot();

					BannerRenderer.renderPatterns(
							poseStack,
							graphics.bufferSource	(),
							context	.packedLight	(),
							context	.packedOverlay	(),
							flagPart,
							context.flagMaterial(),
							context.banner		(),
							context.baseColor	(),
							context.patterns	(),
							context.glint		()
					);

					poseStack.popPose();
				}

				for (int index = 0, size = flatItemDrawContexts.size(); index < size; index ++) {
					var context = flatItemDrawContexts.get(index);

					poseStack.pushPose();
					poseStack.withPose(context.transform(), context.normal());

					itemRenderer.render(
							context.itemStack		(),
							context.displayContext	(),
							context.leftHand		(),
							poseStack,
							bufferSource,
							context.combinedLight	(),
							context.combinedOverlay	(),
							context.bakedModel		()
					);

					poseStack.popPose();
				}

				graphics	.flush							();
				Lighting	.setupFor3DItems				();
				CoreFeature	.resetDefaultLayer				();
				CoreFeature	.resetDefaultLayerBeforeFunction();
				CoreFeature	.resetDefaultLayerAfterFunction	();

				for (int index = 0, size = blockItemDrawContexts.size(); index < size; index ++) {
					var context = blockItemDrawContexts.get(index);

					poseStack.pushPose();
					poseStack.withPose(context.transform(), context.normal());

					itemRenderer.render(
							context.itemStack		(),
							context.displayContext	(),
							context.leftHand		(),
							poseStack,
							bufferSource,
							context.combinedLight	(),
							context.combinedOverlay	(),
							context.bakedModel		()
					);

					poseStack.popPose();
				}

				CoreFeature	.resetRenderingGui	();
				graphics	.flush				();
				drawAllBuffers					();

				for (int index = 0, size = decoratorDrawContexts.size(); index < size; index ++) {
					var context = decoratorDrawContexts.get(index);

					poseStack.pushPose();
					poseStack.withPose(context.transform(), context.normal());

					context.handler().render(
							graphics,
							context.font	(),
							context.stack	(),
							context.xOffset	(),
							context.yOffset	()
					);

					graphics.pose().popPose();
				}

				for (int index = 0, size = highlightDrawContexts.size(); index < size; index ++) {
					var context = highlightDrawContexts.get(index);

					poseStack.pushPose();
					poseStack.withPose(context.transform(), context.normal());

					AbstractContainerScreen.renderSlotHighlight(
							graphics,
							context.highlightX	(),
							context.highlightY	(),
							context.blitOffset	(),
							context.color		()
					);

					graphics.pose().popPose();
				}

				for (int index = 0, size = tooltipDrawContexts.size(); index < size; index ++) {
					var context = tooltipDrawContexts.get(index);

					poseStack.pushPose();
					poseStack.withPose(context.transform(), context.normal());

					graphics.renderTooltipInternal(
							context.font				(),
							context.components			(),
							context.mouseX				(),
							context.mouseY				(),
							context.tooltipPositioner	()
					);

					poseStack.popPose();
				}

				batch.reset();
			}

			var lastLayer = depthLayers.lastEntry().getValue();

			var depthOffset =	lastLayer.getLayerDepth() +
								lastLayer.getLayerItems().size() * 0.1f +
								lastShift;

			rangeBatches.clear	();
			depthLayers	.clear	();
			flushRange	.set	();

			return depthOffset;
		}

		return 0.0f;
	}

	public void drawAllBuffers() {
		CoreStates						.recordBuffers	();
		CoreBuffers.POS					.prepareBuffers	();
		CoreBuffers.POS_TEX_COLOR		.prepareBuffers	();
		CoreBuffers.POS_COLOR_TEX_LIGHT	.prepareBuffers	();
		CoreBuffers.ENTITY				.prepareBuffers	();
		CoreBuffers.BLOCK				.prepareBuffers	();
		CoreBuffers.POS_COLOR			.prepareBuffers	();
		CoreBuffers.POS_TEX				.prepareBuffers	();
		CoreStates						.restoreBuffers	();

		CoreBuffers.POS					.drawBuffers	(LayerDrawType.ALL);
		CoreBuffers.POS_TEX_COLOR		.drawBuffers	(LayerDrawType.ALL);
		CoreBuffers.POS_COLOR_TEX_LIGHT	.drawBuffers	(LayerDrawType.ALL);
		CoreBuffers.ENTITY				.drawBuffers	(LayerDrawType.ALL);
		CoreBuffers.BLOCK				.drawBuffers	(LayerDrawType.ALL);
		CoreBuffers.POS_COLOR			.drawBuffers	(LayerDrawType.ALL);
		CoreBuffers.POS_TEX				.drawBuffers	(LayerDrawType.ALL);

		CoreBuffers.POS					.clearBuffers	();
		CoreBuffers.POS_TEX_COLOR		.clearBuffers	();
		CoreBuffers.POS_COLOR_TEX_LIGHT	.clearBuffers	();
		CoreBuffers.ENTITY				.clearBuffers	();
		CoreBuffers.BLOCK				.clearBuffers	();
		CoreBuffers.POS_COLOR			.clearBuffers	();
		CoreBuffers.POS_TEX				.clearBuffers	();
	}

	public void submitBannerPattern(
			Matrix4f			transform,
			Matrix3f			normal,
			int					packedLight,
			int					packedOverlay,
			ModelPart			flagPart,
			Material			flagMaterial,
			boolean				banner,
			DyeColor			baseColor,
			BannerPatternLayers	patterns,
			boolean				glint
	) {
		var range = Range.capture();

		var depth = getDepth(transform);
		var batch = getBatch(range);
		var layer = getLayer(depth);

		var context = new BannerPatternDrawContext(
				new Matrix4f(transform),
				new Matrix3f(normal),
				packedLight,
				packedOverlay,
				flagPart,
				flagMaterial,
				banner,
				baseColor,
				patterns,
				glint,
				flagPart.x,
				flagPart.y,
				flagPart.z,
				flagPart.xRot,
				flagPart.yRot,
				flagPart.zRot
		);

		batch.getBannerPatternDrawContexts().add(context);
		layer								.add(context);
	}

	public void submitEntity(
			Matrix4f		transform,
			Matrix3f		normal,
			float			x,
			float			y,
			float			scale,
			Vector3f		translate,
			Quaternionf 	pose,
			Quaternionf		cameraOrientation,
			LivingEntity	entity
	) {
		var range = Range.capture();

		var depth = getDepth(transform);
		var batch = getBatch(range);
		var layer = getLayer(depth);

		var context = new EntityDrawContext(
				new Matrix4f(transform),
				new Matrix3f(normal),
				x,
				y,
				scale,
				translate,
				pose,
				cameraOrientation,
				entity
		);

		batch.getEntityDrawContexts()	.add(context);
		layer							.add(context);
	}

	public void submitEntityFollow(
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
	) {
		var range = Range.capture();

		var depth = getDepth(transform);
		var batch = getBatch(range);
		var layer = getLayer(depth);

		var context = new EntityFollowDrawContext(
				transform,
				normal,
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

		batch.getEntityFollowDrawContexts()	.add(context);
		layer								.add(context);
	}

	public void submitBlit(
			Matrix4f			transform,
			Matrix3f			normal,
			ResourceLocation	atlasLocation,
			int					minX,
			int					maxX,
			int					minY,
			int					maxY,
			int					blitOffset,
			int					blitColor,
			float				minU,
			float				maxU,
			float				minV,
			float				maxV
	) {
		var range = Range.capture();

		var depth = getDepth(transform, blitOffset);
		var batch = getBatch(range);
		var layer = getLayer(depth);

		var context = new BlitDrawContext(
				new Matrix4f(transform),
				new Matrix3f(normal),
				atlasLocation,
				minX,
				maxX,
				minY,
				maxY,
				blitOffset,
				blitColor,
				0,
				0,
				minU,
				maxU,
				minV,
				maxV
		);

		batch.getBlitDrawContexts()	.add(context);
		layer						.add(context);
	}

	public void submitItem(
			Matrix4f			transform,
			Matrix3f			normal,
			ItemStack			itemStack,
			ItemDisplayContext	displayContext,
			boolean				leftHand,
			int					combinedLight,
			int					combinedOverlay,
			BakedModel			bakedModel,
			boolean				blockLight
	) {
		var range = Range.capture();

		var depth = getDepth(transform);
		var batch = getBatch(range);
		var layer = getLayer(depth);

		var context = new ItemDrawContext(
				new Matrix4f(transform),
				new Matrix3f(normal),
				itemStack,
				displayContext,
				leftHand,
				combinedLight,
				combinedOverlay,
				bakedModel
		);

		var contexts = blockLight
				? batch.getBlockItemDrawContexts()
				: batch.getFlatItemDrawContexts();

		contexts.add(context);
		layer	.add(context);
	}

	public void submitFill(
			Matrix4f	transform,
			Matrix3f	normal,
			RenderType	renderType,
			int			minX,
			int			minY,
			int			maxX,
			int			maxY,
			int			blitOffset,
			int			color
	) {
		var range = Range.capture();

		if (RenderTypeUtils.hasDepth(renderType)) {
			var depth = getDepth(transform, blitOffset);
			var layer = getLayer(depth);
			var batch = getBatch(range);

			var context = new FillDrawContext(
					new Matrix4f(transform),
					new Matrix3f(normal),
					renderType,
					minX,
					minY,
					maxX,
					maxY,
					blitOffset,
					color,
					0,
					0
			);

			batch.getFillDrawContexts()	.add(context);
			layer						.add(context);
		} else {
			var depth = depthLayers
					.lastEntry	()
					.getValue	()
					.getNext	();

			var under = getDepth(transform, blitOffset);
			var layer = getLayer(depth);
			var batch = getBatch(range);

			var depthRenderType = RenderTypeUtils.withDepth(renderType);

			var context = new FillDrawContext(
					new Matrix4f(transform),
					new Matrix3f(normal),
					depthRenderType,
					minX,
					minY,
					maxX,
					maxY,
					0,
					color,
					0,
					0
			);

			context.transform().translateLocal(
					0.0f,
					0.0f,
					depth - under
			);

			batch.getFillDrawContexts()	.add(context);
			layer						.add(context);
		}
	}

	public void submitGradient(
			Matrix4f	transform,
			Matrix3f	normal,
			RenderType	renderType,
			int			minX,
			int			minY,
			int			maxX,
			int			maxY,
			int			blitOffset,
			int			colorFrom,
			int			colorTo
	) {
		var range = Range.capture();

		if (RenderTypeUtils.hasDepth(renderType)) {
			var depth = getDepth(transform, blitOffset);
			var layer = getLayer(depth);
			var batch = getBatch(range);

			var context = new GradientDrawContext(
					new Matrix4f(transform),
					new Matrix3f(normal),
					renderType,
					minX,
					minY,
					maxX,
					maxY,
					blitOffset,
					colorFrom,
					colorTo,
					0,
					0
			);

			batch.getGradientDrawContexts()	.add(context);
			layer							.add(context);
		} else {
			var depth = depthLayers
					.lastEntry	()
					.getValue	()
					.getNext	();

			var under = getDepth(transform, blitOffset);
			var layer = getLayer(depth);
			var batch = getBatch(range);

			var depthRenderType = RenderTypeUtils.withDepth(renderType);

			var context = new GradientDrawContext(
					new Matrix4f(transform),
					new Matrix3f(normal),
					depthRenderType,
					minX,
					minY,
					maxX,
					maxY,
					0,
					colorFrom,
					colorTo,
					0,
					0
			);

			context.transform().translateLocal(
					0.0f,
					0.0f,
					depth - under
			);

			batch.getGradientDrawContexts()	.add(context);
			layer							.add(context);
		}
	}

	@SuppressWarnings("UnstableApiUsage")
	public void submitCustomDecorator(
			Matrix4f				transform,
			Matrix3f				normal,
			ItemDecoratorHandler	handler,
			Font					font,
			ItemStack				itemStack,
			int						xOffset,
			int						yOffset
	) {
		var range = Range.capture();

		var depth = getDepth(transform, 1.0f);
		var batch = getBatch(range);
		var layer = getLayer(depth);

		var context = new DecoratorDrawContext(
				new Matrix4f(transform),
				new Matrix3f(normal),
				handler,
				font,
				itemStack,
				xOffset,
				yOffset
		);

		batch.getDecoratorDrawContexts().add(context);
		layer							.add(context);
	}

	public void submitHighlight(
			Matrix4f	transform,
			Matrix3f	normal,
			int			highlightX,
			int			highlightY,
			int			blitOffset,
			int			color
	) {
		var range = Range.capture();

		var depth = getDepth(transform, blitOffset);
		var batch = getBatch(range);
		var layer = getLayer(depth);

		var context = new HighlightDrawContext(
				new Matrix4f(transform),
				new Matrix3f(normal),
				highlightX,
				highlightY,
				blitOffset,
				color
		);

		batch.getHighlightDrawContexts().add(context);
		layer							.add(context);
	}

	public void submitTooltip(
			Matrix4f						transform,
			Matrix3f						normal,
			Font							font,
			List<ClientTooltipComponent>	components,
			int								mouseX,
			int								mouseY,
			ClientTooltipPositioner			tooltipPositioner
	) {
		var range = Range.capture();

		var depth = getDepth(transform);
		var batch = getBatch(range);
		var layer = getLayer(depth);

		var context = new TooltipDrawContext(
				new Matrix4f(transform),
				new Matrix3f(normal),
				font,
				components,
				mouseX,
				mouseY,
				tooltipPositioner
		);

		batch.getTooltipDrawContexts()	.add(context);
		layer							.add(context);
	}

	public void submitString(IStringDrawContext context) {
		var range = Range.capture();

		var depth = getDepth(context.transform());
		var batch = getBatch(range);
		var layer = getLayer(depth);

		batch.getStringDrawContexts()	.add(context);
		layer							.add(context);
	}

	private Layer getLayer(float depth) {
		var layer = depthLayers.get(depth);

		if (layer == null) {
			layer = new Layer(depth);
		}

		return layer;
	}

	private Batch getBatch(Range range) {
		var batch = rangeBatches.get(range);

		if (batch == null) {
			batch = new Batch(range);
		}

		return batch;
	}

	public static float getDepth(Matrix4f matrix, float offset) {
		return	matrix.m22() * offset +
				matrix.m32();
	}

	public static float getDepth(Matrix4f matrix) {
		return matrix.m32();
	}

	public record Range(
			int		scissorX,
			int		scissorY,
			int		scissorWidth,
			int		scissorHeight,
			boolean	scissorEnabled
	) {
		public static Range capture() {
			try(var stack = MemoryStack.stackPush()) {
				var scissorState = stack.callocInt(1);
				var scissorRange = stack.callocInt(4);

				glGetIntegerv(GL_SCISSOR_TEST,	scissorState);
				glGetIntegerv(GL_SCISSOR_BOX,	scissorRange);

				return new Range(
						scissorRange.get(0),
						scissorRange.get(1),
						scissorRange.get(2),
						scissorRange.get(3),
						scissorState.get(0) == GL_TRUE
				);
			}
		}

		public void set() {
			if (scissorEnabled) {
				glEnable	(GL_SCISSOR_TEST);
				glScissor	(
						scissorX,
						scissorY,
						scissorWidth,
						scissorHeight
				);
			} else {
				glDisable(GL_SCISSOR_TEST);
			}
		}
	}

	@Getter
	public class Layer {

		private final	List<IGuiElementContext>	layerItems;
		private final	float						layerDepth;
		private			float						layerRange;

		public Layer(float depth) {
			this.layerItems = new ReferenceArrayList<>();
			this.layerDepth = depth;
			this.layerRange = 0.0f;

			depthLayers.put(depth, this);
		}

		public void add(IGuiElementContext context) {
			layerItems.add(context);

			if (layerRange < context.range()) {
				layerRange = context.range();
			}
		}

		public float getNext() {
			return	layerDepth +
					layerRange;
		}
	}

	@Getter
	public class Batch {

		private final Range								range;
		private final List<BannerPatternDrawContext>	bannerPatternDrawContexts;
		private final List<EntityDrawContext>			entityDrawContexts;
		private final List<EntityFollowDrawContext>		entityFollowDrawContexts;
		private final List<BlitDrawContext>				blitDrawContexts;
		private final List<IStringDrawContext>			stringDrawContexts;
		private final List<DecoratorDrawContext>		decoratorDrawContexts;
		private final List<FillDrawContext>				fillDrawContexts;
		private final List<HighlightDrawContext>		highlightDrawContexts;
		private final List<GradientDrawContext>			gradientDrawContexts;
		private final List<ItemDrawContext>				flatItemDrawContexts;
		private final List<ItemDrawContext>				blockItemDrawContexts;
		private final List<TooltipDrawContext>			tooltipDrawContexts;

		public Batch(Range range) {
			this.range						= range;
			this.bannerPatternDrawContexts	= new ReferenceArrayList<>();
			this.entityDrawContexts			= new ReferenceArrayList<>();
			this.entityFollowDrawContexts	= new ReferenceArrayList<>();
			this.blitDrawContexts			= new ReferenceArrayList<>();
			this.stringDrawContexts			= new ReferenceArrayList<>();
			this.decoratorDrawContexts		= new ReferenceArrayList<>();
			this.fillDrawContexts			= new ReferenceArrayList<>();
			this.highlightDrawContexts		= new ReferenceArrayList<>();
			this.gradientDrawContexts		= new ReferenceArrayList<>();
			this.flatItemDrawContexts		= new ReferenceArrayList<>();
			this.blockItemDrawContexts		= new ReferenceArrayList<>();
			this.tooltipDrawContexts		= new ReferenceArrayList<>();

			rangeBatches.put(range, this);
		}

		public void reset() {
			bannerPatternDrawContexts	.clear();
			entityDrawContexts			.clear();
			entityFollowDrawContexts	.clear();
			blitDrawContexts			.clear();
			stringDrawContexts			.clear();
			decoratorDrawContexts		.clear();
			fillDrawContexts			.clear();
			highlightDrawContexts		.clear();
			gradientDrawContexts		.clear();
			flatItemDrawContexts		.clear();
			blockItemDrawContexts		.clear();
			tooltipDrawContexts			.clear();
		}
	}
}
