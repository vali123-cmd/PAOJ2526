package ro.banking.dao;

import ro.banking.db.DatabaseConnection;
import ro.banking.model.Card;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class CardDAO implements GenericDAO<Card, Long> {
    private static CardDAO instance;
    private final Connection conn;
    private CardDAO() { this.conn = DatabaseConnection.getInstance().getConnection(); }
    public static synchronized CardDAO getInstance() {
        if (instance == null) instance = new CardDAO();
        return instance;
    }

    @Override public Card save(Card c) {
        String sql = "INSERT INTO carduri(numar,cont_id,data_expirare,tip) VALUES(?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNumar());
            ps.setLong(2, c.getContId());
            ps.setString(3, c.getDataExpirare() != null ? c.getDataExpirare().toString() : null);
            ps.setString(4, c.getTip());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) c.setId(rs.getLong(1));
            }
            return c;
        } catch (SQLException e) { throw new RuntimeException("save Card: " + e.getMessage(), e); }
    }

    @Override public Optional<Card> findById(Long id) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM carduri WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return Optional.empty();
    }

    @Override public List<Card> findAll() {
        List<Card> list = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM carduri")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    @Override public boolean update(Card c) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE carduri SET data_expirare=?, tip=? WHERE id=?")) {
            ps.setString(1, c.getDataExpirare() != null ? c.getDataExpirare().toString() : null);
            ps.setString(2, c.getTip());
            ps.setLong(3, c.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override public boolean delete(Long id) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM carduri WHERE id=?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private Card map(ResultSet rs) throws SQLException {
        String d = rs.getString("data_expirare");
        return new Card(rs.getLong("id"), rs.getString("numar"), rs.getLong("cont_id"),
                d == null ? null : LocalDate.parse(d), rs.getString("tip"));
    }
}
