package gg.mxr.alienvpn.ui;

import gg.mxr.alienvpn.net.ServerDirectory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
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
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);
        int center = this.width / 2;

        graphics.fill(center - 174, this.height / 2 - 112, center + 174, this.height / 2 + 142, 0xD9152347);
        graphics.fill(center - 174, this.height / 2 - 112, center + 174, this.height / 2 - 109, 0xFF35C9FF);
        graphics.drawCenteredString(this.font, Component.literal("ALIENVPN"), center, this.height / 2 - 92, 0xFFFFFFFF);
        graphics.drawCenteredString(this.font, Component.literal("GERMANY • RANDOM SERVER"), center, this.height / 2 - 68, 0xFF8ADFFF);
        graphics.drawCenteredString(this.font, Component.literal(selected), center, this.height / 2 - 34, 0xFFFFFFFF);
        graphics.drawCenteredString(this.font, Component.literal(status), center, this.height / 2 - 12, 0xFFD8E8FF);
        if (loading) {
            graphics.drawCenteredString(this.font, Component.literal("Please wait..."), center, this.height / 2 + 4, 0xFF8ADFFF);
        }
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
