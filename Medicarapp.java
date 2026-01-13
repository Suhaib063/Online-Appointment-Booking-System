import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/* ===================== USER ROLE MODELS ===================== */
abstract class User {
    protected String name;
    public User(String name) { this.name = name; }
    public String getName() { return name; }
}

class PatientUser extends User {
    public PatientUser(String name) { super(name); }
}

class DoctorUser extends User {
    private String specialization;
    private String imageEmoji;
    public DoctorUser(String name, String specialization, String imageEmoji) {
        super(name);
        this.specialization = specialization;
        this.imageEmoji = imageEmoji;
    }
    public String getSpecialization() { return specialization; }
    public String getImageEmoji() { return imageEmoji; }
}

class AdminUser extends User {
    private String username;
    private String password;
    public AdminUser(String name, String username, String password) {
        super(name);
        this.username = username;
        this.password = password;
    }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
}

/* ===================== APPOINTMENT MODEL ===================== */
class Appointment {
    String patientName;
    DoctorUser doctor;
    String date;
    String time;
    String status;
    String createdAt;

    public Appointment(String patientName, DoctorUser doctor, String date, String time) {
        this.patientName = patientName;
        this.doctor = doctor;
        this.date = date;
        this.time = time;
        this.status = "Confirmed";
        this.createdAt = new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date());
    }
}

/* ===================== THREAD-SAFE STORAGE WITH SYNCHRONIZATION ===================== */
class AppointmentManager {
    private final List<Appointment> appointments = new ArrayList<>();
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private int syncOperations = 0;

    public synchronized boolean addAppointment(Appointment appt) {
        syncOperations++;
        for (Appointment a : appointments) {
            if (a.doctor.getName().equals(appt.doctor.getName()) &&
                a.date.equals(appt.date) &&
                a.time.equals(appt.time)) {
                return false;
            }
        }
        appointments.add(appt);
        return true;
    }

    public synchronized List<Appointment> getAppointments() {
        return new ArrayList<>(appointments);
    }

    public synchronized void removeAppointment(Appointment appt) {
        syncOperations++;
        appointments.remove(appt);
    }

    public synchronized void cancelAppointment(String patientName) {
        syncOperations++;
        for (Appointment a : appointments) {
            if (a.patientName.equals(patientName)) {
                a.status = "Cancelled";
                break;
            }
        }
    }

    public synchronized List<Appointment> searchAppointments(String query) {
        List<Appointment> results = new ArrayList<>();
        for (Appointment a : appointments) {
            if (a.patientName.toLowerCase().contains(query.toLowerCase()) ||
                a.doctor.getName().toLowerCase().contains(query.toLowerCase())) {
                results.add(a);
            }
        }
        return results;
    }

    public int getSyncOperations() { return syncOperations; }
}

/* ===================== MODERN ROUNDED PANEL ===================== */
class RoundedPanel extends JPanel {
    private Color backgroundColor;
    private Color borderColor;
    private int cornerRadius = 16;
    private int borderWidth = 2;
    
    public RoundedPanel(Color bgColor, Color borderCol) { 
        super(); 
        this.backgroundColor = bgColor;
        this.borderColor = borderCol;
        setOpaque(false); 
    }
    
    public RoundedPanel(Color bgColor, Color borderCol, int radius) {
        super();
        this.backgroundColor = bgColor;
        this.borderColor = borderCol;
        this.cornerRadius = radius;
        setOpaque(false);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        g2.setColor(backgroundColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
        
        g2.setColor(borderColor);
        g2.setStroke(new BasicStroke(borderWidth));
        g2.drawRoundRect(borderWidth/2, borderWidth/2, getWidth()-borderWidth, getHeight()-borderWidth, cornerRadius, cornerRadius);
    }
}

/* ===================== PROFESSIONAL BUTTON ===================== */
class ProfessionalButton extends JButton {
    private Color bgColor;
    private Color hoverColor;
    private Color pressColor;
    private Color borderColor;
    
