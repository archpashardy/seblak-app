package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.QuadCurve2D;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import config.Koneksi;

public class AdminDashboard extends JFrame {

    private JTextField txtIdMenu, txtNamaMenu, txtHarga;
    private JComboBox<String> cbKategori, cbStatus;
    private JTable tblMenu;
    private DefaultTableModel tableModel;

    // Palette Colors
    private static final Color primaryColor = new Color(30, 58, 138); // Elegant Navy
    private static final Color accentColor = new Color(59, 130, 246);  // Sky Blue
    private static final Color darkBg = new Color(15, 23, 42);         // Slate Black
    private static final Color lightBg = new Color(248, 250, 252);     // Soft Gray #F8FAFC
    private static final Color textColor = new Color(15, 23, 42);      // Slate 900
    private static final Color borderColor = new Color(226, 232, 240);  // Slate 200
    private static final Color mutedText = new Color(100, 116, 139);   // Slate Gray #64748B

    private int adminId;
    private String adminUsername;

    public AdminDashboard(int adminId, String adminUsername) {
        this.adminId = adminId;
        this.adminUsername = adminUsername;

        setTitle("SEBLAK HEDON - Dashboard Admin");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 680);
        setLocationRelativeTo(null); // Center on screen
        setMinimumSize(new Dimension(950, 600));

        // Main Layout
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(lightBg);
        setContentPane(container);

