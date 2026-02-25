package org.example.model.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Entity
@Table(name = "cuenta")
public class Cuenta {

    @Id
    @Column(name = "iban")
    private String iban;

    @Column(name = "nombre_banco")
    @NotNull
    private String nombreBanco;

    @Column(name = "patrimonio_actual")
    @NotNull
    private Double patrimonioActual;

    @Column(name = "remuneracion_anual")
    private Double remuneracionAnual;

    @Column(name = "aportacion_mensual")
    private Double aportacionMensual;

    @Column(name = "fecha_actual")
    @NotNull
    private LocalDate fechaActual;

    public Cuenta() {
    }

    public Cuenta(String iban, String nombreBanco, Double patrimonioActual, Double remuneracionAnual, Double aportacionMensual, LocalDate fechaActual) {
        this.iban = iban;
        this.nombreBanco = nombreBanco;
        this.patrimonioActual = patrimonioActual;
        this.remuneracionAnual = remuneracionAnual;
        this.aportacionMensual = aportacionMensual;
        this.fechaActual = fechaActual;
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
