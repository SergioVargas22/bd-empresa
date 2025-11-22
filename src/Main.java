import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.util.Date;
import java.util.List;
import javax.mail.*;
import javax.mail.internet.*;
import java.security.SecureRandom;
import javax.swing.border.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

// ═══════════════════════════════════════════════════════════════════════════
// ENUMERACIONES
// ═══════════════════════════════════════════════════════════════════════════

enum EstadoOrden {
    PENDIENTE("pendiente", "⏳"),
    EN_PROCESO("en_proceso", "🔄"),
    COMPLETADO("completado", "✅"),
    CANCELADA("cancelada", "❌");

    private final String valor;
    private final String emoji;

    EstadoOrden(String valor, String emoji) {
        this.valor = valor;
        this.emoji = emoji;
    }

    public String getValor() { return valor; }
    public String getEmoji() { return emoji; }

    @Override
    public String toString() { return emoji + " " + valor; }

    public static EstadoOrden fromString(String texto) {
        for (EstadoOrden e : EstadoOrden.values()) {
            if (e.valor.equalsIgnoreCase(texto)) return e;
        }
        return PENDIENTE;
    }
}

enum FormaPago {
    EFECTIVO("efectivo", "💵"),
    TRANSFERENCIA("transferencia", "🏦"),
    TARJETA("tarjeta", "💳"),
    CREDITO("credito", "📋");

    private final String valor;
    private final String emoji;

    FormaPago(String valor, String emoji) {
        this.valor = valor;
        this.emoji = emoji;
    }

    public String getValor() { return valor; }
    public String getEmoji() { return emoji; }

    @Override
    public String toString() { return emoji + " " + valor; }
}

// ═══════════════════════════════════════════════════════════════════════════
// INTERFACES
// ═══════════════════════════════════════════════════════════════════════════

interface INotificable {
    void enviarNotificacion(String destinatario, String mensaje);
    boolean verificarDisponibilidad();
}

interface IOperacionesCRUD<T> {
    boolean crear(T objeto);
    T leer(int id);
    boolean actualizar(T objeto);
    boolean eliminar(int id);
    List<T> listarTodos();
}

// ═══════════════════════════════════════════════════════════════════════════
// CLASES DE MODELO (POO)
// ═══════════════════════════════════════════════════════════════════════════

abstract class EntidadBase {
    protected int id;
    protected Date fechaCreacion;
    protected Date fechaModificacion;

    public EntidadBase() {
        this.fechaCreacion = new Date();
        this.fechaModificacion = new Date();
    }

    public EntidadBase(int id) {
        this.id = id;
        this.fechaCreacion = new Date();
        this.fechaModificacion = new Date();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Date getFechaCreacion() { return fechaCreacion; }
    public Date getFechaModificacion() { return fechaModificacion; }

    public abstract String obtenerInformacion();
    public abstract boolean validar();

    protected void actualizarFechaModificacion() {
        this.fechaModificacion = new Date();
    }
}

class Persona extends EntidadBase {
    protected String nombre;
    protected String telefono;
    protected String email;

    public Persona() { super(); }

    public Persona(int id, String nombre, String telefono, String email) {
        super(id);
        this.nombre = nombre;
        this.telefono = telefono;
        this.email = email;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; actualizarFechaModificacion(); }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; actualizarFechaModificacion(); }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; actualizarFechaModificacion(); }

    @Override
    public String obtenerInformacion() {
        return String.format("ID: %d, Nombre: %s, Tel: %s, Email: %s", id, nombre, telefono, email);
    }

    @Override
    public boolean validar() {
        return nombre != null && !nombre.trim().isEmpty();
    }
}

class Cliente extends Persona implements INotificable {
    private String tipo;
    private String direccion;
    private List<Orden> ordenes;

    public Cliente() {
        super();
        this.ordenes = new ArrayList<>();
    }

    public Cliente(int id, String nombre, String tipo, String direccion, String telefono, String email) {
        super(id, nombre, telefono, email);
        this.tipo = tipo;
        this.direccion = direccion;
        this.ordenes = new ArrayList<>();
    }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public List<Orden> getOrdenes() { return ordenes; }
    public void agregarOrden(Orden orden) { this.ordenes.add(orden); }

    @Override
    public void enviarNotificacion(String destinatario, String mensaje) {
        System.out.println("📧 Email a " + destinatario + ": " + mensaje);
    }

    @Override
    public boolean verificarDisponibilidad() { return true; }

    @Override
    public String obtenerInformacion() {
        return String.format("Cliente [%s] - %s (%s) - Dir: %s", tipo, nombre, telefono, direccion);
    }
}

class Conductor extends Persona implements INotificable {
    private String cedula;
    private String licencia;
    private boolean disponible;

    public Conductor() {
        super();
        this.disponible = true;
    }

    public Conductor(int id, String nombre, String cedula, String licencia, String telefono) {
        super(id, nombre, telefono, null);
        this.cedula = cedula;
        this.licencia = licencia;
        this.disponible = true;
    }

    public String getCedula() { return cedula; }
    public void setCedula(String cedula) { this.cedula = cedula; }
    public String getLicencia() { return licencia; }
    public void setLicencia(String licencia) { this.licencia = licencia; }
    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    @Override
    public void enviarNotificacion(String destinatario, String mensaje) {
        System.out.println("📱 SMS a conductor " + nombre + ": " + mensaje);
    }

    @Override
    public boolean verificarDisponibilidad() { return this.disponible; }

    @Override
    public String obtenerInformacion() {
        return String.format("Conductor - %s (Lic: %s) - %s", nombre, licencia, disponible ? "Disponible" : "Ocupado");
    }
}

class Vehiculo extends EntidadBase {
    private String placa;
    private String tipo;
    private double capacidad;
    private String estado;

    public Vehiculo() { super(); }

    public Vehiculo(int id, String placa, String tipo, double capacidad, String estado) {
        super(id);
        this.placa = placa;
        this.tipo = tipo;
        this.capacidad = capacidad;
        this.estado = estado;
    }

    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public double getCapacidad() { return capacidad; }
    public void setCapacidad(double capacidad) { this.capacidad = capacidad; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    @Override
    public String obtenerInformacion() {
        return String.format("Vehículo %s - %s (%.0f kg) - %s", placa, tipo, capacidad, estado);
    }

    @Override
    public boolean validar() {
        return placa != null && !placa.trim().isEmpty();
    }
}

class Servicio extends EntidadBase {
    private String tipoServicio;
    private String descripcion;
    private double precio;

