package com.database;

import org.sqlite.SQLiteConfig;

import java.io.IOException;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static com.config.ProjectPaths.DATABASE_PATH;

public final class DatabaseManager
{
    private DatabaseManager()
    {
    }

    public static void initialize() throws IOException, SQLException
    {
        try (var connection = getConnection())
        {
            createTables(connection);
        }
    }

    public static void createDatabaseDirectory() throws IOException
    {
        Files.createDirectories(DATABASE_PATH.getParent());
    }

    public static Connection getConnection() throws IOException, SQLException
    {
        createDatabaseDirectory();

        var config = new SQLiteConfig();
        config.enforceForeignKeys(true);

        var url = "jdbc:sqlite:" + DATABASE_PATH;
        return DriverManager.getConnection(url, config.toProperties());
    }

    private static void createTables(Connection connection) throws SQLException
    {
        try (var statement = connection.createStatement())
        {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS regions (
                        id INTEGER PRIMARY KEY,
                        name TEXT NOT NULL UNIQUE
                    )
                    """);

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS subregions (
                        id INTEGER PRIMARY KEY,
                        name TEXT NOT NULL,
                        region_id INTEGER NOT NULL,
                        FOREIGN KEY (region_id) REFERENCES regions(id),
                        UNIQUE (region_id, name)
                    )
                    """);

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS countries (
                        id INTEGER PRIMARY KEY,
                        name TEXT NOT NULL UNIQUE,
                        subregion_id INTEGER NOT NULL,
                        internet_users INTEGER NOT NULL CHECK (internet_users >= 0),
                        population INTEGER CHECK (population >= 0),
                        FOREIGN KEY (subregion_id) REFERENCES subregions(id)
                    )
                    """);

            statement.executeUpdate("DELETE FROM countries");
            statement.executeUpdate("DELETE FROM subregions");
            statement.executeUpdate("DELETE FROM regions");
        }
    }
}
