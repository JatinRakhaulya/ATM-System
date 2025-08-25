import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

// A custom border class for creating rounded buttons
class RoundBorder extends AbstractBorder {
    private int radius;

    RoundBorder(int radius) {
        this.radius = radius;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(c.getParent().getBackground().darker());
        g2d.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(this.radius / 2, this.radius, this.radius / 2, this.radius);
    }
}

class Account {
    String accountNumber;
    String pin;
    String accountHolderName;
    double balance;
    ArrayList<String> history = new ArrayList<>();

    public Account(String acc, String pin, String name, double bal) {
        this.accountNumber = acc;
        this.pin = pin;
        this.accountHolderName = name;
        this.balance = bal;
        // Log the account creation
        if (bal > 0) {
            logTransaction("Initial deposit: ₹" + String.format("%.2f", bal));
        } else {
            logTransaction("Account created.");
        }
    }

    // Logs a transaction with a timestamp
    private void logTransaction(String message) {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        history.add(timestamp + " | " + message);
    }

    void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            logTransaction("Deposited: +₹" + String.format("%.2f", amount) + " | New Balance: ₹"
                    + String.format("%.2f", balance));
        }
    }

    boolean withdraw(double amount) {
        if (amount > 0 && balance >= amount) {
            balance -= amount;
            logTransaction("Withdrew:  -₹" + String.format("%.2f", amount) + " | New Balance: ₹"
                    + String.format("%.2f", balance));
            return true;
        }
        return false;
    }
}

