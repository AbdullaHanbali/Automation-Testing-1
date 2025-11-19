package Utilities;

import org.testng.annotations.Test;

import java.sql.*;

public class JDBC {
    private static final String URL =
            "jdbc:mysql://localhost:10005/local?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "root";

    private Connection getConnection() throws SQLException {
        System.out.println("Attempting to connect to database...");
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    @Test
    public void testSelectDataFromTable() {
        selectDataFromTable("select * from local.wp_comments");
    }

        public String selectDataFromTable(String query) {
        String value = "";
            try (Connection conn = getConnection();
                 PreparedStatement stmt = conn.prepareStatement(query);
                 ResultSet rs = stmt.executeQuery()) {
                ResultSetMetaData rsmd = rs.getMetaData();
                int columnCount = rsmd.getColumnCount();
                for (int i = 1; i <= columnCount; i++) {
                    System.out.println(rsmd.getColumnName(i) + "\t");
                }
                System.out.println();
                while (rs.next()) {
                    for (int i = 1; i <= columnCount; i++) {
                        value = rs.getString(i);
                        System.out.println(value!=null ? value : "NULL" + "\t");
                    }
                    System.out.println();
                }
            } catch (SQLException e) {
                System.err.println("Failed to connect to database: " + e.getMessage());
                e.printStackTrace();
            }
            return value;
        }
    }