package com.example.studysprint;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Assignment 4: minimal REST web-service client for the public
 * JSONPlaceholder API (https://jsonplaceholder.typicode.com).
 * Runs every request on a background executor and delivers the
 * result back on the main thread so callers can update the UI.
 */
public final class ApiClient {

    public static final String BASE_URL = "https://jsonplaceholder.typicode.com";

    public interface Callback {
        void onResult(int statusCode, String body);
        void onError(String message);
    }

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(2);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private ApiClient() {
    }

    public static void get(String path, Callback callback) {
        request("GET", path, null, callback);
    }

    public static void post(String path, JSONObject body, Callback callback) {
        request("POST", path, body, callback);
    }

    public static void put(String path, JSONObject body, Callback callback) {
        request("PUT", path, body, callback);
    }

    public static void delete(String path, Callback callback) {
        request("DELETE", path, null, callback);
    }

    private static void request(final String method, final String path,
                                final JSONObject body, final Callback callback) {
        EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection connection = null;
                try {
                    URL url = new URL(BASE_URL + path);
                    connection = (HttpURLConnection) url.openConnection();
                    connection.setRequestMethod(method);
                    connection.setConnectTimeout(10000);
                    connection.setReadTimeout(10000);
                    connection.setRequestProperty("Accept", "application/json");

                    if (body != null) {
                        connection.setDoOutput(true);
                        connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                        byte[] payload = body.toString().getBytes(StandardCharsets.UTF_8);
                        OutputStream out = connection.getOutputStream();
                        out.write(payload);
                        out.flush();
                        out.close();
                    }

                    int status = connection.getResponseCode();
                    InputStream stream = status >= 400
                            ? connection.getErrorStream()
                            : connection.getInputStream();
                    final String response = readAll(stream);
                    final int code = status;
                    MAIN.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onResult(code, response);
                        }
                    });
                } catch (final Exception e) {
                    MAIN.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onError(e.getMessage() == null
                                    ? e.getClass().getSimpleName() : e.getMessage());
                        }
                    });
                } finally {
                    if (connection != null) {
                        connection.disconnect();
                    }
                }
            }
        });
    }

    private static String readAll(InputStream stream) throws Exception {
        if (stream == null) {
            return "";
        }
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        reader.close();
        return sb.toString();
    }
}
