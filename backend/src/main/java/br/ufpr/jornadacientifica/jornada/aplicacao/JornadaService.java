package br.ufpr.jornadacientifica.jornada.aplicacao;

import br.ufpr.jornadacientifica.jornada.api.JornadaDTO;
import br.ufpr.jornadacientifica.jornada.dominio.Jornada;
import br.ufpr.jornadacientifica.jornada.infra.JornadaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class JornadaService {

    private final JornadaRepository jornadaRepository;

    public JornadaService(JornadaRepository jornadaRepository) {
        this.jornadaRepository = jornadaRepository;
    }

    /**
     * Busca a jornada do aluno ou cria uma nova se for a primeira interacao dele.
     * Criacao preguicosa: nao existe evento de "usuario criado" em identidade hoje,
     * entao esta e a unica oportunidade de garantir "um aluno, uma jornada".
     */
    @Transactional
    public JornadaDTO obterOuIniciarJornada(UUID alunoId) {
        Jornada jornada = jornadaRepository.findByAlunoId(alunoId)
                .orElseGet(() -> jornadaRepository.save(new Jornada(alunoId)));
        return JornadaDTO.de(jornada);
    }
}
