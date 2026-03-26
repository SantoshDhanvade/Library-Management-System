import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.event.*;

public class Library {
    public static void main(String[] args) {
        try { 
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); 
        } catch (Exception e) {}
        new Project().createScreen();
    }
}

class Project {
    private JFrame f;
    private CardLayout card;
    private JPanel mainPanel, p1, p2, p3, p4;
    private JTextField t1, t2, t3, t4, t5, t6, t7, t8, t9;
    
    // UI Scaling and Colors
    private float scale = 1.2f; // 20% Increase
    private Font standardFont = new Font("Segoe UI", Font.PLAIN, Math.round(14 * scale));
    private Font boldFont = new Font("Segoe UI", Font.BOLD, Math.round(14 * scale));
    
    private Color darkTextColor = new Color(44, 62, 80); // Highly visible Dark Slate
    private Color primaryColor = new Color(52, 73, 94);   
    private Color backgroundColor = new Color(245, 245, 245);

    public void createScreen() {
        f = new JFrame("Library Pro - Management System");
        f.setSize(850, 850); 
        f.setLocationRelativeTo(null);
        f.setLayout(new BorderLayout());

        card = new CardLayout();
        mainPanel = new JPanel(card);

        initPanel1(); 
        initPanel2(); 
        initPanel3(); 
        initPanel4(); 

        mainPanel.add(p1, "panel1");
        mainPanel.add(p2, "panel2");
        mainPanel.add(p3, "panel3");
        mainPanel.add(p4, "panel4");

        f.add(createNavHeader(), BorderLayout.NORTH);
        f.add(mainPanel, BorderLayout.CENTER);

        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setVisible(true);
    }

