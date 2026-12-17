package com.database;

import com.data.Country;
import com.data.Region;
import com.data.Subregion;

import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Statistics
{
    private static final String INTERNET_USAGE_BY_SUBREGION = """
            SELECT s.name AS subregion, r.name AS region,
                   100.0 * SUM(c.internet_users) / SUM(c.population) AS percentage
            FROM countries c
            JOIN subregions s ON s.id = c.subregion_id
            JOIN regions r ON r.id = s.region_id
            WHERE c.population > 0
            GROUP BY s.id, s.name, r.name
            ORDER BY percentage DESC, s.name, r.name
            """;

    private static final String FEWEST_USERS_IN_EASTERN_EUROPE = """
            SELECT c.name AS country, c.internet_users, c.population,
                   s.name AS subregion, r.name AS region
            FROM countries c
            JOIN subregions s ON s.id = c.subregion_id
            JOIN regions r ON r.id = s.region_id
            WHERE s.name = 'Eastern Europe' AND r.name = 'Europe'
            ORDER BY c.internet_users ASC, c.name
            LIMIT 1
            """;

    private static final String COUNTRIES_BY_INTERNET_USAGE = """
            WITH country_usage AS (
                SELECT name, 100.0 * internet_users / population AS percentage
                FROM countries
                WHERE population > 0
            )
            SELECT name, percentage
            FROM country_usage
            WHERE percentage BETWEEN 75 AND 85
            ORDER BY percentage DESC, name
            """;

    private Statistics()
    {
    }

    public static Map<Subregion, Double> getInternetUsageBySubregion() throws IOException, SQLException
    {
        var percentages = new LinkedHashMap<Subregion, Double>();

        try (var connection = DatabaseManager.getConnection();
             var statement = connection.createStatement();
             var result = statement.executeQuery(INTERNET_USAGE_BY_SUBREGION))
        {
            while (result.next())
            {
                var region = new Region(result.getString("region"));
                var subregion = new Subregion(result.getString("subregion"), region);
                var percentage = result.getDouble("percentage");

                percentages.put(subregion, percentage);
            }
        }

        return percentages;
    }

    public static Country getCountryWithFewestUsersInEasternEurope() throws IOException, SQLException
    {
        try (var connection = DatabaseManager.getConnection();
             var statement = connection.createStatement();
             var result = statement.executeQuery(FEWEST_USERS_IN_EASTERN_EUROPE))
        {
            if (!result.next()) return null;

            var region = new Region(result.getString("region"));
            var subregion = new Subregion(result.getString("subregion"), region);
            var name = result.getString("country");
            var users = result.getLong("internet_users");
            Long population = result.getLong("population");
            
            if (result.wasNull())  population = null;

            return new Country(name, subregion, users, population);
        }
    }

    public static Map<String, Double> getCountriesByInternetUsage() throws IOException, SQLException
    {
        var percentages = new LinkedHashMap<String, Double>();

        try (var connection = DatabaseManager.getConnection();
             var statement = connection.createStatement();
             var result = statement.executeQuery(COUNTRIES_BY_INTERNET_USAGE))
        {
            while (result.next())
            {
                var name = result.getString("name");
                var percentage = result.getDouble("percentage");
                percentages.put(name, percentage);
            }
        }

        return percentages;
    }
}
