package Reportes;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import Arrays.GestorPacientes;
import Arrays.GestionCitas;
import MODELO.CitaMedicaDTO;
import MODELO.PacienteDTO;

public class ReportePacientesConCantidad {

    private GestorPacientes gestorPacientes;
    private GestionCitas gestionCitas;

    public ReportePacientesConCantidad(GestorPacientes gp, GestionCitas gc) {
        this.gestorPacientes = gp;
        this.gestionCitas = gc;
    }

    public void generarReporte(String archivoSalida) {
        try {
            Document documento = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(documento, new FileOutputStream(archivoSalida));
            documento.open();

            // Configuración de fuente y título
            Font fuenteTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLUE);
            Paragraph titulo = new Paragraph("Reporte de Pacientes y Cantidad de Citas", fuenteTitulo);
            titulo.setAlignment(Element.ALIGN_CENTER);
            documento.add(titulo);

            // Fecha impresión
            Font fuenteFecha = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.DARK_GRAY);
            String fechaImpresion = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
            Paragraph fecha = new Paragraph("Fecha de impresión: " + fechaImpresion, fuenteFecha);
            fecha.setAlignment(Element.ALIGN_RIGHT);
            documento.add(fecha);

            documento.add(Chunk.NEWLINE);

            List<PacienteDTO> pacientes = gestorPacientes.getListaPacientes();
            List<CitaMedicaDTO> citas = gestionCitas.getListaCitas();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

            // Mapa para contar cantidad de citas por paciente (clave: nombre completo en la cita)
            Map<String, Integer> cantidadCitasPorPaciente = new HashMap<>();
            for (CitaMedicaDTO cita : citas) {
                cantidadCitasPorPaciente.merge(cita.getPaciente(), 1, Integer::sum);
            }

            // Tabla columnas: Código Cita | Nombre PacienteDTO | Especialidad | Doctor | Fecha | Cantidad total citas (solo primera fila paciente)
            PdfPTable tabla = new PdfPTable(6);
            tabla.setWidthPercentage(100);
            tabla.setWidths(new float[] { 2, 4, 3, 3, 2, 2 });

            tabla.addCell("Código Cita");
            tabla.addCell("Nombre Paciente");
            tabla.addCell("Especialidad");
            tabla.addCell("Doctor");
            tabla.addCell("Fecha");
            tabla.addCell("Cantidad Citas");

            Set<String> pacientesProcesados = new HashSet<>();

            for (CitaMedicaDTO cita : citas) {
                // Buscar paciente que coincida en nombre completo
                PacienteDTO paciente = pacientes.stream()
                    .filter(p -> (p.getNombre().trim() + " " + p.getApellido().trim())
                                   .equalsIgnoreCase(cita.getPaciente().trim()))
                    .findFirst().orElse(null);

                String nombreCompleto = (paciente != null) ? paciente.getNombre() + " " + paciente.getApellido() : cita.getPaciente();

                tabla.addCell(cita.getCodigo());
                tabla.addCell(nombreCompleto);
                tabla.addCell(cita.getEspecialidad());
                tabla.addCell(cita.getDoctor());
                tabla.addCell(cita.getFecha() != null ? sdf.format(cita.getFecha()) : "N/A");

                if (!pacientesProcesados.contains(cita.getPaciente())) {
                    tabla.addCell(String.valueOf(cantidadCitasPorPaciente.getOrDefault(cita.getPaciente(), 0)));
                    pacientesProcesados.add(cita.getPaciente());
                } else {
                    tabla.addCell("");
                }
            }

            documento.add(tabla);
            documento.close();

            System.out.println("Reporte generado correctamente: " + archivoSalida);

        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
