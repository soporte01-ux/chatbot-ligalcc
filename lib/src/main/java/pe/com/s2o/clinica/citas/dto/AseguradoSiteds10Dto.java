package pe.com.s2o.clinica.citas.dto;

import java.util.Date;
import java.util.List;
import java.util.Map;
import javax.faces.model.SelectItem;
import pe.com.s2o.clinica.citas.dto.AseguradoSiteds10CobDto;
import pe.com.s2o.clinica.citas.dto.SitedsAseguradoCarenciaDto;
import pe.com.s2o.clinica.citas.dto.SitedsAseguradoProcedimientosDto;
import pe.com.s2o.clinica.citas.dto.SitedsAseguradoRestriccionesDto;
import pe.com.s2o.clinica.citas.dto.SitedsAseguradoTiempoEspDto;

public class AseguradoSiteds10Dto {
  protected double coaseguro;
  
  protected String codigo;
  
  protected String coAfiliado;
  
  protected String contratoNumero;
  
  protected double deducible;
  
  protected String edad;
  
  protected int estadoCodigo;
  
  protected String estado;
  
  protected String empresaContratante;
  
  protected Date feNacimiento;
  
  protected Date fin;
  
  protected Date inclucionEPS;
  
  protected Map<String, AseguradoSiteds10CobDto> mapCobertura;
  
  protected String moneda;
  
  protected String nroCarnet;
  
  protected String obAdicionales;
  
  protected String obAsegurado;
  
  protected String obUsuario;
  
  protected String planCodigo;
  
  protected String parentescoCodigo;
  
  protected String parentesco;
  
  protected String ruc;
  
  protected String servicio;
  
  protected String sexo;
  
  protected String sexoSiteds;
  
  protected List<SelectItem> siCobertura;
  
  protected int tipoAfiliacion;
  
  protected String titular;
  
  protected Date vigenciaFin;
  
  protected Date vigenciaInicio;
  
  protected String documentoTipo;
  
  protected String documentoNumero;
  
  protected String nombreCompleto;
  
  protected List<SitedsAseguradoRestriccionesDto> lstRestricciones;
  
  protected List<SitedsAseguradoCarenciaDto> lstCarencias;
  
  protected List<SitedsAseguradoProcedimientosDto> lstProcedimientos;
  
  protected List<SitedsAseguradoTiempoEspDto> lstTiempoEsp;
  
  protected boolean validarEstado;
  
  protected String codigoParentesco;
  
  protected String coProducto;
  
  protected String deProducto;
  
  protected String tipoExclusion;
  
  protected List<SelectItem> siProducto;
  
  protected List<SelectItem> siTipoAfiliacion;
  
  protected String apPaternoPaciente;
  
  protected String apMaternoPaciente;
  
  protected String noPaciente;
  
  protected String nuPoliza;
  
  protected String nuCertificado;
  
  protected String coTiPoliza;
  
  protected String nuPlan;
  
  protected String tiPlanSalud;
  
  protected String esMarital;
  
  protected String caContratante;
  
  protected String noPaContratante;
  
  protected String noContratante;
  
  protected String noMaContratante;
  
  protected String tiDoContratante;
  
  protected String idReContratante;
  
  protected String coReContratante;
  
  protected String caTitular;
  
  protected String noPaTitular;
  
  protected String noTitular;
  
  protected String coAfTitular;
  
  protected String noMaTitular;
  
  protected String tiDoTitular;
  
  protected String idReTitular;
  
  protected String nuDoTitular;
  
  protected String feIncTitular;
  
  protected String coTiCobertura;
  
  protected String nuContratoPaciente;
  
  protected String soBeneficio;
  
  protected String nuSoBeneficio;
  
  protected String caPaciente;
  
  protected String codigoAccidente;
  
  protected String tipoAccidente;
  
  protected Date fechaAccidente;
  
  protected Date fechaAfiliacion;
  
  public String getCaPaciente() {
    return this.caPaciente;
  }
  
  public void setCaPaciente(String caPaciente) {
    this.caPaciente = caPaciente;
  }
  
  public String getCodigoAccidente() {
    return this.codigoAccidente;
  }
  
  public void setCodigoAccidente(String codigoAccidente) {
    this.codigoAccidente = codigoAccidente;
  }
  
  public Date getFechaAccidente() {
    return this.fechaAccidente;
  }
  
  public void setFechaAccidente(Date fechaAccidente) {
    this.fechaAccidente = fechaAccidente;
  }
  
  public Date getFechaAfiliacion() {
    return this.fechaAfiliacion;
  }
  
  public void setFechaAfiliacion(Date fechaAfiliacion) {
    this.fechaAfiliacion = fechaAfiliacion;
  }
  
  public String getTipoAccidente() {
    return this.tipoAccidente;
  }
  
