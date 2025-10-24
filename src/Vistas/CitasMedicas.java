
package Vistas;
import MODELO.CitaMedicaDTO;
import MODELO.clsDoctorDTO;
import MODELO.HorarioDTO;
import Arrays.GestionCitas;
import Arrays.GestorPacientes;
import Arrays.clsDoctorMetodos;
import Arrays.HorariosArray;
import MODELO.PacienteDTO;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class CitasMedicas extends javax.swing.JFrame {
    
   // Gestores
    private GestionCitas gestorCitas;
    private GestorPacientes gestorPacientes;
    private clsDoctorMetodos gestorDoctores;
    private HorariosArray gestorHorarios;
    private DefaultTableModel modeloTabla;

    public CitasMedicas() {
        initComponents();
        cbxOrdenar.addItem("Apellido");
        cbxOrdenar.addItem("Fecha");
        
        gestorCitas = new GestionCitas();
        gestorPacientes = new GestorPacientes();
        gestorDoctores = new clsDoctorMetodos();
        gestorHorarios = new HorariosArray();
        modeloTabla = (DefaultTableModel) tblCitas.getModel();

        cargarPacientes();
        cargarEspecialidades();
        cargarDoctores();
        cargarHoras();
        cargarTabla();
        generarCodigoCita();
        
        // Listener para ordenar
        cbxOrdenar.addActionListener(e -> {
            ArrayList<CitaMedicaDTO> lista = gestorCitas.getListaCitas();
            String criterio = cbxOrdenar.getSelectedItem().toString();
            if (criterio.equals("Apellido")) {
                ordenarPorApellido(lista);
            } else if (criterio.equals("Fecha")) {
                ordenarPorFecha(lista);
            }
            cargarTabla(); // Refresca la tabla con la lista ya ordenada
        });

        // Listener para buscar
        btnBuscar.addActionListener(e -> {
            String texto = txtBuscar.getText().trim();
            buscarCitas(texto);
        });

        // Listeners para combos dependientes
        cbxEspC.addActionListener(e -> cargarDoctores());
        cbxDoctoresC.addActionListener(e -> cargarHoras());
        jdFechaC.addPropertyChangeListener("date", evt -> cargarHoras());
    }

    // Cargar pacientes en el combo
    private void cargarPacientes() {
        cbxPacienteC.removeAllItems();
        for (PacienteDTO p : gestorPacientes.getListaPacientes()) {
            cbxPacienteC.addItem(p.getNombre() + " " + p.getApellido());
        }
    }

    // Cargar especialidades únicas de los doctores
    private void cargarEspecialidades() {
        cbxEspC.removeAllItems();
        Set<String> especialidades = new HashSet<>();
        for (clsDoctorDTO d : gestorDoctores.getListaDoctores()) {
            especialidades.add(d.getEspecialidad());
        }
        for (String esp : especialidades) {
            cbxEspC.addItem(esp);
        }
    }

    // Cargar doctores filtrados por especialidad seleccionada
    private void cargarDoctores() {
        cbxDoctoresC.removeAllItems();
        String especialidadSeleccionada = (String) cbxEspC.getSelectedItem();
        if (especialidadSeleccionada == null) return;
        for (clsDoctorDTO d : gestorDoctores.getListaDoctores()) {
            if (d.getEspecialidad().equals(especialidadSeleccionada)) {
                cbxDoctoresC.addItem(d.getNombre() + " " + d.getApellidos());
            }
        }
    }

    // Cargar horarios disponibles para el doctor y fecha seleccionados
    private void cargarHoras() {
        cbxHoraC.removeAllItems();
        String doctorSeleccionado = (String) cbxDoctoresC.getSelectedItem();
        Date fechaSeleccionada = jdFechaC.getDate();
        if (doctorSeleccionado == null || fechaSeleccionada == null) {
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        boolean hayHorarios = false;
        for (HorarioDTO h : gestorHorarios.getListaHorarios()) {
            if (h.getDoctor().equals(doctorSeleccionado)
                    && sdf.format(h.getDia()).equals(sdf.format(fechaSeleccionada))) {
                // Verifica si ese horario ya está ocupado en citas
                boolean ocupado = false;
                for (CitaMedicaDTO c : gestorCitas.getListaCitas()) {
                    if (c.getDoctor().equals(doctorSeleccionado)
                            && sdf.format(c.getFecha()).equals(sdf.format(fechaSeleccionada))
                            && c.getHora().equals(h.getHoraInicio())) {
                        ocupado = true;
                        break;
                    }
                }
                if (!ocupado) {
                    cbxHoraC.addItem(h.getHoraInicio());
                    hayHorarios = true;
                }
            }
        }
        if (!hayHorarios) {
            cbxHoraC.addItem("No hay horarios disponibles");
            cbxHoraC.setEnabled(false);
        } else {
            cbxHoraC.setEnabled(true);
        }

    }

    private void generarCodigoCita() {
        txtCodigoC.setText(gestorCitas.generarCodigo());
        txtCodigoC.setEditable(false);
    }

    private boolean validarCampos() {
        if (cbxPacienteC.getSelectedIndex() == -1 ||
            cbxEspC.getSelectedIndex() == -1 ||
            cbxDoctoresC.getSelectedIndex() == -1 ||
            jdFechaC.getDate() == null ||
            cbxHoraC.getSelectedIndex() == -1 ||
            txtMotivo.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios.");
            return false;
        }
        String hora = cbxHoraC.getSelectedItem().toString();
        if (!hora.matches("^([01]?\\d|2[0-3]):[0-5]\\d$")) {
            JOptionPane.showMessageDialog(this, "La hora debe tener formato HH:mm (24h).");
            return false;
        }
        return true;
    }

    private void limpiarCampos() {
        generarCodigoCita();
        cargarPacientes();
        cargarEspecialidades();
        cargarDoctores();
        cargarHoras();

        if (cbxPacienteC.getItemCount() > 0) {
            cbxPacienteC.setSelectedIndex(0);
        }
        if (cbxEspC.getItemCount() > 0) {
            cbxEspC.setSelectedIndex(0);
        }
        if (cbxDoctoresC.getItemCount() > 0) {
            cbxDoctoresC.setSelectedIndex(0);
        }
        jdFechaC.setDate(null);
        if (cbxHoraC.isEnabled() && cbxHoraC.getItemCount() > 0) {
            cbxHoraC.setSelectedIndex(0);
        }
        txtMotivo.setText("");
    }
    private void cargarTabla() {
        cargarTabla(gestorCitas.getListaCitas());
    }


    private void cargarTabla(List<CitaMedicaDTO> lista) {
    modeloTabla.setRowCount(0);
    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
    for (CitaMedicaDTO c : lista) {
        modeloTabla.addRow(new Object[]{
            c.getCodigo(),
            c.getPaciente(),
            c.getEspecialidad(),
            c.getDoctor(),
            sdf.format(c.getFecha()),
            c.getHora(),
            c.getMotivo(),
            c.getEstado()
        });
    }
}

    // Ordena la lista de citas por el apellido del paciente usando burbuja
private void ordenarPorApellido(ArrayList<CitaMedicaDTO> lista) {
    for (int i = 0; i < lista.size() - 1; i++) {
        for (int j = 0; j < lista.size() - i - 1; j++) {
            String apellido1 = obtenerApellido(lista.get(j).getPaciente());
            String apellido2 = obtenerApellido(lista.get(j+1).getPaciente());
            if (apellido1.compareToIgnoreCase(apellido2) > 0) {
                // Intercambia
                CitaMedicaDTO temp = lista.get(j);
                lista.set(j, lista.get(j+1));
                lista.set(j+1, temp);
            }
        }
    }
}

// Extrae el apellido del campo paciente (asume formato "Nombre Apellido")
private String obtenerApellido(String nombreCompleto) {
    String[] partes = nombreCompleto.trim().split(" ");
    return partes.length > 1 ? partes[partes.length - 1] : partes[0];
}
// Ordena la lista de citas por fecha usando burbuja
private void ordenarPorFecha(ArrayList<CitaMedicaDTO> lista) {
    for (int i = 0; i < lista.size() - 1; i++) {
        for (int j = 0; j < lista.size() - i - 1; j++) {
            if (lista.get(j).getFecha().after(lista.get(j+1).getFecha())) {
                CitaMedicaDTO temp = lista.get(j);
                lista.set(j, lista.get(j+1));
                lista.set(j+1, temp);
            }
        }
    }
}
// Busca citas que coincidan con el texto en paciente, doctor, especialidad o motivo
private void buscarCitas(String texto) {
    ArrayList<CitaMedicaDTO> resultados = new ArrayList<>();
    for (CitaMedicaDTO c : gestorCitas.getListaCitas()) {
        if (c.getPaciente().toLowerCase().contains(texto.toLowerCase()) ||
            c.getDoctor().toLowerCase().contains(texto.toLowerCase()) ||
            c.getEspecialidad().toLowerCase().contains(texto.toLowerCase()) ||
            c.getMotivo().toLowerCase().contains(texto.toLowerCase())) {
            resultados.add(c);
        }
    }
    cargarTabla(resultados); // Muestra solo los resultados encontrados
}


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        cbxDoctoresC = new javax.swing.JComboBox<>();
        cbxEspC = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblCitas = new javax.swing.JTable();
        btnGuardarC = new javax.swing.JButton();
        btnEditarC = new javax.swing.JButton();
        btnModificarC = new javax.swing.JButton();
        btnEliminarC = new javax.swing.JButton();
        btnAtender = new javax.swing.JButton();
        jLabel10 = new javax.swing.JLabel();
        cbxOrdenar = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        txtCodigoC = new javax.swing.JTextField();
        cbxHoraC = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        cbxPacienteC = new javax.swing.JComboBox<>();
        jLabel9 = new javax.swing.JLabel();
        txtMotivo = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        txtBuscar = new javax.swing.JTextField();
        btnBuscar = new javax.swing.JButton();
        btnRestablecer = new javax.swing.JButton();
        jdFechaC = new com.toedter.calendar.JDateChooser();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(153, 153, 153));

        jLabel1.setFont(new java.awt.Font("Times New Roman", 1, 36)); // NOI18N
        jLabel1.setText("Citas Medicas");

        jLabel2.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel2.setText("Hora:");

        jLabel4.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel4.setText("Especialidad:");

        jLabel5.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel5.setText("Doctor:");

        jLabel6.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel6.setText("Fecha:");

        cbxDoctoresC.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N

        cbxEspC.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N

        tblCitas.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        tblCitas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Código", "Paciente", "Especialidad", "Doctor", "Fecha", "Hora", "Motivo", "Estado"
            }
        ));
        jScrollPane1.setViewportView(tblCitas);

        btnGuardarC.setBackground(new java.awt.Color(204, 204, 0));
        btnGuardarC.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        btnGuardarC.setText("Guardar");
        btnGuardarC.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarCActionPerformed(evt);
            }
        });

        btnEditarC.setBackground(new java.awt.Color(204, 204, 0));
        btnEditarC.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        btnEditarC.setText("Editar");
        btnEditarC.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditarCActionPerformed(evt);
            }
        });

        btnModificarC.setBackground(new java.awt.Color(204, 204, 0));
        btnModificarC.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        btnModificarC.setText("Modificar");
        btnModificarC.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnModificarCActionPerformed(evt);
            }
        });

        btnEliminarC.setBackground(new java.awt.Color(204, 204, 0));
        btnEliminarC.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        btnEliminarC.setText("Eliminar");
        btnEliminarC.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarCActionPerformed(evt);
            }
        });

        btnAtender.setBackground(new java.awt.Color(0, 102, 204));
        btnAtender.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        btnAtender.setForeground(new java.awt.Color(255, 255, 255));
        btnAtender.setText("Atender");
        btnAtender.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAtenderActionPerformed(evt);
            }
        });

        jLabel10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/Volver.png"))); // NOI18N
        jLabel10.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel10MouseClicked(evt);
            }
        });

        cbxOrdenar.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        cbxOrdenar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbxOrdenarActionPerformed(evt);
            }
        });

        jLabel3.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel3.setText("Ordenar tabla por:");

        jLabel7.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel7.setText("Código:");

        jLabel8.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel8.setText("Paciente:");

        jLabel9.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel9.setText("Motivo:");

        jLabel11.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel11.setText("Buscar por: ");

        btnBuscar.setText("Buscar");

        btnRestablecer.setText("Restablecer");
        btnRestablecer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRestablecerActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(75, 75, 75)
                        .addComponent(jLabel7)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCodigoC, javax.swing.GroupLayout.PREFERRED_SIZE, 172, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addComponent(jLabel10)
                        .addGap(163, 163, 163)
                        .addComponent(jLabel1))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(36, 36, 36)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                    .addComponent(btnModificarC)
                                    .addGap(56, 56, 56)
                                    .addComponent(btnEliminarC)
                                    .addGap(62, 62, 62)
                                    .addComponent(btnEditarC))
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addComponent(jLabel9)
                                        .addComponent(jLabel8)
                                        .addComponent(jLabel4)
                                        .addComponent(jLabel6))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                                .addComponent(cbxEspC, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGroup(jPanel1Layout.createSequentialGroup()
                                                    .addGap(6, 6, 6)
                                                    .addComponent(jdFechaC, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                                .addComponent(jLabel5)
                                                .addComponent(jLabel2))
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                                .addComponent(cbxDoctoresC, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addComponent(cbxHoraC, javax.swing.GroupLayout.PREFERRED_SIZE, 224, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                        .addComponent(cbxPacienteC, javax.swing.GroupLayout.PREFERRED_SIZE, 171, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(txtMotivo)))
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addGap(40, 40, 40)
                                    .addComponent(btnGuardarC)))
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 607, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addComponent(jLabel11)
                                        .addComponent(jLabel3))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(cbxOrdenar, 0, 139, Short.MAX_VALUE)
                                        .addComponent(txtBuscar))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(btnRestablecer, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(btnBuscar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                    .addGap(122, 122, 122)
                                    .addComponent(btnAtender))))))
                .addContainerGap(54, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(jLabel10))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtCodigoC, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(cbxPacienteC, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel4)
                        .addComponent(cbxEspC, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel5)
                        .addComponent(cbxDoctoresC, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel2)
                        .addComponent(cbxHoraC, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(jdFechaC, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel6)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(txtMotivo, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardarC)
                    .addComponent(btnModificarC)
                    .addComponent(btnEliminarC)
                    .addComponent(btnEditarC))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(cbxOrdenar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAtender)
                    .addComponent(btnRestablecer))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBuscar))
                .addContainerGap(19, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 16, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 6, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnGuardarCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarCActionPerformed
        // Validar que los campos obligatorios estén completos
        if (!validarCampos()) {
            return;
        }

        // Crear el objeto CitaMedicaDTO usando el constructor sin estado
        CitaMedicaDTO cita = new CitaMedicaDTO(
                txtCodigoC.getText(),
                cbxPacienteC.getSelectedItem().toString(),
                cbxEspC.getSelectedItem().toString(),
                cbxDoctoresC.getSelectedItem().toString(),
                jdFechaC.getDate(),
                cbxHoraC.getSelectedItem().toString(),
                txtMotivo.getText()
        );
         System.out.println("Estado de la cita creada: '" + cita.getEstado() + "'");

        // Intentar agregar la cita a la lista y guardar en archivo
        boolean agregado = gestorCitas.agregarCita(cita);

        if (agregado) {
            cargarTabla();      // Actualizar la tabla con las citas actuales
            limpiarCampos();    // Limpiar los campos del formulario para nueva entrada
            JOptionPane.showMessageDialog(this, "Cita registrada correctamente.");
        } else {
            JOptionPane.showMessageDialog(this, "Error al registrar la cita. Verifique los datos.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnGuardarCActionPerformed

    private void btnEditarCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarCActionPerformed
   int fila = tblCitas.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una cita para editar.");
            return;
        }
        txtCodigoC.setText(tblCitas.getValueAt(fila, 0).toString());
        cbxPacienteC.setSelectedItem(tblCitas.getValueAt(fila, 1).toString());
        cbxEspC.setSelectedItem(tblCitas.getValueAt(fila, 2).toString());
        cbxDoctoresC.setSelectedItem(tblCitas.getValueAt(fila, 3).toString());
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            Date fecha = sdf.parse(tblCitas.getValueAt(fila, 4).toString());
            jdFechaC.setDate(fecha);
        } catch (Exception e) {
            jdFechaC.setDate(null);
        }
        cbxHoraC.setSelectedItem(tblCitas.getValueAt(fila, 5).toString());
        txtMotivo.setText(tblCitas.getValueAt(fila, 6).toString());
    
    }//GEN-LAST:event_btnEditarCActionPerformed

    private void btnModificarCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModificarCActionPerformed
    if (!validarCampos()) return;
        CitaMedicaDTO cita = new CitaMedicaDTO(
            txtCodigoC.getText(),
            cbxPacienteC.getSelectedItem().toString(),
            cbxEspC.getSelectedItem().toString(),
            cbxDoctoresC.getSelectedItem().toString(),
            jdFechaC.getDate(),
            cbxHoraC.getSelectedItem().toString(),
            txtMotivo.getText()
        );
        gestorCitas.modificarCita(cita);
        cargarTabla();
        limpiarCampos();
        JOptionPane.showMessageDialog(this, "Cita modificada correctamente.");
    }//GEN-LAST:event_btnModificarCActionPerformed

    private void btnEliminarCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarCActionPerformed
   int fila = tblCitas.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una cita para eliminar.");
            return;
        }
        String codigo = tblCitas.getValueAt(fila, 0).toString();
        int confirmar = JOptionPane.showConfirmDialog(this, "¿Está seguro de eliminar la cita " + codigo + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirmar == JOptionPane.YES_OPTION) {
            gestorCitas.eliminarCita(codigo);
            cargarTabla();
            limpiarCampos();
            JOptionPane.showMessageDialog(this, "Cita eliminada correctamente.");
        }
    }//GEN-LAST:event_btnEliminarCActionPerformed

    private void jLabel10MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel10MouseClicked
        new MenuPrincipal().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jLabel10MouseClicked

    private void cbxOrdenarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbxOrdenarActionPerformed
    //actualizarTabla();
    }//GEN-LAST:event_cbxOrdenarActionPerformed

    private void btnRestablecerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRestablecerActionPerformed
          txtBuscar.setText("");   // Limpia el campo de búsqueda
    cargarTabla();           // Vuelve a mostrar todos los registros

    }//GEN-LAST:event_btnRestablecerActionPerformed

    private void btnAtenderActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAtenderActionPerformed
        int fila = tblCitas.getSelectedRow();
    if (fila == -1) {
        JOptionPane.showMessageDialog(this, "Seleccione una cita para atender.");
        return;
    }
    String codigo = tblCitas.getValueAt(fila, 0).toString();
    CitaMedicaDTO citaSeleccionada = null;
    for (CitaMedicaDTO c : gestorCitas.getListaCitas()) {
        if (c.getCodigo().equals(codigo)) {
            citaSeleccionada = c;
            break;
        }
    }
    if (citaSeleccionada != null) {
        AtenderCita atender = new AtenderCita(citaSeleccionada, gestorCitas);
        atender.setVisible(true);
    }
    }//GEN-LAST:event_btnAtenderActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(CitasMedicas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(CitasMedicas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(CitasMedicas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(CitasMedicas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new CitasMedicas().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAtender;
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnEditarC;
    private javax.swing.JButton btnEliminarC;
    private javax.swing.JButton btnGuardarC;
    private javax.swing.JButton btnModificarC;
    private javax.swing.JButton btnRestablecer;
    private javax.swing.JComboBox<String> cbxDoctoresC;
    private javax.swing.JComboBox<String> cbxEspC;
    private javax.swing.JComboBox<String> cbxHoraC;
    private javax.swing.JComboBox<String> cbxOrdenar;
    private javax.swing.JComboBox<String> cbxPacienteC;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private com.toedter.calendar.JDateChooser jdFechaC;
    private javax.swing.JTable tblCitas;
    private javax.swing.JTextField txtBuscar;
    private javax.swing.JTextField txtCodigoC;
    private javax.swing.JTextField txtMotivo;
    // End of variables declaration//GEN-END:variables
}
