package trainbooking.dao;

import trainbooking.db.train_booking;
import trainbooking.models.Booking;
import trainbooking.utils.PNRGenerator;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    public Booking bookTicket(int userId, int trainId, String journeyDate,
                              String passengerName, int age, String gender, double fare) {
        String sql = "INSERT INTO bookings (pnr_number, user_id, train_id, journey_date, passenger_name, passenger_age, passenger_gender, seat_number, total_fare) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection conn = train_booking.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            String pnr  = PNRGenerator.generate();
            String seat = generateSeat(conn, trainId);

            ps.setString(1, pnr);
            ps.setInt(2, userId);
            ps.setInt(3, trainId);
            ps.setString(4, journeyDate);
            ps.setString(5, passengerName);
            ps.setInt(6, age);
            ps.setString(7, gender);
            ps.setString(8, seat);
            ps.setDouble(9, fare);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                new TrainDAO().updateAvailableSeats(trainId, -1);
                ResultSet gk = ps.getGeneratedKeys();
                if (gk.next()) {
                    return getBookingById(gk.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("Book ticket error: " + e.getMessage());
        }
        return null;
    }

    public List<Booking> getUserBookings(int userId) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, t.train_number, t.train_name, t.source, t.destination, t.departure_time " +
                     "FROM bookings b JOIN trains t ON b.train_id = t.id " +
                     "WHERE b.user_id = ? ORDER BY b.booking_date DESC";
        try (Connection conn = train_booking.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapBooking(rs, true));
        } catch (SQLException e) {
            System.err.println("Get user bookings error: " + e.getMessage());
        }
        return list;
    }

    public List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, t.train_number, t.train_name, t.source, t.destination, t.departure_time " +
                     "FROM bookings b JOIN trains t ON b.train_id = t.id ORDER BY b.booking_date DESC";
        try (Connection conn = train_booking.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapBooking(rs, true));
        } catch (SQLException e) {
            System.err.println("Get all bookings error: " + e.getMessage());
        }
        return list;
    }

    public boolean cancelBooking(int bookingId, int trainId) {
        String sql = "UPDATE bookings SET status = 'CANCELLED' WHERE id = ?";
        try (Connection conn = train_booking.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            boolean ok = ps.executeUpdate() > 0;
            if (ok) new TrainDAO().updateAvailableSeats(trainId, +1);
            return ok;
        } catch (SQLException e) {
            System.err.println("Cancel booking error: " + e.getMessage());
            return false;
        }
    }

    public Booking getBookingById(int id) {
        String sql = "SELECT b.*, t.train_number, t.train_name, t.source, t.destination, t.departure_time " +
                     "FROM bookings b JOIN trains t ON b.train_id = t.id WHERE b.id = ?";
        try (Connection conn = train_booking.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapBooking(rs, true);
        } catch (SQLException e) {
            System.err.println("Get booking error: " + e.getMessage());
        }
        return null;
    }

    private String generateSeat(Connection conn, int trainId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM bookings WHERE train_id = ? AND status != 'CANCELLED'";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, trainId);
        ResultSet rs = ps.executeQuery();
        int count = rs.next() ? rs.getInt(1) : 0;
        return "S" + (count / 8 + 1) + "/" + (count % 8 + 1);
    }

    private Booking mapBooking(ResultSet rs, boolean includeTrainInfo) throws SQLException {
        Booking b = new Booking();
        b.setId(rs.getInt("id"));
        b.setPnrNumber(rs.getString("pnr_number"));
        b.setUserId(rs.getInt("user_id"));
        b.setTrainId(rs.getInt("train_id"));
        b.setJourneyDate(rs.getString("journey_date"));
        b.setPassengerName(rs.getString("passenger_name"));
        b.setPassengerAge(rs.getInt("passenger_age"));
        b.setPassengerGender(rs.getString("passenger_gender"));
        b.setSeatNumber(rs.getString("seat_number"));
        b.setStatus(rs.getString("status"));
        b.setTotalFare(rs.getDouble("total_fare"));
        b.setBookingDate(rs.getString("booking_date"));
        if (includeTrainInfo) {
            b.setTrainNumber(rs.getString("train_number"));
            b.setTrainName(rs.getString("train_name"));
            b.setSource(rs.getString("source"));
            b.setDestination(rs.getString("destination"));
            b.setDepartureTime(rs.getString("departure_time"));
        }
        return b;
    }
}
