package com.projectmanager.view;

/** Елемент випадаючого списку: підпис + значення (значення може бути null — «не обрано»). */
record Choice<T>(String label, T value) {
    @Override
    public String toString() {
        return label;
    }
}
