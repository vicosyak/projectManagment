package com.projectmanager.controller;

import com.projectmanager.model.StoredFile;

import java.nio.file.Path;

public interface FileView {
    void onFileUploaded(String where, StoredFile file);
    void onFileDownloaded(StoredFile file, Path target);
    void onFileDeleted(String where, StoredFile file);
    void showError(String message);
}