    public Servicio() { super(); }

    public Servicio(int id, String tipoServicio, String descripcion, double precio) {
        super(id);
        this.tipoServicio = tipoServicio;
        this.descripcion = descripcion;
        this.precio = precio;
    }

    public String getTipoServicio() { return tipoServicio; }
    public void setTipoServicio(String tipoServicio) { this.tipoServicio = tipoServicio; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    @Override
    public String obtenerInformacion() {
        return String.format("%s - $%.2f", tipoServicio, precio);
    }

    @Override
    public boolean validar() {
        return tipoServicio != null && precio > 0;
    }
}

class Orden extends EntidadBase {
    private Date fecha;
    private Cliente cliente;
    private Servicio servicio;
    private Vehiculo vehiculo;
    private Conductor conductor;
    private EstadoOrden estado;
    private Factura factura;

    public Orden() {
        super();
        this.estado = EstadoOrden.PENDIENTE;
    }

    public Orden(int id, Date fecha, Cliente cliente, Servicio servicio, Vehiculo vehiculo, Conductor conductor, EstadoOrden estado) {
        super(id);
        this.fecha = fecha;
        this.cliente = cliente;
        this.servicio = servicio;
        this.vehiculo = vehiculo;
        this.conductor = conductor;
        this.estado = estado;
    }

    public Date getFecha() { return fecha; }
    public void setFecha(Date fecha) { this.fecha = fecha; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Servicio getServicio() { return servicio; }
    public void setServicio(Servicio servicio) { this.servicio = servicio; }
    public Vehiculo getVehiculo() { return vehiculo; }
    public void setVehiculo(Vehiculo vehiculo) { this.vehiculo = vehiculo; }
    public Conductor getConductor() { return conductor; }
    public void setConductor(Conductor conductor) { this.conductor = conductor; }
    public EstadoOrden getEstado() { return estado; }
    public void setEstado(EstadoOrden estado) { this.estado = estado; actualizarFechaModificacion(); }
    public Factura getFactura() { return factura; }
    public void setFactura(Factura factura) { this.factura = factura; }

    public Factura generarFactura(FormaPago formaPago) {
        if (this.estado == EstadoOrden.COMPLETADO && this.factura == null) {
            this.factura = new Factura(0, this, new Date(), servicio.getPrecio(), formaPago);
            return this.factura;
        }
        return null;
    }

    @Override
    public String obtenerInformacion() {
        return String.format("Orden #%d - %s - Cliente: %s - Estado: %s", id, fecha, cliente.getNombre(), estado);
    }

    @Override
    public boolean validar() {
        return cliente != null && servicio != null && vehiculo != null && conductor != null;
    }
}

class Factura extends EntidadBase {
    private Orden orden;
    private Date fecha;
    private double total;
    private FormaPago formaPago;

    public Factura() { super(); }

    public Factura(int id, Orden orden, Date fecha, double total, FormaPago formaPago) {
        super(id);
        this.orden = orden;
        this.fecha = fecha;
        this.total = total;
        this.formaPago = formaPago;
    }

    public Orden getOrden() { return orden; }
    public void setOrden(Orden orden) { this.orden = orden; }
    public Date getFecha() { return fecha; }
    public void setFecha(Date fecha) { this.fecha = fecha; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
    public FormaPago getFormaPago() { return formaPago; }
    public void setFormaPago(FormaPago formaPago) { this.formaPago = formaPago; }

    @Override
    public String obtenerInformacion() {
        return String.format("Factura #%d - Orden #%d - Total: $%.2f - %s", id, orden.getId(), total, formaPago);
    }

    @Override
    public boolean validar() {
        return orden != null && total > 0;
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// SERVICIOS
// ═══════════════════════════════════════════════════════════════════════════

class EmailService {
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";
    private static final String EMAIL_FROM = "tu_correo@gmail.com"; // ← CAMBIAR AQUÍ
    private static final String EMAIL_PASSWORD = "tu_password_app"; // ← CAMBIAR AQUÍ

    public static boolean enviarCodigoRecuperacion(String emailDestino, String codigo) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", SMTP_PORT);

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(EMAIL_FROM, EMAIL_PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(EMAIL_FROM));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(emailDestino));
            message.setSubject("🔐 Código de Recuperación - Multiservicios");

            String contenidoHTML = String.format(
                    "<html><body style='font-family: Arial, sans-serif;'>" +
                            "<div style='background: linear-gradient(135deg, #4CAF50, #2E7D32); padding: 20px; color: white;'>" +
                            "<h1>🚛 MULTISERVICIOS</h1></div>" +
                            "<div style='padding: 30px; background: #f5f5f5;'>" +
                            "<h2 style='color: #4CAF50;'>Recuperación de Contraseña</h2>" +
                            "<p>Has solicitado recuperar tu contraseña.</p>" +
                            "<div style='background: white; padding: 20px; border-left: 4px solid #4CAF50; margin: 20px 0;'>" +
                            "<h3>Tu código de verificación es:</h3>" +
                            "<h1 style='color: #4CAF50; font-size: 48px; text-align: center; letter-spacing: 10px;'>%s</h1>" +
                            "</div><p>Este código expira en <strong>10 minutos</strong>.</p>" +
                            "<p style='color: #666; font-size: 12px; margin-top: 30px;'>Si no solicitaste este código, ignora este mensaje.</p>" +
                            "</div><div style='background: #333; color: white; padding: 15px; text-align: center; font-size: 12px;'>" +
                            "© 2025 Multiservicios | Sistema de Gestión Empresarial</div></body></html>", codigo
            );

            message.setContent(contenidoHTML, "text/html; charset=utf-8");
            Transport.send(message);
            System.out.println("✅ Email enviado a: " + emailDestino);
            return true;
        } catch (MessagingException e) {
            System.err.println("❌ Error al enviar email: " + e.getMessage());
            return false;
        }
    }

    public static String generarCodigo() {
        return String.valueOf(100000 + new SecureRandom().nextInt(900000));
    }
}

class CodigoRecuperacion {
    private String usuario;
    private String codigo;
    private long tiempoExpiracion;
    private static final long TIEMPO_VALIDEZ = 10 * 60 * 1000;
    private static Map<String, CodigoRecuperacion> codigosActivos = new HashMap<>();

