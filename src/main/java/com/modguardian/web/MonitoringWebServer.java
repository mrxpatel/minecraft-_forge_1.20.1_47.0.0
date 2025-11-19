package com.modguardian.web;

import com.modguardian.ModGuardian;
import com.modguardian.crash.CrashDetector;
import com.modguardian.tracker.ModTracker;
import com.modguardian.config.ModGuardianConfig;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class MonitoringWebServer {
    private static final int PORT = 5000;
    private HttpServer server;
    private final ModTracker modTracker;
    private final CrashDetector crashDetector;
    private final ModGuardianConfig config;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public MonitoringWebServer(ModTracker modTracker, CrashDetector crashDetector, ModGuardianConfig config) {
        this.modTracker = modTracker;
        this.crashDetector = crashDetector;
        this.config = config;
    }

    public void start() {
        try {
            server = HttpServer.create(new InetSocketAddress("0.0.0.0", PORT), 0);

            server.createContext("/", this::handleRoot);
            server.createContext("/api/status", this::handleStatus);
            server.createContext("/api/mods", this::handleMods);
            server.createContext("/api/crashes", this::handleCrashes);
            server.createContext("/api/history", this::handleHistory);
            server.createContext("/api/config", this::handleConfig); // Added endpoint for config

            server.setExecutor(null);
            server.start();

            ModGuardian.getLogger().info("ModGuardian Web Monitor started on port {}", PORT);
            ModGuardian.getLogger().info("Access the monitor at: http://0.0.0.0:{}", PORT);
        } catch (IOException e) {
            ModGuardian.getLogger().error("Failed to start web server", e);
        }
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
            ModGuardian.getLogger().info("Web monitor stopped");
        }
    }

    private void handleRoot(HttpExchange exchange) throws IOException {
        String html = generateDashboardHTML();
        sendResponse(exchange, 200, html, "text/html");
    }

    private void handleStatus(HttpExchange exchange) throws IOException {
        Map<String, Object> status = new HashMap<>();
        status.put("totalMods", modTracker.getCurrentMods().size());
        status.put("newMods", modTracker.getNewMods().size());
        status.put("hasCrashed", crashDetector.hasCrashed());
        status.put("crashCount", crashDetector.getCrashHistory().size());

        sendJsonResponse(exchange, 200, status);
    }

    private void handleMods(HttpExchange exchange) throws IOException {
        Map<String, Object> response = new HashMap<>();
        response.put("current", modTracker.getCurrentMods());
        response.put("new", modTracker.getNewMods());
        response.put("lastSuccessful", modTracker.getLastSuccessfulMods());

        sendJsonResponse(exchange, 200, response);
    }

    private void handleCrashes(HttpExchange exchange) throws IOException {
        sendJsonResponse(exchange, 200, crashDetector.getCrashHistory());
    }

    private void handleHistory(HttpExchange exchange) throws IOException {
        sendJsonResponse(exchange, 200, modTracker.getHistory());
    }

    // New handler for configuration
    private void handleConfig(HttpExchange exchange) throws IOException {
        sendJsonResponse(exchange, 200, config);
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String response, String contentType) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void sendJsonResponse(HttpExchange exchange, int statusCode, Object data) throws IOException {
        String json = gson.toJson(data);
        sendResponse(exchange, statusCode, json, "application/json");
    }

    private String generateDashboardHTML() {
        return "<!DOCTYPE html>\n" +
            "<html lang='en'>\n" +
            "<head>\n" +
            "    <meta charset='UTF-8'>\n" +
            "    <meta name='viewport' content='width=device-width, initial-scale=1.0'>\n" +
            "    <title>ModGuardian Monitor</title>\n" +
            "    <style>\n" +
            "        * { margin: 0; padding: 0; box-sizing: border-box; }\n" +
            "        body {\n" +
            "            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;\n" +
            "            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);\n" +
            "            min-height: 100vh;\n" +
            "            padding: 20px;\n" +
            "        }\n" +
            "        .container {\n" +
            "            max-width: 1200px;\n" +
            "            margin: 0 auto;\n" +
            "        }\n" +
            "        .header {\n" +
            "            background: white;\n" +
            "            padding: 30px;\n" +
            "            border-radius: 15px;\n" +
            "            box-shadow: 0 10px 30px rgba(0,0,0,0.2);\n" +
            "            margin-bottom: 20px;\n" +
            "        }\n" +
            "        h1 {\n" +
            "            color: #333;\n" +
            "            font-size: 2.5em;\n" +
            "            margin-bottom: 10px;\n" +
            "        }\n" +
            "        .stats {\n" +
            "            display: grid;\n" +
            "            grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));\n" +
            "            gap: 20px;\n" +
            "            margin-bottom: 20px;\n" +
            "        }\n" +
            "        .stat-card {\n" +
            "            background: white;\n" +
            "            padding: 25px;\n" +
            "            border-radius: 15px;\n" +
            "            box-shadow: 0 5px 15px rgba(0,0,0,0.1);\n" +
            "            transition: transform 0.3s;\n" +
            "        }\n" +
            "        .stat-card:hover {\n" +
            "            transform: translateY(-5px);\n" +
            "        }\n" +
            "        .stat-value {\n" +
            "            font-size: 3em;\n" +
            "            font-weight: bold;\n" +
            "            color: #667eea;\n" +
            "        }\n" +
            "        .stat-label {\n" +
            "            color: #666;\n" +
            "            font-size: 1.1em;\n" +
            "            margin-top: 10px;\n" +
            "        }\n" +
            "        .section {\n" +
            "            background: white;\n" +
            "            padding: 25px;\n" +
            "            border-radius: 15px;\n" +
            "            box-shadow: 0 5px 15px rgba(0,0,0,0.1);\n" +
            "            margin-bottom: 20px;\n" +
            "        }\n" +
            "        h2 {\n" +
            "            color: #333;\n" +
            "            margin-bottom: 15px;\n" +
            "            border-bottom: 2px solid #667eea;\n" +
            "            padding-bottom: 10px;\n" +
            "        }\n" +
            "        .mod-list, .crash-list {\n" +
            "            max-height: 400px;\n" +
            "            overflow-y: auto;\n" +
            "        }\n" +
            "        .mod-item, .crash-item {\n" +
            "            padding: 15px;\n" +
            "            margin: 10px 0;\n" +
            "            background: #f8f9fa;\n" +
            "            border-radius: 8px;\n" +
            "            border-left: 4px solid #667eea;\n" +
            "        }\n" +
            "        .mod-item.new {\n" +
            "            border-left-color: #ffa500;\n" +
            "            background: #fff3e0;\n" +
            "        }\n" +
            "        .crash-item {\n" +
            "            border-left-color: #dc3545;\n" +
            "        }\n" +
            "        .badge {\n" +
            "            display: inline-block;\n" +
            "            padding: 5px 10px;\n" +
            "            border-radius: 12px;\n" +
            "            font-size: 0.8em;\n" +
            "            font-weight: bold;\n" +
            "            margin-left: 10px;\n" +
            "        }\n" +
            "        .badge.success { background: #28a745; color: white; }\n" +
            "        .badge.danger { background: #dc3545; color: white; }\n" +
            "        .badge.warning { background: #ffc107; color: #333; }\n" +
            "        .status-indicator {\n" +
            "            display: inline-block;\n" +
            "            width: 12px;\n" +
            "            height: 12px;\n" +
            "            border-radius: 50%;\n" +
            "            margin-right: 8px;\n" +
            "        }\n" +
            "        .status-ok { background: #28a745; }\n" +
            "        .status-error { background: #dc3545; }\n" +
            "        .loading {\n" +
            "            text-align: center;\n" +
            "            padding: 20px;\n" +
            "            color: #666;\n" +
            "        }\n" +
            "    </style>\n" +
            "</head>\n" +
            "<body>\n" +
            "    <div class='container'>\n" +
            "        <div class='header'>\n" +
            "            <h1>🛡️ ModGuardian Monitor</h1>\n" +
            "            <p>Real-time monitoring for your Minecraft server mods</p>\n" +
            "        </div>\n" +
            "\n" +
            "        <div class='stats'>\n" +
            "            <div class='stat-card'>\n" +
            "                <div class='stat-value' id='totalMods'>-</div>\n" +
            "                <div class='stat-label'>Total Mods</div>\n" +
            "            </div>\n" +
            "            <div class='stat-card'>\n" +
            "                <div class='stat-value' id='newMods'>-</div>\n" +
            "                <div class='stat-label'>New Mods</div>\n" +
            "            </div>\n" +
            "            <div class='stat-card'>\n" +
            "                <div class='stat-value' id='crashCount'>-</div>\n" +
            "                <div class='stat-label'>Crash Reports</div>\n" +
            "            </div>\n" +
            "        </div>\n" +
            "\n" +
            "        <div class='section'>\n" +
            "            <h2><span class='status-indicator' id='statusIndicator'></span>System Status</h2>\n" +
            "            <div id='systemStatus' class='loading'>Loading...</div>\n" +
            "        </div>\n" +
            "\n" +
            "        <div class='section'>\n" +
            "            <h2>📦 Loaded Mods</h2>\n" +
            "            <div id='modList' class='mod-list loading'>Loading...</div>\n" +
            "        </div>\n" +
            "\n" +
            "        <div class='section'>\n" +
            "            <h2>⚠️ Recent Crashes</h2>\n" +
            "            <div id='crashList' class='crash-list loading'>Loading...</div>\n" +
            "        </div>\n" +
            "\n" +
            "        <div class='section'>\n" +
            "            <h2>⚙️ Configuration</h2>\n" +
            "            <div id='configInfo' class='loading'>Loading...</div>\n" +
            "        </div>\n" +
            "    </div>\n" +
            "\n" +
            "    <script>\n" +
            "        async function fetchData() {\n" +
            "            try {\n" +
            "                const [status, mods, crashes, config] = await Promise.all([\n" +
            "                    fetch('/api/status').then(r => r.json()),\n" +
            "                    fetch('/api/mods').then(r => r.json()),\n" +
            "                    fetch('/api/crashes').then(r => r.json()),\n" +
            "                    fetch('/api/config').then(r => r.json()) // Fetch config data\n" +
            "                ]);\n" +
            "\n" +
            "                updateStats(status);\n" +
            "                updateSystemStatus(status);\n" +
            "                updateModList(mods);\n" +
            "                updateCrashList(crashes);\n" +
            "                updateConfig(config); // Update config display\n" +
            "            } catch (error) {\n" +
            "                console.error('Error fetching data:', error);\n" +
            "            }\n" +
            "        }\n" +
            "\n" +
            "        function updateStats(status) {\n" +
            "            document.getElementById('totalMods').textContent = status.totalMods || 0;\n" +
            "            document.getElementById('newMods').textContent = status.newMods || 0;\n" +
            "            document.getElementById('crashCount').textContent = status.crashCount || 0;\n" +
            "        }\n" +
            "\n" +
            "        function updateSystemStatus(status) {\n" +
            "            const statusDiv = document.getElementById('systemStatus');\n" +
            "            const indicator = document.getElementById('statusIndicator');\n" +
            "            \n" +
            "            if (status.hasCrashed) {\n" +
            "                statusDiv.innerHTML = '<strong>Server Status:</strong> <span class=\"badge danger\">CRASHED</span>';\n" +
            "                indicator.className = 'status-indicator status-error';\n" +
            "            } else {\n" +
            "                statusDiv.innerHTML = '<strong>Server Status:</strong> <span class=\"badge success\">RUNNING</span>';\n" +
            "                indicator.className = 'status-indicator status-ok';\n" +
            "            }\n" +
            "        }\n" +
            "\n" +
            "        function updateModList(mods) {\n" +
            "            const modListDiv = document.getElementById('modList');\n" +
            "            const currentMods = mods.current || [];\n" +
            "            const newMods = new Set((mods.new || []).map(m => m.modId));\n" +
            "\n" +
            "            if (currentMods.length === 0) {\n" +
            "                modListDiv.innerHTML = '<p>No mods loaded</p>';\n" +
            "                return;\n" +
            "            }\n" +
            "\n" +
            "            modListDiv.innerHTML = currentMods.map(mod => `\n" +
            "                <div class='mod-item ${newMods.has(mod.modId) ? 'new' : ''}'>\n" +
            "                    <strong>${mod.displayName}</strong> \n" +
            "                    ${newMods.has(mod.modId) ? '<span class=\"badge warning\">NEW</span>' : ''}\n" +
            "                    <br>\n" +
            "                    <small>ID: ${mod.modId} | Version: ${mod.version}</small>\n" +
            "                </div>\n" +
            "            `).join('');\n" +
            "        }\n" +
            "\n" +
            "        function updateCrashList(crashes) {\n" +
            "            const crashListDiv = document.getElementById('crashList');\n" +
            "\n" +
            "            if (!crashes || crashes.length === 0) {\n" +
            "                crashListDiv.innerHTML = '<p>No crashes recorded ✅</p>';\n" +
            "                return;\n" +
            "            }\n" +
            "\n" +
            "            crashListDiv.innerHTML = crashes.slice(0, 10).map(crash => `\n" +
            "                <div class='crash-item'>\n" +
            "                    <strong>${crash.analysis.errorType}</strong>\n" +
            "                    <br>\n" +
            "                    <small>${crash.timestamp}</small>\n" +
            "                    <br>\n" +
            "                    <em>${crash.analysis.errorMessage}</em>\n" +
            "                    ${crash.analysis.suspectedMods && crash.analysis.suspectedMods.length > 0 ? \n" +
            "                        '<br><strong>Suspected mods:</strong> ' + crash.analysis.suspectedMods.join(', ') : ''}\n" +
            "                </div>\n" +
            "            `).join('');\n" +
            "        }\n" +
            "\n" +
            "        // Function to update the config display\n" +
            "        function updateConfig(config) {\n" +
            "            const configDiv = document.getElementById('configInfo');\n" +
            "\n" +
            "            configDiv.innerHTML = `\n" +
            "                <div style=\"display: grid; grid-template-columns: repeat(auto-fit, minmax(250px, 1fr)); gap: 15px;\">\n" +
            "                    <div><strong>Track New Mods:</strong> ${config.trackNewMods ? '✅ Enabled' : '❌ Disabled'}</div>\n" +
            "                    <div><strong>Auto-disable Problematic Mods:</strong> ${config.autoDisableProblematicMods ? '✅ Enabled' : '❌ Disabled'}</div>\n" +
            "                    <div><strong>Crash Threshold:</strong> ${config.crashThreshold} crashes</div>\n" +
            "                    <div><strong>Performance Tracking:</strong> ${config.trackPerformance ? '✅ Enabled' : '❌ Disabled'}</div>\n" +
            "                    <div><strong>Web Server Port:</strong> ${config.webServerPort}</div>\n" +
            "                </div>\n" +
            "            `;\n" +
            "        }\n" +
            "\n" +
            "        // Initial load\n" +
            "        fetchData();\n" +
            "\n" +
            "        // Auto-refresh every 5 seconds\n" +
            "        setInterval(fetchData, 5000);\n" +
            "    </script>\n" +
            "</body>\n" +
            "</html>";
    }
}