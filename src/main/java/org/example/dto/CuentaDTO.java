package org.example.dto;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

public class CuentaDTO {

    @NotEmpty
    private String iban;

    @NotEmpty
    private String nombreBanco;

    @NotNull
    private Double patrimonioActual;

    private Double remuneracionAnual;

    private Double aportacionMensual;

    @NotNull
    private LocalDate fechaActual;

    public CuentaDTO() {
    }

    public String getIban() {
        return iban;
    }

    public void setIban(String iban) {
        this.iban = iban;
    }

    public String getNombreBanco() {
        return nombreBanco;
    }

    public void setNombreBanco(String nombreBanco) {
        this.nombreBanco = nombreBanco;
    }

    public Double getPatrimonioActual() {
        return patrimonioActual;
    }

    public void setPatrimonioActual(Double patrimonioActual) {
        this.patrimonioActual = patrimonioActual;
    }

    public Double getRemuneracionAnual() {
        return remuneracionAnual;
    }

    public void setRemuneracionAnual(Double remuneracionAnual) {
        this.remuneracionAnual = remuneracionAnual;
    }

    public Double getAportacionMensual() {
        return aportacionMensual;
    }

    public void setAportacionMensual(Double aportacionMensual) {
        this.aportacionMensual = aportacionMensual;
    }

    public LocalDate getFechaActual() {
        return fechaActual;
    }

    public void setFechaActual(LocalDate fechaActual) {
        this.fechaActual = fechaActual;
    }
}
