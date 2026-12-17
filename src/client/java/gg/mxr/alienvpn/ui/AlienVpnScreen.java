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
        addRenderableWidget(Button.builder(Component.literal("Accent"), button -> {
            AlienVpnConfig.cycleAccent();
            button.setMessage(Component.literal("Accent: " + (AlienVpnConfig.accentIndex() + 1)));
        }).bounds(settingsLeft, this.height / 2 + 134, settingWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Theme"), button -> {
            AlienVpnConfig.toggleLightMode();
            button.setMessage(Component.literal(AlienVpnConfig.isLightMode() ? "Theme: Light" : "Theme: Dark"));
        }).bounds(settingsLeft + settingWidth + settingGap, this.height / 2 + 134, settingWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Corners"), button -> {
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
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        int center = this.width / 2;

        graphics.fill(center - 174, this.height / 2 - 112, center + 174, this.height / 2 + 164, AlienVpnConfig.isLightMode() ? 0xDDEAF6FF : 0xD9152347);
        graphics.fill(center - 174, this.height / 2 - 112, center + 174, this.height / 2 - 109, AlienVpnConfig.accentColor());
        graphics.centeredText(this.font, "ALIENVPN", center, this.height / 2 - 92, AlienVpnConfig.isLightMode() ? 0xFF17243A : 0xFFFFFFFF);
        graphics.centeredText(this.font, "GERMANY • RANDOM SERVER", center, this.height / 2 - 68, AlienVpnConfig.accentColor());
        graphics.centeredText(this.font, selected, center, this.height / 2 - 34, AlienVpnConfig.isLightMode() ? 0xFF17243A : 0xFFFFFFFF);
        graphics.centeredText(this.font, status, center, this.height / 2 - 12, AlienVpnConfig.isLightMode() ? 0xFF34445C : 0xFFD8E8FF);
        if (loading) {
            graphics.centeredText(this.font, "Please wait...", center, this.height / 2 + 4, 0xFF8ADFFF);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
