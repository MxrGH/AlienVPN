package gg.mxr.alienvpn.net;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public final class ServerDirectory {
    private static final List<String> DIRECTORY_URLS = List.of(
            "https://vakjhlbxpwecuogunxmq.supabase.co/functions/v1/alienvpn-api",
            "https://vwkyyvuixdjrzzxxzdvj.supabase.co/functions/v1/alienvpn-api"
    );
    private static final int MAX_SERVERS_PER_DIRECTORY = 64;

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private ServerDirectory() {}

    public record Server(
            String id,
            String name,
            String countryCode,
            String countryName,
            String city,
            String host,
            int port,
            String protocol,
            String publicKey,
            String allowedIps,
            String directory
    ) {}

    public static CompletableFuture<List<Server>> fetchAll() {
        List<CompletableFuture<List<Server>>> requests = DIRECTORY_URLS.stream()
                .map(url -> fetchOne(url).exceptionally(error -> List.of()))
                .toList();

        return CompletableFuture.allOf(requests.toArray(CompletableFuture[]::new))
                .thenApply(ignored -> {
                    List<Server> combined = new ArrayList<>();
                    Set<String> seenEndpoints = new HashSet<>();
                    for (CompletableFuture<List<Server>> request : requests) {
                        for (Server server : request.join()) {
                            String identity = server.host().toLowerCase(Locale.ROOT)
                                    + ":" + server.port() + ":" + server.publicKey();
                            if (seenEndpoints.add(identity)) combined.add(server);
                        }
                    }
                    return List.copyOf(combined);
                });
    }

    private static CompletableFuture<List<Server>> fetchOne(String url) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .GET()
                .build();

        return HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() != 200) {
                        throw new IllegalStateException("Directory returned HTTP " + response.statusCode());
                    }

                    JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
                    List<Server> servers = new ArrayList<>();
                    if (!root.has("servers") || !root.get("servers").isJsonArray()) {
                        return servers;
                    }

                    for (JsonElement element : root.getAsJsonArray("servers")) {
                        if (servers.size() >= MAX_SERVERS_PER_DIRECTORY) break;
                        if (!element.isJsonObject()) continue;

                        JsonObject item = element.getAsJsonObject();
                        Server server = new Server(
                                string(item, "id"),
                                string(item, "name"),
                                string(item, "country_code"),
                                string(item, "country_name"),
                                string(item, "city"),
                                string(item, "endpoint_host"),
                                integer(item, "endpoint_port", -1),
                                string(item, "protocol"),
                                string(item, "public_key"),
                                string(item, "allowed_ips"),
                                url
                        );
                        if (isValidGermanWireGuardEndpoint(server)) servers.add(server);
                    }
                    return servers;
                });
    }

    private static boolean isValidGermanWireGuardEndpoint(Server server) {
        if (server.id().isBlank() || server.name().isBlank()) return false;
        if (!"DE".equalsIgnoreCase(server.countryCode())) return false;
        if (!"wireguard".equalsIgnoreCase(server.protocol())) return false;
        if (server.port() < 1 || server.port() > 65535) return false;

        // Accept DNS names and IPv4 literals. Reject whitespace, URL syntax and shell metacharacters.
        String host = server.host();
        if (host.isBlank() || host.length() > 253
                || !host.matches("[A-Za-z0-9.-]+")
                || host.startsWith(".") || host.endsWith(".")
                || host.contains("..")) return false;

        // A WireGuard public key must decode to exactly 32 bytes.
        try {
            if (Base64.getDecoder().decode(server.publicKey()).length != 32) return false;
        } catch (IllegalArgumentException invalidKey) {
            return false;
        }

        // This field is later used in a tunnel configuration; keep it to CIDR-list characters only.
        return !server.allowedIps().isBlank()
                && server.allowedIps().length() <= 256
                && server.allowedIps().matches("[0-9A-Fa-f:./,\\s]+");
    }

    private static String string(JsonObject object, String key) {
        return object.has(key) && !object.get(key).isJsonNull()
                ? object.get(key).getAsString() : "";
    }

    private static int integer(JsonObject object, String key, int fallback) {
        try {
            return object.has(key) ? object.get(key).getAsInt() : fallback;
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }
}
