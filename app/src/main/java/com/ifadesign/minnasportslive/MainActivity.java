package com.ifadesign.minnasportslive;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;

public class MainActivity extends Activity {

    private static final int PORT = 8080;

    private WebView webView;
    private volatile String latestStateJson = "{}";
    private volatile boolean serverRunning = false;
    private ServerSocket serverSocket;
    private Thread serverThread;
    private volatile byte[] indexHtmlBytes;

    public class MinnaBridge {
        @JavascriptInterface
        public void setState(String json) {
            if (json != null && json.length() > 0) {
                latestStateJson = json;
            }
        }

        @JavascriptInterface
        public String getWifiAddress() {
            String ip = wifiIpv4();
            if (ip == null) {
                return "";
            }
            return "http://" + ip + ":" + PORT + "/obs/live";
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);

        webView.addJavascriptInterface(new MinnaBridge(), "MinnaBridge");
        webView.setWebViewClient(new WebViewClient());
        startServer();
        webView.loadUrl("file:///android_asset/index.html");
    }

    @Override
    protected void onDestroy() {
        stopServer();
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    /* ---------------- Local WiFi HTTP server (OBS overlay) ---------------- */

    private void startServer() {
        if (serverRunning) {
            return;
        }
        serverRunning = true;
        serverThread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    serverSocket = new ServerSocket(PORT);
                    while (serverRunning) {
                        final Socket socket = serverSocket.accept();
                        Thread t = new Thread(new Runnable() {
                            @Override
                            public void run() {
                                handleConnection(socket);
                            }
                        });
                        t.setDaemon(true);
                        t.start();
                    }
                } catch (IOException e) {
                    // Port busy or server stopped: app still works as scorer.
                } finally {
                    serverRunning = false;
                }
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();
    }

    private void stopServer() {
        serverRunning = false;
        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException ignored) {
        }
        serverSocket = null;
    }

    private void handleConnection(Socket socket) {
        try {
            socket.setSoTimeout(5000);
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            String requestLine = reader.readLine();
            if (requestLine == null) {
                return;
            }
            // Consume headers (body ignored).
            String line;
            while ((line = reader.readLine()) != null && line.length() > 0) {
                // ignore
            }

            String[] parts = requestLine.split(" ");
            String method = parts.length > 0 ? parts[0] : "";
            String path = parts.length > 1 ? parts[1] : "/";
            int q = path.indexOf('?');
            if (q >= 0) {
                path = path.substring(0, q);
            }

            OutputStream out = socket.getOutputStream();
            if (!"GET".equals(method)) {
                writeResponse(out, 405, "Method Not Allowed", "text/plain; charset=utf-8",
                        "Method Not Allowed".getBytes(StandardCharsets.UTF_8));
            } else if ("/state.json".equals(path)) {
                writeResponse(out, 200, "OK", "application/json; charset=utf-8",
                        latestStateJson.getBytes(StandardCharsets.UTF_8));
            } else if ("/".equals(path) || "/obs".equals(path)
                    || "/obs/live".equals(path) || "/index.html".equals(path)) {
                byte[] body = indexHtml();
                if (body == null) {
                    writeResponse(out, 500, "Internal Server Error",
                            "text/plain; charset=utf-8",
                            "index.html not found".getBytes(StandardCharsets.UTF_8));
                } else {
                    writeResponse(out, 200, "OK", "text/html; charset=utf-8", body);
                }
            } else {
                writeResponse(out, 404, "Not Found", "text/plain; charset=utf-8",
                        "Not Found".getBytes(StandardCharsets.UTF_8));
            }
            out.flush();
        } catch (Exception ignored) {
        } finally {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }

    private void writeResponse(OutputStream out, int code, String reason,
                               String contentType, byte[] body) throws IOException {
        String headers = "HTTP/1.1 " + code + " " + reason + "\r\n"
                + "Content-Type: " + contentType + "\r\n"
                + "Content-Length: " + body.length + "\r\n"
                + "Cache-Control: no-cache, no-store, must-revalidate\r\n"
                + "Pragma: no-cache\r\n"
                + "Expires: 0\r\n"
                + "Access-Control-Allow-Origin: *\r\n"
                + "Access-Control-Allow-Methods: GET, OPTIONS\r\n"
                + "Connection: close\r\n"
                + "\r\n";
        out.write(headers.getBytes(StandardCharsets.UTF_8));
        out.write(body);
    }

    private byte[] indexHtml() {
        byte[] cached = indexHtmlBytes;
        if (cached != null) {
            return cached;
        }
        InputStream in = null;
        try {
            in = getAssets().open("index.html");
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[16384];
            int n;
            while ((n = in.read(chunk)) != -1) {
                buffer.write(chunk, 0, n);
            }
            cached = buffer.toByteArray();
            indexHtmlBytes = cached;
            return cached;
        } catch (IOException e) {
            return null;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    private String wifiIpv4() {
        String fallback = null;
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces != null && interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (!ni.isUp() || ni.isLoopback()) {
                    continue;
                }
                String name = ni.getName() == null ? "" : ni.getName().toLowerCase();
                boolean wifiLike = name.startsWith("wlan") || name.startsWith("wifi")
                        || name.startsWith("ap");
                Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        String ip = addr.getHostAddress();
                        if (wifiLike && isPrivateIpv4(ip)) {
                            return ip;
                        }
                        if (fallback == null && isPrivateIpv4(ip)) {
                            fallback = ip;
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return fallback;
    }

    private boolean isPrivateIpv4(String ip) {
        if (ip == null) {
            return false;
        }
        if (ip.startsWith("192.168.") || ip.startsWith("10.")) {
            return true;
        }
        if (ip.startsWith("172.")) {
            String[] parts = ip.split("\\.");
            if (parts.length == 4) {
                try {
                    int second = Integer.parseInt(parts[1]);
                    return second >= 16 && second <= 31;
                } catch (NumberFormatException ignored) {
                    return false;
                }
            }
        }
        return false;
    }
}
