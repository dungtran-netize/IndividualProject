package DO_AN;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class RestaurantManagementSystem extends JFrame {
    private JTextField txtName, txtGuests, txtTable, txtTime, txtSearch;
    private JCheckBox chkRegular;
    private JTable table;
    private DefaultTableModel model;
    private DefaultListModel<String> dishListModel;
    private JList<String> dishList;

    // Menu món ăn
    private String[] menu = {"Pizza - 10$", "Pasta - 8$", "Salad - 5$", "Steak - 15$", "Soup - 6$", "Burger - 7$", "Sushi - 12$"};
    private double[] prices = {10, 8, 5, 15, 6, 7, 12};

    public RestaurantManagementSystem() {
        setTitle("Restaurant Management System");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Title
        JLabel lblTitle = new JLabel("RESTAURANT MANAGEMENT SYSTEM", JLabel.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitle.setOpaque(true);
        lblTitle.setBackground(new Color(30, 144, 255));
        lblTitle.setForeground(Color.WHITE);
        add(lblTitle, BorderLayout.NORTH);

        // ==== Left Panel (Customer Info + Dishes) ====
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Customer Info
        JPanel customerPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        customerPanel.setBorder(BorderFactory.createTitledBorder("Customer Info"));

        customerPanel.add(new JLabel("Customer Name:"));
        txtName = new JTextField(12);
        customerPanel.add(txtName);

        customerPanel.add(new JLabel("Number of Guests:"));
        txtGuests = new JTextField(12);
        customerPanel.add(txtGuests);

        customerPanel.add(new JLabel("Table Number:"));
        txtTable = new JTextField(12);
        customerPanel.add(txtTable);

        customerPanel.add(new JLabel("Reservation Time (HH:mm):"));
        txtTime = new JTextField(12);
        customerPanel.add(txtTime);

        customerPanel.add(new JLabel("Regular Customer:"));
        chkRegular = new JCheckBox("Yes (Discount)");
        customerPanel.add(chkRegular);

        leftPanel.add(customerPanel);

        // Dish Panel
        JPanel dishPanel = new JPanel(new BorderLayout(5, 5));
        dishPanel.setBorder(BorderFactory.createTitledBorder("Order Dishes"));

        JButton btnAddDish = new JButton("Add Dish");
        dishPanel.add(btnAddDish, BorderLayout.NORTH);

        dishListModel = new DefaultListModel<>();
        dishList = new JList<>(dishListModel);
        dishPanel.add(new JScrollPane(dishList), BorderLayout.CENTER);

        leftPanel.add(Box.createVerticalStrut(10));
        leftPanel.add(dishPanel);

        add(leftPanel, BorderLayout.WEST);

        // ==== Center Table ====
        String[] columns = {"Customer", "Guests", "Table", "Time", "Regular", "Dishes"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ==== Bottom Buttons ====
        JPanel buttonPanel = new JPanel(new FlowLayout());

        JButton btnAdd = new JButton("Add Order");
        JButton btnDelete = new JButton("Delete");
        JButton btnUpdate = new JButton("Update");
        JButton btnSearch = new JButton("Search Order");
        JButton btnExport = new JButton("Export Orders");
        JButton btnCalculate = new JButton("Calculate Total");
        JButton btnView = new JButton("View Details");

        txtSearch = new JTextField(12);

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(new JLabel("Search:"));
        buttonPanel.add(txtSearch);
        buttonPanel.add(btnSearch);
        buttonPanel.add(btnExport);
        buttonPanel.add(btnCalculate);
        buttonPanel.add(btnView);

        add(buttonPanel, BorderLayout.SOUTH);

        // ==== Actions ====
        btnAddDish.addActionListener(e -> openDishDialog());

        // Thêm đơn hàng
        btnAdd.addActionListener(e -> {
            String dishes = String.join(", ", getDishes());
            String[] row = {
                    txtName.getText(),
                    txtGuests.getText(),
                    txtTable.getText(),
                    txtTime.getText(),
                    chkRegular.isSelected() ? "Yes" : "No",
                    dishes
            };
            model.addRow(row);
            clearInputs();
        });

        // Xóa đơn hàng
        btnDelete.addActionListener(e -> {
            int selected = table.getSelectedRow();
            if (selected != -1) {
                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "Bạn có chắc muốn xóa đơn hàng này?",
                        "Xác nhận xóa",
                        JOptionPane.YES_NO_OPTION
                );
                if (confirm == JOptionPane.YES_OPTION) {
                    model.removeRow(selected);
                    JOptionPane.showMessageDialog(this, "Đã xóa đơn hàng thành công!");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một đơn hàng để xóa!");
            }
        });

        // Update bằng hộp thoại
        btnUpdate.addActionListener(e -> {
            int selected = table.getSelectedRow();
            openUpdateDialog(selected);
        });

        // Tìm kiếm đơn hàng
        btnSearch.addActionListener(e -> {
            String keyword = txtSearch.getText().toLowerCase();
            for (int i = 0; i < model.getRowCount(); i++) {
                String name = model.getValueAt(i, 0).toString().toLowerCase();
                if (name.contains(keyword)) {
                    table.setRowSelectionInterval(i, i);
                    break;
                }
            }
        });

        // Xuất file CSV
        btnExport.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Chọn nơi lưu file");
            int userSelection = fileChooser.showSaveDialog(this);

            if (userSelection == JFileChooser.APPROVE_OPTION) {
                try (FileWriter writer = new FileWriter(fileChooser.getSelectedFile() + ".csv")) {
                    for (int i = 0; i < model.getColumnCount(); i++) {
                        writer.write(model.getColumnName(i) + ",");
                    }
                    writer.write("\n");
                    for (int i = 0; i < model.getRowCount(); i++) {
                        for (int j = 0; j < model.getColumnCount(); j++) {
                            writer.write(model.getValueAt(i, j) + ",");
                        }
                        writer.write("\n");
                    }
                    JOptionPane.showMessageDialog(this, "Orders exported successfully!");
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "Error exporting file: " + ex.getMessage());
                }
            }
        });

        // Tính tổng tiền từ khách đang chọn
        btnCalculate.addActionListener(e -> {
            int selected = table.getSelectedRow();
            if (selected != -1) {
                double total = calculateTotalFromRow(selected);
                String regular = model.getValueAt(selected, 4).toString();
                if (regular.equals("Yes")) total *= 0.9;
                JOptionPane.showMessageDialog(this,
                        "Total for this customer: $" + total,
                        "Customer Total",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a customer from the table!", "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });

        // Xem thông tin khách hàng
        btnView.addActionListener(e -> {
            int selected = table.getSelectedRow();
            if (selected != -1) {
                String customer = model.getValueAt(selected, 0).toString();
                String guests = model.getValueAt(selected, 1).toString();
                String tableNo = model.getValueAt(selected, 2).toString();
                String time = model.getValueAt(selected, 3).toString();
                String regular = model.getValueAt(selected, 4).toString();
                String dishes = model.getValueAt(selected, 5).toString();

                String info = "Customer Name: " + customer +
                        "\nNumber of Guests: " + guests +
                        "\nTable Number: " + tableNo +
                        "\nReservation Time: " + time +
                        "\nRegular Customer: " + regular +
                        "\nOrdered Dishes: " + dishes;

                JOptionPane.showMessageDialog(this, info, "Customer Details", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a customer from the table!", "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });
    }

    // ==== Update Dialog ====
    private void openUpdateDialog(int selectedRow) {
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer to update!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String currentName = model.getValueAt(selectedRow, 0).toString();
        String currentGuests = model.getValueAt(selectedRow, 1).toString();
        String currentTable = model.getValueAt(selectedRow, 2).toString();
        String currentTime = model.getValueAt(selectedRow, 3).toString();
        boolean isRegular = model.getValueAt(selectedRow, 4).toString().equals("Yes");
        String dishes = model.getValueAt(selectedRow, 5).toString();

        JDialog dialog = new JDialog(this, "Update Customer Info", true);
        dialog.setSize(350, 350);
        dialog.setLayout(new GridLayout(7, 2, 5, 5));

        JTextField txtUpdName = new JTextField(currentName);
        JTextField txtUpdGuests = new JTextField(currentGuests);
        JTextField txtUpdTable = new JTextField(currentTable);
        JTextField txtUpdTime = new JTextField(currentTime);
        JCheckBox chkUpdRegular = new JCheckBox("Yes (Discount)", isRegular);
        JTextArea txtUpdDishes = new JTextArea(dishes);
        txtUpdDishes.setLineWrap(true);

        JButton btnSave = new JButton("Save");

        dialog.add(new JLabel("Customer Name:"));
        dialog.add(txtUpdName);
        dialog.add(new JLabel("Number of Guests:"));
        dialog.add(txtUpdGuests);
        dialog.add(new JLabel("Table Number:"));
        dialog.add(txtUpdTable);
        dialog.add(new JLabel("Reservation Time:"));
        dialog.add(txtUpdTime);
        dialog.add(new JLabel("Regular Customer:"));
        dialog.add(chkUpdRegular);
        dialog.add(new JLabel("Ordered Dishes:"));
        dialog.add(new JScrollPane(txtUpdDishes));
        dialog.add(new JLabel(""));
        dialog.add(btnSave);

        btnSave.addActionListener(e -> {
            model.setValueAt(txtUpdName.getText(), selectedRow, 0);
            model.setValueAt(txtUpdGuests.getText(), selectedRow, 1);
            model.setValueAt(txtUpdTable.getText(), selectedRow, 2);
            model.setValueAt(txtUpdTime.getText(), selectedRow, 3);
            model.setValueAt(chkUpdRegular.isSelected() ? "Yes" : "No", selectedRow, 4);
            model.setValueAt(txtUpdDishes.getText(), selectedRow, 5);

            JOptionPane.showMessageDialog(dialog, "Customer updated successfully!");
            dialog.dispose();
        });

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // ==== Dish Dialog ====
    private void openDishDialog() {
        JDialog dialog = new JDialog(this, "Add Dish", true);
        dialog.setSize(300, 200);
        dialog.setLayout(new GridLayout(3, 2, 10, 10));

        JComboBox<String> cmbDish = new JComboBox<>(menu);
        JTextField txtQuantity = new JTextField();
        JButton btnOk = new JButton("OK");

        dialog.add(new JLabel("Dish:"));
        dialog.add(cmbDish);
        dialog.add(new JLabel("Quantity:"));
        dialog.add(txtQuantity);
        dialog.add(new JLabel(""));
        dialog.add(btnOk);

        btnOk.addActionListener(e -> {
            try {
                int index = cmbDish.getSelectedIndex();
                int qty = Integer.parseInt(txtQuantity.getText());
                String dish = menu[index] + " x" + qty;
                dishListModel.addElement(dish);
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid quantity!");
            }
        });

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private ArrayList<String> getDishes() {
        ArrayList<String> dishes = new ArrayList<>();
        for (int i = 0; i < dishListModel.size(); i++) {
            dishes.add(dishListModel.getElementAt(i));
        }
        return dishes;
    }

    // ==== Tính tổng từ cột Dishes của khách ====
    private double calculateTotalFromRow(int selectedRow) {
        double total = 0;
        if (selectedRow == -1) return 0;

        String dishes = model.getValueAt(selectedRow, 5).toString();
        String[] dishItems = dishes.split(",");
        for (String item : dishItems) {
            item = item.trim();
            for (int i = 0; i < menu.length; i++) {
                if (item.contains(menu[i])) {
                    String[] parts = item.split("x");
                    int qty = Integer.parseInt(parts[1].trim());
                    total += prices[i] * qty;
                }
            }
        }
        return total;
    }

    private void clearInputs() {
        txtName.setText("");
        txtGuests.setText("");
        txtTable.setText("");
        txtTime.setText("");
        chkRegular.setSelected(false);
        dishListModel.clear();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RestaurantManagementSystem().setVisible(true));
    }
}
