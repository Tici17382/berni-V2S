package cl.bernimod.client;

import cl.bernimod.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class PantallaDerrota extends Screen {
    public PantallaDerrota() {
        super(Component.literal("Derrota"));
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Mirar como espectador"), b -> onClose())
                .bounds(width / 2 - 100, height / 2 + 40, 200, 20).build());
    }

    @Override
    public void renderBackground(GuiGraphics g, int ratonX, int ratonY, float delta) {
        g.fill(0, 0, width, height, 0xF0250008);
    }

    @Override
    public void render(GuiGraphics g, int ratonX, int ratonY, float delta) {
        super.render(g, ratonX, ratonY, delta);
        g.pose().pushPose();
        g.pose().translate(width / 2f, height / 2f - 40, 0);
        g.pose().scale(2f, 2f, 1f);
        g.drawCenteredString(font, "§c§lPERDIMOS A NUESTRA ALIADA", 0, 0, 0xFFFFFF);
        g.pose().popPose();
        g.drawCenteredString(font, Config.NOMBRE_ALIADA + "-chan ya no está con nosotros...", width / 2, height / 2, 0xFFCCDD);
    }
}
