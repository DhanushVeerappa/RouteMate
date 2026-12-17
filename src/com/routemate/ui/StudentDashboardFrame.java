package com.routemate.ui;

import com.routemate.exception.InvalidInputException;
import com.routemate.exception.NoSeatsAvailableException;
import com.routemate.exception.UnauthorizedActionException;
import com.routemate.model.*;
import com.routemate.service.AuthService;
import com.routemate.service.BookingService;
import com.routemate.service.RideService;
import com.routemate.util.MapboxClient;
import com.routemate.util.ReportExporter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 9:16 Mobile Portrait RouteMate Student Dashboard (pack()-centered 440x785 canvas):
 * - Home Screen: BMSCE Map, Your Vehicle & My Info side-by-side, Teal "Offer a Ride" & Soft Light-Blue "Find a Ride"
 * - Carpool Section: Clicking on a driver's name / row opens a Driver Contact Popup (mobile number, email, vehicle, Request Seat)
 * - Profile Section: Locked Name & Vehicle boxes with Edit, My Created Carpools with Remove button AND Accept / Decline buttons
 *   for incoming seat requests, plus bottom-right Safety Report button
 */
public class StudentDashboardFrame extends JFrame {
    private final Student currentStudent;
    private final AuthService authService = new AuthService();
    private final RideService rideService = new RideService();
    private final BookingService bookingService = new BookingService();

    private final CardLayout screenLayout = new CardLayout();
    private final JPanel screenContainer = new JPanel(screenLayout);
    private final JLabel headerPageTitle = new JLabel("Home");

    private final JPanel drawerPanel = new JPanel(new BorderLayout());
    private final JPanel backdropPanel = new JPanel();
    private final List<DrawerItemButton> drawerButtons = new ArrayList<>();
    private int drawerWidth = 0;
    private boolean drawerOpen = false;
    private Timer slideTimer;
    private static final int DRAWER_MAX_W = 205;

    private final JLabel myInfoNameLbl = new JLabel("-");
    private final JLabel myInfoPhoneLbl = new JLabel("-");
    private final JLabel myInfoEmailLbl = new JLabel("-");

    private final JLabel myVehicleModelLbl = new JLabel("No Vehicle");
    private final JLabel myVehiclePlateLbl = new JLabel("-");
    private final JLabel myVehicleSeatsLbl = new JLabel("-");

    private final BmsceMapPanel mapPreview = new BmsceMapPanel();

    // Carpool section
    private final CardLayout carpoolCardLayout = new CardLayout();
    private final JPanel carpoolContentPanel = new JPanel(carpoolCardLayout);
    private JButton tabAvailableBtn;
    private JButton tabOfferBtn;

    private List<Ride> availableRidesList = new ArrayList<>();
    private final JTextField pickupFilter = new JTextField(8);
    private final JTextField destFilter = new JTextField(8);
    private final DefaultTableModel availableRidesModel = new DefaultTableModel(
            new String[]{"ID", "Driver", "Route", "Seats", "INR"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable availableRidesTable = new JTable(availableRidesModel);

    private final JComboBox<Vehicle> vehicleCombo = new JComboBox<>();
    private final JTextField postPickupField = new JTextField(12);
    private final JTextField postDestField = new JTextField(12);
    private final JTextField postTimeField = new JTextField("2026-12-15 08:30", 12);
    private final JSpinner postSeatsSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 8, 1));
    private final JTextField postFareField = new JTextField("50", 6);

