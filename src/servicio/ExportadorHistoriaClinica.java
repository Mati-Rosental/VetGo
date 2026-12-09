package servicio;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.Normalizer;
import java.time.LocalDate;

import modelo.mascotas.Mascota;

public class ExportadorHistoriaClinica {

    // Nombre por defecto: historia_<mascota>_<fecha>.txt, sin tildes ni caracteres especiales
    public String nombreSugerido(Mascota mascota) {
        // Normalizer.Form.NFD descompone caracteres acentuados en letra base + tilde (ej. "ó" -> "o" + "´")
        String base = Normalizer.normalize(mascota.getNombre(), Normalizer.Form.NFD)
        // Elimina todas las marcas diacríticas (tildes, diéresis, virgulilla de la ñ)
                .replaceAll("\\p{M}", "")
        // Reemplaza espacios y cualquier símbolo no permitido por un único guion bajo
                .replaceAll("[^A-Za-z0-9_-]+", "_");
        return "historia_" + base + "_" + LocalDate.now() + ".txt";
    }

    private String generarTexto(Mascota mascota) {
        return "VetGo - Clínica Patitas\n"
                + "Historia clínica emitida el " + LocalDate.now() + "\n"
                + "================================\n\n"
                + "Mascota: " + mascota.getNombre() + "\n"
                + "Especie: " + mascota.getEspecie() + " - Raza: " + mascota.getRaza() + "\n"
                + "Sexo: " + mascota.getSexo() + "\n"
                + "Dueño: " + mascota.getDuenio().getNombreCompleto() + " - " + mascota.getDuenio().getDocumento() + "\n\n"
                + mascota.getHistoriaClinica();
    }

    // Escribe el archivo y devuelve la ruta absoluta donde quedó
    public String exportar(Mascota mascota, String ruta) throws IOException {
        Path destino = Paths.get(ruta).toAbsolutePath();
        Files.writeString(destino, generarTexto(mascota));
        return destino.toString();
    }
}
