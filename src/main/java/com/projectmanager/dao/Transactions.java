package com.projectmanager.dao;

import com.projectmanager.DatabaseManager;

import java.sql.Connection;
import java.sql.SQLException;

<<<<<<< HEAD
/** Виконує кілька SQL-операцій як одну транзакцію (commit або повний rollback). */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
final class Transactions {

    @FunctionalInterface
    interface Work<T> {
        T run(Connection connection) throws SQLException;
    }

    private Transactions() { }

    static <T> T execute(String errorMessage, Work<T> work) {
        try {
            Connection connection = DatabaseManager.getInstance().getConnection();
            boolean previous = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                T result = work.run(connection);
                connection.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(previous);
            }
        } catch (SQLException e) {
            throw new DataAccessException(errorMessage, e);
        }
    }
}
