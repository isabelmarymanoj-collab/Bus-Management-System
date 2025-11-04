package busmanagement;
import javax.swing.table.DefaultTableModel;

import javax.swing.*;
import java.awt.event.*;
import java.sql.*;

public class UserDashboard extends JFrame {
    String username;
    JTable table;
    DefaultTableModel model;

    public UserDashboard(String user) {
        username = user;
        setTitle("User Dashboard - " + username);
        setSize(800, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JButton viewBtn = new JButton("View Buses");
        JButton bookBtn = new JButton("Book Ticket");
        JButton cancelBtn = new JButton("Cancel Booking");
        JButton logoutBtn = new JButton("Logout");

        viewBtn.setBounds(50, 50, 150, 30);
        bookBtn.setBounds(220, 50, 150, 30);
        cancelBtn.setBounds(390, 50, 150, 30);
        logoutBtn.setBounds(560, 50, 150, 30);

        add(viewBtn);
        add(bookBtn);
        add(cancelBtn);
        add(logoutBtn);
        setLayout(null);

        viewBtn.addActionListener(e -> showBuses());
        bookBtn.addActionListener(e -> bookBus());
        cancelBtn.addActionListener(e -> cancelBooking());
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginPage().setVisible(true);
        });
    }

    void showBuses() {
        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM buses");
            String[] cols = {"ID", "Bus Name", "Source", "Destination", "Seats", "Fare"};
            model = new javax.swing.table.DefaultTableModel(cols, 0);

            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getInt(5), rs.getDouble(6)});
            }

            JTable table = new JTable(model);
            JOptionPane.showMessageDialog(this, new JScrollPane(table), "Bus Details", JOptionPane.PLAIN_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void bookBus() {
        String id = JOptionPane.showInputDialog(this, "Enter Bus ID:");
        String seats = JOptionPane.showInputDialog(this, "Enter number of seats:");
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement pst = con.prepareStatement("INSERT INTO bookings(username,bus_id,seats_booked,payment_status) VALUES(?,?,?,?)");
            pst.setString(1, username);
            pst.setInt(2, Integer.parseInt(id));
            pst.setInt(3, Integer.parseInt(seats));
            pst.setString(4, "Pending");
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Booking done. Please proceed to payment.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void cancelBooking() {
        String id = JOptionPane.showInputDialog(this, "Enter Booking ID to cancel:");
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement pst = con.prepareStatement("DELETE FROM bookings WHERE id=? AND username=?");
            pst.setInt(1, Integer.parseInt(id));
            pst.setString(2, username);
            int r = pst.executeUpdate();
            if (r > 0)
                JOptionPane.showMessageDialog(this, "Booking canceled!");
            else
                JOptionPane.showMessageDialog(this, "No such booking found!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
}
