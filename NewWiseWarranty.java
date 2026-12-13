import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;

public class NewWiseWarranty extends JFrame {

static final String URL =
    "jdbc:mysql://localhost:3306/wise_warranty_test_db";
    static final String USER = "root";
    static final String PASS = "";

    JTable table;
    DefaultTableModel model;
    JTextField searchField;
    JLabel totalLabel, activeLabel, expiredLabel;

    Color navy = new Color(16, 36, 58);
    Color teal = new Color(13, 148, 136);
    Color light = new Color(241, 245, 249);

    // Database connection
    static Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // Constructor
    NewWiseWarranty() {

        setTitle("WiseWarranty - Product Management");
        setSize(1100, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(light);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(navy);
        header.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("WISE WARRANTY");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 26));

        JLabel subtitle = new JLabel(
            "Product & Warranty Management System");
        subtitle.setForeground(new Color(180, 210, 220));

        JPanel heading = new JPanel(new GridLayout(2, 1));
        heading.setOpaque(false);
        heading.add(title);
        heading.add(subtitle);

        header.add(heading, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Main content
        JPanel main = new JPanel(new BorderLayout(10, 15));
        main.setBackground(light);
        main.setBorder(BorderFactory.createEmptyBorder(10, 20, 15, 20));

        // Dashboard cards
        JPanel cards = new JPanel(new GridLayout(1, 3, 12, 0));
        cards.setBackground(light);

        totalLabel = new JLabel("0");
        activeLabel = new JLabel("0");
        expiredLabel = new JLabel("0");

        cards.add(createCard("Total Products", totalLabel, navy));
        cards.add(createCard("Active Warranties", activeLabel, teal));
        cards.add(createCard("Expired Warranties", expiredLabel,
                             new Color(185, 70, 70)));

        // Search section
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(light);

        searchField = new JTextField(22);
        JButton searchButton = createButton("Search", teal);
        JButton allButton = createButton("View All", navy);

        searchPanel.add(new JLabel("Search Product:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(allButton);

        // Product table
        String[] columns = {
            "ID", "Product Name", "Brand", "Price",
            "Purchase Date", "Warranty Months",
            "Expiry Date", "Status"
        };

        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(navy);
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(table);

        // Action buttons
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttons.setBackground(light);

        JButton addButton = createButton("Add Product", teal);
        JButton updateButton = createButton("Update Product", navy);
        JButton deleteButton = createButton("Delete Product",
                                            new Color(185, 70, 70));
        JButton detailsButton = createButton("Warranty Details",
                                             new Color(70, 100, 150));
        JButton activeButton = createButton("Active Warranties", teal);
        JButton expiredButton = createButton("Expired Warranties",
                                             new Color(185, 70, 70));
        JButton billsButton = createButton("Bill Management", new Color(70, 100, 150));
        JButton expiringButton = createButton("Expiring in 30 Days", new Color(190, 120, 35));

        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(detailsButton);
        buttons.add(activeButton);
        buttons.add(expiredButton);
        buttons.add(billsButton);
        buttons.add(expiringButton);

        JPanel center = new JPanel(new BorderLayout(5, 10));
        center.setBackground(light);
        center.add(searchPanel, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);
        center.add(buttons, BorderLayout.SOUTH);

        main.add(cards, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);

        add(main, BorderLayout.CENTER);

        // Button actions
        addButton.addActionListener(e -> addProduct());
        updateButton.addActionListener(e -> updateProduct());
        deleteButton.addActionListener(e -> deleteProduct());
        detailsButton.addActionListener(e -> warrantyDetails());

        searchButton.addActionListener(e -> searchProduct());
        allButton.addActionListener(e -> loadProducts("ALL"));
        activeButton.addActionListener(e -> loadProducts("ACTIVE"));
        expiredButton.addActionListener(e -> loadProducts("EXPIRED"));
        billsButton.addActionListener(e -> openBillManagement());
        expiringButton.addActionListener(e -> showExpiringProducts());

        loadProducts("ALL");
    }

    // Create dashboard card
    JPanel createCard(String heading, JLabel value, Color color) {

        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBackground(color);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JLabel label = new JLabel(heading);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.BOLD, 14));

        value.setForeground(Color.WHITE);
        value.setFont(new Font("Arial", Font.BOLD, 25));

        panel.add(label);
        panel.add(value);

        return panel;
    }

