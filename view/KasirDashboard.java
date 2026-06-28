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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import config.Koneksi;

public class KasirDashboard extends JFrame {

    // Models for database entities
    private static class Menu {
        int id;
        String nama;
        int harga;

        public Menu(int id, String nama, int harga) {
            this.id = id;
            this.nama = nama;
            this.harga = harga;
        }

        @Override
        public String toString() {
            return nama + " (Rp " + String.format("%,d", harga) + ")";
        }
    }

    private static class Topping {
        int id;
        String nama;
        int harga;

        public Topping(int id, String nama, int harga) {
            this.id = id;
            this.nama = nama;
            this.harga = harga;
        }

        @Override
        public String toString() {
            return nama + " (+Rp " + String.format("%,d", harga) + ")";
        }
    }

    private static class LevelPedas {
        int id;
        String nama;

        public LevelPedas(int id, String nama) {
            this.id = id;
            this.nama = nama;
        }

        @Override
        public String toString() {
            return nama;
        }
    }

    private static class CartItem {
        Menu menu;
        ArrayList<Topping> toppings; // multiple toppings support
        LevelPedas level;
        int qty;
        int subtotal;

        public CartItem(Menu menu, ArrayList<Topping> toppings, LevelPedas level, int qty) {
            this.menu = menu;
            this.toppings = toppings;
            this.level = level;
            this.qty = qty;
            int toppingHarga = 0;
            if (toppings != null) {
                for (Topping t : toppings) {
                    toppingHarga += t.harga;
                }
            }
            this.subtotal = (menu.harga + toppingHarga) * qty;
        }
    }

    // UI Components
    private JComboBox<Menu> cbMenu;
    private JComboBox<Object> cbTopping;
    private JTextField txtSelectedToppings;
    private JButton btnClearTopping;
    private ArrayList<Topping> selectedToppingsList = new ArrayList<>();
    private JComboBox<LevelPedas> cbLevel;
    private JSpinner spinQty;
    private JTable tblCart;
    private DefaultTableModel cartModel;
    private JLabel lblTotalBelanja, lblKembalian, lblJumlahItem;
    private JTextField txtBayar;
    private JButton btnAddCart, btnDeleteCart, btnCheckout, btnViewDetail, btnReset;

    private ArrayList<CartItem> cartList = new ArrayList<>();
    private int totalHarga = 0;

    // Palette Colors
    private static final Color primaryColor = new Color(30, 58, 138); // Navy Blue
    private static final Color accentColor = new Color(59, 130, 246); // Sky Blue
    private static final Color darkBg = new Color(15, 23, 42); // Slate Black
    private static final Color lightBg = new Color(248, 250, 252); // Soft Gray #F8FAFC
    private static final Color textColor = new Color(15, 23, 42); // Slate Black
    private static final Color borderColor = new Color(226, 232, 240); // Border Gray
    private static final Color mutedText = new Color(100, 116, 139); // Slate Gray

    private int cashierId;
    private String cashierUsername;

