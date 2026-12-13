package ems;

import java.sql.Connection;
import java.sql.DriverManager;

public class DbConnection {

    private static Connection con;

    public static Connection getConnection() {
        try {
            if (con == null || con.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/event_management_db",
                    "root",
                    ""
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return con;
    }
}