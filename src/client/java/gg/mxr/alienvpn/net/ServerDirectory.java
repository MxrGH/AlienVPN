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
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class ServerDirectory {
    private static final List<String> DIRECTORY_URLS = List.of(
            "https://vakjhlbxpwecuogunxmq.supabase.co/functions/v1/alienvpn-api",
            "https://vwkyyvuixdjrzzxxzdvj.supabase.co/functions/v1/alienvpn-api"
    );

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
                .map(ServerDirectory::fetchOne)
                .toList();

        return CompletableFuture.allOf(requests.toArray(CompletableFuture[]::new))
                .thenApply(ignored -> {
                    List<Server> combined = new ArrayList<>();
                    for (CompletableFuture<List<Server>> request : requests) {
                        try {
                            combined.addAll(request.join());
                        } catch (RuntimeException ignoredFailure) {
                            // One directory being unavailable must not hide the other.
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
                        if (!element.isJsonObject()) continue;
                        JsonObject item = element.getAsJsonObject();
                        servers.add(new Server(
                                string(item, "id"),
                                string(item, "name"),
                                string(item, "country_code"),
                                string(item, "country_name"),
                                string(item, "city"),
                                string(item, "endpoint_host"),
                                integer(item, "endpoint_port", 51820),
                                string(item, "protocol"),
                                string(item, "public_key"),
                                string(item, "allowed_ips"),
                                url
                        ));
                    }
                    return servers;
                });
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
