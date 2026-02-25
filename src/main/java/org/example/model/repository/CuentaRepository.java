package org.example.model.repository;

import org.example.model.entity.Cuenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CuentaRepository extends JpaRepository<Cuenta, String> {

    //Recupera todas las cuentas
    List<Cuenta> findAll();

    //Recupera la cuenta por IBAN
    Cuenta findByIban(String iban);

    //Elimina la cuenta por IBAN
    Cuenta deleteByIban(String iban);
}
