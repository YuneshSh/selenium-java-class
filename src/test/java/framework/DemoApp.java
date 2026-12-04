package framework;

import demo.DemoServer;

import java.io.IOException;

/** Starts the demo app once per test run (unless baseUrl points at one that is already running). */
public final class DemoApp {

    private static DemoServer server;
    private static String baseUrl;

    private DemoApp() {
    }

    public static synchronized String baseUrl() {
        if (baseUrl != null) return baseUrl;
        String configured = Config.get("baseUrl");
        if (!configured.isBlank()) {
            baseUrl = configured.replaceAll("/$", "");
            return baseUrl;
        }
        try {
            server = new DemoServer();
            server.start(0); // port 0 = any free port, so runs never clash
        } catch (IOException e) {
            throw new IllegalStateException("Could not start the demo app", e);
        }
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
        baseUrl = "http://" + Config.get("appHost") + ":" + server.port();
        return baseUrl;
    }

    /** Full URL of a demo page, e.g. url("login.html"). */
    public static String url(String path) {
        return baseUrl() + "/" + path.replaceAll("^/", "");
    }
}
