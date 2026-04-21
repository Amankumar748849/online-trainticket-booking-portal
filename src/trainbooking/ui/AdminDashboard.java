package trainbooking.ui;

import trainbooking.dao.BookingDAO;
import trainbooking.dao.TrainDAO;
import trainbooking.models.Booking;
import trainbooking.models.Train;
import trainbooking.models.User;
import trainbooking.utils.UITheme;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class AdminDashboard extends JFrame {

    private final User       admin;
    private final TrainDAO   trainDAO   = new TrainDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    // Train management
    private JTable         trainTable;
    private DefaultTableModel trainModel;

    // Booking overview
    private JTable         bookingTable;
    private DefaultTableModel bookingModel;

    // Train form fields
    private JTextField tNum, tName, tSrc, tDest, tDep, tArr, tSeats, tFare;
    private JComboBox<String> tClass;

    public AdminDashboard(User admin) {
        this.admin = admin;
        setTitle("RailWay Express — Admin Panel");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1150, 720);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_DARK);
        setContentPane(root);
        root.add(buildTopBar(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(UITheme.BG_DARK);
        tabs.setForeground(UITheme.TEXT_PRIMARY);
        tabs.setFont(UITheme.FONT_SUBHEAD);
        tabs.addTab("  🚂 Manage Trains  ",    buildTrainPanel());
        tabs.addTab("  📋 All Bookings  ",     buildBookingsPanel());
        root.add(tabs, BorderLayout.CENTER);
        tabs.addChangeListener(e -> { if (tabs.getSelectedIndex() == 1) refreshBookings(); });
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(30, 10, 10));
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, UITheme.ERROR_RED),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)));

        JLabel title = UITheme.label("🚂 RailWay Express — ADMIN", UITheme.FONT_HEADING, UITheme.ERROR_RED);
        bar.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setBackground(new Color(30, 10, 10));
        right.add(UITheme.label("⚙ " + admin.getFullName(), UITheme.FONT_BODY, UITheme.TEXT_PRIMARY));
        UITheme.StyledButton btnLogout = UITheme.dangerButton("Logout");
        btnLogout.setPreferredSize(new Dimension(90, 32));
        btnLogout.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        right.add(btnLogout);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ── TRAIN MANAGEMENT PANEL ───────────────────────────────────────────────
    private JPanel buildTrainPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Form card
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.BG_CARD);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 6, 4, 6);

        String[] lbls = {"Train No", "Name", "From", "To", "Departs", "Arrives", "Seats", "Fare", "Class"};
        int col = 0;
        for (String lbl : lbls) {
            g.gridx = col * 2; g.gridy = 0;
            form.add(UITheme.label(lbl, UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY), g);
            g.gridy = 1;
            switch (lbl) {
                case "Train No":  tNum   = UITheme.styledField(7);  form.add(tNum,   g); break;
                case "Name":      tName  = UITheme.styledField(14); form.add(tName,  g); break;
                case "From":      tSrc   = UITheme.styledField(9);  form.add(tSrc,   g); break;
                case "To":        tDest  = UITheme.styledField(9);  form.add(tDest,  g); break;
                case "Departs":   tDep   = UITheme.styledField(7);  tDep.setToolTipText("HH:mm:ss"); form.add(tDep,   g); break;
                case "Arrives":   tArr   = UITheme.styledField(7);  tArr.setToolTipText("HH:mm:ss"); form.add(tArr,   g); break;
                case "Seats":     tSeats = UITheme.styledField(6);  form.add(tSeats, g); break;
                case "Fare":      tFare  = UITheme.styledField(7);  form.add(tFare,  g); break;
                case "Class":
                    tClass = new JComboBox<>(new String[]{"Sleeper","AC_3Tier","AC_2Tier","AC_1Tier","General"});
                    tClass.setBackground(UITheme.BG_PANEL); tClass.setForeground(UITheme.TEXT_PRIMARY);
                    tClass.setFont(UITheme.FONT_BODY);
                    form.add(tClass, g); break;
            }
            col++;
        }

        // Action buttons row
        g.gridy = 2; g.gridx = 0; g.gridwidth = 2; g.insets = new Insets(12, 6, 0, 6);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setBackground(UITheme.BG_CARD);

        UITheme.StyledButton btnAdd  = UITheme.primaryButton("+ Add Train");
        UITheme.StyledButton btnEdit = UITheme.secondaryButton("✎ Update");
        UITheme.StyledButton btnDel  = UITheme.dangerButton("✕ Delete");
        UITheme.StyledButton btnClr  = UITheme.secondaryButton("Clear");

        btnAdd.addActionListener(e  -> doAddTrain());
        btnEdit.addActionListener(e -> doUpdateTrain());
        btnDel.addActionListener(e  -> doDeleteTrain());
        btnClr.addActionListener(e  -> clearForm());

        btnRow.add(btnAdd); btnRow.add(btnEdit); btnRow.add(btnDel); btnRow.add(btnClr);
        form.add(btnRow, g);
        panel.add(form, BorderLayout.NORTH);

        // Train table
        String[] cols = {"ID", "No.", "Name", "From", "To", "Departs", "Arrives", "Seats", "Avail", "Fare", "Class"};
        trainModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        trainTable = styledTable(trainModel);
        trainTable.getColumnModel().getColumn(0).setMaxWidth(40);
        trainTable.getSelectionModel().addListSelectionListener(e -> fillFormFromSelection());

        panel.add(styledScroll(trainTable), BorderLayout.CENTER);
        refreshTrains();
        return panel;
    }

    // ── ALL BOOKINGS PANEL ───────────────────────────────────────────────────
    private JPanel buildBookingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel hdr = UITheme.label("All Bookings", UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY);
        panel.add(hdr, BorderLayout.NORTH);

        String[] cols = {"PNR", "User ID", "Train", "Route", "Date", "Passenger", "Seat", "Fare", "Status", "Booked On"};
        bookingModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        bookingTable = styledTable(bookingModel);
        panel.add(styledScroll(bookingTable), BorderLayout.CENTER);

        UITheme.StyledButton refresh = UITheme.secondaryButton("↻  Refresh");
        refresh.addActionListener(e -> refreshBookings());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.setBackground(UITheme.BG_DARK);
        south.add(refresh);
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    // ── ACTIONS ──────────────────────────────────────────────────────────────
    private void doAddTrain() {
        Train t = buildTrainFromForm();
        if (t == null) return;
        if (trainDAO.addTrain(t)) {
            JOptionPane.showMessageDialog(this, "Train added successfully!"); clearForm(); refreshTrains();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add train (duplicate number?).", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doUpdateTrain() {
        int row = trainTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a train to update."); return; }
        Train t = buildTrainFromForm();
        if (t == null) return;
        t.setId(Integer.parseInt(trainModel.getValueAt(row, 0).toString()));
        t.setAvailableSeats(Integer.parseInt(trainModel.getValueAt(row, 8).toString()));
        if (trainDAO.updateTrain(t)) {
            JOptionPane.showMessageDialog(this, "Train updated!"); refreshTrains();
        } else {
            JOptionPane.showMessageDialog(this, "Update failed.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doDeleteTrain() {
        int row = trainTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a train to delete."); return; }
        int id = Integer.parseInt(trainModel.getValueAt(row, 0).toString());
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this train permanently?", "Confirm", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            if (trainDAO.deleteTrain(id)) { refreshTrains(); clearForm(); }
            else JOptionPane.showMessageDialog(this, "Delete failed (bookings may exist).", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Train buildTrainFromForm() {
        try {
            Train t = new Train();
            t.setTrainNumber(tNum.getText().trim());
            t.setTrainName(tName.getText().trim());
            t.setSource(tSrc.getText().trim());
            t.setDestination(tDest.getText().trim());
            t.setDepartureTime(tDep.getText().trim());
            t.setArrivalTime(tArr.getText().trim());
            t.setTotalSeats(Integer.parseInt(tSeats.getText().trim()));
            t.setFare(Double.parseDouble(tFare.getText().trim()));
            t.setTrainClass((String) tClass.getSelectedItem());
            if (t.getTrainNumber().isEmpty() || t.getTrainName().isEmpty()) throw new IllegalArgumentException();
            return t;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Fill all fields correctly.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void fillFormFromSelection() {
        int row = trainTable.getSelectedRow();
        if (row < 0) return;
        tNum.setText(trainModel.getValueAt(row, 1).toString());
        tName.setText(trainModel.getValueAt(row, 2).toString());
        tSrc.setText(trainModel.getValueAt(row, 3).toString());
        tDest.setText(trainModel.getValueAt(row, 4).toString());
        tDep.setText(trainModel.getValueAt(row, 5).toString());
        tArr.setText(trainModel.getValueAt(row, 6).toString());
        tSeats.setText(trainModel.getValueAt(row, 7).toString());
        tFare.setText(trainModel.getValueAt(row, 9).toString());
        tClass.setSelectedItem(trainModel.getValueAt(row, 10).toString());
    }

    private void clearForm() {
        for (JTextField f : new JTextField[]{tNum, tName, tSrc, tDest, tDep, tArr, tSeats, tFare}) f.setText("");
        trainTable.clearSelection();
    }

    private void refreshTrains() {
        trainModel.setRowCount(0);
        for (Train t : trainDAO.getAllTrains()) {
            trainModel.addRow(new Object[]{
                t.getId(), t.getTrainNumber(), t.getTrainName(),
                t.getSource(), t.getDestination(), t.getDepartureTime(),
                t.getArrivalTime(), t.getTotalSeats(), t.getAvailableSeats(),
                String.format("%.2f", t.getFare()), t.getTrainClass()
            });
        }
    }

    private void refreshBookings() {
        bookingModel.setRowCount(0);
        for (Booking b : bookingDAO.getAllBookings()) {
            bookingModel.addRow(new Object[]{
                b.getPnrNumber(), b.getUserId(),
                "[" + b.getTrainNumber() + "] " + b.getTrainName(),
                b.getSource() + " → " + b.getDestination(),
                b.getJourneyDate(), b.getPassengerName(),
                b.getSeatNumber(), String.format("%.2f", b.getTotalFare()),
                b.getStatus(), b.getBookingDate()
            });
        }
    }

    // ── HELPERS ──────────────────────────────────────────────────────────────
    private JTable styledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setBackground(UITheme.BG_PANEL); table.setForeground(UITheme.TEXT_PRIMARY);
        table.setFont(UITheme.FONT_BODY); table.setRowHeight(28);
        table.setGridColor(UITheme.BORDER_COLOR);
        table.setSelectionBackground(UITheme.ACCENT_ORANGE);
        table.setSelectionForeground(Color.BLACK);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setBackground(UITheme.BG_CARD);
        table.getTableHeader().setForeground(UITheme.ACCENT_TEAL);
        table.getTableHeader().setFont(UITheme.FONT_SUBHEAD);
        return table;
    }

    private JScrollPane styledScroll(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(UITheme.BG_PANEL);
        sp.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));
        return sp;
    }
}
