package com.sixbell.toppayer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {
    private final Config config = TopPayer.config;
    private int[] box = new int[4];
    private boolean dragging;
    private double grabX;
    private double grabY;

    public ConfigScreen() {
        super(Component.literal("Top Payer settings"));
    }

    @Override
    protected void init() {
        int mid = width / 2;
        int y = height / 2 - 50;
        add("Top left", mid - 102, y, 100, () -> place(0, 0));
        add("Top right", mid + 2, y, 100, () -> place(1, 0));
        add("Bottom left", mid - 102, y + 24, 100, () -> place(0, 1));
        add("Bottom right", mid + 2, y + 24, 100, () -> place(1, 1));
        add("Smaller", mid - 102, y + 48, 100, () -> config.scale = Math.max(0.5, config.scale - 0.25));
        add("Bigger", mid + 2, y + 48, 100, () -> config.scale = Math.min(3.0, config.scale + 0.25));
        add("Show: " + onOff(config.visible), mid - 102, y + 72, 100, () -> {
            config.visible = !config.visible;
            rebuildWidgets();
        });
        add("Background: " + onOff(config.background), mid + 2, y + 72, 100, () -> {
            config.background = !config.background;
            rebuildWidgets();
        });
        add(config.addUp ? "Mode: total paid" : "Mode: biggest payment", mid - 102, y + 96, 204, () -> {
            config.addUp = !config.addUp;
            config.reset();
            rebuildWidgets();
        });
        add("Reset top payer", mid - 102, y + 120, 100, config::reset);
        add("Done", mid + 2, y + 120, 100, this::onClose);
    }

    private void add(String label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
                .bounds(x, y, w, 20).build());
    }

    private static String onOff(boolean value) {
        return value ? "On" : "Off";
    }

    private void place(double x, double y) {
        config.x = x;
        config.y = y;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, "Drag the box to move it", width / 2, height / 2 - 66, 0xFFFFFFFF);
        boolean empty = config.topName.isEmpty();
        String name = empty ? minecraft.getUser().getName() : config.topName;
        box = Hud.draw(g, config, name, empty ? 1000 : config.topAmount);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0 && event.x() >= box[0] && event.x() < box[0] + box[2]
                && event.y() >= box[1] && event.y() < box[1] + box[3]) {
            dragging = true;
            grabX = event.x() - box[0];
            grabY = event.y() - box[1];
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (!dragging) return super.mouseDragged(event, dx, dy);
        place(fraction(event.x() - grabX, width - box[2]), fraction(event.y() - grabY, height - box[3]));
        return true;
    }

    private static double fraction(double position, int space) {
        return space <= 0 ? 0 : Math.max(0, Math.min(1, position / space));
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = false;
        return super.mouseReleased(event);
    }

    @Override
    public void onClose() {
        config.save();
        super.onClose();
    }
}
