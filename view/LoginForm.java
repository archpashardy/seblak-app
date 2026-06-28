package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.QuadCurve2D;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import config.Koneksi;

public class LoginForm extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<String> cbRole;
    private JButton btnLogin;
    private JCheckBox chkRemember;
    private JLabel lblDateTime;
    private JButton btnTogglePassword;
    private EyeIcon eyeIcon;

    // Entrance animation variables
    private int entranceOffsetY = 30;
    private float entranceAlpha = 0.0f;
    private Timer entranceTimer;

    // Palette Colors
    private static final Color primaryColor = new Color(30, 58, 138); // Navy Blue #1E3A8A
    private static final Color accentColor = new Color(59, 130, 246);  // Sky Blue #3B82F6
    private static final Color darkBg = new Color(15, 23, 42);         // Dark Slate Black #0F172A
    private static final Color lightBg = new Color(248, 250, 252);     // Soft Gray #F8FAFC
    private static final Color textColor = new Color(15, 23, 42);      // Slate Black #0F172A
    private static final Color borderColor = new Color(226, 232, 240);  // Border Gray #E2E8F0
    private static final Color mutedText = new Color(100, 116, 139);   // Slate Gray #64748B

    public LoginForm() {
        setTitle("SEBLAK HEDON - Login POS");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 620);
        setMinimumSize(new Dimension(850, 580));
        setLocationRelativeTo(null); // Center on screen
        setResizable(true);

        // Main Panel (Split Layout: 50:50)
        JPanel mainPanel = new JPanel(new GridLayout(1, 2));
        mainPanel.setBackground(Color.WHITE);
        setContentPane(mainPanel);

        // ================= LEFT BRANDING PANEL =================
        JPanel leftPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                // Full height gradient (Slate Black to Navy Blue)
                GradientPaint gp = new GradientPaint(0, 0, darkBg, getWidth(), getHeight(), primaryColor);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                // Decorative floating circles with low opacity
                g2d.setColor(new Color(255, 255, 255, 10)); // 4% opacity white
                g2d.fillOval((int)(getWidth() * 0.1), (int)(getHeight() * 0.12), 160, 160);
                g2d.setColor(new Color(255, 255, 255, 15)); // 6% opacity white
                g2d.fillOval((int)(getWidth() * 0.72), (int)(getHeight() * 0.08), 220, 220);
                g2d.setColor(new Color(255, 255, 255, 8));  // 3% opacity white
                g2d.fillOval((int)(getWidth() * 0.18), (int)(getHeight() * 0.68), 200, 200);
                g2d.setColor(new Color(255, 255, 255, 12)); // 5% opacity white
                g2d.fillOval((int)(getWidth() * 0.76), (int)(getHeight() * 0.72), 130, 130);

                // Glassmorphism accent card shape
                int pad = 35;
                g2d.setColor(new Color(255, 255, 255, 12)); // glass background (translucent white)
                g2d.fillRoundRect(pad, pad, getWidth() - 2 * pad, getHeight() - 2 * pad, 25, 25);
                g2d.setColor(new Color(255, 255, 255, 25)); // subtle glass border
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(pad, pad, getWidth() - 2 * pad, getHeight() - 2 * pad, 25, 25);
            }
        };
        leftPanel.setLayout(new GridBagLayout());
        
        // Transparent container for branding content to keep layout clean
        JPanel brandContainer = new JPanel();
        brandContainer.setOpaque(false);
        brandContainer.setLayout(new GridBagLayout());
        
        GridBagConstraints gbcBrand = new GridBagConstraints();
        gbcBrand.gridx = 0;
        gbcBrand.gridy = 0;
        gbcBrand.insets = new Insets(10, 20, 15, 20);
        gbcBrand.anchor = GridBagConstraints.CENTER;
        
        // Large vector bowl logo (Seblak Logo)
        BowlLogo bowlLogo = new BowlLogo();
        brandContainer.add(bowlLogo, gbcBrand);

        // Main Title: SEBLAK HEDON
        JLabel lblTitle = new JLabel("SEBLAK HEDON");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 42));
        lblTitle.setForeground(Color.WHITE);
        gbcBrand.gridy = 1;
        gbcBrand.insets = new Insets(5, 20, 2, 20);
        brandContainer.add(lblTitle, gbcBrand);

        // Subtitle: Sistem Kasir Digital
        JLabel lblSubtitle = new JLabel("Sistem Kasir Digital");
        lblSubtitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblSubtitle.setForeground(new Color(147, 197, 253)); // Soft light sky blue
        gbcBrand.gridy = 2;
        gbcBrand.insets = new Insets(0, 20, 25, 20);
        brandContainer.add(lblSubtitle, gbcBrand);

        // Tagline
        JLabel lblTagline = new JLabel("Sensasi Pedas, Pelayanan Berkelas");
        lblTagline.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTagline.setForeground(new Color(226, 232, 240)); // Slate 200
        gbcBrand.gridy = 3;
        gbcBrand.insets = new Insets(15, 20, 10, 20);
        brandContainer.add(lblTagline, gbcBrand);

        // Add brand container to centered position inside leftPanel
        leftPanel.add(brandContainer);
        mainPanel.add(leftPanel);

        // ================= RIGHT PANEL =================
        // Centered Login Card
        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(lightBg);
        rightPanel.setLayout(new GridBagLayout());
        
        // Card Panel (Rounded Corner 25px, Soft Shadow, Width 420px)
        int shadowSize = 15;
        JPanel loginCard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw multi-layer soft drop shadow
                for (int i = 0; i < shadowSize; i++) {
                    int alpha = (int) (10 * (1.0 - (double) i / shadowSize)); // smooth gradient fade
                    g2d.setColor(new Color(15, 23, 42, alpha));
                    g2d.fillRoundRect(
                        shadowSize - i, 
                        shadowSize - i + 2, // shift down slightly
                        getWidth() - 2 * (shadowSize - i), 
                        getHeight() - 2 * (shadowSize - i), 
                        25 + i * 2, 
                        25 + i * 2
                    );
                }
                
                // Draw Card Background
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(shadowSize, shadowSize, getWidth() - 2 * shadowSize, getHeight() - 2 * shadowSize, 25, 25);
                g2d.dispose();
            }
        };
        loginCard.setOpaque(false);
        loginCard.setPreferredSize(new Dimension(450, 530)); // 420px width + 30px shadow padding
        loginCard.setMinimumSize(new Dimension(450, 530));
        loginCard.setMaximumSize(new Dimension(450, 530));
        loginCard.setLayout(new GridBagLayout());
        loginCard.setBorder(new EmptyBorder(25 + shadowSize, 25 + shadowSize, 20 + shadowSize, 25 + shadowSize));

        GridBagConstraints gbcCard = new GridBagConstraints();
        gbcCard.fill = GridBagConstraints.HORIZONTAL;
        gbcCard.gridx = 0;
        gbcCard.weightx = 1.0;

        // Welcome Back text
        JLabel lblWelcome = new JLabel("Welcome Back");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblWelcome.setForeground(textColor);
        lblWelcome.setHorizontalAlignment(SwingConstants.CENTER);
        gbcCard.gridy = 0;
        gbcCard.insets = new Insets(0, 0, 4, 0);
        loginCard.add(lblWelcome, gbcCard);

        // Login description
        JLabel lblLoginDesc = new JLabel("Silakan masuk menggunakan akun Anda");
        lblLoginDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblLoginDesc.setForeground(mutedText);
        lblLoginDesc.setHorizontalAlignment(SwingConstants.CENTER);
        gbcCard.gridy = 1;
        gbcCard.insets = new Insets(0, 0, 20, 0);
        loginCard.add(lblLoginDesc, gbcCard);

        // Input Focus Listener to highlight rounded field borders
        FocusListener inputFocusListener = new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                Component comp = e.getComponent();
                Container parent = comp.getParent();
                if (parent instanceof RoundedInputPanel) {
                    ((RoundedInputPanel) parent).setFocused(true);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                Component comp = e.getComponent();
                Container parent = comp.getParent();
                if (parent instanceof RoundedInputPanel) {
                    ((RoundedInputPanel) parent).setFocused(false);
                }
            }
        };

        // 1. Role Selection Label
        JLabel lblRoleTitle = new JLabel("ROLE AKSES");
        lblRoleTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblRoleTitle.setForeground(mutedText);
        gbcCard.gridy = 2;
        gbcCard.insets = new Insets(5, 0, 4, 0);
        loginCard.add(lblRoleTitle, gbcCard);

        // Role Dropdown ComboBox Container
        RoundedInputPanel roleContainer = new RoundedInputPanel();
        cbRole = new JComboBox<>(new String[]{"Admin", "Kasir", "Owner"});
        cbRole.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cbRole.setBackground(Color.WHITE);
        cbRole.setForeground(textColor);
        cbRole.setBorder(null);
        cbRole.setRenderer(new ModernComboBoxRenderer());
        cbRole.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton btn = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(mutedText);
                        // Draw chevron down arrow
                        int[] xPoints = {4, 8, 12};
                        int[] yPoints = {6, 10, 6};
                        g2.fillPolygon(xPoints, yPoints, 3);
                        g2.dispose();
                    }
                };
                btn.setBorder(null);
                btn.setContentAreaFilled(false);
                btn.setPreferredSize(new Dimension(20, 20));
                return btn;
            }
        });
        roleContainer.add(new ShieldIcon(), BorderLayout.WEST);
        roleContainer.add(cbRole, BorderLayout.CENTER);
        
        gbcCard.gridy = 3;
        gbcCard.insets = new Insets(0, 0, 12, 0);
        loginCard.add(roleContainer, gbcCard);

        // 2. Username Label
        JLabel lblUserTitle = new JLabel("USERNAME");
        lblUserTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblUserTitle.setForeground(mutedText);
        gbcCard.gridy = 4;
        gbcCard.insets = new Insets(0, 0, 4, 0);
        loginCard.add(lblUserTitle, gbcCard);

        // Username Rounded Container
        RoundedInputPanel userContainer = new RoundedInputPanel();
        txtUsername = new JTextField();
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUsername.setForeground(textColor);
        txtUsername.setOpaque(false);
        txtUsername.setBorder(null);
        txtUsername.addFocusListener(inputFocusListener);
        userContainer.add(new UserIcon(), BorderLayout.WEST);
        userContainer.add(txtUsername, BorderLayout.CENTER);

        gbcCard.gridy = 5;
        gbcCard.insets = new Insets(0, 0, 12, 0);
        loginCard.add(userContainer, gbcCard);

        // 3. Password Label
        JLabel lblPassTitle = new JLabel("PASSWORD");
        lblPassTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblPassTitle.setForeground(mutedText);
        gbcCard.gridy = 6;
        gbcCard.insets = new Insets(0, 0, 4, 0);
        loginCard.add(lblPassTitle, gbcCard);

        // Password Rounded Container
        RoundedInputPanel passContainer = new RoundedInputPanel();
        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setForeground(textColor);
        txtPassword.setOpaque(false);
        txtPassword.setBorder(null);
        txtPassword.addFocusListener(inputFocusListener);
        
        // Show/Hide Password button toggle
        eyeIcon = new EyeIcon(true);
        btnTogglePassword = new JButton(eyeIcon);
        btnTogglePassword.setBorder(null);
        btnTogglePassword.setContentAreaFilled(false);
        btnTogglePassword.setFocusPainted(false);
        btnTogglePassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTogglePassword.setPreferredSize(new Dimension(20, 20));
        
        btnTogglePassword.addActionListener(e -> {
            boolean isCrossed = !eyeIcon.isCrossed();
            eyeIcon.setCrossed(isCrossed);
            if (isCrossed) {
                txtPassword.setEchoChar('\u2022');
            } else {
                txtPassword.setEchoChar((char) 0);
            }
            btnTogglePassword.repaint();
        });

        passContainer.add(new LockIcon(), BorderLayout.WEST);
        passContainer.add(txtPassword, BorderLayout.CENTER);
        passContainer.add(btnTogglePassword, BorderLayout.EAST);

        gbcCard.gridy = 7;
        gbcCard.insets = new Insets(0, 0, 12, 0);
        loginCard.add(passContainer, gbcCard);

        // Remember Me checkbox
        chkRemember = new JCheckBox("Ingat Saya");
        chkRemember.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        chkRemember.setForeground(mutedText);
        chkRemember.setBackground(Color.WHITE);
        chkRemember.setFocusPainted(false);
        chkRemember.setOpaque(false);
        chkRemember.setIcon(new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(x, y, 16, 16, 4, 4);
                g2.setColor(borderColor);
                g2.drawRoundRect(x, y, 16, 16, 4, 4);
                g2.dispose();
            }
            @Override
            public int getIconWidth() { return 16; }
            @Override
            public int getIconHeight() { return 16; }
        });
        chkRemember.setSelectedIcon(new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(primaryColor);
                g2.fillRoundRect(x, y, 16, 16, 4, 4);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.0f));
                // Paint a small clean checkmark
                g2.drawLine(x + 4, y + 8, x + 7, y + 11);
                g2.drawLine(x + 7, y + 11, x + 12, y + 5);
                g2.dispose();
            }
            @Override
            public int getIconWidth() { return 16; }
            @Override
            public int getIconHeight() { return 16; }
        });

        gbcCard.gridy = 8;
        gbcCard.insets = new Insets(0, 2, 16, 0);
        loginCard.add(chkRemember, gbcCard);

        // Login Button (Modern Navy, smooth transition hover Sky Blue)
        btnLogin = new ModernButton("MASUK KE SISTEM");
        gbcCard.gridy = 9;
        gbcCard.insets = new Insets(0, 0, 22, 0);
        loginCard.add(btnLogin, gbcCard);

        // Date and Time (Live dynamic updates)
        lblDateTime = new JLabel();
        lblDateTime.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDateTime.setForeground(mutedText);
        lblDateTime.setHorizontalAlignment(SwingConstants.CENTER);
        
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy | HH:mm:ss", new Locale("id", "ID"));
        lblDateTime.setText(LocalDateTime.now().format(dtf));
        
        Timer clockTimer = new Timer(1000, e -> {
            lblDateTime.setText(LocalDateTime.now().format(dtf));
        });
        clockTimer.start();
        
        gbcCard.gridy = 10;
        gbcCard.insets = new Insets(0, 0, 5, 0);
        loginCard.add(lblDateTime, gbcCard);

        // Version Info
        JLabel lblVersion = new JLabel("Seblak Hedon POS v1.0");
        lblVersion.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblVersion.setForeground(new Color(148, 163, 184)); // Slate 400
        lblVersion.setHorizontalAlignment(SwingConstants.CENTER);
        gbcCard.gridy = 11;
        gbcCard.insets = new Insets(0, 0, 0, 0);
        loginCard.add(lblVersion, gbcCard);

        // Wrapper Panel with entrance translation and alpha
        JPanel cardWrapper = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintChildren(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, entranceAlpha));
                g2.translate(0, entranceOffsetY);
                super.paintChildren(g2);
                g2.dispose();
            }
        };
        cardWrapper.setOpaque(false);
        cardWrapper.add(loginCard);

        // Add Card wrapper to right Panel
        rightPanel.add(cardWrapper);
        mainPanel.add(rightPanel);

        // Launch entrance animation timer
        entranceTimer = new Timer(15, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                entranceOffsetY -= 2;
                entranceAlpha += 0.05f;
                if (entranceOffsetY <= 0) {
                    entranceOffsetY = 0;
                }
                if (entranceAlpha >= 1.0f) {
                    entranceAlpha = 1.0f;
                    entranceTimer.stop();
                }
                rightPanel.repaint();
            }
        });
        entranceTimer.start();

        // Connect Login Actions
        btnLogin.addActionListener(e -> prosesLogin());
        txtPassword.addActionListener(e -> prosesLogin());
        txtUsername.addActionListener(e -> prosesLogin());

        setVisible(true);
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String selectedRole = (String) cbRole.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                    "Username dan Password tidak boleh kosong!", 
                    "Peringatan", 
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Connection conn = Koneksi.connect();
            if (conn == null) {
                JOptionPane.showMessageDialog(this, 
                        "Gagal menyambungkan ke database! Pastikan MySQL berjalan di port 3306.", 
                        "Error Database", 
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            String sql = "SELECT * FROM users WHERE username=? AND password=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int userId = rs.getInt("id");
                String usernameVal = rs.getString("username");
                String role = rs.getString("role");

                // Validate matching role
                if (!role.equalsIgnoreCase(selectedRole)) {
                    JOptionPane.showMessageDialog(this, 
                            "Akses ditolak! Akun Anda terdaftar sebagai " + role.toUpperCase() + ", bukan sebagai " + selectedRole.toUpperCase() + ".", 
                            "Login Gagal", 
                            JOptionPane.WARNING_MESSAGE);
                    conn.close();
                    return;
                }

                JOptionPane.showMessageDialog(this, 
                        "Login Berhasil! Selamat datang " + usernameVal + " (" + role.toUpperCase() + ").", 
                        "Sukses", 
                        JOptionPane.INFORMATION_MESSAGE);

                // Open dashboard based on role
                if ("admin".equalsIgnoreCase(role)) {
                    new AdminDashboard(userId, usernameVal);
                } else if ("kasir".equalsIgnoreCase(role)) {
                    new KasirDashboard(userId, usernameVal);
                } else if ("owner".equalsIgnoreCase(role)) {
                    new OwnerDashboard(userId, usernameVal);
                } else {
                    JOptionPane.showMessageDialog(this, "Role tidak dikenali!", "Error", JOptionPane.ERROR_MESSAGE);
                    conn.close();
                    return;
                }

                conn.close();
                dispose(); // Close login window
            } else {
                JOptionPane.showMessageDialog(this, 
                        "Username atau Password salah!", 
                        "Login Gagal", 
                        JOptionPane.ERROR_MESSAGE);
                conn.close();
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                    "Error: " + e.getMessage(), 
                    "Error Sistem", 
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    // ================= CUSTOM HELPER CLASSES & RENDERING =================

    // Custom Round border field wrapper panel
    private static class RoundedInputPanel extends JPanel {
        private final int roundRadius = 15;
        private Color currentBorderColor = borderColor;

        public RoundedInputPanel() {
            setOpaque(false);
            setLayout(new BorderLayout(10, 0));
            setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(Color.WHITE);
            g2d.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, roundRadius, roundRadius);

            g2d.setColor(currentBorderColor);
            g2d.setStroke(new BasicStroke(1.5f));
            g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, roundRadius, roundRadius);
            g2d.dispose();
            super.paintComponent(g);
        }

        public void setFocused(boolean focused) {
            this.currentBorderColor = focused ? accentColor : borderColor;
            repaint();
        }
    }

    // Custom Combo Box list cell renderer (with custom padding & selection highlights)
    private static class ModernComboBoxRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            lbl.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            if (isSelected) {
                lbl.setBackground(primaryColor);
                lbl.setForeground(Color.WHITE);
            } else {
                lbl.setBackground(Color.WHITE);
                lbl.setForeground(textColor);
            }
            return lbl;
        }
    }

    // Custom Button with smooth hover fade transition
    private static class ModernButton extends JButton {
        private float hoverPercent = 0.0f;
        private Timer hoverTimer;
        private final Color colorStart = primaryColor;
        private final Color colorEnd = accentColor;

        public ModernButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    fadeButton(true);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    fadeButton(false);
                }
            });
        }

        private void fadeButton(boolean fadeIn) {
            if (hoverTimer != null && hoverTimer.isRunning()) {
                hoverTimer.stop();
            }
            hoverTimer = new Timer(15, e -> {
                if (fadeIn) {
                    hoverPercent += 0.1f;
                    if (hoverPercent >= 1.0f) {
                        hoverPercent = 1.0f;
                        hoverTimer.stop();
                    }
                } else {
                    hoverPercent -= 0.1f;
                    if (hoverPercent <= 0.0f) {
                        hoverPercent = 0.0f;
                        hoverTimer.stop();
                    }
                }
                repaint();
            });
            hoverTimer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Interpolate colors between Dark Navy and Sky Blue
            int r = (int) (colorStart.getRed() + hoverPercent * (colorEnd.getRed() - colorStart.getRed()));
            int gr = (int) (colorStart.getGreen() + hoverPercent * (colorEnd.getGreen() - colorStart.getGreen()));
            int b = (int) (colorStart.getBlue() + hoverPercent * (colorEnd.getBlue() - colorStart.getBlue()));
            g2.setColor(new Color(r, gr, b));

            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ================= CUSTOM VECTOR ICONS (Graphics2D) =================

    // Modern Bowl Logo representing the Seblak restaurant
    private static class BowlLogo extends JComponent {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(Color.WHITE);
            
            // Draw Steam rising from bowl
            g2.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // Steam line 1
            g2.draw(new QuadCurve2D.Float(w / 2 - 16, h / 2 - 15, w / 2 - 20, h / 2 - 25, w / 2 - 16, h / 2 - 35));
            // Steam line 2 (center)
            g2.draw(new QuadCurve2D.Float(w / 2 - 2, h / 2 - 15, w / 2 + 2, h / 2 - 27, w / 2 - 2, h / 2 - 40));
            // Steam line 3
            g2.draw(new QuadCurve2D.Float(w / 2 + 12, h / 2 - 15, w / 2 + 8, h / 2 - 25, w / 2 + 12, h / 2 - 35));

            // Draw Chopsticks
            g2.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // Chopstick 1
            g2.drawLine(w / 2 + 8, h / 2 - 5, w / 2 - 24, h / 2 - 32);
            // Chopstick 2
            g2.drawLine(w / 2 + 16, h / 2 - 5, w / 2 - 16, h / 2 - 32);

            // Draw Bowl Rim (Rounded bar)
            g2.fillRoundRect(w / 2 - 36, h / 2 - 4, 72, 6, 4, 4);

            // Draw Bowl Body (filled arc)
            g2.fillArc(w / 2 - 30, h / 2, 60, 40, 180, 180);

            g2.dispose();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(100, 100);
        }
    }

    // User Silhouette Icon for username container
    private static class UserIcon extends JComponent {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(mutedText);
            
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            
            // Draw head
            g2.fillOval(cx - 5, cy - 8, 10, 10);
            
            // Draw shoulders
            g2.fillArc(cx - 8, cy + 1, 16, 12, 0, 180);
            g2.dispose();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(18, 18);
        }
    }

    // Lock Icon for password container
    private static class LockIcon extends JComponent {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(mutedText);

            int cx = getWidth() / 2;
            int cy = getHeight() / 2;

            // Draw lock body
            g2.fillRoundRect(cx - 7, cy - 1, 14, 9, 3, 3);

            // Draw lock shackle
            g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new QuadCurve2D.Float(cx - 4, cy - 1, cx - 4, cy - 7, cx, cy - 7));
            g2.draw(new QuadCurve2D.Float(cx, cy - 7, cx + 4, cy - 7, cx + 4, cy - 1));
            
            // Draw small keyhole dot
            g2.setColor(Color.WHITE);
            g2.fillOval(cx - 1, cy + 2, 2, 2);
            g2.dispose();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(18, 18);
        }
    }

    // Shield Icon for role dropdown container
    private static class ShieldIcon extends JComponent {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(mutedText);

            int cx = getWidth() / 2;
            int cy = getHeight() / 2;

            int[] xPoints = {cx, cx + 7, cx + 7, cx, cx - 7, cx - 7};
            int[] yPoints = {cy - 8, cy - 6, cy + 1, cy + 8, cy + 1, cy - 6};
            g2.fillPolygon(xPoints, yPoints, 6);
            
            // Draw minor accent line inside shield
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawLine(cx, cy - 5, cx, cy + 5);
            g2.dispose();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(18, 18);
        }
    }

    // Interactive Eye Icon for password toggling
    private static class EyeIcon implements Icon {
        private boolean crossed;

        public EyeIcon(boolean crossed) {
            this.crossed = crossed;
        }

        public boolean isCrossed() {
            return crossed;
        }

        public void setCrossed(boolean crossed) {
            this.crossed = crossed;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(mutedText);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Eye outer curves
            g2.draw(new QuadCurve2D.Float(x, y + 8, x + 8, y + 1, x + 16, y + 8));
            g2.draw(new QuadCurve2D.Float(x, y + 8, x + 8, y + 15, x + 16, y + 8));

            // Center pupil
            g2.fillOval(x + 5, y + 5, 6, 6);

            if (crossed) {
                // Diagonal crossed line (shows password is hidden)
                g2.setColor(new Color(239, 68, 68)); // Slate Red #EF4444
                g2.setStroke(new BasicStroke(2.0f));
                g2.drawLine(x + 2, y + 2, x + 14, y + 14);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 16;
        }

        @Override
        public int getIconHeight() {
            return 16;
        }
    }
}