        // ================= TOP HEADER PANEL =================
        JPanel headerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, darkBg, getWidth(), 0, primaryColor);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        headerPanel.setBorder(new EmptyBorder(12, 25, 12, 25));

        // Left Branding in Header
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandPanel.setOpaque(false);
        
        BowlLogo headerLogo = new BowlLogo(30);
        brandPanel.add(headerLogo);

        JLabel lblTitle = new JLabel("SEBLAK HEDON");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        brandPanel.add(lblTitle);

        JLabel lblSubTitle = new JLabel("|  Kelola Menu & Topping");
        lblSubTitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubTitle.setForeground(new Color(191, 219, 254)); // soft blue
        brandPanel.add(lblSubTitle);

        headerPanel.add(brandPanel, BorderLayout.WEST);

        // User info & Logout button in header
        JPanel userInfoPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        userInfoPanel.setOpaque(false);

        // Profile pill badge
        JPanel profilePill = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 20)); // glass white
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2.dispose();
            }
        };
        profilePill.setOpaque(false);

        JLabel lblUser = new JLabel("ADMIN: " + adminUsername.toUpperCase());
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUser.setForeground(new Color(241, 245, 249));
        profilePill.add(lblUser);
        userInfoPanel.add(profilePill);

        // Modern logout button
        JButton btnLogout = new ModernButton("LOGOUT", new Color(220, 38, 38), new Color(239, 68, 68));
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnLogout.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        btnLogout.addActionListener(e -> logout());
        userInfoPanel.add(btnLogout);

        headerPanel.add(userInfoPanel, BorderLayout.EAST);
        container.add(headerPanel, BorderLayout.NORTH);

        // ================= TABBED PANE (MODERN FLAT STYLE) =================
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.setBackground(lightBg);
        tabbedPane.setFocusable(false);
        container.add(tabbedPane, BorderLayout.CENTER);

        // Input Focus Listener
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

        // ================= TAB 1: KELOLA MENU =================
        JPanel bodyPanel = new JPanel(new GridBagLayout());
        bodyPanel.setBackground(lightBg);
        bodyPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 10, 0, 10);
        gbc.weighty = 1.0;

        // --- LEFT SIDE: FORM CONTAINER (CARD) ---
        RoundedPanel formCard = new RoundedPanel(20, Color.WHITE, true);
        formCard.setLayout(new GridBagLayout());
        formCard.setBorder(new EmptyBorder(25, 25, 25, 25));
        
        GridBagConstraints gbcForm = new GridBagConstraints();
        gbcForm.fill = GridBagConstraints.HORIZONTAL;
        gbcForm.insets = new Insets(6, 0, 6, 0);
        gbcForm.gridx = 0;
        gbcForm.weightx = 1.0;

        // Header Form
        JLabel lblFormHeader = new JLabel("Data Menu Baru");
        lblFormHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblFormHeader.setForeground(textColor);
        gbcForm.gridy = 0;
        gbcForm.insets = new Insets(0, 0, 12, 0);
        formCard.add(lblFormHeader, gbcForm);

        // ID Menu (Disabled)
        JLabel lblId = new JLabel("ID MENU (OTOMATIS)");
        lblId.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblId.setForeground(mutedText);
        gbcForm.gridy = 1;
        gbcForm.insets = new Insets(5, 0, 4, 0);
        formCard.add(lblId, gbcForm);

        RoundedInputPanel idContainer = new RoundedInputPanel();
        txtIdMenu = new JTextField();
        txtIdMenu.setEditable(false);
        txtIdMenu.setBackground(new Color(248, 250, 252)); // Slate 50 background
        txtIdMenu.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txtIdMenu.setForeground(mutedText);
        txtIdMenu.setOpaque(false);
        txtIdMenu.setBorder(null);
        idContainer.add(txtIdMenu, BorderLayout.CENTER);
        gbcForm.gridy = 2;
        gbcForm.insets = new Insets(0, 0, 10, 0);
        formCard.add(idContainer, gbcForm);

        // Nama Menu
        JLabel lblNama = new JLabel("NAMA MENU");
        lblNama.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblNama.setForeground(mutedText);
        gbcForm.gridy = 3;
        gbcForm.insets = new Insets(5, 0, 4, 0);
        formCard.add(lblNama, gbcForm);

        RoundedInputPanel namaContainer = new RoundedInputPanel();
        txtNamaMenu = new JTextField();
        txtNamaMenu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtNamaMenu.setForeground(textColor);
        txtNamaMenu.setOpaque(false);
        txtNamaMenu.setBorder(null);
        txtNamaMenu.addFocusListener(inputFocusListener);
        namaContainer.add(txtNamaMenu, BorderLayout.CENTER);
        gbcForm.gridy = 4;
        gbcForm.insets = new Insets(0, 0, 10, 0);
        formCard.add(namaContainer, gbcForm);

        // Kategori
        JLabel lblKategori = new JLabel("KATEGORI");
        lblKategori.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblKategori.setForeground(mutedText);
        gbcForm.gridy = 5;
        gbcForm.insets = new Insets(5, 0, 4, 0);
        formCard.add(lblKategori, gbcForm);

        RoundedInputPanel kategoriContainer = new RoundedInputPanel();
        cbKategori = new JComboBox<>(new String[]{"makanan", "minuman"});
        cbKategori.setBackground(Color.WHITE);
        cbKategori.setForeground(textColor);
        cbKategori.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbKategori.setBorder(null);
        cbKategori.setRenderer(new ModernComboBoxRenderer());
        cbKategori.setUI(new FlatComboBoxUI());
        kategoriContainer.add(cbKategori, BorderLayout.CENTER);
        gbcForm.gridy = 6;
        gbcForm.insets = new Insets(0, 0, 10, 0);
        formCard.add(kategoriContainer, gbcForm);

        // Harga
        JLabel lblHarga = new JLabel("HARGA (Rp)");
        lblHarga.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblHarga.setForeground(mutedText);
        gbcForm.gridy = 7;
        gbcForm.insets = new Insets(5, 0, 4, 0);
        formCard.add(lblHarga, gbcForm);

        RoundedInputPanel hargaContainer = new RoundedInputPanel();
        txtHarga = new JTextField();
        txtHarga.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtHarga.setForeground(textColor);
        txtHarga.setOpaque(false);
        txtHarga.setBorder(null);
        txtHarga.addFocusListener(inputFocusListener);
        hargaContainer.add(txtHarga, BorderLayout.CENTER);
        gbcForm.gridy = 8;
        gbcForm.insets = new Insets(0, 0, 10, 0);
        formCard.add(hargaContainer, gbcForm);

        // Status
        JLabel lblStatus = new JLabel("STATUS");
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblStatus.setForeground(mutedText);
        gbcForm.gridy = 9;
        gbcForm.insets = new Insets(5, 0, 4, 0);
        formCard.add(lblStatus, gbcForm);

        RoundedInputPanel statusContainer = new RoundedInputPanel();
        cbStatus = new JComboBox<>(new String[]{"aktif", "nonaktif"});
        cbStatus.setBackground(Color.WHITE);
        cbStatus.setForeground(textColor);
        cbStatus.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbStatus.setBorder(null);
        cbStatus.setRenderer(new ModernComboBoxRenderer());
        cbStatus.setUI(new FlatComboBoxUI());
        statusContainer.add(cbStatus, BorderLayout.CENTER);
        gbcForm.gridy = 10;
        gbcForm.insets = new Insets(0, 0, 20, 0);
        formCard.add(statusContainer, gbcForm);

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        buttonPanel.setOpaque(false);

        JButton btnTambah = new ModernButton("Tambah", primaryColor, accentColor);
        JButton btnUbah = new ModernButton("Ubah", new Color(13, 148, 136), new Color(20, 184, 166)); // Teal
        JButton btnHapus = new ModernButton("Hapus", new Color(225, 29, 72), new Color(244, 63, 94));  // Rose
        JButton btnBersih = new ModernButton("Reset", new Color(71, 85, 105), new Color(100, 116, 139)); // Slate

        buttonPanel.add(btnTambah);
        buttonPanel.add(btnUbah);
        buttonPanel.add(btnHapus);
        buttonPanel.add(btnBersih);

        gbcForm.gridy = 11;
        gbcForm.insets = new Insets(5, 0, 0, 0);
        formCard.add(buttonPanel, gbcForm);

        gbc.gridx = 0;
        gbc.weightx = 0.34;
        bodyPanel.add(formCard, gbc);

        // --- RIGHT SIDE: TABLE CONTAINER ---
        RoundedPanel tableContainer = new RoundedPanel(20, Color.WHITE, true);
        tableContainer.setLayout(new BorderLayout());
        tableContainer.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblTableTitle = new JLabel("Daftar Menu Seblak Hedon");
        lblTableTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTableTitle.setForeground(textColor);
        lblTableTitle.setBorder(new EmptyBorder(0, 0, 15, 0));
        tableContainer.add(lblTableTitle, BorderLayout.NORTH);

        // Table Model
        tableModel = new DefaultTableModel(new String[]{"ID Menu", "Nama Menu", "Kategori", "Harga", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblMenu = new JTable(tableModel);
        styleTable(tblMenu);

        JScrollPane scrollPane = new JScrollPane(tblMenu);
        scrollPane.setBorder(BorderFactory.createLineBorder(borderColor));
        tableContainer.add(scrollPane, BorderLayout.CENTER);

        gbc.gridx = 1;
        gbc.weightx = 0.66;
        bodyPanel.add(tableContainer, gbc);

        tabbedPane.addTab("Kelola Menu", bodyPanel);

        // ================= TAB 2: KELOLA TOPPING =================
        JPanel toppingPanel = new JPanel(new GridBagLayout());
        toppingPanel.setBackground(lightBg);
        toppingPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbcTop = new GridBagConstraints();
        gbcTop.fill = GridBagConstraints.BOTH;
        gbcTop.insets = new Insets(0, 10, 0, 10);
        gbcTop.weighty = 1.0;

        // Form Topping Card
        RoundedPanel toppingCard = new RoundedPanel(20, Color.WHITE, true);
        toppingCard.setLayout(new GridBagLayout());
        toppingCard.setBorder(new EmptyBorder(25, 25, 25, 25));

        GridBagConstraints gbcTopForm = new GridBagConstraints();
        gbcTopForm.fill = GridBagConstraints.HORIZONTAL;
        gbcTopForm.insets = new Insets(6, 0, 6, 0);
        gbcTopForm.gridx = 0;
        gbcTopForm.weightx = 1.0;

        JLabel lblTopHeader = new JLabel("Data Topping Baru");
        lblTopHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTopHeader.setForeground(textColor);
        gbcTopForm.gridy = 0;
        gbcTopForm.insets = new Insets(0, 0, 12, 0);
        toppingCard.add(lblTopHeader, gbcTopForm);

        // ID Topping (Disabled)
        JLabel lblIdTopping = new JLabel("ID TOPPING (OTOMATIS)");
        lblIdTopping.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblIdTopping.setForeground(mutedText);
        gbcTopForm.gridy = 1;
        gbcTopForm.insets = new Insets(5, 0, 4, 0);
        toppingCard.add(lblIdTopping, gbcTopForm);

        RoundedInputPanel idTopContainer = new RoundedInputPanel();
        JTextField txtIdTopping = new JTextField();
        txtIdTopping.setEditable(false);
        txtIdTopping.setBackground(new Color(248, 250, 252));
        txtIdTopping.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txtIdTopping.setForeground(mutedText);
        txtIdTopping.setOpaque(false);
        txtIdTopping.setBorder(null);
        idTopContainer.add(txtIdTopping, BorderLayout.CENTER);
        gbcTopForm.gridy = 2;
        gbcTopForm.insets = new Insets(0, 0, 10, 0);
        toppingCard.add(idTopContainer, gbcTopForm);

        // Nama Topping
        JLabel lblNamaTopping = new JLabel("NAMA TOPPING");
        lblNamaTopping.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblNamaTopping.setForeground(mutedText);
        gbcTopForm.gridy = 3;
        gbcTopForm.insets = new Insets(5, 0, 4, 0);
        toppingCard.add(lblNamaTopping, gbcTopForm);

        RoundedInputPanel namaTopContainer = new RoundedInputPanel();
        JTextField txtNamaTopping = new JTextField();
        txtNamaTopping.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtNamaTopping.setForeground(textColor);
        txtNamaTopping.setOpaque(false);
        txtNamaTopping.setBorder(null);
        txtNamaTopping.addFocusListener(inputFocusListener);
        namaTopContainer.add(txtNamaTopping, BorderLayout.CENTER);
        gbcTopForm.gridy = 4;
        gbcTopForm.insets = new Insets(0, 0, 10, 0);
        toppingCard.add(namaTopContainer, gbcTopForm);

        // Harga Topping
        JLabel lblHargaTopping = new JLabel("HARGA TOPPING (Rp)");
        lblHargaTopping.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblHargaTopping.setForeground(mutedText);
        gbcTopForm.gridy = 5;
        gbcTopForm.insets = new Insets(5, 0, 4, 0);
        toppingCard.add(lblHargaTopping, gbcTopForm);

        RoundedInputPanel hargaTopContainer = new RoundedInputPanel();
        JTextField txtHargaTopping = new JTextField();
        txtHargaTopping.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtHargaTopping.setForeground(textColor);
        txtHargaTopping.setOpaque(false);
        txtHargaTopping.setBorder(null);
        txtHargaTopping.addFocusListener(inputFocusListener);
        hargaTopContainer.add(txtHargaTopping, BorderLayout.CENTER);
        gbcTopForm.gridy = 6;
        gbcTopForm.insets = new Insets(0, 0, 20, 0);
        toppingCard.add(hargaTopContainer, gbcTopForm);

        // Topping Buttons
        JPanel topButtons = new JPanel(new GridLayout(1, 3, 8, 8));
        topButtons.setOpaque(false);
        JButton btnAddTop = new ModernButton("Tambah", primaryColor, accentColor);
        JButton btnEditTop = new ModernButton("Ubah", new Color(13, 148, 136), new Color(20, 184, 166));
        JButton btnDelTop = new ModernButton("Hapus", new Color(225, 29, 72), new Color(244, 63, 94));
        topButtons.add(btnAddTop);
        topButtons.add(btnEditTop);
        topButtons.add(btnDelTop);

        gbcTopForm.gridy = 7;
        gbcTopForm.insets = new Insets(10, 0, 0, 0);
        toppingCard.add(topButtons, gbcTopForm);

        gbcTop.gridx = 0;
        gbcTop.weightx = 0.34;
        toppingPanel.add(toppingCard, gbcTop);

        // Topping Table Card
        RoundedPanel toppingTableCard = new RoundedPanel(20, Color.WHITE, true);
        toppingTableCard.setLayout(new BorderLayout());
        toppingTableCard.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblTopTableTitle = new JLabel("Daftar Topping Seblak Hedon");
        lblTopTableTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTopTableTitle.setForeground(textColor);
        lblTopTableTitle.setBorder(new EmptyBorder(0, 0, 15, 0));
        toppingTableCard.add(lblTopTableTitle, BorderLayout.NORTH);

        DefaultTableModel topModel = new DefaultTableModel(new String[]{"ID Topping", "Nama Topping", "Harga (Rp)"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable tblTopping = new JTable(topModel);
        styleTable(tblTopping);
        
        JScrollPane scrTop = new JScrollPane(tblTopping);
        scrTop.setBorder(BorderFactory.createLineBorder(borderColor));
        toppingTableCard.add(scrTop, BorderLayout.CENTER);

        gbcTop.gridx = 1;
        gbcTop.weightx = 0.66;
        toppingPanel.add(toppingTableCard, gbcTop);

        tabbedPane.addTab("Kelola Topping", toppingPanel);

        // Style the custom Tab headers to look clean
        for (int i = 0; i < tabbedPane.getTabCount(); i++) {
            JLabel lblTab = new JLabel(tabbedPane.getTitleAt(i));
            lblTab.setFont(new Font("Segoe UI", Font.BOLD, 13));
            lblTab.setForeground(i == 0 ? primaryColor : mutedText);
            lblTab.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
            tabbedPane.setTabComponentAt(i, lblTab);
        }

        tabbedPane.addChangeListener(e -> {
            for (int i = 0; i < tabbedPane.getTabCount(); i++) {
                Component c = tabbedPane.getTabComponentAt(i);
                if (c instanceof JLabel) {
                    if (tabbedPane.getSelectedIndex() == i) {
                        c.setForeground(primaryColor);
                        ((JLabel) c).setFont(new Font("Segoe UI", Font.BOLD, 13));
                    } else {
                        c.setForeground(mutedText);
                        ((JLabel) c).setFont(new Font("Segoe UI", Font.BOLD, 13));
                    }
                }
            }
        });

        // ================= BUSINESS LOGIC & EVENT LISTENERS =================

        // Topping Actions
        btnAddTop.addActionListener(e -> {
            String nama = txtNamaTopping.getText().trim();
            String hargaStr = txtHargaTopping.getText().trim();
            if (nama.isEmpty() || hargaStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Isi semua field topping!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                int harga = Integer.parseInt(hargaStr);
                Connection conn = Koneksi.connect();
                PreparedStatement ps = conn.prepareStatement("INSERT INTO topping(nama_topping,harga) VALUES(?,?)");
                ps.setString(1, nama);
                ps.setInt(2, harga);
                int r = ps.executeUpdate();
                ps.close();
                conn.close();
                if (r > 0) {
                    JOptionPane.showMessageDialog(this, "Topping ditambahkan", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    loadDataTopping(topModel);
                    txtNamaTopping.setText("");
                    txtHargaTopping.setText("");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnEditTop.addActionListener(e -> {
            int sel = tblTopping.getSelectedRow();
            if (sel == -1) {
                JOptionPane.showMessageDialog(this, "Pilih topping untuk diubah", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = Integer.parseInt(topModel.getValueAt(sel, 0).toString());
            String nama = txtNamaTopping.getText().trim();
            String hargaStr = txtHargaTopping.getText().trim();
            if (nama.isEmpty() || hargaStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Isi semua field topping!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                int harga = Integer.parseInt(hargaStr);
                Connection conn = Koneksi.connect();
                PreparedStatement ps = conn.prepareStatement("UPDATE topping SET nama_topping=?, harga=? WHERE id_topping=?");
                ps.setString(1, nama);
                ps.setInt(2, harga);
                ps.setInt(3, id);
                int r = ps.executeUpdate();
                ps.close();
                conn.close();
                if (r > 0) {
                    JOptionPane.showMessageDialog(this, "Topping diupdate", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    loadDataTopping(topModel);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnDelTop.addActionListener(e -> {
            int sel = tblTopping.getSelectedRow();
            if (sel == -1) {
                JOptionPane.showMessageDialog(this, "Pilih topping untuk dihapus", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Hapus topping yang dipilih?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
            int id = Integer.parseInt(topModel.getValueAt(sel, 0).toString());
            try {
                Connection conn = Koneksi.connect();
                PreparedStatement ps = conn.prepareStatement("DELETE FROM topping WHERE id_topping=?");
                ps.setInt(1, id);
                int r = ps.executeUpdate();
                ps.close();
                conn.close();
                if (r > 0) {
                    JOptionPane.showMessageDialog(this, "Topping dihapus", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    loadDataTopping(topModel);
                    txtIdTopping.setText("");
                    txtNamaTopping.setText("");
                    txtHargaTopping.setText("");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        tblTopping.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int sel = tblTopping.getSelectedRow();
                if (sel != -1) {
                    txtIdTopping.setText(topModel.getValueAt(sel, 0).toString());
                    txtNamaTopping.setText(topModel.getValueAt(sel, 1).toString());
                    txtHargaTopping.setText(topModel.getValueAt(sel, 2).toString());
                }
            }
        });

        // Menu Listeners
        tblMenu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                tblMenuMouseClicked();
            }
        });

        btnTambah.addActionListener(e -> tambahMenu());
        btnUbah.addActionListener(e -> ubahMenu());
        btnHapus.addActionListener(e -> hapusMenu());
        btnBersih.addActionListener(e -> bersihkanForm());

        // Startup Loads
        loadDataTopping(topModel);
        loadDataMenu();

        setVisible(true);
    }

    private void styleTable(JTable table) {
        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setShowGrid(true);
        table.setGridColor(new Color(241, 245, 249)); // light border
        table.setSelectionBackground(new Color(59, 130, 246, 35)); // transparent sky blue
        table.setSelectionForeground(textColor);
        table.setShowVerticalLines(false); // only horizontal gridlines
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader th = table.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 13));
        th.setBackground(primaryColor);
        th.setForeground(Color.WHITE);
        th.setPreferredSize(new Dimension(th.getWidth(), 38));
        
        // Render headers nicely
        th.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                lbl.setBackground(primaryColor);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(51, 65, 85)));
                return lbl;
            }
        });

        // Cell Alignment
        DefaultTableCellRenderer ctr = new DefaultTableCellRenderer();
        ctr.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(ctr);
        
        if (table.getColumnCount() >= 3) {
            table.getColumnModel().getColumn(2).setCellRenderer(ctr);
        }
        
        if (table.getColumnCount() == 5) {
            table.getColumnModel().getColumn(4).setCellRenderer(ctr);
        }

        DefaultTableCellRenderer rgt = new DefaultTableCellRenderer();
        rgt.setHorizontalAlignment(JLabel.RIGHT);
        if (table.getColumnCount() == 5) {
            table.getColumnModel().getColumn(3).setCellRenderer(rgt);
        } else if (table.getColumnCount() == 3) {
            table.getColumnModel().getColumn(2).setCellRenderer(rgt);
        }
    }

    private void loadDataMenu() {
        tableModel.setRowCount(0);
        try {
            Connection conn = Koneksi.connect();
            if (conn == null) return;

            String sql = "SELECT * FROM menu ORDER BY id_menu DESC";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("id_menu"),
                        rs.getString("nama_menu"),
                        rs.getString("kategori"),
                        rs.getInt("harga"),
                        rs.getString("status")
                });
            }

            rs.close();
            stmt.close();
            conn.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal mengambil data menu: " + e.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadDataTopping(DefaultTableModel topModel) {
        topModel.setRowCount(0);
        try {
            Connection conn = Koneksi.connect();
            if (conn == null) return;
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT id_topping, nama_topping, harga FROM topping ORDER BY nama_topping ASC");
            while (rs.next()) {
                topModel.addRow(new Object[]{rs.getInt("id_topping"), rs.getString("nama_topping"), rs.getInt("harga")});
            }
            rs.close(); stmt.close(); conn.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat topping: " + e.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tblMenuMouseClicked() {
        int selectedRow = tblMenu.getSelectedRow();
        if (selectedRow != -1) {
            txtIdMenu.setText(tableModel.getValueAt(selectedRow, 0).toString());
            txtNamaMenu.setText(tableModel.getValueAt(selectedRow, 1).toString());
            cbKategori.setSelectedItem(tableModel.getValueAt(selectedRow, 2).toString());
            txtHarga.setText(tableModel.getValueAt(selectedRow, 3).toString());
            cbStatus.setSelectedItem(tableModel.getValueAt(selectedRow, 4).toString());
        }
    }

    private void tambahMenu() {
        String nama = txtNamaMenu.getText().trim();
        String kategori = cbKategori.getSelectedItem().toString();
        String hargaStr = txtHarga.getText().trim();
        String status = cbStatus.getSelectedItem().toString();

        if (nama.isEmpty() || hargaStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua form input (kecuali ID) harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int harga;
        try {
            harga = Integer.parseInt(hargaStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Harga harus berupa angka saja!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Connection conn = Koneksi.connect();
            String sql = "INSERT INTO menu(nama_menu, kategori, harga, status) VALUES(?,?,?,?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, nama);
            ps.setString(2, kategori);
            ps.setInt(3, harga);
            ps.setString(4, status);

            int result = ps.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Menu '" + nama + "' berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadDataMenu();
                bersihkanForm();
            }

            ps.close();
            conn.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menambah menu: " + e.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ubahMenu() {
        String idStr = txtIdMenu.getText();
        String nama = txtNamaMenu.getText().trim();
        String kategori = cbKategori.getSelectedItem().toString();
        String hargaStr = txtHarga.getText().trim();
        String status = cbStatus.getSelectedItem().toString();

        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih menu dari tabel terlebih dahulu untuk diubah!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (nama.isEmpty() || hargaStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua form input harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = Integer.parseInt(idStr);
        int harga;
        try {
            harga = Integer.parseInt(hargaStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Harga harus berupa angka saja!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Connection conn = Koneksi.connect();
            String sql = "UPDATE menu SET nama_menu=?, kategori=?, harga=?, status=? WHERE id_menu=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, nama);
            ps.setString(2, kategori);
            ps.setInt(3, harga);
            ps.setString(4, status);
            ps.setInt(5, id);

            int result = ps.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Menu berhasil diupdate!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadDataMenu();
                bersihkanForm();
            }

            ps.close();
            conn.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal mengupdate menu: " + e.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusMenu() {
        String idStr = txtIdMenu.getText();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih menu dari tabel terlebih dahulu untuk dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Apakah Anda yakin ingin menghapus menu ini?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        int id = Integer.parseInt(idStr);
        try {
            Connection conn = Koneksi.connect();
            String sql = "DELETE FROM menu WHERE id_menu=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);

            int result = ps.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Menu berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadDataMenu();
                bersihkanForm();
            }

            ps.close();
            conn.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus menu: " + e.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void bersihkanForm() {
        txtIdMenu.setText("");
        txtNamaMenu.setText("");
        txtHarga.setText("");
        cbKategori.setSelectedIndex(0);
        cbStatus.setSelectedIndex(0);
        tblMenu.clearSelection();
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Apakah Anda yakin ingin keluar?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            new LoginForm();
            dispose();
        }
    }

    // ================= CUSTOM MODERN COMPONENTS =================

    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color bgColor;
        private final boolean shadow;

        public RoundedPanel(int radius, Color bgColor, boolean shadow) {
            this.radius = radius;
            this.bgColor = bgColor;
            this.shadow = shadow;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int offset = shadow ? 5 : 0;
            if (shadow) {
                for (int i = 0; i < offset; i++) {
                    g2d.setColor(new Color(15, 23, 42, (int)(4 * (1.0 - (double)i / offset))));
                    g2d.fillRoundRect(offset - i, offset - i + 1, getWidth() - 2*(offset - i), getHeight() - 2*(offset - i), radius + i, radius + i);
                }
            }
            
            g2d.setColor(bgColor);
            g2d.fillRoundRect(offset, offset, getWidth() - 2 * offset, getHeight() - 2 * offset, radius, radius);
            
            g2d.setColor(borderColor);
            g2d.setStroke(new BasicStroke(1.2f));
            g2d.drawRoundRect(offset, offset, getWidth() - 2 * offset - 1, getHeight() - 2 * offset - 1, radius, radius);
            
            g2d.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundedInputPanel extends JPanel {
        private final int radius = 10;
        private Color currentBorder = borderColor;

        public RoundedInputPanel() {
            setOpaque(false);
            setLayout(new BorderLayout(5, 0));
            setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(Color.WHITE);
            g2d.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);

            g2d.setColor(currentBorder);
            g2d.setStroke(new BasicStroke(1.2f));
            g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2d.dispose();
            super.paintComponent(g);
        }

        public void setFocused(boolean focused) {
            this.currentBorder = focused ? accentColor : borderColor;
            repaint();
        }
    }

    private static class ModernButton extends JButton {
        private float hoverPercent = 0.0f;
        private Timer hoverTimer;
        private final Color cStart;
        private final Color cEnd;

        public ModernButton(String text, Color base, Color hover) {
            super(text);
            this.cStart = base;
            this.cEnd = hover;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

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
                    hoverPercent += 0.15f;
                    if (hoverPercent >= 1.0f) {
                        hoverPercent = 1.0f;
                        hoverTimer.stop();
                    }
                } else {
                    hoverPercent -= 0.15f;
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

            int r = (int) (cStart.getRed() + hoverPercent * (cEnd.getRed() - cStart.getRed()));
            int gr = (int) (cStart.getGreen() + hoverPercent * (cEnd.getGreen() - cStart.getGreen()));
            int b = (int) (cStart.getBlue() + hoverPercent * (cEnd.getBlue() - cStart.getBlue()));
            g2.setColor(new Color(r, gr, b));

            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class ModernComboBoxRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            lbl.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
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

    private static class FlatComboBoxUI extends javax.swing.plaf.basic.BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton btn = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(mutedText);
                    int[] xPoints = {4, 8, 12};
                    int[] yPoints = {6, 10, 6};
                    g2.fillPolygon(xPoints, yPoints, 3);
                    g2.dispose();
                }
            };
            btn.setBorder(null);
            btn.setContentAreaFilled(false);
            btn.setPreferredSize(new Dimension(18, 18));
            return btn;
        }
    }

    private static class BowlLogo extends JComponent {
        private final int size;

        public BowlLogo(int size) {
            this.size = size;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            
            // Steam
            g2.draw(new QuadCurve2D.Float(w/2 - 5, h/2 - 4, w/2 - 7, h/2 - 8, w/2 - 5, h/2 - 12));
            g2.draw(new QuadCurve2D.Float(w/2, h/2 - 4, w/2 + 1, h/2 - 9, w/2 - 1, h/2 - 14));
            g2.draw(new QuadCurve2D.Float(w/2 + 5, h/2 - 4, w/2 + 3, h/2 - 8, w/2 + 5, h/2 - 12));

            // Chopsticks
            g2.drawLine(w/2 + 3, h/2 - 1, w/2 - 8, h / 2 - 10);
            g2.drawLine(w/2 + 6, h/2 - 1, w/2 - 5, h / 2 - 10);

            // Rim
            g2.fillRoundRect(w/2 - 12, h/2 - 1, 24, 3, 2, 2);

            // Bowl
            g2.fillArc(w/2 - 10, h/2, 20, 13, 180, 180);
            g2.dispose();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(size, size);
        }
    }
}
