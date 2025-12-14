package javaapplication1;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Login extends JFrame {
    
    private Dao conn;
    private JTextField txtUname;
    private JPasswordField txtPassword;
    private JLabel lblStatus;
    private int attemptCount = 0;
    private final int MAX_ATTEMPTS = 3;

    public Login() {
        super("HELP DESK TICKET SYSTEM - LOGIN");
        conn = new Dao();
        
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                conn.createTables();
                return null;
            }
            
            @Override
            protected void done() {
                System.out.println("Database initialization complete.");
            }
        };
        worker.execute();
        
        initializeUI();
    }
    
    private void initializeUI() {
        setSize(450, 250);
        setLayout(new GridBagLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        //title
        JLabel lblTitle = new JLabel("HELP DESK TICKET SYSTEM", JLabel.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(new Color(0, 70, 140));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(lblTitle, gbc);
        
        //name
        JLabel lblUsername = new JLabel("Username:");
        lblUsername.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        add(lblUsername, gbc);
        
        txtUname = new JTextField(20);
        txtUname.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1; gbc.gridy = 1;
        add(txtUname, gbc);
        
        //password
        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 2;
        add(lblPassword, gbc);
        
        txtPassword = new JPasswordField(20);
        txtPassword.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1; gbc.gridy = 2;
        add(txtPassword, gbc);
        
        //status label
        lblStatus = new JLabel(" ", JLabel.CENTER);
        lblStatus.setForeground(Color.RED);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        add(lblStatus, gbc);
        
        //button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        JButton btnLogin = new JButton("Login");
        JButton btnExit = new JButton("Exit");
        
        //style of buttons
        btnLogin.setPreferredSize(new Dimension(100, 30));
        btnExit.setPreferredSize(new Dimension(100, 30));
        btnLogin.setBackground(new Color(0, 120, 215));
        btnLogin.setForeground(Color.BLACK);
        btnLogin.setFocusPainted(false);
        
        buttonPanel.add(btnLogin);
        buttonPanel.add(btnExit);
        
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        add(buttonPanel, gbc);
        
        //footer
        JLabel lblFooter = new JLabel("© 2024 Help Desk System | Attempts left: " + (MAX_ATTEMPTS - attemptCount), JLabel.CENTER);
        lblFooter.setFont(new Font("Arial", Font.PLAIN, 10));
        lblFooter.setForeground(Color.GRAY);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        add(lblFooter, gbc);
        
        //action listeners
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                authenticateUser();
            }
        });
        
        btnExit.addActionListener(e -> System.exit(0));
        
        //enter key to login
        txtPassword.addActionListener(e -> authenticateUser());
        
        //focus "bold" on username field
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                txtUname.requestFocus();
            }
        });
        
        setVisible(true);
    }
    
    private void authenticateUser() {
        String username = txtUname.getText().trim();
        String password = new String(txtPassword.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            lblStatus.setText("Please enter both username and password!");
            return;
        }
        
        attemptCount++;
        
        try {
            String query = "SELECT * FROM student411_users WHERE uname = ? AND upass = ? AND is_active = 1";
            PreparedStatement stmt = conn.getConnection().prepareStatement(query);
            stmt.setString(1, username);
            stmt.setString(2, password);
            
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                boolean isAdmin = rs.getInt("admin") == 1;
                String fullName = rs.getString("full_name");
                
                //successful login
                JOptionPane.showMessageDialog(this,
                    "Welcome, " + (fullName != null ? fullName : username) + "!\n" +
                    (isAdmin ? "You have administrator privileges." : "You have user privileges."),
                    "Login Successful",
                    JOptionPane.INFORMATION_MESSAGE);
                
                new Tickets(isAdmin, username);
                dispose();
                
            } else {
                //Login Failed (try again)
                int attemptsLeft = MAX_ATTEMPTS - attemptCount;
                lblStatus.setText("Invalid credentials! Attempts left: " + attemptsLeft);
                txtPassword.setText("");
                txtPassword.requestFocus();
                
                if (attemptCount >= MAX_ATTEMPTS) {
                    JOptionPane.showMessageDialog(this,
                        "Maximum login attempts reached. Please contact administrator.",
                        "Access Denied",
                        JOptionPane.ERROR_MESSAGE);
                    System.exit(0);
                }
            }
            
            stmt.close();
            
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Database error: " + ex.getMessage(),
                "Connection Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new Login();
        });
    }
}