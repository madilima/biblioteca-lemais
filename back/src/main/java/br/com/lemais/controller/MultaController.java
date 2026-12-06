package br.com.lemais.controller;

import br.com.lemais.controller.response.MultaResponse;
import br.com.lemais.domain.StatusMulta;
import br.com.lemais.service.MultaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/multas")
@RequiredArgsConstructor
public class MultaController {

    private final MultaService multaService;

    /** GET /multas?status=PENDENTE&usuarioId=2 — os dois filtros são opcionais. */
    @GetMapping
    public List<MultaResponse> listar(@RequestParam(required = false) Long usuarioId,
                                      @RequestParam(required = false) StatusMulta status) {
        return multaService.listar(usuarioId, status);
    }

    @PatchMapping("/{id}/pagar")
    public MultaResponse pagar(@PathVariable Long id) {
        return multaService.pagar(id);
    }
}
