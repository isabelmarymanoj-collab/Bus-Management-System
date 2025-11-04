package busmanagement;

import javax.swing.*;
import java.sql.*;

public class AdminDashboard extends JFrame {
    String adminName;

    public AdminDashboard(String name) {
        adminName = name;
        setTitle("Admin Dashboard - " + adminName);
        setSize(600, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);

        JButton addBus = new JButton("Add Bus");
        JButton removeBus = new JButton("Remove Bus");
        JButton updateBus = new JButton("Update Bus");
        JButton verifyPay = new JButton("Verify Payments");
        JButton logout = new JButton("Logout");

        addBus.setBounds(100, 50, 180, 30);
        removeBus.setBounds(100, 100, 180, 30);
        updateBus.setBounds(100, 150, 180, 30);
        verifyPay.setBounds(100, 200, 180, 30);
        logout.setBounds(100, 250, 180, 30);

        add(addBus);
        add(removeBus);
        add(updateBus);
        add(verifyPay);
        add(logout);

        addBus.addActionListener(e -> addNewBus());
        removeBus.addActionListener(e -> removeBus());
        updateBus.addActionListener(e -> updateBus());
        verifyPay.addActionListener(e -> verifyPayments());
        logout.addActionListener(e -> {
            dispose();
            new LoginPage().setVisible(true);
        });
    }

    void addNewBus() {
        try {
            String name = JOptionPane.showInputDialog(this, "Bus Name:");
            String src = JOptionPane.showInputDialog(this, "Source:");
            String dest = JOptionPane.showInputDialog(this, "Destination:");
            int seats = Integer.parseInt(JOptionPane.showInputDialog(this, "Total Seats:"));
            double fare = Double.parseDouble(JOptionPane.showInputDialog(this, "Fare:"));

            Connection con = DBConnection.getConnection();
            PreparedStatement pst = con.prepareStatement("INSERT INTO buses(bus_name,source,destination,seats,fare) VALUES(?,?,?,?,?)");
            pst.setString(1, name);
            pst.setString(2, src);
            pst.setString(3, dest);
            pst.setInt(4, seats);
            pst.setDouble(5, fare);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Bus added successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void removeBus() {
        String id = JOptionPane.showInputDialog(this, "Enter Bus ID to remove:");
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement pst = con.prepareStatement("DELETE FROM buses WHERE id=?");
            pst.setInt(1, Integer.parseInt(id));
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Bus removed successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void updateBus() {
        String id = JOptionPane.showInputDialog(this, "Enter Bus ID to update:");
        String newFare = JOptionPane.showInputDialog(this, "Enter new Fare:");
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement pst = con.prepareStatement("UPDATE buses SET fare=? WHERE id=?");
            pst.setDouble(1, Double.parseDouble(newFare));
            pst.setInt(2, Integer.parseInt(id));
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Bus fare updated!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void verifyPayments() {
        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM bookings WHERE payment_status='Pending'");
            StringBuilder sb = new StringBuilder("Pending Payments:\n");
            while (rs.next()) {
                sb.append("Booking ID: ").append(rs.getInt("id")).append(", User: ")
                        .append(rs.getString("username")).append(", Bus ID: ")
                        .append(rs.getInt("bus_id")).append("\n");
            }
            JOptionPane.showMessageDialog(this, sb.length() == 0 ? "No pending payments" : sb.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
