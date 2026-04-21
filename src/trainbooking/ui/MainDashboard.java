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
import java.awt.event.*;
import java.util.List;

public class MainDashboard extends JFrame {

    private final User        currentUser;
    private final TrainDAO    trainDAO   = new TrainDAO();
    private final BookingDAO  bookingDAO = new BookingDAO();

    // Search panel
    private JTextField   srcField, destField, dateField;
    private JTable       trainTable;
    private DefaultTableModel trainModel;

    // Bookings panel
    private JTable       bookingTable;
    private DefaultTableModel bookingModel;

    private JTabbedPane  tabs;

    public MainDashboard(User user) {
        this.currentUser = user;
        setTitle("RailWay Express — Welcome, " + user.getFullName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 700);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(UITheme.BG_DARK);
        setContentPane(root);

        root.add(buildTopBar(), BorderLayout.NORTH);

        tabs = new JTabbedPane();
        tabs.setBackground(UITheme.BG_DARK);
        tabs.setForeground(UITheme.TEXT_PRIMARY);
        tabs.setFont(UITheme.FONT_SUBHEAD);
        tabs.addTab("  🔍 Search Trains  ",  buildSearchPanel());
        tabs.addTab("  🎫 My Bookings  ",    buildBookingsPanel());
        root.add(tabs, BorderLayout.CENTER);

        tabs.addChangeListener(e -> { if (tabs.getSelectedIndex() == 1) refreshBookings(); });
    }

    // ── TOP BAR ──────────────────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.BG_CARD);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, UITheme.ACCENT_ORANGE),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)));

        JLabel title = UITheme.label("🚂 RailWay Express", UITheme.FONT_HEADING, UITheme.ACCENT_ORANGE);
        bar.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setBackground(UITheme.BG_CARD);
        right.add(UITheme.label("👤 " + currentUser.getFullName(), UITheme.FONT_BODY, UITheme.TEXT_PRIMARY));

