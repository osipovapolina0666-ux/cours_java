package com.cours.skincare.model;

import java.util.ArrayList;
import java.util.List;

public class Routine {

    private int id;
    private String name;
    private String timeOfDay;
    private final List<RoutineProduct> steps = new ArrayList<>();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTimeOfDay() {
        return timeOfDay;
    }

    public void setTimeOfDay(String timeOfDay) {
        this.timeOfDay = timeOfDay;
    }

    public List<RoutineProduct> getSteps() {
        return steps;
    }
}
