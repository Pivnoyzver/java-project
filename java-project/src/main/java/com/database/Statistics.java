package com.database;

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
}
