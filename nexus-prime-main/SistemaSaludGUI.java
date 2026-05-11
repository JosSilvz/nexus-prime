import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;


public class SistemaSaludGUI extends JFrame {

    private final String usuarioActual;
    private final String rolActual;
    private final int usuarioId;

    // Campos del formulario
    private PlaceholderTextField nombreField, documentoField, emailField, tipoCitaField;
    private JTextField fechaCitaField;
    private JComboBox<String> horaCombo;

    // Tabla de citas
    private DefaultTableModel tableModel;
    private JTable tablaCitas;

    // Fecha seleccionada desde el calendario
    private LocalDate fechaSeleccionada;

    private static final DateTimeFormatter FMT_DISPLAY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public SistemaSaludGUI(String usuario, String rol) {
    this.usuarioActual = usuario;
    this.rolActual     = rol;
    this.usuarioId     = DatabaseManager.getInstance().getUsuarioId(usuario);

        setTitle("NexusPrime — Gestión de Citas | " + usuario);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 680);
        setMinimumSize(new Dimension(950, 580));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BG_DARK);

        add(buildSidebar(), BorderLayout.WEST);
        add(buildMainArea(), BorderLayout.CENTER);

        cargarCitas();
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, UITheme.SIDEBAR_TOP,
                        0, getHeight(), UITheme.BG_DARK);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(24, 14, 24, 14));

        // Logo + brand
        JLabel logo = new JLabel(loadLogo(160, 120));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.CENTER, 2, 0));
        brand.setOpaque(false);
        JLabel n1 = new JLabel("NEXUS"); n1.setFont(UITheme.H3); n1.setForeground(UITheme.CYAN);
        JLabel n2 = new JLabel("PRIME"); n2.setFont(UITheme.H3); n2.setForeground(UITheme.MAGENTA);
        brand.add(n1); brand.add(n2);
        brand.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Usuario logueado
        JLabel lblUser = new JLabel("@" + usuarioActual);
        lblUser.setFont(UITheme.SMALL);
        lblUser.setForeground(UITheme.TEXT_MUTED);
        lblUser.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblRol = new JLabel("[" + rolActual + "]");
        lblRol.setFont(UITheme.SMALL.deriveFont(Font.ITALIC));
        lblRol.setForeground(new Color(0, 180, 200, 160));
        lblRol.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Separador
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(80, 40, 120, 100));
        sep.setMaximumSize(new Dimension(200, 1));

        // Botones de navegación
        JButton btnTodas     = sidebarButton("📋  Todas las citas",   false);
        JButton btnActivas   = sidebarButton("✅  Citas activas",      false);
        JButton btnInfo      = sidebarButton("ℹ️  Información",         false);

        btnTodas.addActionListener(e -> cargarTodasCitas());
        btnActivas.addActionListener(e -> cargarCitas());
        btnInfo.addActionListener(e -> mostrarInfo());

        // Botón salir (al fondo)
        JButton btnSalir = sidebarButton("🚪  Cerrar sesión", true);
        btnSalir.addActionListener(e -> {
            int opt = JOptionPane.showConfirmDialog(this,
                    "¿Deseas cerrar sesión?", "Cerrar sesión",
                    JOptionPane.YES_NO_OPTION);
            if (opt == JOptionPane.YES_OPTION) {
                new NexusPrime().setVisible(true);
                dispose();
            }
        });

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(lblUser);
        sidebar.add(Box.createVerticalStrut(2));
        sidebar.add(lblRol);
        sidebar.add(Box.createVerticalStrut(16));
        sidebar.add(sep);
        sidebar.add(Box.createVerticalStrut(16));
        sidebar.add(btnTodas);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(btnActivas);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(btnInfo);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnSalir);

        return sidebar;
    }

    // ── Área principal ────────────────────────────────────────────────────────

    private JPanel buildMainArea() {
        JPanel main = new JPanel(new BorderLayout(0, 0));
        main.setBackground(UITheme.BG_DARK);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.BG_PANEL);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));
        JLabel titulo = new JLabel("Gestión de Citas Médicas");
        titulo.setFont(UITheme.H2);
        titulo.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Agenda, consulta y gestiona las citas del sistema");
        sub.setFont(UITheme.SMALL);
        sub.setForeground(UITheme.TEXT_MUTED);
        JPanel headerText = new JPanel(new GridLayout(2, 1, 0, 2));
        headerText.setOpaque(false);
        headerText.add(titulo);
        headerText.add(sub);
        header.add(headerText, BorderLayout.WEST);

        // Contenido: formulario arriba, tabla abajo
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(UITheme.BG_DARK);
        content.setBorder(new EmptyBorder(16, 16, 16, 16));

        content.add(buildFormPanel(), BorderLayout.NORTH);
        content.add(buildTablePanel(), BorderLayout.CENTER);

        main.add(header, BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);
        return main;
    }

    // ── Formulario ────────────────────────────────────────────────────────────

    private JPanel buildFormPanel() {
        JPanel card = darkCard();
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.FIELD_LINE, 1),
            new EmptyBorder(16, 20, 16, 20)
        ));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 6, 4, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;

        // Fila 0: Nombre | Documento | Email
        addFormField(card, gc, "Nombre del paciente", 0, 0);
        nombreField = placeholderField("Ej: María García");
        addField(card, gc, nombreField, 0, 1);

        addFormField(card, gc, "Documento", 1, 0);
        documentoField = placeholderField("Número de documento");
        addField(card, gc, documentoField, 1, 1);

        addFormField(card, gc, "Email (opcional)", 2, 0);
        emailField = placeholderField("correo@ejemplo.com");
        addField(card, gc, emailField, 2, 1);

        // Fila 1: Tipo de cita | Fecha | Hora
        addFormField(card, gc, "Tipo de cita", 0, 2);
        tipoCitaField = placeholderField("Ej: Medicina general");
        addField(card, gc, tipoCitaField, 0, 3);

        addFormField(card, gc, "Fecha", 1, 2);
        JPanel fechaRow = buildFechaRow();
        gc.gridx = 1; gc.gridy = 3; gc.weightx = 1;
        card.add(fechaRow, gc);

        addFormField(card, gc, "Hora", 2, 2);
        String[] horas = {"07:00","07:30","08:00","08:30","09:00","09:30",
                           "10:00","10:30","11:00","11:30","12:00","14:00",
                           "14:30","15:00","15:30","16:00","16:30","17:00"};
        horaCombo = new JComboBox<>(horas);
        horaCombo.setBackground(UITheme.BG_CARD);
        horaCombo.setForeground(UITheme.TEXT_WHITE);
        horaCombo.setFont(UITheme.INPUT);
        gc.gridx = 2; gc.gridy = 3; gc.weightx = 1;
        card.add(horaCombo, gc);

        // Botones de acción
        gc.gridx = 0; gc.gridy = 4; gc.gridwidth = 3;
        gc.insets = new Insets(14, 6, 4, 6);
        card.add(buildActionButtons(), gc);

        return card;
    }

    private JPanel buildFechaRow() {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setOpaque(false);

        fechaCitaField = new JTextField("Selecciona una fecha");
        fechaCitaField.setEditable(false);
        fechaCitaField.setBackground(UITheme.BG_CARD);
        fechaCitaField.setForeground(UITheme.TEXT_MUTED);
        fechaCitaField.setFont(UITheme.INPUT);
        fechaCitaField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.FIELD_LINE),
            new EmptyBorder(6, 8, 6, 8)
        ));

        JButton btnCal = new JButton("📅");
        btnCal.setFont(new Font("SansSerif", Font.PLAIN, 16));
        btnCal.setBackground(UITheme.PURPLE);
        btnCal.setForeground(Color.WHITE);
        btnCal.setFocusPainted(false);
        btnCal.setBorder(new EmptyBorder(6, 10, 6, 10));
        btnCal.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCal.setToolTipText("Abrir calendario");
        btnCal.addActionListener(e -> abrirCalendario());
        btnCal.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnCal.setBackground(UITheme.MAGENTA); }
            public void mouseExited(MouseEvent e)  { btnCal.setBackground(UITheme.PURPLE); }
        });

        row.add(fechaCitaField, BorderLayout.CENTER);
        row.add(btnCal, BorderLayout.EAST);
        return row;
    }

    private void abrirCalendario() {
        LocalDate fecha = CalendarioPanel.mostrarDialogo(this);
        if (fecha != null) {
            fechaSeleccionada = fecha;
            fechaCitaField.setText(fecha.format(FMT_DISPLAY));
            fechaCitaField.setForeground(UITheme.TEXT_WHITE);
        }
    }

    private JPanel buildActionButtons() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        p.setOpaque(false);

        JButton btnAgendar  = actionButton("✚  Agendar Cita",   UITheme.MAGENTA, UITheme.PURPLE);
        JButton btnCancelar = actionButton("✖  Cancelar Cita",  UITheme.BG_CARD, UITheme.SIDEBAR_HOVER);
        JButton btnLimpiar  = actionButton("↺  Limpiar",         UITheme.BG_CARD, UITheme.BG_PANEL);

        btnCancelar.setForeground(new Color(220, 80, 80));
        btnLimpiar.setForeground(UITheme.TEXT_MUTED);

        btnAgendar.addActionListener(e -> agendarCita());
        btnCancelar.addActionListener(e -> cancelarCitaSeleccionada());
        btnLimpiar.addActionListener(e -> limpiarCampos());

        p.add(btnAgendar);
        p.add(btnCancelar);
        p.add(btnLimpiar);
        return p;
    }

    // ── Tabla de citas ────────────────────────────────────────────────────────

    private JPanel buildTablePanel() {
        JPanel card = darkCard();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.FIELD_LINE, 1),
            new EmptyBorder(12, 16, 12, 16)
        ));

        JLabel lbl = new JLabel("Citas registradas");
        lbl.setFont(UITheme.H3);
        lbl.setForeground(UITheme.TEXT_CYAN);
        lbl.setBorder(new EmptyBorder(0, 0, 10, 0));

        String[] cols = {"ID", "Paciente", "Documento", "Tipo de Cita", "Fecha", "Hora", "Estado"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tablaCitas = new JTable(tableModel);
        tablaCitas.setBackground(UITheme.BG_CARD);
        tablaCitas.setForeground(UITheme.TEXT_WHITE);
        tablaCitas.setFont(UITheme.INPUT);
        tablaCitas.setRowHeight(30);
        tablaCitas.setShowGrid(false);
        tablaCitas.setIntercellSpacing(new Dimension(0, 0));
        tablaCitas.setSelectionBackground(new Color(80, 0, 120, 180));
        tablaCitas.setSelectionForeground(Color.WHITE);
        tablaCitas.setFocusable(false);

        // Header de tabla
        JTableHeader th = tablaCitas.getTableHeader();
        th.setBackground(UITheme.BG_PANEL);
        th.setForeground(UITheme.TEXT_CYAN);
        th.setFont(UITheme.FORM_LABEL);
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.FIELD_LINE));

        // Columna ID angosta
        tablaCitas.getColumnModel().getColumn(0).setMaxWidth(50);
        tablaCitas.getColumnModel().getColumn(0).setPreferredWidth(40);

        // Renderer para estado (colores)
        tablaCitas.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setHorizontalAlignment(CENTER);
                String val = v != null ? v.toString() : "";
                if ("activa".equalsIgnoreCase(val)) {
                    setForeground(UITheme.STATUS_ACTIVE);
                } else {
                    setForeground(UITheme.STATUS_CANCEL);
                }
                setBackground(sel ? new Color(80, 0, 120, 180) : UITheme.BG_CARD);
                setFont(UITheme.FORM_LABEL);
                return this;
            }
        });

        // Fila alternada
        tablaCitas.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setForeground(UITheme.TEXT_WHITE);
                if (sel) {
                    setBackground(new Color(80, 0, 120, 180));
                } else {
                    setBackground(row % 2 == 0 ? UITheme.BG_CARD : UITheme.BG_PANEL);
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return this;
            }
        });
        // El renderer de estado sobreescribe la col 6
        tablaCitas.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setHorizontalAlignment(CENTER);
                String val = v != null ? v.toString() : "";
                setForeground("activa".equalsIgnoreCase(val) ? UITheme.STATUS_ACTIVE : UITheme.STATUS_CANCEL);
                setBackground(sel ? new Color(80,0,120,180) : (row%2==0?UITheme.BG_CARD:UITheme.BG_PANEL));
                setFont(UITheme.FORM_LABEL);
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(tablaCitas);
        scroll.setBackground(UITheme.BG_CARD);
        scroll.getViewport().setBackground(UITheme.BG_CARD);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        card.add(lbl,    BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    // ── Lógica de negocio ─────────────────────────────────────────────────────

    private void agendarCita() {
        String nombre   = nombreField.getText().trim();
        String docStr   = documentoField.getText().trim();
        String email    = emailField.getText().trim();
        String tipoCita = tipoCitaField.getText().trim();
        String hora     = (String) horaCombo.getSelectedItem();

        if (nombre.isEmpty() || docStr.isEmpty() || tipoCita.isEmpty() || fechaSeleccionada == null) {
            mostrarError("Completa los campos obligatorios: Nombre, Documento, Tipo de Cita y Fecha.");
            return;
        }

        int documento;
        try { documento = Integer.parseInt(docStr); }
        catch (NumberFormatException ex) { mostrarError("El documento debe ser numérico."); return; }

        if (fechaSeleccionada.isBefore(LocalDate.now())) {
            mostrarError("No puedes agendar citas en fechas pasadas.");
            return;
        }

        DatabaseManager db = DatabaseManager.getInstance();
        int pacienteId = db.upsertPaciente(nombre, documento, email.isEmpty() ? null : email);
        if (pacienteId == -1) { mostrarError("Error al registrar el paciente."); return; }

        boolean ok = db.agendarCita(pacienteId, usuarioId, tipoCita, fechaSeleccionada.toString(), hora);
        if (ok) {
            mostrarExito("✓ Cita agendada correctamente para " + nombre +
                         "\nFecha: " + fechaSeleccionada.format(FMT_DISPLAY) + " a las " + hora);
            limpiarCampos();
            cargarCitas();
        } else {
            mostrarError("No se pudo agendar la cita. Intenta de nuevo.");
        }
    }

    private void cancelarCitaSeleccionada() {
        int row = tablaCitas.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                "Selecciona una cita de la tabla para cancelar.", "Sin selección",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int citaId = (int) tableModel.getValueAt(row, 0);
        String nombre = (String) tableModel.getValueAt(row, 1);
        String estado = (String) tableModel.getValueAt(row, 6);

        if ("cancelada".equalsIgnoreCase(estado)) {
            mostrarError("Esta cita ya está cancelada.");
            return;
        }

        int conf = JOptionPane.showConfirmDialog(this,
                "¿Cancelar la cita de " + nombre + "?",
                "Confirmar cancelación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (conf == JOptionPane.YES_OPTION) {
            if (DatabaseManager.getInstance().cancelarCita(citaId)) {
                cargarTodasCitas();
            }
        }
    }

    private void cargarCitas() {
        tableModel.setRowCount(0);
        try {
            ResultSet rs = DatabaseManager.getInstance().obtenerCitasActivasDeUsuario(usuarioId);
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getInt("documento"),
                    rs.getString("tipo_cita"),
                    formatFecha(rs.getString("fecha")),
                    rs.getString("hora"),
                    rs.getString("estado")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void cargarTodasCitas() {
        tableModel.setRowCount(0);
        try {
            ResultSet rs = DatabaseManager.getInstance().obtenerTodasCitasDeUsuario(usuarioId);
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getInt("documento"),
                    rs.getString("tipo_cita"),
                    formatFecha(rs.getString("fecha")),
                    rs.getString("hora"),
                    rs.getString("estado")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private String formatFecha(String isoFecha) {
        try {
            return LocalDate.parse(isoFecha).format(FMT_DISPLAY);
        } catch (Exception e) { return isoFecha; }
    }

    private void limpiarCampos() {
        nombreField.setText("");
        documentoField.setText("");
        emailField.setText("");
        tipoCitaField.setText("");
        fechaCitaField.setText("Selecciona una fecha");
        fechaCitaField.setForeground(UITheme.TEXT_MUTED);
        fechaSeleccionada = null;
        horaCombo.setSelectedIndex(2);
    }

    // ── Info del programa ─────────────────────────────────────────────────────

    private void mostrarInfo() {
        JDialog dlg = new JDialog(this, "Acerca de NexusPrime", true);
        dlg.setSize(500, 340);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());
        dlg.getContentPane().setBackground(UITheme.BG_PANEL);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.BG_DARK);
        header.setBorder(new EmptyBorder(14, 16, 14, 16));
        JLabel t = new JLabel("Acerca de NexusPrime");
        t.setFont(UITheme.H2); t.setForeground(UITheme.CYAN);
        header.add(t, BorderLayout.WEST);

        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setBackground(UITheme.BG_PANEL);
        body.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel logo = new JLabel(loadLogo(100, 100));
        logo.setVerticalAlignment(SwingConstants.TOP);

        JTextArea info = new JTextArea();
        info.setEditable(false);
        info.setOpaque(false);
        info.setFont(UITheme.INPUT);
        info.setForeground(UITheme.TEXT_WHITE);
        info.setText(
            "NexusPrime — Sistema de Gestión de Citas\n" +
            "Versión: 2.0.0\n\n" +
            "Tecnologías:\n" +
            " • Java 17  +  Swing\n" +
            " • SQLite (base de datos embebida)\n" +
            " • Programación orientada a objetos\n\n" +
            "Funcionalidades:\n" +
            " • Registro e inicio de sesión con BD\n" +
            " • Calendario con bloqueo de fechas pasadas\n" +
            " • Gestión completa de citas médicas\n\n" +
            "Usuario actual: " + usuarioActual + "  [" + rolActual + "]"
        );

        body.add(logo, BorderLayout.WEST);
        body.add(info, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(UITheme.BG_PANEL);
        JButton cerrar = new JButton("Cerrar");
        cerrar.setFont(UITheme.BUTTON);
        cerrar.setBackground(UITheme.PURPLE);
        cerrar.setForeground(Color.WHITE);
        cerrar.setFocusPainted(false);
        cerrar.setBorder(new EmptyBorder(8, 16, 8, 16));
        cerrar.addActionListener(e -> dlg.dispose());
        footer.add(cerrar);

        dlg.add(header, BorderLayout.NORTH);
        dlg.add(body,   BorderLayout.CENTER);
        dlg.add(footer, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ── Helpers de UI ─────────────────────────────────────────────────────────

    private JPanel darkCard() {
        JPanel p = new JPanel();
        p.setBackground(UITheme.BG_CARD);
        return p;
    }

    private JButton sidebarButton(String text, boolean danger) {
        JButton b = new JButton(text);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setFont(UITheme.BUTTON);
        b.setForeground(danger ? new Color(220, 80, 80) : UITheme.TEXT_WHITE);
        b.setBackground(UITheme.SIDEBAR_BTN);
        b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorder(new EmptyBorder(8, 12, 8, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(UITheme.SIDEBAR_HOVER); }
            public void mouseExited(MouseEvent e)  { b.setBackground(UITheme.SIDEBAR_BTN); }
        });
        return b;
    }

    private JButton actionButton(String text, Color bg, Color hover) {
        JButton b = new JButton(text);
        b.setFont(UITheme.BUTTON);
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(9, 18, 9, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(hover); }
            public void mouseExited(MouseEvent e)  { b.setBackground(bg); }
        });
        return b;
    }

    private void addFormField(JPanel card, GridBagConstraints gc, String label, int col, int row) {
        gc.gridx = col; gc.gridy = row; gc.weightx = 0; gc.fill = GridBagConstraints.NONE;
        gc.insets = new Insets(4, 6, 0, 6);
        JLabel l = new JLabel(label);
        l.setFont(UITheme.FORM_LABEL);
        l.setForeground(UITheme.TEXT_MUTED);
        card.add(l, gc);
    }

    private void addField(JPanel card, GridBagConstraints gc,
                          JTextField field, int col, int row) {
        gc.gridx = col; gc.gridy = row; gc.weightx = 1; gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(0, 6, 4, 6);
        field.setBackground(UITheme.BG_CARD);
        field.setForeground(UITheme.TEXT_WHITE);
        field.setCaretColor(UITheme.CYAN);
        field.setFont(UITheme.INPUT);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.FIELD_LINE),
            new EmptyBorder(6, 8, 6, 8)
        ));
        card.add(field, gc);
    }

    private PlaceholderTextField placeholderField(String ph) {
        return new PlaceholderTextField(ph);
    }

    private void mostrarError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
    private void mostrarExito(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Éxito", JOptionPane.INFORMATION_MESSAGE);
    }

    private Icon loadLogo(int w, int h) {
        try {
            ImageIcon icon = new ImageIcon("logo.jpg");

            if (icon.getIconWidth() > 0) {
                Image scaled = icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
                return new ImageIcon(scaled);
            }
        } catch (Exception ignored) {}
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(w, h,
                java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(UITheme.PURPLE); g.fillOval(0, 0, w, h);
        g.setColor(UITheme.CYAN);
        g.setFont(UITheme.FORM_LABEL.deriveFont(Math.max(9f, w/5f)));
        FontMetrics fm = g.getFontMetrics();
        String text = "NP";
        g.drawString(text, (w - fm.stringWidth(text))/2, h/2 + fm.getAscent()/2);
        g.dispose();
        return new ImageIcon(img);
    }
}
