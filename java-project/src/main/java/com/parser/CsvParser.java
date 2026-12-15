package com.parser;

import com.data.Country;
import com.data.Region;
import com.data.Subregion;
import com.opencsv.CSVReaderHeaderAware;
import com.opencsv.exceptions.CsvValidationException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CsvParser
{
    private CsvParser()
    {
    }

    public static List<Country> parse(Path path) throws IOException
    {
        var countries = new ArrayList<Country>();
        var regions = new HashMap<String, Region>();
        var subregions = new HashMap<List<String>, Subregion>();

        if (Files.size(path) == 0)
            throw new IOException("CSV-файл пуст");

        try (var file = Files.newBufferedReader(path);
             var reader = new CSVReaderHeaderAware(file))
        {
            var row = reader.readMap();
            while (row != null)
            {
                var countryName = field(row, "Country or area");
                var regionName = field(row, "Region");
                var subregionName = field(row, "Subregion");

                if (!regions.containsKey(regionName))
                    regions.put(regionName, new Region(regionName));
                var region = regions.get(regionName);

                var subregionKey = List.of(regionName, subregionName);
                if (!subregions.containsKey(subregionKey))
                    subregions.put(subregionKey, new Subregion(subregionName, region));
                var subregion = subregions.get(subregionKey);

                var users = parseNumber(field(row, "Internet users"));
                var populationText = field(row, "Population");
                Long population = null;
                if (!populationText.isEmpty())
                    population = parseNumber(populationText);

                countries.add(new Country(countryName, subregion, users, population));
                row = reader.readMap();
            }
        }
        catch (CsvValidationException | NumberFormatException e)
        {
            throw new IOException("Ошибка чтения CSV-файла " + path, e);
        }

        return countries;
    }

    private static String field(Map<String, String> row, String column) throws IOException
    {
        var value = row.get(column);
        if (value == null)
            throw new IOException("Отсутствует столбец " + column);
        if (value.isBlank() && !column.equals("Population"))
            throw new IOException("Отсутствует значение в столбце " + column);
        return value.strip();
    }

    private static long parseNumber(String value)
    {
        return Long.parseLong(value.replace(",", ""));
    }
}
