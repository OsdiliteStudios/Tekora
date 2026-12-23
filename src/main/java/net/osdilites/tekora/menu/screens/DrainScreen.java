package net.osdilites.tekora.menu.screens;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.fluids.FluidStack;
import net.osdilites.tekora.Tekora;
import net.osdilites.tekora.data.TekoraComponents;
import net.osdilites.tekora.menu.DrainMenu;
import net.osdilites.tekora.menu.infoboxes.FluidTankRenderer;

import java.util.List;

public class DrainScreen extends AbstractContainerScreen<DrainMenu> {
    private static final Identifier GUI_TEXTURE = Identifier.fromNamespaceAndPath(Tekora.MODID, "textures/gui/container/drain_gui.png");

    private FluidTankRenderer fluidRenderer;

    public DrainScreen(DrainMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        fluidRenderer = new FluidTankRenderer(1000, true, 15, 46);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = 72;
        titleLabelY = 12;

        inventoryLabelX = 10000;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        graphics.blit(RenderPipelines.GUI_TEXTURED, GUI_TEXTURE, x, y, 0, 0, imageWidth, imageHeight, 256, 256);

        fluidRenderer.render(graphics, x + 27, y + 18, menu.blockEntity.getFluid()); // todo, change y depending on fluid level, or making it match with the basin fluid renderer

        renderProcess(graphics, x, y);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int xm, int ym) {
        super.extractLabels(graphics, xm, ym);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        renderFluidTooltipArea(graphics, xm, ym, x, y, menu.blockEntity.getFluid(), 27, 18, fluidRenderer);
        // renderProcess(graphics, x, y);
    }

    private void renderFluidTooltipArea(GuiGraphicsExtractor guiGraphics, int pMouseX, int pMouseY, int x, int y,
                                        FluidStack stack, int offsetX, int offsetY, FluidTankRenderer renderer) {
        if(isMouseOver(pMouseX, pMouseY, x + offsetX, y + offsetY, renderer.getWidth(), renderer.getHeight())) {
            List<Component> tooltip = renderer.getTooltip(stack);
            if (stack.has(TekoraComponents.SOLUTES_LIST)) {
                stack.get(TekoraComponents.SOLUTES_LIST).modifyTooltip(tooltip);
            }
            guiGraphics.setComponentTooltipForNextFrame(this.font, tooltip, pMouseX, pMouseY);

        }
    }

    private void renderProcess(GuiGraphicsExtractor guiGraphics, int x, int y) {
        // todo, should show the rate fluid is getting drained out
    }

    public static boolean isMouseOver(double mouseX, double mouseY, int x, int y) {
        return isMouseOver(mouseX, mouseY, x, y, 16);
    }

    public static boolean isMouseOver(double mouseX, double mouseY, int x, int y, int size) {
        return isMouseOver(mouseX, mouseY, x, y, size, size);
    }

    public static boolean isMouseOver(double mouseX, double mouseY, int x, int y, int sizeX, int sizeY) {
        return (mouseX >= x && mouseX <= x + sizeX) && (mouseY >= y && mouseY <= y + sizeY);
    }
}