    public ProfessionalButton(String text, Color bgColor, Color hoverColor, Color borderColor) {
        super(text);
        this.bgColor = bgColor;
        this.hoverColor = hoverColor;
        this.borderColor = borderColor;
        this.pressColor = new Color(
            Math.max(0, bgColor.getRed() - 40),
            Math.max(0, bgColor.getGreen() - 40),
            Math.max(0, bgColor.getBlue() - 40)
        );
        
        setContentAreaFilled(false);
        setFocusPainted(false);
        setForeground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.BOLD, 15));
        setPreferredSize(new Dimension(160, 48));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        Color drawColor = bgColor;
        if (getModel().isPressed()) {
            drawColor = pressColor;
        } else if (getModel().isArmed()) {
            drawColor = hoverColor;
        }
        
        g2.setColor(drawColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        
        g2.setColor(borderColor);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
        
        super.paintComponent(g2);
        g2.dispose();
    }
}

/* ===================== SYNC STATUS PANEL ===================== */
class SyncStatusPanel extends JPanel {
    private AppointmentManager manager;
    private int lastCount = 0;
    
    public SyncStatusPanel(AppointmentManager manager) {
        this.manager = manager;
        setOpaque(false);
        setPreferredSize(new Dimension(300, 60));
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int syncOps = manager.getSyncOperations();
        Color statusColor = syncOps > lastCount ? new Color(16, 185, 129) : new Color(148, 163, 184);
        lastCount = syncOps;
        
        // Gradient background
        GradientPaint gradient = new GradientPaint(
            0, 0, new Color(255, 255, 255),
            0, getHeight(), new Color(248, 250, 252)
        );
        g2.setPaint(gradient);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        
        g2.setColor(new Color(203, 213, 225));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
        
        g2.setColor(statusColor);
        g2.fillOval(15, 15, 30, 30);
        
        g2.setColor(new Color(51, 65, 85));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2.drawString("Sync Operations: " + syncOps, 60, 30);
        
        g2.setColor(new Color(100, 116, 139));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g2.drawString("Thread-Safe Mode", 60, 48);
    }
}

/* ===================== MAIN APPLICATION ===================== */
public class Medicarapp {

    private static final AppointmentManager manager = new AppointmentManager();
    private static final DoctorUser[] doctors = {
            new DoctorUser("Dr Ahmed", "Cardiologist", "💊"),
            new DoctorUser("Dr Sara", "Neurologist", "💊"),
            new DoctorUser("Dr Ali", "Dermatologist", "💊")
    };
    
    private static final AdminUser[] admins = {
            new AdminUser("Admin User", "admin", "admin123"),
            new AdminUser("System Manager", "manager", "manager123")
    };
    
    // MODERN BLUE & TEAL THEME
    private static final Color PRIMARY_BLUE = new Color(59, 130, 246);
    private static final Color DARK_BLUE = new Color(37, 99, 235);
    private static final Color ACCENT_TEAL = new Color(20, 184, 166);
    private static final Color DARK_TEAL = new Color(13, 148, 136);
    private static final Color BG_GRADIENT_START = new Color(241, 245, 249);
    private static final Color BG_GRADIENT_END = new Color(226, 232, 240);
    private static final Color WHITE_BOX = new Color(255, 255, 255);
    private static final Color BORDER_SOFT = new Color(203, 213, 225);
    private static final Color SUCCESS_GREEN = new Color(16, 185, 129);
    private static final Color TEXT_DARK = new Color(30, 41, 59);
    private static final Color TEXT_LIGHT = new Color(100, 116, 139);
    private static final Color LIGHT_GREY = new Color(248, 250, 252);
    private static final Color PURPLE_ACCENT = new Color(139, 92, 246);
    private static final Color ORANGE_ACCENT = new Color(251, 146, 60);

