package javaapplication1;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;

public class Tickets extends JFrame {
    
    private Dao dao = new Dao();
    private boolean isAdmin;
    private String currentUser;
    
    //menu
    private JMenuBar menuBar = new JMenuBar();
    private JMenu fileMenu = new JMenu("File");
    private JMenu ticketMenu = new JMenu("Tickets");
    private JMenu adminMenu = new JMenu("Admin");
    private JMenu reportMenu = new JMenu("Reports");
    private JMenu helpMenu = new JMenu("Help");

	//add user
	private JMenuItem addUserItem = new JMenuItem("Add New User");
    
    //Menu items
    private JMenuItem logoutItem = new JMenuItem("Logout");
    private JMenuItem exitItem = new JMenuItem("Exit");
    private JMenuItem openTicketItem = new JMenuItem("Open New Ticket");
    private JMenuItem viewMyTicketsItem = new JMenuItem("View My Tickets");
    private JMenuItem viewAllTicketsItem = new JMenuItem("View All Tickets");
    private JMenuItem updateTicketItem = new JMenuItem("Update Ticket");
    private JMenuItem deleteTicketItem = new JMenuItem("Delete Ticket");
    private JMenuItem closeTicketItem = new JMenuItem("Close Ticket");
    private JMenuItem searchTicketItem = new JMenuItem("Search Tickets");
    private JMenuItem analyticsItem = new JMenuItem("System Analytics");
    private JMenuItem deptStatsItem = new JMenuItem("Department Statistics");
    private JMenuItem ticketHistoryItem = new JMenuItem("Ticket History");
    private JMenuItem aboutItem = new JMenuItem("About");
    private JMenuItem helpItem = new JMenuItem("Help Contents");
    

	
    public Tickets(boolean isAdmin, String username) {
        this.isAdmin = isAdmin;
        this.currentUser = username;
        initializeUI();
    }
    
    private void initializeUI() {
        setTitle("Help Desk Ticket System - Welcome, " + currentUser + 
                (isAdmin ? " (Administrator)" : ""));
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        createMenuBar();
        createMainPanel();
        
        setVisible(true);
    }
    
