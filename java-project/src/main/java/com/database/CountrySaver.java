package com.database;

import com.data.Country;
import com.data.Region;
import com.data.Subregion;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;

public final class CountrySaver
{
    private static final String INSERT_REGION = """
            INSERT INTO regions (name) VALUES (?)
            ON CONFLICT (name) DO NOTHING
            """;

    private static final String INSERT_SUBREGION = """
            INSERT INTO subregions (name, region_id)
            VALUES (?, (SELECT id FROM regions WHERE name = ?))
            ON CONFLICT (region_id, name) DO NOTHING
            """;

    private static final String SAVE_COUNTRY = """
            INSERT INTO countries (name, internet_users, population, subregion_id)
            VALUES (?, ?, ?, (
                SELECT s.id FROM subregions s
                JOIN regions r ON r.id = s.region_id
                WHERE s.name = ? AND r.name = ?
            ))
            ON CONFLICT (name) DO UPDATE SET
                internet_users = excluded.internet_users,
                population = excluded.population,
                subregion_id = excluded.subregion_id
            """;

    private CountrySaver()
    {
    }

    public static void saveAll(List<Country> countries) throws IOException, SQLException
    {
        var savedRegions = new HashSet<Region>();
        var savedSubregions = new HashSet<Subregion>();

        try (var connection = DatabaseManager.getConnection();
             var regionStatement = connection.prepareStatement(INSERT_REGION);
             var subregionStatement = connection.prepareStatement(INSERT_SUBREGION);
             var countryStatement = connection.prepareStatement(SAVE_COUNTRY))
        {
            connection.setAutoCommit(false);
            try
            {
                for (var country : countries)
                {
                    var subregion = country.getSubregion();
                    var region = subregion.getRegion();

                    if (savedRegions.add(region))
                    {
                        regionStatement.setString(1, region.getName());
                        regionStatement.executeUpdate();
                    }

                    if (savedSubregions.add(subregion))
                    {
                        subregionStatement.setString(1, subregion.getName());
                        subregionStatement.setString(2, region.getName());
                        subregionStatement.executeUpdate();
                    }

                    countryStatement.setString(1, country.getName());
                    countryStatement.setLong(2, country.getInternetUsers());
                    countryStatement.setObject(3, country.getPopulation());
                    countryStatement.setString(4, subregion.getName());
                    countryStatement.setString(5, region.getName());
                    countryStatement.executeUpdate();
                }

                connection.commit();
            }
            catch (SQLException e)
            {
                connection.rollback();
                throw e;
            }
        }
    }
}
