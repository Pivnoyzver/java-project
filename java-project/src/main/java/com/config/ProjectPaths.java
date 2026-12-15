package com.config;

import java.nio.file.Files;
import java.nio.file.Path;

public final class ProjectPaths
{
    private static final Path ROOT = findRoot();
    public static final Path CSV_PATH = ROOT.resolve("source/Country.csv");
    public static final Path DATABASE_PATH = ROOT.resolve("database/countries.db");

    private ProjectPaths()
    {
    }

    private static Path findRoot()
    {
        if (Files.isRegularFile(Path.of("pom.xml")) && Files.isDirectory(Path.of("..", "source")))
            return Path.of("..");
        return Path.of("");
    }
}
