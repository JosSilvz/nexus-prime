import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.function.Consumer;

public class CalendarioPanel extends JPanel {

    private YearMonth mesActual;
    private LocalDate fechaSeleccionada;
    private final LocalDate hoy = LocalDate.now();
    private Consumer<LocalDate> onFechaSeleccionada;

    private JLabel lblMesAnio;
    private JPanel gridPanel;

    // Colores propios del calendario
    private static final Color COL_BG         = UITheme.BG_CARD;
    private static final Color COL_HEADER      = UITheme.BG_PANEL;
    private static final Color COL_DAY_NAME    = UITheme.TEXT_CYAN;
    private static final Color COL_DAY_NORMAL  = UITheme.TEXT_WHITE;
    private static final Color COL_DAY_PAST    = new Color(70, 50, 90);
    private static final Color COL_DAY_TODAY   = UITheme.CYAN;
    private static final Color COL_DAY_SEL_BG  = UITheme.MAGENTA;
    private static final Color COL_DAY_SEL_FG  = Color.WHITE;
    private static final Color COL_NAV_BTN     = UITheme.PURPLE;

    public CalendarioPanel() {
        this(null);
    }

    public CalendarioPanel(Consumer<LocalDate> callback) {
        this.onFechaSeleccionada = callback;
        mesActual = YearMonth.now();
        setLayout(new BorderLayout(0, 4));
        setBackground(COL_BG);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_GLOW, 1),
            new EmptyBorder(8, 8, 8, 8)
        ));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildDayNames(), BorderLayout.CENTER);

        gridPanel = new JPanel(new GridLayout(0, 7, 4, 4));
        gridPanel.setOpaque(false);
        add(gridPanel, BorderLayout.SOUTH);

        renderGrid();
    }

    public void setOnFechaSeleccionada(Consumer<LocalDate> cb) {
        this.onFechaSeleccionada = cb;
    }

    public LocalDate getFechaSeleccionada() { return fechaSeleccionada; }

    /** Devuelve la fecha en formato yyyy-MM-dd */
    public String getFechaFormateada() {
        return fechaSeleccionada != null ? fechaSeleccionada.toString() : "";
    }

    // ── Construcción ─────────────────────────────────────────────────────────

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COL_HEADER);
        header.setBorder(new EmptyBorder(6, 4, 6, 4));

        JButton btnPrev = navButton("◀");
        JButton btnNext = navButton("▶");

        lblMesAnio = new JLabel("", SwingConstants.CENTER);
        lblMesAnio.setFont(UITheme.H3);
        lblMesAnio.setForeground(UITheme.TEXT_CYAN);
        actualizarLabelMes();

        btnPrev.addActionListener(e -> {
            mesActual = mesActual.minusMonths(1);
            actualizarLabelMes();
            renderGrid();
        });
        btnNext.addActionListener(e -> {
            mesActual = mesActual.plusMonths(1);
            actualizarLabelMes();
            renderGrid();
        });

        header.add(btnPrev, BorderLayout.WEST);
        header.add(lblMesAnio, BorderLayout.CENTER);
        header.add(btnNext, BorderLayout.EAST);
        return header;
    }

    private JPanel buildDayNames() {
        String[] dias = {"Lu", "Ma", "Mi", "Ju", "Vi", "Sa", "Do"};
        JPanel p = new JPanel(new GridLayout(1, 7, 4, 0));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(6, 0, 4, 0));
        for (String d : dias) {
            JLabel l = new JLabel(d, SwingConstants.CENTER);
            l.setFont(UITheme.FORM_LABEL);
            l.setForeground(COL_DAY_NAME);
            p.add(l);
        }
        return p;
    }

    private void renderGrid() {
        gridPanel.removeAll();

        LocalDate primerDia = mesActual.atDay(1);
        // Lunes = 1, Domingo = 7 → desplazamiento
        int offset = primerDia.getDayOfWeek().getValue() - 1; // 0=lunes

        // Celdas vacías al inicio
        for (int i = 0; i < offset; i++) {
            gridPanel.add(new JLabel(""));
        }

        int diasEnMes = mesActual.lengthOfMonth();
        for (int dia = 1; dia <= diasEnMes; dia++) {
            LocalDate fecha = mesActual.atDay(dia);
            boolean esPasada = fecha.isBefore(hoy);
            boolean esHoy    = fecha.equals(hoy);
            boolean esSel    = fecha.equals(fechaSeleccionada);

            JButton btn = dayButton(String.valueOf(dia), esPasada, esHoy, esSel);
            if (!esPasada) {
                final LocalDate f = fecha;
                btn.addActionListener(e -> {
                    fechaSeleccionada = f;
                    renderGrid(); // redibujar para resaltar selección
                    if (onFechaSeleccionada != null) onFechaSeleccionada.accept(f);
                });
            }
            gridPanel.add(btn);
        }

        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private JButton dayButton(String text, boolean pasada, boolean hoyFlag, boolean selec) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (selec) {
                    g2.setColor(COL_DAY_SEL_BG);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                } else if (hoyFlag) {
                    g2.setColor(new Color(0, 180, 200, 60));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.setColor(COL_DAY_TODAY);
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setFont(UITheme.SMALL);
        b.setPreferredSize(new Dimension(32, 28));

        if (selec) {
            b.setForeground(COL_DAY_SEL_FG);
        } else if (pasada) {
            b.setForeground(COL_DAY_PAST);
            b.setEnabled(false);
        } else if (hoyFlag) {
            b.setForeground(COL_DAY_TODAY);
        } else {
            b.setForeground(COL_DAY_NORMAL);
        }

        if (!pasada) {
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        return b;
    }

    private JButton navButton(String text) {
        JButton b = new JButton(text);
        b.setFont(UITheme.BUTTON);
        b.setForeground(UITheme.TEXT_CYAN);
        b.setBackground(COL_NAV_BTN);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(4, 10, 4, 10));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(UITheme.PURPLE_DARK); }
            public void mouseExited(MouseEvent e)  { b.setBackground(COL_NAV_BTN); }
        });
        return b;
    }

    private void actualizarLabelMes() {
        String mes = mesActual.getMonth().getDisplayName(TextStyle.FULL, new Locale("es", "CO"));
        mes = mes.substring(0, 1).toUpperCase() + mes.substring(1);
        lblMesAnio.setText(mes + " " + mesActual.getYear());
    }

    // ── Diálogo popup ────────────────────────────────────────────────────────

    /**
     * Muestra el calendario en un diálogo modal y devuelve la fecha elegida,
     * o null si el usuario cerró sin seleccionar.
     */
    public static LocalDate mostrarDialogo(Component parent) {
        final LocalDate[] resultado = {null};

        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(parent),
                "Seleccionar Fecha", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setUndecorated(false);
        dlg.setResizable(false);

        CalendarioPanel cal = new CalendarioPanel();
        cal.setBorder(new EmptyBorder(10, 10, 10, 10));

        JButton btnOk = new JButton("Confirmar");
        btnOk.setFont(UITheme.BUTTON);
        btnOk.setForeground(Color.WHITE);
        btnOk.setBackground(UITheme.MAGENTA);
        btnOk.setFocusPainted(false);
        btnOk.setBorder(new EmptyBorder(8, 20, 8, 20));
        btnOk.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnOk.addActionListener(e -> {
            if (cal.getFechaSeleccionada() != null) {
                resultado[0] = cal.getFechaSeleccionada();
                dlg.dispose();
            } else {
                JOptionPane.showMessageDialog(dlg, "Selecciona una fecha antes de confirmar.");
            }
        });

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(UITheme.BG_CARD);
        footer.add(btnOk);

        dlg.setLayout(new BorderLayout());
        dlg.add(cal, BorderLayout.CENTER);
        dlg.add(footer, BorderLayout.SOUTH);
        dlg.getContentPane().setBackground(UITheme.BG_CARD);
        dlg.pack();
        dlg.setMinimumSize(new Dimension(300, 320));
        dlg.setLocationRelativeTo(parent);
        dlg.setVisible(true);

        return resultado[0];
    }
}
