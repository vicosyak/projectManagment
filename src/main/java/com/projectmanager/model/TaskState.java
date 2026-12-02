package com.projectmanager.model;

import java.util.Set;

/**
 * Template Method: каркас переходу між статусами завдання.
 * <p>
 * {@code moveTo()} — фінальний метод-каркас; перевіряє допустимість переходу
 * за допомогою {@code allowedTransitions()} (абстрактний крок, реалізується
 * кожним підкласом) і повертає готовий кешований екземпляр нового стану.
 * Нові об'єкти при переходах не створюються — використовуються статичні
 * константи {@code TODO}, {@code IN_PROGRESS}, {@code DONE}.
 */
public abstract class TaskState {

    /** Кешовані singleton-екземпляри: один об'єкт на стан на весь час роботи JVM. */
    static final TaskState TODO        = new TodoState();
    static final TaskState IN_PROGRESS = new InProgressState();
    static final TaskState DONE        = new DoneState();

    /** Захищений конструктор: підкласи — лише в цьому пакеті. */
    TaskState() { }

    /** @return поточний статус завдання */
    public abstract TaskStatus getStatus();

    /**
     * Множина статусів, до яких дозволений перехід із поточного стану.
     * Крок Template Method — реалізується кожним конкретним станом.
     */
    public abstract Set<TaskStatus> allowedTransitions();

    /** Чи дозволений перехід до вказаного статусу? */
    public final boolean canMoveTo(TaskStatus target) {
        return allowedTransitions().contains(target);
    }

    /**
     * Template Method: виконує перехід до нового стану.
     * <ol>
     *   <li>Перевіряє допустимість через {@code allowedTransitions()} (крок підкласу).</li>
     *   <li>При забороні кидає {@code IllegalStateException} з описом переходу.</li>
     *   <li>Повертає кешований екземпляр нового стану (нових об'єктів не створює).</li>
     * </ol>
     */
    public final TaskState moveTo(TaskStatus target) {
        if (!canMoveTo(target)) {
            throw new IllegalStateException(
                    "Перехід «" + getStatus().getTitle() + "» → «" + target.getTitle() + "» заборонено");
        }
        return of(target);
    }

    /**
     * Фабрика: повертає кешований екземпляр стану для заданого {@link TaskStatus}.
     * Викликається під час побудови завдання через Builder та у {@code moveTo()}.
     */
    public static TaskState of(TaskStatus status) {
        return switch (status) {
            case TODO        -> TODO;
            case IN_PROGRESS -> IN_PROGRESS;
            case DONE        -> DONE;
        };
    }
}
