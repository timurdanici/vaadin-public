package com.example.model.enums;

public enum BugStatus {
    OPEN (25),
    IN_PROGRESS (50),
    TESTING(75),
    DONE(100);

    private int percentage;

    BugStatus(int percentage){
        this.percentage = percentage;
    }

    public int getPercentage(){
        return this.percentage;
    }

}
