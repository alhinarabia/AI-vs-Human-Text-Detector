package com.detector.service;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Talks to the Python model server (server.py). */
public class PredictionClient {
    private static final String BASE_URL = "http://127.0.0.1:5000";
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5)).build();

    public Prediction predict(String text) throws Exception {
        JsonObject body = new JsonObject();
        body.addProperty("text", text);
        HttpRequest req = HttpRequest.newBuilder(URI.create(BASE_URL + "/predict"))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();
        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) throw new RuntimeException("Server error: " + res.body());
        JsonObject o = JsonParser.parseString(res.body()).getAsJsonObject();
        return new Prediction(o.get("label").getAsString(), o.get("prob_ai").getAsDouble());
    }

    public boolean isAlive() {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(BASE_URL + "/health"))
                    .timeout(Duration.ofSeconds(2)).GET().build();
            return http.send(req, HttpResponse.BodyHandlers.ofString()).statusCode() == 200;
        } catch (Exception e) { return false; }
    }
}