    // Booking Info table
    private final DefaultTableModel bookingInfoModel = new DefaultTableModel(
            new String[]{"ID", "Driver", "Mobile No", "Route", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable bookingInfoTable = new JTable(bookingInfoModel);

    // Previous Trips table
    private final DefaultTableModel prevTripsModel = new DefaultTableModel(
            new String[]{"ID", "Route", "Driver", "Time", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable prevTripsTable = new JTable(prevTripsModel);

    // Profile screen fields
    private final JTextField profNameField = new JTextField(14);
    private final JTextField profPhoneField = new JTextField(14);
    private final JTextField profEmailField = new JTextField(14);
    private boolean editingNameBox = false;
    private JButton saveProfBtn;

    private final JTextField regNoField = new JTextField(12);
    private final JTextField regModelField = new JTextField(12);
    private final JSpinner regCapSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 8, 1));
    private boolean editingVehicleBox = false;
    private JButton saveVehBtn;

    // My Created Carpools + Incoming Requests inside Profile
    private final DefaultTableModel myCreatedRidesModel = new DefaultTableModel(
            new String[]{"ID", "Route", "Time", "Seats", "INR"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable myCreatedRidesTable = new JTable(myCreatedRidesModel);

    private List<Booking> incomingRequestsList = new ArrayList<>();
    private final DefaultTableModel incomingRequestsModel = new DefaultTableModel(
            new String[]{"Req", "Passenger", "Mobile", "Route", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable incomingRequestsTable = new JTable(incomingRequestsModel);

    public StudentDashboardFrame(Student student) {
        this.currentStudent = student;
        setTitle(student.getDashboardTitle());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JLayeredPane layered = new JLayeredPane();
        layered.setPreferredSize(new Dimension(UITheme.PHONE_WIDTH, UITheme.PHONE_HEIGHT));

        JPanel mainShell = new JPanel(new BorderLayout());
        mainShell.setBackground(UITheme.BG_CANVAS);
        mainShell.setBounds(0, 0, UITheme.PHONE_WIDTH, UITheme.PHONE_HEIGHT);

        mainShell.add(buildMobileTopBar(), BorderLayout.NORTH);

        screenContainer.setBackground(UITheme.BG_CANVAS);
        screenContainer.add(buildHomeScreen(), "HOME");
        screenContainer.add(buildCarpoolScreen(), "CARPOOL");
        screenContainer.add(buildBookingInfoScreen(), "BOOKING_INFO");
        screenContainer.add(buildPreviousTripsScreen(), "PREVIOUS_TRIPS");
        screenContainer.add(buildProfileScreen(), "PROFILE");

        mainShell.add(screenContainer, BorderLayout.CENTER);
        layered.add(mainShell, JLayeredPane.DEFAULT_LAYER);

        backdropPanel.setBackground(new Color(0, 0, 0, 145));
        backdropPanel.setBounds(0, 0, UITheme.PHONE_WIDTH, UITheme.PHONE_HEIGHT);
        backdropPanel.setVisible(false);
        backdropPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                toggleDrawer(false);
            }
        });
        layered.add(backdropPanel, JLayeredPane.PALETTE_LAYER);

        buildSlideInDrawer();
        drawerPanel.setBounds(0, 0, 0, UITheme.PHONE_HEIGHT);
        drawerPanel.setVisible(false);
        layered.add(drawerPanel, JLayeredPane.MODAL_LAYER);

        setContentPane(layered);
        pack();
        setLocationRelativeTo(null);

        navigateTo("HOME", "Home", 0);
        refreshAll();
    }

    private JPanel buildMobileTopBar() {
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setBackground(UITheme.BG_RAIL);
        bar.setPreferredSize(new Dimension(UITheme.PHONE_WIDTH, 54));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_SOFT),
                new EmptyBorder(8, 12, 8, 12)
        ));

        JButton menuBtn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? UITheme.BG_ELEVATED.darker() : UITheme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                g2.setColor(UITheme.TEXT_WHITE);
                g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                g2.drawLine(cx - 8, cy - 5, cx + 8, cy - 5);
                g2.drawLine(cx - 8, cy, cx + 8, cy);
                g2.drawLine(cx - 8, cy + 5, cx + 8, cy + 5);
                g2.dispose();
            }
        };
        menuBtn.setPreferredSize(new Dimension(38, 36));
        menuBtn.setContentAreaFilled(false);
        menuBtn.setBorderPainted(false);
        menuBtn.setFocusPainted(false);
        menuBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        menuBtn.setToolTipText("Open Menu");
        menuBtn.addActionListener(e -> toggleDrawer(!drawerOpen));

        JPanel titleCluster = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        titleCluster.setOpaque(false);
        JLabel appLbl = new JLabel("RouteMate");
        appLbl.setFont(UITheme.FONT_BRAND);
        appLbl.setForeground(UITheme.TEXT_WHITE);

        JLabel dotLbl = new JLabel("•");
        dotLbl.setFont(UITheme.FONT_SECTION);
        dotLbl.setForeground(UITheme.ACCENT_BLUE);

        headerPageTitle.setFont(UITheme.FONT_SECTION);
        headerPageTitle.setForeground(UITheme.TEXT_GRAY);

        titleCluster.add(appLbl);
        titleCluster.add(dotLbl);
        titleCluster.add(headerPageTitle);

        bar.add(menuBtn, BorderLayout.WEST);
        bar.add(titleCluster, BorderLayout.CENTER);
        return bar;
    }

    private void buildSlideInDrawer() {
        drawerPanel.setBackground(UITheme.BG_RAIL);
        drawerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UITheme.BORDER_SOFT));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(UITheme.BG_RAIL);
        top.setBorder(new EmptyBorder(16, 12, 12, 12));

        JPanel drawerHdr = new JPanel(new BorderLayout());
        drawerHdr.setBackground(UITheme.BG_RAIL);
        drawerHdr.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        drawerHdr.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("RouteMate");
        title.setFont(UITheme.FONT_BRAND);
        title.setForeground(UITheme.TEXT_WHITE);

        JButton closeBtn = new JButton("✕");
        closeBtn.setFont(UITheme.FONT_SECTION);
        closeBtn.setForeground(UITheme.TEXT_GRAY);
        closeBtn.setContentAreaFilled(false);
        closeBtn.setBorderPainted(false);
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> toggleDrawer(false));

        drawerHdr.add(title, BorderLayout.WEST);
        drawerHdr.add(closeBtn, BorderLayout.EAST);

        top.add(drawerHdr);
        top.add(Box.createVerticalStrut(18));

        DrawerItemSpec[] items = {
                new DrawerItemSpec(NavIconType.HOME, "Home", () -> navigateTo("HOME", "Home", 0)),
                new DrawerItemSpec(NavIconType.CARPOOL, "Carpool", () -> openCarpoolSection(0)),
                new DrawerItemSpec(NavIconType.BOOKING, "Booking Info", () -> navigateTo("BOOKING_INFO", "Booking Info", 2)),
                new DrawerItemSpec(NavIconType.HISTORY, "Previous Trips", () -> navigateTo("PREVIOUS_TRIPS", "Previous Trips", 3)),
                new DrawerItemSpec(NavIconType.PROFILE, "Profile", () -> navigateTo("PROFILE", "Profile", 4))
        };

        for (DrawerItemSpec spec : items) {
            DrawerItemButton btn = new DrawerItemButton(spec.icon, spec.label);
            btn.addActionListener(e -> {
                toggleDrawer(false);
                spec.action.run();
            });
            drawerButtons.add(btn);
            top.add(btn);
            top.add(Box.createVerticalStrut(8));
        }

        drawerPanel.add(top, BorderLayout.NORTH);

        JPanel bot = new JPanel(new BorderLayout());
        bot.setBackground(UITheme.BG_RAIL);
        bot.setBorder(new EmptyBorder(10, 12, 24, 12));
        DrawerItemButton outBtn = new DrawerItemButton(NavIconType.LOGOUT, "Sign Out");
        outBtn.setCustomColors(new Color(62, 24, 29), new Color(252, 165, 165));
        outBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        bot.add(outBtn, BorderLayout.CENTER);
        drawerPanel.add(bot, BorderLayout.SOUTH);
    }

    private void toggleDrawer(boolean open) {
        if (slideTimer != null && slideTimer.isRunning()) {
            slideTimer.stop();
        }
        drawerOpen = open;
        if (open) {
            backdropPanel.setVisible(true);
            drawerPanel.setVisible(true);
        }
        slideTimer = new Timer(10, e -> {
            if (drawerOpen) {
                drawerWidth = Math.min(DRAWER_MAX_W, drawerWidth + 26);
                drawerPanel.setBounds(0, 0, drawerWidth, UITheme.PHONE_HEIGHT);
                drawerPanel.revalidate();
                drawerPanel.repaint();
                if (drawerWidth >= DRAWER_MAX_W) {
                    ((Timer) e.getSource()).stop();
                }
            } else {
                drawerWidth = Math.max(0, drawerWidth - 26);
                drawerPanel.setBounds(0, 0, drawerWidth, UITheme.PHONE_HEIGHT);
                drawerPanel.revalidate();
                drawerPanel.repaint();
                if (drawerWidth <= 0) {
                    drawerPanel.setVisible(false);
                    backdropPanel.setVisible(false);
                    ((Timer) e.getSource()).stop();
                }
            }
        });
        slideTimer.start();
    }

    private void navigateTo(String cardKey, String titleText, int activeIndex) {
        screenLayout.show(screenContainer, cardKey);
        headerPageTitle.setText(titleText);
        for (int i = 0; i < drawerButtons.size(); i++) {
            drawerButtons.get(i).setActive(i == activeIndex);
        }
    }

    private void openCarpoolSection(int tabIndex) {
        navigateTo("CARPOOL", "Carpool", 1);
        selectCarpoolTab(tabIndex);
        loadAvailableRides();
    }

    private void selectCarpoolTab(int idx) {
        carpoolCardLayout.show(carpoolContentPanel, idx == 0 ? "AVAILABLE" : "OFFER");
        if (tabAvailableBtn != null && tabOfferBtn != null) {
            tabAvailableBtn.setBackground(idx == 0 ? UITheme.ACCENT_SOFT_BLUE : UITheme.BG_CARD);
            tabAvailableBtn.setForeground(idx == 0 ? new Color(10, 15, 25) : UITheme.TEXT_GRAY);
            tabOfferBtn.setBackground(idx == 1 ? UITheme.ACCENT_TEAL : UITheme.BG_CARD);
            tabOfferBtn.setForeground(idx == 1 ? UITheme.TEXT_WHITE : UITheme.TEXT_GRAY);
            tabAvailableBtn.repaint();
            tabOfferBtn.repaint();
        }
    }

    private JPanel buildHomeScreen() {
        JPanel home = new JPanel();
        home.setLayout(new BoxLayout(home, BoxLayout.Y_AXIS));
        home.setBackground(UITheme.BG_CANVAS);
        home.setBorder(new EmptyBorder(12, 14, 14, 14));

        JPanel mapCard = UITheme.curvedCard(22);
        mapCard.setLayout(new BorderLayout(0, 8));
        mapCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 305));
        mapCard.setPreferredSize(new Dimension(412, 305));
        mapCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel mapHdrRow = new JPanel(new BorderLayout());
        mapHdrRow.setOpaque(false);
        JLabel mapHdr = new JLabel("BMSCE Area Map");
        mapHdr.setFont(UITheme.FONT_SECTION);
        mapHdr.setForeground(UITheme.TEXT_GRAY);

        JButton recenterBtn = new JButton("Center BMSCE");
        recenterBtn.setFont(UITheme.FONT_SMALL);
        recenterBtn.setForeground(UITheme.ACCENT_SOFT_BLUE);
        recenterBtn.setContentAreaFilled(false);
        recenterBtn.setBorderPainted(false);
        recenterBtn.setFocusPainted(false);
        recenterBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        recenterBtn.addActionListener(e -> mapPreview.resetToBmsce());

        mapHdrRow.add(mapHdr, BorderLayout.WEST);
        mapHdrRow.add(recenterBtn, BorderLayout.EAST);

        mapCard.add(mapHdrRow, BorderLayout.NORTH);
        mapCard.add(mapPreview, BorderLayout.CENTER);

        home.add(mapCard);
        home.add(Box.createVerticalStrut(12));

        JPanel sideBySideRow = new JPanel(new GridLayout(1, 2, 12, 0));
        sideBySideRow.setBackground(UITheme.BG_CANVAS);
        sideBySideRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 155));
        sideBySideRow.setPreferredSize(new Dimension(412, 155));
        sideBySideRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel vehCard = UITheme.curvedCard(20);
        vehCard.setLayout(new BoxLayout(vehCard, BoxLayout.Y_AXIS));
        JLabel vehHdr = new JLabel("Your Vehicle");
        vehHdr.setFont(UITheme.FONT_SMALL);
        vehHdr.setForeground(UITheme.TEXT_GRAY);
        vehHdr.setAlignmentX(Component.LEFT_ALIGNMENT);

        myVehicleModelLbl.setFont(UITheme.FONT_TITLE);
        myVehicleModelLbl.setForeground(UITheme.TEXT_WHITE);
        myVehicleModelLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        myVehiclePlateLbl.setFont(UITheme.FONT_BODY_BOLD);
        myVehiclePlateLbl.setForeground(UITheme.ACCENT_SOFT_BLUE);
        myVehiclePlateLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        myVehicleSeatsLbl.setFont(UITheme.FONT_SMALL);
        myVehicleSeatsLbl.setForeground(UITheme.TEXT_DIM);
        myVehicleSeatsLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        vehCard.add(vehHdr);
        vehCard.add(Box.createVerticalStrut(10));
        vehCard.add(myVehicleModelLbl);
        vehCard.add(Box.createVerticalStrut(6));
        vehCard.add(myVehiclePlateLbl);
        vehCard.add(Box.createVerticalStrut(6));
        vehCard.add(myVehicleSeatsLbl);

        JPanel infoCard = UITheme.curvedCard(20);
        infoCard.setLayout(new BoxLayout(infoCard, BoxLayout.Y_AXIS));
        JLabel infoHdr = new JLabel("My Info");
        infoHdr.setFont(UITheme.FONT_SMALL);
        infoHdr.setForeground(UITheme.TEXT_GRAY);
        infoHdr.setAlignmentX(Component.LEFT_ALIGNMENT);

        myInfoNameLbl.setFont(UITheme.FONT_TITLE);
        myInfoNameLbl.setForeground(UITheme.TEXT_WHITE);
        myInfoNameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        myInfoPhoneLbl.setFont(UITheme.FONT_BODY_BOLD);
        myInfoPhoneLbl.setForeground(UITheme.ACCENT_GREEN);
        myInfoPhoneLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        myInfoEmailLbl.setFont(UITheme.FONT_SMALL);
        myInfoEmailLbl.setForeground(UITheme.TEXT_DIM);
        myInfoEmailLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        infoCard.add(infoHdr);
        infoCard.add(Box.createVerticalStrut(10));
        infoCard.add(myInfoNameLbl);
        infoCard.add(Box.createVerticalStrut(6));
        infoCard.add(myInfoPhoneLbl);
        infoCard.add(Box.createVerticalStrut(6));
        infoCard.add(myInfoEmailLbl);

        sideBySideRow.add(vehCard);
        sideBySideRow.add(infoCard);

        home.add(sideBySideRow);
        home.add(Box.createVerticalStrut(14));

        JPanel actionRow = new JPanel(new GridLayout(1, 2, 12, 0));
        actionRow.setBackground(UITheme.BG_CANVAS);
        actionRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        actionRow.setPreferredSize(new Dimension(412, 50));
        actionRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton offerRideBtn = UITheme.tealButton("Offer a Ride");
        JButton findRideBtn = UITheme.softLightBlueButton("Find a Ride");

        offerRideBtn.addActionListener(e -> openCarpoolSection(1));
        findRideBtn.addActionListener(e -> openCarpoolSection(0));

        actionRow.add(offerRideBtn);
        actionRow.add(findRideBtn);

        home.add(actionRow);
        home.add(Box.createVerticalGlue());

        return home;
    }

    private JPanel buildCarpoolScreen() {
        JPanel wrap = new JPanel(new BorderLayout(0, 10));
        wrap.setBackground(UITheme.BG_CANVAS);
        wrap.setBorder(new EmptyBorder(12, 14, 14, 14));

        JPanel pillBar = new JPanel(new GridLayout(1, 2, 8, 0));
        pillBar.setOpaque(false);

        tabAvailableBtn = createPillTabButton("Available Carpools");
        tabOfferBtn = createPillTabButton("Offer a Ride");
        tabAvailableBtn.addActionListener(e -> selectCarpoolTab(0));
        tabOfferBtn.addActionListener(e -> selectCarpoolTab(1));

        pillBar.add(tabAvailableBtn);
        pillBar.add(tabOfferBtn);
        wrap.add(pillBar, BorderLayout.NORTH);

        // Panel 0: Available Carpools
        JPanel findCard = UITheme.curvedCard(22);
        findCard.setLayout(new BorderLayout(0, 10));

        JPanel filterGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        filterGrid.setOpaque(false);
        UITheme.styleCurvedInput(pickupFilter);
        UITheme.styleCurvedInput(destFilter);

        JButton searchBtn = UITheme.lightButton("Filter");
        JButton resetBtn = UITheme.ghostButton("Show All");

        filterGrid.add(pickupFilter);
        filterGrid.add(destFilter);
        filterGrid.add(searchBtn);
        filterGrid.add(resetBtn);

        pickupFilter.setToolTipText("Pickup location");
        destFilter.setToolTipText("Dropoff location");

        searchBtn.addActionListener(e -> loadAvailableRides());
        resetBtn.addActionListener(e -> {
            pickupFilter.setText("");
            destFilter.setText("");
            loadAvailableRides();
        });

        availableRidesTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                syncMapWithSelectedRide();
            }
        });

        // Clicking on the driver's name (column 1) or double-clicking any row opens the Driver Contact popup
        availableRidesTable.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        availableRidesTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = availableRidesTable.rowAtPoint(e.getPoint());
                int col = availableRidesTable.columnAtPoint(e.getPoint());
                if (row >= 0 && row < availableRidesList.size()) {
                    if (col == 1 || e.getClickCount() == 2) {
                        showDriverContactPopup(availableRidesList.get(row));
                    }
                }
            }
        });

        JPanel tableArea = new JPanel(new BorderLayout(0, 4));
        tableArea.setOpaque(false);
        JLabel hintLbl = new JLabel("Tap a driver's name to view phone & email");
        hintLbl.setFont(UITheme.FONT_SMALL);
        hintLbl.setForeground(UITheme.ACCENT_SOFT_BLUE);
        tableArea.add(hintLbl, BorderLayout.NORTH);
        tableArea.add(UITheme.createRoundedTableWrapper(availableRidesTable), BorderLayout.CENTER);
        configureTableWidths(availableRidesTable, new int[]{36, 95, 145, 52, 55});

        findCard.add(filterGrid, BorderLayout.NORTH);
        findCard.add(tableArea, BorderLayout.CENTER);

        JButton bookBtn = UITheme.primaryButton("Request Seat");
        bookBtn.addActionListener(e -> handleRequestSeat());
        findCard.add(bookBtn, BorderLayout.SOUTH);

        // Panel 1: Offer a Ride
        JPanel offerWrap = new JPanel(new BorderLayout());
        offerWrap.setBackground(UITheme.BG_CANVAS);

        JPanel offerCard = UITheme.curvedCard(22);
        offerCard.setLayout(new BorderLayout(0, 12));

        JPanel postGrid = new JPanel(new GridLayout(5, 2, 8, 12));
        postGrid.setOpaque(false);
        UITheme.styleMidnightCombo(vehicleCombo);
        UITheme.styleCurvedInput(postPickupField);
        UITheme.styleCurvedInput(postDestField);
        UITheme.styleCurvedInput(postTimeField);
        UITheme.styleMidnightSpinner(postSeatsSpinner);
        UITheme.styleCurvedInput(postFareField, UITheme.MIDNIGHT_BLUE);

        postGrid.add(smallLbl("Vehicle"));
        postGrid.add(vehicleCombo);
        postGrid.add(smallLbl("Pickup"));
        postGrid.add(postPickupField);
        postGrid.add(smallLbl("Dropoff"));
        postGrid.add(postDestField);
        postGrid.add(smallLbl("Date & Time"));
        postGrid.add(postTimeField);
        postGrid.add(smallLbl("Seats & INR"));

        JPanel sf = new JPanel(new GridLayout(1, 2, 6, 0));
        sf.setOpaque(false);
        sf.add(postSeatsSpinner);
        sf.add(postFareField);
        postGrid.add(sf);

        offerCard.add(postGrid, BorderLayout.CENTER);

        JButton postBtn = UITheme.tealButton("Publish Carpool");
        postBtn.addActionListener(e -> handlePostRide());
        offerCard.add(postBtn, BorderLayout.SOUTH);

        offerWrap.add(offerCard, BorderLayout.NORTH);

        carpoolContentPanel.setOpaque(false);
        carpoolContentPanel.add(findCard, "AVAILABLE");
        carpoolContentPanel.add(offerWrap, "OFFER");

        wrap.add(carpoolContentPanel, BorderLayout.CENTER);
        selectCarpoolTab(0);
        return wrap;
    }

    /**
     * Popup dialog showing the selected driver's contact details (phone number & email)
     * plus vehicle/route info and a direct Request Seat button.
     */
    private void showDriverContactPopup(Ride ride) {
        JDialog dialog = new JDialog(this, "Driver Contact Details", true);
        dialog.setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setPreferredSize(new Dimension(350, 290));
        root.setBackground(UITheme.BG_CANVAS);
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel card = UITheme.curvedCard(20);
        card.setLayout(new GridLayout(5, 2, 8, 8));

        JLabel nameVal = new JLabel(ride.getDriverName());
        nameVal.setForeground(UITheme.TEXT_WHITE);
        nameVal.setFont(UITheme.FONT_SECTION);

        String phone = (ride.getDriverPhone() == null || ride.getDriverPhone().isEmpty()) ? "Not available" : ride.getDriverPhone();
        JLabel phoneVal = new JLabel(phone);
        phoneVal.setForeground(UITheme.ACCENT_GREEN);
        phoneVal.setFont(UITheme.FONT_SECTION);

        String email = (ride.getDriverEmail() == null || ride.getDriverEmail().isEmpty()) ? "Not available" : ride.getDriverEmail();
        JLabel emailVal = new JLabel(email);
        emailVal.setForeground(UITheme.ACCENT_SOFT_BLUE);
        emailVal.setFont(UITheme.FONT_SMALL);

        JLabel vehVal = new JLabel(ride.getVehicleInfo());
        vehVal.setForeground(UITheme.TEXT_WHITE);
        vehVal.setFont(UITheme.FONT_SMALL);

        JLabel routeVal = new JLabel(ride.getPickup() + " -> " + ride.getDestination());
        routeVal.setForeground(UITheme.TEXT_WHITE);
        routeVal.setFont(UITheme.FONT_SMALL);

        card.add(smallLbl("Driver Name"));
        card.add(nameVal);
        card.add(smallLbl("Mobile No"));
        card.add(phoneVal);
        card.add(smallLbl("College Email"));
        card.add(emailVal);
        card.add(smallLbl("Vehicle"));
        card.add(vehVal);
        card.add(smallLbl("Route"));
        card.add(routeVal);

        root.add(card, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 10, 0));
        btnRow.setBackground(UITheme.BG_CANVAS);

        JButton closeBtn = UITheme.ghostButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());

        JButton reqBtn = UITheme.primaryButton("Request Seat");
        reqBtn.addActionListener(e -> {
            dialog.dispose();
            try {
                bookingService.requestSeat(ride.getRideId(), currentStudent.getId());
                JOptionPane.showMessageDialog(this, "Seat requested! Check Booking Info in the menu.");
                refreshAll();
            } catch (NoSeatsAvailableException | UnauthorizedActionException | InvalidInputException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Notice", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnRow.add(closeBtn);
        btnRow.add(reqBtn);
        root.add(btnRow, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private JButton createPillTabButton(String text) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(UITheme.FONT_SECTION);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setBorder(new EmptyBorder(8, 10, 8, 10));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JPanel buildBookingInfoScreen() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(UITheme.BG_CANVAS);
        p.setBorder(new EmptyBorder(12, 14, 14, 14));

        JPanel card = UITheme.curvedCard(22);
        card.setLayout(new BorderLayout(0, 12));

        JLabel title = new JLabel("Booked Driver & Mobile No");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_WHITE);
        card.add(title, BorderLayout.NORTH);

        card.add(UITheme.createRoundedTableWrapper(bookingInfoTable), BorderLayout.CENTER);
        configureTableWidths(bookingInfoTable, new int[]{36, 95, 100, 115, 72});

        JButton cancelBtn = UITheme.dangerButton("Cancel Booking");
        cancelBtn.addActionListener(e -> handleCancelBooking());
        card.add(cancelBtn, BorderLayout.SOUTH);

        p.add(card, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildPreviousTripsScreen() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(UITheme.BG_CANVAS);
        p.setBorder(new EmptyBorder(12, 14, 14, 14));

        JPanel card = UITheme.curvedCard(22);
        card.setLayout(new BorderLayout(0, 12));

        JLabel title = new JLabel("Previous Trips History");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_WHITE);
        card.add(title, BorderLayout.NORTH);

        card.add(UITheme.createRoundedTableWrapper(prevTripsTable), BorderLayout.CENTER);
        configureTableWidths(prevTripsTable, new int[]{36, 125, 90, 95, 72});

        JPanel btns = new JPanel(new GridLayout(1, 2, 10, 0));
        btns.setOpaque(false);
        JButton rateBtn = UITheme.primaryButton("Rate Trip");
        JButton expBtn = UITheme.ghostButton("Export .TXT");
        rateBtn.addActionListener(e -> handleRateTrip());
        expBtn.addActionListener(e -> handleExportTrips());
        btns.add(expBtn);
        btns.add(rateBtn);
        card.add(btns, BorderLayout.SOUTH);

        p.add(card, BorderLayout.CENTER);
        return p;
    }

    /**
     * Profile Screen:
     * - Locked Name & Contact card with Edit
     * - Locked Vehicle Info card with Edit
     * - My Created Carpools card with Remove Carpool + Incoming Seat Requests with Accept / Decline buttons
     * - Bottom-right Safety Report button
     */
    private JPanel buildProfileScreen() {
        JPanel outer = new JPanel(new BorderLayout(0, 10));
        outer.setBackground(UITheme.BG_CANVAS);
        outer.setBorder(new EmptyBorder(12, 14, 14, 14));

        JPanel stack = new JPanel();
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.setBackground(UITheme.BG_CANVAS);

        // 1. Name & Contact Info
        JPanel nameBox = UITheme.curvedCard(20);
        nameBox.setLayout(new BorderLayout(0, 8));
        nameBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        nameBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel nameHdrRow = new JPanel(new BorderLayout());
        nameHdrRow.setOpaque(false);
        JLabel nameBoxTitle = new JLabel("Name & Contact");
        nameBoxTitle.setFont(UITheme.FONT_SECTION);
        nameBoxTitle.setForeground(UITheme.TEXT_WHITE);

        JButton editNameBtn = UITheme.ghostButton("Edit");
        editNameBtn.addActionListener(e -> {
            editingNameBox = !editingNameBox;
            UITheme.setInputEditableState(profNameField, editingNameBox);
            UITheme.setInputEditableState(profPhoneField, editingNameBox);
            saveProfBtn.setEnabled(editingNameBox);
            editNameBtn.setText(editingNameBox ? "Lock" : "Edit");
            if (editingNameBox) profNameField.requestFocusInWindow();
        });

        nameHdrRow.add(nameBoxTitle, BorderLayout.WEST);
        nameHdrRow.add(editNameBtn, BorderLayout.EAST);
        nameBox.add(nameHdrRow, BorderLayout.NORTH);

        JPanel nameFields = new JPanel(new GridLayout(3, 2, 6, 6));
        nameFields.setOpaque(false);
        UITheme.styleCurvedInput(profNameField);
        UITheme.styleCurvedInput(profPhoneField);
        UITheme.styleCurvedInput(profEmailField);
        profEmailField.setEditable(false);
        UITheme.setInputEditableState(profNameField, false);
        UITheme.setInputEditableState(profPhoneField, false);

        nameFields.add(smallLbl("Name"));
        nameFields.add(profNameField);
        nameFields.add(smallLbl("Mobile"));
        nameFields.add(profPhoneField);
        nameFields.add(smallLbl("Email"));
        nameFields.add(profEmailField);
        nameBox.add(nameFields, BorderLayout.CENTER);

        saveProfBtn = UITheme.lightButton("Save Name");
        saveProfBtn.setEnabled(false);
        saveProfBtn.addActionListener(e -> {
            try {
                authService.updateProfile(currentStudent, profNameField.getText(), profPhoneField.getText());
                setTitle(currentStudent.getDashboardTitle());
                editingNameBox = false;
                UITheme.setInputEditableState(profNameField, false);
                UITheme.setInputEditableState(profPhoneField, false);
                saveProfBtn.setEnabled(false);
                editNameBtn.setText("Edit");
                refreshInfoCards();
                JOptionPane.showMessageDialog(this, "Profile updated!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.WARNING_MESSAGE);
            }
        });
        nameBox.add(saveProfBtn, BorderLayout.SOUTH);

        // 2. Vehicle Info
        JPanel vehBox = UITheme.curvedCard(20);
        vehBox.setLayout(new BorderLayout(0, 8));
        vehBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        vehBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel vehHdrRow = new JPanel(new BorderLayout());
        vehHdrRow.setOpaque(false);
        JLabel vehBoxTitle = new JLabel("Vehicle Info");
        vehBoxTitle.setFont(UITheme.FONT_SECTION);
        vehBoxTitle.setForeground(UITheme.TEXT_WHITE);

        JButton editVehBtn = UITheme.ghostButton("Edit");
        editVehBtn.addActionListener(e -> {
            editingVehicleBox = !editingVehicleBox;
            UITheme.setInputEditableState(regNoField, editingVehicleBox);
            UITheme.setInputEditableState(regModelField, editingVehicleBox);
            regCapSpinner.setEnabled(editingVehicleBox);
            saveVehBtn.setEnabled(editingVehicleBox);
            editVehBtn.setText(editingVehicleBox ? "Lock" : "Edit");
            if (editingVehicleBox) regNoField.requestFocusInWindow();
        });

        vehHdrRow.add(vehBoxTitle, BorderLayout.WEST);
        vehHdrRow.add(editVehBtn, BorderLayout.EAST);
        vehBox.add(vehHdrRow, BorderLayout.NORTH);

        JPanel vehFields = new JPanel(new GridLayout(3, 2, 6, 6));
        vehFields.setOpaque(false);
        UITheme.styleCurvedInput(regNoField);
        UITheme.styleCurvedInput(regModelField);
        UITheme.styleMidnightSpinner(regCapSpinner);
        UITheme.setInputEditableState(regNoField, false);
        UITheme.setInputEditableState(regModelField, false);
        regCapSpinner.setEnabled(false);

        vehFields.add(smallLbl("Plate No"));
        vehFields.add(regNoField);
        vehFields.add(smallLbl("Model"));
        vehFields.add(regModelField);
        vehFields.add(smallLbl("Seats"));
        vehFields.add(regCapSpinner);
        vehBox.add(vehFields, BorderLayout.CENTER);

        saveVehBtn = UITheme.ghostButton("Save Vehicle");
        saveVehBtn.setEnabled(false);
        saveVehBtn.addActionListener(e -> {
            try {
                rideService.addVehicle(currentStudent.getId(), regNoField.getText(), regModelField.getText(), (int) regCapSpinner.getValue());
                editingVehicleBox = false;
                UITheme.setInputEditableState(regNoField, false);
                UITheme.setInputEditableState(regModelField, false);
                regCapSpinner.setEnabled(false);
                saveVehBtn.setEnabled(false);
                editVehBtn.setText("Edit");
                loadVehicles();
                JOptionPane.showMessageDialog(this, "Vehicle saved!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.WARNING_MESSAGE);
            }
        });
        vehBox.add(saveVehBtn, BorderLayout.SOUTH);

        // 3. My Created Carpools + Incoming Requests (Accept / Decline)
        JPanel myRidesBox = UITheme.curvedCard(20);
        myRidesBox.setLayout(new BorderLayout(0, 8));
        myRidesBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 330));
        myRidesBox.setPreferredSize(new Dimension(396, 330));
        myRidesBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel myRidesHdr = new JPanel(new BorderLayout());
        myRidesHdr.setOpaque(false);
        JLabel myRidesTitle = new JLabel("My Created Carpools");
        myRidesTitle.setFont(UITheme.FONT_SECTION);
        myRidesTitle.setForeground(UITheme.TEXT_WHITE);

        JButton removeRideBtn = UITheme.dangerButton("Remove Carpool");
        removeRideBtn.addActionListener(e -> handleRemoveMyCarpool());

        myRidesHdr.add(myRidesTitle, BorderLayout.WEST);
        myRidesHdr.add(removeRideBtn, BorderLayout.EAST);
        myRidesBox.add(myRidesHdr, BorderLayout.NORTH);

        JPanel tablesSplit = new JPanel(new GridLayout(2, 1, 0, 8));
        tablesSplit.setOpaque(false);

        tablesSplit.add(UITheme.createRoundedTableWrapper(myCreatedRidesTable));
        configureTableWidths(myCreatedRidesTable, new int[]{34, 130, 92, 48, 50});

        JPanel reqSubPanel = new JPanel(new BorderLayout(0, 4));
        reqSubPanel.setOpaque(false);
        JLabel reqSubLbl = new JLabel("Incoming Seat Requests");
        reqSubLbl.setFont(UITheme.FONT_SMALL);
        reqSubLbl.setForeground(UITheme.ACCENT_SOFT_BLUE);
        reqSubPanel.add(reqSubLbl, BorderLayout.NORTH);
        reqSubPanel.add(UITheme.createRoundedTableWrapper(incomingRequestsTable), BorderLayout.CENTER);
        configureTableWidths(incomingRequestsTable, new int[]{36, 95, 85, 95, 65});

        tablesSplit.add(reqSubPanel);
        myRidesBox.add(tablesSplit, BorderLayout.CENTER);

        JPanel acceptDeclineRow = new JPanel(new GridLayout(1, 2, 10, 0));
        acceptDeclineRow.setOpaque(false);
        JButton acceptReqBtn = UITheme.successButton("Accept");
        JButton declineReqBtn = UITheme.dangerButton("Decline");
        acceptReqBtn.addActionListener(e -> handleAcceptRequest());
        declineReqBtn.addActionListener(e -> handleDeclineRequest());
        acceptDeclineRow.add(acceptReqBtn);
        acceptDeclineRow.add(declineReqBtn);
        myRidesBox.add(acceptDeclineRow, BorderLayout.SOUTH);

        stack.add(nameBox);
        stack.add(Box.createVerticalStrut(10));
        stack.add(vehBox);
        stack.add(Box.createVerticalStrut(10));
        stack.add(myRidesBox);

        JScrollPane scroll = new JScrollPane(stack);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UITheme.BG_CANVAS);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        outer.add(scroll, BorderLayout.CENTER);

        JPanel bottomRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottomRight.setBackground(UITheme.BG_CANVAS);
        JButton openSafetyReportBtn = UITheme.dangerButton("Safety Report");
        openSafetyReportBtn.addActionListener(e -> openSafetyReportDialog());
        bottomRight.add(openSafetyReportBtn);
        outer.add(bottomRight, BorderLayout.SOUTH);

        return outer;
    }

    private void openSafetyReportDialog() {
        JDialog dialog = new JDialog(this, "Safety Report", true);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setPreferredSize(new Dimension(360, 290));
        panel.setBackground(UITheme.BG_CANVAS);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel card = UITheme.curvedCard(20);
        card.setLayout(new BorderLayout(0, 10));

        JTextField targetIdF = new JTextField();
        UITheme.styleCurvedInput(targetIdF);
        JTextArea reasonA = new JTextArea(4, 18);
        reasonA.setLineWrap(true);
        reasonA.setBorder(new UITheme.RoundedLineBorder(UITheme.BORDER_SOFT, 14, 8, 10));

        JPanel topF = new JPanel(new GridLayout(2, 1, 4, 4));
        topF.setOpaque(false);
        topF.add(smallLbl("Reported User ID"));
        topF.add(targetIdF);

        card.add(topF, BorderLayout.NORTH);
        card.add(reasonA, BorderLayout.CENTER);

        JButton submitBtn = UITheme.dangerButton("Submit Safety Report");
        submitBtn.addActionListener(e -> {
            try {
                int uid = Integer.parseInt(targetIdF.getText().trim());
                bookingService.submitReport(currentStudent.getId(), uid, reasonA.getText());
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "Safety report submitted.");
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(dialog, "User ID must be numeric.", "Error", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Error", JOptionPane.WARNING_MESSAGE);
            }
        });
        card.add(submitBtn, BorderLayout.SOUTH);

        panel.add(card, BorderLayout.CENTER);
        dialog.setContentPane(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void configureTableWidths(JTable table, int[] widths) {
        if (table.getColumnCount() >= widths.length) {
            for (int i = 0; i < widths.length; i++) {
                table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            }
        }
    }

    private JLabel smallLbl(String s) {
        JLabel l = new JLabel(s);
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(UITheme.TEXT_GRAY);
        return l;
    }

    private void refreshAll() {
        refreshInfoCards();
        loadVehicles();
        loadAvailableRides();
        loadMyCreatedRides();
        loadBookingsAndTrips();
    }

    private void refreshInfoCards() {
        profNameField.setText(currentStudent.getName());
        profPhoneField.setText(currentStudent.getPhone());
        profEmailField.setText(currentStudent.getEmail());

        myInfoNameLbl.setText(currentStudent.getName());
        myInfoPhoneLbl.setText("Mob: " + currentStudent.getPhone());
        myInfoEmailLbl.setText(currentStudent.getEmail());
    }

    private void loadVehicles() {
        vehicleCombo.removeAllItems();
        List<Vehicle> vehs = rideService.getStudentVehicles(currentStudent.getId());
        for (Vehicle v : vehs) {
            vehicleCombo.addItem(v);
        }
        if (!vehs.isEmpty()) {
            Vehicle first = vehs.get(0);
            if (!editingVehicleBox) {
                regNoField.setText(first.getVehicleNumber());
                regModelField.setText(first.getModel());
                regCapSpinner.setValue(first.getCapacity());
            }
            myVehicleModelLbl.setText(first.getModel());
            myVehiclePlateLbl.setText(first.getVehicleNumber());
            myVehicleSeatsLbl.setText(first.getCapacity() + " Seats");
        } else {
            myVehicleModelLbl.setText("No Vehicle");
            myVehiclePlateLbl.setText("Add in Profile");
            myVehicleSeatsLbl.setText("-");
        }
    }

    private void loadAvailableRides() {
        availableRidesModel.setRowCount(0);
        availableRidesList = rideService.searchRides(pickupFilter.getText(), destFilter.getText(), null);
        for (Ride r : availableRidesList) {
            availableRidesModel.addRow(new Object[]{
                    r.getRideId(),
                    r.getDriverName(),
                    r.getPickup() + " -> " + r.getDestination(),
                    r.getAvailableSeats() + "/" + r.getTotalSeats(),
                    r.getCost()
            });
        }
        if (!availableRidesList.isEmpty()) {
            availableRidesTable.setRowSelectionInterval(0, 0);
            syncMapWithSelectedRide();
        } else {
            mapPreview.resetToBmsce();
        }
    }

    private void loadMyCreatedRides() {
        myCreatedRidesModel.setRowCount(0);
        List<Ride> mine = rideService.getDriverRides(currentStudent.getId());
        for (Ride r : mine) {
            myCreatedRidesModel.addRow(new Object[]{
                    r.getRideId(),
                    r.getPickup() + " -> " + r.getDestination(),
                    r.getDateTime(),
                    r.getAvailableSeats() + "/" + r.getTotalSeats(),
                    r.getCost()
            });
        }

        incomingRequestsModel.setRowCount(0);
        incomingRequestsList = bookingService.getDriverRequests(currentStudent.getId());
        for (Booking req : incomingRequestsList) {
            incomingRequestsModel.addRow(new Object[]{
                    req.getBookingId(),
                    req.getPassengerName(),
                    req.getPassengerPhone(),
                    req.getRouteSummary(),
                    req.getStatus()
            });
        }
    }

    private void syncMapWithSelectedRide() {
        int row = availableRidesTable.getSelectedRow();
        if (row >= 0 && row < availableRidesList.size()) {
            Ride r = availableRidesList.get(row);
            mapPreview.setActiveRoute(r.getPickup(), r.getDestination());
        }
    }

    private void handleRequestSeat() {
        int row = availableRidesTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a carpool ride first.");
            return;
        }
        int rideId = (int) availableRidesModel.getValueAt(row, 0);
        try {
            bookingService.requestSeat(rideId, currentStudent.getId());
            JOptionPane.showMessageDialog(this, "Seat requested! Check Booking Info in the menu.");
            refreshAll();
        } catch (NoSeatsAvailableException | UnauthorizedActionException | InvalidInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Notice", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handlePostRide() {
        try {
            Vehicle v = (Vehicle) vehicleCombo.getSelectedItem();
            int seats = (int) postSeatsSpinner.getValue();
            double fare = Double.parseDouble(postFareField.getText().trim());
            rideService.postRide(currentStudent.getId(), v, postPickupField.getText(), postDestField.getText(), postTimeField.getText(), seats, fare);
            postPickupField.setText("");
            postDestField.setText("");
            refreshAll();
            selectCarpoolTab(0);
            JOptionPane.showMessageDialog(this, "Carpool ride published!");
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Fare must be numeric.", "Error", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleRemoveMyCarpool() {
        int row = myCreatedRidesTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select one of your created carpools first.");
            return;
        }
        int rideId = (int) myCreatedRidesModel.getValueAt(row, 0);
        rideService.deleteRide(rideId);
        refreshAll();
        JOptionPane.showMessageDialog(this, "Carpool removed.");
    }

    private void handleAcceptRequest() {
        int row = incomingRequestsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an incoming seat request first.");
            return;
        }
        int bookingId = (int) incomingRequestsModel.getValueAt(row, 0);
        try {
            bookingService.acceptBooking(bookingId);
            refreshAll();
            JOptionPane.showMessageDialog(this, "Request accepted!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Notice", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleDeclineRequest() {
        int row = incomingRequestsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an incoming seat request first.");
            return;
        }
        int bookingId = (int) incomingRequestsModel.getValueAt(row, 0);
        bookingService.rejectBooking(bookingId);
        refreshAll();
        JOptionPane.showMessageDialog(this, "Request declined.");
    }

    private void loadBookingsAndTrips() {
        bookingInfoModel.setRowCount(0);
        prevTripsModel.setRowCount(0);

        List<Booking> myBookings = bookingService.getPassengerBookings(currentStudent.getId());
        for (Booking b : myBookings) {
            bookingInfoModel.addRow(new Object[]{
                    b.getBookingId(),
                    b.getDriverName(),
                    b.getDriverPhone(),
                    b.getRouteSummary(),
                    b.getStatus()
            });
            prevTripsModel.addRow(new Object[]{
                    b.getBookingId(),
                    b.getRouteSummary(),
                    b.getDriverName(),
                    b.getRideDateTime(),
                    b.getStatus()
            });
        }
    }

    private void handleCancelBooking() {
        int row = bookingInfoTable.getSelectedRow();
        if (row < 0) return;
        bookingService.cancelBooking((int) bookingInfoModel.getValueAt(row, 0));
        refreshAll();
        JOptionPane.showMessageDialog(this, "Booking cancelled.");
    }

    private void handleRateTrip() {
        int row = prevTripsTable.getSelectedRow();
        if (row < 0) return;
        int bookingId = (int) prevTripsModel.getValueAt(row, 0);
        String status = prevTripsModel.getValueAt(row, 4).toString();
        if (!"ACCEPTED".equals(status)) {
            JOptionPane.showMessageDialog(this, "Only ACCEPTED trips can be rated.");
            return;
        }
        String rStr = JOptionPane.showInputDialog(this, "Rating (1-5):", "5");
        if (rStr == null) return;
        String cStr = JOptionPane.showInputDialog(this, "Comment:");
        try {
            bookingService.submitReview(bookingId, Integer.parseInt(rStr.trim()), cStr);
            refreshAll();
            JOptionPane.showMessageDialog(this, "Rating saved!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleExportTrips() {
        try {
            File f = ReportExporter.exportBookingsToTxt(
                    bookingService.getPassengerBookings(currentStudent.getId()),
                    new File("routemate_trips.txt")
            );
            JOptionPane.showMessageDialog(this, "Exported: " + f.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private enum NavIconType {
        HOME, CARPOOL, BOOKING, HISTORY, PROFILE, LOGOUT
    }

    private static class DrawerItemSpec {
        final NavIconType icon;
        final String label;
        final Runnable action;

        DrawerItemSpec(NavIconType icon, String label, Runnable action) {
            this.icon = icon;
            this.label = label;
            this.action = action;
        }
    }

    private static class DrawerItemButton extends JButton {
        private final NavIconType type;
        private boolean active = false;
        private Color customBg = null;
        private Color customFg = null;

        public DrawerItemButton(NavIconType type, String label) {
            super(label);
            this.type = type;
            setFont(UITheme.FONT_SMALL);
            setHorizontalAlignment(SwingConstants.LEFT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            setPreferredSize(new Dimension(180, 38));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(6, 36, 6, 10));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        public void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        public void setCustomColors(Color bg, Color fg) {
            this.customBg = bg;
            this.customFg = fg;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color bg = customBg != null ? customBg : (active ? UITheme.ACCENT_BLUE : UITheme.BG_CARD);
            Color fg = customFg != null ? customFg : (active ? UITheme.TEXT_WHITE : UITheme.TEXT_GRAY);

            setForeground(fg);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);

            g2.setColor(fg);
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int cx = 18;
            int cy = getHeight() / 2;

            switch (type) {
                case HOME: {
                    int[] rx = {cx - 6, cx, cx + 6};
                    int[] ry = {cy - 1, cy - 6, cy - 1};
                    g2.drawPolyline(rx, ry, 3);
                    g2.drawRect(cx - 4, cy - 1, 8, 6);
                    break;
                }
                case CARPOOL: {
                    g2.drawRoundRect(cx - 6, cy - 3, 12, 6, 3, 3);
                    g2.drawLine(cx - 4, cy - 3, cx - 2, cy - 6);
                    g2.drawLine(cx - 2, cy - 6, cx + 2, cy - 6);
                    g2.drawLine(cx + 2, cy - 6, cx + 4, cy - 3);
                    break;
                }
                case BOOKING: {
                    g2.drawRoundRect(cx - 5, cy - 6, 10, 12, 3, 3);
                    g2.drawLine(cx - 2, cy - 2, cx + 2, cy - 2);
                    g2.drawLine(cx - 2, cy + 2, cx + 2, cy + 2);
                    break;
                }
                case HISTORY: {
                    g2.drawOval(cx - 6, cy - 6, 12, 12);
                    g2.drawLine(cx, cy - 3, cx, cy);
                    g2.drawLine(cx, cy, cx + 3, cy + 2);
                    break;
                }
                case PROFILE: {
                    g2.drawOval(cx - 3, cy - 6, 6, 6);
                    g2.drawArc(cx - 6, cy + 1, 12, 8, 0, 180);
                    break;
                }
                case LOGOUT: {
                    g2.drawLine(cx - 1, cy - 5, cx - 5, cy - 5);
                    g2.drawLine(cx - 5, cy - 5, cx - 5, cy + 5);
                    g2.drawLine(cx - 5, cy + 5, cx - 1, cy + 5);
                    g2.drawLine(cx - 2, cy, cx + 5, cy);
                    g2.drawLine(cx + 2, cy - 3, cx + 5, cy);
                    g2.drawLine(cx + 2, cy + 3, cx + 5, cy);
                    break;
                }
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class BmsceMapPanel extends JPanel {
        private double panX = 0;
        private double panY = 0;
        private int zoomLevel = 14;
        private double vectorZoom = 1.0;
        private Point lastDrag;

        private String activePickup = "";
        private String activeDropoff = "BMSCE Campus";
        private BufferedImage mapboxImage = null;

        public BmsceMapPanel() {
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    lastDrag = e.getPoint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (MapboxClient.getToken() != null) {
                        refreshMapboxAsync();
                    }
                }
            });

            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseDragged(MouseEvent e) {
                    if (lastDrag != null) {
                        panX += (e.getX() - lastDrag.x);
                        panY += (e.getY() - lastDrag.y);
                        lastDrag = e.getPoint();
                        repaint();
                    }
                }
            });

            addMouseWheelListener(e -> {
                if (e.getWheelRotation() < 0) {
                    zoomLevel = Math.min(17, zoomLevel + 1);
                    vectorZoom = Math.min(2.4, vectorZoom * 1.15);
                } else {
                    zoomLevel = Math.max(11, zoomLevel - 1);
                    vectorZoom = Math.max(0.65, vectorZoom * 0.87);
                }
                repaint();
                if (MapboxClient.getToken() != null) {
                    refreshMapboxAsync();
                }
            });
        }

        public void resetToBmsce() {
            panX = 0;
            panY = 0;
            zoomLevel = 14;
            vectorZoom = 1.0;
            activePickup = "";
            activeDropoff = "BMSCE Campus";
            repaint();
            refreshMapboxAsync();
        }

        public void setActiveRoute(String pickup, String dropoff) {
            this.activePickup = (pickup == null) ? "" : pickup;
            this.activeDropoff = (dropoff == null || dropoff.isEmpty()) ? "BMSCE Campus" : dropoff;
            repaint();
            refreshMapboxAsync();
        }

        public void refreshMapboxAsync() {
            if (MapboxClient.getToken() == null) {
                mapboxImage = null;
                return;
            }
            int w = Math.max(240, getWidth());
            int h = Math.max(180, getHeight());
            final String p = activePickup;
            final String d = activeDropoff;
            final int z = zoomLevel;

            new Thread(() -> {
                BufferedImage img = MapboxClient.fetchBmsceStaticMap(w, h, z, p, d);
                if (img != null) {
                    SwingUtilities.invokeLater(() -> {
                        mapboxImage = img;
                        repaint();
                    });
                }
            }).start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            Shape clip = new RoundRectangle2D.Float(0, 0, w, h, 16, 16);
            g2.setClip(clip);

            if (mapboxImage != null) {
                g2.drawImage(mapboxImage, (int) panX, (int) panY, w, h, null);
            } else {
                g2.setColor(new Color(14, 18, 26));
                g2.fillRect(0, 0, w, h);

                double cx = w / 2.0 + panX;
                double cy = h / 2.0 + panY;

                g2.setStroke(new BasicStroke((float) (4.0 * vectorZoom), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(new Color(33, 41, 56));
                g2.drawLine((int) (cx - 220 * vectorZoom), (int) (cy + 30 * vectorZoom), (int) (cx + 220 * vectorZoom), (int) (cy - 25 * vectorZoom));
                g2.drawLine((int) (cx - 20 * vectorZoom), (int) (cy - 140 * vectorZoom), (int) (cx + 35 * vectorZoom), (int) (cy + 140 * vectorZoom));
                g2.drawLine((int) (cx - 160 * vectorZoom), (int) (cy - 80 * vectorZoom), (int) (cx + 150 * vectorZoom), (int) (cy + 95 * vectorZoom));

                g2.setStroke(new BasicStroke(1f));
                g2.setColor(new Color(24, 30, 42));
                for (int i = -240; i <= 240; i += 36) {
                    g2.drawLine((int) (cx + i * vectorZoom), 0, (int) (cx + i * vectorZoom), h);
                    g2.drawLine(0, (int) (cy + i * vectorZoom), w, (int) (cy + i * vectorZoom));
                }

                g2.setColor(new Color(16, 52, 44, 170));
                g2.fillRoundRect((int) (cx + 14 * vectorZoom), (int) (cy - 44 * vectorZoom), (int) (54 * vectorZoom), (int) (34 * vectorZoom), 12, 12);

                g2.setFont(UITheme.FONT_SMALL);
                g2.setColor(UITheme.TEXT_DIM);
                g2.drawString("Basavanagudi", (int) (cx + 16 * vectorZoom), (int) (cy + 26 * vectorZoom));
                g2.drawString("RR Nagar", (int) (cx - 135 * vectorZoom), (int) (cy + 46 * vectorZoom));
                g2.drawString("Indiranagar", (int) (cx + 85 * vectorZoom), (int) (cy - 40 * vectorZoom));

                Point bmscePt = new Point((int) cx, (int) cy);

                if (!activePickup.isEmpty()) {
                    Point originPt = resolveLandmarkOffset(activePickup, cx, cy, vectorZoom);
                    Point destPt = resolveLandmarkOffset(activeDropoff, cx, cy, vectorZoom);

                    g2.setStroke(new BasicStroke((float) (3.0 * vectorZoom), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(UITheme.ACCENT_BLUE);
                    Path2D route = new Path2D.Double();
                    route.moveTo(originPt.x, originPt.y);
                    route.quadTo((originPt.x + destPt.x) / 2.0, Math.min(originPt.y, destPt.y) - 18 * vectorZoom, destPt.x, destPt.y);
                    g2.draw(route);

                    g2.setColor(UITheme.ACCENT_GREEN);
                    g2.fillOval(originPt.x - 6, originPt.y - 6, 12, 12);
                    g2.setColor(UITheme.TEXT_WHITE);
                    g2.drawString(shortLabel(activePickup), originPt.x + 9, originPt.y + 4);

                    g2.setColor(UITheme.ACCENT_BLUE);
                    g2.fillOval(destPt.x - 6, destPt.y - 6, 12, 12);
                    g2.setColor(UITheme.TEXT_WHITE);
                    g2.drawString(shortLabel(activeDropoff), destPt.x + 9, destPt.y - 6);
                }

                g2.setColor(UITheme.ACCENT_SOFT_BLUE);
                g2.fillOval(bmscePt.x - 6, bmscePt.y - 6, 12, 12);
                g2.setColor(UITheme.TEXT_WHITE);
                g2.drawString("BMSCE", bmscePt.x + 9, bmscePt.y + 4);
            }

            g2.dispose();
        }

        private Point resolveLandmarkOffset(String place, double cx, double cy, double z) {
            String lower = place.toLowerCase();
            if (lower.contains("bmsce") || lower.contains("bull temple") || lower.contains("basavanagudi")) {
                return new Point((int) cx, (int) cy);
            }
            if (lower.contains("rr nagar") || lower.contains("rajarajeshwari")) {
                return new Point((int) (cx - 115 * z), (int) (cy + 34 * z));
            }
            if (lower.contains("indiranagar")) {
                return new Point((int) (cx + 105 * z), (int) (cy - 34 * z));
            }
            if (lower.contains("jayanagar")) {
                return new Point((int) (cx + 42 * z), (int) (cy + 46 * z));
            }
            if (lower.contains("koramangala")) {
                return new Point((int) (cx + 90 * z), (int) (cy + 38 * z));
            }
            return new Point((int) (cx - 75 * z), (int) (cy - 28 * z));
        }

        private String shortLabel(String s) {
            return s.length() <= 16 ? s : s.substring(0, 13) + "...";
        }
    }
}
