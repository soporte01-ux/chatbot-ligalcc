package pe.com.s2o.clinica.citas.dto;

import java.io.Serializable;

public class ConvenioMontoDto implements Serializable {
  private double montoPa;
  
  private double montoEmpresa;
  
  private double porcentajePa;
  
  private boolean conConvenio;
  
  private int TipoCalculo;
  
  public double getMontoEmpresa() {
    return this.montoEmpresa;
  }
  
  public int getTipoCalculo() {
    return this.TipoCalculo;
  }
  
  public void setTipoCalculo(int TipoCalculo) {
    this.TipoCalculo = TipoCalculo;
  }
  
  public void setMontoEmpresa(double montoEmpresa) {
    this.montoEmpresa = montoEmpresa;
  }
  
  public double getMontoPa() {
    return this.montoPa;
  }
  
  public void setMontoPa(double montoPa) {
    this.montoPa = montoPa;
  }
  
  public boolean getConConvenio() {
    return this.conConvenio;
  }
  
  public void setConConvenio(boolean conConvenio) {
    this.conConvenio = conConvenio;
  }
  
  public double getPorcentajePa() {
    return this.porcentajePa;
  }
  
  public void setPorcentajePa(double porcentajePa) {
    this.porcentajePa = porcentajePa;
  }
}
