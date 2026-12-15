package com.database;

import org.sqlite.SQLiteConfig;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseManager
{
    private static final Path DATABASE_PATH = Path.of("database", "countries.db");

    private DatabaseManager()
    {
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
}