    public static JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(15, 23, 42),
                    getWidth(), 0, new Color(30, 41, 59)
                );
                g2.setPaint(gradient);
                g2.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        topBar.setOpaque(false);
        topBar.setPreferredSize(new Dimension(0, 95));
        topBar.setBorder(BorderFactory.createEmptyBorder(0, 40, 0, 40));
        
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 15));
        brandPanel.setOpaque(false);
        
        ImageIcon icon = new ImageIcon("icons/medical.png");
        Image img = icon.getImage().getScaledInstance(48, 48, Image.SCALE_SMOOTH);
        JLabel iconLabel = new JLabel(new ImageIcon(img));

        JLabel titleLabel = new JLabel("MediCare Pro");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel subtitleLabel = new JLabel("Professional Healthcare Management");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(148, 163, 184));
        
        JPanel textPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(titleLabel);
        textPanel.add(subtitleLabel);
        
        brandPanel.add(iconLabel);
        brandPanel.add(textPanel);
        topBar.add(brandPanel, BorderLayout.WEST);
        return topBar;
    }

    private static boolean showLoginDialog(JFrame parent, String role) {
        JPanel loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setBackground(WHITE_BOX);
        loginPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel titleLabel = new JLabel(role + " Login", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(PRIMARY_BLUE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        loginPanel.add(titleLabel, gbc);
        
        gbc.gridy++;
        gbc.gridwidth = 1;
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginPanel.add(usernameLabel, gbc);
        
        gbc.gridx = 1;
        JTextField usernameField = new JTextField(15);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameField.setPreferredSize(new Dimension(200, 35));
        loginPanel.add(usernameField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginPanel.add(passwordLabel, gbc);
        
        gbc.gridx = 1;
        JPasswordField passwordField = new JPasswordField(15);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setPreferredSize(new Dimension(200, 35));
        loginPanel.add(passwordField, gbc);
        
        int result = JOptionPane.showConfirmDialog(parent, loginPanel, role + " Login", 
                                                   JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            
            for (AdminUser admin : admins) {
                if (admin.getUsername().equals(username) && admin.getPassword().equals(password)) {
                    return true;
                }
            }
            JOptionPane.showMessageDialog(parent, "Invalid credentials!", "Login Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return false;
    }

    private static RoundedPanel createRoleBox(
        String iconPath,
        String roleName,
        Runnable onEnterClicked,
        int height,
        Color buttonColor,
        Color buttonHover
    ) {
        RoundedPanel box = new RoundedPanel(WHITE_BOX, BORDER_SOFT, 20);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.setBorder(BorderFactory.createEmptyBorder(30, 25, 30, 25));

        ImageIcon icon = new ImageIcon(iconPath);
        Image img = icon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
        JLabel iconLabel = new JLabel(new ImageIcon(img));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel roleLabel = new JLabel(roleName);
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        roleLabel.setForeground(TEXT_DARK);
        roleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        ProfessionalButton enterButton = new ProfessionalButton("Enter", buttonColor, buttonHover, buttonColor);
        enterButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        enterButton.addActionListener(e -> onEnterClicked.run());

        box.add(Box.createVerticalGlue());
        box.add(iconLabel);
        box.add(Box.createRigidArea(new Dimension(0, 15)));
        box.add(roleLabel);
        box.add(Box.createRigidArea(new Dimension(0, 25)));
        box.add(enterButton);
        box.add(Box.createVerticalGlue());

        box.setPreferredSize(new Dimension(320, height));
        return box;
    }

    private static void startPatientModule() {
        JFrame patientFrame = new JFrame("Patient - Appointment Booking");
        patientFrame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        patientFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        patientFrame.setLayout(new BorderLayout());

        patientFrame.add(createTopBar(), BorderLayout.NORTH);

        RoundedPanel card = new RoundedPanel(WHITE_BOX, BORDER_SOFT, 18);
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(50, 60, 50, 60));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        headerPanel.setOpaque(false);
        
        ImageIcon avatarIcon = new ImageIcon("icons/patient.png");
        Image avatarImg = avatarIcon.getImage().getScaledInstance(70, 70, Image.SCALE_SMOOTH);
        JLabel avatarLabel = new JLabel(new ImageIcon(avatarImg));
        
        JLabel headingLabel = new JLabel("Book Your Appointment");
        headingLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        headingLabel.setForeground(TEXT_DARK);
        
        headerPanel.add(avatarLabel, BorderLayout.WEST);
        headerPanel.add(headingLabel);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        card.add(headerPanel, gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        gbc.gridx = 0;

        JLabel nameLabel = new JLabel("Patient Name");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLabel.setForeground(TEXT_DARK);
        card.add(nameLabel, gbc);

        gbc.gridx = 1;
        JTextField nameField = new JTextField();
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        nameField.setPreferredSize(new Dimension(320, 45));
        nameField.setBorder(new LineBorder(BORDER_SOFT, 2, true));
        card.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;

        JLabel doctorLabel = new JLabel("Select Your Doctor");
        doctorLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        doctorLabel.setForeground(TEXT_DARK);
        card.add(doctorLabel, gbc);

        gbc.gridy++;
        JPanel doctorPanel = new JPanel(new GridLayout(1, doctors.length, 15, 0));
        doctorPanel.setOpaque(false);

        JToggleButton[] docButtons = new JToggleButton[doctors.length];
        ButtonGroup group = new ButtonGroup();

        Color[] buttonColors = {ACCENT_TEAL, PRIMARY_BLUE, PURPLE_ACCENT};

        for (int i = 0; i < doctors.length; i++) {
            JToggleButton btn = new JToggleButton(
                "<html><center>" + doctors[i].getImageEmoji() +
                "<br><b>" + doctors[i].getName() +
                "</b><br><span style='font-size:12px;color:#64748b'>" +
                doctors[i].getSpecialization() + "</span></center></html>"
            );

            btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            btn.setFocusPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setPreferredSize(new Dimension(200, 120));

            btn.setBackground(WHITE_BOX);
            btn.setForeground(TEXT_DARK);
            btn.setBorder(new LineBorder(BORDER_SOFT, 2, true));
            
            final Color selectedColor = buttonColors[i % buttonColors.length];
            btn.addChangeListener(e -> {
                if (btn.isSelected()) {
                    btn.setBackground(selectedColor);
                    btn.setForeground(Color.WHITE);
                } else {
                    btn.setBackground(WHITE_BOX);
                    btn.setForeground(TEXT_DARK);
                }
            });

            doctorPanel.add(btn);
            group.add(btn);
            docButtons[i] = btn;
        }

        card.add(doctorPanel, gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        gbc.gridx = 0;

        JLabel dateLabel = new JLabel("Appointment Date");
        dateLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        dateLabel.setForeground(TEXT_DARK);
        card.add(dateLabel, gbc);

        gbc.gridx = 1;
        SpinnerDateModel dateModel = new SpinnerDateModel();
        JSpinner dateSpinner = new JSpinner(dateModel);
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "dd-MM-yyyy"));
        dateSpinner.setPreferredSize(new Dimension(320, 45));
        card.add(dateSpinner, gbc);

        gbc.gridy++;
        gbc.gridx = 0;

        JLabel timeLabel = new JLabel("Appointment Time");
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        timeLabel.setForeground(TEXT_DARK);
        card.add(timeLabel, gbc);

        gbc.gridx = 1;
        JComboBox<String> timeCombo = new JComboBox<>(
            new String[]{"09:00 AM", "10:00 AM", "11:00 AM",
                         "12:00 PM", "02:00 PM", "03:00 PM", "04:00 PM", "05:00 PM"}
        );
        timeCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        timeCombo.setPreferredSize(new Dimension(320, 45));
        card.add(timeCombo, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;

        ProfessionalButton submitButton = new ProfessionalButton("Book Appointment", PRIMARY_BLUE, DARK_BLUE, PRIMARY_BLUE);
        submitButton.setPreferredSize(new Dimension(350, 58));
        submitButton.setFont(new Font("Segoe UI", Font.BOLD, 16));

        submitButton.addActionListener(e -> {
            String pname = nameField.getText().trim();
            DoctorUser selectedDoctor = null;

            for (int i = 0; i < docButtons.length; i++) {
                if (docButtons[i].isSelected()) {
                    selectedDoctor = doctors[i];
                }
            }

            String date = new SimpleDateFormat("dd-MM-yyyy").format(dateModel.getDate());
            String time = (String) timeCombo.getSelectedItem();

            if (pname.isEmpty() || selectedDoctor == null) {
                JOptionPane.showMessageDialog(patientFrame,
                    "Please enter your name and select a doctor.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            } else {
                Appointment appt = new Appointment(pname, selectedDoctor, date, time);
                boolean added = manager.addAppointment(appt);
                if (added) {
                    JOptionPane.showMessageDialog(patientFrame, 
                        "✓ Appointment booked successfully!\nConfirmation: " + date + " at " + time,
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                    nameField.setText("");
                } else {
                    JOptionPane.showMessageDialog(patientFrame,
                        "✗ This time slot is already booked!\nPlease select another time.",
                        "Slot Unavailable", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        card.add(submitButton, gbc);

        JPanel container = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gradient = new GradientPaint(
                    0, 0, BG_GRADIENT_START,
                    0, getHeight(), BG_GRADIENT_END
                );
                g2.setPaint(gradient);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        container.add(card);

        patientFrame.add(container, BorderLayout.CENTER);
        patientFrame.setVisible(true);
    }

    private static void startDoctorModule() {
        JFrame tempFrame = new JFrame();
        if (!showLoginDialog(tempFrame, "Doctor")) {
            tempFrame.dispose();
            return;
        }
        tempFrame.dispose();
        
        JFrame doctorFrame = new JFrame("Doctor Dashboard - Manage Appointments");
        doctorFrame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        doctorFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        doctorFrame.setLayout(new BorderLayout());

        doctorFrame.add(createTopBar(), BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new BorderLayout(20, 20)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gradient = new GradientPaint(
                    0, 0, BG_GRADIENT_START,
                    0, getHeight(), BG_GRADIENT_END
                );
                g2.setPaint(gradient);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JPanel leftHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        leftHeader.setOpaque(false);
        JLabel headerIcon = new JLabel("👨‍⚕️");
        headerIcon.setFont(new Font("Segoe UI", Font.PLAIN, 45));
        JLabel heading = new JLabel("Doctor Appointments");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 32));
        heading.setForeground(TEXT_DARK);
        leftHeader.add(headerIcon);
        leftHeader.add(heading);
        headerPanel.add(leftHeader, BorderLayout.WEST);
        
        SyncStatusPanel syncPanel = new SyncStatusPanel(manager);
        headerPanel.add(syncPanel, BorderLayout.EAST);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(new String[]{"Patient", "Doctor", "Date", "Time", "Status"}, 0);
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(40);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 15));
        table.getTableHeader().setBackground(PRIMARY_BLUE);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setFillsViewportHeight(true);
        table.setGridColor(BORDER_SOFT);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? WHITE_BOX : LIGHT_GREY);
                    c.setForeground(TEXT_DARK);
                } else {
                    c.setBackground(PRIMARY_BLUE);
                    c.setForeground(Color.WHITE);
                }
                c.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(BORDER_SOFT, 2, true));
        scroll.getViewport().setBackground(LIGHT_GREY);
        mainPanel.add(scroll, BorderLayout.CENTER);

        JPanel searchPanel = new RoundedPanel(WHITE_BOX, BORDER_SOFT);
        searchPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 10));
        searchPanel.setPreferredSize(new Dimension(0, 60));

        ImageIcon searchIcon = new ImageIcon("icons/search.png");
        Image searchImg = searchIcon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
        JLabel searchLabel = new JLabel(new ImageIcon(searchImg));

        JTextField searchField = new JTextField(25);
        searchField.setPreferredSize(new Dimension(300, 40));
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setBorder(new LineBorder(BORDER_SOFT, 1, true));

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);

        mainPanel.add(searchPanel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        buttonPanel.setOpaque(false);

        ProfessionalButton refresh = new ProfessionalButton("🔄 Refresh", SUCCESS_GREEN, new Color(5, 150, 105), SUCCESS_GREEN);
        refresh.addActionListener(e -> {
            model.setRowCount(0);
            for (Appointment a : manager.getAppointments()) {
                model.addRow(new Object[]{a.patientName, a.doctor.getName(), a.date, a.time, a.status});
            }
        });

        ProfessionalButton cancel = new ProfessionalButton("❌ Cancel Selected", ORANGE_ACCENT, new Color(249, 115, 22), ORANGE_ACCENT);
        cancel.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow != -1) {
                String patientName = (String) model.getValueAt(selectedRow, 0);
                manager.cancelAppointment(patientName);
                model.setValueAt("Cancelled", selectedRow, 4);
                JOptionPane.showMessageDialog(doctorFrame, "✓ Appointment cancelled!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(doctorFrame, "Please select an appointment to cancel.", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String query = searchField.getText();
                model.setRowCount(0);
                if (query.isEmpty()) {
                    for (Appointment a : manager.getAppointments()) {
                        model.addRow(new Object[]{a.patientName, a.doctor.getName(), a.date, a.time, a.status});
                    }
                } else {
                    for (Appointment a : manager.searchAppointments(query)) {
                        model.addRow(new Object[]{a.patientName, a.doctor.getName(), a.date, a.time, a.status});
                    }
                }
            }
        });

        buttonPanel.add(refresh);
        buttonPanel.add(cancel);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        doctorFrame.add(mainPanel);
        doctorFrame.setVisible(true);
    }

    private static void startAdminModule() {
        JFrame tempFrame = new JFrame();
        if (!showLoginDialog(tempFrame, "Admin")) {
            tempFrame.dispose();
            return;
        }
        tempFrame.dispose();
        
        JFrame adminFrame = new JFrame("Admin Panel - System Management");
        adminFrame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        adminFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        adminFrame.setLayout(new BorderLayout());

        adminFrame.add(createTopBar(), BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new BorderLayout(20, 20)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gradient = new GradientPaint(
                    0, 0, BG_GRADIENT_START,
                    0, getHeight(), BG_GRADIENT_END
                );
                g2.setPaint(gradient);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JPanel leftHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        leftHeader.setOpaque(false);

        ImageIcon adminIcon = new ImageIcon("icons/admin.png");
        Image adminImg = adminIcon.getImage().getScaledInstance(42, 42, Image.SCALE_SMOOTH);
        JLabel headerIcon = new JLabel(new ImageIcon(adminImg));

        JLabel heading = new JLabel("System Management");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 32));
        heading.setForeground(TEXT_DARK);

        leftHeader.add(headerIcon);
        leftHeader.add(heading);
        headerPanel.add(leftHeader, BorderLayout.WEST);

        SyncStatusPanel syncPanel = new SyncStatusPanel(manager);
        headerPanel.add(syncPanel, BorderLayout.EAST);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(new String[]{"Patient", "Doctor", "Date", "Time", "Status", "Created"}, 0);
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(40);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 15));
        table.getTableHeader().setBackground(PURPLE_ACCENT);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setFillsViewportHeight(true);
        table.setGridColor(BORDER_SOFT);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? WHITE_BOX : LIGHT_GREY);
                    c.setForeground(TEXT_DARK);
                } else {
                    c.setBackground(PURPLE_ACCENT);
                    c.setForeground(Color.WHITE);
                }
                c.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(BORDER_SOFT, 2, true));
        scroll.getViewport().setBackground(LIGHT_GREY);
        mainPanel.add(scroll, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        buttonPanel.setOpaque(false);

        ProfessionalButton refresh = new ProfessionalButton("🔄 Refresh", SUCCESS_GREEN, new Color(5, 150, 105), SUCCESS_GREEN);
        refresh.addActionListener(e -> {
            model.setRowCount(0);
            for (Appointment a : manager.getAppointments()) {
                model.addRow(new Object[]{a.patientName, a.doctor.getName(), a.date, a.time, a.status, a.createdAt});
            }
        });

        ProfessionalButton cancel = new ProfessionalButton("⏸️ Pause", ORANGE_ACCENT, new Color(249, 115, 22), ORANGE_ACCENT);
        cancel.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow != -1) {
                String patientName = (String) model.getValueAt(selectedRow, 0);
                manager.cancelAppointment(patientName);
                model.setValueAt("Cancelled", selectedRow, 4);
                JOptionPane.showMessageDialog(adminFrame, "✓ Appointment paused!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(adminFrame, "Please select an appointment.", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        ProfessionalButton delete = new ProfessionalButton("🗑️ Delete", new Color(239, 68, 68), new Color(220, 38, 38), new Color(239, 68, 68));
        delete.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow != -1) {
                String patientName = (String) model.getValueAt(selectedRow, 0);
                for (Appointment a : manager.getAppointments()) {
                    if (a.patientName.equals(patientName)) {
                        manager.removeAppointment(a);
                        break;
                    }
                }
                model.removeRow(selectedRow);
                JOptionPane.showMessageDialog(adminFrame, "✓ Appointment deleted!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(adminFrame, "Please select an appointment to delete.", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        buttonPanel.add(refresh);
        buttonPanel.add(cancel);
        buttonPanel.add(delete);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        adminFrame.add(mainPanel);
        adminFrame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame mainFrame = new JFrame("MediCare Pro - Healthcare Management System");
            mainFrame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            mainFrame.setLayout(new BorderLayout());

            mainFrame.add(createTopBar(), BorderLayout.NORTH);

            JPanel container = new JPanel(new GridBagLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g;
                    GradientPaint gradient = new GradientPaint(
                        0, 0, BG_GRADIENT_START,
                        0, getHeight(), BG_GRADIENT_END
                    );
                    g2.setPaint(gradient);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                }
            };

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(30, 30, 30, 30);
            gbc.gridy = 0;

            JLabel titleLabel = new JLabel("Welcome to MediCare Pro");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 40));
            titleLabel.setForeground(TEXT_DARK);
            gbc.gridx = 0;
            gbc.gridwidth = 3;
            container.add(titleLabel, gbc);
            
            JLabel subtitleLabel = new JLabel("Select Your Role to Continue");
            subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            subtitleLabel.setForeground(TEXT_LIGHT);
            gbc.gridy++;
            container.add(subtitleLabel, gbc);

            gbc.gridy++;
            gbc.gridwidth = 1;

            gbc.gridx = 0;
            container.add(
                createRoleBox(
                    "icons/patient.png",
                    "Patient",
                    Medicarapp::startPatientModule,
                    300,
                    ACCENT_TEAL,
                    DARK_TEAL
                ),
                gbc
            );

            gbc.gridx = 1;
            container.add(
                createRoleBox(
                    "icons/doctor.png",
                    "Doctor",
                    Medicarapp::startDoctorModule,
                    300,
                    PRIMARY_BLUE,
                    DARK_BLUE
                ),
                gbc
            );

            gbc.gridx = 2;
            container.add(
                createRoleBox(
                    "icons/admin.png",
                    "Admin",
                    Medicarapp::startAdminModule,
                    300,
                    PURPLE_ACCENT,
                    new Color(124, 58, 237)
                ),
                gbc
            );

            mainFrame.add(container, BorderLayout.CENTER);
            mainFrame.setVisible(true);
        });
    }
}