        UITheme.StyledButton btnLogout = UITheme.dangerButton("Logout");
        btnLogout.setPreferredSize(new Dimension(90, 32));
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        right.add(btnLogout);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ── SEARCH PANEL ─────────────────────────────────────────────────────────
    private JPanel buildSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(UITheme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Search form card
        JPanel card = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 12));
        card.setBackground(UITheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        card.add(UITheme.label("FROM:", UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY));
        srcField  = UITheme.styledField(14); srcField.setToolTipText("e.g. Delhi");
        card.add(srcField);

        card.add(UITheme.label("TO:", UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY));
        destField = UITheme.styledField(14); destField.setToolTipText("e.g. Mumbai");
        card.add(destField);

        card.add(UITheme.label("DATE:", UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY));
        dateField = UITheme.styledField(10);
        String today = java.time.LocalDate.now().toString();
        dateField.setText(today); dateField.setToolTipText("YYYY-MM-DD");
        card.add(dateField);

        UITheme.StyledButton btnSearch = UITheme.primaryButton("  SEARCH  ");
        btnSearch.addActionListener(e -> doSearch());
        card.add(btnSearch);

        UITheme.StyledButton btnAll = UITheme.secondaryButton("All Trains");
        btnAll.addActionListener(e -> loadAllTrains());
        card.add(btnAll);

        panel.add(card, BorderLayout.NORTH);

        // Results table
        String[] cols = {"#", "Train No.", "Train Name", "From", "To", "Departs", "Arrives", "Seats", "Fare (₹)", "Class"};
        trainModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        trainTable = styledTable(trainModel);
        trainTable.getColumnModel().getColumn(0).setMaxWidth(40);

        JScrollPane scroll = styledScroll(trainTable);
        panel.add(scroll, BorderLayout.CENTER);

        // Book button
        UITheme.StyledButton btnBook = UITheme.primaryButton("🎫  BOOK SELECTED TRAIN");
        btnBook.setPreferredSize(new Dimension(260, 42));
        btnBook.addActionListener(e -> doBooking());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.setBackground(UITheme.BG_DARK);
        south.add(btnBook);
        panel.add(south, BorderLayout.SOUTH);

        loadAllTrains();
        return panel;
    }

    // ── BOOKINGS PANEL ───────────────────────────────────────────────────────
    private JPanel buildBookingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(UITheme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel hdr = UITheme.label("My Ticket History", UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY);
        panel.add(hdr, BorderLayout.NORTH);

        String[] cols = {"PNR", "Train", "Route", "Journey Date", "Passenger", "Seat", "Fare (₹)", "Status"};
        bookingModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        bookingTable = styledTable(bookingModel);
        panel.add(styledScroll(bookingTable), BorderLayout.CENTER);

        UITheme.StyledButton btnCancel = UITheme.dangerButton("❌  Cancel Selected");
        btnCancel.addActionListener(e -> doCancel());
        UITheme.StyledButton btnRefresh = UITheme.secondaryButton("↻  Refresh");
        btnRefresh.addActionListener(e -> refreshBookings());

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        south.setBackground(UITheme.BG_DARK);
        south.add(btnRefresh); south.add(btnCancel);
        panel.add(south, BorderLayout.SOUTH);

        refreshBookings();
        return panel;
    }

    // ── ACTIONS ──────────────────────────────────────────────────────────────
    private void doSearch() {
        String src  = srcField.getText().trim();
        String dest = destField.getText().trim();
        if (src.isEmpty() || dest.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter source and destination."); return; }
        List<Train> trains = trainDAO.searchTrains(src, dest);
        populateTrainTable(trains);
        if (trains.isEmpty()) JOptionPane.showMessageDialog(this, "No trains found for this route.", "No Results", JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadAllTrains() {
        populateTrainTable(trainDAO.getAllTrains());
    }

    private void populateTrainTable(List<Train> trains) {
        trainModel.setRowCount(0);
        int i = 1;
        for (Train t : trains) {
            trainModel.addRow(new Object[]{
                i++, t.getTrainNumber(), t.getTrainName(),
                t.getSource(), t.getDestination(),
                t.getDepartureTime(), t.getArrivalTime(),
                t.getAvailableSeats(), String.format("%.2f", t.getFare()), t.getTrainClass()
            });
        }
    }

    private void doBooking() {
        int row = trainTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Please select a train first."); return; }
        String trainNo = trainModel.getValueAt(row, 1).toString();
        List<Train> all = trainDAO.getAllTrains();
        Train selected = all.stream().filter(t -> t.getTrainNumber().equals(trainNo)).findFirst().orElse(null);
        if (selected == null) return;
        new BookingDialog(this, currentUser, selected, dateField.getText().trim(), bookingDAO, () -> {
            loadAllTrains(); tabs.setSelectedIndex(1);
        }).setVisible(true);
    }

    private void refreshBookings() {
        List<Booking> list = bookingDAO.getUserBookings(currentUser.getId());
        bookingModel.setRowCount(0);
        for (Booking b : list) {
            bookingModel.addRow(new Object[]{
                b.getPnrNumber(),
                "[" + b.getTrainNumber() + "] " + b.getTrainName(),
                b.getSource() + " → " + b.getDestination(),
                b.getJourneyDate(),
                b.getPassengerName() + " (" + b.getPassengerAge() + ")",
                b.getSeatNumber(),
                String.format("%.2f", b.getTotalFare()),
                b.getStatus()
            });
        }
        colorizeStatusColumn(bookingTable, 7);
    }

    private void doCancel() {
        int row = bookingTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a booking to cancel."); return; }
        String status = bookingModel.getValueAt(row, 7).toString();
        if ("CANCELLED".equals(status)) { JOptionPane.showMessageDialog(this, "Already cancelled."); return; }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Cancel booking " + bookingModel.getValueAt(row, 0) + "?",
            "Confirm Cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        // Find bookingId — retrieve from DAO by PNR
        String pnr = bookingModel.getValueAt(row, 0).toString();
        List<Booking> list = bookingDAO.getUserBookings(currentUser.getId());
        Booking target = list.stream().filter(b -> b.getPnrNumber().equals(pnr)).findFirst().orElse(null);
        if (target != null && bookingDAO.cancelBooking(target.getId(), target.getTrainId())) {
            JOptionPane.showMessageDialog(this, "Booking cancelled successfully.");
            refreshBookings();
        } else {
            JOptionPane.showMessageDialog(this, "Cancellation failed.");
        }
    }

    // ── HELPERS ──────────────────────────────────────────────────────────────
    private JTable styledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setBackground(UITheme.BG_PANEL);
        table.setForeground(UITheme.TEXT_PRIMARY);
        table.setFont(UITheme.FONT_BODY);
        table.setRowHeight(30);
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

    private void colorizeStatusColumn(JTable table, int col) {
        table.getColumnModel().getColumn(col).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                String s = v == null ? "" : v.toString();
                if (!sel) {
                    switch (s) {
                        case "CONFIRMED": setForeground(UITheme.SUCCESS_GREEN); break;
                        case "CANCELLED": setForeground(UITheme.ERROR_RED);    break;
                        default:          setForeground(UITheme.WARNING_YELLOW);
                    }
                }
                return this;
            }
        });
    }
}
