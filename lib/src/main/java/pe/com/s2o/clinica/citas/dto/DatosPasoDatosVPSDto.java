package pe.com.s2o.clinica.citas.dto;

import com.lobo.interfaz.gestion.web.ws.DatosCitaMedicaDto;

public class DatosPasoDatosVPSDto {
  DatosCitaMedicaDtoAnt datosCitaMedica;
  
  DatosCitaMedicaDto datosCitaMedicaV2;
  
  private String pacienteNroCelular;
  
  private AutorizacionDto datosAsegurado;
  
  public DatosCitaMedicaDtoAnt getDatosCitaMedica() {
    return this.datosCitaMedica;
  }
  
  public DatosCitaMedicaDto getDatosCitaMedicaV2() {
    return this.datosCitaMedicaV2;
  }
  
  public String getPacienteNroCelular() {
    return this.pacienteNroCelular;
  }
  
  public AutorizacionDto getDatosAsegurado() {
    return this.datosAsegurado;
  }
  
  public void setDatosCitaMedica(DatosCitaMedicaDtoAnt datosCitaMedica) {
    this.datosCitaMedica = datosCitaMedica;
  }
  
  public void setDatosCitaMedicaV2(DatosCitaMedicaDto datosCitaMedicaV2) {
    this.datosCitaMedicaV2 = datosCitaMedicaV2;
  }
  
  public void setPacienteNroCelular(String nro) {
    this.pacienteNroCelular = nro;
  }
  
  public void setDatosAsegurado(AutorizacionDto dto) {
    this.datosAsegurado = dto;
  }
}