    public CodigoRecuperacion(String usuario, String codigo) {
        this.usuario = usuario;
        this.codigo = codigo;
        this.tiempoExpiracion = System.currentTimeMillis() + TIEMPO_VALIDEZ;
    }

    public boolean esValido() {
        return System.currentTimeMillis() < tiempoExpiracion;
    }

    public static void guardarCodigo(String usuario, String codigo) {
        codigosActivos.put(usuario, new CodigoRecuperacion(usuario, codigo));
    }

    public static boolean verificarCodigo(String usuario, String codigo) {
        CodigoRecuperacion cr = codigosActivos.get(usuario);
        if (cr != null && cr.esValido() && cr.codigo.equals(codigo)) {
            codigosActivos.remove(usuario);
            return true;
        }
        return false;
    }
}
// CONEXIÓN REMOTA
class Conexion {
    private static final String HOST = "b9rrnux5tt2jtwyw83op-mysql.services.clever-cloud.com";
    private static final int PUERTO = 3306;
    private static final String BASE_DATOS = "b9rrnux5tt2jtwyw83op";
    private static final String USUARIO = "uhodfeo4qa5zijfj";
    private static final String PASSWORD = "B9SCXdhr9t1LzBvLp6Vy";

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PUERTO + "/" + BASE_DATOS
            + "?useSSL=true&serverTimezone=UTC&allowPublicKeyRetrieval=true";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USUARIO, PASSWORD);
        } catch (ClassNotFoundException ex) {
            throw new SQLException("Driver MySQL no encontrado. Asegúrate de tener mysql-connector-java en el classpath");
        }
    }

