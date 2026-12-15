package com.database;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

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
}