    // Create styled button
    JButton createButton(String name, Color color) {

        JButton button = new JButton(name);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        return button;
    }

    // Product data class
    static class Product {
        String name, brand;
        double price;
        int months;
        LocalDate purchase, expiry;
    }

    // Accept product details through Swing dialog
    Product readProduct(Product oldProduct) {

        JTextField name = new JTextField(
            oldProduct == null ? "" : oldProduct.name);
        JTextField brand = new JTextField(
            oldProduct == null ? "" : oldProduct.brand);
        JTextField price = new JTextField(
            oldProduct == null ? "" : String.valueOf(oldProduct.price));
        JTextField purchase = new JTextField(
            oldProduct == null ? "" : oldProduct.purchase.toString());
        JTextField months = new JTextField(
            oldProduct == null ? "" : String.valueOf(oldProduct.months));

        JPanel panel = new JPanel(new GridLayout(5, 2, 8, 8));

        panel.add(new JLabel("Product Name:"));
        panel.add(name);

        panel.add(new JLabel("Brand:"));
        panel.add(brand);

        panel.add(new JLabel("Price:"));
        panel.add(price);

        panel.add(new JLabel("Purchase Date (YYYY-MM-DD):"));
        panel.add(purchase);

        panel.add(new JLabel("Warranty Months:"));
        panel.add(months);

        int result = JOptionPane.showConfirmDialog(
            this, panel, "Product Information",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        try {
            Product p = new Product();

            p.name = name.getText().trim();
            p.brand = brand.getText().trim();
            p.price = Double.parseDouble(price.getText().trim());
            p.purchase = LocalDate.parse(purchase.getText().trim());
            p.months = Integer.parseInt(months.getText().trim());

            if (p.name.isEmpty() || p.brand.isEmpty()
                || p.price < 0 || p.months <= 0) {
                throw new Exception("Enter valid product details!");
            }

            p.expiry = p.purchase.plusMonths(p.months);
            return p;

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this, "Invalid details! Check your entries.",
                "Input Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    // Set product values in SQL
    void setProduct(PreparedStatement ps, Product p)
            throws SQLException {

        ps.setString(1, p.name);
        ps.setString(2, p.brand);
        ps.setDouble(3, p.price);
        ps.setDate(4, Date.valueOf(p.purchase));
        ps.setInt(5, p.months);
        ps.setDate(6, Date.valueOf(p.expiry));
    }

    // Add product
    void addProduct() {

        Product p = readProduct(null);
        if (p == null) return;

        String sql = "INSERT INTO products " +
            "(product_name, brand, price, purchase_date, " +
            "warranty_months, expiry_date) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            setProduct(ps, p);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                "Product Added Successfully!\nExpiry Date: " + p.expiry);

            loadProducts("ALL");

        } catch (Exception e) {
            showError(e);
        }
    }

    // Load all, active or expired products
    void loadProducts(String type) {

        model.setRowCount(0);

        String sql = "SELECT * FROM products";

        if (type.equals("ACTIVE")) {
            sql += " WHERE expiry_date >= CURDATE()";
        } else if (type.equals("EXPIRED")) {
            sql += " WHERE expiry_date < CURDATE()";
        }

        int total = 0, active = 0, expired = 0;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                LocalDate expiry =
                    rs.getDate("expiry_date").toLocalDate();

                String status;

                if (expiry.isBefore(LocalDate.now())) {
                    status = "Expired";
                    expired++;
                } else {
                    status = "Active";
                    active++;
                }

                model.addRow(new Object[] {
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getString("brand"),
                    rs.getDouble("price"),
                    rs.getDate("purchase_date"),
                    rs.getInt("warranty_months"),
                    expiry,
                    status
                });

                total++;
            }

            if (type.equals("ALL")) {
                totalLabel.setText(String.valueOf(total));
                activeLabel.setText(String.valueOf(active));
                expiredLabel.setText(String.valueOf(expired));
            }

        } catch (Exception e) {
            showError(e);
        }
    }

