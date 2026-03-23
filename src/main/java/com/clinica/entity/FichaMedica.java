package com.clinica.entity;

import com.clinica.entity.enums.TipoSanguineo;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(name = "fichas_medicas")
public class FichaMedica {

    @Id
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    private TipoSanguineo tipoSanguineo;

    @Size(max = 500)
    private String alergias;

    @Size(max = 500)
    private String medicamentosUso;

    @Size(max = 1000)
    private String historicoDoencas;

    @Size(max = 1000)
    private String observacoesClinicas;

    private LocalDateTime dataAtualizacao;

    @OneToOne
    @MapsId
    @JoinColumn(name = "id")
    @JsonBackReference
    private Paciente paciente;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public TipoSanguineo getTipoSanguineo() { return tipoSanguineo; }
    public void setTipoSanguineo(TipoSanguineo tipoSanguineo) { this.tipoSanguineo = tipoSanguineo; }

    public String getAlergias() { return alergias; }
    public void setAlergias(String alergias) { this.alergias = alergias; }

    public String getMedicamentosUso() { return medicamentosUso; }
    public void setMedicamentosUso(String medicamentosUso) { this.medicamentosUso = medicamentosUso; }

    public String getHistoricoDoencas() { return historicoDoencas; }
    public void setHistoricoDoencas(String historicoDoencas) { this.historicoDoencas = historicoDoencas; }

    public String getObservacoesClinicas() { return observacoesClinicas; }
    public void setObservacoesClinicas(String observacoesClinicas) { this.observacoesClinicas = observacoesClinicas; }

    public LocalDateTime getDataAtualizacao() { return dataAtualizacao; }
    public void setDataAtualizacao(LocalDateTime dataAtualizacao) { this.dataAtualizacao = dataAtualizacao; }

    public Paciente getPaciente() { return paciente; }
    public void setPaciente(Paciente paciente) { this.paciente = paciente; }
}
