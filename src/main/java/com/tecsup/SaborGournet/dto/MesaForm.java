package com.tecsup.SaborGournet.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class MesaForm {
    private Long id;

    @NotNull
    @Min(1)
    private Integer numero;

    @NotNull
    @Min(1)
    private Integer capacidad;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getNumero() { return numero; }
    public void setNumero(Integer numero) { this.numero = numero; }
    public Integer getCapacidad() { return capacidad; }
    public void setCapacidad(Integer capacidad) { this.capacidad = capacidad; }
}
