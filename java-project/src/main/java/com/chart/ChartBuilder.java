package com.chart;

import com.config.ProjectPaths;
import com.data.Subregion;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import java.awt.Color;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Map;

public final class ChartBuilder
{
    private ChartBuilder()
    {
    }

    public static void saveSubregionChart(Map<Subregion, Double> percentages) throws IOException
    {
        var dataset = new DefaultCategoryDataset();
        for (var entry : percentages.entrySet())
        {
            var name = entry.getKey().getName();
            var percentage = entry.getValue();
            var label = "%s  %.2f%%".formatted(name, percentage);
            dataset.addValue(percentage, "Доля пользователей", label);
        }

        var chart = ChartFactory.createBarChart(
                "Доля пользователей интернета по субрегионам, %",
                null, null, dataset, PlotOrientation.HORIZONTAL, false, false, false);

        var plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        plot.getRangeAxis().setRange(0, 100);
        plot.getRenderer().setSeriesPaint(0, new Color(20, 100, 145));

        Files.createDirectories(ProjectPaths.CHARTS_DIR);
        var file = ProjectPaths.CHARTS_DIR.resolve("subregions.png");
        ChartUtils.saveChartAsPNG(file.toFile(), chart, 1500, 1080);
    }
}
