package com.cosmos.model;

public class Result {
    private int id;
    private String stage;
    private String result;

    public Result() {}

    public Result(String stage, String result) {
        this.stage = stage;
        this.result = result;
    }

    public Result(int id, String stage, String result) {
        this.id = id;
        this.stage = stage;
        this.result = result;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getStage() { return stage; }
    public void setStage(String stage) { this.stage = stage; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }

    @Override
    public String toString() {
        return String.format("Result{id=%d, stage='%s', result='%s'}", id, stage, result);
    }
}