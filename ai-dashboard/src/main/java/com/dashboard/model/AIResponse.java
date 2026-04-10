package com.dashboard.model;

import java.util.List;

public class AIResponse {

    private String summary;
    private ChartData chartData;
    private boolean predictionRequired;
    private List<Double> predictions;

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public ChartData getChartData() {
        return chartData;
    }

    public void setChartData(ChartData chartData) {
        this.chartData = chartData;
    }

    public boolean isPredictionRequired() {
        return predictionRequired;
    }

    public void setPredictionRequired(boolean predictionRequired) {
        this.predictionRequired = predictionRequired;
    }

    public List<Double> getPredictions() {
        return predictions;
    }

    public void setPredictions(List<Double> predictions) {
        this.predictions = predictions;
    }
}