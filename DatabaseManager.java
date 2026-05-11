import java.sql.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Gestor de base de datos SQLite embebida.
 * Maneja usuarios (registro/login) y citas médicas.
 * No requiere instalación externa: el .jar de SQLite se incluye en lib/.
 */
public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:nexusprime.db";
    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            initTables();
        } catch (Exception e) {
            throw new RuntimeException("No se pudo iniciar la base de datos: " + e.getMessage(), e);
        }
    }

    /** Singleton */
    public static DatabaseManager getInstance() {
        if (instance == null) instance = new DatabaseManager();
        return instance;
    }

    public Connection getConnection() { return connection; }

    // ── Creación de tablas ──────────────────────────────────────────────────────

    private void initTables() throws SQLException {
    try (Statement st = connection.createStatement()) {
        // Tabla de usuarios del sistema (login)
        st.execute("""
            CREATE TABLE IF NOT EXISTS usuarios (
                id       INTEGER PRIMARY KEY AUTOINCREMENT,
                usuario  TEXT    NOT NULL UNIQUE,
                password TEXT    NOT NULL,
                rol      TEXT    NOT NULL DEFAULT 'usuario'
            )
        """);

        // Tabla de pacientes
        st.execute("""
            CREATE TABLE IF NOT EXISTS pacientes (
                id         INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre     TEXT    NOT NULL,
                documento  INTEGER NOT NULL UNIQUE,
                email      TEXT
            )
        """);

        // Tabla de citas
        st.execute("""
            CREATE TABLE IF NOT EXISTS citas (
                id           INTEGER PRIMARY KEY AUTOINCREMENT,
                paciente_id  INTEGER NOT NULL,
                usuario_id   INTEGER NOT NULL DEFAULT 1,
                tipo_cita    TEXT    NOT NULL,
                fecha        TEXT    NOT NULL,
                hora         TEXT    NOT NULL DEFAULT '08:00',
                estado       TEXT    NOT NULL DEFAULT 'activa',
                FOREIGN KEY (paciente_id) REFERENCES pacientes(id),
                FOREIGN KEY (usuario_id)  REFERENCES usuarios(id)
            )
        """);
    }


            // Usuarios por defecto (solo si la tabla está vacía)
            //ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM usuarios");
            //if (rs.next() && rs.getInt(1) == 0) {
                //seedDefaultUsers();
            //}
        }
    

    private void seedDefaultUsers() throws SQLException {
    // Sin usuarios por defecto
}
    

    // ── Autenticación ────────────────────────────────────────────────────────────

    /** Verifica credenciales. Devuelve el rol si es válido, null si no. */
    public String login(String usuario, String password) {
    String sql = "SELECT rol FROM usuarios WHERE usuario = ? AND password = ?";
    try (PreparedStatement ps = connection.prepareStatement(sql)) {
        ps.setString(1, usuario);
        ps.setString(2, hashPassword(password));
        ResultSet rs = ps.executeQuery();
        if (rs.next()) return rs.getString("rol");
    } catch (SQLException e) { e.printStackTrace(); }
    return null;
}

