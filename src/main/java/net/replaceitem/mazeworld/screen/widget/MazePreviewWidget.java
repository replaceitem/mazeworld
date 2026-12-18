package net.replaceitem.mazeworld.screen.widget;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.MapColor;
import net.replaceitem.mazeworld.config.MazeGeneratorConfig;
import net.replaceitem.mazeworld.MazeWorld;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public class MazePreviewWidget extends AbstractWidget implements AutoCloseable {
    public static final int DEFAULT_WALL_COLOR = 0xFF000000;

    private final NativeImage image;
    @Nullable private TextureResources texture;
    private final TextureManager textureManager;
    private final Identifier textureLocation;
    @Nullable
    private MazeGeneratorConfig config = null;
    private double vx, vy;
    private boolean needsRender = true;

    public MazePreviewWidget(int x, int y, int w, int h, TextureManager textureManager) {
        super(x, y, w, h, Component.empty());
        this.textureManager = textureManager;
        this.textureLocation = MazeWorld.id("maze-preview/" + UUID.randomUUID());
        this.image = new NativeImage(w, h, true);
    }

    public void updateConfig(@Nullable MazeGeneratorConfig config) {
        this.config = config;
    }
    
    public void preRender() {
        if(config == null) return;
        var blockChecker = config.mazeType().createGenerator().getBlockChecker(0);
        int wallColor = BuiltInRegistries.BLOCK.get(config.wallBlock())
                .map(Holder.Reference::value)
                .map(block -> block.defaultMapColor().calculateARGBColor(MapColor.Brightness.NORMAL))
                .orElse(DEFAULT_WALL_COLOR);
        int backgroundColor = Blocks.GRASS_BLOCK.defaultMapColor().calculateARGBColor(MapColor.Brightness.HIGH);
        int offsetX = (int) vx - getWidth()/2;
        int offsetY = (int) vy - getHeight()/2;
        for(int pixelX = 0; pixelX < getWidth(); pixelX++) {
            for(int pixelY = 0; pixelY < getHeight(); pixelY++) {
                int blockX = pixelX+offsetX;
                int blockZ = pixelY+offsetY;
                image.setPixel(pixelX, pixelY, blockChecker.isBlockAt(blockX, 0, blockZ) ? wallColor : backgroundColor);
            }
        }
        this.upload();
    }

    private void upload() {
        if(this.texture != null) this.texture.close();
        this.texture = TextureResources.from2dImage(() -> "Mazeworld preview " + this.textureLocation, this.image);
        this.textureManager.registerProvider(this.textureLocation, new ExternalTextureProvider(this.texture));
    }

    @Override
    public void close() {
        this.image.close();
        this.textureManager.release(this.textureLocation);
        if(this.texture != null) {
            this.texture.close();
            this.texture = null;
        }
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        if(this.needsRender) {
            preRender();
            this.needsRender = false;
        }
        graphics.blit(GuiPipeline.TEXTURED, this.textureLocation, getX(), getY(), 0.0F, 0.0F, getWidth(), getHeight(), getWidth(), getHeight());
    }
    
    @Override
    protected void onDrag(MouseButtonEvent click, double offsetX, double offsetY) {
        if(config == null) return;
        this.vx -= offsetX;
        this.vy -= offsetY;
        this.needsRender = true;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput builder) {
        builder.add(NarratedElementType.TITLE, "Maze preview panel");
    }
}
