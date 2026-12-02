package com.projectmanager.model;

<<<<<<< HEAD
/** Що показувати на дошці: усі завдання, беклог (без ітерації) або конкретну ітерацію. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
public record TaskFilter(Mode mode, Integer iterationId) {

    public enum Mode { ALL, BACKLOG, ITERATION }

    public static TaskFilter all()                  { return new TaskFilter(Mode.ALL, null); }
    public static TaskFilter backlog()              { return new TaskFilter(Mode.BACKLOG, null); }
    public static TaskFilter iteration(int id)      { return new TaskFilter(Mode.ITERATION, id); }

    public boolean matches(Task task) {
        return switch (mode) {
            case ALL       -> true;
            case BACKLOG   -> task.getIterationId() == null;
            case ITERATION -> iterationId != null && iterationId.equals(task.getIterationId());
        };
    }
}
