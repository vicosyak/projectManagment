package com.projectmanager.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

<<<<<<< HEAD
/** Метадані файлу, що зберігається в БД (вміст завантажується окремо під час скачування). */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
public class StoredFile {

    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final int id;
    private final int ownerId;
    private final String fileName;
    private final long fileSize;
    private final Integer uploadedById;
    private final String uploadedByName;
    private final LocalDateTime uploadedAt;

    public StoredFile(int id, int ownerId, String fileName, long fileSize,
                      Integer uploadedById, String uploadedByName, LocalDateTime uploadedAt) {
        this.id = id;
        this.ownerId = ownerId;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.uploadedById = uploadedById;
        this.uploadedByName = uploadedByName;
        this.uploadedAt = uploadedAt;
    }

    public int getId()                  { return id; }
    public int getOwnerId()             { return ownerId; }
    public String getFileName()         { return fileName; }
    public long getFileSize()           { return fileSize; }
    public Integer getUploadedById()    { return uploadedById; }
    public String getUploadedByName()   { return uploadedByName; }
    public LocalDateTime getUploadedAt(){ return uploadedAt; }

    public String getReadableSize() {
        if (fileSize < 1024) {
            return fileSize + " Б";
        }
        double kb = fileSize / 1024.0;
        if (kb < 1024) {
            return String.format(Locale.forLanguageTag("uk"), "%.1f КБ", kb);
        }
        return String.format(Locale.forLanguageTag("uk"), "%.1f МБ", kb / 1024.0);
    }

    @Override
    public String toString() {
        return fileName + "   —   " + getReadableSize() + "   —   "
                + (uploadedByName == null ? "невідомо" : uploadedByName)
                + (uploadedAt == null ? "" : ", " + uploadedAt.format(WHEN));
    }
}
