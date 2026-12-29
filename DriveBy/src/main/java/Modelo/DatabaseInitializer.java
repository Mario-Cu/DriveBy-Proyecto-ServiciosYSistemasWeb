package Modelo;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

/**
 * Prepares everything the app needs to run. If the database is empty, it creates
 * the tables and loads the demo data: WEB-INF/db holds the SQL and WEB-INF/demo
 * the images, named after the username or the post id they belong to.
 */
@WebListener
public class DatabaseInitializer implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        // Folder where the servlets store the uploaded images
        new File(System.getProperty("catalina.base"), "persist/img").mkdirs();

        Connection conn = ConnectionPool.getInstance().getConnection();
        if (conn == null) {
            throw new IllegalStateException("No connection to the database");
        }
        try {
            if (!isEmpty(conn)) {
                return;
            }
            // All or nothing: a failed load must not leave a half-filled database
            conn.setAutoCommit(false);
            runScript(conn, context, "/WEB-INF/db/schema.sql");
            runScript(conn, context, "/WEB-INF/db/data.sql");
            loadImages(conn, context, "USER", "USERNAME", "/WEB-INF/demo/users/");
            loadImages(conn, context, "POST", "ID_POST", "/WEB-INF/demo/posts/");
            conn.commit();
            context.log("DriveBy: demo database created");
        } catch (SQLException | IOException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                e.addSuppressed(ex);
            }
            throw new IllegalStateException("The demo database could not be created", e);
        } finally {
            ConnectionPool.getInstance().freeConnection(conn);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
    }

    private static boolean isEmpty(Connection conn) throws SQLException {
        try (ResultSet tables = conn.getMetaData().getTables(null, "DRIVEBY", "USER", null)) {
            return !tables.next();
        }
    }

    /** Runs a script whose statements end with a semicolon at the end of a line. */
    private static void runScript(Connection conn, ServletContext context, String path) throws SQLException, IOException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(context.getResourceAsStream(path), StandardCharsets.UTF_8));
                Statement statement = conn.createStatement()) {
            StringBuilder sql = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("--")) {
                    continue;
                }
                sql.append(line).append('\n');
                if (line.endsWith(";")) {
                    statement.executeUpdate(sql.substring(0, sql.lastIndexOf(";")));
                    sql.setLength(0);
                }
            }
        }
    }

    private static void loadImages(Connection conn, ServletContext context, String table, String key, String folder)
            throws SQLException, IOException {
        List<String> ids = new ArrayList<>();
        try (Statement statement = conn.createStatement();
                ResultSet result = statement.executeQuery("SELECT " + key + " FROM \"" + table + "\"")) {
            while (result.next()) {
                ids.add(result.getString(1));
            }
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE \"" + table + "\" SET MEDIA=? WHERE " + key + "=?")) {
            for (String id : ids) {
                try (InputStream image = context.getResourceAsStream(folder + id + ".png")) {
                    if (image == null) {
                        throw new IOException("Missing demo image: " + folder + id + ".png");
                    }
                    ps.setBinaryStream(1, image);
                    ps.setString(2, id);
                    ps.executeUpdate();
                }
            }
        }
    }
}
