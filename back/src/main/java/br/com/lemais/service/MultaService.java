package br.com.lemais.service;

import br.com.lemais.controller.response.MultaResponse;
import br.com.lemais.domain.Multa;
import br.com.lemais.domain.StatusMulta;
import br.com.lemais.exception.RecursoNaoEncontradoException;
import br.com.lemais.mapper.MultaMapper;
import br.com.lemais.repository.MultaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MultaService {

    private final MultaRepository multaRepository;
    private final Clock clock;

    @Transactional(readOnly = true)
    public List<MultaResponse> listar(Long usuarioId, StatusMulta status) {
        return multaRepository.buscar(usuarioId, status).stream()
                .map(MultaMapper::toResponse)
                .toList();
    }

    @Transactional
    public MultaResponse pagar(Long id) {
        Multa multa = multaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Multa não encontrada"));

        multa.pagar(LocalDate.now(clock));

        return MultaMapper.toResponse(multa);
    }
}