  public void setTipoAccidente(String tipoAccidente) {
    this.tipoAccidente = tipoAccidente;
  }
  
  public String getSexoSiteds() {
    return this.sexoSiteds;
  }
  
  public void setSexoSiteds(String sexoSiteds) {
    this.sexoSiteds = sexoSiteds;
  }
  
  public List<SitedsAseguradoCarenciaDto> getLstCarencias() {
    return this.lstCarencias;
  }
  
  public void setLstCarencias(List<SitedsAseguradoCarenciaDto> lstCarencias) {
    this.lstCarencias = lstCarencias;
  }
  
  public List<SitedsAseguradoProcedimientosDto> getLstProcedimientos() {
    return this.lstProcedimientos;
  }
  
  public void setLstProcedimientos(List<SitedsAseguradoProcedimientosDto> lstProcedimientos) {
    this.lstProcedimientos = lstProcedimientos;
  }
  
  public List<SitedsAseguradoTiempoEspDto> getLstTiempoEsp() {
    return this.lstTiempoEsp;
  }
  
  public void setLstTiempoEsp(List<SitedsAseguradoTiempoEspDto> lstTiempoEsp) {
    this.lstTiempoEsp = lstTiempoEsp;
  }
  
  public String getNuSoBeneficio() {
    return this.nuSoBeneficio;
  }
  
  public void setNuSoBeneficio(String nuSoBeneficio) {
    this.nuSoBeneficio = nuSoBeneficio;
  }
  
  public String getSoBeneficio() {
    return this.soBeneficio;
  }
  
  public void setSoBeneficio(String soBeneficio) {
    this.soBeneficio = soBeneficio;
  }
  
  public String getNuContratoPaciente() {
    return this.nuContratoPaciente;
  }
  
  public void setNuContratoPaciente(String nuContratoPaciente) {
    this.nuContratoPaciente = nuContratoPaciente;
  }
  
  public String getCoAfiliado() {
    return this.coAfiliado;
  }
  
  public void setCoAfiliado(String coAfiliado) {
    this.coAfiliado = coAfiliado;
  }
  
  public String getApMaternoPaciente() {
    return this.apMaternoPaciente;
  }
  
  public void setApMaternoPaciente(String apMaternoPaciente) {
    this.apMaternoPaciente = apMaternoPaciente;
  }
  
  public String getApPaternoPaciente() {
    return this.apPaternoPaciente;
  }
  
  public void setApPaternoPaciente(String apPaternoPaciente) {
    this.apPaternoPaciente = apPaternoPaciente;
  }
  
  public String getNoPaciente() {
    return this.noPaciente;
  }
  
  public void setNoPaciente(String noPaciente) {
    this.noPaciente = noPaciente;
  }
  
  public String getCaContratante() {
    return this.caContratante;
  }
  
  public void setCaContratante(String caContratante) {
    this.caContratante = caContratante;
  }
  
  public String getCaTitular() {
    return this.caTitular;
  }
  
  public void setCaTitular(String caTitular) {
    this.caTitular = caTitular;
  }
  
  public String getCoAfTitular() {
    return this.coAfTitular;
  }
  
  public void setCoAfTitular(String coAfTitular) {
    this.coAfTitular = coAfTitular;
  }
  
  public String getCoReContratante() {
    return this.coReContratante;
  }
  
  public void setCoReContratante(String coReContratante) {
    this.coReContratante = coReContratante;
  }
  
  public String getCoTiCobertura() {
    return this.coTiCobertura;
  }
  
  public void setCoTiCobertura(String coTiCobertura) {
    this.coTiCobertura = coTiCobertura;
  }
  
  public String getFeIncTitular() {
    return this.feIncTitular;
  }
  
  public void setFeIncTitular(String feIncTitular) {
    this.feIncTitular = feIncTitular;
  }
  
  public String getIdReContratante() {
    return this.idReContratante;
  }
  
  public void setIdReContratante(String idReContratante) {
    this.idReContratante = idReContratante;
  }
  
  public String getIdReTitular() {
    return this.idReTitular;
  }
  
  public void setIdReTitular(String idReTitular) {
    this.idReTitular = idReTitular;
  }
  
  public String getNoContratante() {
    return this.noContratante;
  }
  
  public void setNoContratante(String noContratante) {
    this.noContratante = noContratante;
  }
  
  public String getNoMaContratante() {
    return this.noMaContratante;
  }
  
  public void setNoMaContratante(String noMaContratante) {
    this.noMaContratante = noMaContratante;
  }
  
  public String getNoMaTitular() {
    return this.noMaTitular;
  }
  
  public void setNoMaTitular(String noMaTitular) {
    this.noMaTitular = noMaTitular;
  }
  
