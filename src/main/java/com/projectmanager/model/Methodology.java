package com.projectmanager.model;

<<<<<<< HEAD
/** Методологія визначає, як налаштовується робочий простір проєкту. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
public enum Methodology {

    AGILE("Agile", "Спринт", "Спринти", true, true,
            "Agile: спринти з жорсткими датами (без перетину), беклог і накопичення релізів."),
    KANBAN("Kanban", "", "", false, false,
            "Kanban: безперервний потік карток по колонках без спринтів; ліміт WIP у колонці «В роботі» — 5."),
    RUP("RUP", "Ітерація", "Ітерації", true, true,
            "RUP: ітерації в межах фаз (початок, уточнення, конструювання, передача) і накопичення релізів.");

    public static final int KANBAN_WIP_LIMIT = 5;

    private final String title;
    private final String iterationTitle;
    private final String iterationPlural;
    private final boolean usesIterations;
    private final boolean usesReleases;
    private final String description;

    Methodology(String title, String iterationTitle, String iterationPlural,
                boolean usesIterations, boolean usesReleases, String description) {
        this.title = title;
        this.iterationTitle = iterationTitle;
        this.iterationPlural = iterationPlural;
        this.usesIterations = usesIterations;
        this.usesReleases = usesReleases;
        this.description = description;
    }

    public String getTitle()           { return title; }
    public String getIterationTitle()  { return iterationTitle; }
    public String getIterationPlural() { return iterationPlural; }
    public boolean usesIterations()    { return usesIterations; }
    public boolean usesReleases()      { return usesReleases; }
    public String getDescription()     { return description; }

<<<<<<< HEAD
    /** Фази RUP обов'язкові лише в RUP. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    public boolean usesPhases() {
        return this == RUP;
    }

<<<<<<< HEAD
    /** Жорсткі таймбокси: спринти Agile не можуть перетинатися за датами. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    public boolean strictTimeboxes() {
        return this == AGILE;
    }

<<<<<<< HEAD
    /** Ліміт одночасних завдань у колонці (WIP) — лише для Kanban; null — без ліміту. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    public Integer getWipLimit(TaskStatus status) {
        return this == KANBAN && status == TaskStatus.IN_PROGRESS ? KANBAN_WIP_LIMIT : null;
    }
}
