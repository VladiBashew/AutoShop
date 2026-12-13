import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Vector;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

public class AutoShop {
    JScrollPane scrollPane;
    JTable table;
    String connectionUrl =
        "jdbc:sqlserver://localhost:1433;"
        + "DatabaseName=autoshop;encrypt=true;"
        + "trustServerCertificate=true;user=sa;password=123456";

    public JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);

        JMenuItem exitItem = new JMenuItem("Exit", KeyEvent.VK_X);
        exitItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);

        JMenu dataMenu = new JMenu("Data");
        dataMenu.setMnemonic(KeyEvent.VK_D);

        JMenuItem createItem = new JMenuItem("Create new", KeyEvent.VK_N);
        createItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                createNew();
            }
        });
        dataMenu.add(createItem);

        JMenuItem deleteItem = new JMenuItem("Delete row", KeyEvent.VK_D);
        deleteItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteRow();
            }
        });
        dataMenu.add(deleteItem);

        JMenuItem refreshItem = new JMenuItem("Refresh table", KeyEvent.VK_R);
        refreshItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshTable();
            }
        });
        dataMenu.add(refreshItem);

        menuBar.add(dataMenu);
        return menuBar;
    }

    public Container createContentPane() {
        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setOpaque(true);

        JLabel headerLabel = new JLabel(
            "Тема: Автокъща | Владимир Башев | Фак. №: 24180247",
            SwingConstants.CENTER
        );
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contentPane.add(headerLabel, BorderLayout.NORTH);

        table = new JTable(selectData());
        table.setPreferredScrollableViewportSize(new Dimension(650, 200));
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);

        scrollPane = new JScrollPane(table);
        contentPane.add(scrollPane, BorderLayout.CENTER);

        return contentPane;
    }

    private TableModel selectData() {
        try (
            Connection conn = DriverManager.getConnection(connectionUrl);
            Statement stmt = conn.createStatement();
        ) {
            String strSelect = "SELECT * FROM cars ORDER BY id";
            ResultSet rset = stmt.executeQuery(strSelect);

            Vector<String> columnNames = new Vector<>();
            columnNames.add("ID");
            columnNames.add("Brand");
            columnNames.add("Model");
            columnNames.add("Year");
            columnNames.add("Price (EUR)");
            columnNames.add("Fuel Type");

            Vector<Vector<String>> data = new Vector<>();

            while (rset.next()) {
                int id = rset.getInt("id");
                String brand = rset.getString("brand");
                String model = rset.getString("model");
                int year = rset.getInt("year");
                double price = rset.getDouble("price");
                String fuelType = rset.getString("fuel_type");

                Vector<String> currentRow = new Vector<>();
                currentRow.add(String.valueOf(id));
                currentRow.add(brand);
                currentRow.add(model);
                currentRow.add(String.valueOf(year));
                currentRow.add(String.valueOf(price));
                currentRow.add(fuelType);

                data.add(currentRow);
            }

            return new DefaultTableModel(data, columnNames);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }
        return new DefaultTableModel();
    }

    private void refreshTable() {
        table.setModel(selectData());
    }

    private void createNew() {
        JFrame frame = new JFrame("Create new car");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel contentPane = new JPanel(new FlowLayout());

        contentPane.add(new JLabel("ID"));
        JTextField tfId = new JTextField(3);
        contentPane.add(tfId);

        contentPane.add(new JLabel("Brand"));
        JTextField tfBrand = new JTextField(12);
        contentPane.add(tfBrand);

        contentPane.add(new JLabel("Model"));
        JTextField tfModel = new JTextField(12);
        contentPane.add(tfModel);

        contentPane.add(new JLabel("Year"));
        JTextField tfYear = new JTextField(5);
        contentPane.add(tfYear);

        contentPane.add(new JLabel("Price (EUR)"));
        JTextField tfPrice = new JTextField(7);
        contentPane.add(tfPrice);

        contentPane.add(new JLabel("Fuel Type"));
        JTextField tfFuel = new JTextField(10);
        contentPane.add(tfFuel);

        Button bInsert = new Button("Вмъкни");
        bInsert.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    if (insertData(
                        Integer.parseInt(tfId.getText().trim()),
                        tfBrand.getText().trim(),
                        tfModel.getText().trim(),
                        Integer.parseInt(tfYear.getText().trim()),
                        Float.parseFloat(tfPrice.getText().trim()),
                        tfFuel.getText().trim()
                    )) {
                        refreshTable();
                        frame.dispose();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(scrollPane, ex.toString());
                }
            }
        });

        contentPane.add(bInsert);
        frame.add(contentPane);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void deleteRow() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(scrollPane, "Моля, изберете ред за изтриване.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(row);
        int id = Integer.parseInt(table.getModel().getValueAt(modelRow, 0).toString());

        try (Connection conn = DriverManager.getConnection(connectionUrl)) {
            String sqlDelete = "DELETE FROM cars WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlDelete)) {
                pstmt.setInt(1, id);
                pstmt.execute();
            }
            refreshTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }
    }

    private boolean insertData(int id, String brand, String model, int year, float price, String fuelType) {
        try (Connection conn = DriverManager.getConnection(connectionUrl)) {
            String sqlInsert = "INSERT INTO cars (id, brand, model, year, price, fuel_type) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlInsert)) {
                pstmt.setInt(1, id);
                pstmt.setString(2, brand);
                pstmt.setString(3, model);
                pstmt.setInt(4, year);
                pstmt.setFloat(5, price);
                pstmt.setString(6, fuelType);
                pstmt.execute();
                return true;
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }
        return false;
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Тема: Автокъща | Владимир Владимиров Башев | Фак. №: 24180247");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        AutoShop autoShop = new AutoShop();
        frame.setJMenuBar(autoShop.createMenuBar());
        frame.setContentPane(autoShop.createContentPane());

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                createAndShowGUI();
            }
        });
    }
}