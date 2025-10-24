package Reportes;

import java.util.List;
import java.util.*;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import MODELO.CitaMedicaDTO;

public class ReporteCitasPorEstado extends GeneradorPDF {

    private List<CitaMedicaDTO> listaCitas;

    public ReporteCitasPorEstado(List<CitaMedicaDTO> citas) {
        this.listaCitas = citas;
    }

    @Override
    public void generarContenido() throws Exception {
        // Contador por estados
        Map<String, Integer> contador = new HashMap<>();
        contador.put("Pendiente", 0);
        contador.put("Atendida", 0);
        contador.put("Cancelada", 0);

        for (CitaMedicaDTO cita : listaCitas) {
            String estado = cita.getEstado(); // asumiendo método getEstado()
            contador.put(estado, contador.getOrDefault(estado, 0) + 1);
        }

        // Fuente titulo azul grande
        Font fuenteTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLUE);
        Paragraph titulo = new Paragraph("Reporte: Citas por Estado", fuenteTitulo);
        titulo.setAlignment(Element.ALIGN_CENTER);
        document.add(titulo);

        // Fecha de impresión (formato legible y alineado a la derecha)
        Font fuenteFecha = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.DARK_GRAY);
        String fechaImpresion = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
        Paragraph fecha = new Paragraph("Fecha de impresión: " + fechaImpresion, fuenteFecha);
        fecha.setAlignment(Element.ALIGN_RIGHT);
        document.add(fecha);

        document.add(Chunk.NEWLINE);

        // Tabla 2 columnas Estado | Cantidad
        PdfPTable tabla = new PdfPTable(2);
        tabla.setWidthPercentage(50);
        tabla.setHorizontalAlignment(Element.ALIGN_CENTER);
        tabla.setWidths(new float[]{3,2});

        // Encabezados con fondo gris claro
        Font fuenteEncabezado = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.WHITE);
        PdfPCell celdaEncabezadoEstado = new PdfPCell(new Phrase("Estado", fuenteEncabezado));
        PdfPCell celdaEncabezadoCantidad = new PdfPCell(new Phrase("Cantidad", fuenteEncabezado));
        BaseColor fondoEncabezado = new BaseColor(0, 121, 182); // azul oscuro

        celdaEncabezadoEstado.setBackgroundColor(fondoEncabezado);
        celdaEncabezadoEstado.setHorizontalAlignment(Element.ALIGN_CENTER);
        celdaEncabezadoCantidad.setBackgroundColor(fondoEncabezado);
        celdaEncabezadoCantidad.setHorizontalAlignment(Element.ALIGN_CENTER);

        tabla.addCell(celdaEncabezadoEstado);
        tabla.addCell(celdaEncabezadoCantidad);

        // Datos las filas
        for (String estado : Arrays.asList("Pendiente", "Atendida", "Cancelada")) {
            PdfPCell celdaEstado = new PdfPCell(new Phrase(estado));
            PdfPCell celdaCantidad = new PdfPCell(new Phrase(String.valueOf(contador.getOrDefault(estado, 0))));

            celdaEstado.setPadding(5);
            celdaCantidad.setPadding(5);
            celdaCantidad.setHorizontalAlignment(Element.ALIGN_CENTER);

            tabla.addCell(celdaEstado);
            tabla.addCell(celdaCantidad);
        }

        document.add(tabla);
    }

    public void generarReporte(String rutaArchivo) throws Exception {
        crearDocumento(rutaArchivo);
        generarContenido();
        cerrarDocumento();
    }
}

