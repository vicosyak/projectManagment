package com.projectmanager.view;

<<<<<<< HEAD
/** Елемент випадаючого списку: підпис + значення (значення може бути null — «не обрано»). */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
record Choice<T>(String label, T value) {
    @Override
    public String toString() {
        return label;
    }
}
