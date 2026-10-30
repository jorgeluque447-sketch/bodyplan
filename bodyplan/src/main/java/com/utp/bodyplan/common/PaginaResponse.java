package com.utp.bodyplan.common;

import org.springframework.data.domain.Page;

import java.util.List;

public record PaginaResponse<T>(List<T> contenido, int pagina, int totalPaginas, long total) {

    public static <T> PaginaResponse<T> de(Page<T> p) {
        return new PaginaResponse<>(p.getContent(), p.getNumber(), p.getTotalPages(), p.getTotalElements());
    }
}