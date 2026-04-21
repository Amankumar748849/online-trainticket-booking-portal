package trainbooking.ui;

import trainbooking.dao.BookingDAO;
import trainbooking.models.Booking;
import trainbooking.models.Train;
import trainbooking.models.User;
import trainbooking.utils.UITheme;

import javax.swing.*;
import java.awt.*;

public class BookingDialog extends JDialog {

    private final User       user;
    private final Train      train;
    private final BookingDAO bookingDAO;
    private final String     journeyDate;
    private final Runnable   onSuccess;

    private JTextField     nameField;
    private JTextField     ageField;
    private JComboBox<String> genderBox;

    public BookingDialog(Frame parent, User user, Train train,
                         String journeyDate, BookingDAO bookingDAO, Runnable onSuccess) {
        super(parent, "Book Ticket", true);
        this.user        = user;
        this.train       = train;
        this.journeyDate = journeyDate;
        this.bookingDAO  = bookingDAO;
        this.onSuccess   = onSuccess;
        setSize(480, 480);
        setLocationRelativeTo(parent);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_DARK);
        setContentPane(root);

        // ── Train Info Header ────────────────────────────────────────────────
        JPanel info = new JPanel(new GridLayout(3, 1, 4, 4));
        info.setBackground(UITheme.BG_CARD);
        info.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, UITheme.ACCENT_ORANGE),
            BorderFactory.createEmptyBorder(14, 20, 14, 20)));

        info.add(UITheme.label("🚂 " + train.getTrainName() + "  [" + train.getTrainNumber() + "]", UITheme.FONT_HEADING, UITheme.ACCENT_ORANGE));
        info.add(UITheme.label(train.getSource() + "  →  " + train.getDestination() +
                "   |   Departs: " + train.getDepartureTime(), UITheme.FONT_BODY, UITheme.TEXT_PRIMARY));
        info.add(UITheme.label("Class: " + train.getTrainClass() +
                "   |   Fare: ₹" + String.format("%.2f", train.getFare()) +
                "   |   Seats Available: " + train.getAvailableSeats(), UITheme.FONT_BODY, UITheme.ACCENT_TEAL));
        root.add(info, BorderLayout.NORTH);

        // ── Passenger Form ───────────────────────────────────────────────────
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.BG_DARK);
        form.setBorder(BorderFactory.createEmptyBorder(25, 40, 10, 40));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.gridwidth = 2;
        g.insets = new Insets(6, 0, 4, 0);

        g.gridy = 0;
        form.add(UITheme.label("Passenger Name", UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY), g);
        g.gridy = 1;
        nameField = UITheme.styledField(25);
        nameField.setText(user.getFullName());
        form.add(nameField, g);

        g.gridy = 2; g.gridwidth = 1;
        form.add(UITheme.label("Age", UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY), g);
        g.gridx = 1;
        form.add(UITheme.label("Gender", UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY), g);

        g.gridy = 3; g.gridx = 0;
        ageField = UITheme.styledField(8);
        form.add(ageField, g);

        g.gridx = 1;
        genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        genderBox.setBackground(UITheme.BG_PANEL);
        genderBox.setForeground(UITheme.TEXT_PRIMARY);
        genderBox.setFont(UITheme.FONT_BODY);
        form.add(genderBox, g);

        g.gridy = 4; g.gridx = 0; g.gridwidth = 2;
        g.insets = new Insets(10, 0, 4, 0);
        form.add(UITheme.label("Journey Date", UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY), g);
        g.gridy = 5;
        JTextField dateDisplay = UITheme.styledField(25);
        dateDisplay.setText(journeyDate.isEmpty() ? java.time.LocalDate.now().toString() : journeyDate);
        dateDisplay.setEditable(false);
        form.add(dateDisplay, g);

        root.add(form, BorderLayout.CENTER);

        // ── Buttons ──────────────────────────────────────────────────────────
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        btns.setBackground(UITheme.BG_DARK);

        UITheme.StyledButton btnConfirm = UITheme.primaryButton("✔  CONFIRM BOOKING");
        btnConfirm.setPreferredSize(new Dimension(200, 42));
        btnConfirm.addActionListener(e -> doConfirm(dateDisplay.getText()));

        UITheme.StyledButton btnCancel = UITheme.dangerButton("Cancel");
        btnCancel.setPreferredSize(new Dimension(100, 42));
        btnCancel.addActionListener(e -> dispose());

        btns.add(btnConfirm);
        btns.add(btnCancel);
        root.add(btns, BorderLayout.SOUTH);
    }

    private void doConfirm(String date) {
        String name   = nameField.getText().trim();
        String ageStr = ageField.getText().trim();
        String gender = (String) genderBox.getSelectedItem();

        if (name.isEmpty() || ageStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields."); return;
        }
        int age;
        try { age = Integer.parseInt(ageStr); }
        catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Age must be a number."); return;
        }
        if (age < 1 || age > 120) {
            JOptionPane.showMessageDialog(this, "Enter a valid age."); return;
        }

        Booking b = bookingDAO.bookTicket(user.getId(), train.getId(), date, name, age, gender, train.getFare());
        if (b != null) {
            dispose();
            showConfirmation(b);
            onSuccess.run();
        } else {
            JOptionPane.showMessageDialog(this, "Booking failed. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showConfirmation(Booking b) {
        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
        panel.setBackground(UITheme.BG_CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        panel.add(UITheme.label("✅  Booking Confirmed!", UITheme.FONT_HEADING, UITheme.SUCCESS_GREEN));
        panel.add(UITheme.label("PNR: " + b.getPnrNumber(), UITheme.FONT_MONO, UITheme.ACCENT_ORANGE));
        panel.add(UITheme.label("Train: " + b.getTrainName() + " [" + b.getTrainNumber() + "]", UITheme.FONT_BODY, UITheme.TEXT_PRIMARY));
        panel.add(UITheme.label("Route: " + b.getSource() + " → " + b.getDestination(), UITheme.FONT_BODY, UITheme.TEXT_PRIMARY));
        panel.add(UITheme.label("Passenger: " + b.getPassengerName(), UITheme.FONT_BODY, UITheme.TEXT_PRIMARY));
        panel.add(UITheme.label("Seat: " + b.getSeatNumber(), UITheme.FONT_BODY, UITheme.ACCENT_TEAL));
        panel.add(UITheme.label("Fare Paid: ₹" + String.format("%.2f", b.getTotalFare()), UITheme.FONT_BODY, UITheme.TEXT_PRIMARY));

        JOptionPane.showMessageDialog(getOwner(), panel, "Booking Confirmed", JOptionPane.PLAIN_MESSAGE);
    }
}
