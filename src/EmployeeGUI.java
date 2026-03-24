import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EmployeeGUI extends JFrame {
    private JTable employeeTable;
    private JTextField idField, nameField, designationField, salaryField, emailField, addressField;
    private JButton addButton, displayButton, updateButton, deleteButton;
    private JComboBox<String> sortByComboBox;
    private EmployeeManagementSystem managementSystem;

    public EmployeeGUI() {
        setTitle("Employee Management System");
        setSize(800, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        managementSystem = new EmployeeManagementSystem();

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // Button Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.GRAY);
        JLabel headingLabel = new JLabel("EMPLOYEE MANAGEMENT");
        headingLabel.setForeground(Color.WHITE); // Setting text color to white
        buttonPanel.add(headingLabel); // Adding heading label
        addButton = new JButton("Add");
        displayButton = new JButton("Display");
        updateButton = new JButton("Update");
        deleteButton = new JButton("Delete");
        sortByComboBox = new JComboBox<>(new String[]{"Name", "ID", "Salary"});
        buttonPanel.add(addButton);
        buttonPanel.add(displayButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(new JLabel("Sort By:"));
        buttonPanel.add(sortByComboBox);

        // Table
        employeeTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(employeeTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Input fields
        JPanel inputPanel = new JPanel(new GridLayout(7, 2));
        idField = new JTextField();
        nameField = new JTextField();
        designationField = new JTextField();
        salaryField = new JTextField();
        emailField = new JTextField();
        addressField = new JTextField();

        inputPanel.add(new JLabel("ID:"));
        inputPanel.add(idField);
        inputPanel.add(new JLabel("Name:"));
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("Designation:"));
        inputPanel.add(designationField);
        inputPanel.add(new JLabel("Salary:"));
        inputPanel.add(salaryField);
        inputPanel.add(new JLabel("Email:"));
        inputPanel.add(emailField);
        inputPanel.add(new JLabel("Address:"));
        inputPanel.add(addressField);

        // Adding components to main panel
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(inputPanel, BorderLayout.EAST);

        add(panel);
        setVisible(true);

        // Add button action listener
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addEmployee();
            }
        });

        // Display button action listener
        displayButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshTable();
            }
        });

        // Update button action listener
        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showUpdateDialog();
            }
        });

        // Delete button action listener
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int index = employeeTable.getSelectedRow();
                if (index != -1) {
                    managementSystem.deleteEmployee((int) employeeTable.getValueAt(index, 0));
                    refreshTable();
                } else {
                    JOptionPane.showMessageDialog(EmployeeGUI.this, "Please select an employee to delete.");
                }
            }
        });

        // Sort By combo box action listener
        sortByComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sortEmployees();
            }
        });
    }

    private void addEmployee() {
        int id;
        try {
            id = Integer.parseInt(idField.getText());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(EmployeeGUI.this, "Please enter a valid ID.");
            return;
        }

        String name = nameField.getText().isEmpty() ? "N/A" : nameField.getText();
        String designation = designationField.getText().isEmpty() ? "N/A" : designationField.getText();
        double salary;
        try {
            salary = Double.parseDouble(salaryField.getText());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(EmployeeGUI.this, "Please enter a valid salary.");
            return;
        }

        String email = emailField.getText().isEmpty() ? "N/A" : emailField.getText();
        if (!isValidEmail(email)) {
            JOptionPane.showMessageDialog(EmployeeGUI.this, "Please enter a valid email address.");
            return;
        }

        String address = addressField.getText().isEmpty() ? "N/A" : addressField.getText();

        // Create new employee
        Employee employee = new Employee(id, name, designation, salary, email, address);
        if (!managementSystem.addEmployee(employee)) {
            JOptionPane.showMessageDialog(EmployeeGUI.this, "An employee with this ID already exists.");
            return;
        }

        // Clear input fields
        clearFields();

        // Refresh table
        refreshTable();
    }

    private boolean isValidEmail(String email) {
        Pattern emailPattern = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
        Matcher matcher = emailPattern.matcher(email);
        return matcher.matches();
    }

    private void showUpdateDialog() {
        String idStr = JOptionPane.showInputDialog(EmployeeGUI.this, "Enter employee ID to update:");
        if (idStr != null && !idStr.isEmpty()) {
            int id;
            try {
                id = Integer.parseInt(idStr);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog
                        (EmployeeGUI.this, "Invalid employee ID.");
                return;
            }

            Employee selectedEmployee = null;
            for (Employee emp : managementSystem.getAllEmployees()) {
                if (emp.getId() == id) {
                    selectedEmployee = emp;
                    break;
                }
            }

            if (selectedEmployee == null) {
                JOptionPane.showMessageDialog(EmployeeGUI.this, "Employee not found with ID: " + id);
                return;
            }

            String[] options = {"Name", "Designation", "Salary", "Email", "Address"};
            String selectedOption = (String) JOptionPane.showInputDialog(EmployeeGUI.this, "Select field to update:",
                    "Update Field", JOptionPane.PLAIN_MESSAGE, null, options, options[0]);

            if (selectedOption != null && !selectedOption.isEmpty()) {
                switch (selectedOption) {
                    case "Name":
                        String name = JOptionPane.showInputDialog(EmployeeGUI.this, "Enter new name:");
                        if (name != null) {
                            selectedEmployee.setName(name);
                        }
                        break;
                    case "Designation":
                        String designation = JOptionPane.showInputDialog(EmployeeGUI.this, "Enter new designation:");
                        if (designation != null) {
                            selectedEmployee.setDesignation(designation);
                        }
                        break;
                    case "Salary":
                        String salaryStr = JOptionPane.showInputDialog(EmployeeGUI.this, "Enter new salary:");
                        if (salaryStr != null && !salaryStr.isEmpty()) {
                            try {
                                double salary = Double.parseDouble(salaryStr);
                                selectedEmployee.setSalary(salary);
                            } catch (NumberFormatException ex) {
                                JOptionPane.showMessageDialog(EmployeeGUI.this, "Invalid salary.");
                            }
                        }
                        break;
                    case "Email":
                        String email = JOptionPane.showInputDialog(EmployeeGUI.this, "Enter new email:");
                        if (email != null && isValidEmail(email)) {
                            selectedEmployee.setEmail(email);
                        } else {
                            JOptionPane.showMessageDialog(EmployeeGUI.this, "Invalid email.");
                        }
                        break;
                    case "Address":
                        String address = JOptionPane.showInputDialog(EmployeeGUI.this, "Enter new address:");
                        if (address != null) {
                            selectedEmployee.setAddress(address);
                        }
                        break;
                }
            }

            refreshTable();
        }
    }

    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        designationField.setText("");
        salaryField.setText("");
        emailField.setText("");
        addressField.setText("");
    }

    private void refreshTable() {
        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("ID");
        model.addColumn("Name");
        model.addColumn("Designation");
        model.addColumn("Salary");
        model.addColumn("Email");
        model.addColumn("Address");

        for (Employee emp : managementSystem.getAllEmployees()) {
            model.addRow(new Object[]{emp.getId(), emp.getName(), emp.getDesignation(), emp.getSalary(), emp.getEmail(), emp.getAddress()});
        }

        employeeTable.setModel(model);
    }

    private void sortEmployees() {
        String sortBy = (String) sortByComboBox.getSelectedItem();
        ArrayList<Employee> employees = managementSystem.getAllEmployees();
        if (sortBy.equals("Name")) {
            Collections.sort(employees, new Comparator<Employee>() {
                @Override
                public int compare(Employee emp1, Employee emp2) {
                    return emp1.getName().compareTo(emp2.getName());
                }
            });
        } else if (sortBy.equals("ID")) {
            Collections.sort(employees, new Comparator<Employee>() {
                @Override
                public int compare(Employee emp1, Employee emp2) {
                    return Integer.compare(emp1.getId(), emp2.getId());
                }
            });
        } else if (sortBy.equals("Salary")) {
            Collections.sort(employees, new Comparator<Employee>() {
                @Override
                public int compare(Employee emp1, Employee emp2) {
                    return Double.compare(emp1.getSalary(), emp2.getSalary());
                }
            });
        }

        refreshTable();
    }

    public static void main(String[] args) {
        new EmployeeGUI();
    }
}
