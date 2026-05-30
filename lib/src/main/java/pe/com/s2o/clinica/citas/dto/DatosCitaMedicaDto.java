package pe.com.s2o.clinica.citas.dto;

public class DatosCitaMedicaDto {
  private String urlAtender;
  
  private String creacionUsuario;
  
  private String creacionIp;
  
  private String creacionFecha;
  
  private int tipoGuardado;
  
  private int medicoCodigo;
  
  private int estado;
  
  private int especialidadCodigo;
  
  private int citaMedicaOrigen;
  
  private String fechaCita;
  
  private String celular;
  
  private int estadoPago;
  
  private String nombresCompletos;
  
  public String getUrlAtender() {
    return this.urlAtender;
  }
  
  public String getCreacionUsuario() {
    return this.creacionUsuario;
  }
  
  public String getCreacionIp() {
    return this.creacionIp;
  }
  
  public String getCreacionFecha() {
    return this.creacionFecha;
  }
  
  public int getTipoGuardado() {
    return this.tipoGuardado;
  }
  
  public int getMedicoCodigo() {
    return this.medicoCodigo;
  }
  
  public int getEstado() {
    return this.estado;
  }
  
  public int getEspecialidadCodigo() {
    return this.especialidadCodigo;
  }
  
  public int getCitaMedicaOrigen() {
    return this.citaMedicaOrigen;
  }
  
  public String getFechaCita() {
    return this.fechaCita;
  }
  
  public String getCelular() {
    return this.celular;
  }
  
  public int getEstadoPago() {
    return this.estadoPago;
  }
  
  public String getNombresCompletos() {
    return this.nombresCompletos;
  }
  
  public void setCitaMedicaOrigen(int citaCod) {
    this.citaMedicaOrigen = citaCod;
  }
  
  public void setEspecialidadCodigo(int emCod) {
    this.especialidadCodigo = emCod;
  }
  
  public void setEstado(int i) {
    this.estado = i;
  }
  
  public void setMedicoCodigo(int paCod) {
    this.medicoCodigo = paCod;
  }
  
  public void setTipoGuardado(int i) {
    this.tipoGuardado = i;
  }
  
  public void setCreacionFecha(String str) {
    this.creacionFecha = str;
  }
  
  public void setCreacionIp(String remoteAddress) {
    this.creacionIp = remoteAddress;
  }
  
  public void setCreacionUsuario(String usuario) {
    this.creacionUsuario = usuario;
  }
  
  public void setUrlAtender(String vacio) {
    this.urlAtender = vacio;
  }
  
  public void setFechaCita(String str) {
    this.fechaCita = str;
  }
  
  public void setCelular(String celular) {
    this.celular = celular;
  }
  
  public void setEstadoPago(int i) {
    this.estadoPago = i;
  }
  
  public void setNombresCompletos(String perNombreCompleto) {
    this.nombresCompletos = perNombreCompleto;
  }
}
