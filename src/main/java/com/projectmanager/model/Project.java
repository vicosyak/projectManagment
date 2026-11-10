package com.projectmanager.model;

public class Project {

    private Integer id;
    private final String name;
    private final String description;
    private final Methodology methodology;
    private final int managerId;
    private String managerName = "—";

    public Project(String name, String description, Methodology methodology, int managerId) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Назва проєкту не може бути порожньою");
        }
        if (methodology == null) {
            throw new IllegalArgumentException("Оберіть методологію проєкту");
        }
        this.name = name.trim();
        this.description = description == null ? "" : description;
        this.methodology = methodology;
        this.managerId = managerId;
    }

    public Integer getId()               { return id; }
    public void setId(int id)            { this.id = id; }
    public String getName()              { return name; }
    public String getDescription()       { return description; }
    public Methodology getMethodology()  { return methodology; }
    public int getManagerId()            { return managerId; }
    public String getManagerName()       { return managerName; }
    public void setManagerName(String managerName) { this.managerName = managerName; }

    public String getDetails() {
        return "Проєкт #" + id + " «" + name + "» (" + methodology.getTitle() + ")";
    }
}