    // Search by product ID or name
    void searchProduct() {

        String search = searchField.getText().trim();

        if (search.isEmpty()) {
            loadProducts("ALL");
            return;
        }

        model.setRowCount(0);

        String sql = "SELECT * FROM products " +
                     "WHERE product_name LIKE ?";

        if (search.matches("\\d+")) {
            sql = "SELECT * FROM products " +
                  "WHERE product_id = ? OR product_name LIKE ?";
        }

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (search.matches("\\d+")) {
                ps.setInt(1, Integer.parseInt(search));
                ps.setString(2, "%" + search + "%");
            } else {
                ps.setString(1, "%" + search + "%");
            }

            ResultSet rs = ps.executeQuery();
            boolean found = false;

            while (rs.next()) {
                addRow(rs);
                found = true;
            }

            if (!found) {
                JOptionPane.showMessageDialog(this,
                    "Product Not Found!");
            }

        } catch (Exception e) {
            showError(e);
        }
    }

    // Add database record to table
    void addRow(ResultSet rs) throws SQLException {

        LocalDate expiry =
            rs.getDate("expiry_date").toLocalDate();

        String status = expiry.isBefore(LocalDate.now())
            ? "Expired" : "Active";

        model.addRow(new Object[] {
            rs.getInt("product_id"),
            rs.getString("product_name"),
            rs.getString("brand"),
            rs.getDouble("price"),
            rs.getDate("purchase_date"),
            rs.getInt("warranty_months"),
            expiry,
            status
        });
    }

    // Get selected product ID
    int getSelectedId() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a product from the table!");
            return -1;
        }

        return (int) model.getValueAt(row, 0);
    }

    // Update product
    void updateProduct() {

        int id = getSelectedId();
        if (id == -1) return;

        Product old = new Product();

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT * FROM products WHERE product_id=?")) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) return;

            old.name = rs.getString("product_name");
            old.brand = rs.getString("brand");
            old.price = rs.getDouble("price");
            old.purchase = rs.getDate("purchase_date").toLocalDate();
            old.months = rs.getInt("warranty_months");
            old.expiry = rs.getDate("expiry_date").toLocalDate();

        } catch (Exception e) {
            showError(e);
            return;
        }

        Product p = readProduct(old);
        if (p == null) return;

        String sql = "UPDATE products SET product_name=?, brand=?, " +
            "price=?, purchase_date=?, warranty_months=?, expiry_date=? " +
            "WHERE product_id=?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            setProduct(ps, p);
            ps.setInt(7, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                "Product Updated Successfully!");

            loadProducts("ALL");

        } catch (Exception e) {
            showError(e);
        }
    }

    // Delete product
    void deleteProduct() {

        int id = getSelectedId();
        if (id == -1) return;

        int confirm = JOptionPane.showConfirmDialog(
            this, "Are you sure you want to delete this product?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "DELETE FROM products WHERE product_id=?")) {

            ps.setInt(1, id);
            int result = ps.executeUpdate();

            if (result > 0) {
                JOptionPane.showMessageDialog(this,
                    "Product Deleted Successfully!");
            } else {
                JOptionPane.showMessageDialog(this,
                    "Product Not Found!");
            }

            loadProducts("ALL");

        } catch (Exception e) {
            showError(e);
        }
    }

    // Warranty details
    void warrantyDetails() {

        int id = getSelectedId();
        if (id == -1) return;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT * FROM products WHERE product_id=?")) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                LocalDate expiry =
                    rs.getDate("expiry_date").toLocalDate();

                long days = ChronoUnit.DAYS.between(
                    LocalDate.now(), expiry);

                String status = days >= 0 ? "Active" : "Expired";

                String message =
                    "Product: " + rs.getString("product_name") +
                    "\nBrand: " + rs.getString("brand") +
                    "\nPrice: " + rs.getDouble("price") +
                    "\nPurchase Date: " + rs.getDate("purchase_date") +
                    "\nExpiry Date: " + expiry +
                    "\nWarranty Status: " + status;

                if (days >= 0) {
                    message += "\nRemaining Days: " + days;
                } else {
                    message += "\nExpired Days: " + (-days);
                }

                JOptionPane.showMessageDialog(this, message,
                    "Warranty Details", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (Exception e) {
            showError(e);
        }
    }


    // Bill management window: save bill details and an optional file/photo.
    void openBillManagement() {
        JDialog dialog = new JDialog(this, "Bill Management", true);
        dialog.setSize(850, 520);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        String[] columns = {"Bill ID", "Product ID", "Bill Date", "Amount", "File"};
        DefaultTableModel billModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable billTable = new JTable(billModel);
        billTable.setRowHeight(25);
        JScrollPane billScroll = new JScrollPane(billTable);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBillButton = createButton("Add Bill", teal);
        JButton refreshButton = createButton("Refresh", navy);
        JButton viewFileButton = createButton("Open Selected File", new Color(70, 100, 150));
        top.add(addBillButton);
        top.add(refreshButton);
        top.add(viewFileButton);

        Runnable refreshBills = () -> {
            billModel.setRowCount(0);
            String sql = "SELECT bill_id, product_id, bill_date, amount, file_name "
                       + "FROM bills ORDER BY bill_id DESC";
            try (Connection con = getConnection();
                 PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    billModel.addRow(new Object[] {
                        rs.getInt("bill_id"),
                        rs.getObject("product_id"),
                        rs.getDate("bill_date"),
                        rs.getDouble("amount"),
                        rs.getString("file_name")
                    });
                }
            } catch (Exception ex) {
                showError(ex);
            }
        };

        addBillButton.addActionListener(e -> addBill(dialog, refreshBills));
        refreshButton.addActionListener(e -> refreshBills.run());
        viewFileButton.addActionListener(e -> {
            int row = billTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(dialog, "Select a bill first.");
                return;
            }
            int billId = (int) billModel.getValueAt(row, 0);
            openBillFile(billId, dialog);
        });

        dialog.add(top, BorderLayout.NORTH);
        dialog.add(billScroll, BorderLayout.CENTER);
        dialog.setVisible(true);
        refreshBills.run();
    }

    // Add bill details and optionally store a bill image/PDF in MySQL.
    void addBill(Component parent, Runnable refreshBills) {
        JTextField productId = new JTextField();
        JTextField billDate = new JTextField(LocalDate.now().toString());
        JTextField amount = new JTextField();
        JTextField notes = new JTextField();
        JTextField filePath = new JTextField();
        filePath.setEditable(false);

        final File[] selectedFile = new File[1];
        JButton chooseFile = createButton("Choose Bill Photo/File", teal);
        chooseFile.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Select bill image or PDF");
            int result = chooser.showOpenDialog(parent);
            if (result == JFileChooser.APPROVE_OPTION) {
                selectedFile[0] = chooser.getSelectedFile();
                filePath.setText(selectedFile[0].getAbsolutePath());
            }
        });

        JPanel panel = new JPanel(new GridLayout(5, 2, 8, 8));
        panel.add(new JLabel("Product ID (optional):"));
        panel.add(productId);
        panel.add(new JLabel("Bill Date (YYYY-MM-DD):"));
        panel.add(billDate);
        panel.add(new JLabel("Bill Amount:"));
        panel.add(amount);
        panel.add(new JLabel("Notes:"));
        panel.add(notes);
        panel.add(chooseFile);
        panel.add(filePath);

        int result = JOptionPane.showConfirmDialog(parent, panel,
            "Enter Bill Information", JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            LocalDate date = LocalDate.parse(billDate.getText().trim());
            double billAmount = Double.parseDouble(amount.getText().trim());
            if (billAmount < 0) throw new Exception("Bill amount cannot be negative.");

            String sql = "INSERT INTO bills "
                + "(product_id, bill_date, amount, notes, file_name, file_data) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
            try (Connection con = getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                String idText = productId.getText().trim();
                if (idText.isEmpty()) {
                    ps.setNull(1, Types.INTEGER);
                } else {
                    int id = Integer.parseInt(idText);
                    // Ensure the selected product exists.
                    try (PreparedStatement check = con.prepareStatement(
                            "SELECT product_id FROM products WHERE product_id=?")) {
                        check.setInt(1, id);
                        try (ResultSet rs = check.executeQuery()) {
                            if (!rs.next()) throw new Exception("Product ID does not exist.");
                        }
                    }
                    ps.setInt(1, id);
                }

                ps.setDate(2, Date.valueOf(date));
                ps.setDouble(3, billAmount);
                ps.setString(4, notes.getText().trim());

                if (selectedFile[0] == null) {
                    ps.setNull(5, Types.VARCHAR);
                    ps.setNull(6, Types.BLOB);
                } else {
                    ps.setString(5, selectedFile[0].getName());
                    try (FileInputStream input = new FileInputStream(selectedFile[0])) {
                        ps.setBinaryStream(6, input, selectedFile[0].length());
                        ps.executeUpdate();
                    }
                    JOptionPane.showMessageDialog(parent, "Bill saved successfully.");
                    refreshBills.run();
                    return;
                }
                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(parent, "Bill saved successfully.");
            refreshBills.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent,
                "Could not save bill: " + ex.getMessage(),
                "Bill Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Open the file attached to a bill after extracting it from the database.
    void openBillFile(int billId, Component parent) {
        String sql = "SELECT file_name, file_data FROM bills WHERE bill_id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, billId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || rs.getBinaryStream("file_data") == null) {
                    JOptionPane.showMessageDialog(parent, "No file is attached to this bill.");
                    return;
                }

                String fileName = rs.getString("file_name");
                if (fileName == null || fileName.trim().isEmpty()) fileName = "bill_attachment";
                String safeName = new File(fileName).getName();
                String suffix = safeName.lastIndexOf('.') >= 0
                    ? safeName.substring(safeName.lastIndexOf('.')) : ".dat";
                File output = File.createTempFile("wise_warranty_bill_", suffix);
                output.deleteOnExit();

                try (InputStream input = rs.getBinaryStream("file_data");
                     FileOutputStream out = new FileOutputStream(output)) {
                    byte[] buffer = new byte[4096];
                    int count;
                    while ((count = input.read(buffer)) != -1) {
                        out.write(buffer, 0, count);
                    }
                }

                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(output);
                } else {
                    JOptionPane.showMessageDialog(parent,
                        "File saved temporarily at: " + output.getAbsolutePath());
                }
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    // Show products whose warranty expires today or within the next 30 days.
    void showExpiringProducts() {
        JDialog dialog = new JDialog(this, "Products Expiring Within 30 Days", true);
        dialog.setSize(850, 420);
        dialog.setLocationRelativeTo(this);

        String[] columns = {"ID", "Product Name", "Brand", "Expiry Date", "Days Left"};
        DefaultTableModel expiringModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable expiringTable = new JTable(expiringModel);
        expiringTable.setRowHeight(26);

        String sql = "SELECT product_id, product_name, brand, expiry_date "
                   + "FROM products WHERE expiry_date >= CURDATE() "
                   + "AND expiry_date <= DATE_ADD(CURDATE(), INTERVAL 30 DAY) "
                   + "ORDER BY expiry_date";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                LocalDate expiry = rs.getDate("expiry_date").toLocalDate();
                long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), expiry);
                expiringModel.addRow(new Object[] {
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getString("brand"),
                    expiry,
                    daysLeft
                });
            }
        } catch (Exception ex) {
            showError(ex);
            return;
        }

        if (expiringModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                "No products are expiring within the next 30 days.");
        }

        dialog.add(new JScrollPane(expiringTable), BorderLayout.CENTER);
        JButton close = createButton("Close", navy);
        close.addActionListener(e -> dialog.dispose());
        JPanel bottom = new JPanel();
        bottom.add(close);
        dialog.add(bottom, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    // Display error message
    void showError(Exception e) {
        JOptionPane.showMessageDialog(this,
            e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    // Main method
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new NewWiseWarranty().setVisible(true);
        });
    }
}
