package gg.mxr.alienvpn.ui;

import gg.mxr.alienvpn.AlienVpnConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Interactive Minecraft button with AlienVPN's rounded glass appearance. */
public final class RoundedButton extends Button.Plain {
    public RoundedButton(int x, int y, int width, int height, Component message, Button.OnPress onPress) {
        super(x, y, width, height, message, onPress, Button.DEFAULT_NARRATION);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        boolean enabled = this.active;
        boolean hovered = enabled && this.isHoveredOrFocused();
        int accent = AlienVpnConfig.accentColor();
        int radius = Math.min(AlienVpnConfig.buttonRadius(), this.height / 2);

        int glow = enabled ? (hovered ? 0x6635C9FF : 0x3335C9FF) : 0x18000000;
        rounded(graphics, this.getX() - 1, this.getY() - 1, this.getX() + this.width + 1,
                this.getY() + this.height + 1, radius + 1, glow);

        int fill = AlienVpnConfig.isLightMode()
                ? (hovered ? 0xF5DCEBFA : 0xEED0DEEF)
                : (hovered ? 0xE83A5685 : 0xC92A426B);
        if (!enabled) fill = AlienVpnConfig.isLightMode() ? 0x887E8998 : 0x88303B50;
        rounded(graphics, this.getX(), this.getY(), this.getX() + this.width,
                this.getY() + this.height, radius, fill);

        int edge = enabled ? (hovered ? 0xFFB5F0FF : accent) : 0x665C6878;
        outline(graphics, this.getX(), this.getY(), this.width, this.height, radius, edge, fill);

        int textColor = enabled
                ? (AlienVpnConfig.isLightMode() ? 0xFF182A43 : 0xFFF3F8FF)
                : 0xFF9AA5B5;
        graphics.centeredText(Minecraft.getInstance().font, this.getMessage(),
                this.getX() + this.width / 2, this.getY() + (this.height - 9) / 2, textColor);
    }

    private static void rounded(GuiGraphicsExtractor g, int left, int top, int right, int bottom,
                                int radius, int color) {
        int r = Math.max(0, Math.min(radius, Math.min((right - left) / 2, (bottom - top) / 2)));
        for (int y = -r; y <= r; y++) {
            int inset = r == 0 ? 0 : r - (int) Math.floor(Math.sqrt((double) r * r - (double) y * y));
            g.fill(left + inset, top + r + y, right - inset, top + r + y + 1, color);
        }
        if (bottom - top > r * 2) g.fill(left, top + r, right, bottom - r, color);
    }

    private static void outline(GuiGraphicsExtractor g, int left, int top, int width, int height,
                                int radius, int color, int innerColor) {
        rounded(g, left, top, left + width, top + height, radius, color);
        rounded(g, left + 1, top + 1, left + width - 1, top + height - 1,
                Math.max(0, radius - 1), innerColor);
    }
}
