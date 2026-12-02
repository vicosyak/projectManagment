package com.projectmanager.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

<<<<<<< HEAD
/** Ітерація проєкту: спринт (Agile) або ітерація певної фази (RUP). */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
public class Iteration {

    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("dd.MM");

    private Integer id;
    private final int projectId;
    private final String name;
    private final RupPhase phase;
    private final LocalDate startDate;
    private final LocalDate endDate;

    public Iteration(Integer id, int projectId, String name, RupPhase phase, LocalDate startDate, LocalDate endDate) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Вкажіть назву");
        }
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Вкажіть дати початку й завершення");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Дата завершення не може бути раніше за дату початку");
        }
        this.id = id;
        this.projectId = projectId;
        this.name = name.trim();
        this.phase = phase;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public Integer getId()          { return id; }
    public void setId(int id)       { this.id = id; }
    public int getProjectId()       { return projectId; }
    public String getName()         { return name; }
    public RupPhase getPhase()      { return phase; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate()   { return endDate; }

    public boolean overlaps(Iteration other) {
        return !endDate.isBefore(other.startDate) && !startDate.isAfter(other.endDate);
    }

    public boolean isActiveOn(LocalDate day) {
        return !day.isBefore(startDate) && !day.isAfter(endDate);
    }

    public boolean isFinishedOn(LocalDate day) {
        return day.isAfter(endDate);
    }

    public long daysLeft(LocalDate day) {
        return Math.max(0, ChronoUnit.DAYS.between(day, endDate));
    }

    public String getDisplayName() {
        return (phase == null ? "" : "[" + phase.getTitle() + "] ")
                + name + "  ·  " + startDate.format(SHORT) + "–" + endDate.format(SHORT);
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}
