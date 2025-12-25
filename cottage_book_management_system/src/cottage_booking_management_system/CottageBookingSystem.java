package cottage_booking_management_system;

import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.*;

public class CottageBookingSystem {

    public static void main(String[] args) {
        
        DBHelper.init();

        
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            
           
            UIManager.put("Panel.background", new Color(245, 248, 250));
            UIManager.put("Label.foreground", new Color(20, 20, 20));
            UIManager.put("TextField.foreground", Color.BLACK);
            UIManager.put("TextField.background", Color.WHITE);
            UIManager.put("TextField.selectionBackground", new Color(0, 120, 215));
            UIManager.put("TextField.selectionForeground", Color.WHITE);
            UIManager.put("TextArea.foreground", Color.BLACK);
            UIManager.put("TextArea.background", Color.WHITE);
            UIManager.put("ComboBox.foreground", Color.BLACK);
            UIManager.put("ComboBox.background", Color.WHITE);
            UIManager.put("Table.foreground", Color.BLACK);
            UIManager.put("Table.background", Color.WHITE);
            UIManager.put("Table.selectionBackground", new Color(220, 240, 255));
            UIManager.put("Table.selectionForeground", Color.BLACK);
            UIManager.put("TableHeader.foreground", Color.WHITE);
            UIManager.put("TableHeader.background", new Color(50, 100, 180));
            UIManager.put("ScrollBar.thumb", new Color(180, 190, 200));
            UIManager.put("ScrollBar.track", new Color(230, 235, 240));
            UIManager.put("TitledBorder.titleColor", new Color(50, 50, 50));
        } catch (Exception e) {
            e.printStackTrace();
        }

       
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    static class User {
        String username, password, role;
        String fullname, email, phone, address, gender, age, birthdate;
        String profileImage;

        public User(String u, String p, String r) {
            username = u;
            password = p;
            role = r;
        }

        public User(String u, String p, String r, String fn, String em, String ph, String ad, String gn, String ag,
                String bd, String img) {
            this(u, p, r);
            fullname = fn;
            email = em;
            phone = ph;
            address = ad;
            gender = gn;
            age = ag;
            birthdate = bd;
            profileImage = img;
        }
    }

    static class Cottage {
        String id, name, type, imagePath;

        public Cottage(String i, String n, String t, String img) {
            id = i;
            name = n;
            type = t;
            imagePath = img;
        }

        public int getDayPrice() {
            return type.equalsIgnoreCase("Small") ? 250 : 500;
        }

        public int getNightPrice() {
            return type.equalsIgnoreCase("Small") ? 500 : 1000;
        }
    }

    static class Booking {
        String id, username, cottageId, date, timeSlot, status, paymentMethod, paymentReference;
        int amount;

        public Booking(String id, String u, String c, String d, String t) {
            this.id = id;
            username = u;
            cottageId = c;
            date = d;
            timeSlot = t;
            this.status = "PENDING"; 
        }

        public Booking(String id, String u, String c, String d, String t, String status, String paymentMethod, 
                      String paymentReference, int amount) {
            this(id, u, c, d, t);
            this.status = status;
            this.paymentMethod = paymentMethod;
            this.paymentReference = paymentReference;
            this.amount = amount;
        }
    }

    static class DBHelper {
        private static final String URL = "jdbc:sqlite:cottage_system.db";

        public static Connection connect() throws SQLException {
            return DriverManager.getConnection(URL);
        }

        public static void init() {
            try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
              
                stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                        "username TEXT PRIMARY KEY, " +
                        "password TEXT, " +
                        "role TEXT, " +
                        "fullname TEXT, " +
                        "email TEXT, " +
                        "phone TEXT, " +
                        "address TEXT, " +
                        "gender TEXT, " +
                        "age TEXT, " +
                        "birthdate TEXT, " +
                        "profile_image TEXT)");

                stmt.execute("CREATE TABLE IF NOT EXISTS cottages (id TEXT PRIMARY KEY, name TEXT, type TEXT, image_path TEXT)");

