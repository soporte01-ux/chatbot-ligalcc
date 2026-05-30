package pe.com.s2o.clinica.citas.dto;

import java.io.Serializable;

public class TipoYvalorDto implements Serializable {
  private Integer tipoValor;
  
  private double valor;
  
  private double porcentaje;
  
  public TipoYvalorDto() {}
  
  public TipoYvalorDto(Integer tipoValor, double Valor) {
    this.tipoValor = tipoValor;
    this.valor = Valor;
  }
  
  public double getPorcentaje() {
    return this.porcentaje;
  }
  
  public void setPorcentaje(double porcentaje) {
    this.porcentaje = porcentaje;
  }
  
  public double getValor() {
    return this.valor;
  }
  
  public void setValor(double valor) {
    this.valor = valor;
  }
  
  public Integer getTipoValor() {
    return this.tipoValor;
  }
  
  public void setTipoValor(Integer tipoValor) {
    this.tipoValor = tipoValor;
  }
}
