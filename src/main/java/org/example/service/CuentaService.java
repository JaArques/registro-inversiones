package org.example.service;

import org.example.dto.CuentaDTO;
import org.example.dto.EntidadToDTO;
import org.example.exception.CuentaBadRequestException;
import org.example.exception.CuentaNotFoundException;
import org.example.model.entity.Cuenta;
import org.example.model.repository.CuentaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class CuentaService {

    private static final Logger LOG = LoggerFactory.getLogger(CuentaService.class);

    private final CuentaRepository cuentaRepository;

    @Value("${impuesto.retribuciones}")
    private double impuesto;

    public CuentaService(CuentaRepository cuentaRepository) {
        this.cuentaRepository = cuentaRepository;
    }

    public List<CuentaDTO> getCuentas(){
        List<CuentaDTO> cuentaDTOList = new ArrayList<CuentaDTO>();

        cuentaRepository.findAll().forEach(it ->
                cuentaDTOList.add(EntidadToDTO.cuentaDTO(it))
        );

        return cuentaDTOList;
    }

    public CuentaDTO guardarCuenta(CuentaDTO cuentaDTO){
        Cuenta cuenta = cuentaRepository.findByIban(cuentaDTO.getIban());

        if (cuenta != null){
            LOG.error("Ya existe una cuenta con el IBAN proporcionado. Se procede a no crear ninguna cuenta.");
            throw new CuentaBadRequestException("Ya existe una cuenta con el IBAN proporcionado. Se procede a no crear ninguna cuenta.");
        } else {
            return EntidadToDTO.cuentaDTO(
                    cuentaRepository.save(EntidadToDTO.cuenta(cuentaDTO))
            );
        }
    }

    public CuentaDTO modificarCuenta(CuentaDTO cuentaDTO){
        Cuenta cuenta = cuentaRepository.findByIban(cuentaDTO.getIban());

        if (cuenta == null){
            LOG.error("No se ha encontrado la cuenta con el IBAN proporcionado. Se procede a no modificar ninguna cuenta.");
            throw new CuentaNotFoundException("No se ha encontrado la cuenta con el IBAN proporcionado. Se procede a no modificar ninguna cuenta.");
        } else {
            return EntidadToDTO.cuentaDTO(
                    cuentaRepository.save(actualizadCuentaConCuentaDTO(cuenta, cuentaDTO))
            );
        }
    }

    public CuentaDTO calcularPatrimonioFuturo(String iban, String fecha){
        Cuenta cuenta = cuentaRepository.findByIban(iban);

        if (cuenta == null){
            LOG.error("No se ha encontrado la cuenta con el IBAN proporcionado. Se procede a no calcular el patrimonio futuro de ninguna cuenta.");
            throw new CuentaNotFoundException("No se ha encontrado la cuenta con el IBAN proporcionado. Se procede a no calcular el patrimonio futuro de ninguna cuenta.");
        } else {
            LocalDate fechaObjetivo;
            try {
                fechaObjetivo = LocalDate.parse(fecha);
            } catch (Exception e) {
                LOG.error("La fecha proporcionada no tiene un formato válido. Se procede a no calcular el patrimonio futuro de ninguna cuenta.");
                throw new CuentaBadRequestException("La fecha proporcionada no tiene un formato válido. Se procede a no calcular el patrimonio futuro de ninguna cuenta.");
            }
            return calcularPatrimonioFuturo(EntidadToDTO.cuentaDTO(cuenta), fechaObjetivo);
        }
    }

    public void eliminarCuenta(String iban) {
        Cuenta cuenta = cuentaRepository.findByIban(iban);

        if (cuenta == null){
            LOG.error("No se ha encontrado la cuenta con el IBAN proporcionado. Se procede a no eliminar ninguna cuenta.");
            throw new CuentaNotFoundException("No se ha encontrado la cuenta con el IBAN proporcionado. Se procede a no eliminar ninguna cuenta.");
        } else {
            cuentaRepository.delete(cuenta);
            LOG.info("Se ha eliminado la cuenta con IBAN: " + iban);
        }
    }

    private CuentaDTO calcularPatrimonioFuturo(CuentaDTO cuentaDTO, LocalDate fechaObjetivo) {

        if (fechaObjetivo.isBefore(cuentaDTO.getFechaActual())) {
            LOG.error("La fecha objetivo es anterior a la fecha de última actualización.");
            throw new CuentaBadRequestException("La fecha objetivo es anterior a la fecha de última actualización.");
        }

        long meses = (fechaObjetivo.getYear() - cuentaDTO.getFechaActual().getYear()) * 12L
                + (fechaObjetivo.getMonthValue() - cuentaDTO.getFechaActual().getMonthValue());

        if (meses <= 0) {
            return cuentaDTO;
        }

        double r = (cuentaDTO.getRemuneracionAnual() / 12.0) * (1 - impuesto);

        if (r == 0) {
            cuentaDTO.setPatrimonioActual(
                    cuentaDTO.getPatrimonioActual()
                            + (cuentaDTO.getAportacionMensual() * meses)
            );
            return cuentaDTO;
        }

        double crecimiento = Math.pow(1 + r, meses);
        double patrimonioFinal = cuentaDTO.getPatrimonioActual() * crecimiento + cuentaDTO.getAportacionMensual() * ((crecimiento - 1) / r);
        cuentaDTO.setPatrimonioActual(patrimonioFinal);

        return cuentaDTO;
    }

    private Cuenta actualizadCuentaConCuentaDTO(Cuenta cuenta, CuentaDTO cuentaDTO){
        cuenta.setNombreBanco(cuentaDTO.getNombreBanco());
        cuenta.setPatrimonioActual(cuentaDTO.getPatrimonioActual());
        cuenta.setRemuneracionAnual(cuentaDTO.getRemuneracionAnual());
        cuenta.setAportacionMensual(cuentaDTO.getAportacionMensual());
        cuenta.setFechaActual(cuentaDTO.getFechaActual());

        return cuenta;
    }
}
