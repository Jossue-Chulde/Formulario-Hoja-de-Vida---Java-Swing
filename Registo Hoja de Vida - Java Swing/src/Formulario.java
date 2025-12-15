import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public class Formulario extends JFrame {
    private DefaultTableModel modeloTabla;

    private JPanel panel1;
    private JPanel panelPrincipal;
    private JPanel panelFormulario;
    private JTextField txtNombre;
    private JTextField txtApellidos;
    private JScrollPane scrollTabla;
    private JTable tablaFormulario;
    private JPanel panelBotones;
    private JButton btnGuardar;
    private JButton btnLimpiar;
    private JButton btnActualizar;
    private JButton btnSalir;
    private JTextField txtEmail;
    private JTextField txtTelefono;
    private JCheckBox chkLeer;
    private JCheckBox chkViajar;
    private JCheckBox chkDeportes;
    private JTextArea txtAreaExpeLab_PerfPers;
    private JRadioButton rdbMasculino;
    private JRadioButton rdbFemenino;
    private JRadioButton rdbOtro;
    private JComboBox<String> cbxNivelInstitucion;
    private JCheckBox chkDibujar;
    private JCheckBox chkCocinar;
    private ButtonGroup grupoGenero;

    public Formulario() throws HeadlessException {
        setTitle("Formulario Hoja de Vida");
        setContentPane(panel1);
        setSize(920, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        inicializarComponentes();
        inicializarTabla();
        configurarEventos();
    }

    private void inicializarComponentes() {
        grupoGenero = new ButtonGroup();
        grupoGenero.add(rdbMasculino);
        grupoGenero.add(rdbFemenino);
        grupoGenero.add(rdbOtro);

        String[] niveles = {"Bachiller", "Tercer Nivel (Universitario)", "Maestria", "Doctorado"};
        cbxNivelInstitucion.setModel(new DefaultComboBoxModel<>(niveles));
    }

    private void inicializarTabla() {
        String[] columnas = {"Nombres", "Apellidos", "Email", "Hobbies", "Género", "Experiencia Laboral", "Nivel Institución"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaFormulario.setModel(modeloTabla);
        tablaFormulario.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaFormulario.getColumnModel().getColumn(0).setPreferredWidth(100);
        tablaFormulario.getColumnModel().getColumn(1).setPreferredWidth(100);
        tablaFormulario.getColumnModel().getColumn(2).setPreferredWidth(150);
        tablaFormulario.getColumnModel().getColumn(3).setPreferredWidth(150);
        tablaFormulario.getColumnModel().getColumn(4).setPreferredWidth(80);
        tablaFormulario.getColumnModel().getColumn(5).setPreferredWidth(200);
        tablaFormulario.getColumnModel().getColumn(6).setPreferredWidth(150);
    }

    private void configurarEventos() {
        btnGuardar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                guardarHojaVida();
            }
        });

        btnLimpiar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                limpiarFormulario();
            }
        });

        btnActualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarDatosDesdeArchivo();
            }
        });

        btnSalir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                salirAplicacion();
            }
        });
    }

    private void guardarHojaVida() {
        try {
            if (txtNombre.getText().trim().isEmpty() || txtApellidos.getText().trim().isEmpty()) {
                mostrarError("Los campos Nombre y Apellidos son obligatorios");
                return;
            }
            String email = txtEmail.getText().trim();
            if (!email.isEmpty() && !email.contains("@")) {
                mostrarError("El formato del email no es válido");
                return;
            }
            String nombres = txtNombre.getText().trim();
            String apellidos = txtApellidos.getText().trim();
            String telefono = txtTelefono.getText().trim();
            String hobbies = obtenerHobbiesSeleccionados();
            String genero = obtenerGeneroSeleccionado();
            String experiencia = txtAreaExpeLab_PerfPers.getText().trim();
            String nivelInstitucion = (String) cbxNivelInstitucion.getSelectedItem();
            Object[] fila = {nombres, apellidos, email, hobbies, genero, experiencia, nivelInstitucion != null ? nivelInstitucion : ""};
            modeloTabla.addRow(fila);
            guardarEnArchivo(nombres, apellidos, email, telefono, hobbies, genero, experiencia, nivelInstitucion);
            mostrarExito("Datos guardados correctamente");
        } catch (Exception ex) {
            mostrarError("Error al guardar: " + ex.getMessage());
        }
    }

    private void guardarEnArchivo(String nombres, String apellidos, String email, String telefono, String hobbies, String genero, String experiencia, String nivelInstitucion) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("Datos Formulario.txt", true))) {
            writer.write(nombres + "|" + apellidos + "|" + email + "|" + telefono + "|" +
                    hobbies + "|" + genero + "|" + experiencia + "|" + nivelInstitucion);
            writer.newLine();
        } catch (IOException e) {
            mostrarError("Error al guardar en archivo: " + e.getMessage());
        }
    }

    private void cargarDatosDesdeArchivo() {
        File archivo = new File("Datos Formulario.txt");
        if (!archivo.exists()) {
            mostrarInfo("No existen registros");
            return;
        }
        modeloTabla.setRowCount(0);
        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String linea;
            int registrosCargados = 0;
            while ((linea = reader.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }
                String[] datos = linea.split("\\|", -1);
                if (datos.length >= 8) {
                    Object[] fila = {datos[0], datos[1], datos[2], datos[4], datos[5], datos[6], datos[7]};
                    modeloTabla.addRow(fila);
                    registrosCargados++;
                }
            }

            if (registrosCargados > 0) {
                mostrarExito("Se cargaron " + registrosCargados + " registros");
            } else {
                mostrarInfo("No hay registros todavia");
            }
        } catch (IOException e) {
            mostrarError("Error al leer archivo: " + e.getMessage());
        }
    }

    private String obtenerGeneroSeleccionado() {
        if (rdbMasculino.isSelected()) {
            return "Masculino";
        } else if (rdbFemenino.isSelected()) {
            return "Femenino";
        } else if (rdbOtro.isSelected()) {
            return "Otro";
        } else {
            return "No especificado";
        }
    }

    private String obtenerHobbiesSeleccionados() {
        List<String> hobbies = new ArrayList<>();
        if (chkDibujar.isSelected()) hobbies.add("Dibujar");
        if (chkCocinar.isSelected()) hobbies.add("Cocinar");
        if (chkLeer.isSelected()) hobbies.add("Leer");
        if (chkViajar.isSelected()) hobbies.add("Viajar");
        if (chkDeportes.isSelected()) hobbies.add("Deportes");
        if (hobbies.isEmpty()) {
            return "Ninguno";
        }
        return String.join(", ", hobbies);
    }

    private void limpiarFormulario() {
        txtNombre.setText("");
        txtApellidos.setText("");
        txtEmail.setText("");
        txtTelefono.setText("");
        txtAreaExpeLab_PerfPers.setText("");
        grupoGenero.clearSelection();
        chkDibujar.setSelected(false);
        chkCocinar.setSelected(false);
        chkLeer.setSelected(false);
        chkViajar.setSelected(false);
        chkDeportes.setSelected(false);
        cbxNivelInstitucion.setSelectedIndex(0);
        tablaFormulario.clearSelection();
        mostrarInfo("Formulario limpiado");
    }
    private void salirAplicacion() {
        int confirmacion = JOptionPane.showConfirmDialog(this, "¿Está seguro que desea salir?", "Confirmar salida", JOptionPane.YES_NO_OPTION);
        if (confirmacion == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE
        );
    }

    private void mostrarExito(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Éxito", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarInfo(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] arg) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    Formulario forma = new Formulario();
                    forma.setVisible(true);
                } catch (HeadlessException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private void createUIComponents() {
    }
}