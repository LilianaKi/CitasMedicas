package Reportes;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import Arrays.GestionCitas;
import MODELO.CitaMedicaDTO;

public class ReporteCitas {

    private GestionCitas gestionCitas;

    public ReporteCitas(GestionCitas gc) {
        this.gestionCitas = gc;
    }

    public void generarReporte(String archivoSalida) {
        try {
            Document documento = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(documento, new FileOutputStream(archivoSalida));
            documento.open();

            Font fuenteTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLUE);
            Paragraph titulo = new Paragraph("Reporte General de Citas Médicas", fuenteTitulo);
            titulo.setAlignment(Element.ALIGN_CENTER);
            documento.add(titulo);

            // Fecha impresión
            Font fuenteFecha = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.DARK_GRAY);
            String fechaImpresion = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
            Paragraph fecha = new Paragraph("Fecha de impresión: " + fechaImpresion, fuenteFecha);
            fecha.setAlignment(Element.ALIGN_RIGHT);
            documento.add(fecha);

            documento.add(Chunk.NEWLINE);

            PdfPTable tabla = new PdfPTable(8);
            tabla.setWidthPercentage(100);
            tabla.setWidths(new float[]{2, 3, 3, 3, 2, 2, 4, 2});

            tabla.addCell("Código");
            tabla.addCell("Paciente");
            tabla.addCell("Especialidad");
            tabla.addCell("Doctor");
            tabla.addCell("Fecha");
            tabla.addCell("Hora");
            tabla.addCell("Motivo");
            tabla.addCell("Estado");

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

            ArrayList<CitaMedicaDTO> listaCitas = gestionCitas.getListaCitas();
            if (listaCitas.isEmpty()) {
                PdfPCell celda = new PdfPCell(new Phrase("No hay citas registradas"));
                celda.setColspan(8);
                celda.setHorizontalAlignment(Element.ALIGN_CENTER);
                tabla.addCell(celda);
            } else {
                for (CitaMedicaDTO cita : listaCitas) {
                    tabla.addCell(cita.getCodigo());
                    tabla.addCell(cita.getPaciente());
                    tabla.addCell(cita.getEspecialidad());
                    tabla.addCell(cita.getDoctor());
                    tabla.addCell(cita.getFecha() != null ? sdf.format(cita.getFecha()) : "N/A");
                    tabla.addCell(cita.getHora());
                    tabla.addCell(cita.getMotivo());
                    tabla.addCell(cita.getEstado());
                }
            }

            documento.add(tabla);
            documento.close();

            System.out.println("Reporte de citas generado: " + archivoSalida);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
