package md.ceiti.biblioteca;

import java.sql.*;

public class Db {

    public static String URL = "jdbc:sqlite:biblioteca_test.db";

    private Db() {};

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void initializeaza() throws SQLException {
        try (Connection con = getConnection(); Statement st = con.createStatement()) {
            boolean exista;
            try (ResultSet rs = st.executeQuery(
                    "SELECT name FROM sqlite_master WHERE type = 'table' AND name = 'carti'"
            )) {
                exista = rs.next();
            }
            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS carti (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        titlu TEXT NOT NULL,
                        autor TEXT NOT NULL default '',
                        an INTEGER NOT NULL,
                        disponibila INTEGER NOT NULL DEFAULT 1
                    )
                    """);
            if (!exista) {
                adaugaDateExemplu(con);
            }
        }
    }

    private static void adaugaDateExemplu(Connection con) throws SQLException {
        Object[][] carti = {
                {"Amintiri din copilărie", "Ion Creangă", 1892, true},
                {"Ion", "Liviu Rebreanu", 1920, false},
                {"Răscoala", "Liviu Rebreanu", 1912, true},
                {"Enigma Otiliei", "George Călinescu", 1938, true},
                {"Luceafărul", "Mihai Eminescu", 1883, true},
                {"Baltagul", "Mihail Sadoveanu", 1930, false},
                {"Povestea lui Harap-Alb", "Ion Creangă", 1877, true},
                {"Moara cu noroc", "Ioan Slavici", 1881, true},
                {"Pădurea Spânzuraților", "Liviu Rebreanu", 1922, true},
                {"Ultima noapte de dragoste, întâia noapte de război", "Camil Petrescu", 1930, true},
                {"Ciuleandra", "Liviu Rebreanu", 1927, true},
                {"Neamul Șoimăreștilor", "Mihail Sadoveanu", 1915, false},
        };
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO carti (titlu, autor, an, disponibila) VALUES (?, ?, ?, ?)"
        )) {
            for (Object[] c: carti) {
                ps.setString(1, (String) c[0]);
                ps.setString(2, (String) c[1]);
                ps.setInt(3, (Integer) c[2]);
                ps.setBoolean(4, (Boolean) c[3]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}


