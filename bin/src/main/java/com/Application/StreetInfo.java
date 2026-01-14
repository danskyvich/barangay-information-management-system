package com.Application;

public class StreetInfo {
    String population;
    String purok;
    public StreetInfo(String purok, String population ) {
        this.purok = purok;
        this.population = population;
    }

    public String getPopulation() {
        return population;
    }

    public void setPopulation(String population) {
        this.population = population;
    }

    public String getPurok() {
        return purok;
    }

    public void setPurok(String purok) {
        this.purok = purok;
    }
}