    private JPanel createNavHeader() {
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 20));
        nav.setBackground(backgroundColor);
        nav.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Color.LIGHT_GRAY));

        JButton btnAdd = createStyledNavButton("Add Book");
        JButton btnShow = createStyledNavButton("Inventory");
        JButton btnUpdate = createStyledNavButton("Edit");
        JButton btnDel = createStyledNavButton("Remove");

        btnAdd.addActionListener(e -> card.show(mainPanel, "panel1"));
        btnShow.addActionListener(e -> { refreshTable(""); card.show(mainPanel, "panel2"); });
        btnUpdate.addActionListener(e -> card.show(mainPanel, "panel3"));
        btnDel.addActionListener(e -> card.show(mainPanel, "panel4"));

        nav.add(btnAdd); nav.add(btnShow); nav.add(btnUpdate); nav.add(btnDel);
        return nav;
    }

    private JButton createStyledNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(boldFont);
        btn.setForeground(darkTextColor); // Dark visible text
        btn.setBackground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(primaryColor, 1),
            BorderFactory.createEmptyBorder(8, 20, 8, 20)));
        return btn;
    }

    private void initPanel1() {
        p1 = new JPanel(null);
        p1.setBackground(backgroundColor);
        t1 = addInput(p1, "Book ID:", 120); 
        t2 = addInput(p1, "Title:", 180);
        t3 = addInput(p1, "Price:", 240); 
        t4 = addInput(p1, "Writer:", 300);
        
        JButton save = new JButton("SAVE BOOK");
        save.setBounds(300, 400, 200, 50);
        save.setFont(boldFont);
        save.setBackground(new Color(39, 174, 96));
        save.setForeground(Color.WHITE); // White on Green is visible
        save.addActionListener(e -> { try { saveData(); } catch(Exception ex){ JOptionPane.showMessageDialog(f, ex.getMessage()); } });
        p1.add(save);
    }

    private void initPanel2() {
        p2 = new JPanel(new BorderLayout());
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 15));
        t9 = new JTextField(15);
        t9.setFont(standardFont);
        
        JButton sBtn = new JButton("Search ID");
        sBtn.setFont(boldFont);
        JButton rBtn = new JButton("Refresh All");
        rBtn.setFont(boldFont);
        
        sBtn.addActionListener(e -> refreshTable(t9.getText()));
        rBtn.addActionListener(e -> refreshTable(""));
        
        JLabel sLbl = new JLabel("Quick Search: ");
        sLbl.setFont(boldFont);
        
        searchBar.add(sLbl);
        searchBar.add(t9); searchBar.add(sBtn); searchBar.add(rBtn);
        p2.add(searchBar, BorderLayout.NORTH);
    }

    private void refreshTable(String filterId) {
        p2.removeAll();
        initPanel2(); 
        try {
            JScrollPane scroll = getDatabaseTable(filterId);
            p2.add(scroll, BorderLayout.CENTER);
            
            // CRITICAL: These three lines tell Swing to redraw the UI with the new data
            p2.revalidate();
            p2.repaint();
            f.getContentPane().validate(); 
            
        } catch (Exception e) { 
            JOptionPane.showMessageDialog(f, "Table Load Error: " + e.getMessage());
        }
    }

    public JScrollPane getDatabaseTable(String filter) throws SQLException {
        String[] columns = {"ID", "Title", "Price", "Writer"};
        DefaultTableModel m = new DefaultTableModel(columns, 0);

        try (Connection c = connection(); Statement s = c.createStatement()) {
            String sql = (filter == null || filter.isEmpty()) ? "SELECT * FROM book" : "SELECT * FROM book WHERE bookId=" + filter;
            ResultSet rs = s.executeQuery(sql);

            int rowCount = 0;
            while (rs.next()) {
                m.addRow(new Object[]{
                    rs.getInt("bookId"), 
                    rs.getString("title"), 
                    rs.getFloat("price"), 
                    rs.getString("writer")
                });
                rowCount++;
            }
            
            if (rowCount == 0) {
                System.out.println("Database connected, but 0 rows found in 'book' table.");
            }
        }

        JTable t = new JTable(m);
        t.setRowHeight(Math.round(30 * scale));
        t.setFont(standardFont);
        t.getTableHeader().setFont(boldFont);
        
        // Ensure the table is visible inside the scroll pane
        JScrollPane scrollPane = new JScrollPane(t);
        scrollPane.setPreferredSize(new Dimension(600, 400));
        return scrollPane;
    }

    private void initPanel3() {
        p3 = new JPanel(null);
        p3.setBackground(backgroundColor);
        t5 = addInput(p3, "Existing ID:", 120); 
        t6 = addInput(p3, "New Title:", 180);
        t7 = addInput(p3, "New Price:", 240); 
        t8 = addInput(p3, "New Writer:", 300);
        
        JButton up = new JButton("UPDATE DATA");
        up.setBounds(300, 400, 200, 50);
        up.setFont(boldFont);
        up.setBackground(new Color(41, 128, 185));
        up.setForeground(Color.WHITE);
        up.addActionListener(e -> { try { updateData(); } catch(Exception ex){ JOptionPane.showMessageDialog(f, ex.getMessage()); } });
        p3.add(up);
    }

    private void initPanel4() {
        p4 = new JPanel(null);
        p4.setBackground(backgroundColor);
        JLabel idL = new JLabel("Enter Book ID to Delete:");
        idL.setBounds(150, 150, 250, 30);
        idL.setFont(boldFont);
        
        JTextField delId = new JTextField();
        delId.setBounds(420, 150, 120, 30);
        delId.setFont(standardFont);
        
        JButton delBtn = new JButton("CONFIRM DELETE");
        delBtn.setBounds(280, 280, 250, 50);
        delBtn.setFont(boldFont);
        delBtn.setBackground(new Color(192, 57, 43));
        delBtn.setForeground(Color.WHITE);
        
        delBtn.addActionListener(e -> {
            try (Connection c = connection()) {
                PreparedStatement ps = c.prepareStatement("DELETE FROM book WHERE bookId=?");
                ps.setInt(1, Integer.parseInt(delId.getText()));
                if(ps.executeUpdate() > 0) JOptionPane.showMessageDialog(f, "Book Removed!");
                else JOptionPane.showMessageDialog(f, "ID not found.");
            } catch(Exception ex) { JOptionPane.showMessageDialog(f, ex.getMessage()); }
        });
        p4.add(idL); p4.add(delId); p4.add(delBtn);
    }

    private JTextField addInput(JPanel p, String l, int y) {
        JLabel lbl = new JLabel(l); 
        lbl.setBounds(150, y, 150, 30);
        lbl.setFont(boldFont);
        lbl.setForeground(darkTextColor);
        
        JTextField txt = new JTextField(); 
        txt.setBounds(320, y, 250, 35);
        txt.setFont(standardFont);
        
        p.add(lbl); p.add(txt); return txt;
    }

    public Connection connection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Driver not found! Ensure the Connector JAR is added to Classpath.");
        }
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/Labrary", "Library", "Library@123");
    }

    public void saveData() throws SQLException {
        try(Connection c = connection()) {
            PreparedStatement ps = c.prepareStatement("INSERT INTO book VALUES(?,?,?,?)");
            ps.setInt(1, Integer.parseInt(t1.getText())); 
            ps.setString(2, t2.getText());
            ps.setFloat(3, Float.parseFloat(t3.getText())); 
            ps.setString(4, t4.getText());
            ps.execute(); 
            JOptionPane.showMessageDialog(f, "Book Saved Successfully!");
        }
    }

    public void updateData() throws SQLException {
        try(Connection c = connection()) {
            PreparedStatement ps = c.prepareStatement("UPDATE book SET title=?, price=?, writer=? WHERE bookId=?");
            ps.setString(1, t6.getText()); 
            ps.setFloat(2, Float.parseFloat(t7.getText()));
            ps.setString(3, t8.getText()); 
            ps.setInt(4, Integer.parseInt(t5.getText()));
            ps.execute(); 
            JOptionPane.showMessageDialog(f, "Record Updated!");
        }
    }
}