package com.exm;

import com.chart.ChartBuilder;
import com.config.ProjectPaths;
import com.database.CountrySaver;
import com.database.DatabaseManager;
import com.database.Statistics;
import com.parser.CsvParser;

import java.io.IOException;
import java.sql.SQLException;

public class Main
{
    public static void main(String[] args) throws IOException, SQLException
    {
        importCountries();
        printSubregionStatistics();
        printEasternEuropeMinimum();
        printCountryStatistics();
    }

    private static void importCountries() throws IOException, SQLException
    {
        var countries = CsvParser.parse(ProjectPaths.CSV_PATH);
        DatabaseManager.initialize();
        CountrySaver.saveAll(countries);
        System.out.println("Загружено стран: " + countries.size());
    }

    private static void printSubregionStatistics() throws IOException, SQLException
    {
        var percentages = Statistics.getInternetUsageBySubregion();

        System.out.println("\nЗадание 1. Доля пользователей интернета по субрегионам");

        for (var entry : percentages.entrySet())
        {
            var subregion = entry.getKey();
            System.out.printf("%.2f%%  %s (%s)%n", entry.getValue(), subregion.getName(), subregion.getRegion().getName());
        }

        System.out.println("Записи с неизвестным или нулевым населением исключены.");
        ChartBuilder.saveSubregionChart(percentages);
    }

    private static void printEasternEuropeMinimum() throws IOException, SQLException
    {
        var country = Statistics.getCountryWithFewestUsersInEasternEurope();

        System.out.println("\nЗадание 2. Меньше всего пользователей интернета в Восточной Европе");
        if (country == null)
            System.out.println("Нет данных по Восточной Европе.");
        else
            System.out.printf("%s — %,d чел.%n", country.getName(), country.getInternetUsers());
    }

    private static void printCountryStatistics() throws IOException, SQLException
    {
        var percentages = Statistics.getCountriesByInternetUsage();

        System.out.println("\nЗадание 3. Доля пользователей интернета от 75% до 85% включительно");

        for (var entry : percentages.entrySet())
            System.out.printf("%.2f%%  %s%n", entry.getValue(), entry.getKey());

        System.out.println("Всего стран и территорий: " + percentages.size());
    }
}
