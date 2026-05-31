package ro.banking.dao;

import ro.banking.db.DatabaseConnection;
import ro.banking.model.Client;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class ClientDAO implements GenericDAO<Client, Long> {
    private static ClientDAO instance;
    private final Connection conn;

    private ClientDAO() { this.conn = DatabaseConnection.getInstance().getConnection(); }
    public static synchronized ClientDAO getInstance() {
        if (instance == null) instance = new ClientDAO();
        return instance;
    }

    @Override public Client save(Client c) {
        String sql = "INSERT INTO clienti(nume,prenume,cnp,data_nasterii,email,telefon) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNume());
            ps.setString(2, c.getPrenume());
            ps.setString(3, c.getCnp());
            ps.setString(4, c.getDataNasterii() != null ? c.getDataNasterii().toString() : null);
            ps.setString(5, c.getEmail());
            ps.setString(6, c.getTelefon());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) c.setId(rs.getLong(1));
            }
            return c;
        } catch (SQLException e) { throw new RuntimeException("save Client: " + e.getMessage(), e); }
    }

    @Override public Optional<Client> findById(Long id) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM clienti WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return Optional.empty();
    }

    public Optional<Client> findByCnp(String cnp) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM clienti WHERE cnp=?")) {
            ps.setString(1, cnp);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return Optional.empty();
    }

    @Override public List<Client> findAll() {
        List<Client> list = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM clienti ORDER BY nume,prenume")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    @Override public boolean update(Client c) {
        String sql = "UPDATE clienti SET nume=?,prenume=?,email=?,telefon=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNume());
            ps.setString(2, c.getPrenume());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getTelefon());
            ps.setLong(5, c.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override public boolean delete(Long id) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM clienti WHERE id=?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private Client map(ResultSet rs) throws SQLException {
        String d = rs.getString("data_nasterii");
        return new Client(
                rs.getLong("id"),
                rs.getString("nume"),
                rs.getString("prenume"),
                rs.getString("cnp"),
                d == null ? null : LocalDate.parse(d),
                rs.getString("email"),
                rs.getString("telefon"));
    }
}
