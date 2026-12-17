package gg.mxr.alienvpn.ui;

import gg.mxr.alienvpn.AlienVpnConfig;
import gg.mxr.alienvpn.net.ServerDirectory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class AlienVpnScreen extends Screen {
    private List<ServerDirectory.Server> servers = List.of();
    private String status = "Loading Germany server directories...";
    private String selected = "No server selected";
    private boolean loading = true;

    public AlienVpnScreen() {
        super(Component.literal("AlienVPN"));
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int buttonWidth = Math.min(260, this.width - 40);
        int left = center - buttonWidth / 2;

        addRenderableWidget(Button.builder(Component.literal("Refresh servers"), button -> refresh())
                .bounds(left, this.height / 2 + 24, buttonWidth, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Choose random Germany server"), button -> chooseRandom())
                .bounds(left, this.height / 2 + 50, buttonWidth, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Connect"), button -> connect())
                .bounds(left, this.height / 2 + 76, buttonWidth, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(left, this.height / 2 + 108, buttonWidth, 20).build());

        int settingWidth = 108;
        int settingGap = 8;
        int settingsLeft = center - (settingWidth * 3 + settingGap * 2) / 2;
        addRenderableWidget(Button.builder(Component.literal("Accent: " + (AlienVpnConfig.accentIndex() + 1)), button -> {
            AlienVpnConfig.cycleAccent();
            button.setMessage(Component.literal("Accent: " + (AlienVpnConfig.accentIndex() + 1)));
        }).bounds(settingsLeft, this.height / 2 + 134, settingWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal(AlienVpnConfig.isLightMode() ? "Theme: Light" : "Theme: Dark"), button -> {
            AlienVpnConfig.toggleLightMode();
            button.setMessage(Component.literal(AlienVpnConfig.isLightMode() ? "Theme: Light" : "Theme: Dark"));
        }).bounds(settingsLeft + settingWidth + settingGap, this.height / 2 + 134, settingWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Radius: " + AlienVpnConfig.cornerRadius()), button -> {
            AlienVpnConfig.cycleCornerRadius();
            button.setMessage(Component.literal("Radius: " + AlienVpnConfig.cornerRadius()));
        }).bounds(settingsLeft + (settingWidth + settingGap) * 2, this.height / 2 + 134, settingWidth, 20).build());

        refresh();
    }

    private void refresh() {
        loading = true;
        status = "Checking both Germany directories...";
        ServerDirectory.fetchAll().whenComplete((result, error) ->
                Minecraft.getInstance().execute(() -> {
                    loading = false;
                    if (error != null) {
                        servers = List.of();
                        status = "Could not reach the server directories.";
                    } else {
                        servers = result;
                        status = servers.size() + " online server(s) found across both directories.";
                        if (servers.isEmpty()) {
                            status = "No online WireGuard endpoints are registered yet.";
                        }
                    }
                }));
    }

    private void chooseRandom() {
        if (servers.isEmpty()) {
            status = "No online servers available. Refresh after a server is registered.";
            selected = "No server selected";
            return;
        }
        ServerDirectory.Server server = servers.get(ThreadLocalRandom.current().nextInt(servers.size()));
        selected = server.name() + (server.city().isBlank() ? "" : " - " + server.city());
        status = "Random server selected. VPN tunnel setup is not configured yet.";
    }

    private void connect() {
        if (servers.isEmpty()) {
            status = "Cannot connect: no real online VPN endpoint is registered.";
            return;
        }
        status = "Endpoint directory works; secure client provisioning and WireGuard tunnel service are still required.";
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int center = this.width / 2;

        int panelTop = this.height / 2 - 112;
        int panelBottom = this.height / 2 + 164;
        int radius = AlienVpnConfig.cornerRadius();
        drawRoundedRect(graphics, center - 176, panelTop - 2, center + 176, panelBottom + 2,
                radius + 2, 0x5535C9FF);
        drawRoundedRect(graphics, center - 174, panelTop, center + 174, panelBottom,
                radius, AlienVpnConfig.isLightMode() ? 0xDDEAF6FF : 0xD9152347);
        drawRoundedRect(graphics, center - 56, panelTop + 12, center + 56, panelTop + 15,
                2, AlienVpnConfig.accentColor());
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, "ALIENVPN", center, this.height / 2 - 92, AlienVpnConfig.isLightMode() ? 0xFF17243A : 0xFFFFFFFF);
        graphics.centeredText(this.font, "GERMANY • RANDOM SERVER", center, this.height / 2 - 68, AlienVpnConfig.accentColor());
        graphics.centeredText(this.font, selected, center, this.height / 2 - 34, AlienVpnConfig.isLightMode() ? 0xFF17243A : 0xFFFFFFFF);
        graphics.centeredText(this.font, status, center, this.height / 2 - 12, AlienVpnConfig.isLightMode() ? 0xFF34445C : 0xFFD8E8FF);
        if (loading) {
            graphics.centeredText(this.font, "Please wait...", center, this.height / 2 + 4, 0xFF8ADFFF);
        }
    }

    private static void drawRoundedRect(GuiGraphicsExtractor graphics, int left, int top,
                                         int right, int bottom, int radius, int color) {
        int safeRadius = Math.max(0, Math.min(radius, Math.min((right - left) / 2, (bottom - top) / 2)));
        for (int y = -safeRadius; y <= safeRadius; y++) {
            int inset = safeRadius == 0 ? 0
                    : safeRadius - (int) Math.floor(Math.sqrt((double) safeRadius * safeRadius - (double) y * y));
            graphics.fill(left + inset, top + safeRadius + y,
                    right - inset, top + safeRadius + y + 1, color);
        }
        if (bottom - top > safeRadius * 2) {
            graphics.fill(left, top + safeRadius, right, bottom - safeRadius, color);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
