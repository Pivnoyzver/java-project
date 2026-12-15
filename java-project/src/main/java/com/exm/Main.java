package com.exm;

import com.database.DatabaseManager;

import java.io.IOException;
import java.sql.SQLException;

public class Main
{
    public static void main(String[] args) throws IOException, SQLException
    {
        DatabaseManager.initialize();
        System.out.println("База данных готова к работе.");
    }
}
