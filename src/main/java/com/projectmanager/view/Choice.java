package com.projectmanager.view;

record Choice<T>(String label, T value) {
    @Override
    public String toString() {
        return label;
    }
}
