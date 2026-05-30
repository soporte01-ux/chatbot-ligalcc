package pe.com.s2o.clinica.citas.dto;

public class DatosCitaMedicaDtoAnt {
  private String fechaCita;
  
  private int citaMedicaOrigen;
  
  private int especialidadCodigo;
  
  private int estado;
  
  private int medicoCodigo;
  
  private int tipoGuardado;
  
  private String creacionFecha;
  
  private String creacionIp;
  
  private String creacionUsuario;
  
  private int estadoPago;
  
  private String nombresCompletos;
  
  private String urlAtender;
  
  public void setFechaCita(String str) {
    this.fechaCita = str;
  }
  
  public void setCitaMedicaOrigen(int citaCod) {
    this.citaMedicaOrigen = citaCod;
  }
  
  public void setEspecialidadCodigo(int emDestinoCod) {
    this.especialidadCodigo = emDestinoCod;
  }
  
  public void setEstado(int i) {
    this.estado = i;
  }
  
  public void setMedicoCodigo(int paDestinoCod) {
    this.medicoCodigo = paDestinoCod;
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
  
  public void setEstadoPago(int i) {
    this.estadoPago = i;
  }
  
  public void setNombresCompletos(String perNombreCompleto) {
    this.nombresCompletos = perNombreCompleto;
  }
  
  public void setUrlAtender(String string) {
    this.urlAtender = string;
  }
}
