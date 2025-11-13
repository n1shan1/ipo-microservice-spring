package com.ipo.app.dto;

import java.util.Set;

public class AllotmentDoneEvent {
    private String ipoId;
    private Set<String> winnerApplicationIds;
    private Set<String> nonWinnerApplicationIds;

    public String getIpoId() {
        return ipoId;
    }

    public void setIpoId(String ipoId) {
        this.ipoId = ipoId;
    }

    public Set<String> getWinnerApplicationIds() {
        return winnerApplicationIds;
    }

    public void setWinnerApplicationIds(Set<String> winnerApplicationIds) {
        this.winnerApplicationIds = winnerApplicationIds;
    }

    public Set<String> getNonWinnerApplicationIds() {
        return nonWinnerApplicationIds;
    }

    public void setNonWinnerApplicationIds(Set<String> nonWinnerApplicationIds) {
        this.nonWinnerApplicationIds = nonWinnerApplicationIds;
    }
}