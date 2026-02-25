package org.example.controller;

import org.example.dto.CuentaDTO;
import org.example.service.CuentaService;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController()
@RequestMapping("/cuentas")
public class CuentaRestController {

    private final CuentaService cuentaService;

    public CuentaRestController(CuentaService cuentaService) {
        this.cuentaService = cuentaService;
    }

    @GetMapping("/mis-cuentas")
    List<CuentaDTO> getCuentas(){
        return cuentaService.getCuentas();
    }

    @PostMapping("/crear-cuenta")
    CuentaDTO crearCuenta(@Valid @RequestBody CuentaDTO cuentaDTO){
        return cuentaService.guardarCuenta(cuentaDTO);
    }

    @PatchMapping("/modificar-cuenta")
    CuentaDTO modificarCuenta(@Valid @RequestBody CuentaDTO cuentaDTO){
        return cuentaService.modificarCuenta(cuentaDTO);
    }

    @GetMapping("/patrimonio-futuro")
    CuentaDTO patrimonioFuturo(@RequestParam(name = "iban") String iban, @RequestParam(name = "fecha") String fecha){
        return cuentaService.calcularPatrimonioFuturo(iban, fecha);
    }

    @DeleteMapping("/eliminar-cuenta")
    void eliminarCuenta(@RequestParam(name = "iban") String iban) {
        cuentaService.eliminarCuenta(iban);
    }
}