  public String getNoPaContratante() {
    return this.noPaContratante;
  }
  
  public void setNoPaContratante(String noPaContratante) {
    this.noPaContratante = noPaContratante;
  }
  
  public String getNoPaTitular() {
    return this.noPaTitular;
  }
  
  public void setNoPaTitular(String noPaTitular) {
    this.noPaTitular = noPaTitular;
  }
  
  public String getNoTitular() {
    return this.noTitular;
  }
  
  public void setNoTitular(String noTitular) {
    this.noTitular = noTitular;
  }
  
  public String getTiDoContratante() {
    return this.tiDoContratante;
  }
  
  public void setTiDoContratante(String tiDoContratante) {
    this.tiDoContratante = tiDoContratante;
  }
  
  public String getEsMarital() {
    return this.esMarital;
  }
  
  public void setEsMarital(String esMarital) {
    this.esMarital = esMarital;
  }
  
  public String getNuDoTitular() {
    return this.nuDoTitular;
  }
  
  public void setNuDoTitular(String nuDoTitular) {
    this.nuDoTitular = nuDoTitular;
  }
  
  public String getNuPlan() {
    return this.nuPlan;
  }
  
  public void setNuPlan(String nuPlan) {
    this.nuPlan = nuPlan;
  }
  
  public String getNuPoliza() {
    return this.nuPoliza;
  }
  
  public void setNuPoliza(String nuPoliza) {
    this.nuPoliza = nuPoliza;
  }
  
  public String getNuCertificado() {
    return this.nuCertificado;
  }
  
  public void setNuCertificado(String nuCertificado) {
    this.nuCertificado = nuCertificado;
  }
  
  public String getCoTiPoliza() {
    return this.coTiPoliza;
  }
  
  public void setCoTiPoliza(String coTiPoliza) {
    this.coTiPoliza = coTiPoliza;
  }
  
  public String getTiDoTitular() {
    return this.tiDoTitular;
  }
  
  public void setTiDoTitular(String tiDoTitular) {
    this.tiDoTitular = tiDoTitular;
  }
  
  public String getTiPlanSalud() {
    return this.tiPlanSalud;
  }
  
  public void setTiPlanSalud(String tiPlanSalud) {
    this.tiPlanSalud = tiPlanSalud;
  }
  
  public String getObUsuario() {
    return this.obUsuario;
  }
  
  public void setObUsuario(String obUsuario) {
    this.obUsuario = obUsuario;
  }
  
  public String getTipoExclusion() {
    return this.tipoExclusion;
  }
  
  public void setTipoExclusion(String tipoExclusion) {
    this.tipoExclusion = tipoExclusion;
  }
  
  public String getCodigoParentesco() {
    return this.codigoParentesco;
  }
  
  public void setCodigoParentesco(String codigoParentesco) {
    this.codigoParentesco = codigoParentesco;
  }
  
  public String getCoProducto() {
    return this.coProducto;
  }
  
  public void setCoProducto(String coProducto) {
    this.coProducto = coProducto;
  }
  
  public String getDeProducto() {
    return this.deProducto;
  }
  
  public void setDeProducto(String deProducto) {
    this.deProducto = deProducto;
  }
  
  public boolean getValidarEstado() {
    return this.validarEstado;
  }
  
  public void setValidarEstado(boolean validarEstado) {
    this.validarEstado = validarEstado;
  }
  
  public String getDocumentoNumero() {
    return this.documentoNumero;
  }
  
  public void setDocumentoNumero(String documentoNumero) {
    this.documentoNumero = documentoNumero;
  }
  
  public String getDocumentoTipo() {
    return this.documentoTipo;
  }
  
  public void setDocumentoTipo(String documentoTipo) {
    this.documentoTipo = documentoTipo;
  }
  
  public String getEstado() {
    return this.estado;
  }
  
  public void setEstado(String estado) {
    this.estado = estado;
  }
  
  public List<SelectItem> getSiCobertura() {
    return this.siCobertura;
  }
  
  public void setSiCobertura(List<SelectItem> siCobertura) {
    this.siCobertura = siCobertura;
  }
  
  public String getContratoNumero() {
    return this.contratoNumero;
  }
  
  public void setContratoNumero(String contratoNumero) {
    this.contratoNumero = contratoNumero;
  }
  
  public Map<String, AseguradoSiteds10CobDto> getMapCobertura() {
    return this.mapCobertura;
  }
  
  public void setMapCobertura(Map<String, AseguradoSiteds10CobDto> mapCobertura) {
    this.mapCobertura = mapCobertura;
  }
  
  public String getTitular() {
    return this.titular;
  }
  
  public void setTitular(String titular) {
    this.titular = titular;
  }
  
  public String getCodigo() {
    return this.codigo;
  }
  
