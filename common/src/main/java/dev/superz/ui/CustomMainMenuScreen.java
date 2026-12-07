package dev.superz.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.text.Text;
import org.joml.Matrix4f;

/**
 * SuperZ launch intro — a custom title screen that replaces the vanilla "Minecraft"
 * main menu so the game opens on a big glowing "SUPERZ" title instead of the Mojang logo.
 */
public class CustomMainMenuScreen extends Screen {

    private static final String TITLE = "SUPERZ";
    private static final String SUBTITLE = "ANARCHY CLIENT";
    private static final String VERSION = "SUPERZ 0.5.0-BETA";

    private static final int TITLE_COLOR = 0xFFFFFFFF;
    private static final int TITLE_GLOW_COLOR = 0xFFFF6A00;
    private static final int SUBTITLE_COLOR = 0xFFAAB7C6;
    private static final int VERSION_COLOR = 0xFF8E9BAB;
    private static final int BACKGROUND_COLOR = 0xFF06080F;

    private static final float TITLE_SCALE = 3.0F;
    private static final float GLOW_SCALE = 3.8F;

    public CustomMainMenuScreen() {
        super(Text.literal("SuperZ"));
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, BACKGROUND_COLOR);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderTitle(context, delta);
        this.renderSubtitle(context);
        this.renderVersion(context);
        super.render(context, mouseX, mouseY, delta);
    }

    private void renderTitle(DrawContext context, float delta) {
        MinecraftClient client = this.client;
        TextRenderer textRenderer = client.textRenderer;
        float scale = TITLE_SCALE;
        float x = (this.width - textRenderer.getWidth(TITLE) * scale) / 2.0F;
        float y = this.height / 2.0F - textRenderer.fontHeight * scale / 2.0F;

        VertexConsumerProvider provider = client.getBufferBuilders().getEffectVertexConsumers();
        textRenderer.draw(TITLE, x, y, TITLE_COLOR, true, new Matrix4f().scale(scale, scale, scale), provider, TextRenderer.TextLayerType.NORMAL, 0, 0);
        textRenderer.draw(TITLE, x, y, TITLE_GLOW_COLOR, false, new Matrix4f().scale(GLOW_SCALE, GLOW_SCALE, GLOW_SCALE), provider, TextRenderer.TextLayerType.NORMAL, 0, 0);
    }

    private void renderSubtitle(DrawContext context) {
        MinecraftClient client = this.client;
        float fontHeight = client.textRenderer.fontHeight;
        float titleY = this.height / 2.0F - fontHeight * TITLE_SCALE / 2.0F;
        float y = titleY + fontHeight * TITLE_SCALE * 0.9F + 12.0F;
        context.drawCenteredTextWithShadow(client.textRenderer, SUBTITLE, (int) ((this.width - client.textRenderer.getWidth(SUBTITLE)) / 2.0F), (int) y, SUBTITLE_COLOR);
    }

    private void renderVersion(DrawContext context) {
        MinecraftClient client = this.client;
        float fontHeight = client.textRenderer.fontHeight;
        float titleY = this.height / 2.0F - fontHeight * TITLE_SCALE / 2.0F;
        float y = titleY + fontHeight * TITLE_SCALE * 0.9F + 12.0F + fontHeight * 0.9F + 6.0F;
        context.drawTextWithShadow(client.textRenderer, VERSION, (int) ((this.width - client.textRenderer.getWidth(VERSION)) / 2.0F), (int) y, VERSION_COLOR);
    }

    @Override
    protected void init() {
        super.init();
        MinecraftClient client = this.client;
        int buttonW = 100;
        int buttonH = 20;
        int gap = 26;
        int startY = this.height / 2 + 80;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Multiplayer"), button -> {
            client.setScreen(new net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen(this));
        }).dimensions(this.width / 2 - buttonW / 2, startY, buttonW, buttonH).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Options"), button -> {
            client.setScreen(new net.minecraft.client.gui.screen.option.OptionsScreen(this, client.options));
        }).dimensions(this.width / 2 - buttonW / 2, startY + gap, buttonW, buttonH).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Quit"), button -> {
            client.disconnect(Text.literal("Quitting"));
        }).dimensions(this.width / 2 - buttonW / 2, startY + gap * 2, buttonW, buttonH).build());
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void tick() {
        if (this.client.world != null) {
            this.client.setScreen(null);
        }
    }
}
