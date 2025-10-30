import javax.swing.*;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.Cursor;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class SmartParkingSystem extends JFrame {

    private JTextField carNumberField, ownerNameField;
    private JTextArea displayArea;
    private static final String FILE_PATH = "parking_data.txt";

    public SmartParkingSystem() {
        setTitle("🚗 Smart Parking System Dashboard");
        setSize(750, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new GradientPanel();
        panel.setLayout(null);

        JLabel heading = new JLabel("SMART PARKING SYSTEM", SwingConstants.CENTER);
        heading.setFont(new Font("SansSerif", Font.BOLD, 24));
        heading.setForeground(Color.WHITE);
        heading.setBounds(0, 20, 750, 40);
        panel.add(heading);

        JLabel carLabel = new JLabel("Car Number:");
        carLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        carLabel.setForeground(Color.WHITE);
        carLabel.setBounds(100, 100, 120, 25);
        panel.add(carLabel);

        carNumberField = new JTextField();
        carNumberField.setBounds(230, 100, 200, 25);
        panel.add(carNumberField);

        JLabel ownerLabel = new JLabel("Owner Name:");
        ownerLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        ownerLabel.setForeground(Color.WHITE);
        ownerLabel.setBounds(100, 140, 120, 25);
        panel.add(ownerLabel);

        ownerNameField = new JTextField();
        ownerNameField.setBounds(230, 140, 200, 25);
        panel.add(ownerNameField);

        JButton addBtn = styledButton("Add Car", 460, 100);
        JButton removeBtn = styledButton("Remove Car", 460, 140);
        JButton viewBtn = styledButton("View Records", 460, 180);
        JButton clearBtn = styledButton("Clear Display", 460, 220);

        panel.add(addBtn);
        panel.add(removeBtn);
        panel.add(viewBtn);
        panel.add(clearBtn);

        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setBackground(new Color(250, 245, 255));
        displayArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(displayArea);
        scrollPane.setBounds(80, 260, 590, 200);
        panel.add(scrollPane);

        add(panel);

        addBtn.addActionListener(e -> addCar());
        removeBtn.addActionListener(e -> removeCar());
        viewBtn.addActionListener(e -> viewRecords());
        clearBtn.addActionListener(e -> displayArea.setText(""));

        viewRecords();
    }

    private JButton styledButton(String text, int x, int y) {
        JButton btn = new JButton(text);
        btn.setBounds(x, y, 140, 32);
        btn.setBackground(new Color(70, 20, 130));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void addCar() {
        String car = carNumberField.getText().trim();
        String owner = ownerNameField.getText().trim();
        if (car.isEmpty() || owner.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill both fields.", "Input required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH, true))) {
            writer.write(car + "," + owner);
            writer.newLine();
            JOptionPane.showMessageDialog(this, "Car added successfully.");
            carNumberField.setText("");
            ownerNameField.setText("");
            viewRecords();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error saving record: " + ex.getMessage(), "I/O Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removeCar() {
        String car = carNumberField.getText().trim();
        if (car.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter car number to remove.", "Input required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Path file = Paths.get(FILE_PATH);
        if (!Files.exists(file)) {
            JOptionPane.showMessageDialog(this, "No record file found.");
            return;
        }

        try {
            List<String> lines = Files.readAllLines(file);
            boolean removed = lines.removeIf(line -> line.split(",")[0].equalsIgnoreCase(car));
            Files.write(file, lines);

            if (removed) {
                JOptionPane.showMessageDialog(this, "Car removed successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Car not found.");
            }
            carNumberField.setText("");
            ownerNameField.setText("");
            viewRecords();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error removing record: " + ex.getMessage(), "I/O Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewRecords() {
        displayArea.setText("");
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            displayArea.append("No parked vehicles.\n");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    displayArea.append("Car: " + parts[0] + " | Owner: " + parts[1] + "\n");
                }
            }
        } catch (IOException ex) {
            displayArea.append("Error loading records: " + ex.getMessage() + "\n");
        }
    }

    class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            GradientPaint gp = new GradientPaint(0, 0, new Color(90, 10, 150), getWidth(), getHeight(), new Color(180, 100, 255));
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SmartParkingSystem().setVisible(true));
    }
}
