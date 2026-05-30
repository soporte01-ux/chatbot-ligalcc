package pe.com.s2o.clinica.citas.dto;

public class AutorizacionDto {
  private String correlativo;
  
  private String numeroAutorizacion;
  
  private String observaciones;
  
  private String otros;
  
  private String impresionCobertura100;
  
  private String reciboProvisional;
  
  private int codOa;
  
  private int item;
  
  private String msgAdvertencia;
  
  private int tpDoc;
  
  private String serieDoc;
  
  private String nroDoc;
  
  private String numeroVenta;
  
  private int tpEmision;
  
  private String urlVideoCall;
  
  public String getNroDoc() {
    return this.nroDoc;
  }
  
  public void setNroDoc(String nroDoc) {
    this.nroDoc = nroDoc;
  }
  
  public String getSerieDoc() {
    return this.serieDoc;
  }
  
  public void setSerieDoc(String serieDoc) {
    this.serieDoc = serieDoc;
  }
  
  public int getTpDoc() {
    return this.tpDoc;
  }
  
  public void setTpDoc(int tpDoc) {
    this.tpDoc = tpDoc;
  }
  
  public String getMsgAdvertencia() {
    return this.msgAdvertencia;
  }
  
  public void setMsgAdvertencia(String msgAdvertencia) {
    this.msgAdvertencia = msgAdvertencia;
  }
  
  public int getCodOa() {
    return this.codOa;
  }
  
  public void setCodOa(int codOa) {
    this.codOa = codOa;
  }
  
  public int getItem() {
    return this.item;
  }
  
  public void setItem(int item) {
    this.item = item;
  }
  
  public String getReciboProvisional() {
    return this.reciboProvisional;
  }
  
  public void setReciboProvisional(String reciboProvisional) {
    this.reciboProvisional = reciboProvisional;
  }
  
  public String getImpresionCobertura100() {
    return this.impresionCobertura100;
  }
  
  public void setImpresionCobertura100(String impresionCobertura100) {
    this.impresionCobertura100 = impresionCobertura100;
  }
  
  public String getCorrelativo() {
    return this.correlativo;
  }
  
  public void setCorrelativo(String correlativo) {
    this.correlativo = correlativo;
  }
  
  public String getNumeroAutorizacion() {
    return this.numeroAutorizacion;
  }
  
  public void setNumeroAutorizacion(String numeroAutorizacion) {
    this.numeroAutorizacion = numeroAutorizacion;
  }
  
  public String getObservaciones() {
    return this.observaciones;
  }
  
  public void setObservaciones(String observaciones) {
    this.observaciones = observaciones;
  }
  
  public String getOtros() {
    return this.otros;
  }
  
  public void setOtros(String otros) {
    this.otros = otros;
  }
  
  public String getNumeroVenta() {
    return this.numeroVenta;
  }
  
  public void setNumeroVenta(String numeroVenta) {
    this.numeroVenta = numeroVenta;
  }
  
  public int getTpEmision() {
    return this.tpEmision;
  }
  
  public void setTpEmision(int tpEmision) {
    this.tpEmision = tpEmision;
  }
  
  public String getUrlVideoCall() {
    return this.urlVideoCall;
  }
  
  public void setUrlVideoCall(String urlVideoCall) {
    this.urlVideoCall = urlVideoCall;
  }
}
