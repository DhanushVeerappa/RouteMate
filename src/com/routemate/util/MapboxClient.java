package com.routemate.util;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Fetches Mapbox Static Images centered around BMSCE (77.5655, 12.9410)
 * when a Mapbox public token (pk.*) is provided via MAPBOX_TOKEN or mapbox.properties.
 */
public final class MapboxClient {
    public static final double BMSCE_LON = 77.5655;
    public static final double BMSCE_LAT = 12.9410;

    private MapboxClient() {}

    public static String getToken() {
        String envToken = System.getenv("MAPBOX_TOKEN");
        if (envToken != null && !envToken.trim().isEmpty()) {
            return envToken.trim();
        }
        File propFile = new File("mapbox.properties");
        if (propFile.exists()) {
            Properties props = new Properties();
            try (FileInputStream fis = new FileInputStream(propFile)) {
                props.load(fis);
                String t = props.getProperty("token", "").trim();
                if (!t.isEmpty()) {
                    return t;
                }
            } catch (IOException ignored) {}
        }
        return null;
    }

    public static String getStyle() {
        File propFile = new File("mapbox.properties");
        if (propFile.exists()) {
            Properties props = new Properties();
            try (FileInputStream fis = new FileInputStream(propFile)) {
                props.load(fis);
                String s = props.getProperty("style", "").trim();
                if (!s.isEmpty()) {
                    return s;
                }
            } catch (IOException ignored) {}
        }
        return "mapbox/dark-v11";
    }

    public static BufferedImage fetchBmsceStaticMap(int width, int height, int zoom, String pickup, String dropoff) {
        String token = getToken();
        if (token == null || token.isEmpty()) {
            return null;
        }
        int w = Math.max(220, Math.min(800, width));
        int h = Math.max(160, Math.min(600, height));
        int z = Math.max(11, Math.min(17, zoom));

        double[] pCoord = coordsForPlace(pickup, BMSCE_LON - 0.025, BMSCE_LAT - 0.008);
        double[] dCoord = coordsForPlace(dropoff, BMSCE_LON, BMSCE_LAT);

        String overlay = String.format(
                "pin-s-a+10b981(%.4f,%.4f),pin-s-b+3b82f6(%.4f,%.4f)",
                pCoord[0], pCoord[1], dCoord[0], dCoord[1]
        );

        try {
            String encodedOverlay = URLEncoder.encode(overlay, StandardCharsets.UTF_8);
            String encodedToken = URLEncoder.encode(token, StandardCharsets.UTF_8);
            String urlStr = String.format(
                    "https://api.mapbox.com/styles/v1/%s/static/%s/%.4f,%.4f,%d,0/%dx%d@2x?access_token=%s",
                    getStyle(), encodedOverlay, BMSCE_LON, BMSCE_LAT, z, w, h, encodedToken
            );
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(3500);
            conn.setReadTimeout(4500);
            conn.setRequestMethod("GET");
            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                return ImageIO.read(conn.getInputStream());
            }
        } catch (Exception ignored) {}
        return null;
    }

    private static double[] coordsForPlace(String place, double fallbackLon, double fallbackLat) {
        if (place == null || place.trim().isEmpty()) {
            return new double[]{fallbackLon, fallbackLat};
        }
        String lower = place.toLowerCase();
        if (lower.contains("bmsce") || lower.contains("bull temple") || lower.contains("basavanagudi")) {
            return new double[]{77.5655, 12.9410};
        }
        if (lower.contains("rr nagar") || lower.contains("rajarajeshwari")) {
            return new double[]{77.5180, 12.9275};
        }
        if (lower.contains("indiranagar")) {
            return new double[]{77.6408, 12.9784};
        }
        if (lower.contains("jayanagar")) {
            return new double[]{77.5826, 12.9250};
        }
        if (lower.contains("koramangala")) {
            return new double[]{77.6245, 12.9352};
        }
        return new double[]{fallbackLon, fallbackLat};
    }
}
