package com.v1.restaurante.service;

import org.apache.coyote.BadRequestException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Set;

public interface ImgService {


    String actualizarImagen(MultipartFile img) throws IOException;

    void validarImagen(MultipartFile img) throws BadRequestException;

    Set<String> guardarImagenesEnDisco(List<MultipartFile> imgs) throws IOException;
}
