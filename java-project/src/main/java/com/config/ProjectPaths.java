package com.config;

import java.nio.file.Path;

public final class ProjectPaths
{
    public static final Path CSV_PATH = Path.of("source/Country.csv");
    public static final Path DATABASE_PATH = Path.of("database/countries.db");
    public static final Path CHARTS_DIR = Path.of("charts");

    private ProjectPaths()
    {
    }
}
