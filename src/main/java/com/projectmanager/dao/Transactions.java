package com.projectmanager.dao;

import com.projectmanager.DatabaseManager;

import java.sql.Connection;
import java.sql.SQLException;

/** Виконує кілька SQL-операцій як одну транзакцію (commit або повний rollback). */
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
                try {
                    connection.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw e;
            } finally {
                try {
                    connection.setAutoCommit(previous);
                } catch (SQLException ignored) {
                    DatabaseManager.getInstance().close();
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException(errorMessage, e);
        }
    }
}