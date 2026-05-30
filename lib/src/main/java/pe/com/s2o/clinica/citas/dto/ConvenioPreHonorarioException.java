package pe.com.s2o.clinica.citas.dto;

import javax.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class ConvenioPreHonorarioException extends RuntimeException {
  public ConvenioPreHonorarioException() {}
  
  public ConvenioPreHonorarioException(String mensaje) {
    super(mensaje);
  }
}
