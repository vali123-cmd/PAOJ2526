package ro.banking.dao;

import ro.banking.db.DatabaseConnection;
import ro.banking.model.accounts.*;
import ro.banking.model.enums.StatusCont;
import ro.banking.model.enums.Valuta;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public class ContDAO implements GenericDAO<Cont, Long> {
    private static ContDAO instance;
    private final Connection conn;
    private ContDAO() { this.conn = DatabaseConnection.getInstance().getConnection(); }
    public static synchronized ContDAO getInstance() {
        if (instance == null) instance = new ContDAO();
        return instance;
    }

    @Override public Cont save(Cont c) {
        String sql = "INSERT INTO conturi(iban,client_id,sold,valuta,status,tip,extra) VALUES(?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getIban());
            ps.setLong(2, c.getClientId());
            ps.setBigDecimal(3, c.getSold());
            ps.setString(4, c.getValuta().name());
            ps.setString(5, c.getStatus().name());
            ps.setString(6, c.tip());
            ps.setBigDecimal(7, extra(c));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) c.setId(rs.getLong(1));
            }
            return c;
        } catch (SQLException e) { throw new RuntimeException("save Cont: " + e.getMessage(), e); }
    }

    private BigDecimal extra(Cont c) {
        if (c instanceof ContCurent cc) return cc.getLimitaOverdraft();
        if (c instanceof ContEconomii ce) return ce.getDobandaAnuala();
        return BigDecimal.ZERO;
    }

    @Override public Optional<Cont> findById(Long id) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM conturi WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return Optional.empty();
    }

    public Optional<Cont> findByIban(String iban) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM conturi WHERE iban=?")) {
            ps.setString(1, iban);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return Optional.empty();
    }

    public List<Cont> findByClientId(Long clientId) {
        List<Cont> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM conturi WHERE client_id=?")) {
            ps.setLong(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    @Override public List<Cont> findAll() {
        List<Cont> list = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM conturi ORDER BY sold DESC")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    @Override public boolean update(Cont c) {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE conturi SET sold=?,status=? WHERE id=?")) {
            ps.setBigDecimal(1, c.getSold());
            ps.setString(2, c.getStatus().name());
            ps.setLong(3, c.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override public boolean delete(Long id) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM conturi WHERE id=?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private Cont map(ResultSet rs) throws SQLException {
        String tip = rs.getString("tip");
        Long id = rs.getLong("id");
        String iban = rs.getString("iban");
        Long clientId = rs.getLong("client_id");
        BigDecimal sold = rs.getBigDecimal("sold");
        Valuta v = Valuta.valueOf(rs.getString("valuta"));
        StatusCont s = StatusCont.valueOf(rs.getString("status"));
        BigDecimal extra = rs.getBigDecimal("extra");
        return switch (tip) {
            case "ECONOMII" -> new ContEconomii(id, iban, clientId, sold, v, s, extra);
            default -> new ContCurent(id, iban, clientId, sold, v, s, extra);
        };
    }
}
