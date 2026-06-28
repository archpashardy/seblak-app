package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.QuadCurve2D;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import config.Koneksi;

public class OwnerDashboard extends JFrame {

    private JLabel lblTotalRevenue, lblTotalCount, lblAvgValue;
    private JTable tblTransactions;
    private DefaultTableModel tableModel;

    // Palette Colors
    private static final Color primaryColor = new Color(30, 58, 138); // Navy
    private static final Color accentColor = new Color(59, 130, 246);  // Blue
    private static final Color darkBg = new Color(15, 23, 42);         // Slate Black
    private static final Color lightBg = new Color(248, 250, 252);     // Soft Gray #F8FAFC
    private static final Color textColor = new Color(15, 23, 42);      // Slate 900
    private static final Color borderColor = new Color(226, 232, 240);  // Slate 200
    private static final Color mutedText = new Color(100, 116, 139);   // Slate Gray

    private int ownerId;
    private String ownerUsername;

    public OwnerDashboard(int ownerId, String ownerUsername) {
        this.ownerId = ownerId;
        this.ownerUsername = ownerUsername;

        setTitle("SEBLAK HEDON - Dashboard Owner");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 700);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1000, 640));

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
        brandPanel.add(new BowlLogo(30));

        JLabel lblTitle = new JLabel("SEBLAK HEDON");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        brandPanel.add(lblTitle);

        JLabel lblSubTitle = new JLabel("|  Owner Analytics Panel");
        lblSubTitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubTitle.setForeground(new Color(191, 219, 254)); // soft blue
        brandPanel.add(lblSubTitle);

        headerPanel.add(brandPanel, BorderLayout.WEST);

        // User info & Logout button in header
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

        JLabel lblUser = new JLabel("OWNER: " + ownerUsername.toUpperCase());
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

        // ================= BODY PANEL =================
        JPanel bodyPanel = new JPanel(new BorderLayout(0, 20));
        bodyPanel.setBackground(lightBg);
        bodyPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        container.add(bodyPanel, BorderLayout.CENTER);

        // ================= TOP: KPI ANALYTICS CARDS =================
        JPanel kpiPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        kpiPanel.setOpaque(false);

        lblTotalRevenue = new JLabel("Rp 0");
        lblTotalCount = new JLabel("0");
        lblAvgValue = new JLabel("Rp 0");

        kpiPanel.add(createKpiCard("TOTAL PENDAPATAN", lblTotalRevenue, new Color(34, 197, 94)));   // Green accent
        kpiPanel.add(createKpiCard("JUMLAH TRANSAKSI", lblTotalCount, accentColor));               // Blue accent
        kpiPanel.add(createKpiCard("RATA-RATA TRANSAKSI", lblAvgValue, new Color(168, 85, 247)));  // Purple accent

        bodyPanel.add(kpiPanel, BorderLayout.NORTH);

        // ================= CENTER: TRANSACTION HISTORY TABLE =================
        RoundedPanel tableCard = new RoundedPanel(20, Color.WHITE, true);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(new EmptyBorder(20, 20, 15, 20));

        JPanel tableHeaderPanel = new JPanel(new BorderLayout());
        tableHeaderPanel.setOpaque(false);
        tableHeaderPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

        JLabel lblTableTitle = new JLabel("Riwayat Transaksi POS");
        lblTableTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTableTitle.setForeground(textColor);
        tableHeaderPanel.add(lblTableTitle, BorderLayout.WEST);

        JButton btnRefresh = new ModernButton("REFRESH DATA", primaryColor, accentColor);
        btnRefresh.addActionListener(e -> loadAnalyticsData());
        tableHeaderPanel.add(btnRefresh, BorderLayout.EAST);

        tableCard.add(tableHeaderPanel, BorderLayout.NORTH);

        // Transactions Table
        tableModel = new DefaultTableModel(new String[]{"ID Transaksi", "Tanggal & Waktu", "Nama Kasir", "Total Belanja"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblTransactions = new JTable(tableModel);
        styleTable(tblTransactions);

        JScrollPane scrollPane = new JScrollPane(tblTransactions);
        scrollPane.setBorder(BorderFactory.createLineBorder(borderColor));
        tableCard.add(scrollPane, BorderLayout.CENTER);

        bodyPanel.add(tableCard, BorderLayout.CENTER);

        // ================= RIGHT PANEL: ADDITIONAL REPORTS =================
        JTabbedPane rightTabs = new JTabbedPane();
        rightTabs.setFont(new Font("Segoe UI", Font.BOLD, 12));
        rightTabs.setPreferredSize(new Dimension(380, 0));
        rightTabs.setFocusable(false);

        // 1. Menu Terlaris Tab
        DefaultTableModel bestModel = new DefaultTableModel(new String[]{"Nama Menu", "Terjual"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblBest = new JTable(bestModel);
        styleTable(tblBest);
        
        JScrollPane scrBest = new JScrollPane(tblBest);
        scrBest.setBorder(BorderFactory.createLineBorder(borderColor));
        
        JPanel bestPanel = new JPanel(new BorderLayout()); 
        bestPanel.setBackground(lightBg); 
        bestPanel.add(scrBest, BorderLayout.CENTER);
        
        JButton btnRefreshBest = new ModernButton("REFRESH", primaryColor, accentColor);
        btnRefreshBest.addActionListener(e -> loadBestSellers(bestModel));
        JPanel bestTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5)); 
        bestTop.setOpaque(false); 
        bestTop.add(btnRefreshBest); 
        bestPanel.add(bestTop, BorderLayout.NORTH);
        
        rightTabs.addTab("Menu Terlaris", bestPanel);

        // 2. Custom Laporan Tab
        DefaultTableModel rptModel = new DefaultTableModel(new String[]{"Periode", "Transaksi", "Pendapatan"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblRpt = new JTable(rptModel);
        styleTable(tblRpt);
        
        JScrollPane scrRpt = new JScrollPane(tblRpt); 
        scrRpt.setBorder(BorderFactory.createLineBorder(borderColor));
        
        JPanel rptPanel = new JPanel(new BorderLayout()); 
        rptPanel.setBackground(lightBg);
        
        JPanel rptTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5)); 
        rptTop.setOpaque(false);
        JButton btnDaily = new ModernButton("Harian", accentColor, accentColor.brighter());
        JButton btnWeekly = new ModernButton("Mingguan", primaryColor, accentColor);
        rptTop.add(btnDaily); 
        rptTop.add(btnWeekly);
        rptPanel.add(rptTop, BorderLayout.NORTH); 
        rptPanel.add(scrRpt, BorderLayout.CENTER);
        
        rightTabs.addTab("Laporan Periodik", rptPanel);

        // Style the custom Tab headers to look clean
        for (int i = 0; i < rightTabs.getTabCount(); i++) {
            JLabel lblTab = new JLabel(rightTabs.getTitleAt(i));
            lblTab.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lblTab.setForeground(i == 0 ? primaryColor : mutedText);
            lblTab.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
            rightTabs.setTabComponentAt(i, lblTab);
        }

        rightTabs.addChangeListener(e -> {
            for (int i = 0; i < rightTabs.getTabCount(); i++) {
                Component c = rightTabs.getTabComponentAt(i);
                if (c instanceof JLabel) {
                    if (rightTabs.getSelectedIndex() == i) {
                        c.setForeground(primaryColor);
                        ((JLabel) c).setFont(new Font("Segoe UI", Font.BOLD, 12));
                    } else {
                        c.setForeground(mutedText);
                        ((JLabel) c).setFont(new Font("Segoe UI", Font.BOLD, 12));
                    }
                }
            }
        });

        tableCard.add(rightTabs, BorderLayout.EAST);

        // Wire report buttons
        btnDaily.addActionListener(e -> loadOwnerReportDaily(rptModel));
        btnWeekly.addActionListener(e -> loadOwnerReportWeekly(rptModel));

        // Load data on start
        loadAnalyticsData();
        loadBestSellers(bestModel);
        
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

        DefaultTableCellRenderer ctr = new DefaultTableCellRenderer();
        ctr.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(ctr);
        
        if (table.getColumnCount() == 4) { // Transactions Table
            table.getColumnModel().getColumn(1).setCellRenderer(ctr);
            table.getColumnModel().getColumn(2).setCellRenderer(ctr);
            
            DefaultTableCellRenderer rgt = new DefaultTableCellRenderer();
            rgt.setHorizontalAlignment(JLabel.RIGHT);
            table.getColumnModel().getColumn(3).setCellRenderer(rgt);
        } else if (table.getColumnCount() == 2) { // Most Popular Menu Table
            table.getColumnModel().getColumn(1).setCellRenderer(ctr);
        } else if (table.getColumnCount() == 3) { // Custom Reports Table
            table.getColumnModel().getColumn(1).setCellRenderer(ctr);
            
            DefaultTableCellRenderer rgt = new DefaultTableCellRenderer();
            rgt.setHorizontalAlignment(JLabel.RIGHT);
            table.getColumnModel().getColumn(2).setCellRenderer(rgt);
        }
    }

    private JPanel createKpiCard(String title, JLabel lblValue, Color accentColor) {
        RoundedPanel card = new RoundedPanel(15, Color.WHITE, true) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Draw bottom accent indicator line
                g2.setColor(accentColor);
                g2.fillRoundRect(5, getHeight() - 10, getWidth() - 10, 5, 3, 3);
                g2.dispose();
            }
        };
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        // Custom indicator dot + Title Panel
        JPanel titleBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleBar.setOpaque(false);

        // Draw indicator dot
        JComponent dot = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accentColor);
                g2.fillOval(0, 0, 8, 8);
                g2.dispose();
            }
            @Override
            public Dimension getPreferredSize() { return new Dimension(8, 8); }
        };
        titleBar.add(dot);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitle.setForeground(mutedText);
        titleBar.add(lblTitle);

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 5, 0);
        card.add(titleBar, gbc);

        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblValue.setForeground(textColor);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 8, 0, 0);
        card.add(lblValue, gbc);

        return card;
    }

    private void loadAnalyticsData() {
        try {
            Connection conn = Koneksi.connect();
            if (conn == null) return;

            Statement stmt = conn.createStatement();
            
            // 1. Fetch total revenue
            ResultSet rsRevenue = stmt.executeQuery("SELECT SUM(total) AS total_revenue FROM transaksi");
            int totalRevenue = 0;
            if (rsRevenue.next()) {
                totalRevenue = rsRevenue.getInt("total_revenue");
            }
            lblTotalRevenue.setText(formatRupiah(totalRevenue));
            rsRevenue.close();

            // 2. Fetch total count
            ResultSet rsCount = stmt.executeQuery("SELECT COUNT(*) AS total_count FROM transaksi");
            int totalCount = 0;
            if (rsCount.next()) {
                totalCount = rsCount.getInt("total_count");
            }
            lblTotalCount.setText(String.format("%,d", totalCount));
            rsCount.close();

            // 3. Fetch average transaction value
            ResultSet rsAvg = stmt.executeQuery("SELECT AVG(total) AS avg_value FROM transaksi");
            double avgValue = 0;
            if (rsAvg.next()) {
                avgValue = rsAvg.getDouble("avg_value");
            }
            lblAvgValue.setText(formatRupiah((int) avgValue));
            rsAvg.close();

            // 4. Fetch logs
            tableModel.setRowCount(0);
            String sqlLogs = "SELECT t.id_transaksi, t.tanggal, u.username AS nama_kasir, t.total " +
                             "FROM transaksi t " +
                             "LEFT JOIN users u ON t.id_kasir = u.id " +
                             "ORDER BY t.id_transaksi DESC";
            ResultSet rsLogs = stmt.executeQuery(sqlLogs);
            SimpleDateFormat sdfInput = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            SimpleDateFormat sdfOutput = new SimpleDateFormat("dd MMM yyyy, HH:mm");

            while (rsLogs.next()) {
                String formattedDate = "";
                try {
                    String rawDate = rsLogs.getString("tanggal");
                    Date date = sdfInput.parse(rawDate);
                    formattedDate = sdfOutput.format(date);
                } catch (Exception ex) {
                    formattedDate = rsLogs.getString("tanggal"); // fallback
                }

                tableModel.addRow(new Object[]{
                        String.format("%06d", rsLogs.getInt("id_transaksi")),
                        formattedDate,
                        rsLogs.getString("nama_kasir") != null ? rsLogs.getString("nama_kasir").toUpperCase() : "SYSTEM",
                        formatRupiah(rsLogs.getInt("total"))
                });
            }
            rsLogs.close();
            stmt.close();
            conn.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat analitik: " + e.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void loadBestSellers(DefaultTableModel bestModel) {
        bestModel.setRowCount(0);
        try {
            Connection conn = Koneksi.connect();
            if (conn == null) return;
            String sql = "SELECT m.nama_menu, SUM(dt.qty) AS terjual FROM detail_transaksi dt LEFT JOIN menu m ON dt.id_menu = m.id_menu GROUP BY dt.id_menu ORDER BY terjual DESC LIMIT 10";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                bestModel.addRow(new Object[]{rs.getString("nama_menu"), rs.getInt("terjual")});
            }
            rs.close(); stmt.close(); conn.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat menu terlaris: " + e.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadOwnerReportDaily(DefaultTableModel rptModel) {
        rptModel.setRowCount(0);
        try {
            Connection conn = Koneksi.connect();
            if (conn == null) return;
            String sql = "SELECT DATE(tanggal) AS periode, COUNT(*) AS transaksi, SUM(total) AS pendapatan FROM transaksi GROUP BY DATE(tanggal) ORDER BY DATE(tanggal) DESC LIMIT 14";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                rptModel.addRow(new Object[]{rs.getString("periode"), rs.getInt("transaksi"), formatRupiah(rs.getInt("pendapatan"))});
            }
            rs.close(); stmt.close(); conn.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan harian: " + e.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadOwnerReportWeekly(DefaultTableModel rptModel) {
        rptModel.setRowCount(0);
        try {
            Connection conn = Koneksi.connect();
            if (conn == null) return;
            String sql = "SELECT YEAR(tanggal) AS yr, WEEK(tanggal,1) AS wk, COUNT(*) AS transaksi, SUM(total) AS pendapatan FROM transaksi GROUP BY yr,wk ORDER BY yr DESC, wk DESC LIMIT 12";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                String periode = "Week " + rs.getInt("wk") + " - " + rs.getInt("yr");
                rptModel.addRow(new Object[]{periode, rs.getInt("transaksi"), formatRupiah(rs.getInt("pendapatan"))});
            }
            rs.close(); stmt.close(); conn.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan mingguan: " + e.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String formatRupiah(int value) {
        return "Rp " + String.format("%,d", value);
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
