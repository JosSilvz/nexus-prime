import java.awt.*;


public final class UITheme {

    // ── Colores principales ────────────────────────────────────────────────────
    // Fondo oscuro (como el logo)
    public static final Color BG_DARK        = new Color(10, 5, 18);       // Negro profundo
    public static final Color BG_PANEL       = new Color(22, 12, 38);      // Púrpura muy oscuro
    public static final Color BG_CARD        = new Color(30, 18, 50);      // Card oscuro
    public static final Color BG_LIGHT       = new Color(245, 245, 250);   // Blanco para paneles claros

    // Acentos neón (tomados del logo)
    public static final Color CYAN           = new Color(0, 210, 230);     // Cyan eléctrico
    public static final Color MAGENTA        = new Color(200, 0, 180);     // Magenta vibrante
    public static final Color PURPLE         = new Color(120, 0, 160);     // Púrpura medio
    public static final Color PURPLE_DARK    = new Color(78, 0, 100);      // Púrpura oscuro

    // Gradiente sidebar
    public static final Color SIDEBAR_TOP    = new Color(15, 5, 30);
    public static final Color SIDEBAR_BTN    = new Color(40, 10, 65);
    public static final Color SIDEBAR_HOVER  = new Color(60, 0, 100);

    // Textos
    public static final Color TEXT_WHITE     = Color.WHITE;
    public static final Color TEXT_DARK      = new Color(20, 20, 30);
    public static final Color TEXT_MUTED     = new Color(140, 120, 160);
    public static final Color TEXT_CYAN      = new Color(0, 200, 220);
    public static final Color TEXT_MAGENTA   = new Color(220, 0, 200);

    // Bordes / líneas
    public static final Color FIELD_LINE     = new Color(80, 40, 120);
    public static final Color BORDER_GLOW    = new Color(120, 0, 160, 180);
    public static final Color BORDER_CYAN    = new Color(0, 200, 220, 150);

    // Estado de citas
    public static final Color STATUS_ACTIVE  = new Color(0, 200, 100);
    public static final Color STATUS_CANCEL  = new Color(220, 50, 50);

    // ── Tipografías ───────────────────────────────────────────────────────────
    public static final Font H1           = new Font("SansSerif", Font.BOLD, 28);
    public static final Font H2           = new Font("SansSerif", Font.BOLD, 20);
    public static final Font H3           = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FORM_LABEL   = new Font("SansSerif", Font.BOLD, 13);
    public static final Font INPUT        = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BUTTON       = new Font("SansSerif", Font.BOLD, 13);
    public static final Font PLACEHOLDER  = new Font("SansSerif", Font.ITALIC, 13);
    public static final Font SMALL        = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font MONO         = new Font("Monospaced", Font.PLAIN, 13);

    private UITheme() {}
}
