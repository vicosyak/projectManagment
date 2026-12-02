package com.projectmanager.model;

<<<<<<< HEAD
/** Версія (реліз) проєкту; виконувані файли версії зберігаються як Artifact. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
public class Version {

    private Integer id;
    private final int projectId;
    private final String versionName;

    public Version(Integer id, int projectId, String versionName) {
        if (versionName == null || versionName.isBlank()) {
            throw new IllegalArgumentException("Вкажіть номер версії");
        }
        this.id = id;
        this.projectId = projectId;
        this.versionName = versionName.trim();
    }

    public Integer getId()          { return id; }
    public void setId(int id)       { this.id = id; }
    public int getProjectId()       { return projectId; }
    public String getVersionName()  { return versionName; }

    @Override
    public String toString() {
        return versionName;
    }
}