  public void setCodigo(String codigo) {
    this.codigo = codigo;
  }
  
  public String getEdad() {
    return this.edad;
  }
  
  public void setEdad(String edad) {
    this.edad = edad;
  }
  
  public Date getFin() {
    return this.fin;
  }
  
  public void setFin(Date fin) {
    this.fin = fin;
  }
  
  public String getMoneda() {
    return this.moneda;
  }
  
  public void setMoneda(String moneda) {
    this.moneda = moneda;
  }
  
  public String getNroCarnet() {
    return this.nroCarnet;
  }
  
  public void setNroCarnet(String nroCarnet) {
    this.nroCarnet = nroCarnet;
  }
  
  public String getObAdicionales() {
    return this.obAdicionales;
  }
  
  public void setObAdicionales(String obAdicionales) {
    this.obAdicionales = obAdicionales;
  }
  
  public String getObAsegurado() {
    return this.obAsegurado;
  }
  
  public void setObAsegurado(String obAsegurado) {
    this.obAsegurado = obAsegurado;
  }
  
  public String getRuc() {
    return this.ruc;
  }
  
  public void setRuc(String ruc) {
    this.ruc = ruc;
  }
  
  public String getServicio() {
    return this.servicio;
  }
  
  public void setServicio(String servicio) {
    this.servicio = servicio;
  }
  
  public String getSexo() {
    return this.sexo;
  }
  
  public void setSexo(String sexo) {
    this.sexo = sexo;
  }
  
  public Date getInclucionEPS() {
    return this.inclucionEPS;
  }
  
  public void setInclucionEPS(Date inclucionEPS) {
    this.inclucionEPS = inclucionEPS;
  }
  
  public int getTipoAfiliacion() {
    return this.tipoAfiliacion;
  }
  
  public void setTipoAfiliacion(int tipoAfiliacion) {
    this.tipoAfiliacion = tipoAfiliacion;
  }
  
  public Date getVigenciaFin() {
    return this.vigenciaFin;
  }
  
  public void setVigenciaFin(Date vigenciaFin) {
    this.vigenciaFin = vigenciaFin;
  }
  
  public Date getVigenciaInicio() {
    return this.vigenciaInicio;
  }
  
  public void setVigenciaInicio(Date vigenciaInicio) {
    this.vigenciaInicio = vigenciaInicio;
  }
  
  public String getEmpresaContratante() {
    return this.empresaContratante;
  }
  
  public void setEmpresaContratante(String empresaContratante) {
    this.empresaContratante = empresaContratante;
  }
  
  public Date getFeNacimiento() {
    return this.feNacimiento;
  }
  
  public void setFeNacimiento(Date feNacimiento) {
    this.feNacimiento = feNacimiento;
  }
  
  public String getParentescoCodigo() {
    return this.parentescoCodigo;
  }
  
  public void setParentescoCodigo(String parentescoCodigo) {
    this.parentescoCodigo = parentescoCodigo;
  }
  
  public List<SitedsAseguradoRestriccionesDto> getLstRestricciones() {
    return this.lstRestricciones;
  }
  
  public void setLstRestricciones(List<SitedsAseguradoRestriccionesDto> lstRestricciones) {
    this.lstRestricciones = lstRestricciones;
  }
  
  public String getPlanCodigo() {
    return this.planCodigo;
  }
  
  public void setPlanCodigo(String planCodigo) {
    this.planCodigo = planCodigo;
  }
  
  public int getEstadoCodigo() {
    return this.estadoCodigo;
  }
  
  public void setEstadoCodigo(int estadoCodigo) {
    this.estadoCodigo = estadoCodigo;
  }
  
  public String getParentesco() {
    return this.parentesco;
  }
  
  public void setParentesco(String parentesco) {
    this.parentesco = parentesco;
  }
  
  public double getCoaseguro() {
    return this.coaseguro;
  }
  
  public void setCoaseguro(double coaseguro) {
    this.coaseguro = coaseguro;
  }
  
  public double getDeducible() {
    return this.deducible;
  }
  
  public void setDeducible(double deducible) {
    this.deducible = deducible;
  }
  
  public String getNombreCompleto() {
    return this.nombreCompleto;
  }
  
  public void setNombreCompleto(String nombreCompleto) {
    this.nombreCompleto = nombreCompleto;
  }
  
  public List<SelectItem> getSiProducto() {
    return this.siProducto;
  }
  
  public void setSiProducto(List<SelectItem> siProducto) {
    this.siProducto = siProducto;
  }
  
  public List<SelectItem> getSiTipoAfiliacion() {
    return this.siTipoAfiliacion;
  }
  
  public void setSiTipoAfiliacion(List<SelectItem> siTipoAfiliacion) {
    this.siTipoAfiliacion = siTipoAfiliacion;
  }
}
