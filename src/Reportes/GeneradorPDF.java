
package Reportes;


import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.io.FileOutputStream;

public abstract class GeneradorPDF {

    protected Document document;
    protected PdfWriter writer;

    public void crearDocumento(String rutaArchivo) throws Exception {
        document = new Document();
        writer = PdfWriter.getInstance(document, new FileOutputStream(rutaArchivo));
        document.open();
    }

    public void cerrarDocumento() {
        if (document != null) {
            document.close();
        }
    }

    // Método abstracto para que cada reporte implemente su contenido
    public abstract void generarContenido() throws Exception;
}