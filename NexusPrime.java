import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;


public class NexusPrime extends JFrame {

    private PlaceholderTextField    txtUsuario;
    private PlaceholderPasswordField txtContrasena;
    private JButton btnIngresar, btnRegistrar;
    private JCheckBox chkMostrar;

    public NexusPrime() {
        super("NexusPrime — Sistema de Salud");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 580);
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BG_DARK);

        // Inicializar DB al arrancar
        DatabaseManager.getInstance();

        add(buildLeftPane(),  BorderLayout.CENTER);
        add(buildRightPane(), BorderLayout.EAST);
    }

    // ── Panel izquierdo (formulario) ─────────────────────────────────────────

    private JPanel buildLeftPane() {
        JPanel left = new JPanel(new BorderLayout());
        left.setBackground(UITheme.BG_DARK);
        left.setBorder(new EmptyBorder(30, 48, 30, 48));

        // Mini logo + texto arriba
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        JLabel miniLogo = new JLabel(loadLogo(22, 22));
        JLabel miniText = new JLabel("NEXUSPRIME");
        miniText.setFont(UITheme.SMALL);
        miniText.setForeground(UITheme.TEXT_CYAN);
        top.add(miniLogo);
        top.add(miniText);

        // Formulario central
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = 0;
        gc.anchor = GridBagConstraints.WEST;
        gc.fill   = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;

        // Título
        JLabel h1 = new JLabel("INICIAR SESIÓN");
        h1.setFont(UITheme.H1);
        h1.setForeground(Color.WHITE);
        gc.insets = new Insets(0, 0, 6, 0);
        form.add(h1, gc);

        // Subtítulo cyan
        JLabel sub = new JLabel("Accede a tu cuenta para continuar");
        sub.setFont(UITheme.SMALL);
        sub.setForeground(UITheme.TEXT_CYAN);
        gc.gridy++; gc.insets = new Insets(0, 0, 28, 0);
        form.add(sub, gc);

        // Label + campo usuario
        gc.gridy++; gc.insets = new Insets(0, 0, 6, 0);
        form.add(formLabel("USUARIO"), gc);

        txtUsuario = new PlaceholderTextField("Ingresa tu usuario");
        stylizeDarkField(txtUsuario);
        setFieldHeight(txtUsuario, 38);
        gc.gridy++; gc.insets = new Insets(0, 0, 16, 0);
        form.add(txtUsuario, gc);

        // Label + campo contraseña
        gc.gridy++; gc.insets = new Insets(0, 0, 6, 0);
        form.add(formLabel("CONTRASEÑA"), gc);

        txtContrasena = new PlaceholderPasswordField("Ingresa tu contraseña");
        stylizeDarkField(txtContrasena);
        setFieldHeight(txtContrasena, 38);
        gc.gridy++; gc.insets = new Insets(0, 0, 6, 0);
        form.add(txtContrasena, gc);

        // Checkbox mostrar contraseña
        chkMostrar = new JCheckBox("Mostrar contraseña");
        chkMostrar.setOpaque(false);
        chkMostrar.setFont(UITheme.SMALL);
        chkMostrar.setForeground(UITheme.TEXT_MUTED);
        chkMostrar.addActionListener(e ->
            txtContrasena.setEchoChar(chkMostrar.isSelected() ? (char)0 : '\u2022'));
        gc.gridy++; gc.insets = new Insets(0, 0, 24, 0);
        form.add(chkMostrar, gc);

        // Botones
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);

        btnIngresar = neonButton("INGRESAR", UITheme.MAGENTA, UITheme.PURPLE);
        btnRegistrar = neonButton("REGISTRARSE", UITheme.SIDEBAR_BTN, UITheme.SIDEBAR_HOVER);
        btnRegistrar.setForeground(UITheme.TEXT_CYAN);

        btnIngresar.addActionListener(this::onLogin);
        btnRegistrar.addActionListener(this::onRegistrar);
        getRootPane().setDefaultButton(btnIngresar);

        btnRow.add(btnIngresar);
        btnRow.add(btnRegistrar);
        gc.gridy++; gc.insets = new Insets(0, 0, 0, 0);
        form.add(btnRow, gc);

        left.add(top,  BorderLayout.NORTH);
        left.add(form, BorderLayout.CENTER);
        return left;
    }

    // ── Panel derecho (branding) ──────────────────────────────────────────────

    private JPanel buildRightPane() {
        // Fondo degradado oscuro-púrpura con partículas decorativas
        JPanel right = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Degradado vertical
                GradientPaint gp = new GradientPaint(0, 0, UITheme.BG_PANEL,
                        0, getHeight(), UITheme.BG_DARK);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Aura cyan sutil
                RadialGradientPaint aura = new RadialGradientPaint(
                    getWidth()/2f, getHeight()/2f, getWidth()*0.6f,
                    new float[]{0f, 1f},
                    new Color[]{new Color(0, 200, 220, 30), new Color(0,0,0,0)}
                );
                g2.setPaint(aura);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Líneas decorativas
                g2.setStroke(new BasicStroke(0.8f));
                g2.setColor(new Color(0, 200, 220, 25));
                for (int i = 0; i < getHeight(); i += 28) {
                    g2.drawLine(0, i, getWidth(), i);
                }
            }
        };
        right.setPreferredSize(new Dimension(380, 580));
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setBorder(new EmptyBorder(40, 20, 40, 20));

        JLabel logoLbl = new JLabel(loadLogo(220, 160));
        logoLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Nombre con efecto bicolor
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        brandPanel.setOpaque(false);
        JLabel nexus = new JLabel("NEXUS");
        nexus.setFont(UITheme.H1.deriveFont(34f));
        nexus.setForeground(UITheme.CYAN);
        JLabel prime = new JLabel("PRIME");
        prime.setFont(UITheme.H1.deriveFont(34f));
        prime.setForeground(UITheme.MAGENTA);
        brandPanel.add(nexus);
        brandPanel.add(prime);
        brandPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("Sistema de Gestión de Citas");
        tagline.setFont(UITheme.SMALL);
        tagline.setForeground(UITheme.TEXT_MUTED);
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Separador cyan
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0, 200, 220, 80));
        sep.setMaximumSize(new Dimension(200, 1));
        sep.setAlignmentX(Component.CENTER_ALIGNMENT);

        right.add(Box.createVerticalGlue());
        right.add(logoLbl);
        right.add(Box.createVerticalStrut(20));
        right.add(brandPanel);
        right.add(Box.createVerticalStrut(8));
        right.add(tagline);
        right.add(Box.createVerticalStrut(12));
        right.add(sep);
        right.add(Box.createVerticalGlue());
        return right;
    }

    // ── Lógica ───────────────────────────────────────────────────────────────

    private void onLogin(ActionEvent e) {
        String user = txtUsuario.getText().trim();
        String pass = new String(txtContrasena.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            mostrarError("Ingresa usuario y contraseña.");
            return;
        }

        String rol = DatabaseManager.getInstance().login(user, pass);
        if (rol == null) {
            mostrarError("Usuario o contraseña incorrectos.");
            return;
        }

        new SistemaSaludGUI(user, rol).setVisible(true);
        dispose();
    }

    private void onRegistrar(ActionEvent e) {
        // Diálogo de registro
        JDialog dlg = new JDialog(this, "Registro de Usuario", true);
        dlg.setSize(420, 360);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());
        dlg.getContentPane().setBackground(UITheme.BG_PANEL);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.BG_DARK);
        header.setBorder(new EmptyBorder(14, 16, 14, 16));
        JLabel title = new JLabel("Crear nueva cuenta");
        title.setFont(UITheme.H2);
        title.setForeground(UITheme.TEXT_CYAN);
        header.add(title, BorderLayout.WEST);

        // Body
        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(UITheme.BG_PANEL);
        body.setBorder(new EmptyBorder(20, 24, 20, 24));
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = 0; gc.fill = GridBagConstraints.HORIZONTAL; gc.weightx = 1;

        PlaceholderTextField fUser = new PlaceholderTextField("Nombre de usuario");
        PlaceholderPasswordField fPass = new PlaceholderPasswordField("Contraseña");
        PlaceholderPasswordField fPass2 = new PlaceholderPasswordField("Confirmar contraseña");
        stylizeDarkField(fUser); stylizeDarkField(fPass); stylizeDarkField(fPass2);
        setFieldHeight(fUser, 36); setFieldHeight(fPass, 36); setFieldHeight(fPass2, 36);

        String[] roles = {"usuario", "doctor", "enfermero"};
        JComboBox<String> cbRol = new JComboBox<>(roles);
        cbRol.setFont(UITheme.INPUT);
        cbRol.setBackground(UITheme.BG_CARD);
        cbRol.setForeground(UITheme.TEXT_WHITE);

        gc.insets = new Insets(0,0,6,0); body.add(formLabel("USUARIO"), gc);
        gc.gridy++; gc.insets = new Insets(0,0,12,0); body.add(fUser, gc);
        gc.gridy++; gc.insets = new Insets(0,0,6,0); body.add(formLabel("CONTRASEÑA"), gc);
        gc.gridy++; gc.insets = new Insets(0,0,12,0); body.add(fPass, gc);
        gc.gridy++; gc.insets = new Insets(0,0,6,0); body.add(formLabel("CONFIRMAR CONTRASEÑA"), gc);
        gc.gridy++; gc.insets = new Insets(0,0,12,0); body.add(fPass2, gc);
        gc.gridy++; gc.insets = new Insets(0,0,6,0); body.add(formLabel("ROL"), gc);
        gc.gridy++; gc.insets = new Insets(0,0,0,0); body.add(cbRol, gc);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        footer.setBackground(UITheme.BG_PANEL);
        JButton btnCancel = new JButton("Cancelar");
        JButton btnOk = new JButton("Registrar");
        styleSmallButton(btnCancel, UITheme.BG_CARD, UITheme.TEXT_MUTED);
        styleSmallButton(btnOk, UITheme.MAGENTA, Color.WHITE);

        btnCancel.addActionListener(ev -> dlg.dispose());
        btnOk.addActionListener(ev -> {
            String u  = fUser.getText().trim();
            String p  = new String(fPass.getPassword());
            String p2 = new String(fPass2.getPassword());
            String r  = (String) cbRol.getSelectedItem();

            if (u.isEmpty() || p.isEmpty()) {
                mostrarErrorDialog(dlg, "Completa todos los campos.");
                return;
            }
            if (!p.equals(p2)) {
                mostrarErrorDialog(dlg, "Las contraseñas no coinciden.");
                return;
            }
            if (p.length() < 6) {
                mostrarErrorDialog(dlg, "La contraseña debe tener al menos 6 caracteres.");
                return;
            }
            boolean ok = DatabaseManager.getInstance().registrarUsuario(u, p, r);
            if (!ok) {
                mostrarErrorDialog(dlg, "El usuario ya existe. Elige otro nombre.");
                return;
            }
            JOptionPane.showMessageDialog(dlg, "✓ Usuario registrado correctamente.\nYa puedes iniciar sesión.",
                    "Registro exitoso", JOptionPane.INFORMATION_MESSAGE);
            dlg.dispose();
        });

        footer.add(btnCancel);
        footer.add(btnOk);
        dlg.add(header, BorderLayout.NORTH);
        dlg.add(body, BorderLayout.CENTER);
        dlg.add(footer, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ── Utilidades de estilo ─────────────────────────────────────────────────

    private JLabel formLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FORM_LABEL);
        l.setForeground(UITheme.TEXT_MUTED);
        return l;
    }

    private void stylizeDarkField(JTextField f) {
        f.setBackground(UITheme.BG_CARD);
        f.setForeground(UITheme.TEXT_WHITE);
        f.setCaretColor(UITheme.CYAN);
        f.setFont(UITheme.INPUT);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.FIELD_LINE, 1),
            new EmptyBorder(6, 10, 6, 10)
        ));
    }

    private JButton neonButton(String text, Color bg, Color hover) {
        JButton b = new JButton(text);
        b.setFont(UITheme.BUTTON);
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 24, 10, 24));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(hover); }
            public void mouseExited(MouseEvent e)  { b.setBackground(bg); }
        });
        return b;
    }

    private void styleSmallButton(JButton b, Color bg, Color fg) {
        b.setFont(UITheme.BUTTON);
        b.setForeground(fg);
        b.setBackground(bg);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 18, 8, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void setFieldHeight(JTextField f, int h) {
        Dimension d = f.getPreferredSize();
        d.height = h;
        f.setPreferredSize(d);
        f.setMinimumSize(d);
    }

    private void mostrarError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
    private void mostrarErrorDialog(JDialog dlg, String msg) {
        JOptionPane.showMessageDialog(dlg, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private Icon loadLogo(int w, int h) {
        try {
            ImageIcon icon = new ImageIcon("logo.jpg");
            if (icon.getIconWidth() > 0) {
                Image scaled = icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
                return new ImageIcon(scaled);
            }
        } catch (Exception ignored) {}
        // Fallback
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(UITheme.PURPLE); g.fillOval(0, 0, w, h);
        g.setColor(UITheme.CYAN);
        g.setFont(UITheme.FORM_LABEL);
        FontMetrics fm = g.getFontMetrics();
        g.drawString("NP", (w - fm.stringWidth("NP"))/2, h/2 + fm.getAscent()/2);
        g.dispose();
        return new ImageIcon(img);
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignore) {}
        SwingUtilities.invokeLater(() -> new NexusPrime().setVisible(true));
    }
}

// ── Campos con placeholder ────────────────────────────────────────────────────

class PlaceholderTextField extends JTextField {
    private final String placeholder;
    public PlaceholderTextField(String p) { super(); this.placeholder = p; }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getText().isEmpty() && !isFocusOwner()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(UITheme.TEXT_MUTED);
            g2.setFont(UITheme.PLACEHOLDER);
            Insets in = getInsets();
            g2.drawString(placeholder, in.left + 2, getHeight()/2 + getFont().getSize()/2 - 2);
            g2.dispose();
        }
    }
}

class PlaceholderPasswordField extends JPasswordField {
    private final String placeholder;
    public PlaceholderPasswordField(String p) { super(); this.placeholder = p; setEchoChar('\u2022'); }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getPassword().length == 0 && !isFocusOwner()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(UITheme.TEXT_MUTED);
            g2.setFont(UITheme.PLACEHOLDER);
            Insets in = getInsets();
            g2.drawString(placeholder, in.left + 2, getHeight()/2 + getFont().getSize()/2 - 2);
            g2.dispose();
        }
    }
}