                stmt.execute("CREATE TABLE IF NOT EXISTS bookings (" +
                        "id TEXT PRIMARY KEY, " +
                        "username TEXT, " +
                        "cottage_id TEXT, " +
                        "date TEXT, " +
                        "time_slot TEXT, " +
                        "status TEXT DEFAULT 'PENDING', " +
                        "payment_method TEXT, " +
                        "payment_reference TEXT, " +
                        "amount INTEGER, " +
                        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

                if (!checkUserExists("admin")) {
                    stmt.execute("INSERT INTO users (username, password, role) VALUES ('admin', 'admin123', 'ADMIN')");
                }

                ResultSet rs = stmt.executeQuery("SELECT count(*) FROM cottages");
                if (rs.next() && rs.getInt(1) == 0) {
                    stmt.execute("INSERT INTO cottages VALUES ('S1', 'Small Cottage 1', 'Small', '1smallcottage.jpg')");
                    stmt.execute("INSERT INTO cottages VALUES ('S2', 'Small Cottage 2', 'Small', '2smallcottage.jpg')");
                    stmt.execute("INSERT INTO cottages VALUES ('S3', 'Small Cottage 3', 'Small', '3smallcottage.jpg')");
                    stmt.execute("INSERT INTO cottages VALUES ('L1', 'Large Cottage 1', 'Large', '1large_cottage.jpg')");
                    stmt.execute("INSERT INTO cottages VALUES ('L2', 'Large Cottage 2', 'Large', '2large_cottage.jpg')");
                    stmt.execute("INSERT INTO cottages VALUES ('L3', 'Large Cottage 3', 'Large', '3large_cottage.jpg')");
                    stmt.execute("INSERT INTO cottages VALUES ('L4', 'Large Cottage 4', 'Large', '4large_cottage.jpg')");
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        public static boolean checkUserExists(String username) {
            try (Connection conn = connect();
                    PreparedStatement pstmt = conn.prepareStatement("SELECT 1 FROM users WHERE username = ?")) {
                pstmt.setString(1, username);
                return pstmt.executeQuery().next();
            } catch (SQLException e) {
                return false;
            }
        }

        public static User authenticate(String username, String password) {
            try (Connection conn = connect();
                    PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM users WHERE username = ? AND password = ?")) {
                pstmt.setString(1, username);
                pstmt.setString(2, password);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    return new User(
                            username, password, rs.getString("role"),
                            rs.getString("fullname"), rs.getString("email"), rs.getString("phone"),
                            rs.getString("address"), rs.getString("gender"), rs.getString("age"),
                            rs.getString("birthdate"),
                            rs.getString("profile_image"));
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return null;
        }

        public static void registerUser(User u) {
            try (Connection conn = connect();
                    PreparedStatement pstmt = conn.prepareStatement(
                            "INSERT INTO users (username, password, role, fullname, email, phone, address, gender, age, birthdate, profile_image) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                pstmt.setString(1, u.username);
                pstmt.setString(2, u.password);
                pstmt.setString(3, "USER");
                pstmt.setString(4, u.fullname);
                pstmt.setString(5, u.email);
                pstmt.setString(6, u.phone);
                pstmt.setString(7, u.address);
                pstmt.setString(8, u.gender);
                pstmt.setString(9, u.age);
                pstmt.setString(10, u.birthdate);
                pstmt.setString(11, u.profileImage);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        public static void updateUser(User u) {
            try (Connection conn = connect();
                    PreparedStatement pstmt = conn.prepareStatement(
                            "UPDATE users SET fullname=?, email=?, phone=?, address=?, gender=?, age=?, birthdate=?, profile_image=? WHERE username=?")) {
                pstmt.setString(1, u.fullname);
                pstmt.setString(2, u.email);
                pstmt.setString(3, u.phone);
                pstmt.setString(4, u.address);
                pstmt.setString(5, u.gender);
                pstmt.setString(6, u.age);
                pstmt.setString(7, u.birthdate);
                pstmt.setString(8, u.profileImage);
                pstmt.setString(9, u.username);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        public static void updatePassword(String username, String newPass) {
            try (Connection conn = connect();
                    PreparedStatement pstmt = conn.prepareStatement("UPDATE users SET password=? WHERE username=?")) {
                pstmt.setString(1, newPass);
                pstmt.setString(2, username);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        public static List<Cottage> getCottages() {
            List<Cottage> list = new ArrayList<>();
            try (Connection conn = connect();
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery("SELECT * FROM cottages")) {
                while (rs.next())
                    list.add(new Cottage(rs.getString("id"), rs.getString("name"), rs.getString("type"),
                            rs.getString("image_path")));
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return list;
        }

        public static void addCottage(Cottage c) {
            try (Connection conn = connect();
                    PreparedStatement pstmt = conn.prepareStatement("INSERT INTO cottages VALUES (?, ?, ?, ?)")) {
                pstmt.setString(1, c.id);
                pstmt.setString(2, c.name);
                pstmt.setString(3, c.type);
                pstmt.setString(4, c.imagePath);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        public static void deleteCottage(String id) {
            try (Connection conn = connect();
                    PreparedStatement pstmt = conn.prepareStatement("DELETE FROM cottages WHERE id = ?")) {
                pstmt.setString(1, id);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        public static List<Booking> getBookings() {
            List<Booking> list = new ArrayList<>();
            try (Connection conn = connect();
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery("SELECT * FROM bookings ORDER BY created_at DESC")) {
                while (rs.next())
                    list.add(new Booking(
                            rs.getString("id"), 
                            rs.getString("username"), 
                            rs.getString("cottage_id"),
                            rs.getString("date"), 
                            rs.getString("time_slot"),
                            rs.getString("status"),
                            rs.getString("payment_method"),
                            rs.getString("payment_reference"),
                            rs.getInt("amount")));
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return list;
        }

        public static List<Booking> getUserBookings(String username) {
            List<Booking> list = new ArrayList<>();
            try (Connection conn = connect();
                    PreparedStatement pstmt = conn.prepareStatement(
                            "SELECT * FROM bookings WHERE username = ? ORDER BY created_at DESC")) {
                pstmt.setString(1, username);
                ResultSet rs = pstmt.executeQuery();
                while (rs.next())
                    list.add(new Booking(
                            rs.getString("id"), 
                            rs.getString("username"), 
                            rs.getString("cottage_id"),
                            rs.getString("date"), 
                            rs.getString("time_slot"),
                            rs.getString("status"),
                            rs.getString("payment_method"),
                            rs.getString("payment_reference"),
                            rs.getInt("amount")));
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return list;
        }

        public static void addBooking(Booking b) {
            try (Connection conn = connect();
                    PreparedStatement pstmt = conn.prepareStatement(
                            "INSERT INTO bookings (id, username, cottage_id, date, time_slot, status, payment_method, payment_reference, amount) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                pstmt.setString(1, b.id);
                pstmt.setString(2, b.username);
                pstmt.setString(3, b.cottageId);
                pstmt.setString(4, b.date);
                pstmt.setString(5, b.timeSlot);
                pstmt.setString(6, b.status);
                pstmt.setString(7, b.paymentMethod);
                pstmt.setString(8, b.paymentReference);
                pstmt.setInt(9, b.amount);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        public static void updateBookingStatus(String bookingId, String status) {
            try (Connection conn = connect();
                    PreparedStatement pstmt = conn.prepareStatement(
                            "UPDATE bookings SET status = ? WHERE id = ?")) {
                pstmt.setString(1, status);
                pstmt.setString(2, bookingId);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        public static void deleteBooking(String id) {
            try (Connection conn = connect();
                    PreparedStatement pstmt = conn.prepareStatement("DELETE FROM bookings WHERE id = ?")) {
                pstmt.setString(1, id);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        public static boolean isBooked(String cottageId, String date, String timeSlot) {
            try (Connection conn = connect();
                    PreparedStatement pstmt = conn.prepareStatement(
                            "SELECT 1 FROM bookings WHERE cottage_id = ? AND date = ? AND time_slot = ? AND status != 'CANCELLED'")) {
                pstmt.setString(1, cottageId);
                pstmt.setString(2, date);
                pstmt.setString(3, timeSlot);
                return pstmt.executeQuery().next();
            } catch (SQLException e) {
                return false;
            }
        }

        public static void deleteUser(String username) {
            try (Connection conn = connect();
                    PreparedStatement pstmt = conn.prepareStatement("DELETE FROM users WHERE username = ?")) {
                pstmt.setString(1, username);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        public static List<User> getAllUsers() {
            List<User> list = new ArrayList<>();
            try (Connection conn = connect();
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery("SELECT * FROM users")) {
                while (rs.next()) {
                    list.add(new User(
                            rs.getString("username"), "******", rs.getString("role"),
                            rs.getString("fullname"), rs.getString("email"), rs.getString("phone"),
                            rs.getString("address"), rs.getString("gender"), rs.getString("age"),
                            rs.getString("birthdate"),
                            rs.getString("profile_image")));
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return list;
        }
        
        public static int calculateTotalRevenue() {
            int total = 0;
            try (Connection conn = connect();
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery("SELECT SUM(amount) FROM bookings WHERE status = 'APPROVED'")) {
                if (rs.next()) {
                    total = rs.getInt(1);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return total;
        }
        
        // NEW: Get booking details with cottage information
        public static Object[][] getBookingDetailsForUser(String username) {
            List<Object[]> result = new ArrayList<>();
            try (Connection conn = connect();
                 PreparedStatement pstmt = conn.prepareStatement(
                         "SELECT b.id, c.name, b.date, b.time_slot, b.amount, b.payment_method, b.status, b.payment_reference " +
                         "FROM bookings b " +
                         "LEFT JOIN cottages c ON b.cottage_id = c.id " +
                         "WHERE b.username = ? " +
                         "ORDER BY b.created_at DESC")) {
                pstmt.setString(1, username);
                ResultSet rs = pstmt.executeQuery();
                while (rs.next()) {
                    result.add(new Object[]{
                        rs.getString("id").substring(0, 8).toUpperCase(),
                        rs.getString("name"),
                        rs.getString("date"),
                        rs.getString("time_slot"),
                        "P" + rs.getInt("amount"),
                        rs.getString("payment_method"),
                        rs.getString("status"),
                        rs.getString("payment_reference")
                    });
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return result.toArray(new Object[0][]);
        }
        
        // NEW: Get all booking details with user and cottage information for admin
        public static Object[][] getAllBookingDetails() {
            List<Object[]> result = new ArrayList<>();
            try (Connection conn = connect();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                         "SELECT b.id, u.username, u.fullname, c.name, b.date, b.time_slot, b.amount, " +
                         "b.payment_method, b.status, b.payment_reference, b.created_at " +
                         "FROM bookings b " +
                         "LEFT JOIN users u ON b.username = u.username " +
                         "LEFT JOIN cottages c ON b.cottage_id = c.id " +
                         "ORDER BY b.created_at DESC")) {
                while (rs.next()) {
                    result.add(new Object[]{
                        rs.getString("id").substring(0, 8).toUpperCase(),
                        rs.getString("username"),
                        rs.getString("fullname"),
                        rs.getString("name"),
                        rs.getString("date"),
                        rs.getString("time_slot"),
                        "P" + rs.getInt("amount"),
                        rs.getString("payment_method"),
                        rs.getString("status"),
                        rs.getString("payment_reference"),
                        rs.getString("created_at")
                    });
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return result.toArray(new Object[0][]);
        }
    }

    // ==========================================
    // UI CLASSES & STYLES - HIGH CONTRAST VERSION
    // ==========================================

    static class Style {
        // HIGH CONTRAST COLORS - All text is dark on light backgrounds
        public static final Color PRIMARY = new Color(0, 80, 160); // Dark blue
        public static final Color PRIMARY_HOVER = new Color(0, 60, 140);
        public static final Color SECONDARY = new Color(200, 80, 0); // Dark orange
        public static final Color SECONDARY_HOVER = new Color(180, 60, 0);
        public static final Color SUCCESS = new Color(0, 130, 50); // Dark green
        public static final Color SUCCESS_HOVER = new Color(0, 110, 40);
        public static final Color DANGER = new Color(180, 30, 40); // Dark red
        public static final Color DANGER_HOVER = new Color(160, 20, 30);
        public static final Color WARNING = new Color(200, 120, 0); // Dark orange-yellow
        public static final Color INFO = new Color(0, 100, 180); // Dark info blue
        
        // Background colors - Light backgrounds for dark text
        public static final Color BG_MAIN = new Color(248, 250, 252);
        public static final Color BG_DARK = new Color(240, 242, 245);
        public static final Color CARD_BG = Color.WHITE;
        
        // TEXT COLORS - ALL DARK FOR MAXIMUM VISIBILITY
        public static final Color TEXT_PRIMARY = new Color(10, 10, 10); // Very dark gray, almost black
        public static final Color TEXT_SECONDARY = new Color(40, 40, 40); // Dark gray
        public static final Color TEXT_LIGHT = new Color(70, 70, 70); // Medium dark gray
        public static final Color TEXT_DISABLED = new Color(100, 100, 100); // Still visible
        public static final Color TEXT_ON_DARK = Color.WHITE; // White text on dark backgrounds
        
        // Border colors
        public static final Color BORDER_PRIMARY = new Color(180, 190, 200);
        public static final Color BORDER_SECONDARY = new Color(200, 210, 220);
        
        // Table colors
        public static final Color TABLE_HEADER_BG = new Color(40, 90, 170);
        public static final Color TABLE_HEADER_TEXT = Color.WHITE;
        public static final Color TABLE_ROW_EVEN = Color.WHITE;
        public static final Color TABLE_ROW_ODD = new Color(250, 252, 255);
        public static final Color TABLE_ROW_HOVER = new Color(240, 248, 255);
        public static final Color TABLE_GRID = new Color(220, 230, 240);
        
        // LARGER FONTS FOR BETTER READABILITY
        public static final Font TITLE_FONT = new Font("Segoe UI Emoji", Font.BOLD, 32);
        public static final Font SUBTITLE_FONT = new Font("Segoe UI Emoji", Font.BOLD, 22);
        public static final Font HEADER_FONT = new Font("Segoe UI Emoji", Font.BOLD, 18);
        public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 16);
        public static final Font BODY_BOLD = new Font("Segoe UI", Font.BOLD, 16);
        public static final Font BTN_FONT = new Font("Segoe UI Emoji", Font.BOLD, 15);
        public static final Font SMALL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
        
        public static void styleTable(JTable table) {
            table.setRowHeight(40); // Taller rows
            table.setFont(BODY_FONT);
            table.setForeground(TEXT_PRIMARY);
            table.setBackground(TABLE_ROW_EVEN);
            table.setSelectionBackground(new Color(210, 230, 255));
            table.setSelectionForeground(TEXT_PRIMARY);
            table.setGridColor(TABLE_GRID);
            table.setShowHorizontalLines(true);
            table.setShowVerticalLines(false);
            table.setIntercellSpacing(new Dimension(0, 2));
            
            // Set custom renderer for better text visibility
            table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value,
                        boolean isSelected, boolean hasFocus, int row, int column) {
                    Component c = super.getTableCellRendererComponent(table, value, 
                            isSelected, hasFocus, row, column);
                    
                    c.setForeground(TEXT_PRIMARY); // Always dark text
                    
                    if (!isSelected) {
                        if (row % 2 == 0) {
                            c.setBackground(TABLE_ROW_EVEN);
                        } else {
                            c.setBackground(TABLE_ROW_ODD);
                        }
                    }
                    
                    // Center align for certain columns
                    if (value instanceof Number || column == 0) {
                        ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
                    } else {
                        ((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
                    }
                    
                    setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createEmptyBorder(0, 12, 0, 12),
                        getBorder()
                    ));
                    return c;
                }
            });
            
            JTableHeader header = table.getTableHeader();
            header.setDefaultRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value,
                        boolean isSelected, boolean hasFocus, int row, int column) {
                    JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    l.setFont(HEADER_FONT);
                    l.setBackground(TABLE_HEADER_BG);
                    l.setForeground(TABLE_HEADER_TEXT);
                    l.setHorizontalAlignment(SwingConstants.CENTER);
                    l.setOpaque(true);
                    l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, TABLE_GRID),
                        new EmptyBorder(10, 10, 10, 10)
                    ));
                    return l;
                }
            });
            header.setPreferredSize(new Dimension(0, 50));
            header.setReorderingAllowed(false);
        }

        public static void styleLabel(JLabel label) {
            label.setFont(BODY_FONT);
            label.setForeground(TEXT_PRIMARY);
        }

        public static void styleHeaderLabel(JLabel label) {
            label.setFont(HEADER_FONT);
            label.setForeground(TEXT_PRIMARY);
        }

        public static void styleTextField(JTextField field) {
            field.setFont(BODY_FONT);
            field.setForeground(TEXT_PRIMARY);
            field.setBackground(Color.WHITE);
            field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PRIMARY, 1),
                new EmptyBorder(12, 14, 12, 14)
            ));
            field.setSelectionColor(new Color(0, 120, 215));
            field.setSelectedTextColor(Color.WHITE);
        }
        
        public static void stylePasswordField(JPasswordField field) {
            styleTextField(field);
        }
        
        public static void styleComboBox(JComboBox<?> combo) {
            combo.setFont(BODY_FONT);
            combo.setForeground(TEXT_PRIMARY);
            combo.setBackground(Color.WHITE);
            combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PRIMARY, 1),
                new EmptyBorder(0, 10, 0, 10)
            ));
        }
        
        public static void styleButton(JButton button) {
            button.setFont(BTN_FONT);
            button.setFocusPainted(false);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            button.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        }
        
        public static void styleScrollPane(JScrollPane scrollPane) {
            scrollPane.getViewport().setBackground(Color.WHITE);
            scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_PRIMARY, 1));
        }
    }

    // High Contrast Modern Button
    static class ModernButton extends JButton {
        private Color normalColor;
        private Color hoverColor;
        private Color textColor = Color.WHITE;
        private int borderRadius = 8;

        public ModernButton(String text, Color bg) {
            super(text);
            this.normalColor = bg;
            this.hoverColor = new Color(
                Math.max(bg.getRed() - 30, 0),
                Math.max(bg.getGreen() - 30, 0),
                Math.max(bg.getBlue() - 30, 0)
            );
            
            Style.styleButton(this);
            setForeground(textColor);
            setContentAreaFilled(false);
            
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    setBackground(hoverColor);
                    repaint();
                }
                public void mouseExited(MouseEvent e) {
                    setBackground(normalColor);
                    repaint();
                }
            });
        }
        
        public ModernButton(String text, Color bg, Color textColor) {
            this(text, bg);
            this.textColor = textColor;
            setForeground(textColor);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Paint background
            if (getModel().isPressed()) {
                g2.setColor(hoverColor.darker());
            } else if (getModel().isRollover()) {
                g2.setColor(hoverColor);
            } else {
                g2.setColor(normalColor);
            }
            
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), borderRadius, borderRadius);
            
            g2.dispose();
            
            // Paint text
            super.paintComponent(g);
        }
        
        @Override
        public void setEnabled(boolean enabled) {
            super.setEnabled(enabled);
            if (!enabled) {
                setForeground(new Color(100, 100, 100));
            } else {
                setForeground(textColor);
            }
        }
    }

    // Base Frame with high contrast
    static class BaseFrame extends JFrame {
        public BaseFrame(String title) {
            super(title);
            setFont(Style.BODY_FONT);
            getContentPane().setBackground(Style.BG_MAIN);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            
            // Set icon
            try {
                setIconImage(Toolkit.getDefaultToolkit().getImage("images/icon.png"));
            } catch (Exception e) {
                // Continue without icon
            }
            
            addWindowListener(new WindowAdapter() {
                public void windowClosing(WindowEvent e) {
                    if (BaseFrame.this instanceof LoginFrame) {
                        int response = JOptionPane.showConfirmDialog(
                            BaseFrame.this,
                            "Exit Cottage Booking System?",
                            "Exit Confirmation",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.QUESTION_MESSAGE
                        );
                        if (response == JOptionPane.YES_OPTION) {
                            System.exit(0);
                        }
                    }
                }
            });
        }

        public void center() {
            setLocationRelativeTo(null);
        }
    }

    // ==========================================
    // NEW PAYMENT DIALOG
    // ==========================================
    static class PaymentDialog extends JDialog {
        private Cottage cottage;
        private User user;
        private String date;
        private String timeSlot;
        private int amount;
        private boolean paymentCompleted = false;
        
        private JComboBox<String> paymentMethodCombo;
        private JTextField referenceField;
        private JLabel amountLabel;
        
        public PaymentDialog(JFrame parent, Cottage cottage, User user, String date, String timeSlot, int amount) {
            super(parent, "Payment", true);
            this.cottage = cottage;
            this.user = user;
            this.date = date;
            this.timeSlot = timeSlot;
            this.amount = amount;
            
            initUI();
            setLocationRelativeTo(parent);
        }
        
        private void initUI() {
            setSize(500, 400);
            setLayout(new BorderLayout());
            getContentPane().setBackground(Style.BG_MAIN);
            setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            
            // Header
            JPanel headerPanel = new JPanel();
            headerPanel.setBackground(Style.PRIMARY);
            headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
            
            JLabel titleLabel = new JLabel("Payment Details");
            titleLabel.setFont(Style.TITLE_FONT);
            titleLabel.setForeground(Color.WHITE);
            headerPanel.add(titleLabel);
            
            add(headerPanel, BorderLayout.NORTH);
            
            // Main content
            JPanel contentPanel = new JPanel();
            contentPanel.setLayout(new GridBagLayout());
            contentPanel.setBackground(Color.WHITE);
            contentPanel.setBorder(new EmptyBorder(25, 30, 25, 30));
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.gridx = 0;
            gbc.gridy = 0;
            
            // Booking Summary
            JLabel summaryLabel = new JLabel("Booking Summary:");
            summaryLabel.setFont(Style.HEADER_FONT);
            summaryLabel.setForeground(Style.TEXT_PRIMARY);
            gbc.gridwidth = 2;
            contentPanel.add(summaryLabel, gbc);
            
            gbc.gridy++;
            JTextArea summaryArea = new JTextArea(
                "Cottage: " + cottage.name + "\n" +
                "Type: " + cottage.type + "\n" +
                "Date: " + date + "\n" +
                "Time Slot: " + timeSlot + "\n" +
                "Price: P" + amount
            );
            summaryArea.setEditable(false);
            summaryArea.setFont(Style.BODY_FONT);
            summaryArea.setForeground(Style.TEXT_SECONDARY);
            summaryArea.setBackground(new Color(245, 245, 245));
            summaryArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 1),
                new EmptyBorder(10, 10, 10, 10)
            ));
            gbc.gridwidth = 2;
            contentPanel.add(summaryArea, gbc);
            
            // Payment Method
            gbc.gridy++;
            gbc.gridwidth = 1;
            JLabel methodLabel = new JLabel("Payment Method:");
            methodLabel.setFont(Style.BODY_BOLD);
            methodLabel.setForeground(Style.TEXT_PRIMARY);
            contentPanel.add(methodLabel, gbc);
            
            gbc.gridx = 1;
            paymentMethodCombo = new JComboBox<>(new String[]{"GCash", "PayMaya", "Bank Transfer", "Cash"});
            Style.styleComboBox(paymentMethodCombo);
            paymentMethodCombo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2),
                new EmptyBorder(8, 12, 8, 12)
            ));
            contentPanel.add(paymentMethodCombo, gbc);
            
            // Reference Number
            gbc.gridx = 0;
            gbc.gridy++;
            JLabel refLabel = new JLabel("Reference Number:");
            refLabel.setFont(Style.BODY_BOLD);
            refLabel.setForeground(Style.TEXT_PRIMARY);
            contentPanel.add(refLabel, gbc);
            
            gbc.gridx = 1;
            referenceField = new JTextField();
            Style.styleTextField(referenceField);
            referenceField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2),
                new EmptyBorder(10, 12, 10, 12)
            ));
            contentPanel.add(referenceField, gbc);
            
            // Amount
            gbc.gridx = 0;
            gbc.gridy++;
            JLabel amtLabel = new JLabel("Amount to Pay:");
            amtLabel.setFont(Style.BODY_BOLD);
            amtLabel.setForeground(Style.TEXT_PRIMARY);
            contentPanel.add(amtLabel, gbc);
            
            gbc.gridx = 1;
            amountLabel = new JLabel("P" + amount);
            amountLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
            amountLabel.setForeground(Style.SUCCESS);
            contentPanel.add(amountLabel, gbc);
            
            // Instructions
            gbc.gridx = 0;
            gbc.gridy++;
            gbc.gridwidth = 2;
            JTextArea instructionArea = new JTextArea(
                "Instructions:\n" +
                "1. Complete the payment using selected method\n" +
                "2. Enter the transaction reference number\n" +
                "3. Click 'Confirm Payment' to complete booking\n" +
                "4. Admin will verify and approve your booking"
            );
            instructionArea.setEditable(false);
            instructionArea.setFont(Style.SMALL_FONT);
            instructionArea.setForeground(Style.TEXT_SECONDARY);
            instructionArea.setBackground(new Color(250, 250, 250));
            instructionArea.setBorder(new EmptyBorder(10, 10, 10, 10));
            contentPanel.add(instructionArea, gbc);
            
            add(contentPanel, BorderLayout.CENTER);
            
            // Buttons
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
            buttonPanel.setBackground(Style.BG_MAIN);
            buttonPanel.setBorder(new EmptyBorder(10, 0, 20, 0));
            
            ModernButton payButton = new ModernButton("💳 Confirm Payment", Style.SUCCESS);
            payButton.setPreferredSize(new Dimension(180, 45));
            payButton.addActionListener(e -> processPayment());
            
            ModernButton cancelButton = new ModernButton("❌ Cancel", Style.DANGER);
            cancelButton.setPreferredSize(new Dimension(140, 45));
            cancelButton.addActionListener(e -> dispose());
            
            buttonPanel.add(payButton);
            buttonPanel.add(cancelButton);
            
            add(buttonPanel, BorderLayout.SOUTH);
        }
        
        private void processPayment() {
            String paymentMethod = (String) paymentMethodCombo.getSelectedItem();
            String reference = referenceField.getText().trim();
            
            if (reference.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Please enter the payment reference number", 
                    "Missing Information", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Create booking with payment details
            Booking booking = new Booking(
                UUID.randomUUID().toString(),
                user.username,
                cottage.id,
                date,
                timeSlot,
                "PENDING", // Status will be pending until admin approves
                paymentMethod,
                reference,
                amount
            );
            
            DBHelper.addBooking(booking);
            paymentCompleted = true;
            
            JOptionPane.showMessageDialog(this,
                "✅ Payment Submitted Successfully!\n\n" +
                "Booking Reference: " + booking.id.substring(0, 8).toUpperCase() + "\n" +
                "Status: Pending (Awaiting Admin Approval)\n" +
                "You can view your booking status in 'My Bookings'",
                "Payment Successful",
                JOptionPane.INFORMATION_MESSAGE);
                
            dispose();
        }
        
        public boolean isPaymentCompleted() {
            return paymentCompleted;
        }
    }

    // Status cell renderer for color coding
    static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (value != null) {
                String status = value.toString();
                switch (status.toUpperCase()) {
                    case "PENDING":
                        c.setBackground(new Color(255, 243, 205)); // Light yellow
                        c.setForeground(new Color(133, 100, 4)); // Dark yellow
                        break;
                    case "APPROVED":
                        c.setBackground(new Color(212, 237, 218)); // Light green
                        c.setForeground(new Color(21, 87, 36)); // Dark green
                        break;
                    case "CANCELLED":
                        c.setBackground(new Color(248, 215, 218)); // Light red
                        c.setForeground(new Color(114, 28, 36)); // Dark red
                        break;
                    default:
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                }
                
                // Center align status
                ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
            }
            
            return c;
        }
    }

