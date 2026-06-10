import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

private static final String DEFAULT_URL =
        "jdbc:mysql://localhost:3306/smart_campus?serverTimezone=Asia/Kolkata";
private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";
private static final String DRIVER_JAR = "mysql-connector-j-9.7.0.jar";
private static Connection con;
private static URLClassLoader driverLoader;

public static synchronized Connection getConnection() throws SQLException {

if (con != null && !con.isClosed()) {
return con;
}

String url = getSetting("DB_URL", DEFAULT_URL);
String user = getSetting("DB_USER", "root");
String password = getSetting("DB_PASSWORD", "THARUN@05DI");

try {
con = connect(url, user, password);
System.out.println("Database Connected Successfully");
return con;
} catch (SQLException e) {
throw new SQLException(
"Unable to connect to MySQL at " + url + " as user '" + user + "': " +
e.getMessage() + ". Check DB_USER, DB_PASSWORD, and that the " +
"smart_campus database exists.", e);
}

}

private static Connection connect(String url, String user, String password)
throws SQLException {
try {
Class.forName(DRIVER_CLASS);
return DriverManager.getConnection(url, user, password);
} catch (ClassNotFoundException e) {
return connectUsingLocalJar(url, user, password);
}
}

private static Connection connectUsingLocalJar(
String url, String user, String password) throws SQLException {
try {
Path projectDirectory = Path.of(
DBConnection.class.getProtectionDomain().getCodeSource().getLocation().toURI());
Path driverJar = projectDirectory.resolve(DRIVER_JAR);

if (!Files.isRegularFile(driverJar)) {
throw new SQLException("MySQL JDBC driver not found at " + driverJar);
}

URL driverUrl = driverJar.toUri().toURL();
driverLoader = new URLClassLoader(
new URL[] {driverUrl}, DBConnection.class.getClassLoader());
Driver driver = (Driver) Class.forName(
DRIVER_CLASS, true, driverLoader).getDeclaredConstructor().newInstance();

Properties properties = new Properties();
properties.setProperty("user", user);
properties.setProperty("password", password);
Connection connection = driver.connect(url, properties);

if (connection == null) {
throw new SQLException("MySQL driver did not accept the JDBC URL: " + url);
}

return connection;
} catch (SQLException e) {
throw e;
} catch (Exception e) {
throw new SQLException(
"Could not load " + DRIVER_JAR + " from the project directory.", e);
}
}

private static String getSetting(String name, String defaultValue) {
String value = System.getProperty(name);
if (value == null || value.isBlank()) {
value = System.getenv(name);
}

return value == null || value.isBlank() ? defaultValue : value;
}
}