    public KasirDashboard(int cashierId, String cashierUsername) {
        this.cashierId = cashierId;
        this.cashierUsername = cashierUsername;

        setTitle("SEBLAK HEDON - Dashboard Kasir");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 720);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1050, 640));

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

        // Left Branding
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandPanel.setOpaque(false);
        brandPanel.add(new BowlLogo(30));

        JLabel lblTitle = new JLabel("SEBLAK HEDON");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        brandPanel.add(lblTitle);

        JLabel lblSubTitle = new JLabel("|  POS Kasir Digital");
        lblSubTitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubTitle.setForeground(new Color(191, 219, 254));
        brandPanel.add(lblSubTitle);

        headerPanel.add(brandPanel, BorderLayout.WEST);

        // User profile pill and logout
        JPanel userInfoPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        userInfoPanel.setOpaque(false);

        JPanel profilePill = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2.dispose();
            }
        };
        profilePill.setOpaque(false);

        JLabel lblUser = new JLabel("KASIR: " + cashierUsername.toUpperCase());
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUser.setForeground(new Color(241, 245, 249));
        profilePill.add(lblUser);
        userInfoPanel.add(profilePill);

        JButton btnLogout = new ModernButton("LOGOUT", new Color(220, 38, 38), new Color(239, 68, 68));
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnLogout.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        btnLogout.addActionListener(e -> logout());
        userInfoPanel.add(btnLogout);

        headerPanel.add(userInfoPanel, BorderLayout.EAST);
        container.add(headerPanel, BorderLayout.NORTH);

        // ================= TABBED PANE =================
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

        // ================= TAB 1: POS SYSTEM =================
        JPanel posPanel = new JPanel(new GridBagLayout());
        posPanel.setBackground(lightBg);
        posPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 15, 0);
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        // --- TOP SIDE: ORDER INPUT CONTAINER (CARD) ---
        RoundedPanel inputCard = new RoundedPanel(20, Color.WHITE, true);
        inputCard.setLayout(new GridBagLayout());
        inputCard.setBorder(new EmptyBorder(15, 20, 15, 20));

        GridBagConstraints gbcForm = new GridBagConstraints();
        gbcForm.fill = GridBagConstraints.HORIZONTAL;
        gbcForm.insets = new Insets(4, 10, 4, 10);
        gbcForm.gridy = 0;

        JLabel lblFormHeader = new JLabel("Pilih Menu & Topping");
        lblFormHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblFormHeader.setForeground(textColor);
        gbcForm.gridx = 0;
        gbcForm.gridy = 0;
        gbcForm.gridwidth = 5;
        gbcForm.insets = new Insets(0, 10, 10, 10);
        inputCard.add(lblFormHeader, gbcForm);

        gbcForm.gridwidth = 1;

        // Menu Label
        JLabel lblMenu = new JLabel("MENU MAKANAN / MINUMAN");
        lblMenu.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblMenu.setForeground(mutedText);
        gbcForm.gridx = 0;
        gbcForm.gridy = 1;
        gbcForm.weightx = 0.30;
        gbcForm.insets = new Insets(4, 10, 2, 10);
        inputCard.add(lblMenu, gbcForm);

        // Spicy Level Label
        JLabel lblLevel = new JLabel("LEVEL PEDAS");
        lblLevel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblLevel.setForeground(mutedText);
        gbcForm.gridx = 1;
        gbcForm.gridy = 1;
        gbcForm.weightx = 0.15;
        inputCard.add(lblLevel, gbcForm);

        // Topping Label
        JLabel lblTopping = new JLabel("TOPPING EXTRA (PILIH BANYAK)");
        lblTopping.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblTopping.setForeground(mutedText);
        gbcForm.gridx = 2;
        gbcForm.gridy = 1;
        gbcForm.weightx = 0.35;
        inputCard.add(lblTopping, gbcForm);

        // Qty Label
        JLabel lblQty = new JLabel("JUMLAH (QTY)");
        lblQty.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblQty.setForeground(mutedText);
        gbcForm.gridx = 3;
        gbcForm.gridy = 1;
        gbcForm.weightx = 0.10;
        inputCard.add(lblQty, gbcForm);

        // Menu Combo
        RoundedInputPanel menuContainer = new RoundedInputPanel();
        cbMenu = new JComboBox<>();
        cbMenu.setBackground(Color.WHITE);
        cbMenu.setForeground(textColor);
        cbMenu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbMenu.setBorder(null);
        cbMenu.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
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
        });
        cbMenu.setUI(new FlatComboBoxUI());
        menuContainer.add(cbMenu, BorderLayout.CENTER);
        gbcForm.gridx = 0;
        gbcForm.gridy = 2;
        gbcForm.weightx = 0.30;
        gbcForm.insets = new Insets(0, 10, 4, 10);
        inputCard.add(menuContainer, gbcForm);

        // Spicy Level Combo
        RoundedInputPanel levelContainer = new RoundedInputPanel();
        cbLevel = new JComboBox<>();
        cbLevel.setBackground(Color.WHITE);
        cbLevel.setForeground(textColor);
        cbLevel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbLevel.setBorder(null);
        cbLevel.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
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
        });
        cbLevel.setUI(new FlatComboBoxUI());
        levelContainer.add(cbLevel, BorderLayout.CENTER);
        gbcForm.gridx = 1;
        gbcForm.gridy = 2;
        gbcForm.weightx = 0.15;
        inputCard.add(levelContainer, gbcForm);

        // Topping Dropdown + Clear Button Container
        RoundedInputPanel toppingContainer = new RoundedInputPanel();
        cbTopping = new JComboBox<>();
        cbTopping.setBackground(Color.WHITE);
        cbTopping.setForeground(textColor);
        cbTopping.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbTopping.setBorder(null);
        cbTopping.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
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
        });
        cbTopping.setUI(new FlatComboBoxUI());
        toppingContainer.add(cbTopping, BorderLayout.CENTER);

        // Compact Clear Topping Button
        btnClearTopping = new JButton("Clear") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(225, 29, 72));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnClearTopping.setFont(new Font("Segoe UI", Font.BOLD, 10));
        btnClearTopping.setForeground(Color.WHITE);
        btnClearTopping.setContentAreaFilled(false);
        btnClearTopping.setFocusPainted(false);
        btnClearTopping.setBorderPainted(false);
        btnClearTopping.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClearTopping.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        toppingContainer.add(btnClearTopping, BorderLayout.EAST);

        gbcForm.gridx = 2;
        gbcForm.gridy = 2;
        gbcForm.weightx = 0.35;
        inputCard.add(toppingContainer, gbcForm);

        // Qty Spinner
        RoundedInputPanel qtyContainer = new RoundedInputPanel();
        spinQty = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        spinQty.setFont(new Font("Segoe UI", Font.BOLD, 14));
        spinQty.setBorder(null);
        spinQty.setOpaque(false);
        JComponent editor = spinQty.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
            tf.setBorder(null);
            tf.setOpaque(false);
            tf.setForeground(textColor);
            tf.addFocusListener(inputFocusListener);
        }
        qtyContainer.add(spinQty, BorderLayout.CENTER);
        gbcForm.gridx = 3;
        gbcForm.gridy = 2;
        gbcForm.weightx = 0.10;
        inputCard.add(qtyContainer, gbcForm);

        // Add Cart Button
        btnAddCart = new ModernButton("Tambah", primaryColor, accentColor);
        gbcForm.gridx = 4;
        gbcForm.gridy = 2;
        gbcForm.weightx = 0.10;
        inputCard.add(btnAddCart, gbcForm);

        // Selected toppings preview text under the topping dropdown
        txtSelectedToppings = new JTextField("Topping: [Belum ada]");
        txtSelectedToppings.setFont(new Font("Segoe UI", Font.BOLD, 11));
        txtSelectedToppings.setForeground(primaryColor);
        txtSelectedToppings.setEditable(false);
        txtSelectedToppings.setBorder(null);
        txtSelectedToppings.setOpaque(false);
        gbcForm.gridx = 2;
        gbcForm.gridy = 3;
        gbcForm.weightx = 0.35;
        gbcForm.insets = new Insets(2, 10, 0, 10);
        inputCard.add(txtSelectedToppings, gbcForm);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        posPanel.add(inputCard, gbc);

        // --- BOTTOM PANEL: CART & SUMMARY SIDE-BY-SIDE ---
        JPanel bottomPanel = new JPanel(new GridBagLayout());
        bottomPanel.setOpaque(false);

        GridBagConstraints gbcBottom = new GridBagConstraints();
        gbcBottom.fill = GridBagConstraints.BOTH;
        gbcBottom.weighty = 1.0;

        // --- LEFT SIDE: CART LIST CARD ---
        RoundedPanel cartContainer = new RoundedPanel(20, Color.WHITE, true);
        cartContainer.setLayout(new BorderLayout());
        cartContainer.setBorder(new EmptyBorder(20, 20, 15, 20));

        JLabel lblCartHeader = new JLabel("Keranjang Belanja");
        lblCartHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblCartHeader.setForeground(textColor);
        lblCartHeader.setBorder(new EmptyBorder(0, 0, 15, 0));
        cartContainer.add(lblCartHeader, BorderLayout.NORTH);

        // Cart Table Model
        cartModel = new DefaultTableModel(new String[] { "No", "Menu", "Topping", "Pedas", "Qty", "Harga", "Subtotal" },
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblCart = new JTable(cartModel);
        styleTable(tblCart);

        JScrollPane scrollCart = new JScrollPane(tblCart);
        scrollCart.setBorder(BorderFactory.createLineBorder(borderColor));
        cartContainer.add(scrollCart, BorderLayout.CENTER);

        // Cart actions
        JPanel cartActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        cartActions.setOpaque(false);

        btnViewDetail = new ModernButton("Lihat Detail", primaryColor, accentColor);
        btnDeleteCart = new ModernButton("Hapus Item", new Color(225, 29, 72), new Color(244, 63, 94));
        cartActions.add(btnViewDetail);
        cartActions.add(btnDeleteCart);
        cartContainer.add(cartActions, BorderLayout.SOUTH);

        gbcBottom.gridx = 0;
        gbcBottom.weightx = 0.70;
        bottomPanel.add(cartContainer, gbcBottom);

        // --- RIGHT SIDE: BILL SUMMARY (WHITE MODERN CARD) ---
        RoundedPanel summaryCard = new RoundedPanel(20, Color.WHITE, true);
        summaryCard.setLayout(new BorderLayout());
        summaryCard.setPreferredSize(new Dimension(385, 480));

        // Header Bar
        JPanel headerBar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(primaryColor);
                // Rounded top corners of the header matching summaryCard (radius 20)
                g2.fillRoundRect(5, 5, getWidth() - 10, getHeight() + 10, 20, 20);
                g2.dispose();
            }
        };
        headerBar.setOpaque(false);
        headerBar.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));

        JLabel lblSumHeader = new JLabel("RINGKASAN PEMBAYARAN");
        lblSumHeader.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSumHeader.setForeground(Color.WHITE);
        lblSumHeader.setHorizontalAlignment(SwingConstants.CENTER);
        headerBar.add(lblSumHeader, BorderLayout.CENTER);
        summaryCard.add(headerBar, BorderLayout.NORTH);

        // Inner Summary Panel
        JPanel innerSummaryPanel = new JPanel(new GridBagLayout());
        innerSummaryPanel.setBackground(Color.WHITE);
        innerSummaryPanel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        GridBagConstraints gbcInner = new GridBagConstraints();
        gbcInner.fill = GridBagConstraints.HORIZONTAL;
        gbcInner.gridx = 0;
        gbcInner.weightx = 1.0;

        // Row 1: Total Belanja
        JPanel rowTotal = new JPanel(new GridBagLayout());
        rowTotal.setBackground(Color.WHITE);

        GridBagConstraints gbcR1 = new GridBagConstraints();
        gbcR1.insets = new Insets(0, 0, 0, 8);
        gbcR1.gridx = 0;
        gbcR1.gridy = 0;
        gbcR1.gridheight = 2;
        gbcR1.anchor = GridBagConstraints.WEST;
        rowTotal.add(new IconBadge(new Color(239, 246, 255), new Color(30, 58, 138), "cart"), gbcR1);

        gbcR1.gridheight = 1;
        gbcR1.weightx = 1.0;
        gbcR1.fill = GridBagConstraints.HORIZONTAL;
        gbcR1.gridx = 1;
        gbcR1.gridy = 0;
        gbcR1.insets = new Insets(0, 0, 2, 0);

        JLabel lblTotalTitle = new JLabel("TOTAL BELANJA");
        lblTotalTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblTotalTitle.setForeground(mutedText);
        rowTotal.add(lblTotalTitle, gbcR1);

        gbcR1.gridx = 2;
        gbcR1.weightx = 0.0;
        gbcR1.fill = GridBagConstraints.NONE;
        gbcR1.anchor = GridBagConstraints.EAST;

        JLabel lblQtyTitle = new JLabel("JUMLAH ITEM");
        lblQtyTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblQtyTitle.setForeground(mutedText);
        rowTotal.add(lblQtyTitle, gbcR1);

        gbcR1.gridx = 1;
        gbcR1.gridy = 1;
        gbcR1.weightx = 1.0;
        gbcR1.fill = GridBagConstraints.HORIZONTAL;
        gbcR1.anchor = GridBagConstraints.WEST;

        lblTotalBelanja = new JLabel("Rp 0");
        lblTotalBelanja.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTotalBelanja.setForeground(textColor);
        rowTotal.add(lblTotalBelanja, gbcR1);

        gbcR1.gridx = 2;
        gbcR1.weightx = 0.0;
        gbcR1.fill = GridBagConstraints.NONE;
        gbcR1.anchor = GridBagConstraints.EAST;

        lblJumlahItem = new JLabel("0");
        lblJumlahItem.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblJumlahItem.setForeground(textColor);
        rowTotal.add(lblJumlahItem, gbcR1);

        gbcInner.gridy = 0;
        gbcInner.insets = new Insets(0, 0, 10, 0);
        innerSummaryPanel.add(rowTotal, gbcInner);

        // Separator 1
        JSeparator sep1 = new JSeparator();
        sep1.setForeground(new Color(241, 245, 249));
        gbcInner.gridy = 1;
        gbcInner.insets = new Insets(0, 0, 10, 0);
        innerSummaryPanel.add(sep1, gbcInner);

        // Row 2: Uang Bayar
        JPanel rowBayar = new JPanel(new GridBagLayout());
        rowBayar.setBackground(Color.WHITE);

        GridBagConstraints gbcR2 = new GridBagConstraints();
        gbcR2.insets = new Insets(0, 0, 0, 8);
        gbcR2.gridx = 0;
        gbcR2.gridy = 0;
        gbcR2.gridheight = 2;
        gbcR2.anchor = GridBagConstraints.WEST;
        rowBayar.add(new IconBadge(new Color(239, 246, 255), new Color(30, 58, 138), "pay"), gbcR2);

        gbcR2.gridheight = 1;
        gbcR2.weightx = 1.0;
        gbcR2.fill = GridBagConstraints.HORIZONTAL;
        gbcR2.gridx = 1;
        gbcR2.gridy = 0;
        gbcR2.insets = new Insets(0, 0, 4, 0);

        JLabel lblBayarTitle = new JLabel("UANG BAYAR (Rp)");
        lblBayarTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblBayarTitle.setForeground(mutedText);
        rowBayar.add(lblBayarTitle, gbcR2);

        JPanel payInputContainer = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.setColor(new Color(203, 213, 225));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
            }
        };
        payInputContainer.setOpaque(false);

        JLabel lblRpPrefix = new JLabel("Rp") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(241, 245, 249));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.fillRect(getWidth() - 4, 0, 4, getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lblRpPrefix.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblRpPrefix.setForeground(mutedText);
        lblRpPrefix.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        payInputContainer.add(lblRpPrefix, BorderLayout.WEST);

        txtBayar = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(191, 203, 217));
                    g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                    g2.drawString("Masukkan nominal uang bayar", 8, getHeight() / 2 + 4);
                    g2.dispose();
                }
            }
        };
        txtBayar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txtBayar.setForeground(textColor);
        txtBayar.setCaretColor(textColor);
        txtBayar.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        txtBayar.setOpaque(false);
        payInputContainer.add(txtBayar, BorderLayout.CENTER);

        gbcR2.gridy = 1;
        gbcR2.insets = new Insets(0, 0, 0, 0);
        rowBayar.add(payInputContainer, gbcR2);

        gbcInner.gridy = 2;
        gbcInner.insets = new Insets(0, 0, 10, 0);
        innerSummaryPanel.add(rowBayar, gbcInner);

        // Separator 2
        JSeparator sep2 = new JSeparator();
        sep2.setForeground(new Color(241, 245, 249));
        gbcInner.gridy = 3;
        gbcInner.insets = new Insets(0, 0, 10, 0);
        innerSummaryPanel.add(sep2, gbcInner);

        // Row 3: Uang Kembalian
        JPanel rowKembalian = new JPanel(new GridBagLayout());
        rowKembalian.setBackground(Color.WHITE);

        GridBagConstraints gbcR3 = new GridBagConstraints();
        gbcR3.insets = new Insets(0, 0, 0, 8);
        gbcR3.gridx = 0;
        gbcR3.gridy = 0;
        gbcR3.gridheight = 2;
        gbcR3.anchor = GridBagConstraints.WEST;
        rowKembalian.add(new IconBadge(new Color(240, 253, 244), new Color(22, 163, 74), "change"), gbcR3);

        gbcR3.gridheight = 1;
        gbcR3.weightx = 1.0;
        gbcR3.fill = GridBagConstraints.HORIZONTAL;
        gbcR3.gridx = 1;
        gbcR3.gridy = 0;
        gbcR3.insets = new Insets(0, 0, 2, 0);

        JLabel lblKembalianTitle = new JLabel("UANG KEMBALIAN");
        lblKembalianTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblKembalianTitle.setForeground(mutedText);
        rowKembalian.add(lblKembalianTitle, gbcR3);

        gbcR3.gridy = 1;
        gbcR3.insets = new Insets(0, 0, 0, 0);

        lblKembalian = new JLabel("Rp 0");
        lblKembalian.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblKembalian.setForeground(new Color(34, 197, 94));
        rowKembalian.add(lblKembalian, gbcR3);

        gbcInner.gridy = 4;
        gbcInner.insets = new Insets(0, 0, 15, 0);
        innerSummaryPanel.add(rowKembalian, gbcInner);

        // Vertical spacer
        gbcInner.gridy = 5;
        gbcInner.weighty = 1.0;
        gbcInner.fill = GridBagConstraints.BOTH;
        innerSummaryPanel.add(Box.createGlue(), gbcInner);

        // Print Icon Vector
        Icon printIcon = new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawRoundRect(x + 2, y + 4, 12, 8, 2, 2);
                g2.drawLine(x + 4, y + 4, x + 4, y + 1);
                g2.drawLine(x + 4, y + 1, x + 12, y + 1);
                g2.drawLine(x + 12, y + 1, x + 12, y + 4);
                g2.fillRect(x + 4, y + 9, 8, 5);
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
        };

        // Reset Icon Vector
        Icon resetIcon = new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(239, 68, 68));
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawArc(x + 2, y + 2, 10, 10, 45, 270);
                g2.drawLine(x + 9, y + 5, x + 11, y + 2);
                g2.drawLine(x + 7, y + 2, x + 11, y + 2);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 14;
            }

            @Override
            public int getIconHeight() {
                return 14;
            }
        };

        // Checkout Button (Green)
        btnCheckout = new ModernButton("  BAYAR & CETAK STRUK", new Color(16, 185, 129), new Color(5, 150, 105));
        btnCheckout.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCheckout.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        btnCheckout.setIcon(printIcon);

        // Reset Button (White with red border)
        btnReset = new JButton("  RESET TRANSAKSI") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(new Color(239, 68, 68));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnReset.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnReset.setForeground(new Color(239, 68, 68));
        btnReset.setContentAreaFilled(false);
        btnReset.setFocusPainted(false);
        btnReset.setBorderPainted(false);
        btnReset.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnReset.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        btnReset.setIcon(resetIcon);
        btnReset.addActionListener(e -> resetTransaksi());

        JPanel buttonsPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        buttonsPanel.setOpaque(false);
        buttonsPanel.add(btnCheckout);
        buttonsPanel.add(btnReset);

        gbcInner.gridy = 6;
        gbcInner.weighty = 0.0;
        gbcInner.fill = GridBagConstraints.HORIZONTAL;
        gbcInner.insets = new Insets(10, 0, 0, 0);
        innerSummaryPanel.add(buttonsPanel, gbcInner);

        summaryCard.add(innerSummaryPanel, BorderLayout.CENTER);

        gbcBottom.gridx = 1;
        gbcBottom.weightx = 0.0;
        gbcBottom.fill = GridBagConstraints.VERTICAL;
        gbcBottom.insets = new Insets(0, 15, 0, 0);
        bottomPanel.add(summaryCard, gbcBottom);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        posPanel.add(bottomPanel, gbc);

        tabbedPane.addTab("Kasir POS", posPanel);

        // ================= TAB 2: DAFTAR MENU =================
        JPanel menuPanel = new JPanel(new BorderLayout());
        menuPanel.setBackground(lightBg);
        menuPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        RoundedPanel menuCard = new RoundedPanel(20, Color.WHITE, true);
        menuCard.setLayout(new BorderLayout());
        menuCard.setBorder(new EmptyBorder(20, 20, 15, 20));

        JLabel lblMenuTitle = new JLabel("Daftar Menu");
        lblMenuTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblMenuTitle.setForeground(textColor);
        lblMenuTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        menuCard.add(lblMenuTitle, BorderLayout.NORTH);

        DefaultTableModel menuModel = new DefaultTableModel(
                new String[] { "ID", "Nama", "Kategori", "Harga", "Status" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tblMenuKasir = new JTable(menuModel);
        styleTable(tblMenuKasir);

        JScrollPane scrollMenu = new JScrollPane(tblMenuKasir);
        scrollMenu.setBorder(BorderFactory.createLineBorder(borderColor));
        menuCard.add(scrollMenu, BorderLayout.CENTER);

        JButton btnRefreshMenu = new ModernButton("REFRESH", primaryColor, accentColor);
        btnRefreshMenu.addActionListener(e -> loadMenuListForKasir(menuModel));

        JPanel menuFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        menuFooter.setOpaque(false);
        menuFooter.add(btnRefreshMenu);
        menuCard.add(menuFooter, BorderLayout.SOUTH);

        menuPanel.add(menuCard, BorderLayout.CENTER);
        tabbedPane.addTab("Daftar Menu", menuPanel);

        // ================= TAB 3: LAPORAN PENJUALAN =================
        JPanel reportPanel = new JPanel(new BorderLayout());
        reportPanel.setBackground(lightBg);
        reportPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        RoundedPanel rptCard = new RoundedPanel(20, Color.WHITE, true);
        rptCard.setLayout(new BorderLayout());
        rptCard.setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel rptTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        rptTop.setOpaque(false);
        JButton btnDaily = new ModernButton("Laporan Harian", accentColor, accentColor.brighter());
        JButton btnWeekly = new ModernButton("Laporan Mingguan", primaryColor, accentColor);
        rptTop.add(btnDaily);
        rptTop.add(btnWeekly);
        rptCard.add(rptTop, BorderLayout.NORTH);

        DefaultTableModel rptModel = new DefaultTableModel(
                new String[] { "Periode", "Total Transaksi", "Total Pendapatan" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tblReport = new JTable(rptModel);
        styleTable(tblReport);

        JScrollPane scrollRpt = new JScrollPane(tblReport);
        scrollRpt.setBorder(BorderFactory.createLineBorder(borderColor));
        rptCard.add(scrollRpt, BorderLayout.CENTER);

        reportPanel.add(rptCard, BorderLayout.CENTER);
        tabbedPane.addTab("Laporan Penjualan", reportPanel);

        // Style tab headers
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

        // Event listeners
        btnDaily.addActionListener(e -> loadKasirReportDaily(rptModel));
        btnWeekly.addActionListener(e -> loadKasirReportWeekly(rptModel));

        btnAddCart.addActionListener(e -> addToCart());
        btnDeleteCart.addActionListener(e -> deleteFromCart());
        btnCheckout.addActionListener(e -> processCheckout());
        btnViewDetail.addActionListener(e -> viewCartDetail());

        cbTopping.addActionListener(e -> {
            Object selected = cbTopping.getSelectedItem();
            if (selected instanceof Topping) {
                Topping t = (Topping) selected;
                if (!selectedToppingsList.contains(t)) {
                    selectedToppingsList.add(t);
                    updateSelectedToppingsText();
                }
                SwingUtilities.invokeLater(() -> cbTopping.setSelectedIndex(0));
            }
        });

        btnClearTopping.addActionListener(e -> {
            selectedToppingsList.clear();
            updateSelectedToppingsText();
        });

        txtBayar.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                hitungKembalian();
            }
        });

        loadFormOptions();
        loadMenuListForKasir(menuModel);

        setVisible(true);
    }

    private void styleTable(JTable table) {
        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setShowGrid(true);
        table.setGridColor(new Color(241, 245, 249)); // light border
        table.setSelectionBackground(new Color(59, 130, 246, 35)); // transparent sky blue
        table.setSelectionForeground(textColor);
        table.setShowVerticalLines(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader th = table.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 13));
        th.setBackground(primaryColor);
        th.setForeground(Color.WHITE);
        th.setPreferredSize(new Dimension(th.getWidth(), 38));

        th.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                    boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                lbl.setBackground(primaryColor);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(51, 65, 85)));
                return lbl;
            }
        });

        // Align values to center / right
        DefaultTableCellRenderer ctr = new DefaultTableCellRenderer();
        ctr.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(ctr);

        if (table.getColumnCount() == 7) { // Cart Table
            table.getColumnModel().getColumn(3).setCellRenderer(ctr);
            table.getColumnModel().getColumn(4).setCellRenderer(ctr);

            DefaultTableCellRenderer rgt = new DefaultTableCellRenderer();
            rgt.setHorizontalAlignment(JLabel.RIGHT);
            table.getColumnModel().getColumn(5).setCellRenderer(rgt);
            table.getColumnModel().getColumn(6).setCellRenderer(rgt);
        } else if (table.getColumnCount() == 5) { // Menu Table
            table.getColumnModel().getColumn(2).setCellRenderer(ctr);

            DefaultTableCellRenderer rgt = new DefaultTableCellRenderer();
            rgt.setHorizontalAlignment(JLabel.RIGHT);
            table.getColumnModel().getColumn(3).setCellRenderer(rgt);
        } else if (table.getColumnCount() == 3) { // Report Table
            table.getColumnModel().getColumn(1).setCellRenderer(ctr);

            DefaultTableCellRenderer rgt = new DefaultTableCellRenderer();
            rgt.setHorizontalAlignment(JLabel.RIGHT);
            table.getColumnModel().getColumn(2).setCellRenderer(rgt);
        }
    }

    private void loadMenuListForKasir(DefaultTableModel menuModel) {
        menuModel.setRowCount(0);
        try {
            Connection conn = Koneksi.connect();
            if (conn == null)
                return;
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                    "SELECT id_menu, nama_menu, kategori, harga, status FROM menu ORDER BY nama_menu ASC");
            while (rs.next()) {
                menuModel.addRow(new Object[] {
                        rs.getInt("id_menu"),
                        rs.getString("nama_menu"),
                        rs.getString("kategori"),
                        formatRupiah(rs.getInt("harga")),
                        rs.getString("status")
                });
            }
            rs.close();
            stmt.close();
            conn.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat daftar menu: " + e.getMessage(), "Error Database",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadKasirReportDaily(DefaultTableModel rptModel) {
        rptModel.setRowCount(0);
        try {
            Connection conn = Koneksi.connect();
            if (conn == null)
                return;
            String sql = "SELECT DATE(tanggal) AS periode, COUNT(*) AS transaksi, SUM(total) AS pendapatan FROM transaksi GROUP BY DATE(tanggal) ORDER BY DATE(tanggal) DESC LIMIT 14";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                rptModel.addRow(new Object[] { rs.getString("periode"), rs.getInt("transaksi"),
                        formatRupiah(rs.getInt("pendapatan")) });
            }
            rs.close();
            stmt.close();
            conn.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan harian: " + e.getMessage(), "Error Database",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadKasirReportWeekly(DefaultTableModel rptModel) {
        rptModel.setRowCount(0);
        try {
            Connection conn = Koneksi.connect();
            if (conn == null)
                return;
            String sql = "SELECT YEAR(tanggal) AS yr, WEEK(tanggal,1) AS wk, COUNT(*) AS transaksi, SUM(total) AS pendapatan FROM transaksi GROUP BY yr,wk ORDER BY yr DESC, wk DESC LIMIT 12";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                String periode = "Week " + rs.getInt("wk") + " - " + rs.getInt("yr");
                rptModel.addRow(
                        new Object[] { periode, rs.getInt("transaksi"), formatRupiah(rs.getInt("pendapatan")) });
            }
            rs.close();
            stmt.close();
            conn.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan mingguan: " + e.getMessage(), "Error Database",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadFormOptions() {
        try {
            Connection conn = Koneksi.connect();
            if (conn == null)
                return;

            // Load Menus
            Statement stmt = conn.createStatement();
            ResultSet rsMenu = stmt.executeQuery("SELECT * FROM menu WHERE status='aktif' ORDER BY nama_menu ASC");
            cbMenu.removeAllItems();
            while (rsMenu.next()) {
                cbMenu.addItem(new Menu(
                        rsMenu.getInt("id_menu"),
                        rsMenu.getString("nama_menu"),
                        rsMenu.getInt("harga")));
            }
            rsMenu.close();

            // Load Toppings into ComboBox
            ResultSet rsTopping = stmt.executeQuery("SELECT * FROM topping ORDER BY nama_topping ASC");
            cbTopping.removeAllItems();
            cbTopping.addItem("-- Tambah Topping --");
            while (rsTopping.next()) {
                cbTopping.addItem(new Topping(
                        rsTopping.getInt("id_topping"),
                        rsTopping.getString("nama_topping"),
                        rsTopping.getInt("harga")));
            }
            rsTopping.close();

            // Load Spicy Levels
            ResultSet rsLevel = stmt.executeQuery("SELECT * FROM level_pedas ORDER BY id_level ASC");
            cbLevel.removeAllItems();
            while (rsLevel.next()) {
                cbLevel.addItem(new LevelPedas(
                        rsLevel.getInt("id_level"),
                        rsLevel.getString("nama_level")));
            }
            rsLevel.close();

            stmt.close();
            conn.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal meload opsi form: " + e.getMessage(), "Error Database",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addToCart() {
        Menu menu = (Menu) cbMenu.getSelectedItem();
        LevelPedas level = (LevelPedas) cbLevel.getSelectedItem();
        int qty = (Integer) spinQty.getValue();

        if (menu == null || level == null) {
            JOptionPane.showMessageDialog(this, "Silakan pilih menu dan level pedas!", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Get selected toppings from member list
        ArrayList<Topping> selectedToppings = new ArrayList<>(selectedToppingsList);

        CartItem item = new CartItem(menu, selectedToppings, level, qty);
        cartList.add(item);

        int rowNumber = cartList.size();

        // Comma separated list of toppings
        StringBuilder sb = new StringBuilder();
        int toppingSum = 0;
        for (int i = 0; i < selectedToppings.size(); i++) {
            Topping t = selectedToppings.get(i);
            sb.append(t.nama);
            toppingSum += t.harga;
            if (i < selectedToppings.size() - 1) {
                sb.append(", ");
            }
        }
        String toppingName = sb.length() > 0 ? sb.toString() : "-";
        int singleHarga = menu.harga + toppingSum;

        cartModel.addRow(new Object[] {
                rowNumber,
                item.menu.nama,
                toppingName,
                item.level.nama,
                item.qty,
                formatRupiah(singleHarga),
                formatRupiah(item.subtotal)
        });

        recalculateTotal();

        // Reset checklist and inputs
        selectedToppingsList.clear();
        updateSelectedToppingsText();
        cbLevel.setSelectedIndex(0);
        spinQty.setValue(1);
    }

    private void updateSelectedToppingsText() {
        if (selectedToppingsList.isEmpty()) {
            txtSelectedToppings.setText("Topping: [Belum ada]");
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("Topping: ");
            for (int i = 0; i < selectedToppingsList.size(); i++) {
                sb.append(selectedToppingsList.get(i).nama);
                if (i < selectedToppingsList.size() - 1) {
                    sb.append(", ");
                }
            }
            txtSelectedToppings.setText(sb.toString());
        }
    }

    private void viewCartDetail() {
        int selectedRow = tblCart.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih item di keranjang yang ingin dilihat detailnya!", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        CartItem item = cartList.get(selectedRow);

        StringBuilder details = new StringBuilder();
        details.append("=== DETAIL PESANAN ===\n\n");
        details.append("Menu: ").append(item.menu.nama).append(" (").append(formatRupiah(item.menu.harga))
                .append(")\n");
        details.append("Level Pedas: ").append(item.level.nama).append("\n");
        details.append("Jumlah (Qty): ").append(item.qty).append(" porsi\n\n");

        details.append("Toppings:\n");
        int toppingSum = 0;
        if (item.toppings.isEmpty()) {
            details.append(" - (Tanpa Topping)\n");
        } else {
            for (Topping t : item.toppings) {
                details.append(" - ").append(t.nama).append(" (+").append(formatRupiah(t.harga)).append(")\n");
                toppingSum += t.harga;
            }
        }

        details.append("\n-----------------------------------\n");
        int singleHarga = item.menu.harga + toppingSum;
        details.append("Harga per Porsi: ").append(formatRupiah(singleHarga)).append("\n");
        details.append("Subtotal (Qty x Harga): ").append(formatRupiah(item.subtotal)).append("\n");
        details.append("-----------------------------------");

        JTextArea txtDetails = new JTextArea(details.toString());
        txtDetails.setFont(new Font("Courier New", Font.PLAIN, 12));
        txtDetails.setEditable(false);
        txtDetails.setBackground(new Color(248, 250, 252));
        txtDetails.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JOptionPane.showMessageDialog(this, txtDetails, "Detail Item #" + (selectedRow + 1), JOptionPane.PLAIN_MESSAGE);
    }

    private void deleteFromCart() {
        int selectedRow = tblCart.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih item di keranjang yang ingin dihapus!", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        cartList.remove(selectedRow);

        cartModel.setRowCount(0);
        for (int i = 0; i < cartList.size(); i++) {
            CartItem item = cartList.get(i);

            StringBuilder sb = new StringBuilder();
            int toppingSum = 0;
            for (int k = 0; k < item.toppings.size(); k++) {
                Topping t = item.toppings.get(k);
                sb.append(t.nama);
                toppingSum += t.harga;
                if (k < item.toppings.size() - 1) {
                    sb.append(", ");
                }
            }
            String toppingName = sb.length() > 0 ? sb.toString() : "-";
            int singleHarga = item.menu.harga + toppingSum;

            cartModel.addRow(new Object[] {
                    i + 1,
                    item.menu.nama,
                    toppingName,
                    item.level.nama,
                    item.qty,
                    formatRupiah(singleHarga),
                    formatRupiah(item.subtotal)
            });
        }

        recalculateTotal();
    }

    private void recalculateTotal() {
        totalHarga = 0;
        for (CartItem item : cartList) {
            totalHarga += item.subtotal;
        }
        lblTotalBelanja.setText(formatRupiah(totalHarga));
        hitungKembalian();
    }

    private void hitungKembalian() {
        String bayarStr = txtBayar.getText().trim();
        if (bayarStr.isEmpty()) {
            lblKembalian.setText("Rp 0");
            lblKembalian.setForeground(new Color(34, 197, 94));
            return;
        }

        try {
            int bayar = Integer.parseInt(bayarStr);
            int kembalian = bayar - totalHarga;
            lblKembalian.setText(formatRupiah(kembalian));
            if (kembalian < 0) {
                lblKembalian.setForeground(new Color(239, 68, 68)); // Red for warning
            } else {
                lblKembalian.setForeground(new Color(34, 197, 94)); // Green
            }
        } catch (NumberFormatException e) {
            lblKembalian.setText("Angka saja");
            lblKembalian.setForeground(new Color(239, 68, 68));
        }
    }

    private void processCheckout() {
        if (cartList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang belanja masih kosong!", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String bayarStr = txtBayar.getText().trim();
        if (bayarStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Silakan masukkan jumlah uang pembayaran!", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int bayar = 0;
        try {
            bayar = Integer.parseInt(bayarStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Jumlah pembayaran harus berupa angka saja!", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (bayar < totalHarga) {
            JOptionPane.showMessageDialog(this, "Uang pembayaran kurang!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int kembalian = bayar - totalHarga;

        try {
            Connection conn = Koneksi.connect();
            conn.setAutoCommit(false); // Begin Transaction

            // 1. Insert into transaksi
            String sqlTrans = "INSERT INTO transaksi(tanggal, id_kasir, total, bayar, kembalian) VALUES(NOW(), ?, ?, ?, ?)";
            PreparedStatement psTrans = conn.prepareStatement(sqlTrans, Statement.RETURN_GENERATED_KEYS);
            psTrans.setInt(1, cashierId);
            psTrans.setInt(2, totalHarga);
            psTrans.setInt(3, bayar);
            psTrans.setInt(4, kembalian);
            psTrans.executeUpdate();

            ResultSet rsKeys = psTrans.getGeneratedKeys();
            int idTransaksi = 0;
            if (rsKeys.next()) {
                idTransaksi = rsKeys.getInt(1);
            }
            rsKeys.close();
            psTrans.close();

            if (idTransaksi == 0) {
                conn.rollback();
                JOptionPane.showMessageDialog(this, "Gagal menyimpan transaksi!", "Error", JOptionPane.ERROR_MESSAGE);
                conn.close();
                return;
            }

            // 2. Insert detail_transaksi (Split-row batch for multiple toppings)
            String sqlDetail = "INSERT INTO detail_transaksi(id_transaksi, id_menu, id_topping, qty, subtotal) VALUES(?, ?, ?, ?, ?)";
            PreparedStatement psDetail = conn.prepareStatement(sqlDetail);

            for (CartItem item : cartList) {
                if (item.toppings.isEmpty()) {
                    // No toppings row
                    psDetail.setInt(1, idTransaksi);
                    psDetail.setInt(2, item.menu.id);
                    psDetail.setNull(3, java.sql.Types.INTEGER);
                    psDetail.setInt(4, item.qty);
                    psDetail.setInt(5, item.subtotal);
                    psDetail.addBatch();
                } else {
                    // First topping row gets the base menu price + first topping price
                    Topping firstTopping = item.toppings.get(0);
                    int firstSubtotal = (item.menu.harga + firstTopping.harga) * item.qty;
                    psDetail.setInt(1, idTransaksi);
                    psDetail.setInt(2, item.menu.id);
                    psDetail.setInt(3, firstTopping.id);
                    psDetail.setInt(4, item.qty);
                    psDetail.setInt(5, firstSubtotal);
                    psDetail.addBatch();

                    // Subsequent toppings get zero base menu price (only topping price)
                    for (int i = 1; i < item.toppings.size(); i++) {
                        Topping nextTopping = item.toppings.get(i);
                        int nextSubtotal = nextTopping.harga * item.qty;
                        psDetail.setInt(1, idTransaksi);
                        psDetail.setInt(2, item.menu.id);
                        psDetail.setInt(3, nextTopping.id);
                        psDetail.setInt(4, item.qty);
                        psDetail.setInt(5, nextSubtotal);
                        psDetail.addBatch();
                    }
                }
            }

            psDetail.executeBatch();
            psDetail.close();

            conn.commit(); // Commit Transaction
            conn.close();

            showReceipt(idTransaksi, bayar, kembalian);

            // Reset Kasir State
            cartList.clear();
            cartModel.setRowCount(0);
            totalHarga = 0;
            txtBayar.setText("");
            lblTotalBelanja.setText("Rp 0");
            lblJumlahItem.setText("0");
            lblKembalian.setText("Rp 0");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error Checkout: " + e.getMessage(), "Error Database",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void showReceipt(int idTransaksi, int bayar, int kembalian) {
        StringBuilder receipt = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        String curDate = sdf.format(new Date());

        receipt.append("========================================\n");
        receipt.append("             SEBLAK HEDON               \n");
        receipt.append("      Sensasi Pedas, Pelayanan Berkelas \n");
        receipt.append("========================================\n");
        receipt.append(String.format("ID Transaksi: %06d\n", idTransaksi));
        receipt.append("Tanggal     : ").append(curDate).append("\n");
        receipt.append("Kasir       : ").append(cashierUsername).append("\n");
        receipt.append("----------------------------------------\n");

        for (CartItem item : cartList) {
            int toppingSum = 0;
            for (Topping t : item.toppings) {
                toppingSum += t.harga;
            }
            receipt.append(item.menu.nama).append("\n");

            // Print all selected toppings
            if (!item.toppings.isEmpty()) {
                for (Topping t : item.toppings) {
                    receipt.append(" + ").append(t.nama).append(" (+Rp ").append(String.format("%,d", t.harga))
                            .append(")\n");
                }
            }

            receipt.append("   Level: ").append(item.level.nama).append("\n");
            receipt.append(String.format("   %d x @Rp %,d  = Rp %,d\n", item.qty, item.menu.harga + toppingSum,
                    item.subtotal));
        }

        receipt.append("----------------------------------------\n");
        receipt.append(String.format("Total       : Rp %,d\n", totalHarga));
        receipt.append(String.format("Bayar       : Rp %,d\n", bayar));
        receipt.append(String.format("Kembalian   : Rp %,d\n", kembalian));
        receipt.append("========================================\n");
        receipt.append("   Terima Kasih Atas Kunjungan Anda!    \n");
        receipt.append("         Selamat Menikmati!             \n");
        receipt.append("========================================\n");

        JTextArea txtReceipt = new JTextArea(receipt.toString());
        txtReceipt.setFont(new Font("Courier New", Font.PLAIN, 12));
        txtReceipt.setEditable(false);
        txtReceipt.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scroll = new JScrollPane(txtReceipt);
        scroll.setPreferredSize(new Dimension(350, 450));

        Object[] options = { "Selesai", "Download Struk (TXT)" };
        int choice = JOptionPane.showOptionDialog(this, scroll, "Struk Transaksi #" + idTransaksi,
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);

        if (choice == 1) {
            downloadReceipt(idTransaksi, receipt.toString());
        }
    }

    private void downloadReceipt(int idTransaksi, String receiptText) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Simpan Struk Transaksi");
        fileChooser.setSelectedFile(new java.io.File(String.format("Struk_Transaksi_%06d.txt", idTransaksi)));

        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            java.io.File fileToSave = fileChooser.getSelectedFile();
            try (java.io.FileWriter fileWriter = new java.io.FileWriter(fileToSave)) {
                fileWriter.write(receiptText);
                JOptionPane.showMessageDialog(this, "Struk berhasil disimpan di:\n" + fileToSave.getAbsolutePath(),
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan struk: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetTransaksi() {
        int confirm = JOptionPane.showConfirmDialog(this, "Apakah Anda yakin ingin mereset transaksi ini?",
                "Reset Transaksi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            cartList.clear();
            cartModel.setRowCount(0);
            totalHarga = 0;
            txtBayar.setText("");
            lblTotalBelanja.setText("Rp 0");
            lblJumlahItem.setText("0");
            lblKembalian.setText("Rp 0");
            lblKembalian.setForeground(new Color(34, 197, 94));
            selectedToppingsList.clear();
            updateSelectedToppingsText();
            cbLevel.setSelectedIndex(0);
            spinQty.setValue(1);
        }
    }

    private String formatRupiah(int value) {
        return "Rp " + String.format("%,d", value);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Apakah Anda yakin ingin keluar?", "Logout",
                JOptionPane.YES_NO_OPTION);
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
                    g2d.setColor(new Color(15, 23, 42, (int) (4 * (1.0 - (double) i / offset))));
                    g2d.fillRoundRect(offset - i, offset - i + 1, getWidth() - 2 * (offset - i),
                            getHeight() - 2 * (offset - i), radius + i, radius + i);
                }
            }

            g2d.setColor(bgColor);
            g2d.fillRoundRect(offset, offset, getWidth() - 2 * offset, getHeight() - 2 * offset, radius, radius);

            g2d.setColor(borderColor);
            g2d.setStroke(new BasicStroke(1.2f));
            g2d.drawRoundRect(offset, offset, getWidth() - 2 * offset - 1, getHeight() - 2 * offset - 1, radius,
                    radius);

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

    private static class FlatComboBoxUI extends javax.swing.plaf.basic.BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton btn = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(mutedText);
                    int[] xPoints = { 4, 8, 12 };
                    int[] yPoints = { 6, 10, 6 };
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
            g2.draw(new QuadCurve2D.Float(w / 2 - 5, h / 2 - 4, w / 2 - 7, h / 2 - 8, w / 2 - 5, h / 2 - 12));
            g2.draw(new QuadCurve2D.Float(w / 2, h / 2 - 4, w / 2 + 1, h / 2 - 9, w / 2 - 1, h / 2 - 14));
            g2.draw(new QuadCurve2D.Float(w / 2 + 5, h / 2 - 4, w / 2 + 3, h / 2 - 8, w / 2 + 5, h / 2 - 12));

            // Chopsticks
            g2.drawLine(w / 2 + 3, h / 2 - 1, w / 2 - 8, h / 2 - 10);
            g2.drawLine(w / 2 + 6, h / 2 - 1, w / 2 - 5, h / 2 - 10);

            // Rim
            g2.fillRoundRect(w / 2 - 12, h / 2 - 1, 24, 3, 2, 2);

            // Bowl
            g2.fillArc(w / 2 - 10, h / 2, 20, 13, 180, 180);
            g2.dispose();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(size, size);
        }
    }

    private static class IconBadge extends JComponent {
        private final Color bgColor;
        private final Color iconColor;
        private final String type;

        public IconBadge(Color bgColor, Color iconColor, String type) {
            this.bgColor = bgColor;
            this.iconColor = iconColor;
            this.type = type;
            setPreferredSize(new Dimension(44, 44));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(bgColor);
            g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);

            g2.setColor(iconColor);
            g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int w = getWidth();
            int h = getHeight();
            int cx = w / 2;
            int cy = h / 2;

            if ("cart".equals(type)) {
                g2.drawRect(cx - 5, cy - 2, 10, 5);
                g2.drawOval(cx - 4, cy + 4, 3, 3);
                g2.drawOval(cx + 2, cy + 4, 3, 3);
                g2.drawLine(cx - 9, cy - 6, cx - 6, cy - 6);
                g2.drawLine(cx - 6, cy - 6, cx - 5, cy - 2);
            } else if ("pay".equals(type)) {
                g2.drawRoundRect(cx - 9, cy - 5, 18, 10, 2, 2);
                g2.drawOval(cx - 3, cy - 3, 6, 6);
            } else if ("change".equals(type)) {
                g2.drawRoundRect(cx - 9, cy - 5, 18, 10, 2, 2);
                g2.drawOval(cx - 3, cy - 3, 6, 6);
            }
            g2.dispose();
        }
    }
}