public class ATMApp {
    private static HashMap<String, Account> accounts = new HashMap<>();
    private static final String FILE_NAME = "accounts.csv";
    private static Account currentUser;

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            System.out.println("Look and Feel not set");
        }
        loadAccounts();
        showLoginScreen();
    }

    // ---------- GUI: Login -----------
    private static void showLoginScreen() {
        JFrame frame = new JFrame("ATM Machine - Login");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(500, 400);
        frame.setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(240, 248, 255)); // Alice Blue
        frame.add(mainPanel);

        JPanel card = new JPanel();
        card.setPreferredSize(new Dimension(400, 300));
        card.setBackground(new Color(255, 255, 255));
        card.setBorder(new CompoundBorder(
                new LineBorder(Color.LIGHT_GRAY, 1, true),
                new EmptyBorder(20, 20, 20, 20)));
        card.setLayout(new GridLayout(3, 2, 15, 15));
        mainPanel.add(card);

        JLabel accLabel = new JLabel("Account Number:");
        accLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JTextField accField = new JTextField();
        accField.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        JLabel pinLabel = new JLabel("PIN:");
        pinLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JPasswordField pinField = new JPasswordField();
        pinField.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        JButton loginBtn = new JButton("Login");
        JButton signupBtn = new JButton("Sign Up");

        styleButton(loginBtn, new Color(34, 139, 34), new Color(46, 179, 46));
        styleButton(signupBtn, new Color(70, 130, 180), new Color(100, 160, 210));

        card.add(accLabel);
        card.add(accField);
        card.add(pinLabel);
        card.add(pinField);
        card.add(loginBtn);
        card.add(signupBtn);

        loginBtn.addActionListener(e -> {
            String acc = accField.getText().trim();
            String pin = new String(pinField.getPassword()).trim();

            if (accounts.containsKey(acc) && accounts.get(acc).pin.equals(pin)) {
                currentUser = accounts.get(acc);
                frame.dispose();
                showDashboard();
            } else {
                JOptionPane.showMessageDialog(frame, "Invalid Account Number or PIN!", "Login Failed",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        signupBtn.addActionListener(e -> {
            frame.dispose();
            showSignupScreen();
        });

        frame.setVisible(true);
    }

    // ---------- GUI: Signup ----------
    private static void showSignupScreen() {
        JFrame frame = new JFrame("ATM Machine - Create Account");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(500, 450);
        frame.setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(240, 248, 255));
        frame.add(mainPanel);

        JPanel card = new JPanel();
        card.setPreferredSize(new Dimension(400, 350));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(Color.LIGHT_GRAY, 1, true),
                new EmptyBorder(20, 20, 20, 20)));
        card.setLayout(new GridLayout(4, 2, 15, 15));
        mainPanel.add(card);

        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 16);

        card.add(new JLabel("Full Name:") {
            {
                setFont(labelFont);
            }
        });
        JTextField nameField = new JTextField();
        nameField.setFont(fieldFont);
        card.add(nameField);

        card.add(new JLabel("Account Number:") {
            {
                setFont(labelFont);
            }
        });
        JTextField accField = new JTextField();
        accField.setFont(fieldFont);
        card.add(accField);

        card.add(new JLabel("Set 4-digit PIN:") {
            {
                setFont(labelFont);
            }
        });
        JPasswordField pinField = new JPasswordField();
        pinField.setFont(fieldFont);
        card.add(pinField);

        JButton createBtn = new JButton("Create Account");
        JButton backBtn = new JButton("Back to Login");

        styleButton(createBtn, new Color(34, 139, 34), new Color(46, 179, 46));
        styleButton(backBtn, new Color(220, 20, 60), new Color(250, 50, 90));

        card.add(createBtn);
        card.add(backBtn);

        createBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String acc = accField.getText().trim();
            String pin = new String(pinField.getPassword()).trim();

            if (name.isEmpty() || acc.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Name and Account Number cannot be empty.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
            } else if (accounts.containsKey(acc)) {
                JOptionPane.showMessageDialog(frame, "Account number already exists!", "Creation Failed",
                        JOptionPane.ERROR_MESSAGE);
            } else if (!pin.matches("\\d{4}")) {
                JOptionPane.showMessageDialog(frame, "PIN must be exactly 4 digits!", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
            } else {
                Account newAcc = new Account(acc, pin, name, 0.0);
                accounts.put(acc, newAcc);
                saveAccounts();
                JOptionPane.showMessageDialog(frame, "Account Created Successfully!", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                frame.dispose();
                showLoginScreen();
            }
        });

        backBtn.addActionListener(e -> {
            frame.dispose();
            showLoginScreen();
        });
        frame.setVisible(true);
    }

    /**
     * Shows a dialog to securely ask for the user's PIN.
     * 
     * @param parent The parent frame for the dialog.
     * @return true if the entered PIN is correct, false otherwise.
     */
    private static boolean promptForPin(JFrame parent) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JLabel label = new JLabel("Re-enter your PIN to confirm:");
        label.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        JPasswordField pinField = new JPasswordField(4);
        pinField.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        panel.add(label, BorderLayout.NORTH);
        panel.add(pinField, BorderLayout.CENTER);

        // Request focus on the PIN field after the dialog is visible
        SwingUtilities.invokeLater(pinField::requestFocusInWindow);

        int option = JOptionPane.showConfirmDialog(
                parent,
                panel,
                "PIN Verification",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (option == JOptionPane.OK_OPTION) {
            String enteredPin = new String(pinField.getPassword());
            if (currentUser.pin.equals(enteredPin)) {
                return true; // PIN is correct
            } else {
                JOptionPane.showMessageDialog(parent, "Incorrect PIN.", "Verification Failed",
                        JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }
        return false; // User cancelled
    }

    // ---------- GUI: Dashboard (ATM Style) --------
    private static void showDashboard() {
        JFrame frame = new JFrame("ATM Dashboard");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        frame.setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(240, 248, 255));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        frame.add(mainPanel);

        // Top panel: Welcome message
        JLabel welcomeLabel = new JLabel("Welcome, " + currentUser.accountHolderName, SwingConstants.LEFT);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        mainPanel.add(welcomeLabel, BorderLayout.NORTH);

        // Center panel: Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(3, 2, 20, 20));
        buttonPanel.setBackground(new Color(240, 248, 255));

        JButton depositBtn = new JButton("Deposit");
        JButton withdrawBtn = new JButton("Withdraw");
        JButton balanceBtn = new JButton("Check Balance");
        JButton historyBtn = new JButton("Mini Statement");
        JButton logoutBtn = new JButton("Logout");

        styleButton(depositBtn, new Color(34, 139, 34), new Color(46, 179, 46));
        styleButton(withdrawBtn, new Color(70, 130, 180), new Color(100, 160, 210));
        styleButton(balanceBtn, new Color(255, 140, 0), new Color(255, 165, 40));
        styleButton(historyBtn, new Color(106, 90, 205), new Color(120, 110, 225));
        styleButton(logoutBtn, new Color(220, 20, 60), new Color(250, 50, 90));

        buttonPanel.add(depositBtn);
        buttonPanel.add(withdrawBtn);
        buttonPanel.add(balanceBtn);
        buttonPanel.add(historyBtn);
        buttonPanel.add(logoutBtn);

        mainPanel.add(buttonPanel, BorderLayout.CENTER);

        // --- Button actions ---

        // Deposit does not require PIN verification in this design
        depositBtn.addActionListener(e -> handleTransaction("Deposit", frame));

        // MODIFIED ACTION: Withdraw now requires PIN verification
        withdrawBtn.addActionListener(e -> {
            if (promptForPin(frame)) {
                handleTransaction("Withdraw", frame);
            }
        });

        // MODIFIED ACTION: Check Balance now requires PIN verification
        balanceBtn.addActionListener(e -> {
            if (promptForPin(frame)) {
                JOptionPane.showMessageDialog(frame,
                        "Your current balance is: ₹" + String.format("%.2f", currentUser.balance), "Account Balance",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });

        historyBtn.addActionListener(e -> showMiniStatement(frame));

        logoutBtn.addActionListener(e -> {
            currentUser = null;
            frame.dispose();
            showLoginScreen();
        });
        frame.setVisible(true);
    }

    private static void handleTransaction(String type, JFrame parent) {
        String amountStr = JOptionPane.showInputDialog(parent, "Enter amount to " + type + ":", type,
                JOptionPane.PLAIN_MESSAGE);
        try {
            if (amountStr == null || amountStr.trim().isEmpty())
                return;

            double amt = Double.parseDouble(amountStr.trim());
            if (amt <= 0) {
                JOptionPane.showMessageDialog(parent, "Amount must be positive.", "Transaction Failed",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (type.equals("Deposit")) {
                currentUser.deposit(amt);
                saveAccounts();
                JOptionPane.showMessageDialog(parent, "Successfully deposited: ₹" + String.format("%.2f", amt),
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } else if (type.equals("Withdraw")) {
                if (currentUser.withdraw(amt)) {
                    saveAccounts();
                    JOptionPane.showMessageDialog(parent, "Successfully withdrew: ₹" + String.format("%.2f", amt),
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(parent, "Insufficient balance!", "Transaction Failed",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(parent, "Invalid amount! Please enter numbers only.", "Transaction Failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void showMiniStatement(JFrame parent) {
        StringBuilder sb = new StringBuilder("--- Mini Statement ---\n\n");
        int count = 0;
        // Show last 5 transactions in reverse chronological order
        for (int i = currentUser.history.size() - 1; i >= 0 && count < 5; i--, count++) {
            sb.append(currentUser.history.get(i)).append("\n");
        }
        if (count == 0) {
            sb.append("No transactions found.");
        }

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setEditable(false);
        textArea.setBackground(new Color(240, 248, 255));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 200));
        JOptionPane.showMessageDialog(parent, scrollPane, "Mini Statement for " + currentUser.accountNumber,
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ---------- Button Styling Helper ----------
    private static void styleButton(JButton btn, Color bg, Color hoverBg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btn.setFocusPainted(false);
        btn.setBorder(new RoundBorder(20)); // Use custom rounded border
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                btn.setBackground(hoverBg);
            }

            public void mouseExited(MouseEvent evt) {
                btn.setBackground(bg);
            }
        });
    }

    // ---------- File Handling ----------
    private static void loadAccounts() {
        File file = new File(FILE_NAME);
        if (!file.exists())
            return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", 4); // Limit split to 4 parts
                if (data.length < 4)
                    continue; // Skip malformed lines
                Account acc = new Account(data[0], data[1], data[2], Double.parseDouble(data[3]));
                accounts.put(data[0], acc);
            }
        } catch (Exception e) {
            System.out.println("Error loading accounts: " + e.getMessage());
        }
    }

    private static void saveAccounts() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Account acc : accounts.values()) {
                bw.write(String.join(",", acc.accountNumber, acc.pin, acc.accountHolderName,
                        String.valueOf(acc.balance)));
                bw.newLine();
            }
        } catch (Exception e) {
            System.out.println("Error saving accounts: " + e.getMessage());
        }
    }
}