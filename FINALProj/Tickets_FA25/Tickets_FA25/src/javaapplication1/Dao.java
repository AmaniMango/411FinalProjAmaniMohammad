package javaapplication1;
//import
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Dao {
    static Connection connect = null;
    Statement statement = null;

    private static final String TICKETS_TABLE = "AmaniM_tickets";
    private static final String USERS_TABLE = "AmaniM_users";
    private static final String TICKET_HISTORY_TABLE = "AmaniM_ticket_history";
    private static final String LOCATIONS_TABLE = "AmaniM_locations";
    private static final String DEPARTMENTS_TABLE = "AmaniM_departments";

    public Dao() {}

    public Connection getConnection() {
        try {
            connect = DriverManager.getConnection(
                "jdbc:mysql://www.papademas.net:3307/tickets?autoReconnect=true&useSSL=false&user=fp411&password=411");
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Database Connection Failed: " + e.getMessage());
        }
        return connect;
    }

    public boolean createTables() {
        boolean success = false;
        try {
            statement = getConnection().createStatement();
            
            //departments
            String createDeptTable = "CREATE TABLE IF NOT EXISTS " + DEPARTMENTS_TABLE + " (" +
                    "dept_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "dept_name VARCHAR(50) NOT NULL UNIQUE, " +
                    "manager VARCHAR(50), " +
                    "contact_email VARCHAR(100))";
            statement.executeUpdate(createDeptTable);
            
            //locations
            String createLocationsTable = "CREATE TABLE IF NOT EXISTS " + LOCATIONS_TABLE + " (" +
                    "location_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "location_name VARCHAR(50) NOT NULL, " +
                    "building VARCHAR(50), " +
                    "floor VARCHAR(20), " +
                    "room VARCHAR(20), " +
                    "dept_id INT, " +
                    "FOREIGN KEY (dept_id) REFERENCES " + DEPARTMENTS_TABLE + "(dept_id))";
            statement.executeUpdate(createLocationsTable);
            
            //tickets
            String createTicketsTable = "CREATE TABLE IF NOT EXISTS " + TICKETS_TABLE + " (" +
                    "ticket_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "ticket_issuer VARCHAR(50) NOT NULL, " +
                    "ticket_description TEXT NOT NULL, " +
                    "ticket_type VARCHAR(50), " +
                    "status VARCHAR(20) DEFAULT 'Open', " +
                    "priority INT DEFAULT 3, " +
                    "created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "updated_date TIMESTAMP NULL, " +
                    "resolved_date TIMESTAMP NULL, " +
                    "assigned_to VARCHAR(50), " +
                    "location_id INT, " +
                    "dept_id INT, " +
                    "estimated_time INT, " +
                    "actual_time INT, " +
                    "resolution_notes TEXT)";
            statement.executeUpdate(createTicketsTable);
            
            //Users
            String createUsersTable = "CREATE TABLE IF NOT EXISTS " + USERS_TABLE + " (" +
                    "uid INT AUTO_INCREMENT PRIMARY KEY, " +
                    "uname VARCHAR(50) UNIQUE NOT NULL, " +
                    "upass VARCHAR(100) NOT NULL, " +
                    "admin INT DEFAULT 0, " +
                    "full_name VARCHAR(100), " +
                    "email VARCHAR(100), " +
                    "phone VARCHAR(20), " +
                    "dept_id INT, " +
                    "is_active INT DEFAULT 1, " +
                    "created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
            statement.executeUpdate(createUsersTable);
            
            //Ticket history
            String createHistoryTable = "CREATE TABLE IF NOT EXISTS " + TICKET_HISTORY_TABLE + " (" +
                    "history_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "ticket_id INT NOT NULL, " +
                    "action_type VARCHAR(50) NOT NULL, " +
                    "changed_by VARCHAR(50) NOT NULL, " +
                    "old_value TEXT, " +
                    "new_value TEXT, " +
                    "change_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "notes TEXT)";
            statement.executeUpdate(createHistoryTable);
            
            System.out.println("All tables created successfully!");
            success = true;
            
            insertInitialData();
            
            statement.close();
            
        } catch (Exception e) {
            System.err.println("Error creating tables: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeConnection();
        }
        return success;
    }

    private void insertInitialData() {
        try {
            //departments
            String[] departments = {
                "INSERT IGNORE INTO " + DEPARTMENTS_TABLE + " (dept_name, manager, contact_email) VALUES ('IT Department', 'John Smith', 'it@company.com')",
                "INSERT IGNORE INTO " + DEPARTMENTS_TABLE + " (dept_name, manager, contact_email) VALUES ('Engineering', 'Sarah Johnson', 'engineering@company.com')",
                "INSERT IGNORE INTO " + DEPARTMENTS_TABLE + " (dept_name, manager, contact_email) VALUES ('Administration', 'Mike Wilson', 'admin@company.com')",
                "INSERT IGNORE INTO " + DEPARTMENTS_TABLE + " (dept_name, manager, contact_email) VALUES ('Customer Support', 'Lisa Brown', 'support@company.com')"
            };
            
            //locations
            String[] locations = {
                "INSERT IGNORE INTO " + LOCATIONS_TABLE + " (location_name, building, floor, room, dept_id) VALUES ('Main Server Room', 'Building A', 'Basement', 'B101', 1)",
                "INSERT IGNORE INTO " + LOCATIONS_TABLE + " (location_name, building, floor, room, dept_id) VALUES ('Engineering Lab', 'Building B', '3', '305', 2)",
                "INSERT IGNORE INTO " + LOCATIONS_TABLE + " (location_name, building, floor, room, dept_id) VALUES ('Reception Area', 'Building C', '1', '101', 3)",
                "INSERT IGNORE INTO " + LOCATIONS_TABLE + " (location_name, building, floor, room, dept_id) VALUES ('Conference Room A', 'Building A', '2', '201', 3)"
            };
            
            Statement stmt = getConnection().createStatement();
            
            for (String dept : departments) {
                stmt.executeUpdate(dept);
            }
            
            for (String loc : locations) {
                stmt.executeUpdate(loc);
            }
            
            //add the users in userlist
            addUsers();
            
            stmt.close();
            
        } catch (Exception e) {
            System.err.println("Error inserting initial data: " + e.getMessage());
        }
    }

    public boolean addUsers() {
        boolean success = false;
        try {
            File userFile = new File("./userlist.csv");
            if (!userFile.exists()) {
                createDefaultUserList();
            }
            
            BufferedReader br = new BufferedReader(new FileReader(userFile));
            String line;
            
            PreparedStatement pstmt = getConnection().prepareStatement(
                "INSERT IGNORE INTO " + USERS_TABLE + " (uname, upass, admin, full_name) VALUES (?, ?, ?, ?)");
            
            while ((line = br.readLine()) != null) {
                String[] userData = line.split(",");
                if (userData.length >= 3) {
                    pstmt.setString(1, userData[0].trim());
                    pstmt.setString(2, userData[1].trim());
                    pstmt.setInt(3, Integer.parseInt(userData[2].trim()));
                    pstmt.setString(4, userData[0].trim());
                    pstmt.executeUpdate();
                }
            }
            
            br.close();
            pstmt.close();
            System.out.println("Users added successfully!");
            success = true;
            
        } catch (Exception e) {
            System.err.println("Error adding users: " + e.getMessage());
        }
        return success;
    }
    

//double check if username exists
public boolean usernameExists(String username) {
    boolean exists = false;
    PreparedStatement pstmt = null;
    ResultSet rs = null;
    try {
        String sql = "SELECT COUNT(*) FROM " + USERS_TABLE + " WHERE uname = ?";
        pstmt = getConnection().prepareStatement(sql);
        pstmt.setString(1, username);
        rs = pstmt.executeQuery();
        if (rs.next()) {
            exists = rs.getInt(1) > 0;
        }
    } catch (SQLException e) {
        System.err.println("Error checking username: " + e.getMessage());
    } finally {
        try {
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    return exists;
}

//add a new user
public boolean addNewUser(String username, String password, boolean isAdmin, 
                         String fullName, String email, String phone, int deptId) {
    boolean success = false;
    PreparedStatement pstmt = null;
    try {
        String sql = "INSERT INTO " + USERS_TABLE + 
                    " (uname, upass, admin, full_name, email, phone, dept_id) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        pstmt = getConnection().prepareStatement(sql);
        pstmt.setString(1, username);
        pstmt.setString(2, password);
        pstmt.setInt(3, isAdmin ? 1 : 0);
        pstmt.setString(4, fullName);
        pstmt.setString(5, email);
        pstmt.setString(6, phone);
        pstmt.setInt(7, deptId);
        
        int rows = pstmt.executeUpdate();
        success = rows > 0;
        
        if (success) {
            appendUserToCSV(username, password, isAdmin ? "1" : "0");
        }
        
    } catch (SQLException e) {
        System.err.println("Error adding new user: " + e.getMessage());
    } finally {
        try {
            if (pstmt != null) pstmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    return success;
}

private void appendUserToCSV(String username, String password, String adminFlag) {
    try {
        java.io.FileWriter writer = new java.io.FileWriter("./userlist.csv", true);
        writer.write("\n" + username + "," + password + "," + adminFlag);
        writer.close();
        System.out.println("User added to CSV: " + username);
    } catch (Exception e) {
        System.err.println("Error writing to CSV: " + e.getMessage());
    }
}
//add user
public boolean addSimpleUser(String username, String password, int adminFlag) {
    boolean success = false;
    PreparedStatement pstmt = null;
    try {
        //check if username exists
        String checkSql = "SELECT COUNT(*) FROM " + USERS_TABLE + " WHERE uname = ?";
        pstmt = getConnection().prepareStatement(checkSql);
        pstmt.setString(1, username);
        ResultSet rs = pstmt.executeQuery();
        if (rs.next() && rs.getInt(1) > 0) {
            System.out.println("Username '" + username + "' already exists!");
            return false;
        }
        pstmt.close();
        
        //make new user
        String insertSql = "INSERT INTO " + USERS_TABLE + " (uname, upass, admin) VALUES (?, ?, ?)";
        pstmt = getConnection().prepareStatement(insertSql);
        pstmt.setString(1, username);
        pstmt.setString(2, password);
        pstmt.setInt(3, adminFlag);
        
        int rows = pstmt.executeUpdate();
        success = rows > 0;
        
        if (success) {
            try {
                java.io.FileWriter writer = new java.io.FileWriter("./userlist.csv", true);
                writer.write("\n" + username + "," + password + "," + adminFlag);
                writer.close();
                System.out.println("User added to CSV: " + username);
            } catch (Exception e) {
                System.err.println("Error writing to CSV: " + e.getMessage());
            }
        }
        
    } catch (SQLException e) {
        System.err.println("Error adding user: " + e.getMessage());
    } finally {
        try {
            if (pstmt != null) pstmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    return success;
}
//user password
public boolean updateUserPassword(String username, String newPassword) {
    boolean success = false;
    PreparedStatement pstmt = null;
    try {
        String sql = "UPDATE " + USERS_TABLE + " SET upass = ? WHERE uname = ?";
        pstmt = getConnection().prepareStatement(sql);
        pstmt.setString(1, newPassword);
        pstmt.setString(2, username);
        
        int rows = pstmt.executeUpdate();
        success = rows > 0;
        
    } catch (SQLException e) {
        System.err.println("Error updating password: " + e.getMessage());
    } finally {
        try {
            if (pstmt != null) pstmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    return success;
}

//all users
public ResultSet getAllUsers() {
    ResultSet results = null;
    try {
        String sql = "SELECT * FROM " + USERS_TABLE + " ORDER BY uname";
        statement = getConnection().createStatement();
        results = statement.executeQuery(sql);
    } catch (SQLException e) {
        System.err.println("Error getting all users: " + e.getMessage());
    }
    return results;
}

    private void createDefaultUserList() {
        try {
            FileWriter writer = new FileWriter("./userlist.csv");
            writer.write("admin,admin1,1\n");
            writer.write("Jon ,superpass,0\n");
            writer.write("Timothy,123abc,0\n");
            writer.write("mthomas,yellow,0\n");
            writer.write("Amani Mohammad,411,0\n");
            writer.close();
        } catch (Exception e) {
            System.err.println("Error creating default user list: " + e.getMessage());
        }
    }
//CRUD operations
    public int createTicket(String issuer, String description, String type, int priority, 
                           int locationId, int deptId, String assignedTo) {
        int ticketId = 0;
        PreparedStatement pstmt = null;
        try {
            String sql = "INSERT INTO " + TICKETS_TABLE + 
                        " (ticket_issuer, ticket_description, ticket_type, priority, " +
                        "location_id, dept_id, assigned_to) VALUES (?, ?, ?, ?, ?, ?, ?)";
            
            pstmt = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, issuer);
            pstmt.setString(2, description);
            pstmt.setString(3, type);
            pstmt.setInt(4, priority);
            pstmt.setInt(5, locationId);
            pstmt.setInt(6, deptId);
            pstmt.setString(7, assignedTo);
            
            pstmt.executeUpdate();
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                ticketId = rs.getInt(1);
                addTicketHistory(ticketId, "CREATED", issuer, 
                    "Ticket created with priority " + priority);
            }
            
        } catch (SQLException e) {
            System.err.println("Error creating ticket: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeStatement(pstmt);
        }
        return ticketId;
    }

    public ResultSet getAllTickets() {
        ResultSet results = null;
        try {
            String sql = "SELECT t.*, l.location_name, d.dept_name " +
                        "FROM " + TICKETS_TABLE + " t " +
                        "LEFT JOIN " + LOCATIONS_TABLE + " l ON t.location_id = l.location_id " +
                        "LEFT JOIN " + DEPARTMENTS_TABLE + " d ON t.dept_id = d.dept_id " +
                        "ORDER BY t.priority ASC, t.created_date DESC";
            
            statement = getConnection().createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, 
                                                       ResultSet.CONCUR_READ_ONLY);
            results = statement.executeQuery(sql);
        } catch (SQLException e) {
            System.err.println("Error getting all tickets: " + e.getMessage());
        }
        return results;
    }

    public ResultSet getUserTickets(String username) {
        ResultSet results = null;
        PreparedStatement pstmt = null;
        try {
            String sql = "SELECT t.*, l.location_name, d.dept_name " +
                        "FROM " + TICKETS_TABLE + " t " +
                        "LEFT JOIN " + LOCATIONS_TABLE + " l ON t.location_id = l.location_id " +
                        "LEFT JOIN " + DEPARTMENTS_TABLE + " d ON t.dept_id = d.dept_id " +
                        "WHERE t.ticket_issuer = ? " +
                        "ORDER BY t.created_date DESC";
            
            pstmt = getConnection().prepareStatement(sql);
            pstmt.setString(1, username);
            results = pstmt.executeQuery();
        } catch (SQLException e) {
            System.err.println("Error getting user tickets: " + e.getMessage());
        }
        return results;
    }

    public ResultSet getTicketById(int ticketId) {
        ResultSet results = null;
        PreparedStatement pstmt = null;
        try {
            String sql = "SELECT t.*, l.*, d.dept_name " +
                        "FROM " + TICKETS_TABLE + " t " +
                        "LEFT JOIN " + LOCATIONS_TABLE + " l ON t.location_id = l.location_id " +
                        "LEFT JOIN " + DEPARTMENTS_TABLE + " d ON t.dept_id = d.dept_id " +
                        "WHERE t.ticket_id = ?";
            
            pstmt = getConnection().prepareStatement(sql);
            pstmt.setInt(1, ticketId);
            results = pstmt.executeQuery();
        } catch (SQLException e) {
            System.err.println("Error getting ticket by ID: " + e.getMessage());
        }
        return results;
    }

    public boolean updateTicketComplete(int ticketId, String description, String status, 
                                       int priority, String assignedTo, String resolutionNotes, 
                                       int actualTime, String updatedBy) {
        boolean success = false;
        PreparedStatement pstmt = null;
        try {
            String sql = "UPDATE " + TICKETS_TABLE + " SET " +
                        "ticket_description = ?, status = ?, priority = ?, " +
                        "assigned_to = ?, resolution_notes = ?, actual_time = ?, " +
                        "updated_date = CURRENT_TIMESTAMP " +
                        "WHERE ticket_id = ?";
            
            pstmt = getConnection().prepareStatement(sql);
            pstmt.setString(1, description);
            pstmt.setString(2, status);
            pstmt.setInt(3, priority);
            pstmt.setString(4, assignedTo);
            pstmt.setString(5, resolutionNotes);
            pstmt.setInt(6, actualTime);
            pstmt.setInt(7, ticketId);
            
            int rows = pstmt.executeUpdate();
            success = rows > 0;
            
            if (success) {
                addTicketHistory(ticketId, "UPDATED_COMPLETE", updatedBy, 
                    "Ticket updated with new status: " + status);
            }
            
        } catch (SQLException e) {
            System.err.println("Error updating ticket: " + e.getMessage());
        } finally {
            closeStatement(pstmt);
        }
        return success;
    }

    public boolean deleteTicket(int ticketId, String deletedBy) {
        boolean success = false;
        PreparedStatement pstmt = null;
        try {
            //add to history 
            addTicketHistory(ticketId, "DELETED", deletedBy, "Ticket deleted from system");
            
            String sql = "DELETE FROM " + TICKETS_TABLE + " WHERE ticket_id = ?";
            
            pstmt = getConnection().prepareStatement(sql);
            pstmt.setInt(1, ticketId);
            
            int rows = pstmt.executeUpdate();
            success = rows > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting ticket: " + e.getMessage());
        } finally {
            closeStatement(pstmt);
        }
        return success;
    }


    public ResultSet getTicketHistory(int ticketId) {
        ResultSet results = null;
        PreparedStatement pstmt = null;
        try {
            String sql = "SELECT * FROM " + TICKET_HISTORY_TABLE + 
                        " WHERE ticket_id = ? ORDER BY change_date DESC";
            
            pstmt = getConnection().prepareStatement(sql);
            pstmt.setInt(1, ticketId);
            results = pstmt.executeQuery();
        } catch (SQLException e) {
            System.err.println("Error getting ticket history: " + e.getMessage());
        }
        return results;
    }

    public ResultSet getAllLocations() {
        ResultSet results = null;
        try {
            String sql = "SELECT l.*, d.dept_name FROM " + LOCATIONS_TABLE + " l " +
                        "LEFT JOIN " + DEPARTMENTS_TABLE + " d ON l.dept_id = d.dept_id " +
                        "ORDER BY l.location_name";
            statement = getConnection().createStatement();
            results = statement.executeQuery(sql);
        } catch (SQLException e) {
            System.err.println("Error getting locations: " + e.getMessage());
        }
        return results;
    }

    public ResultSet getAllDepartments() {
        ResultSet results = null;
        try {
            statement = getConnection().createStatement();
            results = statement.executeQuery("SELECT * FROM " + DEPARTMENTS_TABLE + " ORDER BY dept_name");
        } catch (SQLException e) {
            System.err.println("Error getting departments: " + e.getMessage());
        }
        return results;
    }

    public ResultSet getTicketAnalytics() {
        ResultSet results = null;
        try {
            String sql = "SELECT " +
                        "COUNT(*) as total_tickets, " +
                        "SUM(CASE WHEN status = 'Open' THEN 1 ELSE 0 END) as open_tickets, " +
                        "SUM(CASE WHEN status = 'Closed' THEN 1 ELSE 0 END) as closed_tickets, " +
                        "SUM(CASE WHEN priority = 1 THEN 1 ELSE 0 END) as priority1_tickets, " +
                        "SUM(CASE WHEN priority = 2 THEN 1 ELSE 0 END) as priority2_tickets, " +
                        "SUM(CASE WHEN priority = 3 THEN 1 ELSE 0 END) as priority3_tickets " +
                        "FROM " + TICKETS_TABLE;
            
            statement = getConnection().createStatement();
            results = statement.executeQuery(sql);
        } catch (SQLException e) {
            System.err.println("Error getting analytics: " + e.getMessage());
        }
        return results;
    }

    public ResultSet searchTickets(String keyword, String status, String type, 
                                   String startDate, String endDate, String issuer) {
        ResultSet results = null;
        PreparedStatement pstmt = null;
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT t.*, l.location_name, d.dept_name FROM " + TICKETS_TABLE + " t " +
                "LEFT JOIN " + LOCATIONS_TABLE + " l ON t.location_id = l.location_id " +
                "LEFT JOIN " + DEPARTMENTS_TABLE + " d ON t.dept_id = d.dept_id " +
                "WHERE 1=1"
            );
            
            List<Object> params = new ArrayList<>();
            int paramIndex = 1;
            
            if (keyword != null && !keyword.trim().isEmpty()) {
                sql.append(" AND (t.ticket_description LIKE ? OR t.ticket_issuer LIKE ?)");
                params.add("%" + keyword + "%");
                params.add("%" + keyword + "%");
            }
            
            if (status != null && !status.equals("All")) {
                sql.append(" AND t.status = ?");
                params.add(status);
            }
            
            if (type != null && !type.equals("All")) {
                sql.append(" AND t.ticket_type = ?");
                params.add(type);
            }
            
            if (issuer != null && !issuer.trim().isEmpty()) {
                sql.append(" AND t.ticket_issuer = ?");
                params.add(issuer);
            }
            
            if (startDate != null && !startDate.trim().isEmpty()) {
                sql.append(" AND DATE(t.created_date) >= ?");
                params.add(startDate);
            }
            
            if (endDate != null && !endDate.trim().isEmpty()) {
                sql.append(" AND DATE(t.created_date) <= ?");
                params.add(endDate);
            }
            
            sql.append(" ORDER BY t.priority ASC, t.created_date DESC");
            
            pstmt = getConnection().prepareStatement(sql.toString());
            for (Object param : params) {
                pstmt.setObject(paramIndex++, param);
            }
            
            results = pstmt.executeQuery();
        } catch (SQLException e) {
            System.err.println("Error searching tickets: " + e.getMessage());
        }
        return results;
    }

    public ResultSet getDepartmentStats() {
        ResultSet results = null;
        try {
            String sql = "SELECT d.dept_name, " +
                        "COUNT(t.ticket_id) as total_tickets, " +
                        "SUM(CASE WHEN t.status = 'Open' THEN 1 ELSE 0 END) as open_tickets, " +
                        "ROUND(AVG(t.priority), 2) as avg_priority " +
                        "FROM " + DEPARTMENTS_TABLE + " d " +
                        "LEFT JOIN " + TICKETS_TABLE + " t ON d.dept_id = t.dept_id " +
                        "GROUP BY d.dept_id, d.dept_name " +
                        "ORDER BY total_tickets DESC";
            
            statement = getConnection().createStatement();
            results = statement.executeQuery(sql);
        } catch (SQLException e) {
            System.err.println("Error getting department stats: " + e.getMessage());
        }
        return results;
    }

    //helper - add ticket history
    private void addTicketHistory(int ticketId, String actionType, String changedBy, String notes) {
        PreparedStatement pstmt = null;
        try {
            String sql = "INSERT INTO " + TICKET_HISTORY_TABLE + 
                        " (ticket_id, action_type, changed_by, notes) " +
                        "VALUES (?, ?, ?, ?)";
            
            pstmt = getConnection().prepareStatement(sql);
            pstmt.setInt(1, ticketId);
            pstmt.setString(2, actionType);
            pstmt.setString(3, changedBy);
            pstmt.setString(4, notes);
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error adding ticket history: " + e.getMessage());
        } finally {
            closeStatement(pstmt);
        }
    }

    private void closeStatement(PreparedStatement stmt) {
        try {
            if (stmt != null) stmt.close();
        } catch (SQLException e) {
            System.err.println("Error closing statement: " + e.getMessage());
        }
    }
    
    private void closeConnection() {
        try {
            if (connect != null && !connect.isClosed()) {
                connect.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
    
    public void closeResources() {
        try {
            if (statement != null) statement.close();
            closeConnection();
        } catch (SQLException e) {
            System.err.println("Error closing resources: " + e.getMessage());
        }
    }
}