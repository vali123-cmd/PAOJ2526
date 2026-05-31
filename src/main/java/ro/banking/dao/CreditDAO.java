package ro.banking.dao;

import ro.banking.db.DatabaseConnection;
import ro.banking.model.Credit;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class CreditDAO implements GenericDAO<Credit, Long> {
    private static CreditDAO instance;
    private final Connection conn;
    private CreditDAO() { this.conn = DatabaseConnection.getInstance().getConnection(); }
    public static synchronized CreditDAO getInstance() {
        if (instance == null) instance = new CreditDAO();
        return instance;
    }

    @Override public Credit save(Credit c) {
        String sql = "INSERT INTO credite(client_id,suma,durata_luni,dobanda_anuala,data_acordare) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, c.getClientId());
            ps.setBigDecimal(2, c.getSuma());
            ps.setInt(3, c.getDurataLuni());
            ps.setBigDecimal(4, c.getDobandaAnuala());
            ps.setString(5, c.getDataAcordare().toString());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) c.setId(rs.getLong(1));
            }
            return c;
        } catch (SQLException e) { throw new RuntimeException("save Credit: " + e.getMessage(), e); }
    }

    @Override public Optional<Credit> findById(Long id) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM credite WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return Optional.empty();
    }

    @Override public List<Credit> findAll() {
        List<Credit> list = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM credite")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    @Override public boolean update(Credit c) {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE credite SET suma=?,durata_luni=?,dobanda_anuala=? WHERE id=?")) {
            ps.setBigDecimal(1, c.getSuma());
            ps.setInt(2, c.getDurataLuni());
            ps.setBigDecimal(3, c.getDobandaAnuala());
            ps.setLong(4, c.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override public boolean delete(Long id) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM credite WHERE id=?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private Credit map(ResultSet rs) throws SQLException {
        return new Credit(rs.getLong("id"), rs.getLong("client_id"),
                rs.getBigDecimal("suma"), rs.getInt("durata_luni"),
                rs.getBigDecimal("dobanda_anuala"),
                LocalDate.parse(rs.getString("data_acordare")));
    }
}
