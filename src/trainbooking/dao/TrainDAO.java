package trainbooking.dao;

import trainbooking.db.train_booking;
import trainbooking.models.Train;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TrainDAO {

    public List<Train> searchTrains(String source, String destination) {
        List<Train> trains = new ArrayList<>();
        String sql = "SELECT * FROM trains WHERE LOWER(source) = LOWER(?) AND LOWER(destination) = LOWER(?) AND available_seats > 0";
        try (Connection conn = train_booking.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, source.trim());
            ps.setString(2, destination.trim());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                trains.add(mapTrain(rs));
            }
        } catch (SQLException e) {
            System.err.println("Search trains error: " + e.getMessage());
        }
        return trains;
    }

    public List<Train> getAllTrains() {
        List<Train> trains = new ArrayList<>();
        String sql = "SELECT * FROM trains ORDER BY train_number";
        try (Connection conn = train_booking.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                trains.add(mapTrain(rs));
            }
        } catch (SQLException e) {
            System.err.println("Get all trains error: " + e.getMessage());
        }
        return trains;
    }

    public Train getTrainById(int id) {
        String sql = "SELECT * FROM trains WHERE id = ?";
        try (Connection conn = train_booking.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapTrain(rs);
        } catch (SQLException e) {
            System.err.println("Get train error: " + e.getMessage());
        }
        return null;
    }

    public boolean addTrain(Train train) {
        String sql = "INSERT INTO trains (train_number, train_name, source, destination, departure_time, arrival_time, total_seats, available_seats, fare, train_class) VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = train_booking.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, train.getTrainNumber());
            ps.setString(2, train.getTrainName());
            ps.setString(3, train.getSource());
            ps.setString(4, train.getDestination());
            ps.setString(5, train.getDepartureTime());
            ps.setString(6, train.getArrivalTime());
            ps.setInt(7, train.getTotalSeats());
            ps.setInt(8, train.getTotalSeats());
            ps.setDouble(9, train.getFare());
            ps.setString(10, train.getTrainClass());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Add train error: " + e.getMessage());
            return false;
        }
    }

    public boolean updateTrain(Train train) {
        String sql = "UPDATE trains SET train_name=?, source=?, destination=?, departure_time=?, arrival_time=?, total_seats=?, available_seats=?, fare=?, train_class=? WHERE id=?";
        try (Connection conn = train_booking.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, train.getTrainName());
            ps.setString(2, train.getSource());
            ps.setString(3, train.getDestination());
            ps.setString(4, train.getDepartureTime());
            ps.setString(5, train.getArrivalTime());
            ps.setInt(6, train.getTotalSeats());
            ps.setInt(7, train.getAvailableSeats());
            ps.setDouble(8, train.getFare());
            ps.setString(9, train.getTrainClass());
            ps.setInt(10, train.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update train error: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteTrain(int id) {
        String sql = "DELETE FROM trains WHERE id = ?";
        try (Connection conn = train_booking.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Delete train error: " + e.getMessage());
            return false;
        }
    }

    public boolean updateAvailableSeats(int trainId, int delta) {
        String sql = "UPDATE trains SET available_seats = available_seats + ? WHERE id = ?";
        try (Connection conn = train_booking.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setInt(2, trainId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    private Train mapTrain(ResultSet rs) throws SQLException {
        Train t = new Train();
        t.setId(rs.getInt("id"));
        t.setTrainNumber(rs.getString("train_number"));
        t.setTrainName(rs.getString("train_name"));
        t.setSource(rs.getString("source"));
        t.setDestination(rs.getString("destination"));
        t.setDepartureTime(rs.getString("departure_time"));
        t.setArrivalTime(rs.getString("arrival_time"));
        t.setTotalSeats(rs.getInt("total_seats"));
        t.setAvailableSeats(rs.getInt("available_seats"));
        t.setFare(rs.getDouble("fare"));
        t.setTrainClass(rs.getString("train_class"));
        return t;
    }
}
