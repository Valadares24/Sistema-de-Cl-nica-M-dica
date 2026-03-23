package com.clinica.service;

import com.clinica.entity.FichaMedica;
import com.clinica.entity.Paciente;
import com.clinica.entity.enums.StatusPaciente;
import com.clinica.entity.enums.TipoSanguineo;
import com.clinica.exception.ConflitoException;
import com.clinica.exception.RecursoNaoEncontradoException;
import com.clinica.repository.FichaMedicaRepository;
import com.clinica.repository.PacienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PacienteService {

    private final PacienteRepository pacienteRepository;
    private final FichaMedicaRepository fichaMedicaRepository;

    public PacienteService(PacienteRepository pacienteRepository,
                           FichaMedicaRepository fichaMedicaRepository) {
        this.pacienteRepository = pacienteRepository;
        this.fichaMedicaRepository = fichaMedicaRepository;
    }

    @Transactional
    public Paciente criar(Paciente paciente) {
        if (pacienteRepository.existsByCpf(paciente.getCpf())) {
            throw new ConflitoException("CPF já cadastrado: " + paciente.getCpf());
        }
        if (pacienteRepository.existsByEmail(paciente.getEmail())) {
            throw new ConflitoException("E-mail já cadastrado: " + paciente.getEmail());
        }
        paciente.setDataCadastro(LocalDateTime.now());
        paciente.setStatusPaciente(StatusPaciente.ATIVO);
        paciente.setFichaMedica(null);
        return pacienteRepository.save(paciente);
    }

    @Transactional(readOnly = true)
    public List<Paciente> listarTodos() {
        return pacienteRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Paciente buscarPorId(Long id) {
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Paciente não encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public Paciente buscarPorIdComFicha(Long id) {
        return pacienteRepository.findByIdComFicha(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Paciente não encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public Paciente buscarPorCpf(String cpf) {
        return pacienteRepository.findByCpf(cpf)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Paciente não encontrado com CPF: " + cpf));
    }

    @Transactional
    public Paciente atualizar(Long id, Paciente dados) {
        Paciente paciente = buscarPorId(id);
        paciente.setNome(dados.getNome());
        paciente.setEmail(dados.getEmail());
        paciente.setTelefone(dados.getTelefone());
        paciente.setDataNascimento(dados.getDataNascimento());
        paciente.setSexo(dados.getSexo());
        return pacienteRepository.save(paciente);
    }

    @Transactional
    public void inativar(Long id) {
        Paciente paciente = buscarPorId(id);
        paciente.setStatusPaciente(StatusPaciente.INATIVO);
        pacienteRepository.save(paciente);
    }

    @Transactional
    public Paciente ativar(Long id) {
        Paciente paciente = buscarPorId(id);
        paciente.setStatusPaciente(StatusPaciente.ATIVO);
        return pacienteRepository.save(paciente);
    }

    @Transactional
    public Paciente suspender(Long id) {
        Paciente paciente = buscarPorId(id);
        if (paciente.getStatusPaciente() == StatusPaciente.INATIVO) {
            throw new ConflitoException("Não é possível suspender um paciente INATIVO.");
        }
        paciente.setStatusPaciente(StatusPaciente.SUSPENSO);
        return pacienteRepository.save(paciente);
    }

    @Transactional(readOnly = true)
    public List<Paciente> buscarPorStatus(StatusPaciente status) {
        return pacienteRepository.findByStatusPaciente(status);
    }

    @Transactional(readOnly = true)
    public List<Paciente> buscarPorTermo(String termo) {
        return pacienteRepository.buscarPorTermo(termo);
    }

    @Transactional(readOnly = true)
    public List<Paciente> listarComFicha() {
        return pacienteRepository.findComFicha();
    }

    @Transactional(readOnly = true)
    public List<Paciente> listarSemFicha() {
        return pacienteRepository.findSemFicha();
    }

    @Transactional(readOnly = true)
    public List<Paciente> buscarPorTipoSanguineo(TipoSanguineo tipo) {
        return pacienteRepository.findByTipoSanguineo(tipo);
    }

    @Transactional
    public Paciente adicionarFicha(Long pacienteId, FichaMedica ficha) {
        Paciente paciente = buscarPorIdComFicha(pacienteId);
        if (paciente.getStatusPaciente() != StatusPaciente.ATIVO) {
            throw new ConflitoException("FichaMedica só pode ser criada para paciente com status ATIVO.");
        }
        if (paciente.getFichaMedica() != null) {
            throw new ConflitoException("Paciente já possui uma FichaMedica.");
        }
        ficha.setPaciente(paciente);
        paciente.setFichaMedica(ficha);
        Paciente salvo = pacienteRepository.save(paciente);
        return salvo;
    }

    @Transactional(readOnly = true)
    public FichaMedica buscarFicha(Long pacienteId) {
        Paciente paciente = buscarPorIdComFicha(pacienteId);
        FichaMedica ficha = paciente.getFichaMedica();
        if (ficha == null) {
            throw new RecursoNaoEncontradoException("FichaMedica não encontrada para o paciente: " + pacienteId);
        }
        return ficha;
    }

    @Transactional
    public FichaMedica atualizarFicha(Long pacienteId, FichaMedica dados) {
        Paciente paciente = buscarPorIdComFicha(pacienteId);
        if (paciente.getStatusPaciente() == StatusPaciente.INATIVO) {
            throw new ConflitoException("Paciente INATIVO não pode ter ficha atualizada.");
        }
        FichaMedica ficha = paciente.getFichaMedica();
        if (ficha == null) {
            throw new RecursoNaoEncontradoException("FichaMedica não encontrada para o paciente: " + pacienteId);
        }
        ficha.setTipoSanguineo(dados.getTipoSanguineo());
        ficha.setAlergias(dados.getAlergias());
        ficha.setMedicamentosUso(dados.getMedicamentosUso());
        ficha.setHistoricoDoencas(dados.getHistoricoDoencas());
        ficha.setObservacoesClinicas(dados.getObservacoesClinicas());
        ficha.setDataAtualizacao(LocalDateTime.now());
        return fichaMedicaRepository.save(ficha);
    }

    @Transactional
    public void removerFicha(Long pacienteId) {
        Paciente paciente = buscarPorIdComFicha(pacienteId);
        FichaMedica ficha = paciente.getFichaMedica();
        if (ficha == null) {
            throw new RecursoNaoEncontradoException("FichaMedica não encontrada para o paciente: " + pacienteId);
        }
        ficha.setPaciente(null);
        paciente.setFichaMedica(null);
        fichaMedicaRepository.deleteById(pacienteId);
        pacienteRepository.save(paciente);
    }
}