    // Método para verificar conexión
    public static boolean verificarConexion() {
        try (Connection conn = getConnection()) {
            return conn.isValid(2);
        } catch (SQLException ex) {
            System.err.println("Error de conexión: " + ex.getMessage());
            return false;
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// COMPONENTES DE INTERFAZ
// ═══════════════════════════════════════════════════════════════════════════

class PanelConFondo extends JPanel {
    private Color color1 = new Color(232, 245, 233);
    private Color color2 = new Color(200, 230, 201);

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, getWidth(), getHeight());
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// VENTANA DE LOGIN
// ═══════════════════════════════════════════════════════════════════════════

class LoginFrame extends JFrame {
    private JTextField txtUsuario;
    private JPasswordField txtPassword;

    public LoginFrame() {
        setTitle("Sistema de Gestión - Login");
        setSize(520, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        PanelConFondo panelPrincipal = new PanelConFondo();
        panelPrincipal.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBackground(Color.WHITE);
        panelFormulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(76, 175, 80), 1),
                        BorderFactory.createEmptyBorder(35, 45, 35, 45)
                )
        ));

        GridBagConstraints gbcForm = new GridBagConstraints();
        gbcForm.gridwidth = GridBagConstraints.REMAINDER;
        gbcForm.fill = GridBagConstraints.HORIZONTAL;
        gbcForm.insets = new Insets(10, 0, 10, 0);

        // Logoadm
        JLabel lblLogo = new JLabel();
        try {
            // Cargar imagen desde recursos
            ImageIcon iconoOriginal = new ImageIcon(getClass().getResource("/recursos/logo.png.png"));
            // Escalar a 150x150 px
            Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
            lblLogo.setIcon(new ImageIcon(imagenEscalada));
        } catch (Exception e) {
            // Si no encuentra la imagen, muestra texto
            lblLogo.setText("<html><center>MULTISERVICIO<br>AGROINDUSTRIAL</center></html>");
            lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 18));
            lblLogo.setForeground(new Color(46, 125, 50));
        }
        lblLogo.setHorizontalAlignment(SwingConstants.CENTER);
        lblLogo.setVerticalAlignment(SwingConstants.CENTER);

        JPanel panelLogo = new JPanel(new GridBagLayout());
        panelLogo.setOpaque(false);
        panelLogo.setPreferredSize(new Dimension(150, 150));
        panelLogo.add(lblLogo);

        JPanel panelLogoContainer = new JPanel();
        panelLogoContainer.setBackground(Color.WHITE);
        panelLogoContainer.add(panelLogo);
        panelFormulario.add(panelLogoContainer, gbcForm);

        // Título
        JLabel lblTitulo = new JLabel("MULTISERVICIOS", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblTitulo.setForeground(new Color(46, 125, 50));
        panelFormulario.add(lblTitulo, gbcForm);

        JLabel lblSubtitulo = new JLabel("Sistema de Gestión Empresarial", SwingConstants.CENTER);
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblSubtitulo.setForeground(new Color(120, 120, 120));
        panelFormulario.add(lblSubtitulo, gbcForm);

        panelFormulario.add(new JSeparator(), gbcForm);
        panelFormulario.add(Box.createVerticalStrut(15), gbcForm);

        // Campo Usuario
        JLabel lblUsuario = new JLabel("👤 Usuario");
        lblUsuario.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        lblUsuario.setForeground(new Color(76, 175, 80));

        txtUsuario = new JTextField(20);
        txtUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtUsuario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 230, 201), 2, true),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));

        JPanel pUsuario = new JPanel(new BorderLayout(0, 5));
        pUsuario.setBackground(Color.WHITE);
        pUsuario.add(lblUsuario, BorderLayout.NORTH);
        pUsuario.add(txtUsuario, BorderLayout.CENTER);
        panelFormulario.add(pUsuario, gbcForm);

        // Campo Contraseña
        JLabel lblPassword = new JLabel("🔒 Contraseña");
        lblPassword.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        lblPassword.setForeground(new Color(76, 175, 80));

        txtPassword = new JPasswordField(20);
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 230, 201), 2, true),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));

        JPanel pPassword = new JPanel(new BorderLayout(0, 5));
        pPassword.setBackground(Color.WHITE);
        pPassword.add(lblPassword, BorderLayout.NORTH);
        pPassword.add(txtPassword, BorderLayout.CENTER);
        panelFormulario.add(pPassword, gbcForm);

        panelFormulario.add(Box.createVerticalStrut(10), gbcForm);

        // Botón Login
        JButton btnLogin = new JButton("INICIAR SESIÓN");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnLogin.setBackground(new Color(76, 175, 80));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setOpaque(true);
        btnLogin.setBorderPainted(false);

        btnLogin.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) { btnLogin.setBackground(new Color(67, 160, 71)); }
            public void mouseExited(MouseEvent evt) { btnLogin.setBackground(new Color(76, 175, 80)); }
        });

        panelFormulario.add(btnLogin, gbcForm);

        // Botón Recuperar
        // Botón Recuperar
        JButton btnRecuperar = new JButton("🔑 ¿Olvidaste tu contraseña?");
        btnRecuperar.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        btnRecuperar.setForeground(new Color(33, 150, 243));
        btnRecuperar.setBorderPainted(false);
        btnRecuperar.setContentAreaFilled(false);
        btnRecuperar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnRecuperar.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                btnRecuperar.setForeground(new Color(25, 118, 210));
            }
            public void mouseExited(MouseEvent evt) {
                btnRecuperar.setForeground(new Color(33, 150, 243));
            }
        });

        panelFormulario.add(btnRecuperar, gbcForm);
        panelPrincipal.add(panelFormulario, gbc);


        // Marca de agua
        JLabel lblMarca = new JLabel("© 2025 Multiservicios | Versión 3.0 Pro con POO");
        lblMarca.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblMarca.setForeground(new Color(100, 100, 100));
        lblMarca.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel panelMarca = new JPanel(new BorderLayout());
        panelMarca.setOpaque(false);
        panelMarca.add(lblMarca, BorderLayout.CENTER);
        panelMarca.setBorder(BorderFactory.createEmptyBorder(10, 10, 15, 10));

        setLayout(new BorderLayout());
        add(panelPrincipal, BorderLayout.CENTER);
        add(panelMarca, BorderLayout.SOUTH);

        // Acciones
        btnLogin.addActionListener(e -> intentarLogin());
        btnRecuperar.addActionListener(e -> recuperarPassword());
        txtPassword.addActionListener(e -> intentarLogin());
    }

    private void intentarLogin() {
        String usuario = txtUsuario.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (usuario.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Completa todos los campos", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "SELECT id_usuario, rol, id_cliente FROM Login WHERE usuario = ? AND contrasena = ?";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usuario);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String rol = rs.getString("rol");
                JOptionPane.showMessageDialog(this, "¡Bienvenido!\nRol: " + rol, "Login Exitoso", JOptionPane.INFORMATION_MESSAGE);
                new SistemaGestionMain(usuario, rol).setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos", "Error", JOptionPane.ERROR_MESSAGE);
                txtPassword.setText("");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de BD: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void recuperarPassword() {
        JDialog dialogo = new JDialog(this, "Recuperar Contraseña", true);
        dialogo.setSize(500, 350);
        dialogo.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);

        JLabel lblTitulo = new JLabel("🔑 Recuperar Contraseña");
        lblTitulo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 20));
        lblTitulo.setForeground(new Color(76, 175, 80));
        panel.add(lblTitulo, gbc);

        JLabel lblInfo = new JLabel("<html><center>Enviaremos un código a tu correo</center></html>");
        lblInfo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(lblInfo, gbc);

        JTextField txtUser = new JTextField(20);
        txtUser.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 230, 201), 2),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        panel.add(new JLabel("Usuario:"), gbc);
        panel.add(txtUser, gbc);

        JButton btnEnviar = new JButton("📧 Enviar Código");
        btnEnviar.setBackground(new Color(76, 175, 80));
        btnEnviar.setForeground(Color.WHITE);
        btnEnviar.setFocusPainted(false);
        btnEnviar.setOpaque(true);
        btnEnviar.setBorderPainted(false);
        btnEnviar.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        btnEnviar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnEnviar.addActionListener(e -> {
            String usuario = txtUser.getText().trim();
            if (usuario.isEmpty()) {
                JOptionPane.showMessageDialog(dialogo, "Ingresa tu usuario");
                return;
            }

            try (Connection conn = Conexion.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "SELECT c.correo FROM Login l JOIN Clientes c ON l.id_cliente = c.id_cliente WHERE l.usuario = ?")) {

                ps.setString(1, usuario);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    String email = rs.getString("correo");
                    if (email == null || email.trim().isEmpty()) {
                        JOptionPane.showMessageDialog(dialogo, "Usuario sin email registrado", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    String codigo = EmailService.generarCodigo();
                    CodigoRecuperacion.guardarCodigo(usuario, codigo);

                    new Thread(() -> {
                        boolean enviado = EmailService.enviarCodigoRecuperacion(email, codigo);
                        SwingUtilities.invokeLater(() -> {
                            if (enviado) {
                                JOptionPane.showMessageDialog(dialogo, "✅ Código enviado a: " + email);
                                dialogo.dispose();
                                verificarCodigo(usuario);
                            } else {
                                JOptionPane.showMessageDialog(dialogo, "❌ Error al enviar email", "Error", JOptionPane.ERROR_MESSAGE);
                            }
                        });
                    }).start();
                } else {
                    JOptionPane.showMessageDialog(dialogo, "Usuario no encontrado", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialogo, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(btnEnviar, gbc);
        dialogo.add(panel);
        dialogo.setVisible(true);
    }

    private void verificarCodigo(String usuario) {
        JDialog dialogo = new JDialog(this, "Verificar Código", true);
        dialogo.setSize(500, 400);
        dialogo.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);

        JLabel lblTitulo = new JLabel("🔐 Verificar Código");
        lblTitulo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 20));
        lblTitulo.setForeground(new Color(76, 175, 80));
        panel.add(lblTitulo, gbc);

        JTextField txtCodigo = new JTextField(20);
        txtCodigo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        txtCodigo.setHorizontalAlignment(JTextField.CENTER);
        panel.add(new JLabel("Código de 6 dígitos:"), gbc);
        panel.add(txtCodigo, gbc);

        JPasswordField txtNuevaPass = new JPasswordField(20);
        panel.add(new JLabel("Nueva Contraseña:"), gbc);
        panel.add(txtNuevaPass, gbc);

        JButton btnVerificar = new JButton("✅ Cambiar Contraseña");
        btnVerificar.setBackground(new Color(76, 175, 80));
        btnVerificar.setForeground(Color.WHITE);
        btnVerificar.setFocusPainted(false);
        btnVerificar.setOpaque(true);
        btnVerificar.setBorderPainted(false);

        btnVerificar.addActionListener(e -> {
            String codigo = txtCodigo.getText().trim();
            String nuevaPass = new String(txtNuevaPass.getPassword());

            if (codigo.isEmpty() || nuevaPass.isEmpty()) {
                JOptionPane.showMessageDialog(dialogo, "Completa todos los campos");
                return;
            }

            if (CodigoRecuperacion.verificarCodigo(usuario, codigo)) {
                try (Connection conn = Conexion.getConnection();
                     PreparedStatement ps = conn.prepareStatement("UPDATE Login SET contrasena = ? WHERE usuario = ?")) {

                    ps.setString(1, nuevaPass);
                    ps.setString(2, usuario);

                    if (ps.executeUpdate() > 0) {
                        JOptionPane.showMessageDialog(dialogo, "✅ Contraseña actualizada!");
                        dialogo.dispose();
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(dialogo, "Error: " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(dialogo, "❌ Código inválido o expirado");
            }
        });

        panel.add(btnVerificar, gbc);
        dialogo.add(panel);
        dialogo.setVisible(true);
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// VENTANA PRINCIPAL DEL SISTEMA
// ═══════════════════════════════════════════════════════════════════════════

class SistemaGestionMain extends JFrame {
    private String usuarioActual;
    private String rolActual;

    public SistemaGestionMain(String usuario, String rol) {
        this.usuarioActual = usuario;
        this.rolActual = rol;
        setTitle("Sistema de Gestión - " + usuario);
        setSize(1280, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBackground(new Color(245, 245, 245));

        // Panel superior con gradiente
        JPanel panelSuperior = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(76, 175, 80), getWidth(), 0, new Color(56, 142, 60));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panelSuperior.setOpaque(false);
        panelSuperior.setPreferredSize(new Dimension(0, 70));
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JPanel panelInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        panelInfo.setOpaque(false);

        JLabel lblIcono = new JLabel("👤");
        lblIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

        JLabel lblBienvenida = new JLabel("<html><b>" + usuarioActual + "</b><br/>Rol: " + rolActual + "</html>");
        lblBienvenida.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblBienvenida.setForeground(Color.WHITE);

        panelInfo.add(lblIcono);
        panelInfo.add(lblBienvenida);

        JButton btnCerrar = new JButton("🚪 Cerrar Sesión");
        btnCerrar.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        btnCerrar.setBackground(new Color(244, 67, 54));
        btnCerrar.setForeground(Color.WHITE);
        btnCerrar.setFocusPainted(false);
        btnCerrar.setOpaque(true);
        btnCerrar.setBorderPainted(false);
        btnCerrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCerrar.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "¿Cerrar sesión?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                this.dispose();
                new LoginFrame().setVisible(true);
            }
        });

        panelSuperior.add(panelInfo, BorderLayout.WEST);
        panelSuperior.add(btnCerrar, BorderLayout.EAST);

        // Pestañas
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        tabbedPane.addTab("👥 Clientes", crearPanelTabla("Clientes", "SELECT * FROM Clientes",
                new String[]{"ID", "Nombre", "Tipo", "Dirección", "Teléfono", "Correo"}, new Color(46, 125, 50)));
        tabbedPane.addTab("🚛 Vehículos", crearPanelTabla("Vehículos", "SELECT * FROM Vehiculos",
                new String[]{"ID", "Placa", "Tipo", "Capacidad", "Estado"}, new Color(3, 169, 244)));
        tabbedPane.addTab("👨‍✈️ Conductores", crearPanelTabla("Conductores", "SELECT * FROM Conductores",
                new String[]{"ID", "Nombre", "Cédula", "Licencia", "Teléfono"}, new Color(255, 152, 0)));
        tabbedPane.addTab("📋 Órdenes", crearPanelOrdenes());
        tabbedPane.addTab("💰 Facturación", crearPanelFacturacion());

        // Panel inferior
        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setBackground(new Color(250, 250, 250));
        panelInferior.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)));
        JLabel lblMarca = new JLabel("© 2025 Multiservicios | Versión 3.0 Pro con POO");
        lblMarca.setFont(new Font("Segoe UI Emoji", Font.ITALIC, 11));
        lblMarca.setHorizontalAlignment(SwingConstants.CENTER);
        panelInferior.add(lblMarca, BorderLayout.CENTER);

        panelPrincipal.add(panelSuperior, BorderLayout.NORTH);
        panelPrincipal.add(tabbedPane, BorderLayout.CENTER);
        panelPrincipal.add(panelInferior, BorderLayout.SOUTH);

        add(panelPrincipal);
    }
    private JPanel crearPanelTabla(String titulo, String sql, String[] columnas, Color color) {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // Panel superior completo
        JPanel panelSuperior = new JPanel(new BorderLayout(10, 10));
        panelSuperior.setBackground(Color.WHITE);

        JLabel lblTitulo = new JLabel("📋 Gestión de " + titulo);
        lblTitulo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 24));
        lblTitulo.setForeground(color);

        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelBotones.setBackground(Color.WHITE);

        JButton btnAgregar = new JButton("➕ Agregar " + titulo.substring(0, titulo.length() - 1));
        btnAgregar.setBackground(new Color(76, 175, 80));
        btnAgregar.setForeground(Color.WHITE);
        btnAgregar.setFocusPainted(false);
        btnAgregar.setOpaque(true);
        btnAgregar.setBorderPainted(false);
        btnAgregar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAgregar.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        btnAgregar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JButton btnActualizar = new JButton("🔄 Actualizar Lista");
        btnActualizar.setBackground(new Color(33, 150, 243));
        btnActualizar.setForeground(Color.WHITE);
        btnActualizar.setFocusPainted(false);
        btnActualizar.setOpaque(true);
        btnActualizar.setBorderPainted(false);
        btnActualizar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnActualizar.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        btnActualizar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JButton btnEliminar = new JButton("🗑️ Eliminar");
        btnEliminar.setBackground(new Color(244, 67, 54));
        btnEliminar.setForeground(Color.WHITE);
        btnEliminar.setFocusPainted(false);
        btnEliminar.setOpaque(true);
        btnEliminar.setBorderPainted(false);
        btnEliminar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEliminar.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        btnEliminar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        panelBotones.add(btnAgregar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);

        panelSuperior.add(lblTitulo, BorderLayout.NORTH);
        panelSuperior.add(panelBotones, BorderLayout.CENTER);

        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(40);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabla.setSelectionBackground(color.brighter());
        tabla.setGridColor(new Color(230, 230, 230));
        tabla.setShowGrid(true);

        JTableHeader header = tabla.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 15));
        header.setBackground(Color.WHITE);
        header.setForeground(Color.BLACK);
        header.setPreferredSize(new Dimension(0, 45));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(200, 200, 200)));
        ((DefaultTableCellRenderer)header.getDefaultRenderer()).setHorizontalAlignment(JLabel.CENTER);

        JScrollPane scrollPane = new JScrollPane(tabla);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));

        cargarDatos(sql, modelo);

        // FUNCIONALIDADES DE LOS BOTONES
        btnActualizar.addActionListener(e -> cargarDatos(sql, modelo));

        btnEliminar.addActionListener(e -> {
            int filaSeleccionada = tabla.getSelectedRow();
            if (filaSeleccionada == -1) {
                JOptionPane.showMessageDialog(panel, "Selecciona una fila para eliminar", "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int id = (int) modelo.getValueAt(filaSeleccionada, 0);
            int confirm = JOptionPane.showConfirmDialog(panel,
                    "¿Eliminar el registro con ID " + id + "?",
                    "Confirmar eliminación",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                String tabla_nombre = obtenerNombreTabla(titulo);
                String columna_id = obtenerColumnaId(titulo);
                eliminarRegistro(tabla_nombre, columna_id, id);
                cargarDatos(sql, modelo);
            }
        });

        btnAgregar.addActionListener(e -> {
            mostrarFormularioAgregar(titulo, sql, modelo, columnas);
        });

        panel.add(panelSuperior, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private String obtenerNombreTabla(String titulo) {
        switch(titulo) {
            case "Clientes": return "Clientes";
            case "Vehículos": return "Vehiculos";
            case "Conductores": return "Conductores";
            case "Órdenes": return "Ordenes_de_compra";
            case "Facturación": return "Facturacion";
            default: return "";
        }
    }

    private String obtenerColumnaId(String titulo) {
        switch(titulo) {
            case "Clientes": return "id_cliente";
            case "Vehículos": return "id_vehiculo";
            case "Conductores": return "id_conductor";
            case "Órdenes": return "id_orden";
            case "Facturación": return "id_factura";
            default: return "id";
        }
    }

    private void eliminarRegistro(String tabla, String columnaId, int id) {
        String sql = "DELETE FROM " + tabla + " WHERE " + columnaId + " = ?";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas > 0) {
                JOptionPane.showMessageDialog(this, "✅ Registro eliminado exitosamente");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "❌ Error al eliminar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarFormularioAgregar(String titulo, String sql, DefaultTableModel modelo, String[] columnas) {
        if (titulo.equals("Órdenes")) {
            mostrarFormularioOrden(sql, modelo);
            return;
        } else if (titulo.equals("Facturación")) {
            mostrarFormularioFactura(sql, modelo);
            return;
        }

        JDialog dialogo = new JDialog(this, "Agregar " + titulo.substring(0, titulo.length() - 1), true);
        dialogo.setSize(500, 600);
        dialogo.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);

        JLabel lblTitulo = new JLabel("➕ Nuevo " + titulo.substring(0, titulo.length() - 1));
        lblTitulo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 20));
        lblTitulo.setForeground(new Color(76, 175, 80));
        panel.add(lblTitulo, gbc);

        panel.add(new JSeparator(), gbc);

        Map<String, JTextField> campos = new LinkedHashMap<>();

        for (int i = 1; i < columnas.length; i++) {
            JLabel lbl = new JLabel(columnas[i] + ":");
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
            panel.add(lbl, gbc);

            JTextField txt = new JTextField(20);
            txt.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            txt.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));
            panel.add(txt, gbc);
            campos.put(columnas[i], txt);
        }

        JButton btnGuardar = new JButton("💾 Guardar");
        btnGuardar.setBackground(new Color(76, 175, 80));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);
        btnGuardar.setOpaque(true);
        btnGuardar.setBorderPainted(false);
        btnGuardar.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        btnGuardar.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        btnGuardar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnGuardar.addActionListener(e -> {
            try {
                String tablaDB = obtenerNombreTabla(titulo);
                guardarNuevoRegistro(tablaDB, campos, columnas);
                cargarDatos(sql, modelo);
                dialogo.dispose();
                JOptionPane.showMessageDialog(this, "✅ Registro guardado exitosamente");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialogo, "❌ Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(Box.createVerticalStrut(15), gbc);
        panel.add(btnGuardar, gbc);

        JScrollPane scrollPane = new JScrollPane(panel);
        dialogo.add(scrollPane);
        dialogo.setVisible(true);
    }

    private void mostrarFormularioOrden(String sql, DefaultTableModel modelo) {
        JDialog dialogo = new JDialog(this, "📦 Nueva Orden de Compra", true);
        dialogo.setSize(600, 700);
        dialogo.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);

        JLabel lblTitulo = new JLabel("📦 Nueva Orden de Compra");
        lblTitulo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(156, 39, 176));
        panel.add(lblTitulo, gbc);
        panel.add(new JSeparator(), gbc);

        // ComboBox Cliente
        JLabel lblCliente = new JLabel("Cliente:");
        lblCliente.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(lblCliente, gbc);

        JComboBox<String> cmbCliente = new JComboBox<>();
        cmbCliente.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cargarCombo(cmbCliente, "SELECT id_cliente, nombre FROM Clientes", "id_cliente", "nombre");
        panel.add(cmbCliente, gbc);

        // ComboBox Servicio
        JLabel lblServicio = new JLabel("Servicio:");
        lblServicio.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(lblServicio, gbc);

        JComboBox<String> cmbServicio = new JComboBox<>();
        cmbServicio.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cargarCombo(cmbServicio, "SELECT id_servicio, tipo_servicio FROM Servicios", "id_servicio", "tipo_servicio");
        panel.add(cmbServicio, gbc);

        // ComboBox Vehículo
        JComboBox<String> cmbVehiculo = new JComboBox<>();
        cmbVehiculo.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        /*
         * 1.  Cambia 'activo' por el literal que uses en tu tabla (p. ej. 'disponible')
         * 2.  Concatenamos placa + tipo para que el usuario vea más info
         */
        String sqlVeh = "SELECT id_vehiculo, " +
                "       placa || ' - ' || tipo AS info " +
                "FROM   Vehiculos " +
                "WHERE  estado = 'activo' " +
                "ORDER  BY placa";

        cargarCombo(cmbVehiculo, sqlVeh, "id_vehiculo", "info");

        /* si no hay activos, avisamos y deshabilitamos */
        if (cmbVehiculo.getItemCount() == 0) {
            cmbVehiculo.addItem("0 - No hay vehículos activos");
            cmbVehiculo.setEnabled(false);
        }

        panel.add(cmbVehiculo, gbc);

        // ComboBox Conductor
        JLabel lblConductor = new JLabel("Conductor:");
        lblConductor.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(lblConductor, gbc);

        JComboBox<String> cmbConductor = new JComboBox<>();
        cmbConductor.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cargarCombo(cmbConductor, "SELECT id_conductor, nombre FROM Conductores", "id_conductor", "nombre");
        panel.add(cmbConductor, gbc);

        // ComboBox Estado
        JLabel lblEstado = new JLabel("Estado:");
        lblEstado.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(lblEstado, gbc);

        JComboBox<EstadoOrden> cmbEstado = new JComboBox<>(EstadoOrden.values());
        cmbEstado.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        panel.add(cmbEstado, gbc);

        // Botón Guardar
        JButton btnGuardar = new JButton("💾 Crear Orden");
        btnGuardar.setBackground(new Color(156, 39, 176));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);
        btnGuardar.setOpaque(true);
        btnGuardar.setBorderPainted(false);
        btnGuardar.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        btnGuardar.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        btnGuardar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnGuardar.addActionListener(e -> {
            try {
                if (!cmbVehiculo.isEnabled() || cmbVehiculo.getItemCount() == 0) {
                    JOptionPane.showMessageDialog(dialogo, "❌ No hay vehículos disponibles", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int idCliente = extraerIdCombo(cmbCliente);
                int idServicio = extraerIdCombo(cmbServicio);
                int idVehiculo = extraerIdCombo(cmbVehiculo);
                int idConductor = extraerIdCombo(cmbConductor);
                EstadoOrden estado = (EstadoOrden) cmbEstado.getSelectedItem();

                String sqlInsert = "INSERT INTO Ordenes_de_compra (fecha, id_cliente, id_servicio, id_vehiculo, id_conductor, estado) " +
                        "VALUES (CURRENT_TIMESTAMP, ?, ?, ?, ?, ?)";

                try (Connection conn = Conexion.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                    ps.setInt(1, idCliente);
                    ps.setInt(2, idServicio);
                    ps.setInt(3, idVehiculo);
                    ps.setInt(4, idConductor);
                    ps.setString(5, estado.getValor());
                    ps.executeUpdate();
                }

                cargarDatos(sql, modelo);
                dialogo.dispose();
                JOptionPane.showMessageDialog(this, "✅ Orden creada exitosamente");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialogo, "❌ Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(Box.createVerticalStrut(15), gbc);
        panel.add(btnGuardar, gbc);

        JScrollPane scrollPane = new JScrollPane(panel);
        dialogo.add(scrollPane);
        dialogo.setVisible(true);
    }

    private void mostrarFormularioFactura(String sql, DefaultTableModel modelo) {
        JDialog dialogo = new JDialog(this, "💰 Nueva Factura", true);
        dialogo.setSize(550, 500);
        dialogo.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);

        JLabel lblTitulo = new JLabel("💰 Nueva Factura");
        lblTitulo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(255, 152, 0));
        panel.add(lblTitulo, gbc);
        panel.add(new JSeparator(), gbc);

        // ComboBox Orden (solo completadas sin factura)
        // ----------------------------------------------------------
// ComboBox Orden → solo COMPLETADAS + Servicio que incluye
// ----------------------------------------------------------
        JComboBox<String> cmbOrden = new JComboBox<>();
        cmbOrden.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        /*
         * 1.  Cambia 'completado' por el literal que uses en tu CHECK
         * 2.  Concatenamos:  id-orden  |  cliente  |  tipo-servicio
         */
        String sqlOrdenes = "SELECT o.id_orden, " +
                "       'Orden #' || o.id_orden || ' - ' || " +
                "       c.nombre || ' (' || s.tipo_servicio || ')' AS info " +
                "FROM   Ordenes_de_compra o " +
                "JOIN   Clientes c ON o.id_cliente = c.id_cliente " +
                "JOIN   Servicios s ON o.id_servicio = s.id_servicio " +
                "WHERE  LOWER(o.estado) = 'completado' " +   // ← ajusta literal
                "  AND  NOT EXISTS (SELECT 1 FROM Facturacion f WHERE f.id_orden = o.id_orden) " +
                "ORDER  BY o.id_orden DESC";

        cargarCombo(cmbOrden, sqlOrdenes, "id_orden", "info");

        /* si no hay completadas, avisamos y deshabilitamos */
        if (cmbOrden.getItemCount() == 0) {
            cmbOrden.addItem("0 - No hay órdenes completadas disponibles");
            cmbOrden.setEnabled(false);
        }

        panel.add(cmbOrden, gbc);
        // Campo Total
        JLabel lblTotal = new JLabel("Total:");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(lblTotal, gbc);

        JTextField txtTotal = new JTextField();
        txtTotal.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtTotal.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        panel.add(txtTotal, gbc);

        // ComboBox Forma de Pago
        JLabel lblFormaPago = new JLabel("Forma de Pago:");
        lblFormaPago.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(lblFormaPago, gbc);

        JComboBox<FormaPago> cmbFormaPago = new JComboBox<>(FormaPago.values());
        cmbFormaPago.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        panel.add(cmbFormaPago, gbc);

        // Botón para calcular total automático
        JButton btnCalcular = new JButton("🧮 Calcular Total Automático");
        btnCalcular.setBackground(new Color(33, 150, 243));
        btnCalcular.setForeground(Color.WHITE);
        btnCalcular.setFocusPainted(false);
        btnCalcular.setOpaque(true);
        btnCalcular.setBorderPainted(false);
        btnCalcular.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        btnCalcular.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btnCalcular.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnCalcular.addActionListener(e -> {
            try {
                int idOrden = extraerIdCombo(cmbOrden);
                String sqlPrecio = "SELECT s.precio FROM Ordenes_de_compra o " +
                        "JOIN Servicios s ON o.id_servicio = s.id_servicio WHERE o.id_orden = ?";
                try (Connection conn = Conexion.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sqlPrecio)) {
                    ps.setInt(1, idOrden);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        txtTotal.setText(String.valueOf(rs.getDouble("precio")));
                    }
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialogo, "Error: " + ex.getMessage());
            }
        });
        panel.add(btnCalcular, gbc);

        // Botón Guardar
        JButton btnGuardar = new JButton("💾 Generar Factura");
        btnGuardar.setBackground(new Color(255, 152, 0));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);
        btnGuardar.setOpaque(true);
        btnGuardar.setBorderPainted(false);
        btnGuardar.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        btnGuardar.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        btnGuardar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnGuardar.addActionListener(e -> {
            try {
                String seleccion = (String) cmbOrden.getSelectedItem();
                if (seleccion == null || seleccion.startsWith("0 - No hay")) {
                    JOptionPane.showMessageDialog(dialogo, "❌ No hay órdenes completadas disponibles para facturar", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int idOrden = extraerIdCombo(cmbOrden);
                double total = Double.parseDouble(txtTotal.getText().trim());
                FormaPago formaPago = (FormaPago) cmbFormaPago.getSelectedItem();

                String sqlInsert = "INSERT INTO Facturacion (id_orden, fecha, total, forma_pago) " +
                        "VALUES (?, CURRENT_TIMESTAMP, ?, ?)";

                try (Connection conn = Conexion.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                    ps.setInt(1, idOrden);
                    ps.setDouble(2, total);
                    ps.setString(3, formaPago.getValor());
                    ps.executeUpdate();
                }

                cargarDatos(sql, modelo);
                dialogo.dispose();
                JOptionPane.showMessageDialog(this, "✅ Factura generada exitosamente");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialogo, "❌ El total debe ser un número válido", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialogo, "❌ Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(Box.createVerticalStrut(15), gbc);
        panel.add(btnGuardar, gbc);

        JScrollPane scrollPane = new JScrollPane(panel);
        dialogo.add(scrollPane);
        dialogo.setVisible(true);
    }

    private void cargarCombo(JComboBox<String> combo, String sql, String idCol, String textoCol) {
        combo.removeAllItems();
        try (Connection conn = Conexion.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                combo.addItem(rs.getInt(idCol) + " - " + rs.getString(textoCol));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar datos: " + e.getMessage());
        }
    }

    private int obtenerVehiculoDisponible(String tipo) {
        String sql = "SELECT id_vehiculo FROM Vehiculos WHERE estado = 'disponible' AND tipo = ? LIMIT 1";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tipo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("id_vehiculo");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    private int extraerIdCombo(JComboBox<String> combo) {
        String seleccion = (String) combo.getSelectedItem();
        if (seleccion == null || seleccion.isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar una opción");
        }
        return Integer.parseInt(seleccion.split(" - ")[0]);
    }

    private void guardarNuevoRegistro(String tabla, Map<String, JTextField> campos, String[] columnas) throws SQLException {
        String sqlInsert = "";

        switch(tabla) {
            case "Clientes":
                sqlInsert = "INSERT INTO Clientes (nombre, tipo, direccion, telefono, correo) VALUES (?, ?, ?, ?, ?)";
                try (Connection conn = Conexion.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                    ps.setString(1, campos.get("Nombre").getText().trim());
                    ps.setString(2, campos.get("Tipo").getText().trim());
                    ps.setString(3, campos.get("Dirección").getText().trim());
                    ps.setString(4, campos.get("Teléfono").getText().trim());
                    ps.setString(5, campos.get("Correo").getText().trim());
                    ps.executeUpdate();
                }
                break;
            case "Vehiculos":
                sqlInsert = "INSERT INTO Vehiculos (placa, tipo, capacidad, estado) VALUES (?, ?, ?::numeric, ?)";
                try (Connection conn = Conexion.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                    ps.setString(1, campos.get("Placa").getText().trim());
                    ps.setString(2, campos.get("Tipo").getText().trim());
                    ps.setString(3, campos.get("Capacidad").getText().trim());
                    ps.setString(4, campos.get("Estado").getText().trim());
                    ps.executeUpdate();
                }
                break;
            case "Conductores":
                sqlInsert = "INSERT INTO Conductores (nombre, cedula, licencia, telefono) VALUES (?, ?, ?, ?)";
                try (Connection conn = Conexion.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                    ps.setString(1, campos.get("Nombre").getText().trim());
                    ps.setString(2, campos.get("Cédula").getText().trim());
                    ps.setString(3, campos.get("Licencia").getText().trim());
                    ps.setString(4, campos.get("Teléfono").getText().trim());
                    ps.executeUpdate();
                }
                break;
            default:
                throw new SQLException("Tabla no soportada para inserción");
        }
    }

    private JPanel crearPanelOrdenes() {
        String sql = "SELECT o.id_orden, o.fecha, c.nombre AS cliente, s.tipo_servicio, v.placa, co.nombre AS conductor, o.estado " +
                "FROM Ordenes_de_compra o " +
                "JOIN Clientes c ON o.id_cliente = c.id_cliente " +
                "JOIN Servicios s ON o.id_servicio = s.id_servicio " +
                "JOIN Vehiculos v ON o.id_vehiculo = v.id_vehiculo " +
                "JOIN Conductores co ON o.id_conductor = co.id_conductor " +
                "ORDER BY o.id_orden DESC";

        JPanel panel = crearPanelTabla("Órdenes", sql,
                new String[]{"ID", "Fecha", "Cliente", "Servicio", "Vehículo", "Conductor", "Estado"},
                new Color(156, 39, 176));

        return panel;
    }

    private JPanel crearPanelFacturacion() {
        return crearPanelTabla("Facturación", "SELECT * FROM Facturacion ORDER BY id_factura DESC",
                new String[]{"ID", "ID Orden", "Fecha", "Total", "Forma Pago"},
                new Color(255, 152, 0));
    }

    private void cargarDatos(String sql, DefaultTableModel modelo) {
        modelo.setRowCount(0);
        try (Connection conn = Conexion.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            while (rs.next()) {
                Object[] fila = new Object[columnCount];
                for (int i = 0; i < columnCount; i++) {
                    fila[i] = rs.getObject(i + 1);
                }
                modelo.addRow(fila);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar datos: " + e.getMessage());
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// CLASE MAIN
// ═══════════════════════════════════════════════════════════════════════════
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.metal.MetalLookAndFeel");
        } catch (Exception e) {
            e.printStackTrace();
        }

        UIManager.put("Button.background", new javax.swing.plaf.ColorUIResource(java.awt.Color.WHITE));
        UIManager.put("Button.foreground", new javax.swing.plaf.ColorUIResource(java.awt.Color.BLACK));
        UIManager.put("Button.font", new javax.swing.plaf.FontUIResource("Segoe UI Emoji", java.awt.Font.PLAIN, 14));
        UIManager.put("Label.font", new javax.swing.plaf.FontUIResource("Segoe UI Emoji", java.awt.Font.PLAIN, 14));

        javax.swing.SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}