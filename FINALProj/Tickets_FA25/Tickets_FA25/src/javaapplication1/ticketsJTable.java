package javaapplication1;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Vector;
import javax.swing.table.DefaultTableModel;

public class ticketsJTable {

    public static DefaultTableModel buildTableModel(ResultSet rs) throws SQLException {
        ResultSetMetaData metaData = rs.getMetaData();
        int columnCount = metaData.getColumnCount();

        //column names
        Vector<String> columnNames = new Vector<String>();
        for (int column = 1; column <= columnCount; column++) {
            String columnName = metaData.getColumnName(column);
            //formatting column names
            columnName = formatColumnName(columnName);
            columnNames.add(columnName);
        }

        //data rows
        Vector<Vector<Object>> data = new Vector<Vector<Object>>();
        while (rs.next()) {
            Vector<Object> vector = new Vector<Object>();
            for (int columnIndex = 1; columnIndex <= columnCount; columnIndex++) {
                Object value = rs.getObject(columnIndex);
                //Format columns
                value = formatColumnValue(metaData.getColumnName(columnIndex), value);
                vector.add(value);
            }
            data.add(vector);
        }

        return new DefaultTableModel(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                //cant edit table
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                //return class
                if (data.isEmpty()) {
                    return Object.class;
                }
                Object value = getValueAt(0, columnIndex);
                if (value == null) {
                    return Object.class;
                }
                return value.getClass();
            }
        };
    }
    
    private static String formatColumnName(String columnName) {
        //make it user friendly
        switch (columnName.toLowerCase()) {
            case "ticket_id": return "Ticket ID";
            case "ticket_issuer": return "Issued By";
            case "ticket_description": return "Description";
            case "ticket_type": return "Type";
            case "status": return "Status";
            case "priority": return "Priority";
            case "created_date": return "Created Date";
            case "updated_date": return "Last Updated";
            case "resolved_date": return "Resolved Date";
            case "assigned_to": return "Assigned To";
            case "location_name": return "Location";
            case "dept_name": return "Department";
            case "estimated_time": return "Est. Time (min)";
            case "actual_time": return "Actual Time (min)";
            case "resolution_notes": return "Resolution Notes";
            default: 

            return columnName.replaceAll("_", " ")
                               .replaceAll("\\b(\\w)", String.valueOf(Character.toUpperCase(1)));
        }
    }
    
    private static Object formatColumnValue(String columnName, Object value) {
        if (value == null) {
            return "";
        }
        
        //format column values
        switch (columnName.toLowerCase()) {
            case "priority":
                if (value instanceof Number) {
                    int priority = ((Number) value).intValue();
                    switch (priority) {
                        case 1: return "High (1)";
                        case 2: return "Medium (2)";
                        case 3: return "Low (3)";
                        default: return value;
                    }
                }
                break;
            case "status":
                String status = value.toString();
                switch (status.toLowerCase()) {
                    case "open": return "🟢 Open";
                    case "in progress": return "🟡 In Progress";
                    case "closed": return "🔴 Closed";
                    default: return value;
                }
            case "created_date":
            case "updated_date":
            case "resolved_date":
                if (value instanceof java.sql.Timestamp) {
                    java.sql.Timestamp timestamp = (java.sql.Timestamp) value;
                    return new java.text.SimpleDateFormat("MM/dd/yyyy HH:mm")
                                     .format(new java.util.Date(timestamp.getTime()));
                }
                break;
        }
        
        return value;
    }
}