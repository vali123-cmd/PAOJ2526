package ro.banking.dao;

import ro.banking.db.DatabaseConnection;
import ro.banking.model.Tranzactie;
import ro.banking.model.enums.TipTranzactie;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class TranzactieDAO implements GenericDAO<Tranzactie, Long> {
    private static TranzactieDAO instance;
    private final Connection conn;
    private TranzactieDAO() { this.conn = DatabaseConnection.getInstance().getConnection(); }
    public static synchronized TranzactieDAO getInstance() {
        if (instance == null) instance = new TranzactieDAO();
        return instance;
    }

    @Override public Tranzactie save(Tranzactie t) {
        String sql = "INSERT INTO tranzactii(cont_sursa_id,cont_destinatie_id,suma,tip,timestamp,descriere) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (t.getContSursaId() != null) ps.setLong(1, t.getContSursaId()); else ps.setNull(1, Types.INTEGER);
            if (t.getContDestinatieId() != null) ps.setLong(2, t.getContDestinatieId()); else ps.setNull(2, Types.INTEGER);
            ps.setBigDecimal(3, t.getSuma());
            ps.setString(4, t.getTip().name());
            ps.setString(5, t.getTimestamp().toString());
            ps.setString(6, t.getDescriere());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) t.setId(rs.getLong(1));
            }
            return t;
        } catch (SQLException e) { throw new RuntimeException("save Tranzactie: " + e.getMessage(), e); }
    }

    @Override public Optional<Tranzactie> findById(Long id) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM tranzactii WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return Optional.empty();
    }

    @Override public List<Tranzactie> findAll() {
        List<Tranzactie> list = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM tranzactii ORDER BY timestamp DESC")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public List<Tranzactie> findByTip(TipTranzactie tip) {
        List<Tranzactie> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM tranzactii WHERE tip=? ORDER BY timestamp DESC")) {
            ps.setString(1, tip.name());
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    @Override public boolean update(Tranzactie t) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE tranzactii SET descriere=? WHERE id=?")) {
            ps.setString(1, t.getDescriere());
            ps.setLong(2, t.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override public boolean delete(Long id) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM tranzactii WHERE id=?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private Tranzactie map(ResultSet rs) throws SQLException {
        long src = rs.getLong("cont_sursa_id"); Long sursa = rs.wasNull() ? null : src;
        long dst = rs.getLong("cont_destinatie_id"); Long dest = rs.wasNull() ? null : dst;
        return new Tranzactie(
                rs.getLong("id"), sursa, dest, rs.getBigDecimal("suma"),
                TipTranzactie.valueOf(rs.getString("tip")),
                LocalDateTime.parse(rs.getString("timestamp")),
                rs.getString("descriere"));
    }
}
