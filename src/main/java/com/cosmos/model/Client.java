package com.cosmos.model;

public class Client {
    private int id;
    private String name;
    private Integer luggageId;
    private Integer resultCentrifuge;
    private Integer resultNevesomost;
    private Integer resultPsychology;

    private Luggage luggage;
    private Result centrifugeResult;
    private Result nevesomostResult;
    private Result psychologyResult;

    public Client() {}

    public Client(String name, Integer luggageId) {
        this.name = name;
        this.luggageId = luggageId;
    }

    public Client(int id, String name, Integer luggageId,
                  Integer resultCentrifuge, Integer resultNevesomost, Integer resultPsychology) {
        this.id = id;
        this.name = name;
        this.luggageId = luggageId;
        this.resultCentrifuge = resultCentrifuge;
        this.resultNevesomost = resultNevesomost;
        this.resultPsychology = resultPsychology;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getLuggageId() { return luggageId; }
    public void setLuggageId(Integer luggageId) { this.luggageId = luggageId; }
    public Integer getResultCentrifuge() { return resultCentrifuge; }
    public void setResultCentrifuge(Integer resultCentrifuge) { this.resultCentrifuge = resultCentrifuge; }
    public Integer getResultNevesomost() { return resultNevesomost; }
    public void setResultNevesomost(Integer resultNevesomost) { this.resultNevesomost = resultNevesomost; }
    public Integer getResultPsychology() { return resultPsychology; }
    public void setResultPsychology(Integer resultPsychology) { this.resultPsychology = resultPsychology; }
    public Luggage getLuggage() { return luggage; }
    public void setLuggage(Luggage luggage) { this.luggage = luggage; }
    public Result getCentrifugeResult() { return centrifugeResult; }
    public void setCentrifugeResult(Result centrifugeResult) { this.centrifugeResult = centrifugeResult; }
    public Result getNevesomostResult() { return nevesomostResult; }
    public void setNevesomostResult(Result nevesomostResult) { this.nevesomostResult = nevesomostResult; }
    public Result getPsychologyResult() { return psychologyResult; }
    public void setPsychologyResult(Result psychologyResult) { this.psychologyResult = psychologyResult; }

    @Override
    public String toString() {
        return String.format("Client{id=%d, name='%s', luggageId=%d}", id, name, luggageId);
    }
}