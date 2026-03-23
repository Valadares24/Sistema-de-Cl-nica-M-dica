package com.clinica.controller;

import com.clinica.entity.FichaMedica;
import com.clinica.entity.Paciente;
import com.clinica.entity.enums.StatusPaciente;
import com.clinica.entity.enums.TipoSanguineo;
import com.clinica.service.PacienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pacientes")
public class PacienteController {

    private final PacienteService pacienteService;

    public PacienteController(PacienteService pacienteService) {
        this.pacienteService = pacienteService;
    }

    @PostMapping
    public ResponseEntity<Paciente> criar(@Valid @RequestBody Paciente paciente) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pacienteService.criar(paciente));
    }

    @GetMapping
    public ResponseEntity<List<Paciente>> listarTodos() {
        return ResponseEntity.ok(pacienteService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Paciente> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pacienteService.buscarPorId(id));
    }

    @GetMapping("/{id}/completo")
    public ResponseEntity<Paciente> buscarCompleto(@PathVariable Long id) {
        return ResponseEntity.ok(pacienteService.buscarPorIdComFicha(id));
    }

    @GetMapping("/cpf/{cpf}")
    public ResponseEntity<Paciente> buscarPorCpf(@PathVariable String cpf) {
        return ResponseEntity.ok(pacienteService.buscarPorCpf(cpf));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Paciente> atualizar(@PathVariable Long id, @Valid @RequestBody Paciente dados) {
        return ResponseEntity.ok(pacienteService.atualizar(id, dados));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> inativar(@PathVariable Long id) {
        pacienteService.inativar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/ficha")
    public ResponseEntity<Paciente> adicionarFicha(@PathVariable Long id, @Valid @RequestBody FichaMedica ficha) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pacienteService.adicionarFicha(id, ficha));
    }

    @GetMapping("/{id}/ficha")
    public ResponseEntity<FichaMedica> buscarFicha(@PathVariable Long id) {
        return ResponseEntity.ok(pacienteService.buscarFicha(id));
    }

    @PutMapping("/{id}/ficha")
    public ResponseEntity<FichaMedica> atualizarFicha(@PathVariable Long id, @Valid @RequestBody FichaMedica dados) {
        return ResponseEntity.ok(pacienteService.atualizarFicha(id, dados));
    }

    @DeleteMapping("/{id}/ficha")
    public ResponseEntity<Void> removerFicha(@PathVariable Long id) {
        pacienteService.removerFicha(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Paciente>> buscarPorStatus(@PathVariable StatusPaciente status) {
        return ResponseEntity.ok(pacienteService.buscarPorStatus(status));
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<Paciente>> buscarPorTermo(@RequestParam String termo) {
        return ResponseEntity.ok(pacienteService.buscarPorTermo(termo));
    }

    @GetMapping("/com-ficha")
    public ResponseEntity<List<Paciente>> listarComFicha() {
        return ResponseEntity.ok(pacienteService.listarComFicha());
    }

    @GetMapping("/sem-ficha")
    public ResponseEntity<List<Paciente>> listarSemFicha() {
        return ResponseEntity.ok(pacienteService.listarSemFicha());
    }

    @GetMapping("/tipo-sanguineo/{tipo}")
    public ResponseEntity<List<Paciente>> buscarPorTipoSanguineo(@PathVariable TipoSanguineo tipo) {
        return ResponseEntity.ok(pacienteService.buscarPorTipoSanguineo(tipo));
    }

    @PatchMapping("/{id}/ativar")
    public ResponseEntity<Paciente> ativar(@PathVariable Long id) {
        return ResponseEntity.ok(pacienteService.ativar(id));
    }

    @PatchMapping("/{id}/inativar")
    public ResponseEntity<Void> inativarPatch(@PathVariable Long id) {
        pacienteService.inativar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/suspender")
    public ResponseEntity<Paciente> suspender(@PathVariable Long id) {
        return ResponseEntity.ok(pacienteService.suspender(id));
    }
}
