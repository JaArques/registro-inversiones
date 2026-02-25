package org.example.dto;

import org.example.model.entity.Cuenta;
import org.springframework.stereotype.Service;

@Service
public class EntidadToDTO {

    public static CuentaDTO cuentaDTO(Cuenta cuenta){

        CuentaDTO cuentaDTO = new CuentaDTO();
        cuentaDTO.setIban(cuenta.getIban());
        cuentaDTO.setNombreBanco(cuenta.getNombreBanco());
        cuentaDTO.setPatrimonioActual(cuenta.getPatrimonioActual());
        cuentaDTO.setRemuneracionAnual(cuenta.getRemuneracionAnual());
        cuentaDTO.setAportacionMensual(cuenta.getAportacionMensual());
        cuentaDTO.setFechaActual(cuenta.getFechaActual());

        return cuentaDTO;
    }

    public static Cuenta cuenta(CuentaDTO cuentaDTO){

        Cuenta cuenta = new Cuenta();
        cuenta.setIban(cuentaDTO.getIban());
        cuenta.setNombreBanco(cuentaDTO.getNombreBanco());
        cuenta.setPatrimonioActual(cuentaDTO.getPatrimonioActual());
        cuenta.setRemuneracionAnual(cuentaDTO.getRemuneracionAnual());
        cuenta.setAportacionMensual(cuentaDTO.getAportacionMensual());
        cuenta.setFechaActual(cuentaDTO.getFechaActual());

        return cuenta;
    }
}
