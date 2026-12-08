package dev.firefx;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Supplier;

/** Settings screen with sliders. Open it with K (rebindable in Controls > Key Binds > Fire FX). */
public class FireFxScreen extends Screen {
	private final Screen parent;

	public FireFxScreen(Screen parent) {
		super(Component.literal("Fire FX"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		FireFxConfig c = FireFxConfig.get();
		int left = this.width / 2 - 155;
		int right = this.width / 2 + 5;
		int w = 150;
		int y = this.height / 2 - 72;

		this.addRenderableWidget(toggle(this.width / 2 - 155, y, 310, "Fire FX", () -> c.enabled, v -> c.enabled = v));
		y += 24;

		this.addRenderableWidget(new FxSlider(left, y, w, 20, "You: width", 0.1f, 5f, c.selfWidth, v -> c.selfWidth = v));
		this.addRenderableWidget(new FxSlider(right, y, w, 20, "Others: width", 0.1f, 5f, c.othersWidth, v -> c.othersWidth = v));
		y += 24;

		this.addRenderableWidget(new FxSlider(left, y, w, 20, "You: height", 0.1f, 5f, c.selfHeight, v -> c.selfHeight = v));
		this.addRenderableWidget(new FxSlider(right, y, w, 20, "Others: height", 0.1f, 5f, c.othersHeight, v -> c.othersHeight = v));
		y += 24;

		this.addRenderableWidget(new FxSlider(left, y, w, 20, "You: up/down", -1.5f, 1.5f, c.selfOffsetY, v -> c.selfOffsetY = v));
		this.addRenderableWidget(new FxSlider(right, y, w, 20, "Others: up/down", -1.5f, 1.5f, c.othersOffsetY, v -> c.othersOffsetY = v));
		y += 24;

		this.addRenderableWidget(toggle(left, y, w, "Hide fire on you", () -> c.hideSelf, v -> c.hideSelf = v));
		this.addRenderableWidget(toggle(right, y, w, "Hide fire on others", () -> c.hideOthers, v -> c.hideOthers = v));
		y += 24;

		this.addRenderableWidget(Button.builder(Component.literal("Reset"), b -> {
			FireFxConfig.reset();
			this.minecraft.setScreen(new FireFxScreen(this.parent));
		}).bounds(left, y, w, 20).build());
		this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> this.onClose())
				.bounds(right, y, w, 20).build());
	}

	@Override
	public void onClose() {
		FireFxConfig.save();
		this.minecraft.setScreen(this.parent);
	}

	private static Button toggle(int x, int y, int width, String label, Supplier<Boolean> getter, Consumer<Boolean> setter) {
		return Button.builder(text(label, getter.get()), b -> {
			boolean next = !getter.get();
			setter.accept(next);
			b.setMessage(text(label, next));
		}).bounds(x, y, width, 20).build();
	}

	private static Component text(String label, boolean on) {
		return Component.literal(label + ": " + (on ? "ON" : "OFF"));
	}

	private static class FxSlider extends AbstractSliderButton {
		private final String label;
		private final float min;
		private final float max;
		private final Consumer<Float> setter;

		FxSlider(int x, int y, int width, int height, String label, float min, float max, float current, Consumer<Float> setter) {
			super(x, y, width, height, Component.empty(), (current - min) / (max - min));
			this.label = label;
			this.min = min;
			this.max = max;
			this.setter = setter;
			this.updateMessage();
		}

		private float real() {
			return this.min + (float) ((this.max - this.min) * this.value);
		}

		@Override
		protected void updateMessage() {
			if (this.label == null) return;
			this.setMessage(Component.literal(this.label + ": " + String.format("%.2f", real())));
		}

		@Override
		protected void applyValue() {
			this.setter.accept(real());
		}
	}
}
