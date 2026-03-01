package com.v1.restaurante.service.impl;

import com.v1.restaurante.service.ImgService;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.UnsupportedMediaTypeStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Service
@Slf4j
public class ImgServiceImpl implements ImgService {

    @Value("${ruta.imagenes}")
    private String rutaCarpetaImagenes;

    private void guardarImagenEnWebp(MultipartFile img, Path ruta) throws IOException {
        try (InputStream inputStream = img.getInputStream()) {
            log.info("Convirtiendo imagen a .webp");
            Thumbnails.of(inputStream)
                    .size(800, 600)
                    .outputFormat("webp")
                    .outputQuality(.80)
                    .toFile(ruta.toFile());
            log.info("Se convirtio exitosamente la imagen a .webp");
        } catch (IOException e) {
            log.error("Error IO convirtiendo la imagen a webp. Error IO: {} ", e.getMessage());
        }
    }

    private String guardarImagenEnDisco(MultipartFile img) throws IOException {
        try {
            log.info("Iniciado guardado de imagen en disco.");
            this.validarImagen(img);
            String rutaImagen = "/" + UUID.randomUUID() + ".webp";
            log.info("Guardando imagen con ruta: {}", rutaImagen);
            // Ruta final de la imagen
            Path path = Paths.get(rutaCarpetaImagenes + rutaImagen);

            //Si ya es webp solo guardar, si no convertir a webp y luego guardar
            if (Objects.equals(img.getContentType(), "webp")) {
                img.transferTo(path);
                log.debug("Imagen ya es de tipo webp, saltando conversion.");
            } else {
                this.guardarImagenEnWebp(img, path);
                log.debug("Imagen no es de tipo webp, iniciando conversion.");
            }
            log.info("Imagen guardada correctamente.");
            return rutaImagen;
        } catch (IOException e) {
            throw new IOException("Error en el proceso de guardar la imagen.", e.getCause());
        }
    }

    @Override
    public String actualizarImagen(MultipartFile img) throws IOException {
        log.debug("Iniciando actualizacion de imagen.");
        String rutaImagen = this.guardarImagenEnDisco(img);
        log.debug("Terminada actualizacion de imagen.");
        return rutaImagen;
    }

    @Override
    public void validarImagen(MultipartFile img) throws BadRequestException {
        log.info("Validando imagen.");
        if (img == null || img.isEmpty()) {
            log.warn("Validacion fallida, la imagen es nula o vacia.");
            throw new BadRequestException("El archivo no puede estar vacío");
        }

        String contentType = img.getContentType();
        // Lista de tipos permitidos
        List<String> tiposPermitidos = List.of("image/png", "image/jpeg", "image/webp");
        if (!tiposPermitidos.contains(contentType)) {
            log.warn("Se envio un tipo de archivo no valido, {}", contentType);
            throw new UnsupportedMediaTypeStatusException("Solo se permiten imágenes PNG, JPG o WEBP. Tipo recibido: " + contentType);
        }
        log.info("Terminada validacion exitosamente");
    }

    @Override
    public Set<String> guardarImagenesEnDisco(List<MultipartFile> imgs) throws IOException {
        log.info("Guardando {} imagenes en disco.", imgs.size());
        Set<String> rutasImgs = new HashSet<>();
        // Guardamos las imagenes en el directorio
        for (MultipartFile img : imgs) {
            String rutaImagen = this.guardarImagenEnDisco(img);
            rutasImgs.add(rutaImagen);
        }
        return rutasImgs;
    }


}
