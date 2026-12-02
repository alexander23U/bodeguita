package com.mibodeguita.api.service;

import com.mibodeguita.api.exception.ReglaNegocioException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

/**
 * Guarda las fotos de los productos en el disco (carpeta uploads/productos)
 * y valida tipo (JPG, PNG, WEBP) y tamaño (máx. 2 MB).
 */
@Service
public class ImagenProductoService {

    private static final Logger log = LoggerFactory.getLogger(ImagenProductoService.class);
    private static final long TAMANIO_MAXIMO = 2 * 1024 * 1024;
    private static final Map<String, String> EXTENSIONES = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/webp", "webp");

    private final Path carpeta;

    public ImagenProductoService(@Value("${app.uploads.dir:uploads}") String directorio) throws IOException {
        this.carpeta = Path.of(directorio, "productos").toAbsolutePath().normalize();
        Files.createDirectories(this.carpeta);
        log.info("Las imágenes de productos se guardan en: {}", this.carpeta);
    }

    /** Guarda el archivo y devuelve el nombre generado. */
    public String guardar(Long productoId, MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ReglaNegocioException("Seleccione una imagen");
        }
        String extension = EXTENSIONES.get(archivo.getContentType());
        if (extension == null) {
            throw new ReglaNegocioException("Formato no permitido. Use JPG, PNG o WEBP");
        }
        if (archivo.getSize() > TAMANIO_MAXIMO) {
            throw new ReglaNegocioException("La imagen no debe superar 2 MB");
        }
        String nombre = "producto-" + productoId + "-" + UUID.randomUUID().toString().substring(0, 8) + "." + extension;
        try (InputStream entrada = archivo.getInputStream()) {
            Files.copy(entrada, carpeta.resolve(nombre), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ReglaNegocioException("No se pudo guardar la imagen: " + e.getMessage());
        }
        return nombre;
    }

    public void eliminar(String nombre) {
        if (nombre == null) return;
        try {
            Path archivo = carpeta.resolve(nombre).normalize();
            if (archivo.startsWith(carpeta)) Files.deleteIfExists(archivo);
        } catch (IOException e) {
            log.warn("No se pudo eliminar la imagen {}: {}", nombre, e.getMessage());
        }
    }

    public Path getCarpeta() {
        return carpeta;
    }
}
