package com.routemate.ui;

import com.routemate.dao.UserDAO;
import com.routemate.model.*;
import com.routemate.service.BookingService;
import com.routemate.service.RideService;
import com.routemate.util.ReportExporter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class AdminDashboardFrame extends JFrame {
    private final UserDAO userDAO = new UserDAO();
    private final RideService rideService = new RideService();
    private final BookingService bookingService = new BookingService();

    private final CardLayout adminLayout = new CardLayout();
    private final JPanel adminContainer = new JPanel(adminLayout);
    private final List<JButton> navBtns = new ArrayList<>();

    private final DefaultTableModel usersModel = new DefaultTableModel(
            new String[]{"ID", "Name", "Email", "Mobile", "Role"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable usersTable = new JTable(usersModel);

    private final DefaultTableModel ridesModel = new DefaultTableModel(
            new String[]{"ID", "Driver", "Route", "Seats", "INR"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable ridesTable = new JTable(ridesModel);

    private final DefaultTableModel bookingsModel = new DefaultTableModel(
            new String[]{"ID", "Ride", "Passenger", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable bookingsTable = new JTable(bookingsModel);

    private final DefaultTableModel reportsModel = new DefaultTableModel(
            new String[]{"ID", "Reporter", "Reported", "Reason", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable reportsTable = new JTable(reportsModel);

    public AdminDashboardFrame(Admin admin) {
        setTitle(admin.getDashboardTitle());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setPreferredSize(new Dimension(UITheme.PHONE_WIDTH, UITheme.PHONE_HEIGHT));
        root.setBackground(UITheme.BG_CANVAS);
        root.add(buildTopNav(admin), BorderLayout.NORTH);

        adminContainer.setBackground(UITheme.BG_CANVAS);
        adminContainer.add(wrapTable("Registered Users", usersTable, deleteUserBtn()), "USERS");
        adminContainer.add(wrapTable("All Campus Rides", ridesTable, ridesActionBar()), "RIDES");
        adminContainer.add(wrapTable("All Bookings", bookingsTable, exportBookingsBtn()), "BOOKINGS");
        adminContainer.add(wrapTable("Safety Reports", reportsTable, resolveReportBtn()), "REPORTS");
        root.add(adminContainer, BorderLayout.CENTER);

        setContentPane(root);
        pack();
        setLocationRelativeTo(null);

        select("USERS", 0);
        loadAll();
    }

    private JPanel buildTopNav(Admin admin) {
        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setBackground(UITheme.BG_RAIL);
        top.setBorder(new EmptyBorder(12, 12, 10, 12));

        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false);
        JLabel title = new JLabel("RouteMate Admin");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_WHITE);

        JButton outBtn = UITheme.dangerButton("Sign Out");
        outBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        hdr.add(title, BorderLayout.WEST);
        hdr.add(outBtn, BorderLayout.EAST);

        JPanel tabs = new JPanel(new GridLayout(1, 4, 6, 0));
        tabs.setOpaque(false);
        String[] names = {"Users", "Rides", "Bookings", "Reports"};
        String[] keys = {"USERS", "RIDES", "BOOKINGS", "REPORTS"};
        for (int i = 0; i < names.length; i++) {
            final int idx = i;
            final String k = keys[i];
            JButton b = new JButton(names[i]) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(getBackground());
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            b.setFont(UITheme.FONT_SMALL);
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setOpaque(false);
            b.setBorder(new EmptyBorder(7, 4, 7, 4));
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.addActionListener(e -> select(k, idx));
            navBtns.add(b);
            tabs.add(b);
        }

        top.add(hdr, BorderLayout.NORTH);
        top.add(tabs, BorderLayout.SOUTH);
        return top;
    }

    private void select(String key, int idx) {
        adminLayout.show(adminContainer, key);
        for (int i = 0; i < navBtns.size(); i++) {
            JButton b = navBtns.get(i);
            b.setBackground(i == idx ? UITheme.ACCENT_BLUE : UITheme.BG_CARD);
            b.setForeground(i == idx ? UITheme.TEXT_WHITE : UITheme.TEXT_GRAY);
            b.repaint();
        }
    }

    private JPanel wrapTable(String titleText, JTable table, JComponent bottomBar) {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(UITheme.BG_CANVAS);
        p.setBorder(new EmptyBorder(4, 14, 14, 14));

        JPanel card = UITheme.curvedCard(22);
        card.setLayout(new BorderLayout(0, 10));

        JLabel t = new JLabel(titleText);
        t.setFont(UITheme.FONT_TITLE);
        t.setForeground(UITheme.TEXT_WHITE);
        card.add(t, BorderLayout.NORTH);
        card.add(UITheme.createRoundedTableWrapper(table), BorderLayout.CENTER);
        card.add(bottomBar, BorderLayout.SOUTH);

        p.add(card, BorderLayout.CENTER);
        return p;
    }

    private JComponent deleteUserBtn() {
        JButton b = UITheme.dangerButton("Delete Student");
        b.addActionListener(e -> {
            int r = usersTable.getSelectedRow();
            if (r < 0) return;
            int id = (int) usersModel.getValueAt(r, 0);
            if ("ADMIN".equals(usersModel.getValueAt(r, 4).toString())) {
                JOptionPane.showMessageDialog(this, "Cannot delete Admin.");
                return;
            }
            userDAO.deleteById(id);
            loadAll();
        });
        return b;
    }

    private JComponent ridesActionBar() {
        JPanel row = new JPanel(new GridLayout(1, 2, 8, 0));
        row.setOpaque(false);
        JButton csvBtn = UITheme.lightButton("Export .CSV");
        JButton delBtn = UITheme.dangerButton("Remove Ride");
        csvBtn.addActionListener(e -> {
            try {
                File f = ReportExporter.exportRidesToCsv(rideService.getAllRides(), new File("routemate_rides_report.csv"));
                JOptionPane.showMessageDialog(this, "Exported: " + f.getAbsolutePath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });
        delBtn.addActionListener(e -> {
            int r = ridesTable.getSelectedRow();
            if (r < 0) return;
            rideService.deleteRide((int) ridesModel.getValueAt(r, 0));
            loadAll();
        });
        row.add(csvBtn);
        row.add(delBtn);
        return row;
    }

    private JComponent exportBookingsBtn() {
        JButton b = UITheme.lightButton("Export .TXT");
        b.addActionListener(e -> {
            try {
                File f = ReportExporter.exportBookingsToTxt(bookingService.getAllBookings(), new File("routemate_all_bookings.txt"));
                JOptionPane.showMessageDialog(this, "Exported: " + f.getAbsolutePath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });
        return b;
    }

    private JComponent resolveReportBtn() {
        JButton b = UITheme.primaryButton("Resolve Report");
        b.addActionListener(e -> {
            int r = reportsTable.getSelectedRow();
            if (r < 0) return;
            bookingService.resolveReport((int) reportsModel.getValueAt(r, 0));
            loadAll();
        });
        return b;
    }

    private void loadAll() {
        usersModel.setRowCount(0);
        for (User u : userDAO.findAll()) {
            usersModel.addRow(new Object[]{u.getId(), u.getName(), u.getEmail(), u.getPhone(), u.getRole()});
        }
        ridesModel.setRowCount(0);
        for (Ride r : rideService.getAllRides()) {
            ridesModel.addRow(new Object[]{
                    r.getRideId(), r.getDriverName(), r.getPickup() + " -> " + r.getDestination(),
                    r.getAvailableSeats() + "/" + r.getTotalSeats(), r.getCost()
            });
        }
        bookingsModel.setRowCount(0);
        for (Booking b : bookingService.getAllBookings()) {
            bookingsModel.addRow(new Object[]{
                    b.getBookingId(), b.getRideId(), b.getPassengerName(), b.getStatus()
            });
        }
        reportsModel.setRowCount(0);
        for (Report rp : bookingService.getAllReports()) {
            reportsModel.addRow(new Object[]{
                    rp.getReportId(), rp.getReporterName(), rp.getReportedUserName(),
                    rp.getReason(), rp.getStatus()
            });
        }
    }
}