    private void createMenuBar() {
		//add user
		if (isAdmin) {
    	adminMenu.addSeparator();
    	adminMenu.add(addUserItem);
}
        //file Menu
        fileMenu.add(logoutItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
        //Ticket Menu (available to all users)
        ticketMenu.add(openTicketItem);
        ticketMenu.add(viewMyTicketsItem);
        if (isAdmin) {
            ticketMenu.addSeparator();
            ticketMenu.add(viewAllTicketsItem);
        }
        
        //Admin Menu (only for admins)
        if (isAdmin) {
            adminMenu.add(updateTicketItem);
            adminMenu.add(deleteTicketItem);
            adminMenu.add(closeTicketItem);
            adminMenu.addSeparator();
            adminMenu.add(searchTicketItem);
        }
        
        //reports menu (only for admins)
        if (isAdmin) {
            reportMenu.add(analyticsItem);
            reportMenu.add(deptStatsItem);
            reportMenu.add(ticketHistoryItem);
        }
        
        //Help
        helpMenu.add(helpItem);
        helpMenu.addSeparator();
        helpMenu.add(aboutItem);
        
        //menu bar
        menuBar.add(fileMenu);
        menuBar.add(ticketMenu);
        if (isAdmin) {
            menuBar.add(adminMenu);
            menuBar.add(reportMenu);
        }
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
        
        //add action listeners
        addActionListeners();
    }
    
    private void addActionListeners() {
		//add user
		if (isAdmin) {
    		addUserItem.addActionListener(e -> addNewUserDialog());
		}

        //File menu
        logoutItem.addActionListener(e -> logout());
        exitItem.addActionListener(e -> System.exit(0));
        
        //Ticket menu
        openTicketItem.addActionListener(e -> openNewTicketDialog());
        viewMyTicketsItem.addActionListener(e -> viewUserTickets());
        if (isAdmin) {
            viewAllTicketsItem.addActionListener(e -> viewAllTickets());
        }
        
        //Admin menu
        if (isAdmin) {
            updateTicketItem.addActionListener(e -> updateTicketDialog());
            deleteTicketItem.addActionListener(e -> deleteTicketDialog());
            closeTicketItem.addActionListener(e -> closeTicketDialog());
            searchTicketItem.addActionListener(e -> searchTicketsDialog());
        }
        
        //reports menu
        if (isAdmin) {
            analyticsItem.addActionListener(e -> showAnalytics());
            deptStatsItem.addActionListener(e -> showDepartmentStats());
            ticketHistoryItem.addActionListener(e -> viewTicketHistoryDialog());
        }
        
        //help
        helpItem.addActionListener(e -> showHelp());
        aboutItem.addActionListener(e -> showAbout());
    }
	private void addNewUserDialog() {
    if (!isAdmin) {
        showError("Access denied. Admin privileges required.");
        return;
    }
    
    JDialog dialog = new JDialog(this, "Add New User", true);
    dialog.setSize(400, 300);
    dialog.setLocationRelativeTo(this);
    dialog.setLayout(new BorderLayout());
    
    JPanel panel = new JPanel(new GridBagLayout());
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(10, 10, 10, 10);
    gbc.fill = GridBagConstraints.HORIZONTAL;
    
    //name
    gbc.gridx = 0; gbc.gridy = 0;
    panel.add(new JLabel("Username:"), gbc);
    
    JTextField usernameField = new JTextField(15);
    gbc.gridx = 1; gbc.gridy = 0;
    panel.add(usernameField, gbc);
    
    //password
    gbc.gridx = 0; gbc.gridy = 1;
    panel.add(new JLabel("Password:"), gbc);
    
    JPasswordField passwordField = new JPasswordField(15);
    gbc.gridx = 1; gbc.gridy = 1;
    panel.add(passwordField, gbc);
    
    //confirm  the Password
    gbc.gridx = 0; gbc.gridy = 2;
    panel.add(new JLabel("Confirm Password:"), gbc);
    
    JPasswordField confirmPasswordField = new JPasswordField(15);
    gbc.gridx = 1; gbc.gridy = 2;
    panel.add(confirmPasswordField, gbc);
    
    //admin checkbox
    gbc.gridx = 0; gbc.gridy = 3;
    panel.add(new JLabel("Admin Privileges:"), gbc);
    
    JCheckBox adminCheckbox = new JCheckBox("Make this user an administrator");
    gbc.gridx = 1; gbc.gridy = 3;
    panel.add(adminCheckbox, gbc);
    
    dialog.add(panel, BorderLayout.CENTER);
    
    //buttons
    JPanel buttonPanel = new JPanel();
    JButton addBtn = new JButton("Add User");
    JButton cancelBtn = new JButton("Cancel");
    
    addBtn.addActionListener(e -> {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        boolean isAdminUser = adminCheckbox.isSelected();
        
        //valid?
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(dialog, "Username cannot be empty!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            usernameField.requestFocus();
            return;
        }
        
        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(dialog, "Password cannot be empty!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            passwordField.requestFocus();
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(dialog, "Passwords do not match!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            confirmPasswordField.setText("");
            passwordField.requestFocus();
            return;
        }
        
        //add user
        try {
            //add user to csv
            boolean success = dao.addSimpleUser(username, password, isAdminUser ? 1 : 0);
            
            if (success) {
                JOptionPane.showMessageDialog(dialog,
                    "User '" + username + "' added successfully!\n\n" +
                    "Username: " + username + "\n" +
                    "Password: " + password + "\n" +
                    "Role: " + (isAdminUser ? "Administrator" : "Regular User"),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog,
                    "Failed to add user! Username might already exist.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(dialog,
                "Error adding user: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    });
    
    cancelBtn.addActionListener(e -> dialog.dispose());
    
    buttonPanel.add(addBtn);
    buttonPanel.add(cancelBtn);
    dialog.add(buttonPanel, BorderLayout.SOUTH);
    
    dialog.setVisible(true);
}

    
    private void createMainPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        //welcome panel
        JPanel welcomePanel = new JPanel(new BorderLayout());
        welcomePanel.setBackground(new Color(240, 245, 250));
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel welcomeLabel = new JLabel("HELP DESK TICKET SYSTEM", JLabel.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        welcomeLabel.setForeground(new Color(0, 70, 140));
        
        JLabel userLabel = new JLabel("Welcome, " + currentUser + 
                                     (isAdmin ? " (Administrator)" : " (User)"), JLabel.CENTER);
        userLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        
        JLabel dateLabel = new JLabel(new SimpleDateFormat("EEEE, MMMM dd, yyyy").format(new Date()), 
                                     JLabel.CENTER);
        dateLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        dateLabel.setForeground(Color.GRAY);
        
        welcomePanel.add(welcomeLabel, BorderLayout.NORTH);
        welcomePanel.add(userLabel, BorderLayout.CENTER);
        welcomePanel.add(dateLabel, BorderLayout.SOUTH);
        
        //stats panel (for admin)
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        if (isAdmin) {
            try {
                ResultSet stats = dao.getTicketAnalytics();
                if (stats.next()) {
                    addStatCard(statsPanel, "Total Tickets", stats.getString("total_tickets"), Color.BLUE);
                    addStatCard(statsPanel, "Open Tickets", stats.getString("open_tickets"), Color.RED);
                    addStatCard(statsPanel, "Closed Tickets", stats.getString("closed_tickets"), Color.GREEN);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        
        //quick actions panel
        JPanel actionsPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        actionsPanel.setBorder(BorderFactory.createTitledBorder("Quick Actions"));
        actionsPanel.setBackground(Color.WHITE);
        
        JButton openTicketBtn = new JButton("Open New Ticket");
        JButton viewTicketsBtn = new JButton("View My Tickets");
        JButton searchTicketsBtn = new JButton("Search Tickets");
        JButton analyticsBtn = new JButton("View Analytics");
        
        openTicketBtn.addActionListener(e -> openNewTicketDialog());
        viewTicketsBtn.addActionListener(e -> viewUserTickets());
        searchTicketsBtn.addActionListener(e -> searchTicketsDialog());
        analyticsBtn.addActionListener(e -> showAnalytics());
        
        actionsPanel.add(openTicketBtn);
        actionsPanel.add(viewTicketsBtn);
        actionsPanel.add(searchTicketsBtn);
        actionsPanel.add(analyticsBtn);
        
        //assemble main panel
        mainPanel.add(welcomePanel, BorderLayout.NORTH);
        if (isAdmin) {
            mainPanel.add(statsPanel, BorderLayout.CENTER);
        }
        mainPanel.add(actionsPanel, BorderLayout.SOUTH);
        
        getContentPane().add(mainPanel);
    }
    
    private void addStatCard(JPanel panel, String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(color, 2));
        
        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        JLabel valueLabel = new JLabel(value, JLabel.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 24));
        valueLabel.setForeground(color);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        panel.add(card);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new Login();
        }
    }
    
    private void openNewTicketDialog() {
        JDialog dialog = new JDialog(this, "Open New Ticket", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        //ticket types
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Problem Type:"), gbc);
        
        String[] problemTypes = {
            "Internet Connection", "Audio Issues", "Database Error",
            "Software Problem", "Hardware Failure", "Network Issue",
            "Printer Problem", "Email Issue", "Other"
        };
        JComboBox<String> typeCombo = new JComboBox<>(problemTypes);
        gbc.gridx = 1; gbc.gridy = 0;
        panel.add(typeCombo, gbc);
        
        //priority levels
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Priority:"), gbc);
        
        String[] priorities = {"High (1)", "Medium (2)", "Low (3)"};
        JComboBox<String> priorityCombo = new JComboBox<>(priorities);
        gbc.gridx = 1; gbc.gridy = 1;
        panel.add(priorityCombo, gbc);
        
        //location
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Location:"), gbc);
        
        JComboBox<String> locationCombo = new JComboBox<>();
        try {
            ResultSet locations = dao.getAllLocations();
            locationCombo.addItem("Select Location");
            while (locations.next()) {
                locationCombo.addItem(locations.getString("location_name") + 
                                    " - " + locations.getString("building"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        gbc.gridx = 1; gbc.gridy = 2;
        panel.add(locationCombo, gbc);
        
        //departments
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Department:"), gbc);
        
        JComboBox<String> deptCombo = new JComboBox<>();
        try {
            ResultSet depts = dao.getAllDepartments();
            deptCombo.addItem("Select Department");
            while (depts.next()) {
                deptCombo.addItem(depts.getString("dept_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        gbc.gridx = 1; gbc.gridy = 3;
        panel.add(deptCombo, gbc);
        
        //The description
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        panel.add(new JLabel("Description:"), gbc);
        
        JTextArea descArea = new JTextArea(8, 40);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(descArea);
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.BOTH;
        panel.add(scrollPane, gbc);
        
        dialog.add(panel, BorderLayout.CENTER);
        
        //Buttons
        JPanel buttonPanel = new JPanel();
        JButton submitBtn = new JButton("Submit Ticket");
        JButton cancelBtn = new JButton("Cancel");
        
        submitBtn.addActionListener(ae -> {
            String description = descArea.getText().trim();
            String type = (String) typeCombo.getSelectedItem();
            String priorityStr = (String) priorityCombo.getSelectedItem();
            int priority = Integer.parseInt(priorityStr.substring(
                priorityStr.indexOf('(') + 1, priorityStr.indexOf(')')));
            
            if (description.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter a description!", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (locationCombo.getSelectedIndex() == 0) {
                JOptionPane.showMessageDialog(dialog, "Please select a location!", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (deptCombo.getSelectedIndex() == 0) {
                JOptionPane.showMessageDialog(dialog, "Please select a department!", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                //location ID
                ResultSet locations = dao.getAllLocations();
                int locationIndex = locationCombo.getSelectedIndex();
                int locationId = 1;
                for (int i = 0; i <= locationIndex; i++) {
                    if (i == locationIndex) {
                        locationId = locations.getInt("location_id");
                    }
                    locations.next();
                }
                
                // department ID
                ResultSet depts = dao.getAllDepartments();
                int deptIndex = deptCombo.getSelectedIndex();
                int deptId = 1;
                for (int i = 0; i <= deptIndex; i++) {
                    if (i == deptIndex) {
                        deptId = depts.getInt("dept_id");
                    }
                    depts.next();
                }
                
                int ticketId = dao.createTicket(currentUser, description, type, 
                                               priority, locationId, deptId, currentUser);
                
                if (ticketId > 0) {
                    JOptionPane.showMessageDialog(dialog,
                        "Ticket created successfully!\nTicket ID: " + ticketId,
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog,
                        "Failed to create ticket!", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog,
                    "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelBtn.addActionListener(ae -> dialog.dispose());
        
        buttonPanel.add(submitBtn);
        buttonPanel.add(cancelBtn);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setVisible(true);
    }
    
    private void viewUserTickets() {
        try {
            ResultSet rs = dao.getUserTickets(currentUser);
            displayTicketsInDialog(rs, "My Tickets - " + currentUser);
        } catch (SQLException e) {
            showError("Error loading tickets: " + e.getMessage());
        }
    }
    
    private void viewAllTickets() {
        if (!isAdmin) {
            showError("Access denied. Admin privileges required.");
            return;
        }
        
        try {
            ResultSet rs = dao.getAllTickets();
            displayTicketsInDialog(rs, "All Tickets - Administrator View");
        } catch (SQLException e) {
            showError("Error loading tickets: " + e.getMessage());
        }
    }
    
    private void displayTicketsInDialog(ResultSet rs, String title) throws SQLException {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(1000, 500);
        dialog.setLocationRelativeTo(this);
        
        JTable table = new JTable(ticketsJTable.buildTableModel(rs));
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false);
        
        //Color coded
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, 
                    isSelected, hasFocus, row, column);
                
                try {
                    //priority value
                    int priorityCol = -1;
                    for (int i = 0; i < table.getColumnCount(); i++) {
                        if (table.getColumnName(i).toLowerCase().contains("priority")) {
                            priorityCol = i;
                            break;
                        }
                    }
                    
                    if (priorityCol != -1) {
                        String priorityStr = table.getValueAt(row, priorityCol).toString();
                        if (priorityStr.contains("1")) {
                            c.setBackground(new Color(255, 200, 200)); //red = high priority
                        } else if (priorityStr.contains("2")) {
                            c.setBackground(new Color(255, 255, 200)); //yellow = medium
                        } else if (priorityStr.contains("3")) {
                            c.setBackground(new Color(200, 255, 200)); //green = low
                        } else {
                            c.setBackground(Color.WHITE);
                        }
                    }
                    
                    //color for status
                    int statusCol = -1;
                    for (int i = 0; i < table.getColumnCount(); i++) {
                        if (table.getColumnName(i).toLowerCase().contains("status")) {
                            statusCol = i;
                            break;
                        }
                    }
                    
                    if (statusCol != -1) {
                        String status = table.getValueAt(row, statusCol).toString().toLowerCase();
                        if (status.contains("closed")) {
                            c.setBackground(new Color(230, 230, 230)); //Gray = closed
                        } else if (status.contains("progress")) {
                            c.setBackground(new Color(255, 255, 200)); //yellow = in progress
                        }
                    }
                    
                    if (isSelected) {
                        c.setBackground(table.getSelectionBackground());
                        c.setForeground(table.getSelectionForeground());
                    }
                } catch (Exception e) {
                }
                
                return c;
            }
        });
        
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row != -1) {
                        int ticketId = Integer.parseInt(table.getValueAt(row, 0).toString());
                        viewTicketDetails(ticketId);
                    }
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(table);
        dialog.add(scrollPane);
        dialog.setVisible(true);
    }
    
    private void viewTicketDetails(int ticketId) {
        try {
            ResultSet rs = dao.getTicketById(ticketId);
            if (rs.next()) {
                JDialog detailDialog = new JDialog(this, "Ticket Details #" + ticketId, true);
                detailDialog.setSize(600, 500);
                detailDialog.setLocationRelativeTo(this);
                
                JTextArea details = new JTextArea();
                details.setEditable(false);
                details.setFont(new Font("Monospaced", Font.PLAIN, 12));
                
                details.append("=== TICKET DETAILS ===\n");
                details.append("Ticket ID: " + rs.getInt("ticket_id") + "\n");
                details.append("Issued By: " + rs.getString("ticket_issuer") + "\n");
                details.append("Status: " + rs.getString("status") + "\n");
                details.append("Priority: " + rs.getInt("priority") + "\n");
                details.append("Type: " + rs.getString("ticket_type") + "\n");
                details.append("Department: " + rs.getString("dept_name") + "\n");
                details.append("Location: " + rs.getString("location_name") + "\n");
                details.append("Assigned To: " + rs.getString("assigned_to") + "\n");
                details.append("Created: " + rs.getTimestamp("created_date") + "\n");
                if (rs.getTimestamp("resolved_date") != null) {
                    details.append("Resolved: " + rs.getTimestamp("resolved_date") + "\n");
                }
                details.append("\n=== DESCRIPTION ===\n");
                details.append(rs.getString("ticket_description") + "\n");
                
                if (rs.getString("resolution_notes") != null && !rs.getString("resolution_notes").isEmpty()) {
                    details.append("\n=== RESOLUTION NOTES ===\n");
                    details.append(rs.getString("resolution_notes") + "\n");
                }
                
                JScrollPane scrollPane = new JScrollPane(details);
                detailDialog.add(scrollPane);
                detailDialog.setVisible(true);
            }
        } catch (SQLException e) {
            showError("Error loading ticket details: " + e.getMessage());
        }
    }
    
    private void updateTicketDialog() {
        if (!isAdmin) {
            showError("Access denied. Admin privileges required.");
            return;
        }
        
        String ticketIdStr = JOptionPane.showInputDialog(this,
            "Enter Ticket ID to update:",
            "Update Ticket",
            JOptionPane.QUESTION_MESSAGE);
        
        if (ticketIdStr == null || ticketIdStr.trim().isEmpty()) return;
        
        try {
            int ticketId = Integer.parseInt(ticketIdStr);
            ResultSet rs = dao.getTicketById(ticketId);
            
            if (rs.next()) {
                JDialog dialog = new JDialog(this, "Update Ticket #" + ticketId, true);
                dialog.setLayout(new BorderLayout());
                dialog.setSize(600, 500);
                dialog.setLocationRelativeTo(this);
                
                JPanel panel = new JPanel(new GridBagLayout());
                GridBagConstraints gbc = new GridBagConstraints();
                gbc.insets = new Insets(5, 5, 5, 5);
                gbc.fill = GridBagConstraints.HORIZONTAL;
                
                //ticket ID
                gbc.gridx = 0; gbc.gridy = 0;
                panel.add(new JLabel("Ticket ID:"), gbc);
                
                JTextField idField = new JTextField(String.valueOf(ticketId));
                idField.setEditable(false);
                idField.setBackground(new Color(240, 240, 240));
                gbc.gridx = 1; gbc.gridy = 0;
                panel.add(idField, gbc);
                
                //description
                gbc.gridx = 0; gbc.gridy = 1;
                panel.add(new JLabel("Current Description:"), gbc);
                
                JTextArea currentDesc = new JTextArea(rs.getString("ticket_description"), 3, 40);
                currentDesc.setEditable(false);
                currentDesc.setBackground(new Color(240, 240, 240));
                JScrollPane currentScroll = new JScrollPane(currentDesc);
                gbc.gridx = 1; gbc.gridy = 1;
                panel.add(currentScroll, gbc);
                
                //new description
                gbc.gridx = 0; gbc.gridy = 2;
                panel.add(new JLabel("New Description:"), gbc);
                
                JTextArea newDesc = new JTextArea(rs.getString("ticket_description"), 5, 40);
                newDesc.setLineWrap(true);
                newDesc.setWrapStyleWord(true);
                JScrollPane newScroll = new JScrollPane(newDesc);
                gbc.gridx = 1; gbc.gridy = 2;
                panel.add(newScroll, gbc);
                
                //status
                gbc.gridx = 0; gbc.gridy = 3;
                panel.add(new JLabel("Status:"), gbc);
                
                String[] statuses = {"Open", "In Progress", "On Hold", "Closed"};
                JComboBox<String> statusCombo = new JComboBox<>(statuses);
                statusCombo.setSelectedItem(rs.getString("status"));
                gbc.gridx = 1; gbc.gridy = 3;
                panel.add(statusCombo, gbc);
                
                //priority level
                gbc.gridx = 0; gbc.gridy = 4;
                panel.add(new JLabel("Priority:"), gbc);
                
                JSpinner prioritySpinner = new JSpinner(new SpinnerNumberModel(
                    rs.getInt("priority"), 1, 3, 1));
                gbc.gridx = 1; gbc.gridy = 4;
                panel.add(prioritySpinner, gbc);
                
                //assigned to who
                gbc.gridx = 0; gbc.gridy = 5;
                panel.add(new JLabel("Assigned To:"), gbc);
                
                JTextField assignField = new JTextField(
                    rs.getString("assigned_to") != null ? rs.getString("assigned_to") : currentUser, 20);
                gbc.gridx = 1; gbc.gridy = 5;
                panel.add(assignField, gbc);
                
                //notes (if closing)
                gbc.gridx = 0; gbc.gridy = 6;
                panel.add(new JLabel("Resolution Notes:"), gbc);
                
                JTextArea resolutionArea = new JTextArea(4, 40);
                resolutionArea.setLineWrap(true);
                resolutionArea.setWrapStyleWord(true);
                if (rs.getString("resolution_notes") != null) {
                    resolutionArea.setText(rs.getString("resolution_notes"));
                }
                JScrollPane resolutionScroll = new JScrollPane(resolutionArea);
                gbc.gridx = 1; gbc.gridy = 6;
                panel.add(resolutionScroll, gbc);
                //time
                gbc.gridx = 0; gbc.gridy = 7;
                panel.add(new JLabel("Actual Time (minutes):"), gbc);
                
                JSpinner timeSpinner = new JSpinner(new SpinnerNumberModel(
                    rs.getInt("actual_time") > 0 ? rs.getInt("actual_time") : 60, 0, 10000, 30));
                gbc.gridx = 1; gbc.gridy = 7;
                panel.add(timeSpinner, gbc);
                
                dialog.add(panel, BorderLayout.CENTER);
                
                //buttons
                JPanel buttonPanel = new JPanel();
                JButton updateBtn = new JButton("Update Ticket");
                JButton cancelBtn = new JButton("Cancel");
                
                updateBtn.addActionListener(ae -> {
                    boolean success = dao.updateTicketComplete(ticketId,
                        newDesc.getText(),
                        (String) statusCombo.getSelectedItem(),
                        (Integer) prioritySpinner.getValue(),
                        assignField.getText(),
                        resolutionArea.getText(),
                        (Integer) timeSpinner.getValue(),
                        currentUser);
                    
                    if (success) {
                        JOptionPane.showMessageDialog(dialog,
                            "Ticket #" + ticketId + " updated successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                        dialog.dispose();
                    } else {
                        JOptionPane.showMessageDialog(dialog,
                            "Failed to update ticket!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                });
                
                cancelBtn.addActionListener(ae -> dialog.dispose());
                
                buttonPanel.add(updateBtn);
                buttonPanel.add(cancelBtn);
                dialog.add(buttonPanel, BorderLayout.SOUTH);
                
                dialog.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Ticket #" + ticketId + " not found!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Invalid ticket ID format!",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            showError("Database error: " + e.getMessage());
        }
    }
    
    private void deleteTicketDialog() {
        if (!isAdmin) {
            showError("Access denied. Admin privileges required.");
            return;
        }
        
        String ticketIdStr = JOptionPane.showInputDialog(this,
            "Enter Ticket ID to delete:",
            "Delete Ticket",
            JOptionPane.WARNING_MESSAGE);
        
        if (ticketIdStr == null || ticketIdStr.trim().isEmpty()) return;
        
        try {
            int ticketId = Integer.parseInt(ticketIdStr);
            
            //ticket details for confirmation
            ResultSet rs = dao.getTicketById(ticketId);
            if (!rs.next()) {
                JOptionPane.showMessageDialog(this,
                    "Ticket #" + ticketId + " not found!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String message = "Are you sure you want to delete this ticket?\n\n" +
                           "Ticket ID: " + ticketId + "\n" +
                           "Issuer: " + rs.getString("ticket_issuer") + "\n" +
                           "Type: " + rs.getString("ticket_type") + "\n" +
                           "Status: " + rs.getString("status") + "\n" +
                           "Description: " + 
                           (rs.getString("ticket_description").length() > 50 ? 
                            rs.getString("ticket_description").substring(0, 50) + "..." : 
                            rs.getString("ticket_description")) + "\n\n" +
                           "This action cannot be undone!";
            
            int confirm = JOptionPane.showConfirmDialog(this,
                message,
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = dao.deleteTicket(ticketId, currentUser);
                
                if (success) {
                    JOptionPane.showMessageDialog(this,
                        "Ticket #" + ticketId + " deleted successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Failed to delete ticket #" + ticketId + "!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Invalid ticket ID format!",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            showError("Database error: " + e.getMessage());
        }
    }
    
    private void closeTicketDialog() {
        if (!isAdmin) {
            showError("Access denied. Admin privileges required.");
            return;
        }
        
        String ticketIdStr = JOptionPane.showInputDialog(this,
            "Enter Ticket ID to close:",
            "Close Ticket",
            JOptionPane.QUESTION_MESSAGE);
        
        if (ticketIdStr == null || ticketIdStr.trim().isEmpty()) return;
        
        try {
            int ticketId = Integer.parseInt(ticketIdStr);
            
            ResultSet rs = dao.getTicketById(ticketId);
            if (!rs.next()) {
                JOptionPane.showMessageDialog(this,
                    "Ticket #" + ticketId + " not found!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String currentStatus = rs.getString("status");
            if ("Closed".equals(currentStatus)) {
                JOptionPane.showMessageDialog(this,
                    "Ticket #" + ticketId + " is already closed!",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            JDialog closeDialog = new JDialog(this, "Close Ticket #" + ticketId, true);
            closeDialog.setSize(500, 400);
            closeDialog.setLocationRelativeTo(this);
            
            JPanel panel = new JPanel(new BorderLayout(10, 10));
            panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            
            JTextArea descriptionArea = new JTextArea(rs.getString("ticket_description"), 5, 40);
            descriptionArea.setEditable(false);
            descriptionArea.setBackground(new Color(240, 240, 240));
            
            JLabel resolutionLabel = new JLabel("Resolution Notes:");
            JTextArea resolutionArea = new JTextArea(6, 40);
            resolutionArea.setLineWrap(true);
            resolutionArea.setWrapStyleWord(true);
            
            JSpinner timeSpinner = new JSpinner(new SpinnerNumberModel(60, 0, 10000, 30));
            
            panel.add(new JLabel("Ticket Description:"), BorderLayout.NORTH);
            panel.add(new JScrollPane(descriptionArea), BorderLayout.CENTER);
            
            JPanel inputPanel = new JPanel(new GridLayout(3, 2, 5, 5));
            inputPanel.add(resolutionLabel);
            inputPanel.add(new JScrollPane(resolutionArea));
            inputPanel.add(new JLabel("Time Spent (minutes):"));
            inputPanel.add(timeSpinner);
            
            panel.add(inputPanel, BorderLayout.SOUTH);
            
            closeDialog.add(panel, BorderLayout.CENTER);
            
            JPanel buttonPanel = new JPanel();
            JButton closeBtn = new JButton("Close Ticket");
            JButton cancelBtn = new JButton("Cancel");
            
			String description = rs.getString("ticket_description");
			int priority = rs.getInt("priority");
			String assignedTo = rs.getString("assigned_to");
           
			closeBtn.addActionListener(ae -> {
                boolean success = dao.updateTicketComplete(ticketId,
                    description, 
      				"Closed",
        			priority,   
        			assignedTo, 
        			resolutionArea.getText(),
        			(Integer) timeSpinner.getValue(),
        			currentUser);
                
                if (success) {
                    JOptionPane.showMessageDialog(closeDialog,
                        "Ticket #" + ticketId + " closed successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                    closeDialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(closeDialog,
                        "Failed to close ticket!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            });
            
            cancelBtn.addActionListener(ae -> closeDialog.dispose());
            
            buttonPanel.add(closeBtn);
            buttonPanel.add(cancelBtn);
            closeDialog.add(buttonPanel, BorderLayout.SOUTH);
            
            closeDialog.setVisible(true);
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Invalid ticket ID format!",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            showError("Database error: " + e.getMessage());
        }
    }
    
    private void searchTicketsDialog() {
        if (!isAdmin) {
            showError("Access denied. Admin privileges required.");
            return;
        }
        
        JDialog searchDialog = new JDialog(this, "Search Tickets", true);
        searchDialog.setSize(500, 400);
        searchDialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        //keyword searching for tickets
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Search Keyword:"), gbc);
        
        JTextField keywordField = new JTextField(20);
        gbc.gridx = 1; gbc.gridy = 0;
        panel.add(keywordField, gbc);
        
        //status filters
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Status:"), gbc);
        
        String[] statuses = {"All", "Open", "In Progress", "On Hold", "Closed"};
        JComboBox<String> statusCombo = new JComboBox<>(statuses);
        gbc.gridx = 1; gbc.gridy = 1;
        panel.add(statusCombo, gbc);
        
        //type of job filter
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Type:"), gbc);
        
        String[] types = {"All", "Internet Connection", "Audio Issues", "Database Error",
                         "Software Problem", "Hardware Failure", "Network Issue",
                         "Printer Problem", "Email Issue", "Other"};
        JComboBox<String> typeCombo = new JComboBox<>(types);
        gbc.gridx = 1; gbc.gridy = 2;
        panel.add(typeCombo, gbc);
        
        //issuer filter
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Issuer:"), gbc);
        
        JTextField issuerField = new JTextField(20);
        gbc.gridx = 1; gbc.gridy = 3;
        panel.add(issuerField, gbc);
        
        //date
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Start Date (YYYY-MM-DD):"), gbc);
        
        JTextField startDateField = new JTextField(20);
        gbc.gridx = 1; gbc.gridy = 4;
        panel.add(startDateField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("End Date (YYYY-MM-DD):"), gbc);
        
        JTextField endDateField = new JTextField(20);
        gbc.gridx = 1; gbc.gridy = 5;
        panel.add(endDateField, gbc);
        
        searchDialog.add(panel, BorderLayout.CENTER);
        
        //Buttons
        JPanel buttonPanel = new JPanel();
        JButton searchBtn = new JButton("Search");
        JButton clearBtn = new JButton("Clear");
        JButton cancelBtn = new JButton("Cancel");
        
        searchBtn.addActionListener(ae -> {
            String keyword = keywordField.getText().trim();
            String status = (String) statusCombo.getSelectedItem();
            String type = (String) typeCombo.getSelectedItem();
            String issuer = issuerField.getText().trim();
            String startDate = startDateField.getText().trim();
            String endDate = endDateField.getText().trim();
            
            if (status.equals("All")) status = null;
            if (type.equals("All")) type = null;
            if (issuer.isEmpty()) issuer = null;
            if (startDate.isEmpty()) startDate = null;
            if (endDate.isEmpty()) endDate = null;
            
            try {
                ResultSet results = dao.searchTickets(keyword, status, type, 
                                                      startDate, endDate, issuer);
                if (results.isBeforeFirst()) {
                    displayTicketsInDialog(results, "Search Results");
                    searchDialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(searchDialog,
                        "No tickets found matching your criteria.",
                        "No Results",
                        JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (SQLException e) {
                showError("Search error: " + e.getMessage());
            }
        });
        
        clearBtn.addActionListener(ae -> {
            keywordField.setText("");
            statusCombo.setSelectedIndex(0);
            typeCombo.setSelectedIndex(0);
            issuerField.setText("");
            startDateField.setText("");
            endDateField.setText("");
        });
        
        cancelBtn.addActionListener(ae -> searchDialog.dispose());
        
        buttonPanel.add(searchBtn);
        buttonPanel.add(clearBtn);
        buttonPanel.add(cancelBtn);
        searchDialog.add(buttonPanel, BorderLayout.SOUTH);
        
        searchDialog.setVisible(true);
    }
    
    private void viewTicketHistoryDialog() {
        if (!isAdmin) {
            showError("Access denied. Admin privileges required.");
            return;
        }
        
        String ticketIdStr = JOptionPane.showInputDialog(this,
            "Enter Ticket ID to view history:",
            "Ticket History",
            JOptionPane.QUESTION_MESSAGE);
        
        if (ticketIdStr == null || ticketIdStr.trim().isEmpty()) return;
        
        try {
            int ticketId = Integer.parseInt(ticketIdStr);
            ResultSet history = dao.getTicketHistory(ticketId);
            
            JDialog historyDialog = new JDialog(this, "Ticket History #" + ticketId, true);
            historyDialog.setSize(800, 400);
            historyDialog.setLocationRelativeTo(this);
            
            //table history
            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("History ID");
            model.addColumn("Action");
            model.addColumn("Changed By");
            model.addColumn("Notes");
            model.addColumn("Change Date");
            
            while (history.next()) {
                Vector<Object> row = new Vector<>();
                row.add(history.getInt("history_id"));
                row.add(history.getString("action_type"));
                row.add(history.getString("changed_by"));
                row.add(history.getString("notes"));
                row.add(history.getTimestamp("change_date"));
                model.addRow(row);
            }
            
            JTable table = new JTable(model);
            table.setAutoCreateRowSorter(true);
            
            JScrollPane scrollPane = new JScrollPane(table);
            historyDialog.add(scrollPane);
            historyDialog.setVisible(true);
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Invalid ticket ID format!",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            showError("Error loading ticket history: " + e.getMessage());
        }
    }
    
    private void showAnalytics() {
        if (!isAdmin) {
            showError("Access denied. Admin privileges required.");
            return;
        }
        
        try {
            ResultSet rs = dao.getTicketAnalytics();
            if (rs.next()) {
                StringBuilder analytics = new StringBuilder();
                analytics.append("=== TICKET SYSTEM ANALYTICS ===\n\n");
                analytics.append("Total Tickets: ").append(rs.getString("total_tickets")).append("\n");
                analytics.append("Open Tickets: ").append(rs.getString("open_tickets")).append("\n");
                analytics.append("In Progress: ").append(rs.getString("in_progress_tickets")).append("\n");
                analytics.append("Closed Tickets: ").append(rs.getString("closed_tickets")).append("\n");
                analytics.append("Average Resolution Time: ").append(rs.getString("avg_resolution_hours")).append(" hours\n");
                analytics.append("\nPriority Distribution:\n");
                analytics.append("  Priority 1 (High): ").append(rs.getString("priority1_tickets")).append("\n");
                analytics.append("  Priority 2 (Medium): ").append(rs.getString("priority2_tickets")).append("\n");
                analytics.append("  Priority 3 (Low): ").append(rs.getString("priority3_tickets")).append("\n");
                
                JOptionPane.showMessageDialog(this, analytics.toString(), 
                    "System Analytics", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            showError("Error loading analytics: " + e.getMessage());
        }
    }
    
    private void showDepartmentStats() {
        if (!isAdmin) {
            showError("Access denied. Admin privileges required.");
            return;
        }
        
        try {
            ResultSet rs = dao.getDepartmentStats();
            JDialog dialog = new JDialog(this, "Department Statistics", true);
            dialog.setSize(600, 400);
            dialog.setLocationRelativeTo(this);
            
            JTable table = new JTable(ticketsJTable.buildTableModel(rs));
            JScrollPane scrollPane = new JScrollPane(table);
            dialog.add(scrollPane);
            dialog.setVisible(true);
        } catch (SQLException e) {
            showError("Error loading department stats: " + e.getMessage());
        }
    }

    private void showHelp() {
        String helpText = "HELP DESK TICKET SYSTEM - USER GUIDE\n\n" +
                         "1. OPENING A TICKET:\n" +
                         "   - Select 'Tickets > Open New Ticket'\n" +
                         "   - Fill in all required fields\n" +
                         "   - Select appropriate priority (1=High, 3=Low)\n\n" +
                         "2. VIEWING TICKETS:\n" +
                         "   - Users: Can view only their own tickets\n" +
                         "   - Admins: Can view all tickets\n" +
                         "   - Double-click any ticket to view details\n\n" +
                         "3. ADMIN FUNCTIONS:\n" +
                         "   - Update Ticket: Modify ticket details\n" +
                         "   - Delete Ticket: Remove ticket from system\n" +
                         "   - Close Ticket: Mark ticket as resolved\n" +
                         "   - Search Tickets: Advanced search with filters\n" +
                         "   - View system analytics and reports\n\n" +
                         "4. PRIORITY LEVELS:\n" +
                         "   - 1 (High): Critical issues affecting multiple users\n" +
                         "   - 2 (Medium): Important but not critical\n" +
                         "   - 3 (Low): Minor issues or requests\n\n" +
                         "5. TICKET STATUS:\n" +
                         "   - Open: New ticket, not yet assigned\n" +
                         "   - In Progress: Being worked on\n" +
                         "   - On Hold: Waiting for information\n" +
                         "   - Closed: Issue resolved";
        
        JOptionPane.showMessageDialog(this, helpText, "Help Contents", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showAbout() {
        String aboutText = "HELP DESK TICKET SYSTEM v2.0\n\n" +
                          "Developed for IT Support Management\n" +
                          "Features:\n" +
                          "• Complete CRUD operations\n" +
                          "• User role-based access\n" +
                          "• Ticket tracking with history\n" +
                          "• Analytics and reporting\n" +
                          "• Department management\n" +
                          "• Advanced search capabilities\n" +
                          "• Priority-based ticket handling\n\n" +
                          "Database Tables:\n" +
                          "- student411_tickets (Main tickets table)\n" +
                          "- student411_users (User accounts)\n" +
                          "- student411_ticket_history (Audit trail)\n" +
                          "- student411_locations (Physical locations)\n" +
                          "- student411_departments (Department info)\n\n" +
                          "© 2024 Student Project - All Rights Reserved";
        
        JOptionPane.showMessageDialog(this, aboutText, "About", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}