    // Login Frame with high contrast
    static class LoginFrame extends BaseFrame {
        JTextField userField;
        JPasswordField passField;
        JLabel statusLabel;

        public LoginFrame() {
            super("Cottage Booking System - Login");
            setSize(550, 500); // Larger for better visibility
            setLayout(new BorderLayout());
            getContentPane().setBackground(Style.BG_MAIN);

            // Main panel with shadow
            JPanel mainPanel = new JPanel(new GridBagLayout());
            mainPanel.setBackground(Style.BG_MAIN);
            mainPanel.setBorder(new EmptyBorder(40, 40, 40, 40));

            // Card panel
            JPanel card = new JPanel();
            card.setLayout(new GridBagLayout());
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 190, 200), 1),
                new EmptyBorder(40, 50, 40, 50)
            ));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(15, 0, 15, 0);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.weightx = 1.0;

            // Title with high contrast
            JLabel title = new JLabel("Cottage Booking System", SwingConstants.CENTER);
            title.setFont(Style.TITLE_FONT);
            title.setForeground(Style.PRIMARY);
            card.add(title, gbc);

            gbc.gridy++;
            JLabel subtitle = new JLabel("Login to Your Account", SwingConstants.CENTER);
            subtitle.setFont(Style.SUBTITLE_FONT);
            subtitle.setForeground(Style.TEXT_SECONDARY);
            card.add(subtitle, gbc);

            gbc.gridy++;
            gbc.insets = new Insets(40, 0, 10, 0);
            JLabel uL = new JLabel("Username");
            uL.setFont(Style.BODY_BOLD);
            uL.setForeground(Style.TEXT_PRIMARY);
            card.add(uL, gbc);

            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 20, 0);
            userField = new JTextField(20);
            Style.styleTextField(userField);
            userField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2),
                new EmptyBorder(12, 14, 12, 14)
            ));
            card.add(userField, gbc);

            gbc.gridy++;
            gbc.insets = new Insets(20, 0, 10, 0);
            JLabel pL = new JLabel("Password");
            pL.setFont(Style.BODY_BOLD);
            pL.setForeground(Style.TEXT_PRIMARY);
            card.add(pL, gbc);

            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 40, 0);
            passField = new JPasswordField(20);
            Style.stylePasswordField(passField);
            passField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2),
                new EmptyBorder(12, 14, 12, 14)
            ));
            card.add(passField, gbc);

            gbc.gridy++;
            gbc.insets = new Insets(10, 0, 20, 0);
            ModernButton loginBtn = new ModernButton("Login", Style.PRIMARY);
            loginBtn.setPreferredSize(new Dimension(140, 50));
            loginBtn.addActionListener(e -> login());
            
            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
            btnPanel.setBackground(Color.WHITE);
            btnPanel.add(loginBtn);

            ModernButton regBtn = new ModernButton("Sign Up", Style.SECONDARY);
            regBtn.setPreferredSize(new Dimension(140, 50));
            regBtn.addActionListener(e -> {
                new RegistrationFrame().setVisible(true);
                dispose();
            });
            btnPanel.add(regBtn);
            card.add(btnPanel, gbc);

            gbc.gridy++;
            statusLabel = new JLabel(" ", SwingConstants.CENTER);
            statusLabel.setFont(Style.BODY_FONT);
            statusLabel.setForeground(Style.DANGER);
            card.add(statusLabel, gbc);

            mainPanel.add(card);
            add(mainPanel, BorderLayout.CENTER);
            center();
        }

        private void login() {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword());
            
            if (username.isEmpty() || password.isEmpty()) {
                statusLabel.setText("Please enter username and password");
                statusLabel.setForeground(Style.DANGER);
                return;
            }
            
            User u = DBHelper.authenticate(username, password);
            if (u != null) {
                if ("ADMIN".equals(u.role))
                    new AdminDashboard(u).setVisible(true);
                else
                    new UserDashboard(u).setVisible(true);
                dispose();
            } else {
                statusLabel.setText("Invalid username or password");
                statusLabel.setForeground(Style.DANGER);
            }
        }
    }

    // Registration Frame with high contrast
    static class RegistrationFrame extends BaseFrame {
        JTextField fullnameF, emailF, userF, phoneF, addressF, ageF, birthdateF;
        JPasswordField passF;
        JComboBox<String> genderC;
        JLabel statusLabel;

        public RegistrationFrame() {
            super("Registration - Sign Up");
            setSize(600, 750);
            setLayout(new BorderLayout());

            // Header with dark background for contrast
            JPanel header = new JPanel(new BorderLayout());
            header.setBackground(Style.PRIMARY);
            header.setPreferredSize(new Dimension(getWidth(), 90));
            
            JPanel headerContent = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
            headerContent.setBackground(Style.PRIMARY);
            JLabel title = new JLabel("Create New Account");
            title.setFont(Style.TITLE_FONT);
            title.setForeground(Color.WHITE);
            headerContent.add(title);
            header.add(headerContent, BorderLayout.CENTER);
            add(header, BorderLayout.NORTH);

            // Form panel
            JPanel form = new JPanel(new GridBagLayout());
            form.setBackground(Color.WHITE);
            form.setBorder(new EmptyBorder(30, 50, 30, 50));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(12, 0, 12, 0);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;
            gbc.gridx = 0; gbc.gridy = 0;

            // Add all fields with high contrast labels
            fullnameF = addField(form, gbc, "Full Name *");
            emailF = addField(form, gbc, "Email *");
            userF = addField(form, gbc, "Username *");
            
            gbc.gridy++;
            JLabel passLabel = new JLabel("Password *");
            passLabel.setFont(Style.BODY_BOLD);
            passLabel.setForeground(Style.TEXT_PRIMARY);
            form.add(passLabel, gbc);
            gbc.gridy++;
            passF = new JPasswordField();
            Style.stylePasswordField(passF);
            passF.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2),
                new EmptyBorder(12, 14, 12, 14)
            ));
            form.add(passF, gbc);
            
            phoneF = addField(form, gbc, "Phone *");
            addressF = addField(form, gbc, "Address *");

            gbc.gridy++;
            JLabel genderLabel = new JLabel("Gender *");
            genderLabel.setFont(Style.BODY_BOLD);
            genderLabel.setForeground(Style.TEXT_PRIMARY);
            form.add(genderLabel, gbc);
            gbc.gridy++;
            genderC = new JComboBox<>(new String[]{"Male", "Female", "Other"});
            Style.styleComboBox(genderC);
            genderC.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2),
                new EmptyBorder(8, 12, 8, 12)
            ));
            form.add(genderC, gbc);

            ageF = addField(form, gbc, "Age *");
            birthdateF = addField(form, gbc, "Birthdate (YYYY-MM-DD) *");

            JScrollPane sp = new JScrollPane(form);
            sp.setBorder(null);
            sp.getVerticalScrollBar().setUnitIncrement(20);
            sp.getViewport().setBackground(Color.WHITE);
            add(sp, BorderLayout.CENTER);

            // Bottom panel
            JPanel bottom = new JPanel(new BorderLayout());
            bottom.setBackground(Color.WHITE);
            bottom.setBorder(new EmptyBorder(10, 20, 20, 20));

            statusLabel = new JLabel(" ", SwingConstants.CENTER);
            statusLabel.setFont(Style.BODY_FONT);
            bottom.add(statusLabel, BorderLayout.NORTH);

            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 0));
            btnPanel.setBackground(Color.WHITE);
            
            ModernButton regBtn = new ModernButton("Register", Style.SUCCESS);
            regBtn.setPreferredSize(new Dimension(160, 50));
            regBtn.addActionListener(e -> register());
            btnPanel.add(regBtn);

            ModernButton backBtn = new ModernButton("Back to Login", Style.SECONDARY);
            backBtn.setPreferredSize(new Dimension(160, 50));
            backBtn.addActionListener(e -> {
                new LoginFrame().setVisible(true);
                dispose();
            });
            btnPanel.add(backBtn);

            bottom.add(btnPanel, BorderLayout.CENTER);
            add(bottom, BorderLayout.SOUTH);
            
            addWindowListener(new WindowAdapter() {
                public void windowClosing(WindowEvent e) {
                    new LoginFrame().setVisible(true);
                }
            });
            
            center();
        }

        private JTextField addField(JPanel p, GridBagConstraints gbc, String label) {
            gbc.gridy++;
            JLabel l = new JLabel(label);
            l.setFont(Style.BODY_BOLD);
            l.setForeground(Style.TEXT_PRIMARY);
            p.add(l, gbc);
            gbc.gridy++;
            JTextField f = new JTextField();
            Style.styleTextField(f);
            f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2),
                new EmptyBorder(12, 14, 12, 14)
            ));
            p.add(f, gbc);
            return f;
        }

        private void register() {
            // Validate all fields
            if (fullnameF.getText().trim().isEmpty() || emailF.getText().trim().isEmpty() || 
                userF.getText().trim().isEmpty() || new String(passF.getPassword()).isEmpty() || 
                phoneF.getText().trim().isEmpty() || addressF.getText().trim().isEmpty() ||
                ageF.getText().trim().isEmpty() || birthdateF.getText().trim().isEmpty()) {
                statusLabel.setText("Please fill all required fields (*).");
                statusLabel.setForeground(Style.DANGER);
                return;
            }

            // Validate email format
            if (!emailF.getText().contains("@") || !emailF.getText().contains(".")) {
                statusLabel.setText("Please enter a valid email address.");
                statusLabel.setForeground(Style.DANGER);
                return;
            }

            if (DBHelper.checkUserExists(userF.getText())) {
                statusLabel.setText("Username already exists.");
                statusLabel.setForeground(Style.DANGER);
                return;
            }

            // Create and register user
            User u = new User(
                    userF.getText().trim(), 
                    new String(passF.getPassword()), 
                    "USER",
                    fullnameF.getText().trim(), 
                    emailF.getText().trim(), 
                    phoneF.getText().trim(),
                    addressF.getText().trim(), 
                    (String)genderC.getSelectedItem(), 
                    ageF.getText().trim(), 
                    birthdateF.getText().trim(),
                    null);

            DBHelper.registerUser(u);
            statusLabel.setText("Registration Successful! Redirecting to login...");
            statusLabel.setForeground(Style.SUCCESS);

            Timer t = new Timer(1500, e -> {
                new LoginFrame().setVisible(true);
                dispose();
            });
            t.setRepeats(false);
            t.start();
        }
    }

    // Admin Dashboard with high contrast
    static class AdminDashboard extends BaseFrame {
        JPanel centerPanel;
        CardLayout cardLayout;
        User adminUser;
        JLabel welcomeLabel;

        public AdminDashboard(User user) {
            super("Admin Dashboard - Cottage Booking System");
            this.adminUser = user;
            setSize(1300, 800);
            setLayout(new BorderLayout());

            // Sidebar with dark background
            JPanel sidebar = new JPanel();
            sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
            sidebar.setBackground(new Color(40, 50, 80)); // Dark blue-gray
            sidebar.setPreferredSize(new Dimension(280, getHeight()));
            sidebar.setBorder(new EmptyBorder(30, 20, 30, 20));

            // Sidebar Title - White text on dark background
            JLabel title = new JLabel("Admin Panel");
            title.setFont(new Font("Segoe UI", Font.BOLD, 28));
            title.setForeground(Color.WHITE);
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            sidebar.add(title);
            
            JLabel subtitle = new JLabel("Cottage Booking System");
            subtitle.setFont(Style.BODY_FONT);
            subtitle.setForeground(new Color(200, 210, 230));
            subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
            sidebar.add(subtitle);
            
            sidebar.add(Box.createVerticalStrut(40));
            
            // Welcome label - White text
            welcomeLabel = new JLabel("Welcome, " + (user.fullname != null ? user.fullname : user.username));
            welcomeLabel.setFont(Style.BODY_BOLD);
            welcomeLabel.setForeground(Color.WHITE);
            welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            sidebar.add(welcomeLabel);
            sidebar.add(Box.createVerticalStrut(50));

            // Navigation Buttons - White text on dark background
            addSideBtn(sidebar, "📊 Dashboard", e -> switchCard("HOME"));
            addSideBtn(sidebar, "🏠 Manage Cottages", e -> switchCard("COTTAGES"));
            addSideBtn(sidebar, "👥 Manage Users", e -> switchCard("USERS"));
            addSideBtn(sidebar, "📅 View Bookings", e -> switchCard("BOOKINGS"));
            addSideBtn(sidebar, "💰 Sales Report", e -> switchCard("SALES"));
            sidebar.add(Box.createVerticalGlue());
            addSideBtn(sidebar, "🚪 Logout", e -> {
                new LoginFrame().setVisible(true);
                dispose();
            });

            add(sidebar, BorderLayout.WEST);

            // Main Content Area
            cardLayout = new CardLayout();
            centerPanel = new JPanel(cardLayout);
            centerPanel.setBackground(Style.BG_MAIN);

            centerPanel.add(createHomePanel(), "HOME");
            centerPanel.add(new ManageCottagesPanel(), "COTTAGES");
            centerPanel.add(new ViewUsersPanel(), "USERS");
            centerPanel.add(new ViewBookingsPanel(), "BOOKINGS");
            centerPanel.add(new SalesReportPanel(), "SALES");

            add(centerPanel, BorderLayout.CENTER);
            center();
        }

        private void addSideBtn(JPanel p, String text, ActionListener action) {
            JButton btn = new JButton(text) {
                @Override
                protected void paintComponent(Graphics g) {
                    if (getModel().isRollover() || getModel().isSelected()) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(new Color(255, 255, 255, 40)); // Semi-transparent white
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                        g2.dispose();
                    }
                    super.paintComponent(g);
                }
            };
            
            btn.setFont(Style.BTN_FONT);
            btn.setForeground(Color.WHITE);
            btn.setBackground(new Color(0, 0, 0, 0)); // Transparent
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setContentAreaFilled(false);
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.setMaximumSize(new Dimension(240, 50));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setBorder(new EmptyBorder(12, 25, 12, 25));
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.addActionListener(action);
            
            // Hover effect
            btn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { 
                    btn.setForeground(new Color(240, 240, 240)); // Slightly brighter white
                }
                public void mouseExited(MouseEvent e) { 
                    btn.setForeground(Color.WHITE); 
                }
            });

            p.add(btn);
            p.add(Box.createVerticalStrut(8));
        }

        private void switchCard(String cardName) {
            if(cardName.equals("HOME")) centerPanel.add(createHomePanel(), "HOME");
            else if(cardName.equals("COTTAGES")) centerPanel.add(new ManageCottagesPanel(), "COTTAGES");
            else if(cardName.equals("USERS")) centerPanel.add(new ViewUsersPanel(), "USERS");
            else if(cardName.equals("BOOKINGS")) centerPanel.add(new ViewBookingsPanel(), "BOOKINGS");
            else if(cardName.equals("SALES")) centerPanel.add(new SalesReportPanel(), "SALES");
            
            cardLayout.show(centerPanel, cardName);
        }

        private JPanel createHomePanel() {
            JPanel p = new JPanel(new GridBagLayout());
            p.setBackground(Style.BG_MAIN);
            p.setBorder(new EmptyBorder(40, 40, 40, 40));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(20, 20, 20, 20);
            gbc.gridx = 0; gbc.gridy = 0;
            gbc.fill = GridBagConstraints.BOTH;
            gbc.weightx = 1.0;
            gbc.weighty = 1.0;

            // Create high contrast stat cards
            p.add(createHighContrastStatCard("👥 Total Users", 
                  String.valueOf(DBHelper.getAllUsers().size()), 
                  Style.INFO, "Registered users in system"), gbc);
            gbc.gridx++;
            p.add(createHighContrastStatCard("🏠 Total Cottages", 
                  String.valueOf(DBHelper.getCottages().size()), 
                  Style.SUCCESS, "Available cottages"), gbc);
            gbc.gridx++;
            p.add(createHighContrastStatCard("📅 Total Bookings", 
                  String.valueOf(DBHelper.getBookings().size()), 
                  Style.WARNING, "Total bookings made"), gbc);
            gbc.gridx = 0; gbc.gridy++;
            gbc.gridwidth = 3;
            p.add(createHighContrastStatCard("💰 Total Revenue", 
                  "P" + DBHelper.calculateTotalRevenue(), 
                  Style.PRIMARY, "Total revenue from approved bookings"), gbc);

            return p;
        }

        private JPanel createHighContrastStatCard(String title, String count, Color accent, String description) {
            JPanel card = new JPanel(new BorderLayout());
            card.setPreferredSize(new Dimension(320, 200));
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 210, 220), 2),
                new EmptyBorder(25, 30, 25, 30)
            ));
            
            // Add subtle shadow for depth
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 0, 0, 30), 1),
                card.getBorder()
            ));

            JLabel t = new JLabel(title);
            t.setFont(Style.HEADER_FONT);
            t.setForeground(Style.TEXT_PRIMARY); // Dark text
            
            JLabel v = new JLabel(count);
            v.setFont(new Font("Segoe UI", Font.BOLD, 48));
            v.setForeground(accent); // Bright colored count
            
            JLabel desc = new JLabel(description);
            desc.setFont(Style.SMALL_FONT);
            desc.setForeground(Style.TEXT_LIGHT); // Medium dark text
            
            JPanel content = new JPanel();
            content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
            content.setBackground(Color.WHITE);
            content.add(t);
            content.add(Box.createVerticalStrut(15));
            content.add(v);
            content.add(Box.createVerticalStrut(10));
            content.add(desc);

            card.add(content, BorderLayout.CENTER);
            
            // Add left accent bar
            JPanel accentBar = new JPanel();
            accentBar.setBackground(accent);
            accentBar.setPreferredSize(new Dimension(8, card.getHeight()));
            card.add(accentBar, BorderLayout.WEST);

            return card;
        }
        
        // Inner classes for panels
        
        class ManageCottagesPanel extends JPanel {
            DefaultTableModel model;
            JTable table;
            JTextField idF, nameF, imgF;
            JComboBox<String> typeC;

            public ManageCottagesPanel() {
                setLayout(new BorderLayout());
                setBackground(Style.BG_MAIN);
                setBorder(new EmptyBorder(30, 30, 30, 30));

                // Header
                JPanel header = new JPanel(new BorderLayout());
                header.setBackground(Style.BG_MAIN);
                header.setBorder(new EmptyBorder(0, 0, 25, 0));
                
                JLabel title = new JLabel("Manage Cottages");
                title.setFont(Style.TITLE_FONT);
                title.setForeground(Style.PRIMARY);
                header.add(title, BorderLayout.WEST);
                
                JLabel count = new JLabel("Total: " + DBHelper.getCottages().size() + " cottages");
                count.setFont(Style.BODY_BOLD);
                count.setForeground(Style.TEXT_SECONDARY);
                header.add(count, BorderLayout.EAST);
                
                add(header, BorderLayout.NORTH);

                // Table with high contrast
                String[] cols = {"ID", "Name", "Type", "Day Price", "Night Price", "Image"};
                model = new DefaultTableModel(cols, 0) {
                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }
                };
                table = new JTable(model);
                Style.styleTable(table);
                refresh();
                
                JScrollPane sp = new JScrollPane(table);
                sp.setBorder(BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2));
                sp.getVerticalScrollBar().setUnitIncrement(20);
                add(sp, BorderLayout.CENTER);

                // Form with high contrast
                JPanel form = new JPanel(new GridBagLayout());
                form.setBackground(Color.WHITE);
                form.setBorder(new EmptyBorder(25, 25, 25, 25));
                GridBagConstraints gbc = new GridBagConstraints();
                gbc.insets = new Insets(10, 10, 10, 10);
                gbc.fill = GridBagConstraints.HORIZONTAL;
                
                // First row
                gbc.gridx = 0; gbc.gridy = 0;
                JLabel idL = new JLabel("Cottage ID:"); 
                idL.setFont(Style.BODY_BOLD);
                idL.setForeground(Style.TEXT_PRIMARY);
                form.add(idL, gbc);
                
                gbc.gridx = 1; 
                idF = new JTextField(15); 
                Style.styleTextField(idF);
                idF.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2),
                    new EmptyBorder(10, 12, 10, 12)
                ));
                form.add(idF, gbc);
                
                gbc.gridx = 2; 
                JLabel nL = new JLabel("Cottage Name:"); 
                nL.setFont(Style.BODY_BOLD);
                nL.setForeground(Style.TEXT_PRIMARY);
                form.add(nL, gbc);
                
                gbc.gridx = 3; 
                nameF = new JTextField(20); 
                Style.styleTextField(nameF);
                nameF.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2),
                    new EmptyBorder(10, 12, 10, 12)
                ));
                form.add(nameF, gbc);
                
                // Second row
                gbc.gridx = 0; gbc.gridy++;
                JLabel tL = new JLabel("Cottage Type:"); 
                tL.setFont(Style.BODY_BOLD);
                tL.setForeground(Style.TEXT_PRIMARY);
                form.add(tL, gbc);
                
                gbc.gridx = 1; 
                typeC = new JComboBox<>(new String[]{"Small", "Large"}); 
                Style.styleComboBox(typeC);
                typeC.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2),
                    new EmptyBorder(8, 12, 8, 12)
                ));
                form.add(typeC, gbc);
                
                gbc.gridx = 2; 
                JLabel iL = new JLabel("Image File:"); 
                iL.setFont(Style.BODY_BOLD);
                iL.setForeground(Style.TEXT_PRIMARY);
                form.add(iL, gbc);
                
                gbc.gridx = 3; 
                imgF = new JTextField("1smallcottage.jpg", 20); 
                Style.styleTextField(imgF);
                imgF.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2),
                    new EmptyBorder(10, 12, 10, 12)
                ));
                form.add(imgF, gbc);
                
                gbc.gridx = 4;
                ModernButton browseBtn = new ModernButton("📁 Browse...", Style.PRIMARY);
                browseBtn.setPreferredSize(new Dimension(140, 40));
                browseBtn.addActionListener(e -> {
                    JFileChooser fc = new JFileChooser(new File("images"));
                    fc.setFileFilter(new FileNameExtensionFilter("Images", "png", "jpg", "jpeg", "gif"));
                    int res = fc.showOpenDialog(ManageCottagesPanel.this);
                    if (res == JFileChooser.APPROVE_OPTION && fc.getSelectedFile() != null) {
                        File f = fc.getSelectedFile();
                        imgF.setText(f.getName());
                    }
                });
                form.add(browseBtn, gbc);

                // Buttons
                JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
                btns.setBackground(Color.WHITE);
                btns.setBorder(new EmptyBorder(20, 0, 0, 0));
                
                ModernButton addBtn = new ModernButton("➕ Add Cottage", Style.SUCCESS);
                addBtn.setPreferredSize(new Dimension(180, 45));
                addBtn.addActionListener(e -> addCottage());
                
                ModernButton delBtn = new ModernButton("🗑️ Remove Selected", Style.DANGER);
                delBtn.setPreferredSize(new Dimension(200, 45));
                delBtn.addActionListener(e -> delCottage());

                btns.add(addBtn);
                btns.add(delBtn);

                JPanel bottom = new JPanel(new BorderLayout());
                bottom.add(form, BorderLayout.CENTER);
                bottom.add(btns, BorderLayout.SOUTH);
                add(bottom, BorderLayout.SOUTH);
            }

            void refresh() {
                model.setRowCount(0);
                List<Cottage> cottages = DBHelper.getCottages();
                for (Cottage c : cottages) {
                    model.addRow(new Object[]{
                        c.id, 
                        c.name, 
                        c.type, 
                        "P" + c.getDayPrice(), 
                        "P" + c.getNightPrice(),
                        c.imagePath
                    });
                }
            }

            void addCottage() {
                if (idF.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter Cottage ID", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                DBHelper.addCottage(new Cottage(
                    idF.getText(), 
                    nameF.getText(), 
                    (String)typeC.getSelectedItem(), 
                    imgF.getText()
                ));
                refresh();
                idF.setText("");
                nameF.setText("");
                imgF.setText("1smallcottage.jpg");
            }

            void delCottage() {
                int row = table.getSelectedRow();
                if (row == -1) {
                    JOptionPane.showMessageDialog(this, "Please select a cottage to delete", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                String id = (String) model.getValueAt(row, 0);
                int confirm = JOptionPane.showConfirmDialog(
                    this, 
                    "Are you sure you want to delete cottage: " + id + "?", 
                    "Confirm Delete", 
                    JOptionPane.YES_NO_OPTION
                );
                
                if (confirm == JOptionPane.YES_OPTION) {
                    DBHelper.deleteCottage(id);
                    refresh();
                }
            }
        }

        class ViewUsersPanel extends JPanel {
            DefaultTableModel model;
            JTable table;

            public ViewUsersPanel() {
                setLayout(new BorderLayout());
                setBackground(Style.BG_MAIN);
                setBorder(new EmptyBorder(30, 30, 30, 30));
                
                // Header
                JPanel header = new JPanel(new BorderLayout());
                header.setBackground(Style.BG_MAIN);
                header.setBorder(new EmptyBorder(0, 0, 25, 0));
                
                JLabel title = new JLabel("Registered Users");
                title.setFont(Style.TITLE_FONT);
                title.setForeground(Style.PRIMARY);
                header.add(title, BorderLayout.WEST);
                
                JLabel count = new JLabel("Total: " + DBHelper.getAllUsers().size() + " users");
                count.setFont(Style.BODY_BOLD);
                count.setForeground(Style.TEXT_SECONDARY);
                header.add(count, BorderLayout.EAST);
                
                add(header, BorderLayout.NORTH);

                // Table
                String[] cols = {"Username", "Full Name", "Email", "Phone", "Role"};
                model = new DefaultTableModel(cols, 0) {
                    public boolean isCellEditable(int row, int column) { return false; }
                };
                table = new JTable(model);
                Style.styleTable(table);
                refresh();

                JScrollPane sp = new JScrollPane(table);
                sp.setBorder(BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2));
                sp.getVerticalScrollBar().setUnitIncrement(20);
                add(sp, BorderLayout.CENTER);

                // Buttons
                JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
                btnPanel.setBackground(Style.BG_MAIN);
                btnPanel.setBorder(new EmptyBorder(20, 0, 0, 0));
                
                ModernButton view = new ModernButton("👁️ View Details", Style.PRIMARY);
                view.setPreferredSize(new Dimension(170, 45));
                view.addActionListener(e -> {
                    int row = table.getSelectedRow();
                    if (row != -1) {
                        String username = (String) model.getValueAt(row, 0);
                        List<User> users = DBHelper.getAllUsers();
                        for(User u : users) {
                            if(u.username.equals(username)) {
                                new UserDetailDialog(AdminDashboard.this, u).setVisible(true);
                                break;
                            }
                        }
                    } else {
                         JOptionPane.showMessageDialog(AdminDashboard.this, "Please select a user first.");
                    }
                });
                
                ModernButton remove = new ModernButton("🗑️ Remove User", Style.DANGER);
                remove.setPreferredSize(new Dimension(170, 45));
                remove.addActionListener(e -> {
                    int row = table.getSelectedRow();
                    if (row != -1) {
                        String username = (String) model.getValueAt(row, 0);
                        if("admin".equalsIgnoreCase(username)) {
                             JOptionPane.showMessageDialog(AdminDashboard.this, "Cannot remove admin.");
                             return;
                        }
                        
                        int confirm = JOptionPane.showConfirmDialog(
                            AdminDashboard.this, 
                            "Are you sure you want to remove user: " + username + "?", 
                            "Confirm Removal", 
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE
                        );
                            
                        if(confirm == JOptionPane.YES_OPTION) {
                            DBHelper.deleteUser(username);
                            refresh();
                            JOptionPane.showMessageDialog(AdminDashboard.this, "User removed successfully.");
                        }
                    } else {
                        JOptionPane.showMessageDialog(AdminDashboard.this, "Please select a user to remove.");
                    }
                });
                
                btnPanel.add(view);
                btnPanel.add(remove);
                add(btnPanel, BorderLayout.SOUTH);
            }
            
            void refresh() {
                model.setRowCount(0);
                List<User> users = DBHelper.getAllUsers();
                for (User u : users)
                    model.addRow(new Object[]{u.username, u.fullname, u.email, u.phone, u.role});
            }
        }
        
        class ViewBookingsPanel extends JPanel {
            DefaultTableModel model;
            JTable table;

            public ViewBookingsPanel() {
                setLayout(new BorderLayout());
                setBackground(Style.BG_MAIN);
                setBorder(new EmptyBorder(30, 30, 30, 30));
                
                // Header
                JPanel header = new JPanel(new BorderLayout());
                header.setBackground(Style.BG_MAIN);
                header.setBorder(new EmptyBorder(0, 0, 25, 0));
                
                JLabel title = new JLabel("All Bookings - Admin");
                title.setFont(Style.TITLE_FONT);
                title.setForeground(Style.PRIMARY);
                header.add(title, BorderLayout.WEST);
                
                JLabel count = new JLabel("Total: " + DBHelper.getBookings().size() + " bookings");
                count.setFont(Style.BODY_BOLD);
                count.setForeground(Style.TEXT_SECONDARY);
                header.add(count, BorderLayout.EAST);
                
                add(header, BorderLayout.NORTH);
                
                // Table with approval controls
                String[] cols = {"Booking ID", "Username", "Full Name", "Cottage", "Date", "Time Slot", "Amount", "Payment Method", "Payment Ref", "Status", "Created At"};
                model = new DefaultTableModel(cols, 0) {
                    public boolean isCellEditable(int row, int column) { return false; }
                };
                table = new JTable(model);
                Style.styleTable(table);
                
                // Add status renderer
                table.getColumnModel().getColumn(9).setCellRenderer(new StatusCellRenderer());
                
                refreshBookings();
                
                JScrollPane sp = new JScrollPane(table);
                sp.setBorder(BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2));
                sp.getVerticalScrollBar().setUnitIncrement(20);
                add(sp, BorderLayout.CENTER);

                // Action buttons
                JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
                actionPanel.setBackground(Style.BG_MAIN);
                actionPanel.setBorder(new EmptyBorder(20, 0, 0, 0));
                
                ModernButton refreshBtn = new ModernButton("🔄 Refresh", Style.PRIMARY);
                refreshBtn.setPreferredSize(new Dimension(140, 45));
                refreshBtn.addActionListener(e -> refreshBookings());
                actionPanel.add(refreshBtn);
                
                ModernButton approveBtn = new ModernButton("✅ Approve", Style.SUCCESS);
                approveBtn.setPreferredSize(new Dimension(140, 45));
                approveBtn.addActionListener(e -> approveBooking());
                actionPanel.add(approveBtn);
                
                ModernButton cancelBtn = new ModernButton("❌ Cancel Booking", Style.DANGER);
                cancelBtn.setPreferredSize(new Dimension(180, 45));
                cancelBtn.addActionListener(e -> cancelBooking());
                actionPanel.add(cancelBtn);
                
                ModernButton viewDetailsBtn = new ModernButton("👁️ View Details", Style.INFO);
                viewDetailsBtn.setPreferredSize(new Dimension(160, 45));
                viewDetailsBtn.addActionListener(e -> viewBookingDetails());
                actionPanel.add(viewDetailsBtn);
                
                add(actionPanel, BorderLayout.SOUTH);
            }
            
            void refreshBookings() {
                model.setRowCount(0);
                Object[][] bookingData = DBHelper.getAllBookingDetails();
                for (Object[] row : bookingData) {
                    model.addRow(row);
                }
            }
            
            private void approveBooking() {
                int row = table.getSelectedRow();
                if (row != -1) {
                    String bookingId = (String) model.getValueAt(row, 0);
                    String status = (String) model.getValueAt(row, 9);
                    
                    if (status.equals("APPROVED")) {
                        JOptionPane.showMessageDialog(AdminDashboard.this, 
                            "This booking is already approved.",
                            "Already Approved",
                            JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }
                    
                    if (status.equals("CANCELLED")) {
                        JOptionPane.showMessageDialog(AdminDashboard.this, 
                            "Cannot approve a cancelled booking.",
                            "Cancelled Booking",
                            JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    
                    int confirm = JOptionPane.showConfirmDialog(
                        AdminDashboard.this, 
                        "Are you sure you want to approve this booking?\n\n" +
                        "Booking ID: " + bookingId + "\n" +
                        "User: " + model.getValueAt(row, 1) + "\n" +
                        "Cottage: " + model.getValueAt(row, 3) + "\n" +
                        "Date: " + model.getValueAt(row, 4),
                        "Confirm Approval", 
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                    );
                        
                    if (confirm == JOptionPane.YES_OPTION) {
                        // Find full booking ID
                        List<Booking> bookings = DBHelper.getBookings();
                        Booking selectedBooking = null;
                        for (Booking b : bookings) {
                            if (b.id.startsWith(bookingId.toLowerCase())) {
                                selectedBooking = b;
                                break;
                            }
                        }
                        
                        if (selectedBooking != null) {
                            DBHelper.updateBookingStatus(selectedBooking.id, "APPROVED");
                            refreshBookings();
                            JOptionPane.showMessageDialog(AdminDashboard.this, 
                                "✅ Booking approved successfully!\n\n" +
                                "The user can now see the updated status in their 'My Bookings' section.",
                                "Approval Successful",
                                JOptionPane.INFORMATION_MESSAGE);
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(AdminDashboard.this, 
                        "Please select a booking to approve.",
                        "No Selection",
                        JOptionPane.WARNING_MESSAGE);
                }
            }
            
            private void cancelBooking() {
                int row = table.getSelectedRow();
                if (row != -1) {
                    String bookingId = (String) model.getValueAt(row, 0);
                    String status = (String) model.getValueAt(row, 9);
                    
                    if (status.equals("CANCELLED")) {
                        JOptionPane.showMessageDialog(AdminDashboard.this, 
                            "This booking is already cancelled.",
                            "Already Cancelled",
                            JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }
                    
                    int confirm = JOptionPane.showConfirmDialog(
                        AdminDashboard.this, 
                        "Are you sure you want to cancel this booking?\n\n" +
                        "Booking ID: " + bookingId + "\n" +
                        "User: " + model.getValueAt(row, 1) + "\n" +
                        "Cottage: " + model.getValueAt(row, 3) + "\n" +
                        "Date: " + model.getValueAt(row, 4),
                        "Confirm Cancellation", 
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                    );
                        
                    if (confirm == JOptionPane.YES_OPTION) {
                        // Find full booking ID
                        List<Booking> bookings = DBHelper.getBookings();
                        Booking selectedBooking = null;
                        for (Booking b : bookings) {
                            if (b.id.startsWith(bookingId.toLowerCase())) {
                                selectedBooking = b;
                                break;
                            }
                        }
                        
                        if (selectedBooking != null) {
                            DBHelper.updateBookingStatus(selectedBooking.id, "CANCELLED");
                            refreshBookings();
                            JOptionPane.showMessageDialog(AdminDashboard.this, 
                                "Booking cancelled successfully.",
                                "Cancellation Successful",
                                JOptionPane.INFORMATION_MESSAGE);
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(AdminDashboard.this, 
                        "Please select a booking to cancel.",
                        "No Selection",
                        JOptionPane.WARNING_MESSAGE);
                }
            }
            
            private void viewBookingDetails() {
                int row = table.getSelectedRow();
                if (row != -1) {
                    String bookingId = (String) model.getValueAt(row, 0);
                    List<Booking> bookings = DBHelper.getBookings();
                    Booking selectedBooking = null;
                    
                    for (Booking b : bookings) {
                        if (b.id.startsWith(bookingId.toLowerCase())) {
                            selectedBooking = b;
                            break;
                        }
                    }
                    
                    if (selectedBooking != null) {
                        StringBuilder details = new StringBuilder();
                        details.append("=== BOOKING DETAILS ===\n\n");
                        details.append("Booking ID: ").append(selectedBooking.id.substring(0, 8).toUpperCase()).append("\n");
                        details.append("User: ").append(selectedBooking.username).append("\n");
                        details.append("Cottage ID: ").append(selectedBooking.cottageId).append("\n");
                        details.append("Date: ").append(selectedBooking.date).append("\n");
                        details.append("Time Slot: ").append(selectedBooking.timeSlot).append("\n");
                        details.append("Amount: P").append(selectedBooking.amount).append("\n");
                        details.append("Payment Method: ").append(selectedBooking.paymentMethod != null ? selectedBooking.paymentMethod : "N/A").append("\n");
                        details.append("Payment Reference: ").append(selectedBooking.paymentReference != null ? selectedBooking.paymentReference : "N/A").append("\n");
                        details.append("Status: ").append(selectedBooking.status).append("\n");
                        
                        JTextArea textArea = new JTextArea(details.toString());
                        textArea.setEditable(false);
                        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
                        textArea.setBorder(new EmptyBorder(10, 10, 10, 10));
                        
                        JScrollPane scrollPane = new JScrollPane(textArea);
                        scrollPane.setPreferredSize(new Dimension(400, 250));
                        
                        JOptionPane.showMessageDialog(AdminDashboard.this, scrollPane, 
                            "Booking Details", JOptionPane.INFORMATION_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(AdminDashboard.this, 
                        "Please select a booking to view details.",
                        "No Selection",
                        JOptionPane.WARNING_MESSAGE);
                }
            }
        }

        class SalesReportPanel extends JPanel {
            public SalesReportPanel() {
                setLayout(new BorderLayout());
                setBackground(Style.BG_MAIN);
                setBorder(new EmptyBorder(30, 30, 30, 30));

                // Header
                JPanel header = new JPanel(new BorderLayout());
                header.setBackground(Style.BG_MAIN);
                header.setBorder(new EmptyBorder(0, 0, 25, 0));
                
                JLabel title = new JLabel("Sales Report");
                title.setFont(Style.TITLE_FONT);
                title.setForeground(Style.PRIMARY);
                header.add(title, BorderLayout.WEST);

                add(header, BorderLayout.NORTH);

                // Table Data with status filter
                String[] cols = {"Date", "Booking ID", "Customer", "Cottage", "Type", "Slot", "Status", "Payment Method", "Amount"};
                DefaultTableModel model = new DefaultTableModel(cols, 0) {
                    public boolean isCellEditable(int row, int col) { return false; }
                };
                JTable table = new JTable(model);
                Style.styleTable(table);
                
                // Add status renderer
                table.getColumnModel().getColumn(6).setCellRenderer(new StatusCellRenderer());

                List<Booking> bookings = DBHelper.getBookings();
                List<Cottage> cottages = DBHelper.getCottages();
                
                int totalRevenue = 0;
                int pendingRevenue = 0;
                int approvedRevenue = 0;

                for (Booking b : bookings) {
                    Cottage c = cottages.stream().filter(x -> x.id.equals(b.cottageId)).findFirst().orElse(null);
                    if (c != null) {
                        if (b.status.equals("APPROVED")) {
                            totalRevenue += b.amount;
                            approvedRevenue += b.amount;
                        } else if (b.status.equals("PENDING")) {
                            pendingRevenue += b.amount;
                        }
                        
                        model.addRow(new Object[]{
                            b.date, 
                            b.id.substring(0, 8).toUpperCase(), 
                            b.username, 
                            c.name, 
                            c.type, 
                            b.timeSlot, 
                            b.status,
                            b.paymentMethod != null ? b.paymentMethod : "N/A",
                            "P" + b.amount
                        });
                    }
                }

                JScrollPane sp = new JScrollPane(table);
                sp.setBorder(BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2));
                sp.getVerticalScrollBar().setUnitIncrement(20);
                add(sp, BorderLayout.CENTER);

                // Stats Panel
                JPanel statsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
                statsPanel.setBackground(Style.BG_MAIN);
                statsPanel.setBorder(new EmptyBorder(20, 0, 0, 0));
                
                // Total Revenue Card
                statsPanel.add(createStatCard("💰 Total Approved Revenue", 
                    "P" + totalRevenue, Style.SUCCESS, "Revenue from approved bookings"));
                
                // Pending Revenue Card
                statsPanel.add(createStatCard("⏳ Pending Revenue", 
                    "P" + pendingRevenue, Style.WARNING, "Revenue from pending bookings"));
                
                // Bookings Count Card
                statsPanel.add(createStatCard("📊 Total Bookings", 
                    String.valueOf(bookings.size()), Style.INFO, 
                    "Approved: " + bookings.stream().filter(b -> b.status.equals("APPROVED")).count() + 
                    " | Pending: " + bookings.stream().filter(b -> b.status.equals("PENDING")).count()));
                
                add(statsPanel, BorderLayout.SOUTH);
            }
            
            private JPanel createStatCard(String title, String value, Color color, String subtitle) {
                JPanel card = new JPanel(new BorderLayout());
                card.setPreferredSize(new Dimension(250, 120));
                card.setBackground(Color.WHITE);
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color, 2),
                    new EmptyBorder(15, 20, 15, 20)
                ));
                
                JLabel titleLabel = new JLabel(title);
                titleLabel.setFont(Style.BODY_FONT);
                titleLabel.setForeground(Style.TEXT_SECONDARY);
                
                JLabel valueLabel = new JLabel(value);
                valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
                valueLabel.setForeground(color);
                
                JLabel subtitleLabel = new JLabel(subtitle);
                subtitleLabel.setFont(Style.SMALL_FONT);
                subtitleLabel.setForeground(Style.TEXT_LIGHT);
                
                JPanel content = new JPanel();
                content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
                content.setBackground(Color.WHITE);
                content.add(titleLabel);
                content.add(Box.createVerticalStrut(5));
                content.add(valueLabel);
                content.add(Box.createVerticalStrut(5));
                content.add(subtitleLabel);
                
                card.add(content, BorderLayout.CENTER);
                return card;
            }
        }
    }
    
    static class ViewBookingsDialog extends JDialog {
        public ViewBookingsDialog(JFrame owner) {
            super(owner, "All Bookings", true);
            setSize(850, 600);
            setLayout(new BorderLayout());
            getContentPane().setBackground(Style.BG_MAIN);
            ((JComponent)getContentPane()).setBorder(new EmptyBorder(25, 25, 25, 25));
            
            String[] cols = {"ID", "User", "Cottage", "Date", "Slot", "Status"};
            DefaultTableModel model = new DefaultTableModel(cols, 0);
            JTable table = new JTable(model);
            Style.styleTable(table);
            table.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());
            
            List<Booking> list = DBHelper.getBookings();
            for(Booking b : list) {
                model.addRow(new Object[]{b.id.substring(0,8), b.username, b.cottageId, b.date, b.timeSlot, b.status});
            }
            
            JScrollPane sp = new JScrollPane(table);
            sp.setBorder(BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2));
            add(sp, BorderLayout.CENTER);
            
            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            btnPanel.setBackground(Style.BG_MAIN);
            ModernButton close = new ModernButton("Close", Style.SECONDARY);
            close.setPreferredSize(new Dimension(140, 45));
            close.addActionListener(e -> dispose());
            btnPanel.add(close);
            add(btnPanel, BorderLayout.SOUTH);
            
            setLocationRelativeTo(owner);
        }
    }

    static class ViewUsersDialog extends JDialog {
        public ViewUsersDialog(JFrame owner) {
            super(owner, "Registered Users", true);
            setSize(750, 600);
            setLayout(new BorderLayout());
            getContentPane().setBackground(Style.BG_MAIN);
            ((JComponent)getContentPane()).setBorder(new EmptyBorder(25, 25, 25, 25));
            
            String[] cols = {"Username", "Name", "Email", "Phone"};
            DefaultTableModel model = new DefaultTableModel(cols, 0) {
                public boolean isCellEditable(int row, int column) { return false; }
            };
            JTable table = new JTable(model);
            Style.styleTable(table);

            List<User> users = DBHelper.getAllUsers();
            for (User u : users)
                model.addRow(new Object[]{u.username, u.fullname, u.email, u.phone});

            JScrollPane sp = new JScrollPane(table);
            sp.setBorder(BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2));
            add(sp, BorderLayout.CENTER);

            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
            btnPanel.setBackground(Style.BG_MAIN);
            ModernButton view = new ModernButton("View Details", Style.PRIMARY);
            view.setPreferredSize(new Dimension(160, 45));
            view.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row != -1) {
                    new UserDetailDialog(owner, users.get(row)).setVisible(true);
                }
            });
            btnPanel.add(view);
            
            ModernButton close = new ModernButton("Close", Style.SECONDARY);
            close.setPreferredSize(new Dimension(140, 45));
            close.addActionListener(e -> dispose());
            btnPanel.add(close);
            
            add(btnPanel, BorderLayout.SOUTH);

            setLocationRelativeTo(owner);
        }
    }

    static class UserDetailDialog extends JDialog {
        public UserDetailDialog(JFrame owner, User u) {
            super(owner, "User Details: " + u.username, true);
            setSize(550, 700);
            setLayout(new BorderLayout());
            getContentPane().setBackground(Style.BG_MAIN);

            // Header
            JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
            header.setBackground(Style.PRIMARY);
            header.setPreferredSize(new Dimension(getWidth(), 80));
            JLabel title = new JLabel("User Profile");
            title.setFont(Style.TITLE_FONT);
            title.setForeground(Color.WHITE);
            header.add(title);
            add(header, BorderLayout.NORTH);

            // Main content
            JPanel content = new JPanel(new BorderLayout());
            content.setBackground(Color.WHITE);
            content.setBorder(new EmptyBorder(25, 25, 25, 25));

            // Image
            JPanel imgP = new JPanel(new FlowLayout(FlowLayout.CENTER));
            imgP.setBackground(Color.WHITE);
            imgP.setBorder(new EmptyBorder(0, 0, 25, 0));
            
            JLabel imgL = new JLabel();
            imgL.setPreferredSize(new Dimension(180, 180));
            imgL.setBorder(BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2));
            imgL.setOpaque(true);
            imgL.setBackground(Color.WHITE);
            imgL.setHorizontalAlignment(SwingConstants.CENTER);
            
            if (u.profileImage != null) {
                try {
                    ImageIcon ii = new ImageIcon(u.profileImage);
                    Image img = ii.getImage().getScaledInstance(180, 180, Image.SCALE_SMOOTH);
                    imgL.setIcon(new ImageIcon(img));
                } catch (Exception e) { 
                    imgL.setText("No Image");
                    imgL.setFont(Style.BODY_FONT);
                    imgL.setForeground(Style.TEXT_LIGHT);
                }
            } else {
                imgL.setText("No Image");
                imgL.setFont(Style.BODY_FONT);
                imgL.setForeground(Style.TEXT_LIGHT);
            }
            imgP.add(imgL);
            content.add(imgP, BorderLayout.NORTH);

            // Info
            JPanel info = new JPanel(new GridBagLayout());
            info.setBackground(Color.WHITE);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(12, 15, 12, 15);
            gbc.anchor = GridBagConstraints.WEST;
            gbc.gridx = 0; gbc.gridy = 0;

            addInfo(info, gbc, "Username:", u.username);
            addInfo(info, gbc, "Full Name:", u.fullname);
            addInfo(info, gbc, "Email:", u.email);
            addInfo(info, gbc, "Phone:", u.phone);
            addInfo(info, gbc, "Address:", u.address);
            addInfo(info, gbc, "Gender:", u.gender);
            addInfo(info, gbc, "Age:", u.age);
            addInfo(info, gbc, "Birthdate:", u.birthdate);
            addInfo(info, gbc, "Role:", u.role);

            JScrollPane infoScroll = new JScrollPane(info);
            infoScroll.setBorder(null);
            infoScroll.getViewport().setBackground(Color.WHITE);
            content.add(infoScroll, BorderLayout.CENTER);

            add(content, BorderLayout.CENTER);

            // Close button
            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            btnPanel.setBackground(Style.BG_MAIN);
            btnPanel.setBorder(new EmptyBorder(15, 0, 25, 0));
            ModernButton close = new ModernButton("Close", Style.SECONDARY);
            close.setPreferredSize(new Dimension(140, 45));
            close.addActionListener(e -> dispose());
            btnPanel.add(close);
            add(btnPanel, BorderLayout.SOUTH);

            setLocationRelativeTo(owner);
        }

        void addInfo(JPanel p, GridBagConstraints gbc, String label, String value) {
            gbc.gridx = 0;
            JLabel lb = new JLabel(label);
            lb.setFont(Style.BODY_BOLD);
            lb.setForeground(Style.TEXT_PRIMARY);
            p.add(lb, gbc);
            
            gbc.gridx = 1;
            JLabel val = new JLabel(value == null || value.isEmpty() ? "-" : value);
            val.setFont(Style.BODY_FONT);
            val.setForeground(Style.TEXT_SECONDARY);
            p.add(val, gbc);
            
            gbc.gridy++;
        }
    }

    static class ManageCottagesDialog extends JDialog {
        JTable table;
        DefaultTableModel model;
        JTextField idF, nameF, imgF;
        JComboBox<String> typeC;

        public ManageCottagesDialog(JFrame owner) {
            super(owner, "Manage Cottages", true);
            setSize(750, 600);
            setLayout(new BorderLayout());
            getContentPane().setBackground(Style.BG_MAIN);
            ((JComponent)getContentPane()).setBorder(new EmptyBorder(25, 25, 25, 25));

            String[] cols = {"ID", "Name", "Type", "Image"};
            model = new DefaultTableModel(cols, 0);
            table = new JTable(model);
            Style.styleTable(table);
            refresh();
            
            JScrollPane sp = new JScrollPane(table);
            sp.setBorder(BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2));
            add(sp, BorderLayout.CENTER);

            JPanel form = new JPanel(new GridBagLayout());
            form.setBackground(Color.WHITE);
            form.setBorder(new EmptyBorder(25, 25, 25, 25));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.gridx = 0; gbc.gridy = 0;

            JLabel idL = new JLabel("ID:"); 
            idL.setFont(Style.BODY_BOLD);
            idL.setForeground(Style.TEXT_PRIMARY);
            form.add(idL, gbc);
            
            gbc.gridx = 1;
            idF = new JTextField(10);
            Style.styleTextField(idF);
            idF.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2),
                new EmptyBorder(10, 12, 10, 12)
            ));
            form.add(idF, gbc);
            
            gbc.gridx = 2; 
            JLabel nL = new JLabel("Name:"); 
            nL.setFont(Style.BODY_BOLD);
            nL.setForeground(Style.TEXT_PRIMARY);
            form.add(nL, gbc);
            
            gbc.gridx = 3;
            nameF = new JTextField(10);
            Style.styleTextField(nameF);
            nameF.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2),
                new EmptyBorder(10, 12, 10, 12)
            ));
            form.add(nameF, gbc);
            
            gbc.gridx = 0; gbc.gridy++;
            JLabel tL = new JLabel("Type:"); 
            tL.setFont(Style.BODY_BOLD);
            tL.setForeground(Style.TEXT_PRIMARY);
            form.add(tL, gbc);
            
            gbc.gridx = 1;
            typeC = new JComboBox<>(new String[]{"Small", "Large"});
            Style.styleComboBox(typeC);
            typeC.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2),
                new EmptyBorder(8, 12, 8, 12)
            ));
            form.add(typeC, gbc);
            
            gbc.gridx = 2; gbc.gridy++;
            JLabel iL = new JLabel("Image:"); 
            iL.setFont(Style.BODY_BOLD);
            iL.setForeground(Style.TEXT_PRIMARY);
            form.add(iL, gbc);
            
            gbc.gridx = 3;
            imgF = new JTextField("1smallcottage.jpg", 10);
            Style.styleTextField(imgF);
            imgF.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2),
                new EmptyBorder(10, 12, 10, 12)
            ));
            form.add(imgF, gbc);

            JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
            btns.setBackground(Color.WHITE);
            btns.setBorder(new EmptyBorder(20, 0, 0, 0));
            
            ModernButton addB = new ModernButton("Add Cottage", Style.SUCCESS);
            addB.setPreferredSize(new Dimension(160, 45));
            addB.addActionListener(e -> addCottage());

            ModernButton delB = new ModernButton("Delete Selected", Style.DANGER);
            delB.setPreferredSize(new Dimension(180, 45));
            delB.addActionListener(e -> delCottage());

            btns.add(addB);
            btns.add(delB);

            JPanel south = new JPanel(new BorderLayout());
            south.add(form, BorderLayout.CENTER);
            south.add(btns, BorderLayout.SOUTH);
            add(south, BorderLayout.SOUTH);

            setLocationRelativeTo(owner);
        }

        void refresh() {
            model.setRowCount(0);
            List<Cottage> cottages = DBHelper.getCottages();
            for (Cottage c : cottages)
                model.addRow(new Object[]{c.id, c.name, c.type, c.imagePath});
        }

        void addCottage() {
            if (idF.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter Cottage ID", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            DBHelper.addCottage(new Cottage(idF.getText(), nameF.getText(), (String)typeC.getSelectedItem(), imgF.getText()));
            refresh();
            idF.setText("");
            nameF.setText("");
            imgF.setText("1smallcottage.jpg");
        }

        void delCottage() {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a cottage to delete", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String id = (String) model.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(
                this, 
                "Are you sure you want to delete cottage: " + id + "?", 
                "Confirm Delete", 
                JOptionPane.YES_NO_OPTION
            );
            
            if (confirm == JOptionPane.YES_OPTION) {
                DBHelper.deleteCottage(id);
                refresh();
            }
        }
    }

    // User Dashboard with high contrast
    static class UserDashboard extends BaseFrame {
        User user;
        CardLayout cardLayout;
        JPanel centerPanel;
        JLabel welcomeLabel;

        public UserDashboard(User u) {
            super("Cottage Booking - " + u.username);
            this.user = u;
            setSize(1300, 800);
            setLayout(new BorderLayout());

            // Sidebar with dark background
            JPanel sidebar = new JPanel();
            sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
            sidebar.setBackground(new Color(50, 60, 90)); // Dark blue-gray
            sidebar.setPreferredSize(new Dimension(280, getHeight()));
            sidebar.setBorder(new EmptyBorder(30, 20, 30, 20));

            // Sidebar Title - White text
            JLabel title = new JLabel("Cottage Booking");
            title.setFont(new Font("Segoe UI", Font.BOLD, 28));
            title.setForeground(Color.WHITE);
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            sidebar.add(title);
            
            JLabel subtitle = new JLabel("Vacation Paradise");
            subtitle.setFont(Style.BODY_FONT);
            subtitle.setForeground(new Color(200, 210, 230));
            subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
            sidebar.add(subtitle);
            
            sidebar.add(Box.createVerticalStrut(40));
            
            // Welcome label - White text
            welcomeLabel = new JLabel("Welcome, " + u.username);
            welcomeLabel.setFont(Style.BODY_BOLD);
            welcomeLabel.setForeground(Color.WHITE);
            welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            sidebar.add(welcomeLabel);
            
            if (u.fullname != null && !u.fullname.isEmpty()) {
                JLabel nameLabel = new JLabel(u.fullname);
                nameLabel.setFont(Style.SMALL_FONT);
                nameLabel.setForeground(new Color(200, 210, 230));
                nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                sidebar.add(nameLabel);
            }
            
            sidebar.add(Box.createVerticalStrut(50));

            // Navigation Buttons - White text
            addSideBtn(sidebar, "🏠 Browse Cottages", e -> cardLayout.show(centerPanel, "COTTAGE"));
            addSideBtn(sidebar, "🗺️ Location Map", e -> cardLayout.show(centerPanel, "MAP"));
            addSideBtn(sidebar, "📅 My Bookings", e -> refreshBookings());
            addSideBtn(sidebar, "👤 My Profile", e -> cardLayout.show(centerPanel, "PROFILE"));
            sidebar.add(Box.createVerticalGlue());
            addSideBtn(sidebar, "🚪 Logout", e -> {
                new LoginFrame().setVisible(true);
                dispose();
            });

            add(sidebar, BorderLayout.WEST);

            // Main Content Area
            cardLayout = new CardLayout();
            centerPanel = new JPanel(cardLayout);
            centerPanel.setBackground(Style.BG_MAIN);

            // Cottages View
            JPanel cottageGrid = new JPanel(new GridLayout(0, 3, 30, 30));
            cottageGrid.setBackground(Style.BG_MAIN);
            cottageGrid.setBorder(new EmptyBorder(30, 30, 30, 30));
            
            List<Cottage> cottages = DBHelper.getCottages();
            for (Cottage c : cottages)
                cottageGrid.add(createCottageCard(c));
            
            // Fill empty spaces
            while(cottageGrid.getComponentCount() < 6) {
                cottageGrid.add(new JPanel(){{setOpaque(false);}});
            }

            JScrollPane sp = new JScrollPane(cottageGrid);
            sp.setBorder(null);
            sp.getVerticalScrollBar().setUnitIncrement(20);
            centerPanel.add(sp, "COTTAGE");

            // Map View
            centerPanel.add(new BeachCanvas(), "MAP");

            // Bookings View
            centerPanel.add(new MyBookingsPanel(), "BOOKINGS");

            // Profile View
            centerPanel.add(new ProfilePanel(), "PROFILE");

            add(centerPanel, BorderLayout.CENTER);
            center();
        }
        
        private void addSideBtn(JPanel p, String text, ActionListener action) {
            JButton btn = new JButton(text) {
                @Override
                protected void paintComponent(Graphics g) {
                    if (getModel().isRollover() || getModel().isSelected()) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(new Color(255, 255, 255, 40));
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                        g2.dispose();
                    }
                    super.paintComponent(g);
                }
            };
            
            btn.setFont(Style.BTN_FONT);
            btn.setForeground(Color.WHITE);
            btn.setBackground(new Color(0, 0, 0, 0));
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setContentAreaFilled(false);
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.setMaximumSize(new Dimension(240, 50));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setBorder(new EmptyBorder(12, 25, 12, 25));
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.addActionListener(action);
            
            // Hover effect
            btn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { 
                    btn.setForeground(new Color(240, 240, 240));
                }
                public void mouseExited(MouseEvent e) { 
                    btn.setForeground(Color.WHITE); 
                }
            });

            p.add(btn);
            p.add(Box.createVerticalStrut(8));
        }

        JPanel createCottageCard(Cottage c) {
            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 210, 220), 2),
                new EmptyBorder(20, 20, 20, 20)
            ));
            
            // Add subtle shadow
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 0, 0, 30), 1),
                card.getBorder()
            ));

            // Image
            JLabel img = new JLabel();
            img.setAlignmentX(Component.CENTER_ALIGNMENT);
            img.setPreferredSize(new Dimension(280, 180));
            img.setMaximumSize(new Dimension(280, 180));
            img.setHorizontalAlignment(SwingConstants.CENTER);
            img.setBackground(new Color(245, 245, 245));
            img.setOpaque(true);
            img.setBorder(BorderFactory.createLineBorder(Style.BORDER_SECONDARY, 1));
            
            try {
                ImageIcon ii = new ImageIcon("images/" + (c.imagePath != null ? c.imagePath : "1smallcottage.jpg"));
                Image i = ii.getImage().getScaledInstance(280, 180, Image.SCALE_SMOOTH); 
                img.setIcon(new ImageIcon(i));
            } catch (Exception e) {
                img.setText("No Image Available");
                img.setFont(Style.BODY_FONT);
                img.setForeground(Style.TEXT_LIGHT);
            }
            
            card.add(img);
            card.add(Box.createVerticalStrut(20));

            // Info - All dark text
            JLabel nameL = new JLabel(c.name);
            nameL.setFont(new Font("Segoe UI", Font.BOLD, 20));
            nameL.setForeground(Style.TEXT_PRIMARY);
            nameL.setAlignmentX(Component.CENTER_ALIGNMENT);
            card.add(nameL);
            
            card.add(Box.createVerticalStrut(8));

            JLabel typeL = new JLabel(c.type + " Cottage");
            typeL.setFont(Style.BODY_FONT);
            typeL.setForeground(Style.TEXT_SECONDARY);
            typeL.setAlignmentX(Component.CENTER_ALIGNMENT);
            card.add(typeL);

            card.add(Box.createVerticalStrut(15));

            JPanel pricePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
            pricePanel.setBackground(Color.WHITE);
            
            JLabel dayPrice = new JLabel("Day: P" + c.getDayPrice());
            dayPrice.setFont(Style.BODY_BOLD);
            dayPrice.setForeground(Style.SUCCESS);
            pricePanel.add(dayPrice);
            
            JLabel separator = new JLabel("•");
            separator.setFont(Style.BODY_FONT);
            separator.setForeground(Style.TEXT_LIGHT);
            pricePanel.add(separator);
            
            JLabel nightPrice = new JLabel("Night: P" + c.getNightPrice());
            nightPrice.setFont(Style.BODY_BOLD);
            nightPrice.setForeground(Style.PRIMARY);
            pricePanel.add(nightPrice);
            
            card.add(pricePanel);
            
            card.add(Box.createVerticalStrut(20));

            ModernButton book = new ModernButton("📅 Book Now", Style.SUCCESS);
            book.setAlignmentX(Component.CENTER_ALIGNMENT);
            book.setMaximumSize(new Dimension(280, 50));
            book.addActionListener(e -> new BookingDialog(this, user, c).setVisible(true));
            card.add(book);

            return card;
        }

        void refreshBookings() {
            centerPanel.add(new MyBookingsPanel(), "BOOKINGS");
            cardLayout.show(centerPanel, "BOOKINGS");
        }

        class MyBookingsPanel extends JPanel {
            DefaultTableModel model;
            JTable table;

            public MyBookingsPanel() {
                setLayout(new BorderLayout());
                setBackground(Style.BG_MAIN);
                setBorder(new EmptyBorder(30, 30, 30, 30));
                
                // Header
                JPanel header = new JPanel(new BorderLayout());
                header.setBackground(Style.BG_MAIN);
                header.setBorder(new EmptyBorder(0, 0, 25, 0));
                
                JLabel title = new JLabel("My Bookings");
                title.setFont(Style.TITLE_FONT);
                title.setForeground(Style.PRIMARY);
                header.add(title, BorderLayout.WEST);
                
                add(header, BorderLayout.NORTH);
                
                // Table with status column
                String[] cols = {"Booking ID", "Cottage", "Date", "Time Slot", "Amount", "Payment Method", "Status", "Payment Ref"};
                model = new DefaultTableModel(cols, 0) {
                    public boolean isCellEditable(int row, int column) { return false; }
                };
                table = new JTable(model);
                Style.styleTable(table);
                
                // Add status renderer for color coding
                table.getColumnModel().getColumn(6).setCellRenderer(new StatusCellRenderer());
                
                refreshBookings();
                
                JScrollPane sp = new JScrollPane(table);
                sp.setBorder(BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2));
                sp.getVerticalScrollBar().setUnitIncrement(20);
                add(sp, BorderLayout.CENTER);

                // Buttons panel
                JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
                btns.setBackground(Style.BG_MAIN);
                btns.setBorder(new EmptyBorder(20, 0, 0, 0));
                
                ModernButton refreshBtn = new ModernButton("🔄 Refresh", Style.PRIMARY);
                refreshBtn.setPreferredSize(new Dimension(140, 45));
                refreshBtn.addActionListener(e -> refreshBookings());
                btns.add(refreshBtn);

                ModernButton cancelBtn = new ModernButton("❌ Cancel Booking", Style.DANGER);
                cancelBtn.setPreferredSize(new Dimension(180, 45));
                cancelBtn.addActionListener(e -> cancelBooking());
                btns.add(cancelBtn);
                
                ModernButton viewDetailsBtn = new ModernButton("👁️ View Details", Style.INFO);
                viewDetailsBtn.setPreferredSize(new Dimension(160, 45));
                viewDetailsBtn.addActionListener(e -> viewBookingDetails());
                btns.add(viewDetailsBtn);
                
                add(btns, BorderLayout.SOUTH);
            }
            
            void refreshBookings() {
                model.setRowCount(0);
                Object[][] bookingData = DBHelper.getBookingDetailsForUser(user.username);
                for (Object[] row : bookingData) {
                    model.addRow(row);
                }
            }
            
            private void cancelBooking() {
                int row = table.getSelectedRow();
                if (row != -1) {
                    String bookingId = (String) model.getValueAt(row, 0);
                    String status = (String) model.getValueAt(row, 6);
                    
                    if (status.equals("APPROVED")) {
                        JOptionPane.showMessageDialog(UserDashboard.this, 
                            "Cannot cancel an approved booking. Please contact admin.",
                            "Cancellation Not Allowed",
                            JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    
                    int confirm = JOptionPane.showConfirmDialog(
                        UserDashboard.this, 
                        "Are you sure you want to cancel this booking?", 
                        "Confirm Cancellation", 
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                    );
                        
                    if (confirm == JOptionPane.YES_OPTION) {
                        // Find full booking ID
                        List<Booking> bookings = DBHelper.getUserBookings(user.username);
                        Booking selectedBooking = null;
                        for (Booking b : bookings) {
                            if (b.id.startsWith(bookingId.toLowerCase())) {
                                selectedBooking = b;
                                break;
                            }
                        }
                        
                        if (selectedBooking != null) {
                            DBHelper.updateBookingStatus(selectedBooking.id, "CANCELLED");
                            refreshBookings();
                            JOptionPane.showMessageDialog(UserDashboard.this, 
                                "Booking cancelled successfully.",
                                "Cancellation Successful",
                                JOptionPane.INFORMATION_MESSAGE);
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(UserDashboard.this, 
                        "Please select a booking to cancel.",
                        "No Selection",
                        JOptionPane.WARNING_MESSAGE);
                }
            }
            
            private void viewBookingDetails() {
                int row = table.getSelectedRow();
                if (row != -1) {
                    String bookingId = (String) model.getValueAt(row, 0);
                    List<Booking> bookings = DBHelper.getUserBookings(user.username);
                    Booking selectedBooking = null;
                    
                    for (Booking b : bookings) {
                        if (b.id.startsWith(bookingId.toLowerCase())) {
                            selectedBooking = b;
                            break;
                        }
                    }
                    
                    if (selectedBooking != null) {
                        StringBuilder details = new StringBuilder();
                        details.append("=== BOOKING DETAILS ===\n\n");
                        details.append("Booking ID: ").append(selectedBooking.id.substring(0, 8).toUpperCase()).append("\n");
                        details.append("Cottage: ").append(model.getValueAt(row, 1)).append("\n");
                        details.append("Date: ").append(selectedBooking.date).append("\n");
                        details.append("Time Slot: ").append(selectedBooking.timeSlot).append("\n");
                        details.append("Amount: P").append(selectedBooking.amount).append("\n");
                        details.append("Payment Method: ").append(selectedBooking.paymentMethod != null ? selectedBooking.paymentMethod : "N/A").append("\n");
                        details.append("Payment Reference: ").append(selectedBooking.paymentReference != null ? selectedBooking.paymentReference : "N/A").append("\n");
                        details.append("Status: ").append(selectedBooking.status).append("\n\n");
                        
                        // Add status information
                        if (selectedBooking.status.equals("PENDING")) {
                            details.append("⚠️  Your booking is pending approval from admin.\n");
                            details.append("Please wait for admin to verify your payment.\n");
                        } else if (selectedBooking.status.equals("APPROVED")) {
                            details.append("✅  Your booking has been approved!\n");
                            details.append("You can now use the cottage on the scheduled date.\n");
                        } else if (selectedBooking.status.equals("CANCELLED")) {
                            details.append("❌  This booking has been cancelled.\n");
                        }
                        
                        JTextArea textArea = new JTextArea(details.toString());
                        textArea.setEditable(false);
                        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
                        textArea.setBorder(new EmptyBorder(10, 10, 10, 10));
                        
                        JScrollPane scrollPane = new JScrollPane(textArea);
                        scrollPane.setPreferredSize(new Dimension(400, 300));
                        
                        JOptionPane.showMessageDialog(UserDashboard.this, scrollPane, 
                            "Booking Details", JOptionPane.INFORMATION_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(UserDashboard.this, 
                        "Please select a booking to view details.",
                        "No Selection",
                        JOptionPane.WARNING_MESSAGE);
                }
            }
        }

        class ProfilePanel extends JPanel {
            JTextField nameF, emailF, phoneF, addressF, ageF, genderF;
            JLabel profileImg;
            String currentImgPath;

            public ProfilePanel() {
                setLayout(new BorderLayout());
                setBackground(Style.BG_MAIN);
                setBorder(new EmptyBorder(30, 30, 30, 30));

                // Left: Image panel
                JPanel left = new JPanel(new GridBagLayout());
                left.setBackground(Style.BG_MAIN);
                left.setPreferredSize(new Dimension(350, 0));
                
                GridBagConstraints gbcLeft = new GridBagConstraints();
                gbcLeft.gridx = 0; gbcLeft.gridy = 0;
                gbcLeft.insets = new Insets(20, 0, 20, 0);
                gbcLeft.anchor = GridBagConstraints.CENTER;

                currentImgPath = user.profileImage;
                profileImg = new JLabel();
                profileImg.setPreferredSize(new Dimension(240, 240));
                profileImg.setHorizontalAlignment(SwingConstants.CENTER);
                profileImg.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Style.PRIMARY, 3),
                    BorderFactory.createLineBorder(Color.WHITE, 3)
                ));
                profileImg.setOpaque(true);
                profileImg.setBackground(Color.WHITE);
                refreshImage();

                left.add(profileImg, gbcLeft);

                ModernButton changeImg = new ModernButton("📷 Change Picture", Style.SECONDARY);
                changeImg.setPreferredSize(new Dimension(200, 45));
                changeImg.addActionListener(e -> {
                    FileDialog fd = new FileDialog(UserDashboard.this, "Select Profile Picture", FileDialog.LOAD);
                    fd.setVisible(true);
                    if (fd.getFile() != null) {
                        String file = fd.getDirectory() + fd.getFile();
                        currentImgPath = file;
                        user.profileImage = file;
                        DBHelper.updateUser(user);
                        refreshImage();
                        JOptionPane.showMessageDialog(UserDashboard.this, "Profile picture updated!");
                    }
                });
                
                gbcLeft.gridy++;
                gbcLeft.insets = new Insets(25, 0, 0, 0);
                left.add(changeImg, gbcLeft);
                
                // Add user info
                gbcLeft.gridy++;
                gbcLeft.insets = new Insets(40, 0, 0, 0);
                JLabel infoLabel = new JLabel("Account Information");
                infoLabel.setFont(Style.HEADER_FONT);
                infoLabel.setForeground(Style.PRIMARY);
                left.add(infoLabel, gbcLeft);
                
                gbcLeft.gridy++;
                gbcLeft.insets = new Insets(15, 0, 0, 0);
                JLabel usernameLabel = new JLabel("Username: " + user.username);
                usernameLabel.setFont(Style.BODY_FONT);
                usernameLabel.setForeground(Style.TEXT_SECONDARY);
                left.add(usernameLabel, gbcLeft);
                
                gbcLeft.gridy++;
                JLabel roleLabel = new JLabel("Role: " + user.role);
                roleLabel.setFont(Style.BODY_FONT);
                roleLabel.setForeground(Style.TEXT_SECONDARY);
                left.add(roleLabel, gbcLeft);

                add(left, BorderLayout.WEST);

                // Center: Info Form
                JPanel form = new JPanel(new GridBagLayout());
                form.setBackground(Color.WHITE);
                form.setBorder(new EmptyBorder(35, 45, 35, 45));
                GridBagConstraints gbc = new GridBagConstraints();
                gbc.insets = new Insets(15, 15, 15, 15);
                gbc.anchor = GridBagConstraints.WEST;
                gbc.fill = GridBagConstraints.HORIZONTAL;
                gbc.gridx = 0; gbc.gridy = 0;
                gbc.weightx = 0.4;

                // Title
                JLabel formTitle = new JLabel("Edit Profile Information");
                formTitle.setFont(Style.HEADER_FONT);
                formTitle.setForeground(Style.PRIMARY);
                gbc.gridwidth = 2;
                form.add(formTitle, gbc);
                
                gbc.gridy++;
                form.add(new JSeparator(), gbc);
                gbc.gridy++;
                gbc.gridwidth = 1;

                // All form fields with dark text
                nameF = addLabelField(form, gbc, "Full Name:", user.fullname);
                emailF = addLabelField(form, gbc, "Email:", user.email);
                phoneF = addLabelField(form, gbc, "Phone:", user.phone);
                addressF = addLabelField(form, gbc, "Address:", user.address);
                ageF = addLabelField(form, gbc, "Age:", user.age);
                genderF = addLabelField(form, gbc, "Gender:", user.gender);

                add(new JScrollPane(form), BorderLayout.CENTER);

                // Bottom: Actions
                JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
                actions.setBackground(Style.BG_MAIN);
                actions.setBorder(new EmptyBorder(25, 0, 0, 0));
                
                ModernButton save = new ModernButton("💾 Save Changes", Style.SUCCESS);
                save.setPreferredSize(new Dimension(180, 50));
                save.addActionListener(e -> {
                    user.fullname = nameF.getText().trim();
                    user.email = emailF.getText().trim();
                    user.phone = phoneF.getText().trim();
                    user.address = addressF.getText().trim();
                    user.age = ageF.getText().trim();
                    user.gender = genderF.getText().trim();
                    DBHelper.updateUser(user);
                    JOptionPane.showMessageDialog(UserDashboard.this, "Profile updated successfully!");
                });

                ModernButton pass = new ModernButton("🔒 Change Password", Style.PRIMARY);
                pass.setPreferredSize(new Dimension(200, 50));
                pass.addActionListener(e -> new ChangePasswordDialog(UserDashboard.this, user).setVisible(true));

                actions.add(save);
                actions.add(pass);

                add(actions, BorderLayout.SOUTH);
            }
            
            void refreshImage() {
                if (currentImgPath != null) {
                    try {
                        ImageIcon ii = new ImageIcon(currentImgPath);
                        Image i = ii.getImage().getScaledInstance(220, 220, Image.SCALE_SMOOTH);
                        profileImg.setIcon(new ImageIcon(i));
                        profileImg.setText("");
                    } catch (Exception e) { 
                        profileImg.setText("No Image");
                        profileImg.setFont(Style.BODY_FONT);
                        profileImg.setForeground(Style.TEXT_LIGHT);
                    }
                } else {
                    profileImg.setIcon(null);
                    profileImg.setText("No Image");
                    profileImg.setFont(Style.BODY_FONT);
                    profileImg.setForeground(Style.TEXT_LIGHT);
                }
            }

            JTextField addLabelField(JPanel p, GridBagConstraints gbc, String label, String val) {
                gbc.gridx = 0;
                JLabel l = new JLabel(label);
                l.setFont(Style.BODY_BOLD);
                l.setForeground(Style.TEXT_PRIMARY);
                p.add(l, gbc);
                gbc.gridx = 1;
                JTextField f = new JTextField(val != null ? val : "", 30);
                Style.styleTextField(f);
                f.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2),
                    new EmptyBorder(12, 14, 12, 14)
                ));
                p.add(f, gbc);
                gbc.gridy++;
                return f;
            }
        }
    }

    static class ChangePasswordDialog extends JDialog {
        public ChangePasswordDialog(JFrame owner, User u) {
            super(owner, "Change Password", true);
            setSize(450, 350);
            setLayout(new GridBagLayout());
            getContentPane().setBackground(Style.BG_MAIN);
            
            // Content panel
            JPanel content = new JPanel(new GridBagLayout());
            content.setBackground(Color.WHITE);
            content.setBorder(new EmptyBorder(30, 30, 30, 30));
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(15, 10, 15, 10);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.gridx = 0; gbc.gridy = 0;
            gbc.weightx = 1.0;
            
            JLabel title = new JLabel("Change Password");
            title.setFont(Style.HEADER_FONT);
            title.setForeground(Style.PRIMARY);
            title.setHorizontalAlignment(SwingConstants.CENTER);
            gbc.gridwidth = 2;
            content.add(title, gbc);
            
            gbc.gridy++;
            content.add(new JSeparator(), gbc);
            gbc.gridy++;
            gbc.gridwidth = 1;
            
            // Old password
            gbc.gridx = 0;
            JLabel oldLabel = new JLabel("Old Password:");
            oldLabel.setFont(Style.BODY_BOLD);
            oldLabel.setForeground(Style.TEXT_PRIMARY);
            content.add(oldLabel, gbc);
            gbc.gridx = 1;
            JPasswordField oldP = new JPasswordField(15);
            Style.stylePasswordField(oldP);
            oldP.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2),
                new EmptyBorder(12, 14, 12, 14)
            ));
            content.add(oldP, gbc);
            
            // New password
            gbc.gridx = 0; gbc.gridy++;
            JLabel newLabel = new JLabel("New Password:");
            newLabel.setFont(Style.BODY_BOLD);
            newLabel.setForeground(Style.TEXT_PRIMARY);
            content.add(newLabel, gbc);
            gbc.gridx = 1;
            JPasswordField newP = new JPasswordField(15);
            Style.stylePasswordField(newP);
            newP.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2),
                new EmptyBorder(12, 14, 12, 14)
            ));
            content.add(newP, gbc);
            
            // Error label
            gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2;
            JLabel err = new JLabel(" ");
            err.setFont(Style.BODY_FONT);
            err.setForeground(Style.DANGER);
            err.setHorizontalAlignment(SwingConstants.CENTER);
            content.add(err, gbc);
            
            // Change button
            gbc.gridy++;
            gbc.anchor = GridBagConstraints.CENTER;
            ModernButton b = new ModernButton("Change Password", Style.SUCCESS);
            b.setPreferredSize(new Dimension(200, 50));
            b.addActionListener(e -> {
                String oldPass = new String(oldP.getPassword());
                String newPass = new String(newP.getPassword());
                
                if (oldPass.isEmpty() || newPass.isEmpty()) {
                    err.setText("Please fill both fields");
                    return;
                }
                
                if (!u.password.equals(oldPass)) {
                    err.setText("Incorrect old password");
                    return;
                }
                
                if (newPass.length() < 6) {
                    err.setText("New password must be at least 6 characters");
                    return;
                }
                
                DBHelper.updatePassword(u.username, newPass);
                u.password = newPass;
                dispose();
                JOptionPane.showMessageDialog(owner, "Password changed successfully!");
            });
            content.add(b, gbc);

            add(content);
            setLocationRelativeTo(owner);
        }
    }

    static class BeachCanvas extends JPanel {
        Image i;
        public BeachCanvas() {
            setBackground(Style.BG_MAIN);
            try {
                i = Toolkit.getDefaultToolkit().getImage("images/location of the beach.png");
            } catch(Exception e) {
                // Fallback to drawn map
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            
            if(i != null) {
                // Draw image centered
                int imgWidth = i.getWidth(this);
                int imgHeight = i.getHeight(this);
                int x = (getWidth() - imgWidth) / 2;
                int y = (getHeight() - imgHeight) / 2;
                g.drawImage(i, x, y, this);
            } else {
                // Draw a simple map with high contrast
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Ocean background
                g2d.setColor(new Color(0, 80, 150));
                g2d.fillRect(0, 0, getWidth(), getHeight() - 200);
                
                // Beach
                g2d.setColor(new Color(210, 180, 140));
                g2d.fillRect(0, getHeight() - 200, getWidth(), 200);
                
                // Title
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 32));
                String title = "Beach Resort Location";
                int titleWidth = g2d.getFontMetrics().stringWidth(title);
                g2d.drawString(title, (getWidth() - titleWidth) / 2, 50);
                
                // Cottages
                g2d.setColor(new Color(120, 80, 40));
                int cottageWidth = 100;
                int cottageHeight = 80;
                int cottageY = getHeight() - 200 - cottageHeight;
                
                for (int i = 1; i <= 6; i++) {
                    int x = i * 150;
                    g2d.fillRect(x, cottageY, cottageWidth, cottageHeight);
                    g2d.setColor(Color.WHITE);
                    g2d.drawString("Cottage " + i, x + 20, cottageY + 45);
                    g2d.setColor(new Color(120, 80, 40));
                }
                
                // Legend
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 18));
                g2d.drawString("Legend:", 50, getHeight() - 150);
                
                g2d.setFont(new Font("Segoe UI", Font.PLAIN, 16));
                g2d.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
                g2d.drawString("🏠 = Cottage", 50, getHeight() - 120);
                g2d.drawString("🏖️ = Beach Area", 50, getHeight() - 90);
                g2d.drawString("🌊 = Ocean", 50, getHeight() - 60);
            }
        }
    }

    static class BookingDialog extends JDialog {
        boolean booked = false;
        JComboBox<String> yC, mC, dC, slotC;
        JLabel priceL, errL, cottageLabel;
        Cottage c;
        User u;

        public BookingDialog(JFrame owner, User u, Cottage c) {
            super(owner, "Book " + c.name, true);
            this.u = u;
            this.c = c;
            setSize(500, 500); // Increased height for better layout
            getContentPane().setBackground(Style.BG_MAIN);
            setLayout(new BorderLayout());
            ((JComponent)getContentPane()).setBorder(new EmptyBorder(30, 30, 30, 30));

            // Header
            JPanel header = new JPanel(new BorderLayout());
            header.setBackground(Style.BG_MAIN);
            header.setBorder(new EmptyBorder(0, 0, 25, 0));
            
            cottageLabel = new JLabel("Booking: " + c.name);
            cottageLabel.setFont(Style.TITLE_FONT);
            cottageLabel.setForeground(Style.PRIMARY);
            header.add(cottageLabel, BorderLayout.WEST);
            
            JLabel typeLabel = new JLabel("(" + c.type + " Cottage)");
            typeLabel.setFont(Style.BODY_BOLD);
            typeLabel.setForeground(Style.TEXT_SECONDARY);
            header.add(typeLabel, BorderLayout.EAST);
            
            add(header, BorderLayout.NORTH);

            // Main form
            JPanel form = new JPanel(new GridBagLayout());
            form.setBackground(Color.WHITE);
            form.setBorder(new EmptyBorder(25, 25, 25, 25));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(15, 12, 15, 12);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.gridx = 0; gbc.gridy = 0;

            // Date selection
            JLabel dateLabel = new JLabel("Select Date:");
            dateLabel.setFont(Style.BODY_BOLD);
            dateLabel.setForeground(Style.TEXT_PRIMARY);
            form.add(dateLabel, gbc);
            
            gbc.gridy++;
            JPanel dateP = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            dateP.setBackground(Color.WHITE);
            yC = new JComboBox<>();
            int yr = LocalDate.now().getYear();
            for (int i = yr; i < yr + 2; i++) yC.addItem("" + i);
            Style.styleComboBox(yC);
            yC.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2),
                new EmptyBorder(8, 12, 8, 12)
            ));
            
            mC = new JComboBox<>();
            for (int i = 1; i <= 12; i++) mC.addItem(String.format("%02d", i));
            Style.styleComboBox(mC);
            mC.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2),
                new EmptyBorder(8, 12, 8, 12)
            ));
            
            dC = new JComboBox<>();
            for (int i = 1; i <= 31; i++) dC.addItem(String.format("%02d", i));
            Style.styleComboBox(dC);
            dC.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2),
                new EmptyBorder(8, 12, 8, 12)
            ));
            
            dateP.add(yC);
            dateP.add(new JLabel("-"));
            dateP.add(mC);
            dateP.add(new JLabel("-"));
            dateP.add(dC);
            form.add(dateP, gbc);

            // Time slot selection
            gbc.gridy++;
            JLabel slotLabel = new JLabel("Time Slot:");
            slotLabel.setFont(Style.BODY_BOLD);
            slotLabel.setForeground(Style.TEXT_PRIMARY);
            form.add(slotLabel, gbc);
            
            gbc.gridy++;
            JPanel slotP = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            slotP.setBackground(Color.WHITE);
            slotC = new JComboBox<>(new String[]{"Day (8AM - 6PM)", "Night (7PM - 7AM)"});
            Style.styleComboBox(slotC);
            slotC.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.BORDER_PRIMARY, 2),
                new EmptyBorder(10, 14, 10, 14)
            ));
            slotC.addActionListener(e -> updatePrice());
            slotP.add(slotC);
            form.add(slotP, gbc);

            // Price display
            gbc.gridy++;
            gbc.insets = new Insets(30, 12, 15, 12);
            JPanel pricePanel = new JPanel(new BorderLayout());
            pricePanel.setBackground(Color.WHITE);
            pricePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Style.PRIMARY, 2),
                "Booking Summary"
            ));
            
            JPanel priceContent = new JPanel(new GridLayout(3, 1, 8, 8));
            priceContent.setBackground(Color.WHITE);
            priceContent.setBorder(new EmptyBorder(15, 15, 15, 15));
            
            priceL = new JLabel("Price: P" + c.getDayPrice());
            priceL.setFont(new Font("Segoe UI", Font.BOLD, 24));
            priceL.setForeground(Style.SUCCESS);
            priceL.setHorizontalAlignment(SwingConstants.CENTER);
            priceContent.add(priceL);
            
            JLabel cottageInfo = new JLabel("Cottage: " + c.name + " (" + c.type + ")");
            cottageInfo.setFont(Style.BODY_FONT);
            cottageInfo.setHorizontalAlignment(SwingConstants.CENTER);
            cottageInfo.setForeground(Style.TEXT_PRIMARY);
            priceContent.add(cottageInfo);
            
            JLabel userInfo = new JLabel("User: " + u.username);
            userInfo.setFont(Style.SMALL_FONT);
            userInfo.setHorizontalAlignment(SwingConstants.CENTER);
            userInfo.setForeground(Style.TEXT_SECONDARY);
            priceContent.add(userInfo);
            
            pricePanel.add(priceContent, BorderLayout.CENTER);
            form.add(pricePanel, gbc);

            // Error label
            gbc.gridy++;
            gbc.insets = new Insets(15, 12, 12, 12);
            errL = new JLabel(" ", SwingConstants.CENTER);
            errL.setFont(Style.BODY_FONT);
            errL.setForeground(Style.DANGER);
            form.add(errL, gbc);

            add(form, BorderLayout.CENTER);

            // Buttons
            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 0));
            btnPanel.setBackground(Style.BG_MAIN);
            btnPanel.setBorder(new EmptyBorder(20, 0, 0, 0));
            
            ModernButton confirm = new ModernButton("💳 Proceed to Payment", Style.SUCCESS);
            confirm.setPreferredSize(new Dimension(220, 50));
            confirm.addActionListener(e -> proceedToPayment());
            btnPanel.add(confirm);
            
            ModernButton cancel = new ModernButton("❌ Cancel", Style.DANGER);
            cancel.setPreferredSize(new Dimension(140, 50));
            cancel.addActionListener(e -> dispose());
            btnPanel.add(cancel);
            
            add(btnPanel, BorderLayout.SOUTH);

            setLocationRelativeTo(owner);
        }

        void updatePrice() {
            int price = slotC.getSelectedIndex() == 0 ? c.getDayPrice() : c.getNightPrice();
            priceL.setText("Price: P" + price);
        }

        private void proceedToPayment() {
            try {
                String dStr = String.format("%04d-%02d-%02d",
                        Integer.parseInt((String)yC.getSelectedItem()),
                        Integer.parseInt((String)mC.getSelectedItem()),
                        Integer.parseInt((String)dC.getSelectedItem()));
                LocalDate date = LocalDate.parse(dStr);
                if (date.isBefore(LocalDate.now())) {
                    errL.setText("Cannot book for past dates");
                    return;
                }

                String slot = slotC.getSelectedIndex() == 0 ? "Day" : "Night";
                if (DBHelper.isBooked(c.id, dStr, slot)) {
                    errL.setText("Cottage already booked for this date and time!");
                    return;
                }

                int amount = slot.equals("Day") ? c.getDayPrice() : c.getNightPrice();
                
                // Open payment dialog
                PaymentDialog paymentDialog = new PaymentDialog(
                    (JFrame) this.getOwner(), 
                    c, 
                    u, 
                    dStr, 
                    slot, 
                    amount
                );
                paymentDialog.setVisible(true);
                
                if (paymentDialog.isPaymentCompleted()) {
                    booked = true;
                    dispose();
                    // Refresh bookings view after successful booking
                    ((UserDashboard) getOwner()).refreshBookings();
                }
                
            } catch (Exception e) {
                errL.setText("Error: Invalid date format");
            }
        }
    }
}