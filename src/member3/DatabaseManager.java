import java.sql.*;

public class DatabaseManager {
    private static final String URL = "jdbc:mysql://localhost:3306/thefilelab?createDatabaseIfNotExist=true";
    private static final String USER = "root";
    private static final String PASS = "";

    private Connection connect() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver not found: " + e.getMessage());
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private void createTableIfNeeded(Connection con) throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS scan_history ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "folder_path VARCHAR(500), "
                + "total_files INT, "
                + "total_folders INT, "
                + "total_size BIGINT, "
                + "total_words BIGINT, "
                + "total_lines BIGINT, "
                + "scan_date VARCHAR(50))";
        try (Statement st = con.createStatement()) {
            st.execute(sql);
        }
    }

    public void saveScan(ScanResult r) throws ReportException {
        String insertSql = "INSERT INTO scan_history "
                + "(folder_path, total_files, total_folders, total_size, total_words, total_lines, scan_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = connect()) {
            createTableIfNeeded(con);
            try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                FolderStats stats = r.getStats();
                ps.setString(1, r.getFolder());
                ps.setInt(2, stats.getFileCount());
                ps.setInt(3, stats.getFolderCount());
                ps.setLong(4, stats.getTotalSize());
                ps.setLong(5, stats.getTotalWords());
                ps.setLong(6, stats.getTotalLines());
                ps.setString(7, r.getScanDate());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new ReportException("db save failed: " + e.getMessage());
        }
    }

    public String getHistory() throws ReportException {
        String querySql = "SELECT id, folder_path, total_files, total_size, scan_date "
                + "FROM scan_history ORDER BY id DESC";
        String out = "id | folder | files | size | date\n";
        try (Connection con = connect()) {
            createTableIfNeeded(con);
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(querySql)) {
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    out += rs.getInt("id") + " | "
                            + rs.getString("folder_path") + " | "
                            + rs.getInt("total_files") + " | "
                            + SizeFormatter.format(rs.getLong("total_size")) + " | "
                            + rs.getString("scan_date") + "\n";
                }
                if (!any) {
                    return "no scan history in database\n";
                }
                return out;
            }
        } catch (SQLException e) {
            throw new ReportException("db read failed: " + e.getMessage());
        }
    }
}