/** Devuelve el ID del usuario logueado. */
public int getUsuarioId(String usuario) {
    try (PreparedStatement ps = connection.prepareStatement(
            "SELECT id FROM usuarios WHERE usuario = ?")) {
        ps.setString(1, usuario);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) return rs.getInt("id");
    } catch (SQLException e) { e.printStackTrace(); }
    return -1;
}

    /** Registra un nuevo usuario. Devuelve true si fue exitoso. */
    public boolean registrarUsuario(String usuario, String password, String rol) {
        String sql = "INSERT INTO usuarios (usuario, password, rol) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, hashPassword(password));
            ps.setString(3, rol);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false; // UNIQUE constraint → usuario ya existe
        }
    }

    public boolean usuarioExiste(String usuario) {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT 1 FROM usuarios WHERE usuario = ?")) {
            ps.setString(1, usuario);
            return ps.executeQuery().next();
        } catch (SQLException e) { return false; }
    }

    // ── Pacientes ────────────────────────────────────────────────────────────────

    public int upsertPaciente(String nombre, int documento, String email) {
        try {
            // Intentar insertar
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO pacientes (nombre, documento, email) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, nombre);
                ps.setInt(2, documento);
                ps.setString(3, email);
                ps.executeUpdate();
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            // Ya existe → buscar id
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT id FROM pacientes WHERE documento = ?")) {
                ps.setInt(1, documento);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return rs.getInt("id");
            } catch (SQLException ex) { ex.printStackTrace(); }
        }
        return -1;
    }

    // ── Citas ────────────────────────────────────────────────────────────────────

    public boolean agendarCita(int pacienteId, int usuarioId, String tipoCita, String fecha, String hora) {
    String sql = "INSERT INTO citas (paciente_id, usuario_id, tipo_cita, fecha, hora) VALUES (?, ?, ?, ?, ?)";
    try (PreparedStatement ps = connection.prepareStatement(sql)) {
        ps.setInt(1, pacienteId);
        ps.setInt(2, usuarioId);
        ps.setString(3, tipoCita);
        ps.setString(4, fecha);
        ps.setString(5, hora);
        ps.executeUpdate();
        return true;
    } catch (SQLException e) { e.printStackTrace(); return false; }
}

    public boolean cancelarCita(int citaId) {
        try (PreparedStatement ps = connection.prepareStatement(
                "UPDATE citas SET estado = 'cancelada' WHERE id = ?")) {
            ps.setInt(1, citaId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    /** Devuelve todas las citas activas con datos del paciente. */
    public ResultSet obtenerCitasActivas() throws SQLException {
        String sql = """
            SELECT c.id, p.nombre, p.documento, c.tipo_cita, c.fecha, c.hora, c.estado
            FROM citas c
            JOIN pacientes p ON c.paciente_id = p.id
            WHERE c.estado = 'activa'
            ORDER BY c.fecha, c.hora
        """;
        return connection.createStatement().executeQuery(sql);
    }

    /** Devuelve todas las citas (activas + canceladas). */
    public ResultSet obtenerTodasCitas() throws SQLException {
        String sql = """
            SELECT c.id, p.nombre, p.documento, c.tipo_cita, c.fecha, c.hora, c.estado
            FROM citas c
            JOIN pacientes p ON c.paciente_id = p.id
            ORDER BY c.fecha DESC, c.hora DESC
        """;
        return connection.createStatement().executeQuery(sql);
    }

    public ResultSet obtenerCitasActivasDeUsuario(int usuarioId) throws SQLException {
    String sql = """
        SELECT c.id, p.nombre, p.documento, c.tipo_cita, c.fecha, c.hora, c.estado
        FROM citas c
        JOIN pacientes p ON c.paciente_id = p.id
        WHERE c.estado = 'activa' AND c.usuario_id = ?
        ORDER BY c.fecha, c.hora
    """;
    PreparedStatement ps = connection.prepareStatement(sql);
    ps.setInt(1, usuarioId);
    return ps.executeQuery();
}

/** Todas las citas (activas + canceladas) solo del usuario logueado. */
public ResultSet obtenerTodasCitasDeUsuario(int usuarioId) throws SQLException {
    String sql = """
        SELECT c.id, p.nombre, p.documento, c.tipo_cita, c.fecha, c.hora, c.estado
        FROM citas c
        JOIN pacientes p ON c.paciente_id = p.id
        WHERE c.usuario_id = ?
        ORDER BY c.fecha DESC, c.hora DESC
    """;
    PreparedStatement ps = connection.prepareStatement(sql);
    ps.setInt(1, usuarioId);
    return ps.executeQuery();
}

    public ResultSet buscarCitasPorDocumento(int documento) throws SQLException {
        String sql = """
            SELECT c.id, p.nombre, p.documento, c.tipo_cita, c.fecha, c.hora, c.estado
            FROM citas c
            JOIN pacientes p ON c.paciente_id = p.id
            WHERE p.documento = ? AND c.estado = 'activa'
            ORDER BY c.fecha
        """;
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setInt(1, documento);
        return ps.executeQuery();
    }

    // ── Utilidades ────────────────────────────────────────────────────────────────

    /** SHA-256 simple para contraseñas. */
    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (Exception e) {
            return password; // fallback (no debería ocurrir)
        }
    }

    public void close() {
        try { if (connection != null) connection.close(); }
        catch (SQLException e) { e.printStackTrace(); }
    }
}
