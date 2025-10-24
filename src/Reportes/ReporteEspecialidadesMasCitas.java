
package Reportes;

import MODELO.CitaMedicaDTO;
import MODELO.EspecialidadDTO;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import java.util.*;
import java.util.List;

public class ReporteEspecialidadesMasCitas extends GeneradorPDF {

    private List<CitaMedicaDTO> listaCitas;
    private List<EspecialidadDTO> listaEspecialidades;

    public ReporteEspecialidadesMasCitas(List<CitaMedicaDTO> citas, List<EspecialidadDTO> especialidades) {
        this.listaCitas = citas;
        this.listaEspecialidades = especialidades;
    }

    @Override
    public void generarContenido() throws Exception {
        // Contar citas por nombre de especialidad
        Map<String, Integer> contador = new HashMap<>();
        for (CitaMedicaDTO cita : listaCitas) {
            String nombreEsp = cita.getEspecialidad();
            contador.put(nombreEsp, contador.getOrDefault(nombreEsp, 0) + 1);
        }

        // Ordenar especialidades por cantidad de citas descendente
        List<Map.Entry<String, Integer>> listaOrdenada = new ArrayList<>(contador.entrySet());
        listaOrdenada.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        // Título azul grande y centrado
        Font fuenteTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLUE);
        Paragraph titulo = new Paragraph("Reporte: Especialidades con más citas", fuenteTitulo);
        titulo.setAlignment(Element.ALIGN_CENTER);
        document.add(titulo);

        // Fecha de impresión a la derecha con formato
        Font fuenteFecha = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.DARK_GRAY);
        String fechaImpresion = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
        Paragraph fecha = new Paragraph("Fecha de impresión: " + fechaImpresion, fuenteFecha);
        fecha.setAlignment(Element.ALIGN_RIGHT);
        document.add(fecha);

        document.add(Chunk.NEWLINE);

        // Crear tabla de dos columnas
        PdfPTable tabla = new PdfPTable(2);
        tabla.setWidthPercentage(50);
        tabla.setHorizontalAlignment(Element.ALIGN_CENTER);
        tabla.setWidths(new float[] { 3, 2 });

        // Encabezados con fondo azul oscuro y texto blanco
        Font fuenteEncabezado = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.WHITE);
        BaseColor fondoEncabezado = new BaseColor(0, 121, 182); // Azul oscuro

        PdfPCell celdaEspecialidad = new PdfPCell(new Phrase("Especialidad", fuenteEncabezado));
        PdfPCell celdaCantidad = new PdfPCell(new Phrase("Cantidad de Citas", fuenteEncabezado));

        celdaEspecialidad.setBackgroundColor(fondoEncabezado);
        celdaEspecialidad.setHorizontalAlignment(Element.ALIGN_CENTER);
        celdaCantidad.setBackgroundColor(fondoEncabezado);
        celdaCantidad.setHorizontalAlignment(Element.ALIGN_CENTER);

        tabla.addCell(celdaEspecialidad);
        tabla.addCell(celdaCantidad);

        // Agregar filas con datos
        for (Map.Entry<String, Integer> entry : listaOrdenada) {
            PdfPCell celdaNom = new PdfPCell(new Phrase(entry.getKey()));
            PdfPCell celdaCant = new PdfPCell(new Phrase(String.valueOf(entry.getValue())));

            celdaNom.setPadding(5);
            celdaCant.setPadding(5);
            celdaCant.setHorizontalAlignment(Element.ALIGN_CENTER);

            tabla.addCell(celdaNom);
            tabla.addCell(celdaCant);
        }

        document.add(tabla);
    }

    public void generarReporte(String rutaArchivo) throws Exception {
        crearDocumento(rutaArchivo);
        generarContenido();
        cerrarDocumento();
    }
}
