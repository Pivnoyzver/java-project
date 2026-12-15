package com.exm;

import com.config.ProjectPaths;
import com.database.CountrySaver;
import com.database.DatabaseManager;
import com.parser.CsvParser;

import java.io.IOException;
import java.sql.SQLException;

public class Main
{
    public static void main(String[] args) throws IOException, SQLException
    {
        var countries = CsvParser.parse(ProjectPaths.CSV_PATH);
        DatabaseManager.initialize();
        CountrySaver.saveAll(countries);
        System.out.println("Загружено стран и территорий: " + countries.size());
    }
}
