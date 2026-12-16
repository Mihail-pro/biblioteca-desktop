package md.ceiti.biblioteca;

import md.ceiti.biblioteca.model.Carte;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CarteDao {

    public List<Carte> citesteToate() throws SQLException {
        List<Carte> rezultat = new ArrayList<>();
        try (Connection con = Db.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "SELECT id, titlu, autor, an, disponibila FROM carti ORDER BY titlu"
            );
            ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rezultat.add(new Carte(
                        rs.getInt("id"),
                        rs.getString("titlu"),
                        rs.getString("autor"),
                        rs.getInt("an"),
                        rs.getBoolean("disponibila")));
            }
        }
        return rezultat;
    }

    public void adauga(Carte carte) throws SQLException {
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO carti (titlu, autor, an, disponibila) VALUES(?, ?, ?, ?)",
                     Statement.RETURN_GENERATED_KEYS)) {
             completeaza(ps, carte);
             ps.executeUpdate();
             try (ResultSet chei = ps.getGeneratedKeys()) {
                 if (chei.next()) {
                     carte.setId(chei.getInt(1));
                 }
             }
        }
    }

    public void modifica(Carte carte) throws SQLException {
        try (Connection con = Db.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE carti SET titlu = ?, autor = ?, an = ?, disponibila = ? WHERE id = ?")) {
            completeaza(ps, carte);
            ps.setInt(5, carte.getId());
            ps.executeUpdate();
        }
    }

    public void sterge(Carte carte) throws SQLException {
    try (Connection con = Db.getConnection();
         PreparedStatement ps = con.prepareStatement("DELETE FROM carti WHERE id = ?")) {
        ps.setInt(1, carte.getId());
        ps.executeUpdate();
        }
    }

    private static void completeaza(PreparedStatement ps, Carte carte) throws SQLException {
        ps.setString(1, carte.getTitlu());
        ps.setString(2, carte.getAutor());
        ps.setInt(3, carte.getAn());
        ps.setBoolean(4, carte.isDisponibila());
    }
}
