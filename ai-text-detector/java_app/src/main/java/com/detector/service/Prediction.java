package com.detector.service;

/** Result returned by the Python model. */
public record Prediction(String label, double probAi) {
    public double confidence() { return label.equals("AI") ? probAi : 1 - probAi; }
}
