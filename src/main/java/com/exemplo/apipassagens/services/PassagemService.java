package com.exemplo.apipassagens.services;

import com.exemplo.apipassagens.dtos.PassagemRequestDTO;
import com.exemplo.apipassagens.dtos.PassagemResponseDTO;
import com.exemplo.apipassagens.models.Passagem;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PassagemService {

    private List<Passagem> passagens = new ArrayList<>();
    private Long idCounter = 1L;

    public PassagemService() {
        Passagem p1 = new Passagem(idCounter++, "Ana Silva", 10, "São Paulo", "Rio de Janeiro",
                LocalDate.of(2025, 6, 10), "CONFIRMADO");
        passagens.add(p1);

        Passagem p2 = new Passagem(idCounter++, "Carlos Souza", 15, "Belo Horizonte", "Curitiba",
                LocalDate.of(2025, 6, 12), "PENDENTE");
        passagens.add(p2);

        Passagem p3 = new Passagem(idCounter++, "Maria Oliveira", 22, "Porto Alegre", "Florianópolis",
                LocalDate.of(2025, 6, 15), "CONFIRMADO");
        passagens.add(p3);
    }

    public List<PassagemResponseDTO> listarTodas() {
        return passagens.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    public PassagemResponseDTO buscarPorId(Long id) {
        return passagens.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .map(this::toResponseDTO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Passagem não encontrada"));
    }

    public PassagemResponseDTO criar(PassagemRequestDTO dto) {
        boolean assentoOcupado = passagens.stream()
                .anyMatch(p -> p.getAssento().equals(dto.getAssento()));
        if (assentoOcupado) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Assento já está ocupado");
        }

        Passagem nova = toModel(dto);
        nova.setId(idCounter++);
        passagens.add(nova);
        return toResponseDTO(nova);
    }

    public PassagemResponseDTO atualizar(Long id, PassagemRequestDTO dto) {
        Passagem passagem = passagens.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Passagem não encontrada"));

        passagem.setPassageiro(dto.getPassageiro());
        passagem.setAssento(dto.getAssento());
        passagem.setOrigem(dto.getOrigem());
        passagem.setDestino(dto.getDestino());
        passagem.setData(dto.getData());
        passagem.setStatus(dto.getStatus());

        return toResponseDTO(passagem);
    }

    public void deletar(Long id) {
        boolean existe = passagens.stream().anyMatch(p -> p.getId().equals(id));
        if (!existe) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Passagem não encontrada");
        }
        passagens.removeIf(p -> p.getId().equals(id));
    }

    public List<PassagemResponseDTO> buscarPorDestino(String destino) {
        return passagens.stream()
                .filter(p -> p.getDestino().equalsIgnoreCase(destino))
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    private Passagem toModel(PassagemRequestDTO dto) {
        Passagem p = new Passagem();
        p.setPassageiro(dto.getPassageiro());
        p.setAssento(dto.getAssento());
        p.setOrigem(dto.getOrigem());
        p.setDestino(dto.getDestino());
        p.setData(dto.getData());
        p.setStatus(dto.getStatus());
        return p;
    }

    private PassagemResponseDTO toResponseDTO(Passagem p) {
        return new PassagemResponseDTO(
                p.getId(),
                p.getPassageiro(),
                p.getAssento(),
                p.getOrigem(),
                p.getDestino(),
                p.getData(),
                p.getStatus()
        );
    }
}
