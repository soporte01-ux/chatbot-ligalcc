package pe.com.s2o.clinica.citas.rs;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import pe.com.s2o.clinica.citas.dto.AutorizacionDto;
import pe.com.s2o.clinica.citas.dto.ConvenioMontoDto;
import pe.com.s2o.clinica.citas.dto.ConvenioPreHonorarioException;
import pe.com.s2o.clinica.citas.dto.DatosCitaMedicaDtoAnt;
import pe.com.s2o.clinica.citas.dto.DatosPasoDatosVPSDto;
import pe.com.s2o.clinica.citas.dto.FullDataDto;
import pe.com.s2o.clinica.citas.dto.PrecioDto;
import pe.com.s2o.clinica.citas.dto.PrintOaCoberturaTotal;
import pe.com.s2o.clinica.citas.dto.PrintReprogramacion;
import pe.com.s2o.clinica.citas.dto.TipoYvalorDto;
import pe.com.s2o.clinica.citas.ext.ExtDominio;
import pe.com.s2o.clinica.citas.rs.NumberUtil;
import pe.com.s2o.clinica.citas.rs.RequestData;
import pe.com.s2o.clinica.citas.rs.SqlUtilNew;
import pe.com.s2o.clinica.citas.rs.StringDataUtil;
import pe.com.s2o.clinica.citas.rs.config.ConfigRsCitasV1;
import pe.com.s2o.clinica.citas.vps.DatosCitaMedicaDto;
import pe.com.s2o.clinica.citas.vps.ServiceIappV2;
import pe.com.s2o.clinica.citas.vps.ServiceIappV2Service;
import pe.com.s2o.util.meta.DateUtil;
import pe.com.s2o.util.rs.client.Mapo;
import pe.com.s2o.util.rs.client.UtilResponse;

@Path("citas/v1")
@Stateless
@LocalBean
public class RsCitasV2 {
  private static final String stabId = "tabId";
  
  private static final String stabNombre = "tabNombre";
  
  private ExtDominio extDominio;
  
  @Inject
  private RequestData requestData;
  
  @Inject
  private ConfigRsCitasV1 config;
  
  private static final String ssch_clinica = "sch_clinica";
  
  private static final String scod = "cod";
  
  private static final String snmb = "nmb";
  
  private static final String sdsc = "dsc";
  
  private static final String sdoc = "doc";
  
  private static final String stpDoc = "tpDoc";
  
  private static final String semCod = "emCod";
  
  private static final String stabEspecialidad = "tabEspecialidad";
  
  private static final String selectEspecialidadPorPermiteconsulta = "SELECT DISTINCT(e.*) FROM sch_clinica.tbl_espprofatencion e, sch_clinica.tbl_profatencion_espmedica pae WHERE e.espprofatencion_cod = pae.profatencion_espmedica_emcod  AND (SELECT COUNT(*) FROM sch_clinica.tbl_profatencion_espmedica p WHERE p.profatencion_espmedica_pacod = pae.profatencion_espmedica_pacod  AND p.profatencion_espmedica_emcod = pae.profatencion_espmedica_emcod) > 0  AND e.espprofatencion_permiteConsulta = ? ORDER BY e.espprofatencion_dsc ASC";
  
  private static final String selectPersonaEsPaConConsultaPorEspecialidad = "SELECT DISTINCT(p.*) FROM sch_clinica.tbl_profatencion_espmedica pa, sch_clinica.tbl_persona p,sch_clinica.tbl_profatencion a \r\nWHERE p.persona_cod = pa.profatencion_espmedica_pacod AND pa.profatencion_espmedica_pacod = a.profatencion_persona_cod AND pa.profatencion_espmedica_emcod = ?AND a.profatencion_estado = 1 AND a.profatencion_generaconsulta = 1 ORDER BY p.persona_apep ASC, p.persona_apem ASC, p.persona_nmb1 ASC, p.persona_nmb2 ASC";
  
  private static final String selectICitaVerificacion = "SELECT 1 FROM sch_clinica.tbl_citamedica WHERE citamedica_estado=1 AND citamedica_cod <> ? AND to_char(citamedica_fhcita, 'YYYY-MM-DD HH24:MI')=? AND citamedica_persona_cod=? UNION SELECT 2 FROM sch_clinica.tbl_citamedica WHERE citamedica_estado=1 AND citamedica_cod <> ? AND to_char(citamedica_fhcita, 'YYYY-MM-DD')=? AND citamedica_persona_cod=? AND citamedica_emcod=? UNION SELECT 3 FROM sch_clinica.tbl_citamedica WHERE citamedica_estado=1 AND citamedica_cod <> ? AND to_char(citamedica_fhcita, 'YYYY-MM-DD HH24:MI')=? AND citamedica_emcod=? AND citamedica_pacod=? ";
  
  private static final String selectNCitaPa = "SELECT COUNT(*) FROM sch_clinica.tbl_citamedica WHERE citamedica_estado=1\tAND citamedica_pacod=? AND to_char(citamedica_fhcita, 'YYYY-MM-DD HH24:MI')=?";
  
  private static final String sNO_CITA_SITEDS = "NO_CITA_SITEDS";
  
  private static final String smedId = "medId";
  
  private static final String smedNombres = "medNombres";
  
  private static final String smedMaterno = "medMaterno";
  
  private static final String smedPaterno = "medPaterno";
  
  private static final String sespecialidadDescrip = "especialidadDescrip";
  
  private static final String sHORARIOS = "HORARIOS";
  
  private static final String sfecha = "fecha";
  
  private static final String sFechaMenorHoy = "La fecha de consulta no puede ser menor a hoy";
  
  private static final String sPaConCita = "El doctor ya tiene una cita en el horario indicado";
  
  private static final String sConsId = "consId";
  
  private static final String sturnoId = "turnoId";
  
  private static final String sprofatencion_turno_cod = "profatencion_turno_cod";
  
  private static final String selectStr8601HorarioByEmPaFechastr = "select distinct to_char(hpad.hraprofatenciondet_hinicio, 'YYYY-MM-DD HH24:MI') as fecha,  mrd.maprecintodet_cod AS maprecintodet_cod, pat.profatencion_turno_cod AS profatencion_turno_cod from sch_clinica.tbl_hraprofatencion hpa inner join sch_clinica.tbl_hraprofatenciondet hpad on (hpa.hraprofatencion_cod = hpad.hraprofatenciondet_cod)  LEFT JOIN sch_clinica.tbl_maprecintodet mrd ON (hpad.hraprofatenciondet_maprecintodet_cod = mrd.maprecintodet_cod)  LEFT JOIN sch_clinica.tbl_profatencion_turno pat ON (hpa.hraprofatencion_pacod = pat.profatencion_turno_pacod  and hpa.hraprofatencion_emcod = pat.profatencion_turno_emcod and hpad.hraprofatenciondet_hinicio between pat.profatencion_turno_hinicioprog and pat.profatencion_turno_hfinprog)  where hpa.hraprofatencion_emcod = ? and hpa.hraprofatencion_pacod = ? and hpad.hraprofatenciondet_hinicio >= TO_TIMESTAMP(?,'YYYY-MM-DD') order by  1";
  
  private static final String selectNCitaCodByEmPaFechahorastrEstado = "SELECT COUNT(*) FROM sch_clinica.tbl_citamedica c WHERE c.citamedica_emcod = ? AND c.citamedica_pacod = ? AND TO_CHAR(c.citamedica_fhcita,'YYYY-MM-DD HH24:MI') = ? AND c.citamedica_estado = ? LIMIT 1";
  
  private static final String selectCitaByEmPaFechasupstrEstado = "SELECT c.* FROM sch_clinica.tbl_citamedica c WHERE c.citamedica_emcod = ? AND c.citamedica_pacod = ? AND c.citamedica_fhcita >= TO_TIMESTAMP(?,'YYYY-MM-DD') AND c.citamedica_estado = ? ORDER BY c.citamedica_fhcita ASC";
  
  private static final String selectStr8601HorarioByPaFechastr = "select to_char(hpad.hraprofatenciondet_hinicio, 'YYYY-MM-DD HH24:MI') as fecha, hpa.hraprofatencion_emcod,  mrd.maprecintodet_cod AS maprecintodet_cod, pat.profatencion_turno_cod AS profatencion_turno_cod from sch_clinica.tbl_hraprofatencion hpa inner join sch_clinica.tbl_hraprofatenciondet hpad on (hpa.hraprofatencion_cod = hpad.hraprofatenciondet_cod)  LEFT JOIN sch_clinica.tbl_maprecintodet mrd ON (hpad.hraprofatenciondet_maprecintodet_cod = mrd.maprecintodet_cod)  LEFT JOIN sch_clinica.tbl_profatencion_turno pat ON (hpa.hraprofatencion_pacod = pat.profatencion_turno_pacod  and hpa.hraprofatencion_emcod = pat.profatencion_turno_emcod and hpad.hraprofatenciondet_hinicio between pat.profatencion_turno_hinicioprog and pat.profatencion_turno_hfinprog) where hpa.hraprofatencion_pacod = ? and hpad.hraprofatenciondet_hinicio >= TO_TIMESTAMP(?,'YYYY-MM-DD') order by  1";
  
  private static final String selectCitaByPaFechasupstrEstado = "SELECT c.* FROM sch_clinica.tbl_citamedica c WHERE c.citamedica_pacod = ? AND c.citamedica_fhcita >= TO_TIMESTAMP(?,'YYYY-MM-DD') AND c.citamedica_estado = ? ORDER BY c.citamedica_fhcita ASC";
  
  private static final String selectStr8601HorarioByEmFechastr = "select to_char(hpad.hraprofatenciondet_hinicio, 'YYYY-MM-DD HH24:MI') as fecha, hpa.hraprofatencion_pacod,  mrd.maprecintodet_cod AS maprecintodet_cod, pat.profatencion_turno_cod AS profatencion_turno_cod from sch_clinica.tbl_hraprofatencion hpa inner join sch_clinica.tbl_hraprofatenciondet hpad on (hpa.hraprofatencion_cod = hpad.hraprofatenciondet_cod)  LEFT JOIN sch_clinica.tbl_maprecintodet mrd ON (hpad.hraprofatenciondet_maprecintodet_cod = mrd.maprecintodet_cod)  LEFT JOIN sch_clinica.tbl_profatencion_turno pat ON (hpa.hraprofatencion_pacod = pat.profatencion_turno_pacod  and hpa.hraprofatencion_emcod = pat.profatencion_turno_emcod and hpad.hraprofatenciondet_hinicio between pat.profatencion_turno_hinicioprog and pat.profatencion_turno_hfinprog) where hpa.hraprofatencion_emcod = ? and hpad.hraprofatenciondet_hinicio >= TO_TIMESTAMP(?,'YYYY-MM-DD') order by  1";
  
  private static final String selectCitaByEmFechasupstrEstado = "SELECT c.* FROM sch_clinica.tbl_citamedica c WHERE c.citamedica_emcod = ? AND c.citamedica_fhcita >= TO_TIMESTAMP(?,'YYYY-MM-DD') AND c.citamedica_estado = ? ORDER BY c.citamedica_fhcita ASC";
  
  private static final String formatoFechaSql = "yyyy-MM-dd";
  
  private static final String formatoFechaSiteds = "yyyyMMdd";
  
  private static final String formatoFechaHoraSql = "yyyy-MM-dd HH:mm";
  
  private static final String formatoFechaHoraLog = "yyyy-MM-dd HH:mm:ss";
  
  private static final String stbl_persona = "tbl_persona";
  
  private static final String shraprofatencion_emcod = "hraprofatencion_emcod";
  
  private static final String shraprofatencion_pacod = "hraprofatencion_pacod";
  
  private static final String ssolId = "solId";
  
  private static final String ssolFechaProg = "solFechaProg";
  
  private static final String ssolTipoDescrip = "solTipoDescrip";
  
  private static final String snombreCompletoMedico = "nombreCompletoMedico";
  
  private static final String sespecialidadMedico = "especialidadMedico";
  
  private static final String selectCitaByPerFechasupstrEstado = "SELECT c.* FROM sch_clinica.tbl_citamedica c WHERE c.citamedica_persona_cod = ? AND c.citamedica_fhcita >= TO_TIMESTAMP(?,'YYYY-MM-DD') AND c.citamedica_estado = ? ORDER BY c.citamedica_fhcita ASC";
  
  private static final String scitamedica_tpaciente_cod = "citamedica_tpaciente_cod";
  
  private static final String stbl_tppaciente = "tbl_tppaciente";
  
  private static final String stppaciente_cod = "tppaciente_cod";
  
  private static final String stppaciente_dsc = "tppaciente_dsc";
  
  private static final String spersona_fecnac = "persona_fecnac";
  
  private static final String sperTpdoc = "perTpdoc";
  
  private static final String stbl_tpidensunat = "tbl_tpidensunat";
  
  private static final String stpidensunat_cod = "tpidensunat_cod";
  
  private static final String stpidensunat_dsc = "tpidensunat_dsc";
  
  private static final String selectCitaByPerAnioEstado = "SELECT c.* FROM sch_clinica.tbl_citamedica c WHERE c.citamedica_persona_cod = ? AND EXTRACT (YEAR FROM c.citamedica_fhcita) = ? AND c.citamedica_estado = ? ORDER BY c.citamedica_fhcita ASC";
  
  private static final String stieneLaboratorio = "tieneLaboratorio";
  
  private static final String stieneRecetaMedica = "tieneRecetaMedica";
  
  private static final String stieneInformeMedico = "tieneInformeMedico";
  
  private static final String stieneServicioImagenes = "tieneServicioImagenes";
  
  private static final String stieneCertificadoMedico = "tieneCertificadoMedico";
  
  private static final String stieneDescansoMedico = "tieneDescansoMedico";
  
  private static final String stbl_aseguradora = "tbl_aseguradora";
  
  private static final String saseguradora_siteds_entidad = "aseguradora_siteds_entidad";
  
  private static final String saseguradora_negociacionprecio_coddflt = "aseguradora_negociacionprecio_coddflt";
  
  private static final String saseguradora_codsiteds = "aseguradora_codsiteds";
  
  private static final String saseguradora_tipofacturacion = "aseguradora_tipofacturacion";
  
  private static final String saseguradora_codfinanciador = "aseguradora_codfinanciador";
  
  private static final String saseguradora_appcode = "aseguradora_appcode";
  
  private static final String saseguradora_tipo = "aseguradora_tipo";
  
  private static final String saseguradora_codiafas = "aseguradora_codiafas";
  
  private static final String saseguradora_cod = "aseguradora_cod";
  
  private static final String saseguradora_wdsiteds = "aseguradora_wdsiteds";
  
  private static final String sdescripcionSeguro = "descripcionSeguro";
  
  private static final String scodigoSeguro = "codigoSeguro";
  
  private static final String selectEmpresasAseguradoras = "SELECT e.* FROM sch_clinica.tbl_aseguradora a INNER JOIN sch_clinica.tbl_empresa e ON e.empresa_cod=a.aseguradora_cod WHERE a.aseguradora_codiafas IS NOT NULL AND TRIM(a.aseguradora_codiafas) != '' AND a.aseguradora_wdsiteds = 1";
  
  private static final String stbl_citamedica = "tbl_citamedica";
  
  private static final String scitamedica_duracion = "citamedica_duracion";
  
  private static final String scitamedica_aseguradora_cod = "citamedica_aseguradora_cod";
  
  private static final String scitamedica_cod = "citamedica_cod";
  
  private static final String scitamedica_emcod = "citamedica_emcod";
  
  private static final String scitamedica_pacod = "citamedica_pacod";
  
  private static final String scitamedica_pagado = "citamedica_pagado";
  
  private static final String scitamedica_persona_cod = "citamedica_persona_cod";
  
  private static final String scitamedica_tpduracion = "citamedica_tpduracion";
  
  private static final String scitamedica_modalidad = "citamedica_modalidad";
  
  private static final String scitamedica_observaciones = "citamedica_observaciones";
  
  private static final String scitamedica_fcreacion = "citamedica_fcreacion";
  
  private static final String scitamedica_fregistro = "citamedica_fregistro";
  
  private static final String scitamedica_origen = "citamedica_origen";
  
  private static final String scitamedica_telcelular = "citamedica_telcelular";
  
  private static final String scitamedica_asistencia = "citamedica_asistencia";
  
  private static final String scitamedica_paturno_cod = "citamedica_paturno_cod";
  
  private static final String scltamedica_req_cambio_mod_cons = "cltamedica_req_cambio_mod_cons";
  
  private static final String scitamedica_fhcita = "citamedica_fhcita";
  
  private static final String scitamedica_modalidad_cons = "citamedica_modalidad_cons";
  
  private static final String scitamedica_estado = "citamedica_estado";
  
  private static final String scitamedica_fhasistencia = "citamedica_fhasistencia";
  
  //private static final String scitamedica_tpaciente_cod = "citamedica_tpaciente_cod";
  
  private static final String scitamedica_solo_receta = "citamedica_solo_receta";
  
  private static final String scitamedica_telfijo = "citamedica_telfijo";
  
  private static final String scitamedica_usrcreacion = "citamedica_usrcreacion";
  
  private static final String sCitamedicaTipo = "citamedica_tipo";
  
  private static final String sCitamedicaUsrregistro = "citamedica_usrregistro";
  
  private static final String sCitamedicaMaprecintodetcod = "citamedica_maprecintodet_cod";
  
  private static final String sCitamedicaMotivoreprog = "citamedica_motivo_reprog";
  
  private static final String sCitamedicaIpcreacion = "citamedica_ipcreacion";
  
  private static final String sCitamedicaTppacmed = "citamedica_tp_pac_med";
  
  private static final String sCitamedicaEstadoatencion = "citamedica_estado_atencion";
  
  private static final String sCitamedicaHcdigital = "citamedica_hcdigital";
  
  private static final String sPerNombre = "perNombre";
  
  private static final String sCelular = "celular";
  
  private static final String sMedicoId = "medicoId";
  
  private static final String sFechaProgramacion = "fechaProgramacion";
  
  private static final String sPeticionSited = "peticionSited";
  
  private static final String sRespuestaSited = "respuestaSited";
  
  private static final String sTblEspprofatencion = "tbl_espprofatencion";
  
  private static final String sEspprofatencionTipo = "espprofatencion_tipo";
  
  private static final String sEspprofatencionDsc = "espprofatencion_dsc";
  
  private static final String sEspprofatencionPermiteconsulta = "espprofatencion_permiteconsulta";
  
  private static final String sEspprofatencionIdigital = "espprofatencion_idigital";
  
  private static final String sEspprofatencionHoracle = "espprofatencion_horacle";
  
  private static final String sEspprofatencionCod = "espprofatencion_cod";
  
  private static final String sEspprofatencionTipoatencion = "espprofatencion_tipo_atencion";
  
  private static final String sEspprofatencionTipoemergenciacuria = "espprofatencion_tipo_emergencia_curia";
  
  private static final String sEspprofatencionUpss = "espprofatencion_upss";
  
  private static final String sEspprofatencionIpmodificacion = "espprofatencion_ipmodificacion";
  
  private static final String sEspprofatencionAgendatipo = "espprofatencion_agenda_tipo";
  
  private static final String sEspprofatencionUsrmodificacion = "espprofatencion_usrmodificacion";
  
  private static final String sEspprofatencionIdsiteds10 = "espprofatencion_idsiteds10";
  
  private static final String sEspprofatencionFmodificacion = "espprofatencion_fmodificacion";
  
  private static final String sEspprofatencionCentrocostocod = "espprofatencion_centrocostocod";
  
  private static final String sEspprofatencionDuracion = "espprofatencion_duracion";
  
  private static final String sEspprofatencionTarifariodetcod = "espprofatencion_tarifariodet_cod";
  
  private static final String sEspprofatencionUpss2 = "espprofatencion_upss2";
  
  private static final String sEspprofatencionTpprofatencioncod = "espprofatencion_tpprofatencion_cod";
  
  private static final String sEspprofatencionVisormodulos = "espprofatencion_visor_modulos";
  
  private static final String sEspprofatencionTriaje = "espprofatencion_triaje";
  
  private static final String sEspprofatencionTarifariodetitem = "espprofatencion_tarifariodet_item";
  
  private static final String sTblPaciente = "tbl_paciente";
  
  private static final String sPacienteApoderado = "paciente_apoderado";
  
  private static final String sPacienteCod = "paciente_cod";
  
  private static final String sPacienteHstclinicacod = "paciente_hstclinica_cod";
  
  private static final String sPacienteHcessalud = "paciente_hcessalud";
  
  private static final String sPacienteAntpatologicoobs = "paciente_antpatologicoobs";
  
  private static final String sPacienteFum = "paciente_fum";
  
  private static final String sPacienteParentescocod = "paciente_parentesco_cod";
  
  private static final String sPacienteFirma = "paciente_firma";
  
  private static final String sMsgOaConFactura = "La orden de atencion con el siguiente codigo ya tiene factura generada: ";
  
  private static final String selectSunatVentaPorPreventacod = "SELECT * FROM sch_clinica.tbl_docvntsunat WHERE docvntsunat_predocvnt_cod = ? \tORDER BY docvntsunat_femision DESC";
  
  private static final String sTblContasiento = "tbl_cont_asiento";
  
  private static final String sContAsientotpmonedacod = "cont_asiento_tpmoneda_cod";
  
  private static final String sContAsientoperiodoaux = "cont_asiento_periodo_aux";
  
  private static final String sContAsientofcreacion = "cont_asiento_fcreacion";
  
  private static final String sContAsientotpasientocod = "cont_asiento_tpasiento_cod";
  
  private static final String sContAsientousrcreacion = "cont_asiento_usrcreacion";
  
  private static final String sContAsientofregistro = "cont_asiento_fregistro";
  
  private static final String sContAsientoseriedocreffin = "cont_asiento_seriedocref_fin";
  
  private static final String sContAsientofcontabilizacion = "cont_asiento_fcontabilizacion";
  
  private static final String sContAsientoipcreacion = "cont_asiento_ipcreacion";
  
  private static final String sContAsientorango = "cont_asiento_rango";
  
  private static final String sContAsientoctacte = "cont_asiento_ctacte";
  
  private static final String sContAsientocorrelativo = "cont_asiento_correlativo";
  
  private static final String sContAsientotpregistro = "cont_asiento_tpregistro";
  
  private static final String sContAsientoappoperacioncod = "cont_asiento_appoperacion_cod";
  
  private static final String sContAsientonrooperacion = "cont_asiento_nro_operacion";
  
  private static final String sContAsientoobs = "cont_asiento_obs";
  
  private static final String sContAsientonrodocrefinicio = "cont_asiento_nrodocref_inicio";
  
  private static final String sContAsientoestado = "cont_asiento_estado";
  
  private static final String sContAsientocod = "cont_asiento_cod";
  
  private static final String sContAsientodetraccionnrodoc = "cont_asiento_detraccion_nrodoc";
  
  private static final String sContAsientonrovoucher = "cont_asiento_nrovoucher";
  
  private static final String sContAsientotpcambiocod = "cont_asiento_tpcambio_cod";
  
  private static final String sContAsientodetraccionfregistro = "cont_asiento_detraccion_fregistro";
  
  private static final String sContAsientonrovouchertemp = "cont_asiento_nrovoucher_temp";
  
  private static final String sContAsientonrodocreffin = "cont_asiento_nrodocref_fin";
  
  private static final String sContAsientoccostocod = "cont_asiento_ccosto_cod";
  
  private static final String sContAsientoperiodotemp = "cont_asiento_periodo_temp";
  
  private static final String sContAsientotporigen = "cont_asiento_tporigen";
  
  private static final String sContAsientoglosa = "cont_asiento_glosa";
  
  private static final String sContAsientotpcorrentista = "cont_asiento_tpcorrentista";
  
  private static final String sContAsientoperiodo = "cont_asiento_periodo";
  
  private static final String sContAsientotpdocref = "cont_asiento_tpdocref";
  
  private static final String sContAsientoagencia = "cont_asiento_agencia";
  
  private static final String sContAsientodomiciliado = "cont_asiento_domiciliado";
  
  private static final String sContAsientocorrentistacod = "cont_asiento_correntista_cod";
  
  private static final String sContAsientoseriedocrefinicio = "cont_asiento_seriedocref_inicio";
  
  private static final String selectContAsientoPorSerieNrodocTpDocReg = "SELECT * FROM sch_clinica.tbl_cont_asiento WHERE cont_asiento_seriedocref_inicio=? AND cont_asiento_seriedocref_fin = ? AND cont_asiento_nrodocref_inicio=? AND cont_asiento_nrodocref_fin=? AND cont_asiento_tpdocref=? AND cont_asiento_tpregistro=?";
  
  private static final String sPrmEnvioVps = "ENVIO_DATA_VPS";
  
  private static final String sPrmEnvioVpsV2 = "ENVIO_DATA_VPS_V2";
  
  private static final String sCerradoAdmin = "Cerrado Administrativo";
  
  private static final String sTblUsuarioApp = "tbl_usuario_app";
  
  private static final String sUsuarioCuenta = "usuario_cuenta";
  
  private static final String sUsuarioPersonaCod = "usuario_persona_cod";
  
  private static final String sCuenta = "cuenta";
  
  private static final String sEsPrincipal = "esPrincipal";
  
  private static final String sPersonaFamiliaipcreacion = "persona_familia_ipcreacion";
  
  private static final String sPersonaFamiliausrcreacion = "persona_familia_usrcreacion";
  
  private static final String sPersonaFamiliafcreacion = "persona_familia_fcreacion";
  
  private static final String sPersonaCod = "persona_cod";
  
  private static final String sPersonaNmb1 = "persona_nmb1";
  
  private static final String sPersonaNmb2 = "persona_nmb2";
  
  private static final String sPersonaApep = "persona_apep";
  
  private static final String sPersonaApem = "persona_apem";
  
  private static final String sPersonaTpIdentidad = "persona_tpidentidad";
  
  private static final String sPersonaNrodoc = "persona_nrodoc";
  
  private static final String sPersonaMail = "persona_mail";
  
  private static final String sPersonaCel = "persona_cel";
  
  private static final String sPersonaSexo = "persona_sexo";
  
  private static final String sPersonaTpidentidad = "persona_tpidentidad";
  
  private static final String sPersonaFecNac = "persona_fecnac";
  
  private static final String sPersonaFcreacion = "persona_fcreacion";
  
  private static final String sPersonaUsrcreacion = "persona_usrcreacion";
  
  private static final String sPersonaIpcreacion = "persona_ipcreacion";
  
  private static final String sPersonaFregistro = "persona_fregistro";
  
  private static final String sPersonaIpregistro = "persona_ipregistro";
  
  private static final String sPersonaUsrRegistro = "persona_usrregistro";
  
  private static final String sPerNombre1 = "perNombre1";
  
  private static final String sPerNombre2 = "perNombre2";
  
  private static final String sPerApPaterno = "perApPaterno";
  
  private static final String sPerApMaterno = "perApMaterno";
  
  private static final String sPerFechaNac = "perFechaNac";
  
  private static final String sPerCorreo = "perCorreo";
  
  private static final String sPerCelular = "perCelular";
  
  private static final String sPerDocTipo = "perDocTipo";
  
  private static final String sPerDocNro = "perDocNro";
  
  private static final String sPerCuenta = "perCuenta";
  
  private static final String sPerPassword = "perPassword";
  
  private static final String sPerId = "perId";
  
  private static final String sPerEdad = "perEdad";
  
  private static final String sPerDni = "perDni";
  
  private static final String sPerSexoDes = "perSexoDes";
  
  private static final String sPerNombres = "perNombres";
  
  private static final String sPerSexo = "perSexo";
  
  private static final String sPerTipoDocDes = "perTipoDocDes";
  
  private static final String sTabSexo = "tabSexo";
  
  private static final String sTabParent = "tabParent";
  
  private static final String selectPersonaPacientePorApsNroDoc = "SELECT persona_cod FROM sch_clinica.tbl_persona p \tINNER JOIN sch_clinica.tbl_paciente pac ON pac.paciente_cod=persona_cod\tWHERE UPPER(persona_apep)=? AND UPPER(persona_apem)=? \tAND persona_tpidentidad = ? AND persona_nrodoc=? ORDER BY persona_cod ASC LIMIT 1";
  
  private static final String sFamiliarYaRegistrado = "El titular ya tiene como familiar a la persona con id de persona: ";
  
  private static final String sTblPersonafamilia = "tbl_persona_familia";
  
  private static final String sPersonaFamilianrodependientes = "persona_familia_nro_dependientes";
  
  private static final String sPersonaFamilianiveleducativo = "persona_familia_nivel_educativo";
  
  private static final String sPersonaFamiliatipotrabajo = "persona_familia_tipo_trabajo";
  
  private static final String sPersonaFamiliacod = "persona_familia_cod";
  
  private static final String sPersonaFamiliafacod = "persona_familia_facod";
  
  private static final String sPersonaFamiliapercod = "persona_familia_percod";
  
  private static final String sPersonaFamiliaparentescocod = "persona_familia_parentesco_cod";
  
  private static final String selectPersonaFamiliarByPerCod = "SELECT p.*, f.persona_familia_parentesco_cod FROM sch_clinica.tbl_persona_familia AS f INNER JOIN sch_clinica.tbl_persona p ON p.persona_cod=persona_familia_facod WHERE f.persona_familia_percod=?";
  
  private static final String selectCountFamiliarByPerCodFamCod = "SELECT COUNT(*) FROM sch_clinica.tbl_persona_familia AS f INNER JOIN sch_clinica.tbl_persona p ON p.persona_cod=f.persona_familia_facod WHERE f.persona_familia_percod=? AND f.persona_familia_facod=?";
  
  private static final String sPerNombreCompleto = "perNombreCompleto";
  
  private static final String sMsgHorarioOcupado = "El horario indicado para la cita ha sido ocupado por otro paciente";
  
  private static final String sTblPrehonorariodscto = "tbl_prehonorario_dscto";
  
  private static final String sPrehonorarioDsctocierrecod = "prehonorario_dscto_cierrecod";
  
  private static final String sPrehonorarioDsctomarcador = "prehonorario_dscto_marcador";
  
  private static final String sPrehonorarioDsctofmodificacion = "prehonorario_dscto_fmodificacion";
  
  private static final String sPrehonorarioDsctoordpago = "prehonorario_dscto_ordpago";
  
  private static final String sPrehonorarioDsctoipregistro = "prehonorario_dscto_ipregistro";
  
  private static final String sPrehonorarioDsctoanulado = "prehonorario_dscto_anulado";
  
  private static final String sPrehonorarioDsctopacod = "prehonorario_dscto_pacod";
  
  private static final String sPrehonorarioDsctomonto = "prehonorario_dscto_monto";
  
  private static final String sPrehonorarioDsctoestado = "prehonorario_dscto_estado";
  
  private static final String sPrehonorarioDsctooacodigo = "prehonorario_dscto_oa_codigo";
  
  private static final String sPrehonorarioDsctotpmotivo = "prehonorario_dscto_tpmotivo";
  
  private static final String sPrehonorarioDsctocod = "prehonorario_dscto_cod";
  
  private static final String sPrehonorarioDsctofregistro = "prehonorario_dscto_fregistro";
  
  private static final String sPrehonorarioDsctousrregistro = "prehonorario_dscto_usrregistro";
  
  private static final String sPrehonorarioDsctousrmodificacion = "prehonorario_dscto_usrmodificacion";
  
  private static final String sPrehonorarioDsctotipo = "prehonorario_dscto_tipo";
  
  private static final String sPrehonorarioDsctoprehcod = "prehonorario_dscto_prehcod";
  
  private static final String sPrehonorarioDsctoobs = "prehonorario_dscto_obs";
  
  private static final String sPrehonorarioDsctoipmodificacion = "prehonorario_dscto_ipmodificacion";
  
  private static final String sPrehonorarioDsctodocrefcod = "prehonorario_dscto_docref_cod";
  
  private static final String sReprogCita = "REPROGRAMACIDE CITA.";
  
  private static final String sTblHraprofatencionreprog = "tbl_hraprofatencion_reprog";
  
  private static final String sHraprofatencionReprogpafinal = "hraprofatencion_reprog_pafinal";
  
  private static final String sHraprofatencionReprogfcreacion = "hraprofatencion_reprog_fcreacion";
  
  private static final String sHraprofatencionReprogfinicial = "hraprofatencion_reprog_finicial";
  
  private static final String sHraprofatencionReprogeminicial = "hraprofatencion_reprog_eminicial";
  
  private static final String sHraprofatencionReprogmotivoreprogcod = "hraprofatencion_reprog_motivo_reprog_cod";
  
  private static final String sHraprofatencionReprogpacientecod = "hraprofatencion_reprog_paciente_cod";
  
  private static final String sHraprofatencionReprogpainicial = "hraprofatencion_reprog_painicial";
  
  private static final String sHraprofatencionReprogipcreacion = "hraprofatencion_reprog_ipcreacion";
  
  private static final String sHraprofatencionReprogcitamedicacod = "hraprofatencion_reprog_citamedica_cod";
  
  private static final String sHraprofatencionReprogcod = "hraprofatencion_reprog_cod";
  
  private static final String sHraprofatencionReprogffinal = "hraprofatencion_reprog_ffinal";
  
  private static final String sHraprofatencionReprogfreprog = "hraprofatencion_reprog_freprog";
  
  private static final String sHraprofatencionReprogcatmotivoreprogcod = "hraprofatencion_reprog_catmotivo_reprog_cod";
  
  private static final String sHraprofatencionReprogusrcreacion = "hraprofatencion_reprog_usrcreacion";
  
  private static final String sHraprofatencionReprogemfinal = "hraprofatencion_reprog_emfinal";
  
  private static final String sTblHstclinicamovimiento = "tbl_hstclinica_movimiento";
  
  private static final String sHstclinicaMovimientocod = "hstclinica_movimiento_cod";
  
  private static final String sHstclinicaMovimientoipcreacion = "hstclinica_movimiento_ipcreacion";
  
  private static final String sHstclinicaMovimientosolicitantecod = "hstclinica_movimiento_solicitante_cod";
  
  private static final String sHstclinicaMovimientodestinocod = "hstclinica_movimiento_destino_cod";
  
  private static final String sHstclinicaMovimientooacod = "hstclinica_movimiento_oacod";
  
  private static final String sHstclinicaMovimientoestado = "hstclinica_movimiento_estado";
  
  private static final String sHstclinicaMovimientotpmovimiento = "hstclinica_movimiento_tpmovimiento";
  
  private static final String sHstclinicaMovimientohstclinicacod = "hstclinica_movimiento_hstclinica_cod";
  
  private static final String sHstclinicaMovimientoresponsablecod = "hstclinica_movimiento_responsable_cod";
  
  private static final String sHstclinicaMovimientoorigencod = "hstclinica_movimiento_origen_cod";
  
  private static final String sHstclinicaMovimientohstpedidocod = "hstclinica_movimiento_hstpedido_cod";
  
  private static final String sHstclinicaMovimientohrapareprogcod = "hstclinica_movimiento_hrapa_reprog_cod";
  
  private static final String sHstclinicaMovimientousrcreacion = "hstclinica_movimiento_usrcreacion";
  
  private static final String sHstclinicaMovimientooaitem = "hstclinica_movimiento_oaitem";
  
  private static final String sHstclinicaMovimientofcreacion = "hstclinica_movimiento_fcreacion";
  
  private static final String sHstclinicaMovimientofmovimiento = "hstclinica_movimiento_fmovimiento";
  
  private static final String selectHcMovPorOaItem = "SELECT * FROM sch_clinica.tbl_hstclinica_movimiento WHERE hstclinica_movimiento_oacod=? AND hstclinica_movimiento_oaitem=? ORDER BY hstclinica_movimiento_fmovimiento DESC LIMIT 1";
  
  private static final String selectHorarioPadetPorEmPaFechahoraTpagenda = "SELECT hd.* FROM sch_clinica.tbl_hraprofatenciondet AS hd INNER JOIN sch_clinica.tbl_hraprofatencion ON hraprofatenciondet_cod=hraprofatencion_cod WHERE hraprofatencion_emcod=? AND hraprofatencion_pacod=? AND TO_CHAR(hraprofatenciondet_hinicio, 'YYYY-MM-DD HH24:MI')=? AND  hraprofatenciondet_tpagenda=? ORDER BY hraprofatenciondet_hinicio ASC";
  
  private static final String sHraprofatenciondetMaprecintodetcod = "hraprofatenciondet_maprecintodet_cod";
  
  private static final String sTblMaprecintodet = "tbl_maprecintodet";
  
  private static final String sMaprecintodetCod = "maprecintodet_cod";
  
  private static final String sMaprecintodetRecintocod = "maprecintodet_recinto_cod";
  
  private static final String sMaprecintodetIdentificador = "maprecintodet_identificador";
  
  private static final String sMaprecintodetOrden = "maprecintodet_orden";
  
  private static final String sMaprecintodetContalmcod = "maprecintodet_contalm_cod";
  
  private static final String sMaprecintodetFcreacion = "maprecintodet_fcreacion";
  
  private static final String sMaprecintodetEstado = "maprecintodet_estado";
  
  private static final String sMaprecintodetDsc = "maprecintodet_dsc";
  
  private static final String sMaprecintodetIpcreacion = "maprecintodet_ipcreacion";
  
  private static final String sMaprecintodetUsrcreacion = "maprecintodet_usrcreacion";
  
  private static final String sMaprecintodetTipo = "maprecintodet_tipo";
  
  private static final String sMaprecintodetPiso = "maprecintodet_piso";
  
  private static final String sMaprecintodetAreacod = "maprecintodet_area_cod";
  
  private static final String selectMapacodByMaparecintocod = "SELECT maprecinto_map_cod FROM sch_clinica.tbl_maprecinto where maprecinto_cod=?";
  
  private static final String selectEdificiocodByMapacod = "SELECT map_edificio_cod\tFROM sch_clinica.tbl_map WHERE map_cod=?";
  
  private static final String selectEdificiodsc = "select edificio_dsc from sch_clinica.tbl_edificio where edificio_cod=?";
  
  private static final String selectEmdsc = "SELECT espprofatencion_dsc FROM sch_clinica.tbl_espprofatencion where espprofatencion_cod=?";
  
  private static final String formatoFechaGuion = "yyyy-MM-dd";
  
  private static final String formatoHora = "HH:mm";
  
  private static final String sASEGURADO = "ASEGURADO";
  
  private static final String sPrmCodigoNegociacionCverde = "CODIGO_NEGOCIACION_CVERDE";
  
  private static final String sValor = "valor";
  
  private static final String sTblOrdatencion = "tbl_ordatencion";
  
  private static final String sOrdatencionUsregistro = "ordatencion_usregistro";
  
  private static final String sOrdatencionTpacientecod = "ordatencion_tpaciente_cod";
  
  private static final String sOrdatencionControlatencion = "ordatencion_control_atencion";
  
  private static final String sOrdatencionUsrcreacion = "ordatencion_usrcreacion";
  
  private static final String sOrdatencionFfin = "ordatencion_ffin";
  
  private static final String sOrdatencionClasifprestacion = "ordatencion_clasifprestacion";
  
  private static final String sOrdatencionFcierre = "ordatencion_fcierre";
  
  private static final String sOrdatencionObs = "ordatencion_obs";
  
  private static final String sOrdatencionMpcod = "ordatencion_mpcod";
  
  private static final String sOrdatencionTpatencioncod = "ordatencion_tpatencion_cod";
  
  private static final String sOrdatencionPacientecod = "ordatencion_paciente_cod";
  
  private static final String sOrdatencionEstado = "ordatencion_estado";
  
  private static final String sOrdatencionNegprcempasegncod = "ordatencion_negprc_emp_aseg_ncod";
  
  private static final String sOrdatencionIpcreacion = "ordatencion_ipcreacion";
  
  private static final String sOrdatencionAutorizacionact = "ordatencion_autorizacion_act";
  
  private static final String sOrdatencionTporigen = "ordatencion_tporigen";
  
  private static final String sOrdatencionFregistro = "ordatencion_fregistro";
  
  private static final String sOrdatencionFcreacion = "ordatencion_fcreacion";
  
  private static final String sOrdatencionFactualizacion = "ordatencion_factualizacion";
  
  private static final String sOrdatencionMtso = "ordatencion_mtso";
  
  private static final String sOrdatencionHcdigital = "ordatencion_hcdigital";
  
  private static final String sOrdatencionAsegvntcod = "ordatencion_aseg_vntcod";
  
  private static final String sOrdatencionNegprcempasegacod = "ordatencion_negprc_emp_aseg_acod";
  
  private static final String sOrdatencionCod = "ordatencion_cod";
  
  private static final String sOrdatencionEventual = "ordatencion_eventual";
  
  private static final String sOrdatencionNegprcempasegecod = "ordatencion_negprc_emp_aseg_ecod";
  
  private static final String sOrdatencionFdigital = "ordatencion_fdigital";
  
  private static final String sOrdatencionCierreobs = "ordatencion_cierre_obs";
  
  private static final String sTblOrdatencionaseg = "tbl_ordatencionaseg";
  
  private static final String sOrdatencionasegProductocod = "ordatencionaseg_producto_cod";
  
  private static final String sOrdatencionasegUsrcreacion = "ordatencionaseg_usrcreacion";
  
  private static final String sOrdatencionasegIpcreacion = "ordatencionaseg_ipcreacion";
  
  private static final String sOrdatencionasegPpcod = "ordatencionaseg_pp_cod";
  
  private static final String sOrdatencionasegCntinafecto = "ordatencionaseg_cntinafecto";
  
  private static final String sOrdatencionasegMtotope = "ordatencionaseg_mtotope";
  
  private static final String sOrdatencionasegCoberturadsc = "ordatencionaseg_cobertura_dsc";
  
  private static final String sOrdatencionasegCarencia = "ordatencionaseg_carencia";
  
  private static final String sOrdatencionasegMontocambio = "ordatencionaseg_montocambio";
  
  private static final String sOrdatencionasegTpentidad = "ordatencionaseg_tpentidad";
  
  private static final String sOrdatencionasegPolizacod = "ordatencionaseg_poliza_cod";
  
  private static final String sOrdatencionasegObsestado = "ordatencionaseg_obs_estado";
  
  private static final String sOrdatencionasegDeducible = "ordatencionaseg_deducible";
  
  private static final String sOrdatencionasegFauditoriamedica = "ordatencionaseg_fauditoriamedica";
  
  private static final String sOrdatencionasegTpafiliacion = "ordatencionaseg_tpafiliacion";
  
  private static final String sOrdatencionasegCodafiliado = "ordatencionaseg_codafiliado";
  
  private static final String sOrdatencionasegEstado = "ordatencionaseg_estado";
  
  private static final String sOrdatencionasegTpmonedacod = "ordatencionaseg_tpmoneda_cod";
  
  private static final String sOrdatencionasegEmpfacturacodigo = "ordatencionaseg_empfacturacodigo";
  
  private static final String sOrdatencionasegFcreacion = "ordatencionaseg_fcreacion";
  
  private static final String sOrdatencionasegFauditoriaadm = "ordatencionaseg_fauditoriaadm";
  
  private static final String sOrdatencionasegAuditoriaobs = "ordatencionaseg_auditoria_obs";
  
  private static final String sOrdatencionasegCod = "ordatencionaseg_cod";
  
  private static final String sOrdatencionasegFfacturacion = "ordatencionaseg_ffacturacion";
  
  private static final String sOrdatencionasegCoaseguro = "ordatencionaseg_coaseguro";
  
  private static final String sOrdatencionasegCntafecto = "ordatencionaseg_cntafecto";
  
  private static final String sOrdatencionasegUsrcierre = "ordatencionaseg_usrcierre";
  
  private static final String sOrdatencionasegCoberturacod = "ordatencionaseg_cobertura_cod";
  
  private static final String sOrdatencionasegDeducibleme = "ordatencionaseg_deducible_me";
  
  private static final String sTblPredocvnt = "tbl_predocvnt";
  
  private static final String sPredocvntTotalventa = "predocvnt_totalventa";
  
  private static final String sPredocvntPacientecod = "predocvnt_paciente_cod";
  
  private static final String sPredocvntMontonc = "predocvnt_monto_nc";
  
  private static final String sPredocvntRcod = "predocvnt_rcod";
  
  private static final String sPredocvntTotneto = "predocvnt_totneto";
  
  private static final String sPredocvntTotalventasindscto = "predocvnt_totalventa_sindscto";
  
  private static final String sPredocvntIpcreacion = "predocvnt_ipcreacion";
  
  private static final String sPredocvntDelivery = "predocvnt_delivery";
  
  private static final String sPredocvntEstado = "predocvnt_estado";
  
  private static final String sPredocvntEsvirtual = "predocvnt_es_virtual";
  
  private static final String sPredocvntEstadodespacho = "predocvnt_estado_despacho";
  
  private static final String sPredocvntUsrdespacho = "predocvnt_usrdespacho";
  
  private static final String sPredocvntTipo = "predocvnt_tipo";
  
  private static final String sPredocvntMaprecintodetcod = "predocvnt_maprecintodet_cod";
  
  private static final String sPredocvntFcreacion = "predocvnt_fcreacion";
  
  private static final String sPredocvntComision = "predocvnt_comision";
  
  private static final String sPredocvntFdespacho = "predocvnt_fdespacho";
  
  private static final String sPredocvntCod = "predocvnt_cod";
  
  private static final String sPredocvntIgv = "predocvnt_igv";
  
  private static final String sPredocvntUsrcreacion = "predocvnt_usrcreacion";
  
  private static final String sTblPredocvntdet = "tbl_predocvntdet";
  
  private static final String sPredocvntdetCantidad = "predocvntdet_cantidad";
  
  private static final String sPredocvntdetFvencimiento = "predocvntdet_fvencimiento";
  
  private static final String sPredocvntdetAfectoigv = "predocvntdet_afectoigv";
  
  private static final String sPredocvntdetItem = "predocvntdet_item";
  
  private static final String sPredocvntdetPreciounineto = "predocvntdet_preciounineto";
  
  private static final String sPredocvntdetTpgasto = "predocvntdet_tpgasto";
  
  private static final String sPredocvntdetCod = "predocvntdet_cod";
  
  private static final String sPredocvntdetDscto = "predocvntdet_dscto";
  
  private static final String sPredocvntdetUsrcreacion = "predocvntdet_usrcreacion";
  
  private static final String sPredocvntdetPrecioporcentaje = "predocvntdet_precio_porcentaje";
  
  private static final String sPredocvntdetCodant = "predocvntdet_cod_ant";
  
  private static final String sPredocvntdetCoditem = "predocvntdet_cod_item";
  
  private static final String sPredocvntdetPreciouninetoigv = "predocvntdet_preciouninetoigv";
  
  private static final String sPredocvntdetDsctoporcentaje = "predocvntdet_dscto_porcentaje";
  
  private static final String sPredocvntdetElementoitem = "predocvntdet_elemento_item";
  
  private static final String sPredocvntdetFcreacion = "predocvntdet_fcreacion";
  
  private static final String sPredocvntdetMtoexonerado = "predocvntdet_mtoexonerado";
  
  private static final String sPredocvntdetPreciouniventaigv = "predocvntdet_preciouniventaigv";
  
  private static final String sPredocvntdetTpelemento = "predocvntdet_tpelemento";
  
  private static final String sPredocvntdetElementocod = "predocvntdet_elemento_cod";
  
  private static final String sPredocvntdetNrolote = "predocvntdet_nrolote";
  
  private static final String sPredocvntdetTotneto = "predocvntdet_totneto";
  
  private static final String sPredocvntdetContalm = "predocvntdet_contalm";
  
  private static final String sPredocvntdetIpcreacion = "predocvntdet_ipcreacion";
  
  private static final String sPredocvntdetPreciouniventa = "predocvntdet_preciouniventa";
  
  private static final String sTblOrdatenciondet = "tbl_ordatenciondet";
  
  private static final String sOrdatenciondetOrdatencioncod = "ordatenciondet_ordatencion_cod";
  
  private static final String sOrdatenciondetFcreacion = "ordatenciondet_fcreacion";
  
  private static final String sOrdatenciondetIpcreacion = "ordatenciondet_ipcreacion";
  
  private static final String sOrdatenciondetPredocvntitem = "ordatenciondet_predocvnt_item";
  
  private static final String sOrdatenciondetTeleton = "ordatenciondet_teleton";
  
  private static final String sOrdatenciondetPredocvntcod = "ordatenciondet_predocvnt_cod";
  
  private static final String sOrdatenciondetTipodetalle = "ordatenciondet_tipodetalle";
  
  private static final String sOrdatenciondetIncconsgine = "ordatenciondet_inc_cons_gine";
  
  private static final String sOrdatenciondetCie10 = "ordatenciondet_cie10";
  
  private static final String sOrdatenciondetUsrcreacion = "ordatenciondet_usrcreacion";
  
  private static final String sOrdatenciondetIncconsgineestado = "ordatenciondet_inc_cons_gine_estado";
  
  private static final String sOrdatenciondetItem = "ordatenciondet_item";
  
  private static final String sOrdatenciondetTpcondpacienteest = "ordatenciondet_tpcondpaciente_est";
  
  private static final String sOrdatenciondetTpcondpacienteserv = "ordatenciondet_tpcondpaciente_serv";
  
  private static final String sOrdatenciondetTpcons = "ordatenciondet_tpcons";
  
  private static final String sTblOrdatencionasegdet = "tbl_ordatencionasegdet";
  
  private static final String sOrdatencionasegdetMontoaseguradora = "ordatencionasegdet_montoaseguradora";
  
  private static final String sOrdatencionasegdetFcreacion = "ordatencionasegdet_fcreacion";
  
  private static final String sOrdatencionasegdetItem = "ordatencionasegdet_item";
  
  private static final String sOrdatencionasegdetDeducible = "ordatencionasegdet_deducible";
  
  private static final String sOrdatencionasegdetMontototalneto = "ordatencionasegdet_montototalneto";
  
  private static final String sOrdatencionasegdetGrupocod = "ordatencionasegdet_grupo_cod";
  
  private static final String sOrdatencionasegdetEjecucionauditoria = "ordatencionasegdet_ejecucion_auditoria";
  
  private static final String sOrdatencionasegdetGrupotipo = "ordatencionasegdet_grupo_tipo";
  
  private static final String sOrdatencionasegdetUsrcreacion = "ordatencionasegdet_usrcreacion";
  
  private static final String sOrdatencionasegdetOrdatencioncod = "ordatencionasegdet_ordatencion_cod";
  
  private static final String sOrdatencionasegdetObsusuario = "ordatencionasegdet_obs_usuario";
  
  private static final String sOrdatencionasegdetMontototalnetosindscto = "ordatencionasegdet_montototalneto_sindscto";
  
  private static final String sOrdatencionasegdetCoaseguro = "ordatencionasegdet_coaseguro";
  
  private static final String sOrdatencionasegdetIpcreacion = "ordatencionasegdet_ipcreacion";
  
  private static final String sOrdatencionasegdetEstado = "ordatencionasegdet_estado";
  
  private static final String sOrdatencionasegdetMontoasegurado = "ordatencionasegdet_montoasegurado";
  
  private static final String sTblOrdatencionamb = "tbl_ordatencionamb";
  
  private static final String sOrdatencionambOrdatenciondetcod = "ordatencionamb_ordatenciondet_cod";
  
  private static final String sOrdatencionambFcreacion = "ordatencionamb_fcreacion";
  
  private static final String sOrdatencionambUsrcreacion = "ordatencionamb_usrcreacion";
  
  private static final String sOrdatencionambOrdatenciondetitem = "ordatencionamb_ordatenciondet_item";
  
  private static final String sOrdatencionambIpcreacion = "ordatencionamb_ipcreacion";
  
  private static final String sOrdatencionambCitamedicacod = "ordatencionamb_citamedica_cod";
  
  private static final String sOrdatencionambOrdatenciondetrcod = "ordatencionamb_ordatenciondet_rcod";
  
  private static final String sOrdatencionambOrdatenciondetritem = "ordatencionamb_ordatenciondet_ritem";
  
  private static final String sTblDocvntsunat = "tbl_docvntsunat";
  
  private static final String sDocvntsunatPredocvntcod = "docvntsunat_predocvnt_cod";
  
  private static final String sDocvntsunatNro = "docvntsunat_nro";
  
  private static final String sDocvntsunatIpcreacion = "docvntsunat_ipcreacion";
  
  private static final String sDocvntsunatTotalgratuito = "docvntsunat_total_gratuito";
  
  private static final String sDocvntsunatEspagoefectivo = "docvntsunat_espagoefectivo";
  
  private static final String sDocvntsunatTotneto = "docvntsunat_totneto";
  
  private static final String sDocvntsunatSerie = "docvntsunat_serie";
  
  private static final String sDocvntsunatTpdocatencion = "docvntsunat_tpdocatencion";
  
  private static final String sDocvntsunatTipocambio = "docvntsunat_tipocambio";
  
  private static final String sDocvntsunatMontorecibido = "docvntsunat_monto_recibido";
  
  private static final String sDocvntsunatTotalanticipo = "docvntsunat_total_anticipo";
  
  private static final String sDocvntsunatTpref = "docvntsunat_tpref";
  
  private static final String sDocvntsunatTpafecto = "docvntsunat_tpafecto";
  
  private static final String sDocvntsunatCod = "docvntsunat_cod";
  
  private static final String sDocvntsunatUsrcreacion = "docvntsunat_usrcreacion";
  
  private static final String sDocvntsunatCondpagocod = "docvntsunat_condpago_cod";
  
  private static final String sDocvntsunatOicodigo = "docvntsunat_oi_codigo";
  
  private static final String sDocvntsunatTpcliente = "docvntsunat_tpcliente";
  
  private static final String sDocvntsunatTicket = "docvntsunat_ticket";
  
  private static final String sDocvntsunatOacodigo = "docvntsunat_oa_codigo";
  
  private static final String sDocvntsunatId = "docvntsunat_id";
  
  private static final String sDocvntsunatOaitem = "docvntsunat_oa_item";
  
  private static final String sDocvntsunatClientecod = "docvntsunat_cliente_cod";
  
  private static final String sDocvntsunatTpfact = "docvntsunat_tp_fact";
  
  private static final String sDocvntsunatIextract = "docvntsunat_iextract";
  
  private static final String sDocvntsunatFvencimiento = "docvntsunat_fvencimiento";
  
  private static final String sDocvntsunatCajaturnocod = "docvntsunat_caja_turno_cod";
  
  private static final String sDocvntsunatTpserv = "docvntsunat_tpserv";
  
  private static final String sDocvntsunatNoafecto = "docvntsunat_no_afecto";
  
  private static final String sDocvntsunatTotalventa = "docvntsunat_totalventa";
  
  private static final String sDocvntsunatPorcentajeafecto = "docvntsunat_porcentaje_afecto";
  
  private static final String sDocvntsunatAnulado = "docvntsunat_anulado";
  
  private static final String sDocvntsunatPendimp = "docvntsunat_pend_imp";
  
  private static final String sDocvntsunatIgv = "docvntsunat_igv";
  
  private static final String sDocvntsunatClase = "docvntsunat_clase";
  
  private static final String sDocvntsunatFanulacion = "docvntsunat_fanulacion";
  
  private static final String sDocvntsunatTpmoneda = "docvntsunat_tpmoneda";
  
  private static final String sDocvntsunatEoracle = "docvntsunat_eoracle";
  
  private static final String sDocvntsunatTci = "docvntsunat_tci";
  
  private static final String sDocvntsunatFemision = "docvntsunat_femision";
  
  private static final String sDocvntsunatTptoracle = "docvntsunat_tptoracle";
  
  private static final String sDocvntsunatPersonalcod = "docvntsunat_personal_cod";
  
  private static final String sDocvntsunatAfecto = "docvntsunat_afecto";
  
  private static final String sDocvntsunatTpemision = "docvntsunat_tp_emision";
  
  private static final String sDocvntsunatFcreacion = "docvntsunat_fcreacion";
  
  private static final String sDocvntsunatTpdoc = "docvntsunat_tpdoc";
  
  private static final String sTblDocvntsunatdet = "tbl_docvntsunatdet";
  
  private static final String sDocvntsunatdetPreciouniventaigv = "docvntsunatdet_preciouniventaigv";
  
  private static final String sDocvntsunatdetNrolote = "docvntsunatdet_nrolote";
  
  private static final String sDocvntsunatdetAfectoigv = "docvntsunatdet_afectoigv";
  
  private static final String sDocvntsunatdetContalm = "docvntsunatdet_contalm";
  
  private static final String sDocvntsunatdetElementoitem = "docvntsunatdet_elemento_item";
  
  private static final String sDocvntsunatdetPreciounineto = "docvntsunatdet_preciounineto";
  
  private static final String sDocvntsunatdetDsctoporcentaje = "docvntsunatdet_dscto_porcentaje";
  
  private static final String sDocvntsunatdetFvencimiento = "docvntsunatdet_fvencimiento";
  
  private static final String sDocvntsunatdetTpelemento = "docvntsunatdet_tpelemento";
  
  private static final String sDocvntsunatdetPreciouniventa = "docvntsunatdet_preciouniventa";
  
  private static final String sDocvntsunatdetTotneto = "docvntsunatdet_totneto";
  
  private static final String sDocvntsunatdetValordescfac = "docvntsunatdet_valordesc_fac";
  
  private static final String sDocvntsunatdetItem = "docvntsunatdet_item";
  
  private static final String sDocvntsunatdetPreciouninetoigv = "docvntsunatdet_preciouninetoigv";
  
  private static final String sDocvntsunatdetIpcreacion = "docvntsunatdet_ipcreacion";
  
  private static final String sDocvntsunatdetCantidad = "docvntsunatdet_cantidad";
  
  private static final String sDocvntsunatdetItemreferencia = "docvntsunatdet_item_referencia";
  
  private static final String sDocvntsunatdetEoracle = "docvntsunatdet_eoracle";
  
  private static final String sDocvntsunatdetCod = "docvntsunatdet_cod";
  
  private static final String sDocvntsunatdetFcreacion = "docvntsunatdet_fcreacion";
  
  private static final String sDocvntsunatdetUsrcreacion = "docvntsunatdet_usrcreacion";
  
  private static final String sDocvntsunatdetElementocod = "docvntsunatdet_elemento_cod";
  
  private static final String sDocvntsunatdetDeducible = "docvntsunatdet_deducible";
  
  private static final String sTblProfatencionprehonorario = "tbl_profatencion_prehonorario";
  
  private static final String sProfatencionPrehonorariousrcreacion = "profatencion_prehonorario_usrcreacion";
  
  private static final String sProfatencionPrehonorariototalhonorario = "profatencion_prehonorario_totalhonorario";
  
  private static final String sProfatencionPrehonorariototalotros = "profatencion_prehonorario_totalotros";
  
  private static final String sProfatencionPrehonorariousrregistro = "profatencion_prehonorario_usrregistro";
  
  private static final String sProfatencionPrehonorariocod = "profatencion_prehonorario_cod";
  
  private static final String sProfatencionPrehonorariototaldscto = "profatencion_prehonorario_totaldscto";
  
  private static final String sProfatencionPrehonorariototalclinica = "profatencion_prehonorario_totalclinica";
  
  private static final String sProfatencionPrehonorarioestadodonacion = "profatencion_prehonorario_estado_donacion";
  
  private static final String sProfatencionPrehonorarioemisionmagic = "profatencion_prehonorario_emision_magic";
  
  private static final String sProfatencionPrehonorariofcreacion = "profatencion_prehonorario_fcreacion";
  
  private static final String sProfatencionPrehonorariofregistro = "profatencion_prehonorario_fregistro";
  
  private static final String sProfatencionPrehonorarioipcreacion = "profatencion_prehonorario_ipcreacion";
  
  private static final String sProfatencionPrehonorariormitem = "profatencion_prehonorario_rmitem";
  
  private static final String sProfatencionPrehonorariofhabilpago = "profatencion_prehonorario_fhabilpago";
  
  private static final String sProfatencionPrehonorarionro = "profatencion_prehonorario_nro";
  
  private static final String sProfatencionPrehonorarioneto = "profatencion_prehonorario_neto";
  
  private static final String sProfatencionPrehonorariotarifariodetitem = "profatencion_prehonorario_tarifariodet_item";
  
  private static final String sProfatencionPrehonorariomonto = "profatencion_prehonorario_monto";
  
  private static final String sProfatencionPrehonorariofanulacion = "profatencion_prehonorario_fanulacion";
  
  private static final String sProfatencionPrehonorariooacod = "profatencion_prehonorario_oacod";
  
  private static final String sProfatencionPrehonorariomostrarcierre = "profatencion_prehonorario_mostrar_cierre";
  
  private static final String sProfatencionPrehonorarionotacreditocod = "profatencion_prehonorario_nota_credito_cod";
  
  private static final String sProfatencionPrehonorariocodservejecucion = "profatencion_prehonorario_codserv_ejecucion";
  
  private static final String sProfatencionPrehonorariototalventa = "profatencion_prehonorario_totalventa";
  
  private static final String sProfatencionPrehonorarioclase = "profatencion_prehonorario_clase";
  
  private static final String sProfatencionPrehonorariooidetcod = "profatencion_prehonorario_oidet_cod";
  
  private static final String sProfatencionPrehonorariotphonorario = "profatencion_prehonorario_tphonorario";
  
  private static final String sProfatencionPrehonorarioestado = "profatencion_prehonorario_estado";
  
  private static final String sProfatencionPrehonorariotarifariodetcod = "profatencion_prehonorario_tarifariodet_cod";
  
  private static final String sProfatencionPrehonorarioprehanterior = "profatencion_prehonorario_preh_anterior";
  
  private static final String sProfatencionPrehonorariopago = "profatencion_prehonorario_pago";
  
  private static final String sProfatencionPrehonorariopacod = "profatencion_prehonorario_pacod";
  
  private static final String sProfatencionPrehonorarioserie = "profatencion_prehonorario_serie";
  
  private static final String sProfatencionPrehonorariotporigen = "profatencion_prehonorario_tporigen";
  
  private static final String sProfatencionPrehonorarioobspago = "profatencion_prehonorario_obs_pago";
  
  private static final String sProfatencionPrehonorariocierrecod = "profatencion_prehonorario_cierrecod";
  
  private static final String sProfatencionPrehonorariooaitem = "profatencion_prehonorario_oaitem";
  
  private static final String sProfatencionPrehonorariohcod = "profatencion_prehonorario_hcod";
  
  private static final String sProfatencionPrehonorariovntcod = "profatencion_prehonorario_vntcod";
  
  private static final String sProfatencionPrehonorariotpatencion = "profatencion_prehonorario_tpatencion";
  
  private static final String sProfatencionPrehonorarioemcod = "profatencion_prehonorario_emcod";
  
  private static final String sProfatencionPrehonorariocosegporcentaje = "profatencion_prehonorario_coseg_porcentaje";
  
  private static final String sProfatencionPrehonorariopacientecod = "profatencion_prehonorario_paciente_cod";
  
  private static final String sProfatencionPrehonorariofemision = "profatencion_prehonorario_femision";
  
  private static final String sTblOrdatencionhistorial = "tbl_ordatencion_historial";
  
  private static final String sOrdatencionHistorialoicod = "ordatencion_historial_oicod";
  
  private static final String sOrdatencionHistorialdocventacod = "ordatencion_historial_docventa_cod";
  
  private static final String sOrdatencionHistorialusrcreacion = "ordatencion_historial_usrcreacion";
  
  private static final String sOrdatencionHistorialmontoatencion = "ordatencion_historial_monto_atencion";
  
  private static final String sOrdatencionHistorialfcambio = "ordatencion_historial_fcambio";
  
  private static final String sOrdatencionHistorialusrmodificacion = "ordatencion_historial_usrmodificacion";
  
  private static final String sOrdatencionHistorialtppaciente = "ordatencion_historial_tppaciente";
  
  private static final String sOrdatencionHistorialdocreferenciacod = "ordatencion_historial_docreferencia_cod";
  
  private static final String sOrdatencionHistorialcod = "ordatencion_historial_cod";
  
  private static final String sOrdatencionHistorialtpdoc = "ordatencion_historial_tpdoc";
  
  private static final String sOrdatencionHistorialfmodificacion = "ordatencion_historial_fmodificacion";
  
  private static final String sOrdatencionHistorialoacod = "ordatencion_historial_oacod";
  
  private static final String sOrdatencionHistorialipmodificacion = "ordatencion_historial_ipmodificacion";
  
  private static final String sOrdatencionHistorialaseguradoracod = "ordatencion_historial_aseguradora_cod";
  
  private static final String sOrdatencionHistorialipcreacion = "ordatencion_historial_ipcreacion";
  
  private static final String sOrdatencionHistorialestado = "ordatencion_historial_estado";
  
  private static final String sOrdatencionHistorialfcreacion = "ordatencion_historial_fcreacion";
  
  public static final String sNuRucRemitente = "nuRucRemitente";
  
  public static final String sCaRemitente = "caRemitente";
  
  public static final String sNoTransaccion = "noTransaccion";
  
  public static final String sIdRemitente = "idRemitente";
  
  public static final String sIdReceptor = "idReceptor";
  
  public static final String sFeTransaccion = "feTransaccion";
  
  public static final String sHoTransaccion = "hoTransaccion";
  
  public static final String sIdCorrelativo = "idCorrelativo";
  
  public static final String sIdTransaccion = "idTransaccion";
  
  public static final String sTiFinalidad = "tiFinalidad";
  
  public static final String sCaReceptor = "caReceptor";
  
  public static final String sCoAdmisionista = "coAdmisionista";
  
  public static final String sCaPaciente = "caPaciente";
  
  public static final String sApPaternoPaciente = "apPaternoPaciente";
  
  public static final String sNoPaciente = "noPaciente";
  
  public static final String sCoAfPaciente = "coAfPaciente";
  
  public static final String sApMaternoPaciente = "apMaternoPaciente";
  
  public static final String sCoEsPaciente = "coEsPaciente";
  
  public static final String sTiDoPaciente = "tiDoPaciente";
  
  public static final String sNuDoPaciente = "nuDoPaciente";
  
  public static final String sNuIdenEmpleador = "nuIdenEmpleador";
  
  public static final String sNuContratoPaciente = "nuContratoPaciente";
  
  public static final String sNuPoliza = "nuPoliza";
  
  public static final String sNuCertificado = "nuCertificado";
  
  public static final String sCoTiPolizaAfiliacion = "coTiPolizaAfiliacion";
  
  public static final String sCoProducto = "coProducto";
  
  public static final String sDeProducto = "deProducto";
  
  public static final String sNuPlan = "nuPlan";
  
  public static final String sTiPlanSalud = "tiPlanSalud";
  
  public static final String sCoMoneda = "coMoneda";
  
  public static final String sCoParentesco = "coParentesco";
  
  public static final String sSoBeneficio = "soBeneficio";
  
  public static final String sNuSoBeneficio = "nuSoBeneficio";
  
  public static final String sCoEspecialidad = "coEspecialidad";
  
  public static final String sFeNacimiento = "feNacimiento";
  
  public static final String sGenero = "genero";
  
  public static final String sEsMarital = "esMarital";
  
  public static final String sFeIniVigencia = "feIniVigencia";
  
  public static final String sFeFinVigencia = "feFinVigencia";
  
  public static final String sEsCobertura = "esCobertura";
  
  public static final String sNuDecAccidente = "nuDecAccidente";
  
  public static final String sIdInfAccidente = "idInfAccidente";
  
  public static final String sDeTiAccidente = "deTiAccidente";
  
  public static final String sFeAfiliacion = "feAfiliacion";
  
  public static final String sFeOcuAccidente = "feOcuAccidente";
  
  public static final String sNuAtencion = "nuAtencion";
  
  public static final String sIdDerFarmacia = "idDerFarmacia";
  
  public static final String sTiProducto = "tiProducto";
  
  public static final String sDeProductoDeFarmacia = "deProductoDeFarmacia";
  
  public static final String sFeAtencion = "feAtencion";
  
  public static final String sNuCobertura = "nuCobertura";
  
  public static final String sObsCobertura = "obsCobertura";
  
  public static final String sMsgObs = "msgObs";
  
  public static final String sMsgConEspeciales = "msgConEspeciales";
  
  public static final String sCaContratante = "caContratante";
  
  public static final String sNoPaContratante = "noPaContratante";
  
  public static final String sNoContratante = "noContratante";
  
  public static final String sNoMaContratante = "noMaContratante";
  
  public static final String sTiDoContratante = "tiDoContratante";
  
  public static final String sIdReContratante = "idReContratante";
  
  public static final String sCoReContratante = "coReContratante";
  
  public static final String sCaTitular = "caTitular";
  
  public static final String sNoPaTitular = "noPaTitular";
  
  public static final String sNoTitular = "noTitular";
  
  public static final String sCoAfTitular = "coAfTitular";
  
  public static final String sNoMaTitular = "noMaTitular";
  
  public static final String sTiDoTitular = "tiDoTitular";
  
  public static final String sIdReTitular = "idReTitular";
  
  public static final String sNuDoTitular = "nuDoTitular";
  
  public static final String sFeIncTitular = "feIncTitular";
  
  public static final String sNuCobPreExistencia = "nuCobPreExistencia";
  
  public static final String sBeMaxInicial = "beMaxInicial";
  
  public static final String sCanServicio = "canServicio";
  
  public static final String sIdDeProducto = "idDeProducto";
  
  public static final String sCoTiCobertura = "coTiCobertura";
  
  public static final String sCoSubTiCobertura = "coSubTiCobertura";
  
  public static final String sMsgObsPre = "msgObsPre";
  
  public static final String sMsgConEspecialesPre = "msgConEspecialesPre";
  
  public static final String sCoTiMoneda = "coTiMoneda";
  
  public static final String sCoPagoFijo = "coPagoFijo";
  
  public static final String sCoCalServicio = "coCalServicio";
  
  public static final String sCanCalServicio = "canCalServicio";
  
  public static final String sCoPagoVariable = "coPagoVariable";
  
  public static final String sFlagCG = "flagCG";
  
  public static final String sDeflagCG = "deflagCG";
  
  public static final String sFeFinCarencia = "feFinCarencia";
  
  public static final String sFeFinEspera = "feFinEspera";
  
  public static final String sInSolAutProEsp271Detalle = "inSolAutProEsp271Detalle";
  
  public static final String sInSolAutTieEsp271Detalle = "inSolAutTieEsp271Detalle";
  
  public static final String sInSolAutExeCar271Detalle = "inSolAutExeCar271Detalle";
  
  public static final String sInSolAut271Detalle = "inSolAut271Detalle";
  
  public static final String sCaRegafi = "caRegafi";
  
  public static final String sNoPaRegafi = "noPaRegafi";
  
  public static final String sNoRegafi = "noRegafi";
  
  public static final String sCoAfRegafi = "coAfRegafi";
  
  public static final String sNoMaRegafi = "noMaRegafi";
  
  public static final String sTiDoRegafi = "tiDoRegafi";
  
  public static final String sIdReRegafi = "idReRegafi";
  
  public static final String sNuDoRegafi = "nuDoRegafi";
  
  public static final String sFeNaRegafi = "feNaRegafi";
  
  public static final String sGeRegafi = "geRegafi";
  
  public static final String sCoPaisRegafi = "coPaisRegafi";
  
  public static final String sNuControl = "nuControl";
  
  public static final String sNuControlST = "nuControlST";
  
  private static final String sTblSitedscobertura = "tbl_sitedscobertura";
  
  private static final String sSitedscoberturaCod = "sitedscobertura_cod";
  
  private static final String sSitedscoberturaDsc = "sitedscobertura_dsc";
  
  private static final String sTblAppparametro = "tbl_appparametro";
  
  private static final String sAppparametroCod = "appparametro_cod";
  
  private static final String sAppparametroDsc = "appparametro_dsc";
  
  private static final String sAppparametroValor = "appparametro_valor";
  
  private static final String sPrmIgv = "IGV";
  
  private static final String sPrmCodigoHcAlmacen = "CODIGO_HC_ALMACEN";
  
  private static final String sTblCaja = "tbl_caja";
  
  private static final String sCajaCod = "caja_cod";
  
  private static final String sCajaTpEmision = "caja_tp_emision";
  
  private static final String sTblProfatencion = "tbl_profatencion";
  
  private static final String sProfatencionFirma = "profatencion_firma";
  
  private static final String sProfatencionGeneraconsulta = "profatencion_generaconsulta";
  
  private static final String sProfatencionCelular3 = "profatencion_celular3";
  
  private static final String sProfatencionEstado = "profatencion_estado";
  
  private static final String sProfatencionCelular1 = "profatencion_celular1";
  
  private static final String sProfatencionCelular2 = "profatencion_celular2";
  
  private static final String sProfatencionColegiatura = "profatencion_colegiatura";
  
  private static final String sProfatencionDirconsultorio = "profatencion_dirconsultorio";
  
  private static final String sProfatencionConyuquecod = "profatencion_conyuque_cod";
  
  private static final String sProfatencionIpcreacion = "profatencion_ipcreacion";
  
  private static final String sProfatencionUsrcreacion = "profatencion_usrcreacion";
  
  private static final String sProfatencionUrlfoto = "profatencion_urlfoto";
  
  private static final String sProfatencionPersonacod = "profatencion_persona_cod";
  
  private static final String sProfatencionTprofatencioncod = "profatencion_tprofatencion_cod";
  
  private static final String sProfatencionRuc = "profatencion_ruc";
  
  private static final String sProfatencionPagocierre = "profatencion_pagocierre";
  
  private static final String sProfatencionGenerahospitalizacion = "profatencion_genera_hospitalizacion";
  
  private static final String sProfatencionGeneraprehonorario = "profatencion_generaprehonorario";
  
  private static final String sProfatencionReciboprovnum = "profatencion_reciboprovnum";
  
  private static final String sProfatencionGeneraemergencia = "profatencion_genera_emergencia";
  
  private static final String sProfatencionTelconsultorio = "profatencion_telconsultorio";
  
  private static final String sProfatencionResidente = "profatencion_residente";
  
  private static final String sProfatencionReciboatennum = "profatencion_reciboatennum";
  
  private static final String sProfatencionRpc = "profatencion_rpc";
  
  private static final String sProfatencionGeneraquirofano = "profatencion_genera_quirofano";
  
  private static final String sProfatencionFcreacion = "profatencion_fcreacion";
  
  private static final String sProfatencionReciboprovserie = "profatencion_reciboprovserie";
  
  private static final String sMsgFaltaPeticionSited = "Se debe proporcionar el objeto peticionSited con toda la informacion del asegurado Siteds";
  
  private static final String sMsgFaltaRespuestaSited = "Se debe proporcionar el objeto respuestaSited";
  
  private static final String sTblHstclinica = "tbl_hstclinica";
  
  private static final String sHstclinicaHstestadocod = "hstclinica_hstestado_cod";
  
  private static final String sHstclinicaIpcreacion = "hstclinica_ipcreacion";
  
  private static final String sHstclinicaAlmacencod = "hstclinica_almacen_cod";
  
  private static final String sHstclinicaCodubicacion = "hstclinica_cod_ubicacion";
  
  private static final String sHstclinicaUsrcreacion = "hstclinica_usrcreacion";
  
  private static final String sHstclinicaNroanaquel = "hstclinica_nroanaquel";
  
  private static final String sHstclinicaFcreacion = "hstclinica_fcreacion";
  
  private static final String sHstclinicaReferencia = "hstclinica_referencia";
  
  private static final String sHstclinicaFapertura = "hstclinica_fapertura";
  
  private static final String sHstclinicaObservacion = "hstclinica_observacion";
  
  private static final String sHstclinicaCod = "hstclinica_cod";
  
  private static final String sPacienteUsrregistro = "paciente_usrregistro";
  
  private static final String sPacienteUsrcreacion = "paciente_usrcreacion";
  
  private static final String sPacienteIpcreacion = "paciente_ipcreacion";
  
  private static final String sPacienteFregistro = "paciente_fregistro";
  
  private static final String sPacienteFcreacion = "paciente_fcreacion";
  
  private static final String sPacienteIpregistro = "paciente_ipregistro";
  
  private static final String sTblEmpresa = "tbl_empresa";
  
  private static final String sEmpresaSedecod = "empresa_sede_cod";
  
  private static final String sEmpresaRuc = "empresa_ruc";
  
  private static final String sEmpresaFcreacion = "empresa_fcreacion";
  
  private static final String sEmpresaPersonacodcontacto = "empresa_persona_codcontacto";
  
  private static final String sEmpresaTpcontribuyente = "empresa_tpcontribuyente";
  
  private static final String sEmpresaCod = "empresa_cod";
  
  private static final String sEmpresaCiudad = "empresa_ciudad";
  
  private static final String sEmpresaDistrito = "empresa_distrito";
  
  private static final String sEmpresaIpcreacion = "empresa_ipcreacion";
  
  private static final String sEmpresaRznsocial = "empresa_rznsocial";
  
  private static final String sEmpresaDireccion = "empresa_direccion";
  
  private static final String sEmpresaPais = "empresa_pais";
  
  private static final String sEmpresaVinculoempresarial = "empresa_vinculoempresarial";
  
  private static final String sEmpresaProvincia = "empresa_provincia";
  
  private static final String sEmpresaEmailterceros = "empresa_email_terceros";
  
  private static final String sEmpresaRubrocod = "empresa_rubro_cod";
  
  private static final String sEmpresaSedesepscod = "empresa_sedeseps_cod";
  
  private static final String sEmpresaTel3 = "empresa_tel3";
  
  private static final String sEmpresaTel2 = "empresa_tel2";
  
  private static final String sEmpresaTel1 = "empresa_tel1";
  
  private static final String sEmpresaEstcontribuyente = "empresa_estcontribuyente";
  
  private static final String sEmpresaFax = "empresa_fax";
  
  private static final String sEmpresaNmbcomercial = "empresa_nmbcomercial";
  
  private static final String sEmpresaNodomiciliado = "empresa_no_domiciliado";
  
  private static final String sEmpresaUsrcreacion = "empresa_usrcreacion";
  
  private static final String sEmpresaTpidentidad = "empresa_tpidentidad";
  
  private static final String sEmpresaReferenciapersona = "empresa_referencia_persona";
  
  private static final String sEmpresaEmail = "empresa_email";
  
  private static final String sDePlanSalud = "dePlanSalud";
  
  private static final String sDeParentesco = "deParentesco";
  
  private static final String sDeEsPaciente = "deEsPaciente";
  
  private static final String sDeEmpresa = "deEmpresa ";
  
  private static final String sDeCobertura = "deCobertura";
  
  private static final String sDeCobParentesco = "deCobParentesco";
  
  private static final String sDeTiServicio = "deTiServicio";
  
  private static final String sMsgFaltaRespuestaExCarencia = "Se debe proporcionar el objeto respuestaExCarencia, el cual debe contener el campo inConProc271Detalles";
  
  private static final String sMsgFaltaRespuestaPreEx = "Se debe proporcionar el objeto respuestaPreEx, el cual debe contener el campo inConMed271Detalles";
  
  private static final String sMsgFaltaRespuestaProcEspecial = "Se debe proporcionar el objeto respuestaProcEspecial, el cual debe contener el campo inConProc271Detalles";
  
  private static final String sMsgFaltaRespuestaTiEspera = "Se debe proporcionar el objeto respuestaTiEspera, el cual debe contener el campo inConProc271Detalles";
  
  @GET
  @Path("listar-especialidad")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public List<Map<String, Object>> listarEspecialidad() {
    System.out.println("listarEspecialidad");
    Connection cnx = this.config.cnx();
    List<Map<String, Object>> lst = new ArrayList<>();
    List<Map<String, Object>> lstEspecialidades = SqlUtilNew.execSelect("SELECT DISTINCT(e.*) FROM sch_clinica.tbl_espprofatencion e, sch_clinica.tbl_profatencion_espmedica pae WHERE e.espprofatencion_cod = pae.profatencion_espmedica_emcod  AND (SELECT COUNT(*) FROM sch_clinica.tbl_profatencion_espmedica p WHERE p.profatencion_espmedica_pacod = pae.profatencion_espmedica_pacod  AND p.profatencion_espmedica_emcod = pae.profatencion_espmedica_emcod) > 0  AND e.espprofatencion_permiteConsulta = ? ORDER BY e.espprofatencion_dsc ASC", cnx, 
        new Object[] { Integer.valueOf(1) });
    for (Map<String, Object> esp : lstEspecialidades) {
      Map<String, Object> out = new HashMap<>();
      out.put("tabId", esp.get("espprofatencion_cod"));
      out.put("tabNombre", esp.get("espprofatencion_dsc"));
      lst.add(out);
    } 
    this.config.cerrarCnx(cnx);
    return lst;
  }
  
  @GET
  @Path("listar-medicos-por-especialidad")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public List<Map<String, Object>> listarMedicosPorEspecialidad(@QueryParam("tabEspecialidad") int emCod) {
    List<Map<String, Object>> lstMedico = new ArrayList<>();
    Connection cnx = this.config.cnx();
    List<Map<String, Object>> lstPersonas = SqlUtilNew.execSelect("SELECT DISTINCT(p.*) FROM sch_clinica.tbl_profatencion_espmedica pa, sch_clinica.tbl_persona p,sch_clinica.tbl_profatencion a \r\nWHERE p.persona_cod = pa.profatencion_espmedica_pacod AND pa.profatencion_espmedica_pacod = a.profatencion_persona_cod AND pa.profatencion_espmedica_emcod = ?AND a.profatencion_estado = 1 AND a.profatencion_generaconsulta = 1 ORDER BY p.persona_apep ASC, p.persona_apem ASC, p.persona_nmb1 ASC, p.persona_nmb2 ASC", cnx, 
        new Object[] { Integer.valueOf(emCod) });
    Map<String, Object> mapEsp = SqlUtilNew.selectUnico("sch_clinica", "tbl_espprofatencion", cnx, "espprofatencion_cod", 
        Integer.valueOf(emCod));
    for (Map<String, Object> per : lstPersonas) {
      Map<String, Object> out = new HashMap<>();
      out.put("medId", per.get("persona_cod"));
      out.put("medNombres", (new StringBuilder()).append(per.get("persona_nmb1")).append(" ")
          .append((per.get("persona_nmb2") != null) ? per.get("persona_nmb2") : "").toString());
      out.put("medPaterno", per.get("persona_apep"));
      out.put("medMaterno", per.get("persona_apem"));
      out.put("tabEspecialidad", Integer.valueOf(emCod));
      out.put("especialidadDescrip", mapEsp.get("espprofatencion_dsc"));
      lstMedico.add(out);
    } 
    this.config.cerrarCnx(cnx);
    return lstMedico;
  }
  
  @GET
  @Path("listar-horario-medico-especialidad")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Collection<Map<String, Object>> listarHorarioMedicoEspecialidad(@QueryParam("tabEspecialidad") Integer emCod, @QueryParam("medId") Integer paCod, @QueryParam("fecha") String fecha) {
    Collection<Map<String, Object>> lstR = null;
    if (emCod != null && paCod != null) {
      lstR = listarHorarioPorMedicoEspecialidad(emCod, paCod, fecha);
    } else if (emCod != null) {
      lstR = listarHorarioPorEspecialidad(emCod, fecha);
    } else if (paCod != null) {
      lstR = listarHorarioPorMedico(paCod, fecha);
    } 
    return lstR;
  }
  
  @GET
  @Path("listarHorarioPorMedicoEspecialidad")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Collection<Map<String, Object>> listarHorarioPorMedicoEspecialidad(@QueryParam("tabEspecialidad") Integer emCod, @QueryParam("medId") Integer paCod, @QueryParam("fecha") String fecha8601) {
    System.out.println("listarHorarioPorMedicoEspecialidad*");
    Connection cnx = this.config.cnx();
    Date fecha = Mapo.iso8601ToDate(fecha8601);
    System.out.println(DateUtil.toStr(fecha, "yyyy-MM-dd HH:mm"));
    Date hoy = new Date();
    LocalDate ldfecha = fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    LocalDate ldhoy = hoy.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    long ndias = ChronoUnit.DAYS.between(ldhoy, ldfecha);
    if (ndias < 0L) {
      this.config.cerrarCnx(cnx);
      throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "La fecha de consulta no puede ser menor a hoy");
    } 
    Map<String, Object> medico = SqlUtilNew.selectUnico("sch_clinica", "tbl_persona", cnx, "persona_cod", paCod);
    Map<String, Object> especialidad = SqlUtilNew.selectUnico("sch_clinica", "tbl_espprofatencion", cnx, "espprofatencion_cod", 
        emCod);
    List<Map<String, Object>> lstFechasHora = SqlUtilNew.execSelect("select distinct to_char(hpad.hraprofatenciondet_hinicio, 'YYYY-MM-DD HH24:MI') as fecha,  mrd.maprecintodet_cod AS maprecintodet_cod, pat.profatencion_turno_cod AS profatencion_turno_cod from sch_clinica.tbl_hraprofatencion hpa inner join sch_clinica.tbl_hraprofatenciondet hpad on (hpa.hraprofatencion_cod = hpad.hraprofatenciondet_cod)  LEFT JOIN sch_clinica.tbl_maprecintodet mrd ON (hpad.hraprofatenciondet_maprecintodet_cod = mrd.maprecintodet_cod)  LEFT JOIN sch_clinica.tbl_profatencion_turno pat ON (hpa.hraprofatencion_pacod = pat.profatencion_turno_pacod  and hpa.hraprofatencion_emcod = pat.profatencion_turno_emcod and hpad.hraprofatenciondet_hinicio between pat.profatencion_turno_hinicioprog and pat.profatencion_turno_hfinprog)  where hpa.hraprofatencion_emcod = ? and hpa.hraprofatencion_pacod = ? and hpad.hraprofatenciondet_hinicio >= TO_TIMESTAMP(?,'YYYY-MM-DD') order by  1", cnx, 
        new Object[] { emCod, paCod, DateUtil.toStr(fecha, "yyyy-MM-dd") });
    System.out.println("nhorarios=" + lstFechasHora.size());
    List<Map<String, Object>> lstCitas = SqlUtilNew.execSelect("SELECT c.* FROM sch_clinica.tbl_citamedica c WHERE c.citamedica_emcod = ? AND c.citamedica_pacod = ? AND c.citamedica_fhcita >= TO_TIMESTAMP(?,'YYYY-MM-DD') AND c.citamedica_estado = ? ORDER BY c.citamedica_fhcita ASC", cnx, 
        new Object[] { emCod, paCod, DateUtil.toStr(fecha, "yyyy-MM-dd"), Integer.valueOf(1) });
    System.out.println("ncitas=" + lstCitas.size());
    Map<String, Map<String, Object>> mapMap = new HashMap<>();
    for (Map<String, Object> ofecha : lstFechasHora) {
      Date fechaHora = DateUtil.toDate((String)ofecha.get("fecha"), "yyyy-MM-dd HH:mm");
      if (!hayCita(fechaHora, paCod.intValue(), lstCitas, cnx)) {
        String paEm = paCod + "&" + emCod;
        Map<String, Object> map = mapMap.get(paEm);
        List<Map<String, Object>> lstF = (map != null) ? (List<Map<String, Object>>)map.get("HORARIOS") : null;
        if (map == null) {
          map = new HashMap<>();
          map.put("medId", paCod);
          map.put("medNombres", 
              String.valueOf(Mapo.mString(medico, "persona_nmb1")) + " " + (
              (Mapo.mString(medico, "persona_nmb2") != null) ? Mapo.mString(medico, "persona_nmb2") : 
              ""));
          map.put("medPaterno", Mapo.mString(medico, "persona_apep"));
          map.put("medMaterno", Mapo.mString(medico, "persona_apem"));
          map.put("tabEspecialidad", emCod);
          map.put("especialidadDescrip", Mapo.mString(especialidad, "espprofatencion_dsc"));
          mapMap.put(paEm, map);
          lstF = new ArrayList<>();
          map.put("HORARIOS", lstF);
        } 
        Map<String, Object> mf = new HashMap<>();
        mf.put("fecha", Mapo.dateToIso8601(fechaHora));
        mf.put("consId", ofecha.get("maprecintodet_cod"));
        mf.put("turnoId", ofecha.get("profatencion_turno_cod"));
        lstF.add(mf);
      } 
    } 
    this.config.cerrarCnx(cnx);
    return mapMap.values();
  }
  
  @GET
  @Path("listarHorarioPorMedico")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Collection<Map<String, Object>> listarHorarioPorMedico(@QueryParam("medId") Integer paCod, @QueryParam("fecha") String fecha8601) {
    System.out.println("listarHorarioPorMedico*");
    Connection cnx = this.config.cnx();
    Date fecha = Mapo.iso8601ToDate(fecha8601);
    Date hoy = new Date();
    LocalDate ldfecha = fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    LocalDate ldhoy = hoy.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    long ndias = ChronoUnit.DAYS.between(ldhoy, ldfecha);
    if (ndias < 0L) {
      this.config.cerrarCnx(cnx);
      throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "La fecha de consulta no puede ser menor a hoy");
    } 
    Map<String, Object> medico = SqlUtilNew.selectUnico("sch_clinica", "tbl_persona", cnx, "persona_cod", paCod);
    List<Map<String, Object>> lstHoraRes = SqlUtilNew.execSelect("select to_char(hpad.hraprofatenciondet_hinicio, 'YYYY-MM-DD HH24:MI') as fecha, hpa.hraprofatencion_emcod,  mrd.maprecintodet_cod AS maprecintodet_cod, pat.profatencion_turno_cod AS profatencion_turno_cod from sch_clinica.tbl_hraprofatencion hpa inner join sch_clinica.tbl_hraprofatenciondet hpad on (hpa.hraprofatencion_cod = hpad.hraprofatenciondet_cod)  LEFT JOIN sch_clinica.tbl_maprecintodet mrd ON (hpad.hraprofatenciondet_maprecintodet_cod = mrd.maprecintodet_cod)  LEFT JOIN sch_clinica.tbl_profatencion_turno pat ON (hpa.hraprofatencion_pacod = pat.profatencion_turno_pacod  and hpa.hraprofatencion_emcod = pat.profatencion_turno_emcod and hpad.hraprofatenciondet_hinicio between pat.profatencion_turno_hinicioprog and pat.profatencion_turno_hfinprog) where hpa.hraprofatencion_pacod = ? and hpad.hraprofatenciondet_hinicio >= TO_TIMESTAMP(?,'YYYY-MM-DD') order by  1", cnx, 
        new Object[] { paCod, DateUtil.toStr(fecha, "yyyy-MM-dd") });
    System.out.println("nhorarios=" + lstHoraRes.size());
    List<Map<String, Object>> lstCitas = SqlUtilNew.execSelect("SELECT c.* FROM sch_clinica.tbl_citamedica c WHERE c.citamedica_pacod = ? AND c.citamedica_fhcita >= TO_TIMESTAMP(?,'YYYY-MM-DD') AND c.citamedica_estado = ? ORDER BY c.citamedica_fhcita ASC", cnx, 
        new Object[] { paCod, DateUtil.toStr(fecha, "yyyy-MM-dd"), Integer.valueOf(1) });
    System.out.println("ncitas=" + lstCitas.size());
    Map<String, Map<String, Object>> mapMap = new HashMap<>();
    for (Map<String, Object> ohorarioMin : lstHoraRes) {
      Date fechaHora = DateUtil.toDate((String)ohorarioMin.get("fecha"), "yyyy-MM-dd HH:mm");
      if (!hayCita(fechaHora, paCod.intValue(), lstCitas, cnx)) {
        Map<String, Object> especialidad = SqlUtilNew.selectUnico("sch_clinica", "tbl_espprofatencion", cnx, 
            "espprofatencion_cod", Integer.valueOf(((Integer)ohorarioMin.get("hraprofatencion_emcod")).intValue()));
        int emCod = ((Integer)especialidad.get("espprofatencion_cod")).intValue();
        String paEm = paCod + "&" + emCod;
        Map<String, Object> map = mapMap.get(paEm);
        List<Map<String, Object>> lstF = (map != null) ? (List<Map<String, Object>>)map.get("HORARIOS") : null;
        if (map == null) {
          map = new HashMap<>();
          map.put("medId", paCod);
          map.put("medNombres", 
              String.valueOf(Mapo.mString(medico, "persona_nmb1")) + " " + (
              (Mapo.mString(medico, "persona_nmb2") != null) ? Mapo.mString(medico, "persona_nmb2") : 
              ""));
          map.put("medPaterno", Mapo.mString(medico, "persona_apep"));
          map.put("medMaterno", Mapo.mString(medico, "persona_apem"));
          map.put("tabEspecialidad", Integer.valueOf(emCod));
          map.put("especialidadDescrip", Mapo.mString(especialidad, "espprofatencion_dsc"));
          mapMap.put(paEm, map);
          lstF = new ArrayList<>();
          map.put("HORARIOS", lstF);
        } 
        Map<String, Object> mf = new HashMap<>();
        mf.put("fecha", Mapo.dateToIso8601(fechaHora));
        mf.put("consId", ohorarioMin.get("maprecintodet_cod"));
        mf.put("turnoId", ohorarioMin.get("profatencion_turno_cod"));
        lstF.add(mf);
      } 
    } 
    this.config.cerrarCnx(cnx);
    return mapMap.values();
  }
  
  @GET
  @Path("listarHorarioPorEspecialidad")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Collection<Map<String, Object>> listarHorarioPorEspecialidad(@QueryParam("tabEspecialidad") Integer emCod, @QueryParam("fecha") String fecha8601) {
    System.out.println("listarHorarioPorEspecialidad*");
    Connection cnx = this.config.cnx();
    Date fecha = Mapo.iso8601ToDate(fecha8601);
    Date hoy = new Date();
    LocalDate ldfecha = fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    LocalDate ldhoy = hoy.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    long ndias = ChronoUnit.DAYS.between(ldhoy, ldfecha);
    if (ndias < 0L) {
      this.config.cerrarCnx(cnx);
      throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "La fecha de consulta no puede ser menor a hoy");
    } 
    Map<String, Object> especialidad = SqlUtilNew.selectUnico("sch_clinica", "tbl_espprofatencion", cnx, "espprofatencion_cod", 
        emCod);
    List<Map<String, Object>> lstHoraRes = SqlUtilNew.execSelect("select to_char(hpad.hraprofatenciondet_hinicio, 'YYYY-MM-DD HH24:MI') as fecha, hpa.hraprofatencion_pacod,  mrd.maprecintodet_cod AS maprecintodet_cod, pat.profatencion_turno_cod AS profatencion_turno_cod from sch_clinica.tbl_hraprofatencion hpa inner join sch_clinica.tbl_hraprofatenciondet hpad on (hpa.hraprofatencion_cod = hpad.hraprofatenciondet_cod)  LEFT JOIN sch_clinica.tbl_maprecintodet mrd ON (hpad.hraprofatenciondet_maprecintodet_cod = mrd.maprecintodet_cod)  LEFT JOIN sch_clinica.tbl_profatencion_turno pat ON (hpa.hraprofatencion_pacod = pat.profatencion_turno_pacod  and hpa.hraprofatencion_emcod = pat.profatencion_turno_emcod and hpad.hraprofatenciondet_hinicio between pat.profatencion_turno_hinicioprog and pat.profatencion_turno_hfinprog) where hpa.hraprofatencion_emcod = ? and hpad.hraprofatenciondet_hinicio >= TO_TIMESTAMP(?,'YYYY-MM-DD') order by  1", cnx, 
        new Object[] { emCod, DateUtil.toStr(fecha, "yyyy-MM-dd") });
    System.out.println("nhorarios=" + lstHoraRes.size());
    List<Map<String, Object>> lstCitas = SqlUtilNew.execSelect("SELECT c.* FROM sch_clinica.tbl_citamedica c WHERE c.citamedica_emcod = ? AND c.citamedica_fhcita >= TO_TIMESTAMP(?,'YYYY-MM-DD') AND c.citamedica_estado = ? ORDER BY c.citamedica_fhcita ASC", cnx, 
        new Object[] { emCod, DateUtil.toStr(fecha, "yyyy-MM-dd"), Integer.valueOf(1) });
    System.out.println("ncitas=" + lstCitas.size());
    Map<String, Map<String, Object>> mapMap = new HashMap<>();
    for (Map<String, Object> ohorarioMin : lstHoraRes) {
      Date fechaHora = DateUtil.toDate((String)ohorarioMin.get("fecha"), "yyyy-MM-dd HH:mm");
      int paCod = ((Integer)ohorarioMin.get("hraprofatencion_pacod")).intValue();
      if (!hayCita(fechaHora, paCod, lstCitas, cnx)) {
        String paEm = String.valueOf(paCod) + "&" + emCod;
        Map<String, Object> medico = SqlUtilNew.selectUnico("sch_clinica", "tbl_persona", cnx, "persona_cod", Integer.valueOf(paCod));
        Map<String, Object> map = mapMap.get(paEm);
        List<Map<String, Object>> lstF = (map != null) ? (List<Map<String, Object>>)map.get("HORARIOS") : null;
        if (map == null) {
          map = new HashMap<>();
          map.put("medId", Integer.valueOf(paCod));
          map.put("medNombres", 
              String.valueOf(Mapo.mString(medico, "persona_nmb1")) + " " + (
              (Mapo.mString(medico, "persona_nmb2") != null) ? Mapo.mString(medico, "persona_nmb2") : 
              ""));
          map.put("medPaterno", Mapo.mString(medico, "persona_apep"));
          map.put("medMaterno", Mapo.mString(medico, "persona_apem"));
          map.put("tabEspecialidad", emCod);
          map.put("especialidadDescrip", Mapo.mString(especialidad, "espprofatencion_dsc"));
          mapMap.put(paEm, map);
          lstF = new ArrayList<>();
          map.put("HORARIOS", lstF);
        } 
        Map<String, Object> mf = new HashMap<>();
        mf.put("fecha", Mapo.dateToIso8601(fechaHora));
        mf.put("consId", ohorarioMin.get("maprecintodet_cod"));
        mf.put("turnoId", ohorarioMin.get("profatencion_turno_cod"));
        lstF.add(mf);
      } 
    } 
    this.config.cerrarCnx(cnx);
    return mapMap.values();
  }
  
  private boolean hayCita(Date fechaHora, int paCod, List<Map<String, Object>> lstCitas, Connection cnx) {
    boolean hay = false;
    for (Map<String, Object> map : lstCitas) {
      int medicoCod = ((Integer)map.get("citamedica_pacod")).intValue();
      Timestamp fechasql = (Timestamp)map.get("citamedica_fhcita");
      Date fecha = new Date(fechasql.getTime());
      if (medicoCod == paCod && DateUtil.toStr(fecha, "yyyy-MM-dd HH:mm")
        .equals(DateUtil.toStr(fechaHora, "yyyy-MM-dd HH:mm"))) {
        hay = true;
        break;
      } 
    } 
    return hay;
  }
  
  @GET
  @Path("listar-citas-programadas")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public List<Map<String, Object>> listarCitasProgramadas(@QueryParam("perId") int perCod) {
    System.out.println("listarCitasProgramadas");
    List<Map<String, Object>> lstR = new ArrayList<>();
    Connection cnx = this.config.cnx();
    Date hoy = new Date();
    LocalDate ldhoy = hoy.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    List<Map<String, Object>> lstCitas = SqlUtilNew.execSelect("SELECT c.* FROM sch_clinica.tbl_citamedica c WHERE c.citamedica_persona_cod = ? AND c.citamedica_fhcita >= TO_TIMESTAMP(?,'YYYY-MM-DD') AND c.citamedica_estado = ? ORDER BY c.citamedica_fhcita ASC", cnx, 
        new Object[] { Integer.valueOf(perCod), DateUtil.toStr(hoy, "yyyy-MM-dd"), Integer.valueOf(1) });
    System.out.println("ncitas=" + lstCitas.size());
    Map<String, Object> persona = SqlUtilNew.selectUnico("sch_clinica", "tbl_persona", cnx, "persona_cod", Integer.valueOf(perCod));
    Map<String, Object> tipoIdentidad = SqlUtilNew.selectUnico("sch_clinica", "tbl_tpidensunat", cnx, "tpidensunat_cod", 
        persona.get("persona_tpidentidad"));
    Date fechaNac = (Date)persona.get("persona_fecnac");
    LocalDate ldfechanac = (new Date(fechaNac.getTime())).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    int edad = Period.between(ldfechanac, ldhoy).getYears();
    Map<String, Object> medico = null;
    Map<String, Object> especialidad = null;
    Map<String, Object> tipoPaciente = null;
    int paCod = 0;
    int emCod = 0;
    SqlUtilNew sq = new SqlUtilNew();
    for (Map<String, Object> cita : lstCitas) {
      paCod = ((Integer)cita.get("citamedica_pacod")).intValue();
      medico = sq.byId("sch_clinica", "tbl_persona", cnx, "persona_cod", paCod);
      emCod = ((Integer)cita.get("citamedica_emcod")).intValue();
      especialidad = sq.byId("sch_clinica", "tbl_espprofatencion", cnx, "espprofatencion_cod", emCod);
      tipoPaciente = sq.byId("sch_clinica", "tbl_tppaciente", cnx, "tppaciente_cod", (
          (Integer)cita.get("citamedica_tpaciente_cod")).intValue());
      Map<String, Object> mapOut = new HashMap<>();
      mapOut.put("solId", cita.get("citamedica_cod"));
      mapOut.put("medId", medico.get("persona_cod"));
      mapOut.put("nombreCompletoMedico", 
          String.valueOf(Mapo.mString(medico, "persona_apep")) + " " + Mapo.mString(medico, "persona_apem") + 
          "," + " " + Mapo.mString(medico, "persona_nmb1") + 
          " " + (
          (Mapo.mString(medico, "persona_nmb2") != null) ? Mapo.mString(medico, "persona_nmb2") : 
          ""));
      mapOut.put("perId", Integer.valueOf(perCod));
      mapOut.put("perNombres", 
          String.valueOf(Mapo.mString(persona, "persona_apep")) + " " + Mapo.mString(persona, "persona_apem") + 
          "," + " " + Mapo.mString(persona, "persona_nmb1") + 
          " " + (
          (Mapo.mString(persona, "persona_nmb2") != null) ? Mapo.mString(persona, "persona_nmb2") : 
          ""));
      mapOut.put("solFechaProg", 
          Mapo.dateToIso8601(new Date(((Timestamp)cita.get("citamedica_fhcita")).getTime())));
      mapOut.put("solTipoDescrip", Mapo.mString(tipoPaciente, "tppaciente_dsc"));
      mapOut.put("perEdad", Integer.valueOf(edad));
      mapOut.put("perDni", persona.get("persona_nrodoc"));
      mapOut.put("perTpdoc", persona.get("persona_tpidentidad"));
      mapOut.put("perTipoDocDes", tipoIdentidad.get("tpidensunat_dsc"));
      mapOut.put("perSexo", Boolean.valueOf((persona.get("persona_sexo") != null)));
      mapOut.put("perSexoDes", persona.get("persona_sexo"));
      mapOut.put("perCorreo", persona.get("persona_mail"));
      mapOut.put("especialidadMedico", Mapo.mstring(especialidad, "espprofatencion_dsc"));
      lstR.add(mapOut);
    } 
    this.config.cerrarCnx(cnx);
    return lstR;
  }
  
  @GET
  @Path("listar-citas-realizadas")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public List<Map<String, Object>> listarCitasRealizadasPorAnio(@QueryParam("perId") int perCod, @QueryParam("annio") int anio) {
    System.out.println("listarCitasRealizadasPorAnio");
    List<Map<String, Object>> lstR = new ArrayList<>();
    Connection cnx = this.config.cnx();
    Date hoy = new Date();
    LocalDate ldhoy = hoy.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    Map<String, Object> persona = SqlUtilNew.selectUnico("sch_clinica", "tbl_persona", cnx, "persona_cod", Integer.valueOf(perCod));
    Map<String, Object> tipoIdentidad = SqlUtilNew.selectUnico("sch_clinica", "tbl_tpidensunat", cnx, "tpidensunat_cod", 
        persona.get("persona_tpidentidad"));
    Date fechaNac = (Date)persona.get("persona_fecnac");
    LocalDate ldfechanac = (new Date(fechaNac.getTime())).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    int edad = Period.between(ldfechanac, ldhoy).getYears();
    List<Map<String, Object>> lstCitas = SqlUtilNew.execSelect("SELECT c.* FROM sch_clinica.tbl_citamedica c WHERE c.citamedica_persona_cod = ? AND EXTRACT (YEAR FROM c.citamedica_fhcita) = ? AND c.citamedica_estado = ? ORDER BY c.citamedica_fhcita ASC", cnx, 
        new Object[] { Integer.valueOf(perCod), Integer.valueOf(anio), Integer.valueOf(1) });
    System.out.println("ncitas=" + lstCitas.size());
    Map<String, Object> medico = null;
    Map<String, Object> especialidad = null;
    Map<String, Object> tipoPaciente = null;
    int paCod = 0;
    int emCod = 0;
    SqlUtilNew sq = new SqlUtilNew();
    for (Map<String, Object> cita : lstCitas) {
      paCod = ((Integer)cita.get("citamedica_pacod")).intValue();
      medico = sq.byId("sch_clinica", "tbl_persona", cnx, "persona_cod", paCod);
      emCod = ((Integer)cita.get("citamedica_emcod")).intValue();
      especialidad = sq.byId("sch_clinica", "tbl_espprofatencion", cnx, "espprofatencion_cod", emCod);
      tipoPaciente = sq.byId("sch_clinica", "tbl_tppaciente", cnx, "tppaciente_cod", (
          (Integer)cita.get("citamedica_tpaciente_cod")).intValue());
      Map<String, Object> mapOut = new HashMap<>();
      mapOut.put("solId", cita.get("citamedica_cod"));
      mapOut.put("medId", medico.get("persona_cod"));
      mapOut.put("nombreCompletoMedico", 
          String.valueOf(Mapo.mString(medico, "persona_apep")) + " " + Mapo.mString(medico, "persona_apem") + 
          "," + " " + Mapo.mString(medico, "persona_nmb1") + 
          " " + (
          (Mapo.mString(medico, "persona_nmb2") != null) ? Mapo.mString(medico, "persona_nmb2") : 
          ""));
      mapOut.put("perId", Integer.valueOf(perCod));
      mapOut.put("perNombres", 
          String.valueOf(Mapo.mString(persona, "persona_apep")) + " " + Mapo.mString(persona, "persona_apem") + 
          "," + " " + Mapo.mString(persona, "persona_nmb1") + 
          " " + (
          (Mapo.mString(persona, "persona_nmb2") != null) ? Mapo.mString(persona, "persona_nmb2") : 
          ""));
      mapOut.put("solFechaProg", 
          Mapo.dateToIso8601(new Date(((Timestamp)cita.get("citamedica_fhcita")).getTime())));
      mapOut.put("solTipoDescrip", Mapo.mString(tipoPaciente, "tppaciente_dsc"));
      mapOut.put("perEdad", Integer.valueOf(edad));
      mapOut.put("perDni", persona.get("persona_nrodoc"));
      mapOut.put("perTpdoc", persona.get("persona_tpidentidad"));
      mapOut.put("perTipoDocDes", tipoIdentidad.get("tpidensunat_dsc"));
      mapOut.put("perSexo", Boolean.valueOf((persona.get("persona_sexo") != null)));
      mapOut.put("perSexoDes", persona.get("persona_sexo"));
      mapOut.put("perCorreo", persona.get("persona_mail"));
      mapOut.put("especialidadMedico", Mapo.mstring(especialidad, "espprofatencion_dsc"));
      mapOut.put("tieneCertificadoMedico", Boolean.valueOf(false));
      mapOut.put("tieneDescansoMedico", Boolean.valueOf(false));
      mapOut.put("tieneInformeMedico", Boolean.valueOf(false));
      mapOut.put("tieneLaboratorio", Boolean.valueOf(false));
      mapOut.put("tieneRecetaMedica", Boolean.valueOf(false));
      mapOut.put("tieneServicioImagenes", Boolean.valueOf(false));
      lstR.add(mapOut);
    } 
    this.config.cerrarCnx(cnx);
    return lstR;
  }
  
  @GET
  @Path("listar-seguros")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public List<Map<String, Object>> listarAseguradoras() {
    System.out.println("listarAseguradoras");
    Connection cnx = this.config.cnx();
    List<Map<String, Object>> lst = new ArrayList<>();
    List<Map<String, Object>> lstEmpresas = SqlUtilNew.execSelect("SELECT e.* FROM sch_clinica.tbl_aseguradora a INNER JOIN sch_clinica.tbl_empresa e ON e.empresa_cod=a.aseguradora_cod WHERE a.aseguradora_codiafas IS NOT NULL AND TRIM(a.aseguradora_codiafas) != '' AND a.aseguradora_wdsiteds = 1", cnx, new Object[0]);
    for (Map<String, Object> empresa : lstEmpresas) {
      Map<String, Object> out = new HashMap<>();
      out.put("descripcionSeguro", empresa.get("empresa_rznsocial"));
      out.put("codigoSeguro", empresa.get("empresa_cod"));
      lst.add(out);
    } 
    this.config.cerrarCnx(cnx);
    return lst;
  }
  
  @POST
  @Path("anular-cita-programada")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public int anularCita(Map<String, Object> mapIn) {
    System.out.println("anularCita");
    Connection cnx = this.config.txIni();
    int r = 0;
    try {
      r = exeAnularCita(mapIn, cnx);
      this.config.txFin(cnx);
    } catch (WebApplicationException we) {
      throw we;
    } catch (Exception e) {
      e.printStackTrace();
      throw UtilResponse.rsException(Response.Status.INTERNAL_SERVER_ERROR, String.valueOf(e.getClass().getName()) + "." + 
          e.getMessage() + "." + DateUtil.toStr(new Date(), "yyyy-MM-dd HH:mm:ss"));
    } finally {
      this.config.cerrarCnx(cnx);
    } 
    return r;
  }
  
  public int exeAnularCita(Map<String, Object> mapIn, Connection cnx) {
    Date hoy = new Date();
    Timestamp hoyts = new Timestamp(hoy.getTime());
    int citaCod = Mapo.mint(mapIn, "solId");
    Map<String, Object> citamedica = SqlUtilNew.selectUnico("sch_clinica", "tbl_citamedica", cnx, "citamedica_cod", Integer.valueOf(citaCod));
    int emCod = ((Integer)citamedica.get("citamedica_emcod")).intValue();
    int paCod = ((Integer)citamedica.get("citamedica_pacod")).intValue();
    int aseguradoraCod = ((Integer)citamedica.get("citamedica_aseguradora_cod")).intValue();
    System.out.println("cita=" + citamedica);
    System.out.println("personacod=" + citamedica.get("citamedica_persona_cod"));
    int perCod = ((Integer)citamedica.get("citamedica_persona_cod")).intValue();
    Map<String, Object> persona = SqlUtilNew.selectUnico("sch_clinica", "tbl_persona", cnx, "persona_cod", Integer.valueOf(perCod));
    Map<String, Object> especialidad = SqlUtilNew.selectUnico("sch_clinica", "tbl_espprofatencion", cnx, "espprofatencion_cod", 
        Integer.valueOf(emCod));
    Map<String, Object> medico = SqlUtilNew.selectUnico("sch_clinica", "tbl_persona", cnx, "persona_cod", Integer.valueOf(paCod));
    Map<String, Object> aseguradora = SqlUtilNew.selectUnico("sch_clinica", "tbl_empresa", cnx, "empresa_cod", Integer.valueOf(aseguradoraCod));
    Map<String, Object> paciente = SqlUtilNew.selectUnico("sch_clinica", "tbl_paciente", cnx, "paciente_cod", Integer.valueOf(perCod));
    Map<String, Object> oaamb = SqlUtilNew.selectUnico("sch_clinica", "tbl_ordatencionamb", cnx, "ordatencionamb_citamedica_cod", 
        Integer.valueOf(citaCod));
    int oacod = ((Integer)oaamb.get("ordatencionamb_ordatenciondet_cod")).intValue();
    int oaitem = ((Integer)oaamb.get("ordatencionamb_ordatenciondet_item")).intValue();
    Map<String, Object> oa = SqlUtilNew.selectUnico("sch_clinica", "tbl_ordatencion", cnx, "ordatencion_cod", Integer.valueOf(oacod));
    Map<String, Object> oaaseg = SqlUtilNew.selectUnico("sch_clinica", "tbl_ordatencionaseg", cnx, "ordatencionaseg_cod", 
        Integer.valueOf(oacod));
    Map<String, Object> oadet = SqlUtilNew.selectUnico("sch_clinica", "tbl_ordatenciondet", cnx, 
        "ordatenciondet_ordatencion_cod", Integer.valueOf(oacod), "ordatenciondet_item", Integer.valueOf(oaitem));
    String preventacod = (String)oadet.get("ordatenciondet_predocvnt_cod");
    Map<String, Object> preventa = SqlUtilNew.selectUnico("sch_clinica", "tbl_predocvnt", cnx, "predocvnt_cod", preventacod);
    Map<String, Object> sunatventa = SqlUtilNew.execSelectUnico("SELECT * FROM sch_clinica.tbl_docvntsunat WHERE docvntsunat_predocvnt_cod = ? \tORDER BY docvntsunat_femision DESC", cnx, 
        new Object[] { preventacod });
    String sunatventacod = (String)sunatventa.get("docvntsunat_cod");
    DatosPasoDatosVPSDto datos = new DatosPasoDatosVPSDto();
    int nRecetasDependientes = 0;
    if (oaaseg != null && ((Integer)oaaseg.get("ordatencionaseg_estado")).intValue() != 0)
      throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "La orden de atencion con els siguiente codigo ya tiene factura generada: " + oacod); 
    if (preventa != null && ((Integer)preventa.get("predocvnt_estado")).intValue() == 1) {
      sunatventa.put("docvntsunat_anulado", Integer.valueOf(1));
      sunatventa.put("docvntsunat_predocvnt_cod", null);
      sunatventa.put("docvntsunat_fcreacion", hoyts);
      sunatventa.put("docvntsunat_ipcreacion", this.requestData.getRemoteAddress());
      sunatventa.put("docvntsunat_usrcreacion", this.requestData.getUsuario());
      SqlUtilNew.update("sch_clinica", "tbl_docvntsunat", sunatventa, "docvntsunat_cod", cnx);
      int tpRegistroVenta = 20;
      List<Map<String, Object>> lst = SqlUtilNew.execSelect("SELECT * FROM sch_clinica.tbl_cont_asiento WHERE cont_asiento_seriedocref_inicio=? AND cont_asiento_seriedocref_fin = ? AND cont_asiento_nrodocref_inicio=? AND cont_asiento_nrodocref_fin=? AND cont_asiento_tpdocref=? AND cont_asiento_tpregistro=?", cnx, 
          new Object[] { sunatventa.get("docvntsunat_serie"), sunatventa.get("docvntsunat_serie"), 
            sunatventa.get("docvntsunat_nro"), sunatventa.get("docvntsunat_nro"), 
            sunatventa.get("docvntsunat_tpdoc"), Integer.valueOf(tpRegistroVenta) });
      if (lst != null && !lst.isEmpty()) {
        Map<String, Object> contAsiento = lst.get(0);
        contAsiento.put("cont_asiento_estado", Integer.valueOf(1));
        contAsiento.put("cont_asiento_fcreacion", hoyts);
        contAsiento.put("cont_asiento_ipcreacion", this.requestData.getRemoteAddress());
        contAsiento.put("cont_asiento_usrcreacion", this.requestData.getUsuario());
        SqlUtilNew.update("sch_clinica", "tbl_cont_asiento", contAsiento, "cont_asiento_cod", cnx);
      } 
    } 
    citamedica.put("citamedica_estado", Integer.valueOf(0));
    citamedica.put("citamedica_pagado", Integer.valueOf(0));
    citamedica.put("citamedica_paturno_cod", null);
    citamedica.put("citamedica_fcreacion", hoyts);
    citamedica.put("citamedica_ipcreacion", this.requestData.getRemoteAddress());
    citamedica.put("citamedica_usrcreacion", this.requestData.getUsuario());
    int id = SqlUtilNew.update("sch_clinica", "tbl_citamedica", citamedica, "citamedica_cod", cnx);
    DatosCitaMedicaDtoAnt datosCitaMedica = null;
    DatosCitaMedicaDto datosCitaMedicaV2 = null;
    int prmEnvioVpsV2 = Integer.parseInt(consultarParam(cnx, "ENVIO_DATA_VPS_V2"));
    if (prmEnvioVpsV2 == 1) {
      datosCitaMedicaV2 = new DatosCitaMedicaDto();
      datosCitaMedicaV2.setCitaMedicaOrigen(Integer.valueOf(citaCod));
      datosCitaMedicaV2.setEspecialidadCodigo(Integer.valueOf(emCod));
      datosCitaMedicaV2.setEstado(Integer.valueOf(((Integer)citamedica.get("citamedica_estado")).intValue()));
      datosCitaMedicaV2.setMedicoCodigo(Integer.valueOf(paCod));
      datosCitaMedicaV2.setTipoGuardado(1);
      datosCitaMedicaV2.setCreacionFecha(DateUtil.toStr(hoy, "yyyy-MM-dd HH:mm"));
      datosCitaMedicaV2.setCreacionIp(this.requestData.getRemoteAddress());
      datosCitaMedicaV2.setCreacionUsuario(this.requestData.getUsuario());
      datosCitaMedicaV2.setUrlAtender("");
    } 
    Map<String, Object> paPrehonorario = SqlUtilNew.selectUnico("sch_clinica", "tbl_profatencion_prehonorario", cnx, 
        "profatencion_prehonorario_oacod", Integer.valueOf(oacod), "profatencion_prehonorario_oaitem", Integer.valueOf(oaitem));
    if (paPrehonorario != null) {
      paPrehonorario.put("profatencion_prehonorario_estado", Integer.valueOf(4));
      paPrehonorario.put("profatencion_prehonorario_fanulacion", hoyts);
      paPrehonorario.put("profatencion_prehonorario_fcreacion", hoyts);
      paPrehonorario.put("profatencion_prehonorario_ipcreacion", this.requestData.getRemoteAddress());
      paPrehonorario.put("profatencion_prehonorario_usrcreacion", this.requestData.getUsuario());
      SqlUtilNew.update("sch_clinica", "tbl_profatencion_prehonorario", paPrehonorario, "profatencion_prehonorario_cod", cnx);
    } 
    oa.put("ordatencion_estado", Integer.valueOf(1));
    oa.put("ordatencion_cierre_obs", "Cerrado Administrativo");
    oa.put("ordatencion_fcreacion", hoyts);
    oa.put("ordatencion_ipcreacion", this.requestData.getRemoteAddress());
    oa.put("ordatencion_usrcreacion", this.requestData.getUsuario());
    SqlUtilNew.update("sch_clinica", "tbl_ordatencion", oa, "ordatencion_cod", cnx);
    oaaseg.put("ordatencionaseg_estado", Integer.valueOf(4));
    oaaseg.put("ordatencionaseg_obs_estado", "Cerrado Administrativo");
    oaaseg.put("ordatencionaseg_usrcierre", this.requestData.getUsuario());
    oaaseg.put("ordatencionaseg_fcreacion", hoyts);
    oaaseg.put("ordatencionaseg_ipcreacion", this.requestData.getRemoteAddress());
    oaaseg.put("ordatencionaseg_usrcreacion", this.requestData.getUsuario());
    Map<String, Object> oaHis = new HashMap<>();
    oaHis.put("ordatencion_historial_estado", Integer.valueOf(11));
    oaHis.put("ordatencion_historial_oacod", Integer.valueOf(oacod));
    oaHis.put("ordatencion_historial_tppaciente", oa.get("ordatencion_tpaciente_cod"));
    oaHis.put("ordatencion_historial_fcambio", oa.get("ordatencion_fcreacion"));
    oaHis.put("ordatencion_historial_fcreacion", hoyts);
    oaHis.put("ordatencion_historial_ipcreacion", this.requestData.getRemoteAddress());
    oaHis.put("ordatencion_historial_usrcreacion", this.requestData.getUsuario());
    oaHis.put("ordatencion_historial_fmodificacion", hoyts);
    oaHis.put("ordatencion_historial_ipmodificacion", this.requestData.getRemoteAddress());
    oaHis.put("ordatencion_historial_usrmodificacion", this.requestData.getUsuario());
    SqlUtilNew.insert("sch_clinica", "tbl_ordatencion_historial", oaHis, cnx);
    if (preventa != null) {
      preventa.put("predocvnt_estado", Integer.valueOf(3));
      preventa.put("predocvnt_fcreacion", hoyts);
      preventa.put("predocvnt_ipcreacion", this.requestData.getRemoteAddress());
      preventa.put("predocvnt_usrcreacion", this.requestData.getUsuario());
      SqlUtilNew.update("sch_clinica", "tbl_predocvnt", preventa, "predocvnt_cod", cnx);
    } 
    datos.setDatosCitaMedica(datosCitaMedica);
    datos.setDatosCitaMedicaV2(datosCitaMedicaV2);
    if (prmEnvioVpsV2 == 1 && 
      datos.getDatosCitaMedicaV2() != null) {
      ServiceIappV2Service wsVps = new ServiceIappV2Service();
      ServiceIappV2 servicio = wsVps.getServiceIappV2Port();
      servicio.administrarIUCitaMedica(datos.getDatosCitaMedicaV2().getTipoGuardado(), 
          datos.getDatosCitaMedicaV2());
    } 
    return id;
  }
  
  @GET
  @Path("listar-familiares")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public List<Map<String, Object>> listarFamiliares() {
    System.out.println("listarFamiliares");
    System.out.println(this.requestData.getTokenData());
    Map<String, Object> map = this.requestData.getTokenData();
    String cuenta = map.get("cuenta").toString();
    Connection cnx = this.config.cnx();
    map = SqlUtilNew.selectUnico("sch_clinica", "tbl_usuario_app", cnx, "usuario_cuenta", cuenta);
    int personaCod = ((Integer)map.get("usuario_persona_cod")).intValue();
    List<Map<String, Object>> lst = listarFamiliaresPorPersonaCod(personaCod);
    Map<String, Object> mapPersona = SqlUtilNew.selectUnico("sch_clinica", "tbl_persona", cnx, "persona_cod", Integer.valueOf(personaCod));
    Map<String, Object> out = new HashMap<>();
    out.put("perId", mapPersona.get("persona_cod"));
    out.put("perNombre", (new StringBuilder()).append(mapPersona.get("persona_nmb1")).append(" ")
        .append((mapPersona.get("persona_nmb2") != null) ? mapPersona.get("persona_nmb2") : "").toString());
    out.put("perNombreCompleto", (
        new StringBuilder()).append(mapPersona.get("persona_apep")).append(" ").append(mapPersona.get("persona_apem")).append(",")
        .append(" ").append(mapPersona.get("persona_nmb1")).append(" ")
        .append((mapPersona.get("persona_nmb2") != null) ? mapPersona.get("persona_nmb2") : "").toString());
    out.put("perApPaterno", mapPersona.get("persona_apep"));
    out.put("perApMaterno", mapPersona.get("persona_apem"));
    out.put("perCorreo", mapPersona.get("persona_mail"));
    out.put("perCelular", mapPersona.get("persona_cel"));
    out.put("perFechaNac", mapPersona.get("persona_fecnac"));
    out.put("perSexo", mapPersona.get("persona_sexo"));
    out.put("esPrincipal", Boolean.valueOf(true));
    out.put("perDocTipo", mapPersona.get("persona_tpidentidad"));
    out.put("perDocNro", mapPersona.get("persona_nrodoc"));
    out.put("tabParent", null);
    lst.add(out);
    this.config.cerrarCnx(cnx);
    return lst;
  }
  
  @POST
  @Path("guardar-familiar-nuevo")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Map<String, Object> guardarFamiliarNuevo(Map<String, Object> mapIn) {
    System.out.println("guardarFamiliarNuevo");
    Connection cnx = this.config.cnx();
    Map<String, Object> map = this.requestData.getTokenData();
    String cuenta = map.get("cuenta").toString();
    map = SqlUtilNew.selectUnico("sch_clinica", "tbl_usuario_app", cnx, "usuario_cuenta", cuenta);
    int titularCod = ((Integer)map.get("usuario_persona_cod")).intValue();
    Integer famCod = Mapo.mInteger(mapIn, "perId");
    if (famCod != null && titularCod == famCod.intValue()) {
      System.out.println("actualizando titular " + famCod);
      Date hoy = new Date();
      Date fechaNac = Mapo.mdate(mapIn, "perFechaNac");
      Timestamp hoyts = new Timestamp(hoy.getTime());
      String apPaterno = Mapo.mstring(mapIn, "perApPaterno");
      apPaterno = apPaterno.trim().toUpperCase();
      String apMaterno = Mapo.mstring(mapIn, "perApMaterno");
      apMaterno = apMaterno.trim().toUpperCase();
      String nombre1 = Mapo.mstring(mapIn, "perNombre1");
      nombre1 = nombre1.trim().toUpperCase();
      String nombre2 = Mapo.mstring(mapIn, "perNombre2");
      nombre2 = (nombre2 != null) ? nombre2.trim().toUpperCase() : nombre2;
      Map<String, Object> mapPersona = SqlUtilNew.selectUnico("sch_clinica", "tbl_persona", cnx, "persona_cod", famCod);
      mapPersona.put("persona_tpidentidad", Integer.valueOf(Mapo.mint(mapIn, "perDocTipo")));
      mapPersona.put("persona_nrodoc", Mapo.mstring(mapIn, "perDocNro"));
      mapPersona.put("persona_nmb1", nombre1);
      mapPersona.put("persona_nmb2", nombre2);
      mapPersona.put("persona_apep", apPaterno);
      mapPersona.put("persona_apem", apMaterno);
      mapPersona.put("persona_fecnac", new java.sql.Date(fechaNac.getTime()));
      mapPersona.put("persona_sexo", Mapo.mString(mapIn, "tabSexo"));
      mapPersona.put("persona_mail", Mapo.mstring(mapIn, "perCorreo"));
      mapPersona.put("persona_cel", Mapo.mstring(mapIn, "perCelular"));
      mapPersona.put("persona_usrregistro", this.requestData.getUsuario());
      mapPersona.put("persona_ipregistro", this.requestData.getRemoteAddress());
      mapPersona.put("persona_fregistro", hoyts);
      SqlUtilNew.update("sch_clinica", "tbl_persona", mapPersona, "persona_cod", cnx);
    } else {
      Map<String, Object> personafamilia = null;
      if (famCod != null)
        personafamilia = SqlUtilNew.selectUnico("sch_clinica", "tbl_persona_familia", cnx, "persona_familia_percod", 
            Integer.valueOf(titularCod), "persona_familia_facod", famCod); 
      famCod = Integer.valueOf((personafamilia == null) ? registrarFamiliarNuevo(mapIn) : actualizarFamiliar(mapIn));
      map.clear();
      map.put("perId", famCod);
    } 
    this.config.cerrarCnx(cnx);
    return map;
  }
  
  @POST
  @Path("registrarFamiliarNuevo")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public int registrarFamiliarNuevo(Map<String, Object> mapIn) {
    System.out.println("registrarFamiliarNuevo");
    Map<String, Object> map = this.requestData.getTokenData();
    String cuenta = map.get("cuenta").toString();
    Connection cnx = this.config.txIni();
    map = SqlUtilNew.selectUnico("sch_clinica", "tbl_usuario_app", cnx, "usuario_cuenta", cuenta);
    int titularCod = ((Integer)map.get("usuario_persona_cod")).intValue();
    Date hoy = new Date();
    Timestamp hoyts = new Timestamp(hoy.getTime());
    String apPaterno = Mapo.mstring(mapIn, "perApPaterno");
    apPaterno = apPaterno.trim().toUpperCase();
    String apMaterno = Mapo.mstring(mapIn, "perApMaterno");
    apMaterno = apMaterno.trim().toUpperCase();
    Integer personaCod = (Integer)SqlUtilNew.selectValor("SELECT persona_cod FROM sch_clinica.tbl_persona p \tINNER JOIN sch_clinica.tbl_paciente pac ON pac.paciente_cod=persona_cod\tWHERE UPPER(persona_apep)=? AND UPPER(persona_apem)=? \tAND persona_tpidentidad = ? AND persona_nrodoc=? ORDER BY persona_cod ASC LIMIT 1", cnx, 
        new Object[] { apPaterno, apMaterno, Integer.valueOf(Mapo.mint(mapIn, "perDocTipo")), Mapo.mstring(mapIn, "perDocNro") });
    Map<String, Object> mapPersona = null;
    int famCod = 0;
    if (personaCod != null) {
      mapPersona = SqlUtilNew.selectUnico("sch_clinica", "tbl_persona", cnx, "persona_cod", personaCod);
      famCod = personaCod.intValue();
      int n = SqlUtilNew.selectCount("sch_clinica", "tbl_persona_familia", cnx, "persona_familia_percod", Integer.valueOf(titularCod), 
          "persona_familia_facod", Integer.valueOf(famCod));
      if (n > 0) {
        this.config.cerrarCnx(cnx);
        throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "El titular ya tiene como familiar a la persona con id de persona: " + famCod);
      } 
    } else {
      String nombre1 = Mapo.mstring(mapIn, "perNombre1");
      nombre1 = nombre1.trim().toUpperCase();
      String nombre2 = Mapo.mstring(mapIn, "perNombre2");
      nombre2 = (nombre2 != null) ? nombre2.trim().toUpperCase() : nombre2;
      Date fechaNac = Mapo.mdate(mapIn, "perFechaNac");
      mapPersona = new HashMap<>();
      mapPersona.put("persona_tpidentidad", Integer.valueOf(Mapo.mint(mapIn, "perDocTipo")));
      mapPersona.put("persona_nrodoc", Mapo.mstring(mapIn, "perDocNro"));
      mapPersona.put("persona_nmb1", nombre1);
      mapPersona.put("persona_nmb2", nombre2);
      mapPersona.put("persona_apep", apPaterno);
      mapPersona.put("persona_apem", apMaterno);
      mapPersona.put("persona_fecnac", new java.sql.Date(fechaNac.getTime()));
      mapPersona.put("persona_sexo", Mapo.mString(mapIn, "tabSexo"));
      mapPersona.put("persona_mail", Mapo.mstring(mapIn, "perCorreo"));
      mapPersona.put("persona_cel", Mapo.mstring(mapIn, "perCelular"));
      mapPersona.put("persona_usrcreacion", this.requestData.getUsuario());
      mapPersona.put("persona_usrregistro", this.requestData.getUsuario());
      mapPersona.put("persona_ipcreacion", this.requestData.getRemoteAddress());
      mapPersona.put("persona_ipregistro", this.requestData.getRemoteAddress());
      mapPersona.put("persona_fcreacion", hoyts);
      mapPersona.put("persona_fregistro", hoyts);
      famCod = ((Integer)SqlUtilNew.insert("sch_clinica", "tbl_persona", mapPersona, cnx)).intValue();
    } 
    Map<String, Object> personafamilia = new HashMap<>();
    personafamilia.put("persona_familia_facod", Integer.valueOf(famCod));
    personafamilia.put("persona_familia_parentesco_cod", Integer.valueOf(Mapo.mint(mapIn, "tabParent")));
    personafamilia.put("persona_familia_percod", Integer.valueOf(titularCod));
    personafamilia.put("persona_familia_fcreacion", hoyts);
    personafamilia.put("persona_familia_ipcreacion", this.requestData.getRemoteAddress());
    personafamilia.put("persona_familia_usrcreacion", this.requestData.getUsuario());
    SqlUtilNew.insert("sch_clinica", "tbl_persona_familia", personafamilia, cnx);
    this.config.txFin(cnx);
    this.config.cerrarCnx(cnx);
    return famCod;
  }
  
  @POST
  @Path("actualizarFamiliar")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public int actualizarFamiliar(Map<String, Object> mapIn) {
    System.out.println("actualizarFamiliar");
    System.out.println(this.requestData.getTokenData());
    Map<String, Object> map = this.requestData.getTokenData();
    String cuenta = map.get("cuenta").toString();
    Connection cnx = this.config.txIni();
    map = SqlUtilNew.selectUnico("sch_clinica", "tbl_usuario_app", cnx, "usuario_cuenta", cuenta);
    int titularCod = ((Integer)map.get("usuario_persona_cod")).intValue();
    int famCod = Mapo.mint(mapIn, "perId");
    Date hoy = new Date();
    Date fechaNac = Mapo.mdate(mapIn, "perFechaNac");
    Timestamp hoyts = new Timestamp(hoy.getTime());
    String apPaterno = Mapo.mstring(mapIn, "perApPaterno");
    apPaterno = apPaterno.trim().toUpperCase();
    String apMaterno = Mapo.mstring(mapIn, "perApMaterno");
    apMaterno = apMaterno.trim().toUpperCase();
    String nombre1 = Mapo.mstring(mapIn, "perNombre1");
    nombre1 = nombre1.trim().toUpperCase();
    String nombre2 = Mapo.mstring(mapIn, "perNombre2");
    nombre2 = (nombre2 != null) ? nombre2.trim().toUpperCase() : nombre2;
    Map<String, Object> mapPersona = SqlUtilNew.selectUnico("sch_clinica", "tbl_persona", cnx, "persona_cod", Integer.valueOf(famCod));
    mapPersona.put("persona_tpidentidad", Integer.valueOf(Mapo.mint(mapIn, "perDocTipo")));
    mapPersona.put("persona_nrodoc", Mapo.mstring(mapIn, "perDocNro"));
    mapPersona.put("persona_nmb1", nombre1);
    mapPersona.put("persona_nmb2", nombre2);
    mapPersona.put("persona_apep", apPaterno);
    mapPersona.put("persona_apem", apMaterno);
    mapPersona.put("persona_fecnac", new java.sql.Date(fechaNac.getTime()));
    mapPersona.put("persona_sexo", Mapo.mString(mapIn, "tabSexo"));
    mapPersona.put("persona_mail", Mapo.mstring(mapIn, "perCorreo"));
    mapPersona.put("persona_cel", Mapo.mstring(mapIn, "perCelular"));
    mapPersona.put("persona_usrcreacion", this.requestData.getUsuario());
    mapPersona.put("persona_usrregistro", this.requestData.getUsuario());
    mapPersona.put("persona_ipcreacion", this.requestData.getRemoteAddress());
    mapPersona.put("persona_ipregistro", this.requestData.getRemoteAddress());
    mapPersona.put("persona_fcreacion", hoyts);
    mapPersona.put("persona_fregistro", hoyts);
    SqlUtilNew.update("sch_clinica", "tbl_persona", mapPersona, "persona_cod", cnx);
    Map<String, Object> personafamilia = SqlUtilNew.selectUnico("sch_clinica", "tbl_persona_familia", cnx, 
        "persona_familia_percod", Integer.valueOf(titularCod), "persona_familia_facod", Integer.valueOf(famCod));
    personafamilia.put("persona_familia_parentesco_cod", Integer.valueOf(Mapo.mint(mapIn, "tabParent")));
    SqlUtilNew.update("sch_clinica", "tbl_persona_familia", personafamilia, "persona_familia_cod", cnx);
    this.config.txFin(cnx);
    this.config.cerrarCnx(cnx);
    return famCod;
  }
  
  @POST
  @Path("borrar-familiar")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public int borrarFamiliar(Map<String, Object> mapIn) {
    System.out.println("borrarFamiliar");
    System.out.println(this.requestData.getTokenData());
    Map<String, Object> map = this.requestData.getTokenData();
    String cuenta = map.get("cuenta").toString();
    Connection cnx = this.config.cnx();
    map = SqlUtilNew.selectUnico("sch_clinica", "tbl_usuario_app", cnx, "usuario_cuenta", cuenta);
    int titularCod = ((Integer)map.get("usuario_persona_cod")).intValue();
    int famCod = Mapo.mint(mapIn, "perId");
    int n = SqlUtilNew.delete("sch_clinica", "tbl_persona_familia", "persona_familia_percod", Integer.valueOf(titularCod), "persona_familia_facod", 
        Integer.valueOf(famCod), cnx);
    this.config.cerrarCnx(cnx);
    return n;
  }
  
  @GET
  @Path("listarFamiliaresPorPersonaCod")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public List<Map<String, Object>> listarFamiliaresPorPersonaCod(@QueryParam("personaCod") int personaCod) {
    List<Map<String, Object>> lstFam = new ArrayList<>();
    Connection cnx = this.config.cnx();
    List<Map<String, Object>> lstPersonas = SqlUtilNew.execSelect("SELECT p.*, f.persona_familia_parentesco_cod FROM sch_clinica.tbl_persona_familia AS f INNER JOIN sch_clinica.tbl_persona p ON p.persona_cod=persona_familia_facod WHERE f.persona_familia_percod=?", cnx, 
        new Object[] { Integer.valueOf(personaCod) });
    for (Map<String, Object> per : lstPersonas) {
      Map<String, Object> out = new HashMap<>();
      out.put("perId", per.get("persona_cod"));
      out.put("perNombre", (new StringBuilder()).append(per.get("persona_nmb1")).append(" ")
          .append((per.get("persona_nmb2") != null) ? per.get("persona_nmb2") : "").toString());
      out.put("perNombreCompleto", (
          new StringBuilder()).append(per.get("persona_apep")).append(" ").append(per.get("persona_apem")).append(",")
          .append(" ").append(per.get("persona_nmb1")).append(" ")
          .append((per.get("persona_nmb2") != null) ? per.get("persona_nmb2") : "").toString());
      out.put("perApPaterno", per.get("persona_apep"));
      out.put("perApMaterno", per.get("persona_apem"));
      out.put("perCorreo", per.get("persona_mail"));
      out.put("perCelular", per.get("persona_cel"));
      out.put("perFechaNac", per.get("persona_fecnac"));
      out.put("perSexo", per.get("persona_sexo"));
      out.put("esPrincipal", Boolean.valueOf(false));
      out.put("perDocTipo", per.get("persona_tpidentidad"));
      out.put("perDocNro", per.get("persona_nrodoc"));
      out.put("tabParent", per.get("persona_familia_parentesco_cod"));
      lstFam.add(out);
    } 
    this.config.cerrarCnx(cnx);
    return lstFam;
  }
  
  @POST
  @Path("reprogramar-cita")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public int reprogramarCita(Map<String, Object> mapIn) {
    System.out.println("reprogramarCita");
    Map.Entry<Integer, DatosPasoDatosVPSDto> entry = null;
    Connection cnx = this.config.txIni();
    int citacod = 0;
    try {
      entry = exeReprogramarCita(mapIn, cnx);
      this.config.txFin(cnx);
      DatosPasoDatosVPSDto datos = entry.getValue();
      citacod = ((Integer)entry.getKey()).intValue();
      try {
        int prmEnvioVpsV2 = Integer.parseInt(consultarParam(cnx, "ENVIO_DATA_VPS_V2"));
        if (prmEnvioVpsV2 == 1 && 
          datos.getDatosCitaMedicaV2() != null) {
          ServiceIappV2Service wsVps = new ServiceIappV2Service();
          ServiceIappV2 servicio = wsVps.getServiceIappV2Port();
          servicio.administrarIUCitaMedica(datos.getDatosCitaMedicaV2().getTipoGuardado(), 
              datos.getDatosCitaMedicaV2());
        } 
      } catch (Exception e) {
        System.out.println(
            "Ocurrio un error al enviar cita reprogramada " + citacod + " al VPS. " + e.getMessage());
      } 
    } catch (WebApplicationException we) {
      throw we;
    } catch (Exception e) {
      e.printStackTrace();
      throw UtilResponse.rsException(Response.Status.INTERNAL_SERVER_ERROR, String.valueOf(e.getClass().getName()) + "." + 
          e.getMessage() + "." + DateUtil.toStr(new Date(), "yyyy-MM-dd HH:mm:ss"));
    } finally {
      this.config.cerrarCnx(cnx);
    } 
    return citacod;
  }
  
  public AbstractMap.SimpleEntry<Integer, DatosPasoDatosVPSDto> exeReprogramarCita(Map<String, Object> mapIn, Connection cnx) {
    Date hoy = new Date();
    Timestamp hoyts = new Timestamp(hoy.getTime());
    int citaCod = Mapo.mint(mapIn, "solId");
    int paDestinoCod = Mapo.mint(mapIn, "medId");
    Date fechaCitaNueva = Mapo.mdate(mapIn, "fecha");
    Timestamp fechaCitaNuevats = new Timestamp(fechaCitaNueva.getTime());
    Map<String, Object> cita = SqlUtilNew.selectUnico("sch_clinica", "tbl_citamedica", cnx, "citamedica_cod", Integer.valueOf(citaCod));
    int perCod = ((Integer)cita.get("citamedica_persona_cod")).intValue();
    int emOrigenCod = ((Integer)cita.get("citamedica_emcod")).intValue();
    int emDestinoCod = ((Integer)cita.get("citamedica_emcod")).intValue();
    int paOrigenCod = ((Integer)cita.get("citamedica_pacod")).intValue();
    int aseguradoraCod = ((Integer)cita.get("citamedica_aseguradora_cod")).intValue();
    System.out.println("cita=" + cita);
    System.out.println("personacod=" + cita.get("citamedica_persona_cod"));
    Timestamp fechaCitaAnteriorts = (Timestamp)cita.get("citamedica_fhcita");
    Map<String, Object> persona = SqlUtilNew.selectUnico("sch_clinica", "tbl_persona", cnx, "persona_cod", Integer.valueOf(perCod));
    Map<String, Object> especialidadDestino = SqlUtilNew.selectUnico("sch_clinica", "tbl_espprofatencion", cnx, 
        "espprofatencion_cod", Integer.valueOf(emDestinoCod));
    Map<String, Object> medicoDestino = SqlUtilNew.selectUnico("sch_clinica", "tbl_persona", cnx, "persona_cod", Integer.valueOf(paDestinoCod));
    Map<String, Object> aseguradora = SqlUtilNew.selectUnico("sch_clinica", "tbl_empresa", cnx, "empresa_cod", Integer.valueOf(aseguradoraCod));
    Map<String, Object> paciente = SqlUtilNew.selectUnico("sch_clinica", "tbl_paciente", cnx, "paciente_cod", Integer.valueOf(perCod));
    Map<String, Object> personaPaDestino = SqlUtilNew.selectUnico("sch_clinica", "tbl_persona", cnx, "persona_cod", 
        Integer.valueOf(paDestinoCod));
    Map<String, Object> oaamb = SqlUtilNew.selectUnico("sch_clinica", "tbl_ordatencionamb", cnx, "ordatencionamb_citamedica_cod", 
        Integer.valueOf(citaCod));
    int oacod = ((Integer)oaamb.get("ordatencionamb_ordatenciondet_cod")).intValue();
    int oaitem = ((Integer)oaamb.get("ordatencionamb_ordatenciondet_item")).intValue();
    Map<String, Object> oa = SqlUtilNew.selectUnico("sch_clinica", "tbl_ordatencion", cnx, "ordatencion_cod", Integer.valueOf(oacod));
    Map<String, Object> oaaseg = SqlUtilNew.selectUnico("sch_clinica", "tbl_ordatencionaseg", cnx, "ordatencionaseg_cod", 
        Integer.valueOf(oacod));
    Map<String, Object> oadet = SqlUtilNew.selectUnico("sch_clinica", "tbl_ordatenciondet", cnx, 
        "ordatenciondet_ordatencion_cod", Integer.valueOf(oacod), "ordatenciondet_item", Integer.valueOf(oaitem));
    String preventacod = (String)oadet.get("ordatenciondet_predocvnt_cod");
    Map<String, Object> preventa = SqlUtilNew.selectUnico("sch_clinica", "tbl_predocvnt", cnx, "predocvnt_cod", preventacod);
    Map<String, Object> sunatventa = 
      SqlUtilNew.execSelect("SELECT * FROM sch_clinica.tbl_docvntsunat WHERE docvntsunat_predocvnt_cod = ? \tORDER BY docvntsunat_femision DESC", cnx, new Object[] { preventacod }).get(0);
    String sunatventacod = (String)sunatventa.get("docvntsunat_cod");
    int tarifarioCodigo = ((Integer)especialidadDestino.get("espprofatencion_tarifariodet_cod")).intValue();
    int tarifarioItem = ((Integer)especialidadDestino.get("espprofatencion_tarifariodet_item")).intValue();
    int negCod = Integer.parseInt(consultarParam(cnx, "CODIGO_NEGOCIACION_CVERDE"));
    System.out.println("codigo de negociacion " + negCod);
    AutorizacionDto dto = new AutorizacionDto();
    String impresion = "";
    boolean valProc = false;
    String celular = (persona != null && persona.get("persona_cel") != null) ? (
      (String)persona.get("persona_cel")).trim() : 
      "";
    boolean oaPagada = false;
    oaPagada = (sunatventa == null) ? false : ((((Integer)sunatventa.get("docvntsunat_anulado")).intValue() == 0));
    if (((Integer)cita.get("citamedica_pacod")).intValue() != paDestinoCod && oaamb != null) {
      Map<String, Object> paPrehonorario = SqlUtilNew.selectUnico("sch_clinica", "tbl_profatencion_prehonorario", cnx, 
          "profatencion_prehonorario_oacod", Integer.valueOf(oacod), "profatencion_prehonorario_oaitem", Integer.valueOf(oaitem));
      if (paPrehonorario != null) {
        int sizeOfSerie = 5;
        int sizeOfNumber = 10;
        String receiptNumber = null;
        String rp = (String)medicoDestino.get("profatencion_reciboprovnum");
        if (rp != null && rp.length() == sizeOfSerie + sizeOfNumber) {
          String serie = rp.substring(0, sizeOfSerie);
          String number = rp.substring(sizeOfSerie);
          long lastNumber = Long.parseLong(number);
          receiptNumber = StringDataUtil.completeStringLeft(String.valueOf(lastNumber + 1L), 10, "0");
          receiptNumber = String.valueOf(serie) + receiptNumber;
        } else {
          System.out.println("Hema Recibo provisional no encontrado para pa con codigo: " + paDestinoCod);
        } 
        double montoSinIgv = ((Double)paPrehonorario.get("profatencion_prehonorario_monto")).doubleValue();
        double descuento = 0.0D;
        double descuentoOtros = 0.0D;
        double totalVenta = montoSinIgv - descuento;
        int tpModalidad = (cita.get("citamedica_modalidad_cons") != null) ? (
          (Integer)cita.get("citamedica_modalidad_cons")).intValue() : 
          0;
        ConvenioMontoDto convenioDto = consultarConvenioMontoConsultaParaAsegurado(paDestinoCod, totalVenta, 
            emDestinoCod, Integer.valueOf(((Integer)oa.get("ordatencion_tpaciente_cod")).intValue()), Integer.valueOf(oacod), Integer.valueOf(1), hoy, tpModalidad, cnx, negCod, 
            tarifarioCodigo, tarifarioItem);
        Map<String, Object> nuevoPrehonorario = new HashMap<>();
        nuevoPrehonorario.put("profatencion_prehonorario_cod", receiptNumber);
        nuevoPrehonorario.put("profatencion_prehonorario_emcod", Integer.valueOf(emDestinoCod));
        nuevoPrehonorario.put("profatencion_prehonorario_estado", Integer.valueOf(1));
        nuevoPrehonorario.put("profatencion_prehonorario_fregistro", hoyts);
        nuevoPrehonorario.put("profatencion_prehonorario_femision", hoyts);
        nuevoPrehonorario.put("profatencion_prehonorario_monto", Double.valueOf(NumberUtil.round(montoSinIgv, 2)));
        nuevoPrehonorario.put("profatencion_prehonorario_nro", receiptNumber.substring(5));
        nuevoPrehonorario.put("profatencion_prehonorario_oacod", Integer.valueOf(oacod));
        nuevoPrehonorario.put("profatencion_prehonorario_oaitem", Integer.valueOf(oaitem));
        nuevoPrehonorario.put("profatencion_prehonorario_pacod", Integer.valueOf(paDestinoCod));
        nuevoPrehonorario.put("profatencion_prehonorario_paciente_cod", Integer.valueOf(perCod));
        nuevoPrehonorario.put("profatencion_prehonorario_serie", receiptNumber.substring(0, 5));
        nuevoPrehonorario.put("profatencion_prehonorario_tpatencion", oa.get("ordatencion_tpatencion_cod"));
        nuevoPrehonorario.put("profatencion_prehonorario_tphonorario", 
            paPrehonorario.get("profatencion_prehonorario_tphonorario"));
        nuevoPrehonorario.put("profatencion_prehonorario_totalclinica", Double.valueOf(convenioDto.getMontoEmpresa()));
        nuevoPrehonorario.put("profatencion_prehonorario_totaldscto", Double.valueOf(descuento));
        nuevoPrehonorario.put("profatencion_prehonorario_totalhonorario", Double.valueOf(convenioDto.getMontoPa()));
        nuevoPrehonorario.put("profatencion_prehonorario_coseg_porcentaje", Double.valueOf(convenioDto.getPorcentajePa()));
        nuevoPrehonorario.put("profatencion_prehonorario_neto", Double.valueOf(convenioDto.getMontoPa() - descuentoOtros));
        nuevoPrehonorario.put("profatencion_prehonorario_totalotros", Double.valueOf(descuentoOtros));
        nuevoPrehonorario.put("profatencion_prehonorario_totalventa", Double.valueOf(NumberUtil.round(totalVenta, 2)));
        nuevoPrehonorario.put("profatencion_prehonorario_vntcod", 
            paPrehonorario.get("profatencion_prehonorario_vntcod"));
        if (paPrehonorario.get("profatencion_prehonorario_fhabilpago") != null && (
          paPrehonorario.get("profatencion_prehonorario_cierrecod") == null || (
          (Integer)paPrehonorario.get("profatencion_prehonorario_cierrecod")).intValue() == 0)) {
          nuevoPrehonorario.put("profatencion_prehonorario_fhabilpago", hoyts);
          paPrehonorario.put("profatencion_prehonorario_fhabilpago", null);
        } else if (paPrehonorario.get("profatencion_prehonorario_fhabilpago") != null) {
          nuevoPrehonorario.put("profatencion_prehonorario_fhabilpago", hoyts);
        } 
        nuevoPrehonorario.put("profatencion_prehonorario_preh_anterior", 
            paPrehonorario.get("profatencion_prehonorario_cod"));
        nuevoPrehonorario.put("profatencion_prehonorario_fcreacion", hoyts);
        nuevoPrehonorario.put("profatencion_prehonorario_ipcreacion", this.requestData.getRemoteAddress());
        nuevoPrehonorario.put("profatencion_prehonorario_usrcreacion", this.requestData.getUsuario());
        nuevoPrehonorario.put("profatencion_prehonorario_usrregistro", this.requestData.getUsuario());
        nuevoPrehonorario.put("profatencion_prehonorario_pago", Integer.valueOf(0));
        SqlUtilNew.insert("sch_clinica", "tbl_profatencion_prehonorario", nuevoPrehonorario, cnx);
        if (paPrehonorario.get("profatencion_prehonorario_cierrecod") != null && (
          (Integer)paPrehonorario.get("profatencion_prehonorario_cierrecod")).intValue() > 0 && 
          paPrehonorario.get("profatencion_prehonorario_pacod") != nuevoPrehonorario
          .get("profatencion_prehonorario_pacod")) {
          Map<String, Object> pd = new HashMap<>();
          pd.put("prehonorario_dscto_prehcod", paPrehonorario.get("profatencion_prehonorario_cod"));
          pd.put("prehonorario_dscto_obs", "REPROGRAMACIDE CITA.");
          pd.put("prehonorario_dscto_monto", 
              Double.valueOf(Math.abs(((Double)paPrehonorario.get("profatencion_prehonorario_totalhonorario")).doubleValue()) * -1.0D));
          pd.put("prehonorario_dscto_tipo", Integer.valueOf(0));
          pd.put("prehonorario_dscto_estado", Integer.valueOf(0));
          pd.put("prehonorario_dscto_anulado", Integer.valueOf(0));
          pd.put("prehonorario_dscto_tpmotivo", Integer.valueOf(4));
          pd.put("prehonorario_dscto_pacod", Integer.valueOf(((Integer)paPrehonorario.get("profatencion_prehonorario_pacod")).intValue()));
          pd.put("prehonorario_dscto_oa_codigo", Integer.valueOf(oacod));
          pd.put("prehonorario_dscto_fregistro", hoyts);
          pd.put("prehonorario_dscto_ipregistro", this.requestData.getRemoteAddress());
          pd.put("prehonorario_dscto_usrregistro", this.requestData.getUsuario());
          pd.put("prehonorario_dscto_fmodificacion", hoyts);
          pd.put("prehonorario_dscto_ipmodificacion", this.requestData.getRemoteAddress());
          pd.put("prehonorario_dscto_usrmodificacion", this.requestData.getUsuario());
          SqlUtilNew.insert("sch_clinica", "tbl_prehonorario_dscto", pd, cnx);
        } 
        paPrehonorario.put("profatencion_prehonorario_oacod", null);
        paPrehonorario.put("profatencion_prehonorario_oaitem", null);
        paPrehonorario.put("profatencion_prehonorario_estado", Integer.valueOf(4));
        paPrehonorario.put("profatencion_prehonorario_fanulacion", hoyts);
        SqlUtilNew.update("sch_clinica", "tbl_profatencion_prehonorario", paPrehonorario, "profatencion_prehonorario_cod", 
            cnx);
        dto.setReciboProvisional(receiptNumber);
      } 
    } 
    cita.put("citamedica_fhcita", fechaCitaNuevats);
    cita.put("citamedica_emcod", Integer.valueOf(emDestinoCod));
    cita.put("citamedica_pacod", Integer.valueOf(paDestinoCod));
    cita.put("citamedica_modalidad_cons", Integer.valueOf(0));
    int paTurnoCodigo = Mapo.mint(mapIn, "turnoId");
    cita.put("citamedica_paturno_cod", Integer.valueOf(paTurnoCodigo));
    cita.put("cltamedica_req_cambio_mod_cons", Integer.valueOf(0));
    cita.put("citamedica_fcreacion", hoyts);
    cita.put("citamedica_ipcreacion", this.requestData.getRemoteAddress());
    cita.put("citamedica_usrcreacion", this.requestData.getUsuario());
    cita.put("citamedica_fregistro", hoyts);
    cita.put("citamedica_usrregistro", this.requestData.getUsuario());
    SqlUtilNew.update("sch_clinica", "tbl_citamedica", cita, "citamedica_cod", cnx);
    DatosCitaMedicaDtoAnt datosCitaMedica = null;
    DatosCitaMedicaDto datosCitaMedicaV2 = null;
    int prmEnvioVps = Integer.parseInt(consultarParam(cnx, "ENVIO_DATA_VPS"));
    if (prmEnvioVps == 1) {
      datosCitaMedica = new DatosCitaMedicaDtoAnt();
      datosCitaMedica.setFechaCita(DateUtil.toStr(fechaCitaNueva, "yyyy-MM-dd HH:mm"));
      datosCitaMedica.setCitaMedicaOrigen(citaCod);
      datosCitaMedica.setEspecialidadCodigo(emDestinoCod);
      datosCitaMedica.setEstado(((Integer)cita.get("citamedica_estado")).intValue());
      datosCitaMedica.setMedicoCodigo(paDestinoCod);
      datosCitaMedica.setTipoGuardado(1);
      datosCitaMedica.setCreacionFecha(DateUtil.toStr(hoy, "yyyy-MM-dd HH:mm"));
      datosCitaMedica.setCreacionIp(this.requestData.getRemoteAddress());
      datosCitaMedica.setCreacionUsuario(this.requestData.getUsuario());
    } 
    int prmEnvioVpsV2 = Integer.parseInt(consultarParam(cnx, "ENVIO_DATA_VPS_V2"));
    if (prmEnvioVpsV2 == 1) {
      datosCitaMedicaV2 = new DatosCitaMedicaDto();
      datosCitaMedicaV2.setFechaCita(DateUtil.toStr(fechaCitaNueva, "yyyy-MM-dd HH:mm"));
      datosCitaMedicaV2.setCitaMedicaOrigen(Integer.valueOf(citaCod));
      datosCitaMedicaV2.setEspecialidadCodigo(Integer.valueOf(emDestinoCod));
      datosCitaMedicaV2.setEstado(Integer.valueOf(((Integer)cita.get("citamedica_estado")).intValue()));
      datosCitaMedicaV2.setMedicoCodigo(Integer.valueOf(paDestinoCod));
      datosCitaMedicaV2.setTipoGuardado(1);
      datosCitaMedicaV2.setCreacionFecha(DateUtil.toStr(hoy, "yyyy-MM-dd HH:mm"));
      datosCitaMedicaV2.setCreacionIp(this.requestData.getRemoteAddress());
      datosCitaMedicaV2.setCreacionUsuario(this.requestData.getUsuario());
      datosCitaMedicaV2.setCelular(celular);
    } 
    System.out.println("Fecha Final " + fechaCitaNueva);
    Map<String, Object> hraprofatencionreprog = new HashMap<>();
    hraprofatencionreprog.put("hraprofatencion_reprog_citamedica_cod", Integer.valueOf(citaCod));
    hraprofatencionreprog.put("hraprofatencion_reprog_emfinal", Integer.valueOf(emDestinoCod));
    hraprofatencionreprog.put("hraprofatencion_reprog_eminicial", Integer.valueOf(emOrigenCod));
    hraprofatencionreprog.put("hraprofatencion_reprog_ffinal", fechaCitaNuevats);
    hraprofatencionreprog.put("hraprofatencion_reprog_finicial", fechaCitaAnteriorts);
    int catreprogcod = 1;
    hraprofatencionreprog.put("hraprofatencion_reprog_catmotivo_reprog_cod", Integer.valueOf(catreprogcod));
    int motivoreprogcod = 175;
    hraprofatencionreprog.put("hraprofatencion_reprog_motivo_reprog_cod", Integer.valueOf(motivoreprogcod));
    hraprofatencionreprog.put("hraprofatencion_reprog_paciente_cod", Integer.valueOf(perCod));
    hraprofatencionreprog.put("hraprofatencion_reprog_pafinal", Integer.valueOf(paDestinoCod));
    hraprofatencionreprog.put("hraprofatencion_reprog_painicial", Integer.valueOf(paOrigenCod));
    hraprofatencionreprog.put("hraprofatencion_reprog_freprog", hoyts);
    hraprofatencionreprog.put("hraprofatencion_reprog_fcreacion", hoyts);
    hraprofatencionreprog.put("hraprofatencion_reprog_ipcreacion", this.requestData.getRemoteAddress());
    hraprofatencionreprog.put("hraprofatencion_reprog_usrcreacion", this.requestData.getUsuario());
    int reprogcod = ((Integer)SqlUtilNew.insert("sch_clinica", "tbl_hraprofatencion_reprog", hraprofatencionreprog, cnx)).intValue();
    List<Map<String, Object>> lst = SqlUtilNew.execSelect("SELECT * FROM sch_clinica.tbl_hstclinica_movimiento WHERE hstclinica_movimiento_oacod=? AND hstclinica_movimiento_oaitem=? ORDER BY hstclinica_movimiento_fmovimiento DESC LIMIT 1", cnx, new Object[] { Integer.valueOf(oacod), Integer.valueOf(oaitem) });
    if (lst != null && !lst.isEmpty()) {
      Map<String, Object> hstclinicamovimiento = lst.get(0);
      hstclinicamovimiento.put("hstclinica_movimiento_estado", Integer.valueOf(1));
      hstclinicamovimiento.put("hstclinica_movimiento_hrapa_reprog_cod", Integer.valueOf(reprogcod));
      SqlUtilNew.update("sch_clinica", "tbl_hstclinica_movimiento", hstclinicamovimiento, "hstclinica_movimiento_cod", cnx);
    } 
    if (oaPagada) {
      String consultorio = "";
      lst = SqlUtilNew.execSelect("SELECT hd.* FROM sch_clinica.tbl_hraprofatenciondet AS hd INNER JOIN sch_clinica.tbl_hraprofatencion ON hraprofatenciondet_cod=hraprofatencion_cod WHERE hraprofatencion_emcod=? AND hraprofatencion_pacod=? AND TO_CHAR(hraprofatenciondet_hinicio, 'YYYY-MM-DD HH24:MI')=? AND  hraprofatenciondet_tpagenda=? ORDER BY hraprofatenciondet_hinicio ASC", cnx, new Object[] { Integer.valueOf(emDestinoCod), 
            Integer.valueOf(paDestinoCod), DateUtil.toStr(fechaCitaNueva, "yyyy-MM-dd HH:mm"), Integer.valueOf(0) });
      if (lst != null && !lst.isEmpty()) {
        Map<String, Object> hpad = lst.get(0);
        Integer maprecintodetcod = (Integer)hpad.get("hraprofatenciondet_maprecintodet_cod");
        Map<String, Object> recintodet = SqlUtilNew.selectUnico("sch_clinica", "tbl_maprecintodet", cnx, 
            "maprecintodet_cod", maprecintodetcod);
        if (recintodet != null) {
          int mapaCodigo = ((Integer)SqlUtilNew.selectValor("SELECT maprecinto_map_cod FROM sch_clinica.tbl_maprecinto where maprecinto_cod=?", cnx, 
              new Object[] { recintodet.get("maprecintodet_recinto_cod") })).intValue();
          int edificioCodigo = ((Integer)SqlUtilNew.selectValor("SELECT map_edificio_cod\tFROM sch_clinica.tbl_map WHERE map_cod=?", cnx, 
              new Object[] { Integer.valueOf(mapaCodigo) })).intValue();
          String edificioDsc = (String)SqlUtilNew.selectValor("select edificio_dsc from sch_clinica.tbl_edificio where edificio_cod=?", cnx, 
              new Object[] { Integer.valueOf(edificioCodigo) });
          consultorio = (new StringBuilder()).append(recintodet.get("maprecintodet_dsc")).append(" - ").append(edificioDsc).toString();
        } 
      } 
      String emDsc = (String)SqlUtilNew.selectValor("SELECT espprofatencion_dsc FROM sch_clinica.tbl_espprofatencion where espprofatencion_cod=?", cnx, new Object[] { Integer.valueOf(emDestinoCod) });
      Map<String, Object> map = SqlUtilNew.selectUnico("sch_clinica", "tbl_usuario_app", cnx, "usuario_cuenta", 
          this.requestData.getUsuario());
      int usuarioPersonaCod = ((Integer)map.get("usuario_persona_cod")).intValue();
      Map<String, Object> personaUsuario = SqlUtilNew.selectUnico("sch_clinica", "tbl_persona", cnx, "persona_cod", 
          Integer.valueOf(usuarioPersonaCod));
      PrintReprogramacion print = new PrintReprogramacion();
      impresion = String.valueOf(impresion) + print.generateText(emDsc, (
          new StringBuilder()).append(personaPaDestino.get("persona_nmb1")).append(" ").append(personaPaDestino.get("persona_apep"))
          .append(" ").append(personaPaDestino.get("persona_apem")).toString(), (
          (Integer)paciente.get("paciente_hstclinica_cod")).intValue(), (
          new StringBuilder()).append(persona.get("persona_nmb1")).append(" ").append(persona.get("persona_apep")).append(" ")
          .append(persona.get("persona_apem")).toString(), 
          "ASEGURADO", 
          DateUtil.toStr(fechaCitaNueva, "yyyy-MM-dd"), DateUtil.toStr(fechaCitaNueva, "HH:mm"), 
          String.valueOf(oacod) + " " + "-" + " " + oaitem, (
          new StringBuilder()).append(personaUsuario.get("persona_nmb1")).append(" ").append(personaUsuario.get("persona_apep"))
          .append(" ").append(personaUsuario.get("persona_apem")).toString(), 
          consultorio);
      impresion = String.valueOf(impresion) + "@@@@@";
      dto.setImpresionCobertura100(impresion);
      if (prmEnvioVps == 1)
        datosCitaMedica.setEstadoPago(1); 
      if (prmEnvioVpsV2 == 1)
        datosCitaMedicaV2.setEstadoPago(Integer.valueOf(1)); 
    } 
    dto.setUrlVideoCall("talky.io/CSJD_AQP_" + oacod + DateUtil.toStr(fechaCitaNueva, "yyyyMMddHHmm"));
    DatosPasoDatosVPSDto datos = new DatosPasoDatosVPSDto();
    datos.setPacienteNroCelular(celular);
    datos.setDatosAsegurado(dto);
    datos.setDatosCitaMedica(datosCitaMedica);
    datos.setDatosCitaMedicaV2(datosCitaMedicaV2);
    String fechahora = DateUtil.toStr(fechaCitaNueva, "yyyy-MM-dd HH:mm");
    String fecha = DateUtil.toStr(fechaCitaNueva, "yyyy-MM-dd");
    verificarCitaRestricciones(citaCod, perCod, emDestinoCod, paDestinoCod, fechahora, fecha, cnx);
    return new AbstractMap.SimpleEntry<>(Integer.valueOf(citaCod), datos);
  }
  
  @GET
  @Path("buscar-parametro")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Map<String, Object> buscarParametro(@QueryParam("parametro") String paramNombre) {
    Connection cnx = this.config.cnx();
    String val = consultarParam(cnx, paramNombre);
    Map<String, Object> map = new HashMap<>();
    map.put("valor", val);
    this.config.cerrarCnx(cnx);
    return map;
  }
  
  @POST
  @Path("guardar-cita")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public int guardarCita(Map<String, Object> mapIn) {
    System.out.println("guardarCita");
    System.out.println("mapIn:" + mapIn);
    Connection cnx = this.config.txIni();
    AbstractMap.SimpleEntry<Integer, DatosPasoDatosVPSDto> r = null;
    int citacod = 0;
    try {
      r = exeGuardarCita(mapIn, cnx);
      this.config.txFin(cnx);
      citacod = ((Integer)r.getKey()).intValue();
      DatosPasoDatosVPSDto vps = r.getValue();
      try {
        enviarDatosVPS(vps, cnx);
      } catch (Exception e) {
        System.out.println("Ocurrio un error al enviar cita " + citacod + " al VPS. " + e.getMessage());
      } 
    } catch (WebApplicationException we) {
      throw we;
    } catch (Exception e) {
      e.printStackTrace();
      throw UtilResponse.rsException(Response.Status.INTERNAL_SERVER_ERROR, String.valueOf(e.getClass().getName()) + "." + 
          e.getMessage() + "." + DateUtil.toStr(new Date(), "yyyy-MM-dd HH:mm:ss"));
    } finally {
      this.config.cerrarCnx(cnx);
    } 
    return citacod;
  }
  
  public static String sRespuestaExCarencia = "respuestaExCarencia";
  
  public static String sRespuestaTiEspera = "respuestaTiEspera";
  
  public static String sRespuestaPreEx = "respuestaPreEx";
  
  public static String sRespuestaProcEspecial = "respuestaProcEspecial";
  
  private static final String sMsgPacienteOcupado = "El paciente ya cuenta con una cita a la hora indicada";
  
  private static final String sMsgPacienteExceso = "El paciente ya cuenta con una cita en la especialidad y fecha indicadas";
  
  private static final String sMsgPaOcupado = "El doctor ya cuenta con una cita en la hora indicada";
  
  private static final String sTblOrdatencionasegsiteds = "tbl_ordatencionaseg_siteds";
  
  private static final String sOrdatencionasegSitedstitularnrocontrato = "ordatencionaseg_siteds_titular_nrocontrato";
  
  private static final String sOrdatencionasegSitedstitularmoneda = "ordatencionaseg_siteds_titular_moneda";
  
  private static final String sOrdatencionasegSitedsclientecod = "ordatencionaseg_siteds_cliente_cod";
  
  private static final String sOrdatencionasegSitedsfcreacion = "ordatencionaseg_siteds_fcreacion";
  
  private static final String sOrdatencionasegSitedsipcreacion = "ordatencionaseg_siteds_ipcreacion";
  
  private static final String sOrdatencionasegSitedstpproductocod = "ordatencionaseg_siteds_tpproducto_cod";
  
  private static final String sOrdatencionasegSitedscoberturasexo = "ordatencionaseg_siteds_cobertura_sexo";
  
  private static final String sOrdatencionasegSitedspacientesexo = "ordatencionaseg_siteds_paciente_sexo";
  
  private static final String sOrdatencionasegSitedstitulardsc = "ordatencionaseg_siteds_titular_dsc";
  
  private static final String sOrdatencionasegSitedscoberturatpservicio = "ordatencionaseg_siteds_cobertura_tpservicio";
  
  private static final String sOrdatencionasegSitedsobsadicional = "ordatencionaseg_siteds_obs_adicional";
  
  private static final String sOrdatencionasegSitedscod = "ordatencionaseg_siteds_cod";
  
  private static final String sOrdatencionasegSitedsoaaditem = "ordatencionaseg_siteds_oaad_item";
  
  private static final String sOrdatencionasegSitedsnroorden = "ordatencionaseg_siteds_nro_orden";
  
  private static final String sOrdatencionasegSitedsnrodocidentidad = "ordatencionaseg_siteds_nrodocidentidad";
  
  private static final String sOrdatencionasegSitedsobsusuario = "ordatencionaseg_siteds_obs_usuario";
  
  private static final String sOrdatencionasegSitedscoberturaparentesco = "ordatencionaseg_siteds_cobertura_parentesco";
  
  private static final String sOrdatencionasegSitedsproductodsc = "ordatencionaseg_siteds_producto_dsc";
  
  private static final String sOrdatencionasegSitedscoberturaobs = "ordatencionaseg_siteds_cobertura_obs";
  
  private static final String sOrdatencionasegSitedsusrcreacion = "ordatencionaseg_siteds_usrcreacion";
  
  private static final String sOrdatencionasegSitedstipoplan = "ordatencionaseg_siteds_tipo_plan";
  
  private static final String sOrdatencionasegSitedstitulargastopresentado = "ordatencionaseg_siteds_titular_gastopresentado";
  
  private static final String sOrdatencionasegSitedsparentesco = "ordatencionaseg_siteds_parentesco";
  
  private static final String sOrdatencionasegSitedscoberturacpagofijome = "ordatencionaseg_siteds_cobertura_cpago_fijo_me";
  
  private static final String sOrdatencionasegSitedstpcopagocod = "ordatencionaseg_siteds_tpcopago_cod";
  
  private static final String sOrdatencionasegSitedsnrocarne = "ordatencionaseg_siteds_nrocarne";
  
  private static final String sOrdatencionasegSitedsafiliacionfecha = "ordatencionaseg_siteds_afiliacion_fecha";
  
  private static final String sOrdatencionasegSitedscoberturacpagofijoml = "ordatencionaseg_siteds_cobertura_cpago_fijo_ml";
  
  private static final String sOrdatencionasegSitedspacientefnacimiento = "ordatencionaseg_siteds_paciente_fnacimiento";
  
  private static final String sOrdatencionasegSitedstitularcod = "ordatencionaseg_siteds_titular_cod";
  
  private static final String sOrdatencionasegSitedscpagodsc = "ordatencionaseg_siteds_cpago_dsc";
  
  private static final String sOrdatencionasegSitedstitularfingreso = "ordatencionaseg_siteds_titular_fingreso";
  
  private static final String sOrdatencionasegSitedstpdocautorizacion = "ordatencionaseg_siteds_tpdocautorizacion";
  
  private static final String sOrdatencionasegSitedstitularempresa = "ordatencionaseg_siteds_titular_empresa";
  
  private static final String sOrdatencionasegSitedscoberturacod = "ordatencionaseg_siteds_cobertura_cod";
  
  private static final String sOrdatencionasegSitedsaseguradoobs = "ordatencionaseg_siteds_asegurado_obs";
  
  private static final String sOrdatencionasegSitedscoberturacpagovariable = "ordatencionaseg_siteds_cobertura_cpago_variable";
  
  private static final String sOrdatencionasegSitedsoaadcod = "ordatencionaseg_siteds_oaad_cod";
  
  private static final String sOrdatencionasegSitedsaccidentefecha = "ordatencionaseg_siteds_accidente_fecha";
  
  private static final String sOrdatencionasegSitedsffinvigencia = "ordatencionaseg_siteds_ffin_vigencia";
  
  private static final String sOrdatencionasegSitedsnumdocautorizacion2 = "ordatencionaseg_siteds_numdocautorizacion2";
  
  private static final String sOrdatencionasegSitedscoberturaffin = "ordatencionaseg_siteds_cobertura_ffin";
  
  private static final String sOrdatencionasegSitedstitularnropoliza = "ordatencionaseg_siteds_titular_nropoliza";
  
  private static final String sOrdatencionasegSitedsversion = "ordatencionaseg_siteds_version";
  
  private static final String sOrdatencionasegSitedstpdocidentidad = "ordatencionaseg_siteds_tpdocidentidad";
  
  private static final String sOrdatencionasegSitedstpexclusioncod = "ordatencionaseg_siteds_tpexclusion_cod";
  
  private static final String sOrdatencionasegSitedsplansalud = "ordatencionaseg_siteds_plan_salud";
  
  private static final String sOrdatencionasegSitedsfiniciovigencia = "ordatencionaseg_siteds_finicio_vigencia";
  
  private static final String sOrdatencionasegSitedsaccidentecod = "ordatencionaseg_siteds_accidente_cod";
  
  private static final String sOrdatencionasegSitedsestado = "ordatencionaseg_siteds_estado";
  
  private static final String sOrdatencionasegSitedsfultimochequeo = "ordatencionaseg_siteds_fultimo_chequeo";
  
  private static final String sOrdatencionasegSitedsaccidentetipo = "ordatencionaseg_siteds_accidente_tipo";
  
  private static final String sOrdatencionasegSitedstitularcertificado = "ordatencionaseg_siteds_titular_certificado";
  
  private static final String sOrdatencionasegSitedstpdocautorizacion2 = "ordatencionaseg_siteds_tpdocautorizacion2";
  
  private static final String sOrdatencionasegSitedstitulartpdoc = "ordatencionaseg_siteds_titular_tpdoc";
  
  private static final String sOrdatencionasegSitedsproductocod = "ordatencionaseg_siteds_producto_cod";
  
  private static final String sOrdatencionasegSitedstitularempresaruc = "ordatencionaseg_siteds_titular_empresa_ruc";
  
  private static final String sOrdatencionasegSitedsestadocivil = "ordatencionaseg_siteds_estado_civil";
  
  private static final String sOrdatencionasegSitedsplansaludcod = "ordatencionaseg_siteds_plan_salud_cod";
  
  private static final String sOrdatencionasegSitedstitulartppoliza = "ordatencionaseg_siteds_titular_tppoliza";
  
  private static final String sOrdatencionasegSitedspacientenombrecomp = "ordatencionaseg_siteds_paciente_nombrecomp";
  
  private static final String sOrdatencionasegSitedstitularnumdoc = "ordatencionaseg_siteds_titular_numdoc";
  
  private static final String sOrdatencionasegSitedscoberturadsc = "ordatencionaseg_siteds_cobertura_dsc";
  
  private static final String sSOLES = "SOLES";
  
  private static final String sDOLARES = "DOLARES";
  
  private static final String sSOLES_POR_CONSULTA = " SOLES POR CONSULTA";
  
  private static final String sDOLARES_POR_CONSULTA = " DOLARES POR CONSULTA";
  
  private static final String s01 = "01";
  
  private static final String s99 = "99";
  
  private static final String sNuAutorizacion = "nuAutorizacion";
  
  private static final String sCoSeguridad = "coSeguridad";
  
  private static final String sCoError = "coError";
  
  private static final String sInCoErrorEncontrado = "inCoErrorEncontrado";
  
  public AbstractMap.SimpleEntry<Integer, DatosPasoDatosVPSDto> exeGuardarCita(Map<String, Object> mapIn, Connection cnx) {
    Date hoy = new Date();
    Timestamp hoyts = new Timestamp(hoy.getTime());
    int emCod = Mapo.mint(mapIn, "tabEspecialidad");
    int paCod = Mapo.mint(mapIn, "medicoId");
    int aseguradoraCod = Mapo.mint(mapIn, "codigoSeguro");
    int perCod = Mapo.mint(mapIn, "perId");
    Map<String, Object> peticionSited = (Map<String, Object>)mapIn.get("peticionSited");
    if (peticionSited == null)
      throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "Se debe proporcionar el objeto peticionSited con toda la informacion del asegurado Siteds"); 
    Map<String, Object> respuestaSited = (Map<String, Object>)mapIn.get("respuestaSited");
    if (respuestaSited == null)
      throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "Se debe proporcionar el objeto respuestaSited"); 
    Map<String, Object> respuestaExCarencia = (Map<String, Object>)mapIn.get(sRespuestaExCarencia);
    if (respuestaExCarencia == null)
      throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "Se debe proporcionar el objeto respuestaExCarencia, el cual debe contener el campo inConProc271Detalles"); 
    if (respuestaExCarencia.get(sInConProc271Detalles) == null)
      throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "Se debe proporcionar el objeto respuestaExCarencia, el cual debe contener el campo inConProc271Detalles"); 
    Map<String, Object> respuestaPreEx = (Map<String, Object>)mapIn.get(sRespuestaPreEx);
    if (respuestaPreEx == null)
      throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "Se debe proporcionar el objeto respuestaPreEx, el cual debe contener el campo inConMed271Detalles"); 
    Map<String, Object> respuestaProcEspecial = (Map<String, Object>)mapIn.get(sRespuestaProcEspecial);
    if (respuestaProcEspecial == null)
      throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "Se debe proporcionar el objeto respuestaProcEspecial, el cual debe contener el campo inConProc271Detalles"); 
    Map<String, Object> respuestaTiEspera = (Map<String, Object>)mapIn.get(sRespuestaTiEspera);
    if (respuestaTiEspera == null)
      throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "Se debe proporcionar el objeto respuestaTiEspera, el cual debe contener el campo inConProc271Detalles"); 
    Map<String, Object> persona = SqlUtilNew.selectUnico("sch_clinica", "tbl_persona", cnx, "persona_cod", Integer.valueOf(perCod));
    String personaNombreCompleto = (new StringBuilder()).append(persona.get("persona_apep")).append(" ").append(persona.get("persona_apem"))
      .append(",").append(" ").append(persona.get("persona_nmb1")).append(" ")
      .append((persona.get("persona_nmb2") != null) ? persona.get("persona_nmb2") : "").toString();
    Map<String, Object> especialidad = SqlUtilNew.selectUnico("sch_clinica", "tbl_espprofatencion", cnx, "espprofatencion_cod", 
        Integer.valueOf(emCod));
    String emdsc = (String)especialidad.get("espprofatencion_dsc");
    int tarifarioCodigo = ((Integer)especialidad.get("espprofatencion_tarifariodet_cod")).intValue();
    int tarifarioItem = ((Integer)especialidad.get("espprofatencion_tarifariodet_item")).intValue();
    Map<String, Object> medicoPersona = SqlUtilNew.selectUnico("sch_clinica", "tbl_persona", cnx, "persona_cod", Integer.valueOf(paCod));
    String medicoNombreCompleto = (new StringBuilder()).append(medicoPersona.get("persona_apep")).append(" ")
      .append(medicoPersona.get("persona_apem")).append(",").append(" ")
      .append(medicoPersona.get("persona_nmb1")).append(" ")
      .append((medicoPersona.get("persona_nmb2") != null) ? medicoPersona.get("persona_nmb2") : "").toString();
    Map<String, Object> aseguradora = SqlUtilNew.selectUnico("sch_clinica", "tbl_empresa", cnx, "empresa_cod", Integer.valueOf(aseguradoraCod));
    String aseguradorarazonsoc = (String)aseguradora.get("empresa_rznsocial");
    Map<String, Object> paciente = SqlUtilNew.selectUnico("sch_clinica", "tbl_paciente", cnx, "paciente_cod", Integer.valueOf(perCod));
    Map<String, Object> medicoPa = SqlUtilNew.selectUnico("sch_clinica", "tbl_profatencion", cnx, "profatencion_persona_cod", 
        Integer.valueOf(paCod));
    Map<String, Object> usuario = SqlUtilNew.selectUnico("sch_clinica", "tbl_usuario_app", cnx, "usuario_cuenta", 
        this.requestData.getUsuario());
    int usuarioPersonaCod = ((Integer)usuario.get("usuario_persona_cod")).intValue();
    Map<String, Object> personaUsuario = SqlUtilNew.selectUnico("sch_clinica", "tbl_persona", cnx, "persona_cod", 
        Integer.valueOf(usuarioPersonaCod));
    String usuarioNombreCompleto = (new StringBuilder()).append(personaUsuario.get("persona_apep")).append(" ")
      .append(personaUsuario.get("persona_apem")).append(",").append(" ")
      .append(personaUsuario.get("persona_nmb1")).append(" ")
      .append((personaUsuario.get("persona_nmb2") != null) ? personaUsuario.get("persona_nmb2") : "").toString();
    int hccod = 0;
    if (paciente == null) {
      int paramCodigoHcAlmacen = Integer.parseInt(consultarParam(cnx, "CODIGO_HC_ALMACEN"));
      int codigoAreaEstadistica = 24;
      Map<String, Object> hstclinica = new HashMap<>();
      hstclinica.put("hstclinica_almacen_cod", Integer.valueOf(paramCodigoHcAlmacen));
      hstclinica.put("hstclinica_hstestado_cod", Integer.valueOf(116));
      hstclinica.put("hstclinica_fcreacion", hoyts);
      hstclinica.put("hstclinica_ipcreacion", this.requestData.getRemoteAddress());
      hstclinica.put("hstclinica_usrcreacion", this.requestData.getUsuario());
      hstclinica.put("hstclinica_cod_ubicacion", Integer.valueOf(codigoAreaEstadistica));
      hstclinica.put("hstclinica_fapertura", hoyts);
      hccod = ((Integer)SqlUtilNew.insert("sch_clinica", "tbl_hstclinica", hstclinica, cnx)).intValue();
      paciente = new HashMap<>();
      paciente.put("paciente_hstclinica_cod", Integer.valueOf(hccod));
      paciente.put("paciente_cod", Integer.valueOf(perCod));
      paciente.put("paciente_hcessalud", Mapo.mString(mapIn, "paciente_hcessalud"));
      paciente.put("paciente_fcreacion", hoyts);
      paciente.put("paciente_fregistro", hoyts);
      paciente.put("paciente_ipcreacion", this.requestData.getRemoteAddress());
      paciente.put("paciente_ipregistro", this.requestData.getRemoteAddress());
      paciente.put("paciente_usrcreacion", this.requestData.getUsuario());
      paciente.put("paciente_usrregistro", this.requestData.getUsuario());
      SqlUtilNew.insert("sch_clinica", "tbl_paciente", paciente, cnx);
    } else {
      hccod = ((Integer)paciente.get("paciente_hstclinica_cod")).intValue();
    } 
    int negCod = Integer.parseInt(consultarParam(cnx, "CODIGO_NEGOCIACION_CVERDE"));
    int tpPacienteAsegurado = 2;
    int tpAtencion = 1;
    int tpProcedencia = 1;
    String ruc = Mapo.mstring(peticionSited, "coReContratante");
    Integer empresaCod = (Integer)SqlUtilNew.selectValor("sch_clinica", "tbl_empresa", cnx, "empresa_ruc", (Object) ruc, 
    		"empresa_cod");
    String empresaRazonSocial = ruc;
    if (empresaCod == null) {
      System.out.println("No se encontro ruc, se creara empresa: " + ruc);
      Map<String, Object> empresa = new HashMap<>();
      empresa.put("empresa_estcontribuyente", Integer.valueOf(1));
      empresa.put("empresa_fcreacion", hoyts);
      empresa.put("empresa_ipcreacion", this.requestData.getRemoteAddress());
      empresa.put("empresa_ruc", ruc);
      empresa.put("empresa_rznsocial", empresaRazonSocial);
      empresa.put("empresa_tpcontribuyente", Integer.valueOf(0));
      empresa.put("empresa_usrcreacion", this.requestData.getUsuario());
      empresaCod = Integer.valueOf(((Integer)SqlUtilNew.insert("sch_clinica", "tbl_empresa", empresa, cnx)).intValue());
    } 
    int clasifCod = 1;
    Map<String, Object> ordatencion = new HashMap<>();
    ordatencion.put("ordatencion_paciente_cod", Integer.valueOf(perCod));
    ordatencion.put("ordatencion_tpaciente_cod", Integer.valueOf(tpPacienteAsegurado));
    ordatencion.put("ordatencion_tpatencion_cod", Integer.valueOf(tpAtencion));
    ordatencion.put("ordatencion_estado", Integer.valueOf(0));
    ordatencion.put("ordatencion_negprc_emp_aseg_ncod", Integer.valueOf(negCod));
    ordatencion.put("ordatencion_negprc_emp_aseg_acod", Integer.valueOf(aseguradoraCod));
    ordatencion.put("ordatencion_negprc_emp_aseg_ecod", empresaCod);
    ordatencion.put("ordatencion_autorizacion_act", Integer.valueOf(0));
    ordatencion.put("ordatencion_clasifprestacion", Integer.valueOf(clasifCod));
    ordatencion.put("ordatencion_tporigen", Integer.valueOf(tpProcedencia));
    ordatencion.put("ordatencion_usrcreacion", this.requestData.getUsuario());
    ordatencion.put("ordatencion_usregistro", this.requestData.getUsuario());
    ordatencion.put("ordatencion_fcreacion", hoyts);
    ordatencion.put("ordatencion_fregistro", hoyts);
    ordatencion.put("ordatencion_ipcreacion", this.requestData.getRemoteAddress());
    int oaCod = ((Integer)SqlUtilNew.insert("sch_clinica", "tbl_ordatencion", ordatencion, cnx)).intValue();
    int tpmoneda = Integer.parseInt(Mapo.mstring(peticionSited, "coTiMoneda"));
    String codigoPoliza = Mapo.mString(peticionSited, "nuPoliza");
    codigoPoliza = (codigoPoliza != null) ? codigoPoliza : " ";
    String coTiCobertura = Mapo.mstring(peticionSited, "coTiCobertura");
    String coSubtiCobertura = Mapo.mstring(peticionSited, "coSubTiCobertura");
    String codigoCobertura = String.valueOf(coTiCobertura) + coSubtiCobertura;
    String dscCobertura = (String)SqlUtilNew.selectValor("sch_clinica", "tbl_sitedscobertura", cnx, "sitedscobertura_cod", 
    		(Object) codigoCobertura, "sitedscobertura_dsc");
    double sitedsDeducibleCambio = Double.parseDouble(Mapo.mstring(peticionSited, "coPagoFijo"));
    double coaseguro = Double.parseDouble(Mapo.mstring(peticionSited, "coPagoVariable"));
    String feFinCarencia = Mapo.mString(peticionSited, "feFinCarencia");
    int notificarCarencia = (feFinCarencia != null && !feFinCarencia.isEmpty()) ? 1 : 0;
    String tpAfiliacion = Mapo.mstring(peticionSited, "coTiPolizaAfiliacion");
    String codAfiliado = Mapo.mstring(peticionSited, "coAfPaciente");
    String productoCod = Mapo.mstring(peticionSited, "coProducto");
    Map<String, Object> ordatencionaseg = new HashMap<>();
    ordatencionaseg.put("ordatencionaseg_cod", Integer.valueOf(oaCod));
    ordatencionaseg.put("ordatencionaseg_estado", Integer.valueOf(0));
    ordatencionaseg.put("ordatencionaseg_poliza_cod", codigoPoliza);
    ordatencionaseg.put("ordatencionaseg_cobertura_cod", codigoCobertura);
    ordatencionaseg.put("ordatencionaseg_cobertura_dsc", dscCobertura);
    ordatencionaseg.put("ordatencionaseg_tpmoneda_cod", Integer.valueOf(tpmoneda));
    ordatencionaseg.put("ordatencionaseg_montocambio", Double.valueOf(sitedsDeducibleCambio));
    ordatencionaseg.put("ordatencionaseg_coaseguro", Double.valueOf(coaseguro));
    ordatencionaseg.put("ordatencionaseg_carencia", Integer.valueOf(notificarCarencia));
    ordatencionaseg.put("ordatencionaseg_codafiliado", codAfiliado);
    ordatencionaseg.put("ordatencionaseg_producto_cod", productoCod);
    ordatencionaseg.put("ordatencionaseg_tpafiliacion", tpAfiliacion);
    ordatencionaseg.put("ordatencionaseg_deducible", Double.valueOf(sitedsDeducibleCambio));
    ordatencionaseg.put("ordatencionaseg_deducible_me", Double.valueOf(sitedsDeducibleCambio));
    ordatencionaseg.put("ordatencionaseg_tpentidad", Integer.valueOf(1));
    ordatencionaseg.put("ordatencionaseg_pp_cod", Integer.valueOf(0));
    ordatencionaseg.put("ordatencionaseg_usrcreacion", this.requestData.getUsuario());
    ordatencionaseg.put("ordatencionaseg_ipcreacion", this.requestData.getRemoteAddress());
    ordatencionaseg.put("ordatencionaseg_fcreacion", hoyts);
    SqlUtilNew.insert("sch_clinica", "tbl_ordatencionaseg", ordatencionaseg, cnx);
    double paramIgv = Double.parseDouble(consultarParam(cnx, "IGV"));
    double totalPagar = 0.0D;
    double totalPagoPaciente = 0.0D;
    double totalSinDescuento = 0.0D;
    PrecioDto dto = consultarPrecioTdNoProcedimiento(cnx, negCod, tarifarioCodigo, tarifarioItem);
    totalPagar = dto.getPrecioNegociadoConDescuento() * (1.0D + paramIgv);
    totalSinDescuento = dto.getPrecioNegociado() * (1.0D + paramIgv);
    double diferenciaDeducible = 0.0D;
    double porcentajeCoaseguro = 0.0D;
    double valorCoaseguro = 0.0D;
    double coaseguroConsulta = 100.0D;
    double totalPagoPacientePE = 100.0D;
    double deducible = 0.0D;
    if (totalPagar < deducible) {
      totalPagoPaciente = deducible;
    } else {
      diferenciaDeducible = totalPagar - deducible;
      porcentajeCoaseguro = 100.0D - coaseguroConsulta;
      valorCoaseguro = diferenciaDeducible * porcentajeCoaseguro / 100.0D;
      totalPagoPaciente = deducible + valorCoaseguro;
    } 
    totalPagar = redondear(totalPagar, 2);
    totalPagoPaciente = redondear(totalPagoPaciente, 2);
    Integer codConsultorio = Mapo.mInteger(mapIn, "consId");
    String maprecintodetdsc = "";
    if (codConsultorio != null)
      maprecintodetdsc = (String)SqlUtilNew.selectValor("sch_clinica", "tbl_maprecintodet", cnx, "maprecintodet_cod", 
          codConsultorio, "maprecintodet_dsc"); 
    Map<String, Object> predocvnt = new HashMap<>();
    predocvnt.put("predocvnt_estado", Integer.valueOf(1));
    predocvnt.put("predocvnt_tipo", Integer.valueOf(0));
    predocvnt.put("predocvnt_paciente_cod", Integer.valueOf(perCod));
    predocvnt.put("predocvnt_igv", Double.valueOf(paramIgv));
    predocvnt.put("predocvnt_totalventa", Double.valueOf(totalPagar));
    predocvnt.put("predocvnt_totalventa_sindscto", Double.valueOf(totalSinDescuento));
    predocvnt.put("predocvnt_totneto", Double.valueOf(totalPagoPaciente));
    predocvnt.put("predocvnt_maprecintodet_cod", codConsultorio);
    predocvnt.put("predocvnt_usrcreacion", this.requestData.getUsuario());
    predocvnt.put("predocvnt_fcreacion", hoyts);
    predocvnt.put("predocvnt_ipcreacion", this.requestData.getRemoteAddress());
    String preventaCod = (String)SqlUtilNew.insert("sch_clinica", "tbl_predocvnt", predocvnt, cnx);
    double precioNeto = dto.getPrecioNegociadoConDescuento();
    Map<String, Object> predocvntdet = new HashMap<>();
    predocvntdet.put("predocvntdet_cod", preventaCod);
    predocvntdet.put("predocvntdet_item", Integer.valueOf(1));
    predocvntdet.put("predocvntdet_preciouniventa", Double.valueOf(precioNeto));
    predocvntdet.put("predocvntdet_preciounineto", Double.valueOf(redondear(totalPagoPaciente / (paramIgv + 1.0D), 2)));
    predocvntdet.put("predocvntdet_totneto", Double.valueOf(redondear(totalPagoPaciente / (paramIgv + 1.0D), 2)));
    predocvntdet.put("predocvntdet_afectoigv", Integer.valueOf(1));
    predocvntdet.put("predocvntdet_tpelemento", Integer.valueOf(0));
    predocvntdet.put("predocvntdet_elemento_cod", Integer.valueOf(tarifarioCodigo));
    predocvntdet.put("predocvntdet_elemento_item", Integer.valueOf(tarifarioItem));
    predocvntdet.put("predocvntdet_cantidad", Integer.valueOf(1));
    predocvntdet.put("predocvntdet_fcreacion", hoyts);
    predocvntdet.put("predocvntdet_ipcreacion", this.requestData.getRemoteAddress());
    predocvntdet.put("predocvntdet_usrcreacion", this.requestData.getUsuario());
    SqlUtilNew.insert("sch_clinica", "tbl_predocvntdet", predocvntdet, cnx);
    Integer codTurno = Mapo.mInteger(mapIn, "turnoId");
    int modalidadConsulta = 0;
    Map<String, Object> citamedica = new HashMap<>();
    citamedica.put("citamedica_aseguradora_cod", Integer.valueOf(aseguradoraCod));
    citamedica.put("citamedica_duracion", especialidad.get("espprofatencion_duracion"));
    citamedica.put("citamedica_emcod", Integer.valueOf(emCod));
    citamedica.put("citamedica_estado", Integer.valueOf(1));
    citamedica.put("citamedica_estado_atencion", Integer.valueOf(0));
    citamedica.put("citamedica_fcreacion", hoyts);
    Date fechaProg = Mapo.mdate(mapIn, "fechaProgramacion");
    citamedica.put("citamedica_fhcita", new Timestamp(fechaProg.getTime()));
    citamedica.put("citamedica_fregistro", hoyts);
    citamedica.put("citamedica_ipcreacion", this.requestData.getRemoteAddress());
    citamedica.put("citamedica_maprecintodet_cod", codConsultorio);
    citamedica.put("citamedica_modalidad", Integer.valueOf(4));
    citamedica.put("citamedica_modalidad_cons", Integer.valueOf(modalidadConsulta));
    citamedica.put("citamedica_origen", Integer.valueOf(1));
    citamedica.put("citamedica_pacod", Integer.valueOf(paCod));
    citamedica.put("citamedica_pagado", Integer.valueOf(1));
    citamedica.put("citamedica_paturno_cod", codTurno);
    citamedica.put("citamedica_persona_cod", Integer.valueOf(perCod));
    citamedica.put("citamedica_telcelular", Mapo.mString(mapIn, "celular"));
    citamedica.put("citamedica_tipo", Integer.valueOf(1));
    citamedica.put("citamedica_tp_pac_med", Integer.valueOf(0));
    citamedica.put("citamedica_tpaciente_cod", Integer.valueOf(tpPacienteAsegurado));
    citamedica.put("citamedica_tpduracion", Integer.valueOf(0));
    citamedica.put("citamedica_usrcreacion", this.requestData.getUsuario());
    citamedica.put("citamedica_usrregistro", this.requestData.getUsuario());
    citamedica.put("cltamedica_req_cambio_mod_cons", Integer.valueOf(0));
    int citaMedicaCod = ((Integer)SqlUtilNew.insert("sch_clinica", "tbl_citamedica", citamedica, cnx)).intValue();
    int condEst = consultarPersonaHisCondicionEstablecimientoFhCita(cnx, perCod, fechaProg);
    int condServ = consultarPersonaHisCondicionEspecialidadYFhCita(cnx, perCod, emCod, fechaProg);
    Map<String, Object> ordatenciondet = new HashMap<>();
    ordatenciondet.put("ordatenciondet_ordatencion_cod", Integer.valueOf(oaCod));
    ordatenciondet.put("ordatenciondet_item", Integer.valueOf(1));
    ordatenciondet.put("ordatenciondet_predocvnt_cod", preventaCod);
    ordatenciondet.put("ordatenciondet_tipodetalle", Integer.valueOf(0));
    ordatenciondet.put("ordatenciondet_tpcondpaciente_est", Integer.valueOf(condEst));
    ordatenciondet.put("ordatenciondet_tpcondpaciente_serv", Integer.valueOf(condServ));
    ordatenciondet.put("ordatenciondet_tpcons", Integer.valueOf(0));
    ordatenciondet.put("ordatenciondet_fcreacion", hoyts);
    ordatenciondet.put("ordatenciondet_ipcreacion", this.requestData.getRemoteAddress());
    ordatenciondet.put("ordatenciondet_usrcreacion", this.requestData.getUsuario());
    SqlUtilNew.insert("sch_clinica", "tbl_ordatenciondet", ordatenciondet, cnx);
    Map<String, Object> ordatencionasegdet = new HashMap<>();
    ordatencionasegdet.put("ordatencionasegdet_ordatencion_cod", Integer.valueOf(oaCod));
    ordatencionasegdet.put("ordatencionasegdet_item", ordatenciondet.get("ordatenciondet_item"));
    ordatencionasegdet.put("ordatencionasegdet_estado", Integer.valueOf(0));
    ordatencionasegdet.put("ordatencionasegdet_coaseguro", Double.valueOf(coaseguro));
    ordatencionasegdet.put("ordatencionasegdet_deducible", Double.valueOf(sitedsDeducibleCambio));
    ordatencionasegdet.put("ordatencionasegdet_montoasegurado", Double.valueOf(totalPagoPaciente));
    ordatencionasegdet.put("ordatencionasegdet_montoaseguradora", Double.valueOf(totalPagar - totalPagoPaciente));
    ordatencionasegdet.put("ordatencionasegdet_montototalneto", Double.valueOf(totalPagar));
    ordatencionasegdet.put("ordatencionasegdet_montototalneto_sindscto", Double.valueOf(totalSinDescuento));
    ordatencionasegdet.put("ordatencionasegdet_fcreacion", hoyts);
    ordatencionasegdet.put("ordatencionasegdet_ipcreacion", this.requestData.getRemoteAddress());
    ordatencionasegdet.put("ordatencionasegdet_usrcreacion", this.requestData.getUsuario());
    SqlUtilNew.insert("sch_clinica", "tbl_ordatencionasegdet", ordatencionasegdet, cnx);
    Map<String, Object> ordatencionamb = new HashMap<>();
    ordatencionamb.put("ordatencionamb_ordatenciondet_cod", Integer.valueOf(oaCod));
    ordatencionamb.put("ordatencionamb_ordatenciondet_item", ordatenciondet.get("ordatenciondet_item"));
    ordatencionamb.put("ordatencionamb_citamedica_cod", Integer.valueOf(citaMedicaCod));
    ordatencionamb.put("ordatencionamb_fcreacion", hoyts);
    ordatencionamb.put("ordatencionamb_ipcreacion", this.requestData.getRemoteAddress());
    ordatencionamb.put("ordatencionamb_usrcreacion", this.requestData.getUsuario());
    SqlUtilNew.insert("sch_clinica", "tbl_ordatencionamb", ordatencionamb, cnx);
    int paramTpClientePaciente = 1;
    int phCodigo = 590789;
    int tipoDocumento = 105;
    int cajaCodigo = 5;
    int tipoEmision = ((Integer)SqlUtilNew.selectValor("sch_clinica", "tbl_caja", cnx, "caja_cod", Integer.valueOf(cajaCodigo), "caja_tp_emision")).intValue();
    int tipoImpresion = 0;
    Map<String, Object> docvntsunat = generateSunatVentaReciboCobertura(cnx, tipoDocumento, cajaCodigo, tipoEmision, 
        tipoImpresion);
    docvntsunat.put("docvntsunat_totalventa", Double.valueOf(totalPagar));
    docvntsunat.put("docvntsunat_totneto", predocvnt.get("predocvnt_totneto"));
    docvntsunat.put("docvntsunat_afecto", predocvntdet.get("predocvntdet_totneto"));
    docvntsunat.put("docvntsunat_no_afecto", Integer.valueOf(0));
    docvntsunat.put("docvntsunat_igv", Double.valueOf(paramIgv));
    docvntsunat.put("docvntsunat_tpcliente", Integer.valueOf(paramTpClientePaciente));
    docvntsunat.put("docvntsunat_predocvnt_cod", preventaCod);
    docvntsunat.put("docvntsunat_condpago_cod", Integer.valueOf(1));
    docvntsunat.put("docvntsunat_personal_cod", Integer.valueOf(phCodigo));
    docvntsunat.put("docvntsunat_iextract", Integer.valueOf(0));
    docvntsunat.put("docvntsunat_tp_fact", Integer.valueOf(0));
    docvntsunat.put("docvntsunat_ticket", Integer.valueOf(0));
    docvntsunat.put("docvntsunat_anulado", Integer.valueOf(0));
    String codTpAtencion = "101100" + emCod + "12";
    docvntsunat.put("docvntsunat_tpdocatencion", null);
    docvntsunat.put("docvntsunat_oa_codigo", Integer.valueOf(oaCod));
    docvntsunat.put("docvntsunat_oa_item", Integer.valueOf(1));
    docvntsunat.put("docvntsunat_cliente_cod", Integer.valueOf(perCod));
    Map<String, Object> cajaturno = obtenerTurno(cnx, hoyts, DateUtil.toStr(hoy, "yyyy-MM-dd"));
    int cajaturnocod = ((Integer)cajaturno.get("caja_turno_cod")).intValue();
    docvntsunat.put("docvntsunat_caja_turno_cod", Integer.valueOf(cajaturnocod));
    docvntsunat.put("docvntsunat_fcreacion", hoyts);
    docvntsunat.put("docvntsunat_femision", hoyts);
    docvntsunat.put("docvntsunat_ipcreacion", this.requestData.getRemoteAddress());
    docvntsunat.put("docvntsunat_usrcreacion", this.requestData.getUsuario());
    SqlUtilNew.insert("sch_clinica", "tbl_docvntsunat", docvntsunat, cnx);
    String ventaSunatCod = (String)docvntsunat.get("docvntsunat_cod");
    System.out.println("ventaSunatCod " + ventaSunatCod);
    String ventasunatserie = (String)docvntsunat.get("docvntsunat_serie");
    String ventasunatnum = (String)docvntsunat.get("docvntsunat_nro");
    Map<String, Object> docvntsunatdet = new HashMap<>();
    docvntsunatdet.put("docvntsunatdet_cod", ventaSunatCod);
    docvntsunatdet.put("docvntsunatdet_item", Integer.valueOf(1));
    docvntsunatdet.put("docvntsunatdet_cantidad", Integer.valueOf(1));
    docvntsunatdet.put("docvntsunatdet_preciouniventa", predocvntdet.get("predocvntdet_preciouniventa"));
    docvntsunatdet.put("docvntsunatdet_preciounineto", predocvntdet.get("predocvntdet_preciounineto"));
    docvntsunatdet.put("docvntsunatdet_totneto", predocvntdet.get("predocvntdet_totneto"));
    docvntsunatdet.put("docvntsunatdet_tpelemento", predocvntdet.get("predocvntdet_tpelemento"));
    docvntsunatdet.put("docvntsunatdet_elemento_cod", predocvntdet.get("predocvntdet_elemento_cod"));
    docvntsunatdet.put("docvntsunatdet_elemento_item", predocvntdet.get("predocvntdet_elemento_item"));
    docvntsunatdet.put("docvntsunatdet_afectoigv", predocvntdet.get("predocvntdet_afectoigv"));
    docvntsunatdet.put("docvntsunatdet_fcreacion", hoyts);
    docvntsunatdet.put("docvntsunatdet_ipcreacion", this.requestData.getRemoteAddress());
    docvntsunatdet.put("docvntsunatdet_usrcreacion", this.requestData.getUsuario());
    SqlUtilNew.insert("sch_clinica", "tbl_docvntsunatdet", docvntsunatdet, cnx);
    String reciboprehonorariocod = "";
    if (((Integer)medicoPa.get("profatencion_generaprehonorario")).intValue() == 1) {
      int sizeOfSerie = 5;
      int sizeOfNumber = 10;
      String rp = (String)medicoPa.get("profatencion_reciboprovnum");
      if (rp != null && rp.length() == sizeOfSerie + sizeOfNumber) {
        String serie = rp.substring(0, sizeOfSerie);
        String number = rp.substring(sizeOfSerie);
        long lastNumber = Long.parseLong(number);
        reciboprehonorariocod = StringDataUtil.completeStringLeft(String.valueOf(lastNumber + 1L), 10, "0");
        reciboprehonorariocod = String.valueOf(serie) + reciboprehonorariocod;
        medicoPa.put("profatencion_reciboprovnum", reciboprehonorariocod);
        medicoPa.put("profatencion_ipcreacion", this.requestData.getRemoteAddress());
        medicoPa.put("profatencion_fcreacion", hoyts);
        medicoPa.put("profatencion_usrcreacion", this.requestData.getUsuario());
        SqlUtilNew.update("sch_clinica", "tbl_profatencion", medicoPa, "profatencion_persona_cod", cnx);
      } else {
        System.out.println("Hema Recibo provisional no encontrado para pa con codigo: " + paCod);
      } 
      double montoSinIgv = ((Double)docvntsunat.get("docvntsunat_totalventa")).doubleValue() / (
        1.0D + ((Double)docvntsunat.get("docvntsunat_igv")).doubleValue());
      double descuento = 0.0D;
      double descuentoOtros = 0.0D;
      double totalVenta = montoSinIgv - descuento;
      ConvenioMontoDto convenioDto = consultarConvenioMontoConsultaParaAsegurado(paCod, totalVenta, emCod, 
          Integer.valueOf(tpPacienteAsegurado), Integer.valueOf(oaCod), Integer.valueOf(1), hoy, modalidadConsulta, cnx, negCod, tarifarioCodigo, tarifarioItem);
      Map<String, Object> profatencionprehonorario = new HashMap<>();
      profatencionprehonorario.put("profatencion_prehonorario_cod", reciboprehonorariocod);
      profatencionprehonorario.put("profatencion_prehonorario_serie", reciboprehonorariocod.substring(0, 5));
      profatencionprehonorario.put("profatencion_prehonorario_nro", reciboprehonorariocod.substring(5));
      profatencionprehonorario.put("profatencion_prehonorario_pacod", Integer.valueOf(paCod));
      profatencionprehonorario.put("profatencion_prehonorario_monto", Double.valueOf(NumberUtil.round(montoSinIgv, 2)));
      profatencionprehonorario.put("profatencion_prehonorario_totalclinica", Double.valueOf(convenioDto.getMontoEmpresa()));
      profatencionprehonorario.put("profatencion_prehonorario_totaldscto", Double.valueOf(descuento));
      profatencionprehonorario.put("profatencion_prehonorario_totalhonorario", Double.valueOf(convenioDto.getMontoPa()));
      profatencionprehonorario.put("profatencion_prehonorario_coseg_porcentaje", Double.valueOf(convenioDto.getPorcentajePa()));
      profatencionprehonorario.put("profatencion_prehonorario_neto", Double.valueOf(convenioDto.getMontoPa() - descuentoOtros));
      profatencionprehonorario.put("profatencion_prehonorario_totalotros", Double.valueOf(descuentoOtros));
      profatencionprehonorario.put("profatencion_prehonorario_totalventa", Double.valueOf(NumberUtil.round(totalVenta, 2)));
      profatencionprehonorario.put("profatencion_prehonorario_tphonorario", Integer.valueOf(3));
      profatencionprehonorario.put("profatencion_prehonorario_oacod", Integer.valueOf(oaCod));
      profatencionprehonorario.put("profatencion_prehonorario_oaitem", Integer.valueOf(1));
      profatencionprehonorario.put("profatencion_prehonorario_estado", Integer.valueOf(1));
      profatencionprehonorario.put("profatencion_prehonorario_vntcod", ventaSunatCod);
      profatencionprehonorario.put("profatencion_prehonorario_emcod", Integer.valueOf(emCod));
      profatencionprehonorario.put("profatencion_prehonorario_paciente_cod", Integer.valueOf(perCod));
      profatencionprehonorario.put("profatencion_prehonorario_tpatencion", Integer.valueOf(tpAtencion));
      profatencionprehonorario.put("profatencion_prehonorario_fregistro", hoyts);
      profatencionprehonorario.put("profatencion_prehonorario_femision", hoyts);
      profatencionprehonorario.put("profatencion_prehonorario_fcreacion", hoyts);
      profatencionprehonorario.put("profatencion_prehonorario_ipcreacion", this.requestData.getRemoteAddress());
      profatencionprehonorario.put("profatencion_prehonorario_usrcreacion", this.requestData.getUsuario());
      profatencionprehonorario.put("profatencion_prehonorario_usrregistro", this.requestData.getUsuario());
      profatencionprehonorario.put("profatencion_prehonorario_pago", Integer.valueOf(0));
      SqlUtilNew.insert("sch_clinica", "tbl_profatencion_prehonorario", profatencionprehonorario, cnx);
    } 
    Map<String, Object> ordatencionhistorial = new HashMap<>();
    ordatencionhistorial.put("ordatencion_historial_docventa_cod", docvntsunat.get("docvntsunat_cod"));
    ordatencionhistorial.put("ordatencion_historial_monto_atencion", docvntsunat.get("docvntsunat_totalventa"));
    ordatencionhistorial.put("ordatencion_historial_estado", Integer.valueOf(0));
    ordatencionhistorial.put("ordatencion_historial_oacod", Integer.valueOf(oaCod));
    ordatencionhistorial.put("ordatencion_historial_tppaciente", ordatencion.get("ordatencion_tpaciente_cod"));
    ordatencionhistorial.put("ordatencion_historial_fcambio", hoyts);
    ordatencionhistorial.put("ordatencion_historial_aseguradora_cod", Integer.valueOf(aseguradoraCod));
    ordatencionhistorial.put("ordatencion_historial_fcreacion", hoyts);
    ordatencionhistorial.put("ordatencion_historial_fmodificacion", new java.sql.Date(hoy.getTime()));
    ordatencionhistorial.put("ordatencion_historial_ipcreacion", this.requestData.getRemoteAddress());
    ordatencionhistorial.put("ordatencion_historial_ipmodificacion", this.requestData.getRemoteAddress());
    ordatencionhistorial.put("ordatencion_historial_usrcreacion", this.requestData.getUsuario());
    ordatencionhistorial.put("ordatencion_historial_usrmodificacion", this.requestData.getUsuario());
    SqlUtilNew.insert("sch_clinica", "tbl_ordatencion_historial", ordatencionhistorial, cnx);
    registrarOaSitedsRespaldo(peticionSited, 
        respuestaSited, respuestaExCarencia, respuestaPreEx, respuestaProcEspecial, respuestaTiEspera, oaCod, 1, 
        codigoCobertura, aseguradoraCod, ruc, empresaRazonSocial, hoy, cnx);
    DatosPasoDatosVPSDto vps = vpsRegistrarOASiteds10(oaCod, 1, citaMedicaCod, emCod, emdsc, paCod, fechaProg, 
        perCod, hccod, 1, medicoNombreCompleto, personaNombreCompleto, usuarioNombreCompleto, preventaCod, 
        aseguradorarazonsoc, maprecintodetdsc, ventaSunatCod, ventasunatserie, ventasunatnum, tipoEmision, 
        reciboprehonorariocod, hoy, cnx);
    System.out.println("VPS CITA V2 " + vps.getDatosCitaMedicaV2());
    String fechahora = DateUtil.toStr(fechaProg, "yyyy-MM-dd HH:mm");
    String fecha = DateUtil.toStr(fechaProg, "yyyy-MM-dd");
    verificarCitaRestricciones(citaMedicaCod, perCod, emCod, paCod, fechahora, fecha, cnx);
    return new AbstractMap.SimpleEntry<>(Integer.valueOf(citaMedicaCod), vps);
  }
  
  public void verificarCitaRestricciones(int citacod, int personacod, int emcod, int pacod, String fechaHora, String fecha, Connection cnx) {
    System.out.println("verificando cita restricciones con citacod " + citacod + ", personacod " + personacod + 
        ", emcod" + emcod + ", pacod" + pacod + ", fechaHora" + fechaHora + ", fecha" + fecha);
    Object[] vals = SqlUtilNew.selectValores("SELECT 1 FROM sch_clinica.tbl_citamedica WHERE citamedica_estado=1 AND citamedica_cod <> ? AND to_char(citamedica_fhcita, 'YYYY-MM-DD HH24:MI')=? AND citamedica_persona_cod=? UNION SELECT 2 FROM sch_clinica.tbl_citamedica WHERE citamedica_estado=1 AND citamedica_cod <> ? AND to_char(citamedica_fhcita, 'YYYY-MM-DD')=? AND citamedica_persona_cod=? AND citamedica_emcod=? UNION SELECT 3 FROM sch_clinica.tbl_citamedica WHERE citamedica_estado=1 AND citamedica_cod <> ? AND to_char(citamedica_fhcita, 'YYYY-MM-DD HH24:MI')=? AND citamedica_emcod=? AND citamedica_pacod=? ", cnx, new Object[] { 
          Integer.valueOf(citacod), fechaHora, 
          Integer.valueOf(personacod), Integer.valueOf(citacod), fecha, Integer.valueOf(personacod), Integer.valueOf(emcod), Integer.valueOf(citacod), fechaHora, Integer.valueOf(emcod), 
          Integer.valueOf(pacod) });
    if (vals != null && vals.length > 0) {
      int codval = ((Integer)vals[0]).intValue();
      if (codval == 1)
        throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "El paciente ya cuenta con una cita a la hora indicada"); 
      if (codval == 2)
        throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "El paciente ya cuenta con una cita en la especialidad y fecha indicadas"); 
      if (codval == 3)
        throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "El doctor ya cuenta con una cita en la hora indicada"); 
    } 
  }
  
//  public void enviarDatosVPS(DatosPasoDatosVPSDto vps, Connection cnx) {
//	    try {
//	    	DatosCitaMedicaDto v2 = vps.getDatosCitaMedicaV2();
//	    	System.out.println("VPS V2: "+v2);
//	    	//public int administrarIUCitaMedica(int tipo, DatosCitaMedicaDto data) {
//	    	Connection cx = DriverManager.getConnection("jdbc:postgresql://200.39.148.200:5432/dbclinica_apps", "emorocco", "emorocco");
//	    	String sql = "INSERT INTO sch_clinica.tbl_citamedica("
//	    			+ "  citamedica_nombres_completos,"
//	    			+ "  citamedica_fhcita,  citamedica_pacod,"
//	    			+ "  citamedica_emcod,  citamedica_fcreacion,"
//	    			+ "  citamedica_usrcreacion,  citamedica_ipcreacion,"
//	    			+ "  citamedica_estado,  citamedica_cm,"
//	    			+ "  citamedica_estado_pago,  citamedica_url_atencion,"
//	    			+ "  citamedica_tipo,  "//citamedica_envio_sms,"
//	    			+ "  citamedica_celular "//  citamedica_rpta_envio_sms"
//	    			+ ") VALUES (  ?,?,?,?,?,?,?,?,?,?,?,?,?);";
//	    	PreparedStatement st = cx.prepareStatement(sql);
//	    	st.setString(1, v2.getNombresCompletos());
//	    	Date f = null;
//	    	f = DateUtil.toDate(v2.getFechaCita(), "yyyy-MM-dd HH:mm");
//	    	Timestamp ts = null;
//	    	ts = new Timestamp(f.getTime());
//	    	st.setTimestamp(2, ts);
//	    	st.setInt(3, v2.getMedicoCodigo());
//	    	st.setInt(4, v2.getEspecialidadCodigo());
//	    	f = DateUtil.toDate(v2.getCreacionFecha(), "yyyy-MM-dd HH:mm");
//	    	ts = new Timestamp(f.getTime());
//	    	st.setTimestamp(5, ts);
//	    	st.setString(6, v2.getCreacionUsuario());
//	    	st.setString(7, v2.getCreacionIp());
//	    	st.setInt(8, v2.getEstado());
//	    	st.setInt(9, v2.getCitaMedicaOrigen());
//	    	st.setInt(10, 1); //v2.getEstadoPago());
//	    	st.setString(11, v2.getUrlAtender());
//	    	st.setInt(12, 0); //v2.getTipo());
//	    	//st.setString(1, v2.getE);
//	    	st.setString(13, v2.getCelular());
//	    	//st.setString(1, v2.getR);
//	    	st.executeUpdate();
//	        cx.close(); 
//	    } catch (Exception ex) {
//	      System.out.println("NEW ATECLI EXCEPTION : " + ex.getClass().getName());
//	      System.out.println("NEW ATECLI EXCEPTION MSG: " + ex.getMessage());
//	      ex.printStackTrace();
//	      throw UtilResponse.rsException(Response.Status.SERVICE_UNAVAILABLE, ex.getMessage());
//	    }
//	    ////////////////////////////////////////
//	    
//	    
//	    System.out.println("Enviando datos a vps - fin");
//	  }
  
//  public void enviarDatosVPSAntiguo(DatosPasoDatosVPSDto vps, Connection cnx) {
  public void enviarDatosVPS(DatosPasoDatosVPSDto vps, Connection cnx) {
    String impresionCobertura100 = "";
    int operacionRespuesta = 0;
    int sitedsRespuesta = 0;
    int prmEnvioVps = Integer.parseInt(consultarParam(cnx, "ENVIO_DATA_VPS"));
    int prmEnvioVpsV2 = Integer.parseInt(consultarParam(cnx, "ENVIO_DATA_VPS_V2"));
    System.out.println("prmEnvioVpsV2 " + prmEnvioVpsV2);
    System.out.println("vps.getDatosCitaMedicaV2() " + vps.getDatosCitaMedicaV2());
    AutorizacionDto dtoDatosAsegurado = null;
    try {
      dtoDatosAsegurado = vps.getDatosAsegurado();
      if (prmEnvioVpsV2 == 1) {
        System.out.println("--Enviando data a VPS");
        ServiceIappV2Service wsVps = new ServiceIappV2Service();
        ServiceIappV2 servicio = wsVps.getServiceIappV2Port();
        servicio.administrarIUCitaMedica(vps.getDatosCitaMedicaV2().getTipoGuardado(), 
            vps.getDatosCitaMedicaV2());
      } 
    } catch (Exception ex) {
      System.out.println("ATECLI EXCEPTION: " + ex.getClass().getName());
      System.out.println("ATECLI EXCEPTION MSG: " + ex.getMessage());
      ex.printStackTrace();
      throw UtilResponse.rsException(Response.Status.SERVICE_UNAVAILABLE, ex.getMessage());
    } 
    System.out.println("Enviando datos a vps - fin");
  }
  
  public DatosPasoDatosVPSDto vpsRegistrarOASiteds10(int oacod, int oaitem, int citacod, int emcod, String emdsc, int pacod, Date fechaCita, int percod, int hcod, int citaestado, String paNombreCompleto, String perNombreCompleto, String usuarioNombreCompleto, String preventacod, String aseguradorarazonsocial, String maparecintodetdsc, String sunatventacod, String sunatventaserie, String sunatventanum, int sunatventatpemision, String reciboprehonorariocod, Date hoy, Connection cnx) {
    DatosPasoDatosVPSDto datos = new DatosPasoDatosVPSDto();
    AutorizacionDto dto = new AutorizacionDto();
    dto.setMsgAdvertencia(null);
    double precioNeto = 0.0D;
    String numeroAutorizacion = "";
    DatosCitaMedicaDtoAnt datosCitaMedica = null;
    DatosCitaMedicaDto datosCitaMedicaV2 = null;
    int prmEnvioVps = Integer.parseInt(consultarParam(cnx, "ENVIO_DATA_VPS"));
    int prmEnvioVpsV2 = Integer.parseInt(consultarParam(cnx, "ENVIO_DATA_VPS_V2"));
      datosCitaMedicaV2 = new DatosCitaMedicaDto();
      datosCitaMedicaV2.setFechaCita(DateUtil.toStr(fechaCita, "yyyy-MM-dd HH:mm"));
      datosCitaMedicaV2.setCitaMedicaOrigen(Integer.valueOf(citacod));
      datosCitaMedicaV2.setEspecialidadCodigo(Integer.valueOf(emcod));
      datosCitaMedicaV2.setEstado(Integer.valueOf(citaestado));
      datosCitaMedicaV2.setMedicoCodigo(Integer.valueOf(pacod));
      datosCitaMedicaV2.setTipoGuardado(0);
      datosCitaMedicaV2.setCreacionFecha(DateUtil.toStr(hoy, "yyyy-MM-dd HH:mm"));
      datosCitaMedicaV2.setCreacionIp(this.requestData.getRemoteAddress());
      datosCitaMedicaV2.setCreacionUsuario(this.requestData.getUsuario());
      datosCitaMedicaV2.setNombresCompletos(perNombreCompleto);
      datosCitaMedicaV2.setEstadoPago(Integer.valueOf(1));
      datosCitaMedicaV2.setUrlAtender("");
    datos.setDatosCitaMedicaV2(datosCitaMedicaV2);  
    dto.setCorrelativo(preventacod);
    dto.setCodOa(oacod);
    dto.setItem(oaitem);
    dto.setImpresionCobertura100("");
    PrintOaCoberturaTotal print = new PrintOaCoberturaTotal();
    int tipoPaciente = 2;
    String dscAseguradora = aseguradorarazonsocial;
    String consultorio = maparecintodetdsc;
    dto.setNumeroVenta(sunatventacod);
    dto.setTpEmision(sunatventatpemision);
    if (dto.getTpEmision() == 0) {
      String impresion = print.generateText(sunatventaserie, 
          sunatventanum, 
          String.valueOf(oacod), String.valueOf(oaitem), DateUtil.toStr(hoy, "yyyy-MM-dd"), 
          usuarioNombreCompleto, 
          String.valueOf(hcod), 
          perNombreCompleto, 
          dscAseguradora, 
          emdsc, 
          paNombreCompleto, 
          DateUtil.toStr(fechaCita, "yyyy-MM-dd"), 
          DateUtil.toStr(fechaCita, "HH:mm"), preventacod, tipoPaciente, consultorio, 0, "");
      dto.setImpresionCobertura100(impresion);
      dto.setReciboProvisional(reciboprehonorariocod);
      if (prmEnvioVps == 1)
        datosCitaMedica.setEstadoPago(1); 
      if (prmEnvioVpsV2 == 1)
        datosCitaMedicaV2.setEstadoPago(Integer.valueOf(1)); 
    } 
    datos.setDatosAsegurado(dto);
    datos.setDatosCitaMedicaV2(datosCitaMedicaV2);
    datos.setDatosCitaMedica(datosCitaMedica);
    return datos;
  }
  
  public static String sInConProc271Detalles = "inConProc271Detalles";
  
  public static String sInConMed271Detalles = "inConMed271Detalles";
  
  private static final String sTblOaasegsitedsobs = "tbl_oaaseg_siteds_obs";
  
  private static final String sOaasegSitedsobsipcreacion = "oaaseg_siteds_obs_ipcreacion";
  
  private static final String sOaasegSitedsobsfechafin = "oaaseg_siteds_obs_fechafin";
  
  private static final String sOaasegSitedsobsoaascod = "oaaseg_siteds_obs_oaas_cod";
  
  private static final String sOaasegSitedsobsdiagnostico = "oaaseg_siteds_obs_diagnostico";
  
  private static final String sOaasegSitedsobscod = "oaaseg_siteds_obs_cod";
  
  private static final String sOaasegSitedsobstpobservacion = "oaaseg_siteds_obs_tpobservacion";
  
  private static final String sOaasegSitedsobsobsfincarencia = "oaaseg_siteds_obs_obs_fincarencia";
  
  private static final String sOaasegSitedsobsfcreacion = "oaaseg_siteds_obs_fcreacion";
  
  private static final String sOaasegSitedsobsusrcreacion = "oaaseg_siteds_obs_usrcreacion";
  
  private static final String sOaasegSitedsobsidentificador = "oaaseg_siteds_obs_identificador";
  
  private static final String sCodigoAsegTpobsPreexistencia = "CODIGO_ASEG_TPOBS_PREEXISTENCIA";
  
  private static final String sCodigoAsegTpobsExclusiones = "CODIGO_ASEG_TPOBS_EXCLUSIONES";
  
  private static final String sCodigoAsegTpobsCarenciaEx = "CODIGO_ASEG_TPOBS_CARENCIA";
  
  private static final String sCoRestriccion = "coRestriccion";
  
  private static final Object sPr = "PR";
  
  private static final Object sEx = "EX";
  
  private static final String sCoSeCIE10 = "coSeCIE10";
  
  private static final String sMoDiagnostico = "moDiagnostico";
  
  private static final String sMsgObsPr = "msgObsPr";
  
  private static final String sIdFuenteEC = "idFuenteEC";
  
  private static final String sDeExCarencia = "deExCarencia";
  
  private static final String sTeMsgExCarencia = "teMsgExCarencia";
  
  private static final String sCoTiEspera = "coTiEspera";
  
  private static final String sDeTiEspera = "deTiEspera";
  
  private static final String sTeMsgTiEspera = "teMsgTiEspera";
  
  private static final String sTblOaasegsitedscopagodif = "tbl_oaaseg_siteds_copagodif";
  
  private static final String sOaasegSitedscopagodifcod = "oaaseg_siteds_copagodif_cod";
  
  private static final String sOaasegSitedscopagodifsexo = "oaaseg_siteds_copagodif_sexo";
  
  private static final String sOaasegSitedscopagodiftiempo = "oaaseg_siteds_copagodif_tiempo";
  
  private static final String sOaasegSitedscopagodiffrecuencia = "oaaseg_siteds_copagodif_frecuencia";
  
  private static final String sOaasegSitedscopagodifprocedimiento = "oaaseg_siteds_copagodif_procedimiento";
  
  private static final String sOaasegSitedscopagodifidentificador = "oaaseg_siteds_copagodif_identificador";
  
  private static final String sOaasegSitedscopagodifipcreacion = "oaaseg_siteds_copagodif_ipcreacion";
  
  private static final String sOaasegSitedscopagodiffcreacion = "oaaseg_siteds_copagodif_fcreacion";
  
  private static final String sOaasegSitedscopagodifusrcreacion = "oaaseg_siteds_copagodif_usrcreacion";
  
  private static final String sOaasegSitedscopagodifcopagovar = "oaaseg_siteds_copagodif_copagovar";
  
  private static final String sOaasegSitedscopagodifcopagofijo = "oaaseg_siteds_copagodif_copagofijo";
  
  private static final String sOaasegSitedscopagodifoaascod = "oaaseg_siteds_copagodif_oaas_cod";
  
  private static final String sImDeducible = "imDeducible";
  
  private static final String sPoCuExDecimal = "poCuExDecimal";
  
  private static final String sNuFrecuencia = "nuFrecuencia";
  
  private static final String sCoProcedimiento = "coProcedimiento";
  
  private static final String sDeProcedimiento = "deProcedimiento";
  
  private static final String sCoSexo = "coSexo";
  
  private static final String selectCodigoSegusPorTarifItem = "SELECT s.segus_cod FROM sch_clinica.tbl_segus s WHERE                         s.segus_tarifariodet_cod = ? AND s.segus_tarifariodet_item = ?";
  
  private static final String sTblSegus = "tbl_segus";
  
  private static final String sSegusCodsegus = "segus_codsegus";
  
  private static final String sSegusDhos = "segus_dhos";
  
  private static final String sSegusEmpresacod = "segus_empresa_cod";
  
  private static final String sSegusTpejecucion = "segus_tpejecucion";
  
  private static final String sSegusUsrcreacion = "segus_usrcreacion";
  
  private static final String sSegusTpequipo = "segus_tpequipo";
  
  private static final String sSegusIpcreacion = "segus_ipcreacion";
  
  private static final String sSegusAyu = "segus_ayu";
  
  private static final String sSegusConveniodefault = "segus_convenio_default";
  
  private static final String sSegusCod = "segus_cod";
  
  private static final String sSegusIntquirurgica = "segus_intquirurgica";
  
  private static final String sSegusNoincluircierre = "segus_no_incluir_cierre";
  
  private static final String sSegusIncluyeporcentaje = "segus_incluye_porcentaje";
  
  private static final String sSegusTarifariodetitem = "segus_tarifariodet_item";
  
  private static final String sSegusAreacod = "segus_area_cod";
  
  private static final String sSegusTarifariodetcod = "segus_tarifariodet_cod";
  
  private static final String sSegusOriginal = "segus_original";
  
  private static final String sSegusEquivalencia = "segus_equivalencia";
  
  private static final String sSegusIns = "segus_ins";
  
  private static final String sSegusIncluyeconsulta = "segus_incluye_consulta";
  
  private static final String sSegusGeneraprehonorario = "segus_genera_prehonorario";
  
  private static final String sSegusFcreacion = "segus_fcreacion";
  
  private static final String selectPaConvenioPorDoctorporfecha = "SELECT p.* FROM sch_clinica.tbl_profatencion_convenio p where  p.profatencion_convenio_pa_cod= ?            and ? >= to_char(p.profatencion_convenio_finicio,'YYYY-MM-DD')             and ? <= to_char(p.profatencion_convenio_ffinal,'YYYY-MM-DD')  ORDER BY p.profatencion_convenio_finicio DESC LIMIT 1";
  
  private static final String sTblProfatencionconvenio = "tbl_profatencion_convenio";
  
  private static final String sProfatencionConveniofregistro = "profatencion_convenio_fregistro";
  
  private static final String sProfatencionConveniopacod = "profatencion_convenio_pa_cod";
  
  private static final String sProfatencionConveniofmodificacion = "profatencion_convenio_fmodificacion";
  
  private static final String sProfatencionConveniovalor2 = "profatencion_convenio_valor2";
  
  private static final String sProfatencionConveniovalor1 = "profatencion_convenio_valor1";
  
  private static final String sProfatencionConveniovalor4 = "profatencion_convenio_valor4";
  
  private static final String sProfatencionConveniovalor3 = "profatencion_convenio_valor3";
  
  private static final String sProfatencionConveniousrmodificacion = "profatencion_convenio_usrmodificacion";
  
  private static final String sProfatencionConveniovalor6 = "profatencion_convenio_valor6";
  
  private static final String sProfatencionConveniovalor61 = "profatencion_convenio_valor61";
  
  private static final String sProfatencionConveniovalor5 = "profatencion_convenio_valor5";
  
  private static final String sProfatencionConveniovalor41 = "profatencion_convenio_valor41";
  
  private static final String sProfatencionConveniovalor21 = "profatencion_convenio_valor21";
  
  private static final String sProfatencionConvenioipmodificacion = "profatencion_convenio_ipmodificacion";
  
  private static final String sProfatencionConvenioporcentajebase = "profatencion_convenio_porcentajebase";
  
  private static final String sProfatencionConveniousrregistro = "profatencion_convenio_usrregistro";
  
  private static final String sProfatencionConvenioffinal = "profatencion_convenio_ffinal";
  
  private static final String sProfatencionConveniocod = "profatencion_convenio_cod";
  
  private static final String sProfatencionConvenioestado = "profatencion_convenio_estado";
  
  private static final String sProfatencionConvenioipregistro = "profatencion_convenio_ipregistro";
  
  private static final String sProfatencionConveniofinicio = "profatencion_convenio_finicio";
  
  private static final String sProfatencionConveniotpvalor4 = "profatencion_convenio_tp_valor4";
  
  private static final String sProfatencionConveniotpvalor5 = "profatencion_convenio_tp_valor5";
  
  private static final String sProfatencionConveniotpvalor6 = "profatencion_convenio_tp_valor6";
  
  private static final String sProfatencionConvenioeventual = "profatencion_convenio_eventual";
  
  private static final String sProfatencionConveniotpvalor1 = "profatencion_convenio_tp_valor1";
  
  private static final String sProfatencionConveniotpvalor2 = "profatencion_convenio_tp_valor2";
  
  private static final String sProfatencionConveniotpvalor3 = "profatencion_convenio_tp_valor3";
  
  private static final String selectConvenioPorConvenioYNegociacionAsegurado = "SELECT n.* FROM sch_clinica.tbl_negociacion_profatencionconvenio n              where n.tbl_negociacion_profatencion_convenio_codconvenio=?              and n.tbl_negociacion_profatencion_convenio_negociacioncod=?              and n.tbl_negociacion_profatencion_convenio_codigotarifario=?  ORDER BY n.tbl_negociacion_profatencion_convenio_negociacioncod";
  
  private static final String sTblNegociacionprofatencionconvenio = "tbl_negociacion_profatencionconvenio";
  
  private static final String sTblNegociacionprofatencionconvenioipregistro = "tbl_negociacion_profatencion_convenio_ipregistro";
  
  private static final String sTblNegociacionprofatencionconveniovalorvirtual = "tbl_negociacion_profatencion_convenio_valor_virtual";
  
  private static final String sTblNegociacionprofatencionconveniocod = "tbl_negociacion_profatencion_convenio_cod";
  
  private static final String sTblNegociacionprofatencionconveniotpvalor = "tbl_negociacion_profatencion_convenio_tpvalor";
  
  private static final String sTblNegociacionprofatencionconveniovalor = "tbl_negociacion_profatencion_convenio_valor";
  
  private static final String sTblNegociacionprofatencionconveniousrmodificacion = "tbl_negociacion_profatencion_convenio_usrmodificacion";
  
  private static final String sTblNegociacionprofatencionconveniousrregistro = "tbl_negociacion_profatencion_convenio_usrregistro";
  
  private static final String sTblNegociacionprofatencionconveniocodconvenio = "tbl_negociacion_profatencion_convenio_codconvenio";
  
  private static final String sTblNegociacionprofatencionconveniofregistro = "tbl_negociacion_profatencion_convenio_fregistro";
  
  private static final String sTblNegociacionprofatencionconveniocodigotarifario = "tbl_negociacion_profatencion_convenio_codigotarifario";
  
  private static final String sTblNegociacionprofatencionconvenioipmodificacion = "tbl_negociacion_profatencion_convenio_ipmodificacion";
  
  private static final String sTblNegociacionprofatencionconvenionegociacioncod = "tbl_negociacion_profatencion_convenio_negociacioncod";
  
  private static final String sTblNegociacionprofatencionconveniofmodificacion = "tbl_negociacion_profatencion_convenio_fmodificacion";
  
  private static final String sTblProfatencionconveniodet = "tbl_profatencion_convenio_det";
  
  private static final String sProfatencionConveniodetfmodificacion = "profatencion_convenio_det_fmodificacion";
  
  private static final String sProfatencionConveniodetipmodificacion = "profatencion_convenio_det_ipmodificacion";
  
  private static final String sProfatencionConveniodetipregistro = "profatencion_convenio_det_ipregistro";
  
  private static final String sProfatencionConveniodetusrregistro = "profatencion_convenio_det_usrregistro";
  
  private static final String sProfatencionConveniodetcod = "profatencion_convenio_det_cod";
  
  private static final String sProfatencionConveniodetitem = "profatencion_convenio_det_item";
  
  private static final String sProfatencionConveniodetfregistro = "profatencion_convenio_det_fregistro";
  
  private static final String sProfatencionCovneniodettpaciente = "profatencion_covnenio_det_tpaciente";
  
  private static final String sProfatencionConveniodetusrmodificacion = "profatencion_convenio_det_usrmodificacion";
  
  private static final String sProfatencionConveniodetcodtarifa = "profatencion_convenio_det_codtarifa";
  
  private static final String sProfatencionConveniodetvalor = "profatencion_convenio_det_valor";
  
  private static final String sProfatencionConveniodetcodigonegociacionprofatencionconvenio = "profatencion_convenio_det_codigonegociacionprofatencionconvenio";
  
  private static final String sProfatencionConveniodettpvalor = "profatencion_convenio_det_tpvalor";
  
  private static final String selectPaConvenioDetPorcodigoNegProfAtencionConvenioYItem = "SELECT p.* FROM sch_clinica.tbl_profatencion_convenio_det p where p.profatencion_convenio_det_cod=?             and p.profatencion_convenio_det_codtarifa= ? and p.profatencion_convenio_det_item= ? ";
  
  private static final String selectPorcClinicaPorPaTarifcodTarifItemTppac = "SELECT convenio_profatencion_porcentaje_clinica FROM sch_clinica.tbl_convenio_profatencion c WHERE c.convenio_profatencion_pacod = ? AND c.convenio_profatencion_tarifario_cod = ? AND c.convenio_profatencion_tarifario_item = ? AND c.convenio_profatencion_tppaciente_cod = ?";
  
  private static final String selectPorcClinicaPredeterminadoPorTarifarioTipo = "SELECT convenio_profatencion_porcentaje_clinica FROM sch_clinica.tbl_convenio_profatencion c WHERE c.convenio_profatencion_pacod = ? AND c.convenio_profatencion_tarifario_cod = ? AND c.convenio_profatencion_tarifario_item IS NULL AND c.convenio_profatencion_tppaciente_cod = ?";
  
  private static final String selectPorcClinicaPorTarifarioItemTppac = "SELECT convenio_porcentaje_clinica FROM sch_clinica.tbl_convenio c WHERE c.convenio_tarifario_cod = ? AND c.convenio_tarifario_item = ? AND c.convenio_tppaciente_cod = ?";
  
  private static final String selectPorcClinicaPorTarifarioTppac = "SELECT convenio_porcentaje_clinica FROM sch_clinica.tbl_convenio c WHERE c.convenio_tarifario_cod = ? AND c.convenio_tarifario_item IS NULL AND c.convenio_tppaciente_cod = ?";
  
  private static final String selectCatGenCodModPagoPorPaCodActivo = "SELECT profatencion_mod_pago_cat_gen_cod FROM sch_clinica.tbl_profatencion_mod_pago p WHERE p.profatencion_mod_pago_pa_cod = ? and p.profatencion_mod_pago_activo=1 ORDER BY p.profatencion_mod_pago_cod DESC LIMIT 1";
  
  private static final String sPrmPorcLiqMedEventuales = "PORCENTAJE_LIQUIDACION_MED_EVENTUALES";
  
  public void registrarOaSitedsRespaldo(Map<String, Object> data, Map<String, Object> respuesta, Map<String, Object> respuestaExCarencia, Map<String, Object> respuestaPreEx, Map<String, Object> respuestaProcEspecial, Map<String, Object> respuestaTiEspera, int oaCodigo, int oaItem, String codigoCobertura, int codAseguradora, String empresaRuc, String empresaRazonSocial, Date hoy, Connection cnx) {
    int tpmoneda = Integer.parseInt(Mapo.mstring(data, "coTiMoneda"));
    Timestamp hoyts = new Timestamp(hoy.getTime());
    boolean monedaLocal = (tpmoneda == 1);
    System.out.println("REGISTRO OA SITEDS RESPALDO:::::");
    Map<String, Object> ordatencionasegsiteds = new HashMap<>();
    ordatencionasegsiteds.put("ordatencionaseg_siteds_cobertura_cod", data.get("nuCobertura"));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_cobertura_cpago_fijo_me", null);
    ordatencionasegsiteds.put("ordatencionaseg_siteds_cobertura_cpago_fijo_ml", null);
    double copagoFijo = Double.parseDouble(data.get("coPagoFijo").toString());
    double copagoVariable = Double.parseDouble(data.get("coPagoVariable").toString());
    if (monedaLocal) {
      ordatencionasegsiteds.put("ordatencionaseg_siteds_cobertura_cpago_fijo_ml", Double.valueOf(copagoFijo));
      ordatencionasegsiteds.put("ordatencionaseg_siteds_titular_moneda", "SOLES");
      ordatencionasegsiteds.put("ordatencionaseg_siteds_cpago_dsc", String.valueOf(copagoFijo) + " SOLES POR CONSULTA");
    } else {
      ordatencionasegsiteds.put("ordatencionaseg_siteds_cobertura_cpago_fijo_me", Double.valueOf(copagoFijo));
      ordatencionasegsiteds.put("ordatencionaseg_siteds_titular_moneda", "DOLARES");
      ordatencionasegsiteds.put("ordatencionaseg_siteds_cpago_dsc", String.valueOf(copagoFijo) + " DOLARES POR CONSULTA");
    } 
    ordatencionasegsiteds.put("ordatencionaseg_siteds_cobertura_cpago_variable", Double.valueOf(copagoVariable));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_cobertura_dsc", data.get("deCobertura"));
    String strFFinCarencia = (String)data.get("feFinCarencia");
    if (strFFinCarencia != null && !strFFinCarencia.toString().isEmpty()) {
      Date ffinCarencia = DateUtil.toDate(strFFinCarencia, "yyyyMMdd");
      ordatencionasegsiteds.put("ordatencionaseg_siteds_cobertura_ffin", 
          new Timestamp(ffinCarencia.getTime()));
    } 
    ordatencionasegsiteds.put("ordatencionaseg_siteds_cobertura_obs", (
        new StringBuilder()).append(data.get("msgObs")).append(" ").append(data.get("msgConEspeciales")).toString());
    ordatencionasegsiteds.put("ordatencionaseg_siteds_cobertura_parentesco", data.get("deCobParentesco"));
    Integer valTpProc = NumberUtil.convertToInteger(data.get("idDeProducto").toString());
    ordatencionasegsiteds.put("ordatencionaseg_siteds_tpcopago_cod", Integer.valueOf((valTpProc != null) ? valTpProc.intValue() : 0));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_cliente_cod", data.get("coAfPaciente"));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_tpproducto_cod", data.get("tiProducto"));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_cobertura_sexo", data.get("genero"));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_estado", data.get("deEsPaciente"));
    String strFIniVigencia = (String)data.get("feIniVigencia");
    if (strFIniVigencia != null && !strFIniVigencia.toString().isEmpty()) {
      Date fIniVigencia = DateUtil.toDate(strFIniVigencia, "yyyyMMdd");
      ordatencionasegsiteds.put("ordatencionaseg_siteds_finicio_vigencia", 
          new Timestamp(fIniVigencia.getTime()));
    } 
    String strFFinVigencia = (String)data.get("feFinVigencia");
    if (strFFinVigencia != null && !strFFinVigencia.toString().isEmpty()) {
      Date fFinVigencia = DateUtil.toDate(strFFinVigencia, "yyyyMMdd");
      ordatencionasegsiteds.put("ordatencionaseg_siteds_ffin_vigencia", 
          new Timestamp(fFinVigencia.getTime()));
    } 
    ordatencionasegsiteds.put("ordatencionaseg_siteds_fultimo_chequeo", null);
    ordatencionasegsiteds.put("ordatencionaseg_siteds_nrocarne", data.get("nuDoPaciente"));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_tpdocautorizacion", "01");
    ordatencionasegsiteds.put("ordatencionaseg_siteds_nro_orden", respuesta.get("nuAutorizacion"));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_tpdocautorizacion2", "99");
    ordatencionasegsiteds.put("ordatencionaseg_siteds_asegurado_obs", data.get("teMsgLibre1"));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_obs_adicional", data.get("teMsgLibre2"));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_oaad_cod", Integer.valueOf(oaCodigo));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_oaad_item", Integer.valueOf(oaItem));
    String tmp = null;
    String nombreCompleto = null;
    nombreCompleto = "";
    tmp = data.get("apPaternoPaciente").toString();
    tmp = (tmp != null) ? (String.valueOf(tmp) + " ") : "";
    nombreCompleto = String.valueOf(nombreCompleto) + tmp;
    tmp = data.get("apMaternoPaciente").toString();
    tmp = (tmp != null) ? tmp : "";
    nombreCompleto = String.valueOf(nombreCompleto) + tmp;
    tmp = data.get("noPaciente").toString();
    tmp = (tmp != null) ? (String.valueOf(tmp) + " ") : "";
    nombreCompleto = String.valueOf(nombreCompleto) + " " + tmp;
    nombreCompleto = nombreCompleto.trim();
    ordatencionasegsiteds.put("ordatencionaseg_siteds_paciente_nombrecomp", nombreCompleto);
    String strFNacimiento = (String)data.get("feNacimiento");
    if (strFNacimiento != null && !strFNacimiento.toString().isEmpty()) {
      Date fNacimiento = DateUtil.toDate(strFNacimiento, "yyyyMMdd");
      ordatencionasegsiteds.put("ordatencionaseg_siteds_paciente_fnacimiento", 
          new java.sql.Date(fNacimiento.getTime()));
    } 
    ordatencionasegsiteds.put("ordatencionaseg_siteds_paciente_sexo", data.get("genero"));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_parentesco", data.get("deParentesco"));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_plan_salud", data.get("dePlanSalud"));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_plan_salud_cod", data.get("nuPlan"));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_cobertura_tpservicio", data.get("deTiServicio"));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_producto_cod", data.get("coProducto"));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_producto_dsc", data.get("deProducto"));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_tpdocidentidad", data.get("tiDoPaciente"));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_nrodocidentidad", data.get("nuDoPaciente"));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_titular_cod", null);
    nombreCompleto = "";
    tmp = data.get("noPaTitular").toString();
    tmp = (tmp != null) ? (String.valueOf(tmp) + " ") : "";
    nombreCompleto = String.valueOf(nombreCompleto) + tmp;
    tmp = data.get("noMaTitular").toString();
    tmp = (tmp != null) ? (String.valueOf(tmp) + " ") : "";
    nombreCompleto = String.valueOf(nombreCompleto) + tmp;
    tmp = data.get("noTitular").toString();
    tmp = (tmp != null) ? (String.valueOf(tmp) + " ") : "";
    nombreCompleto = String.valueOf(nombreCompleto) + " " + tmp;
    nombreCompleto = nombreCompleto.trim().toUpperCase();
    ordatencionasegsiteds.put("ordatencionaseg_siteds_titular_dsc", nombreCompleto);
    ordatencionasegsiteds.put("ordatencionaseg_siteds_titular_empresa", data.get("deEmpresa"));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_titular_empresa_ruc", empresaRuc);
    String strFIngreso = (String)data.get("feIncTitular");
    if (strFIngreso != null && !strFIngreso.toString().isEmpty()) {
      Date fIngreso = DateUtil.toDate(strFIngreso, "yyyyMMdd");
      ordatencionasegsiteds.put("ordatencionaseg_siteds_titular_fingreso", 
          new Timestamp(fIngreso.getTime()));
    } 
    ordatencionasegsiteds.put("ordatencionaseg_siteds_titular_nrocontrato", data.get("nuContratoPaciente"));
    String codigoPoliza = (String)data.get("nuPoliza");
    codigoPoliza = (codigoPoliza != null) ? codigoPoliza : " ";
    ordatencionasegsiteds.put("ordatencionaseg_siteds_titular_nropoliza", codigoPoliza);
    ordatencionasegsiteds.put("ordatencionaseg_siteds_titular_certificado", data.get("nuCertificado"));
    String cotipolizaAfil = (String)data.get("coTiPolizaAfiliacion");
    if (cotipolizaAfil != null && cotipolizaAfil.trim().equals("1")) {
      ordatencionasegsiteds.put("ordatencionaseg_siteds_titular_tppoliza", "REGULAR");
    } else if (cotipolizaAfil != null && cotipolizaAfil.trim().equals("2")) {
      ordatencionasegsiteds.put("ordatencionaseg_siteds_titular_tppoliza", "SCTR");
    } else if (cotipolizaAfil != null && cotipolizaAfil.trim().equals("3")) {
      ordatencionasegsiteds.put("ordatencionaseg_siteds_titular_tppoliza", "POTESTATIVO INDEPENDIENTE");
    } else if (cotipolizaAfil != null && cotipolizaAfil.trim().equals("4")) {
      ordatencionasegsiteds.put("ordatencionaseg_siteds_titular_tppoliza", "SCTR INDEPENDIENTE");
    } else if (cotipolizaAfil != null && cotipolizaAfil.trim().equals("5")) {
      ordatencionasegsiteds.put("ordatencionaseg_siteds_titular_tppoliza", "COMPLEMENTARIO");
    } else if (cotipolizaAfil != null && cotipolizaAfil.trim().equals("6")) {
      ordatencionasegsiteds.put("ordatencionaseg_siteds_titular_tppoliza", "SOAT");
    } else if (cotipolizaAfil != null && cotipolizaAfil.trim().equals("7")) {
      ordatencionasegsiteds.put("ordatencionaseg_siteds_titular_tppoliza", "AFOCAT");
    } else {
      ordatencionasegsiteds.put("ordatencionaseg_siteds_titular_tppoliza", "");
    } 
    ordatencionasegsiteds.put("ordatencionaseg_siteds_version", Integer.valueOf(10));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_titular_tpdoc", data.get("tiDoTitular"));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_titular_numdoc", data.get("nuDoTitular"));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_estado_civil", data.get("esMarital"));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_tipo_plan", data.get("tiPlanSalud"));
    ordatencionasegsiteds.put("ordatencionaseg_siteds_accidente_cod", data.get("nuDecAccidente"));
    String strFAccid = (String)data.get("feOcuAccidente");
    if (strFAccid != null && !strFAccid.toString().isEmpty()) {
      Date fAccid = DateUtil.toDate(strFAccid, "yyyyMMdd");
      ordatencionasegsiteds.put("ordatencionaseg_siteds_accidente_fecha", new java.sql.Date(fAccid.getTime()));
    } 
    String strFAfil = (String)data.get("feAfiliacion");
    if (strFAfil != null && !strFAfil.toString().isEmpty()) {
      Date fAfil = DateUtil.toDate(strFAfil, "yyyyMMdd");
      ordatencionasegsiteds.put("ordatencionaseg_siteds_afiliacion_fecha", new java.sql.Date(fAfil.getTime()));
    } 
    ordatencionasegsiteds.put("ordatencionaseg_siteds_usrcreacion", this.requestData.getUsuario());
    ordatencionasegsiteds.put("ordatencionaseg_siteds_fcreacion", hoyts);
    ordatencionasegsiteds.put("ordatencionaseg_siteds_ipcreacion", this.requestData.getRemoteAddress());
    int oasitedscod = ((Integer)SqlUtilNew.insert("sch_clinica", "tbl_ordatencionaseg_siteds", ordatencionasegsiteds, cnx)).intValue();
    int prmTpPreexistencia = Integer.parseInt(consultarParam(cnx, "CODIGO_ASEG_TPOBS_PREEXISTENCIA"));
    int prmTpExclusion = Integer.parseInt(consultarParam(cnx, "CODIGO_ASEG_TPOBS_EXCLUSIONES"));
    int prmTpCarencia = Integer.parseInt(consultarParam(cnx, "CODIGO_ASEG_TPOBS_CARENCIA"));
    List<Map<String, Object>> lstExCarencia = (respuestaExCarencia.get(sInConProc271Detalles) == null) ? null : 
      (List<Map<String, Object>>)respuestaExCarencia.get(sInConProc271Detalles);
    List<Map<String, Object>> lstPreEx = (respuestaPreEx.get(sInConMed271Detalles) == null) ? null : 
      (List<Map<String, Object>>)respuestaPreEx.get(sInConMed271Detalles);
    List<Map<String, Object>> lstProcEspecial = (respuestaProcEspecial.get(sInConProc271Detalles) == null) ? null : 
      (List<Map<String, Object>>)respuestaProcEspecial.get(sInConProc271Detalles);
    List<Map<String, Object>> lstTiEspera = (respuestaTiEspera.get(sInConProc271Detalles) == null) ? null : 
      (List<Map<String, Object>>)respuestaTiEspera.get(sInConProc271Detalles);
    if (lstPreEx != null && !lstPreEx.isEmpty())
      for (Map<String, Object> map : lstPreEx) {
        String coRestriccion = Mapo.mstring(map, "coRestriccion");
        Map<String, Object> oaasegsitedsobs = new HashMap<>();
        oaasegsitedsobs.put("oaaseg_siteds_obs_oaas_cod", Integer.valueOf(oasitedscod));
        if (coRestriccion.toUpperCase().equals(sPr)) {
          oaasegsitedsobs.put("oaaseg_siteds_obs_tpobservacion", Integer.valueOf(prmTpPreexistencia));
        } else if (coRestriccion.toUpperCase().equals(sEx)) {
          oaasegsitedsobs.put("oaaseg_siteds_obs_tpobservacion", Integer.valueOf(prmTpExclusion));
        } 
        oaasegsitedsobs.put("oaaseg_siteds_obs_identificador", Mapo.mstring(map, "coSeCIE10"));
        oaasegsitedsobs.put("oaaseg_siteds_obs_diagnostico", Mapo.mstring(map, "moDiagnostico"));
        oaasegsitedsobs.put("oaaseg_siteds_obs_obs_fincarencia", Mapo.mString(map, "msgObsPr"));
        oaasegsitedsobs.put("oaaseg_siteds_obs_fcreacion", hoyts);
        oaasegsitedsobs.put("oaaseg_siteds_obs_ipcreacion", this.requestData.getRemoteAddress());
        oaasegsitedsobs.put("oaaseg_siteds_obs_usrcreacion", this.requestData.getUsuario());
        SqlUtilNew.insert("sch_clinica", "tbl_oaaseg_siteds_obs", oaasegsitedsobs, cnx);
      }  
    if (lstExCarencia != null && !lstExCarencia.isEmpty())
      for (Map<String, Object> map : lstExCarencia) {
        Map<String, Object> oaasegsitedsobs = new HashMap<>();
        oaasegsitedsobs.put("oaaseg_siteds_obs_oaas_cod", Integer.valueOf(oasitedscod));
        oaasegsitedsobs.put("oaaseg_siteds_obs_tpobservacion", Integer.valueOf(prmTpCarencia));
        oaasegsitedsobs.put("oaaseg_siteds_obs_identificador", Mapo.mstring(map, "idFuenteEC"));
        oaasegsitedsobs.put("oaaseg_siteds_obs_diagnostico", Mapo.mstring(map, "deExCarencia"));
        oaasegsitedsobs.put("oaaseg_siteds_obs_obs_fincarencia", Mapo.mString(map, "teMsgExCarencia"));
        oaasegsitedsobs.put("oaaseg_siteds_obs_fcreacion", hoyts);
        oaasegsitedsobs.put("oaaseg_siteds_obs_ipcreacion", this.requestData.getRemoteAddress());
        oaasegsitedsobs.put("oaaseg_siteds_obs_usrcreacion", this.requestData.getUsuario());
        oaasegsitedsobs.put("oaaseg_siteds_obs_fechafin", "");
        SqlUtilNew.insert("sch_clinica", "tbl_oaaseg_siteds_obs", oaasegsitedsobs, cnx);
      }  
    if (lstTiEspera != null && !lstTiEspera.isEmpty())
      for (Map<String, Object> map : lstTiEspera) {
        Map<String, Object> oaasegsitedsobs = new HashMap<>();
        oaasegsitedsobs.put("oaaseg_siteds_obs_oaas_cod", Integer.valueOf(oasitedscod));
        oaasegsitedsobs.put("oaaseg_siteds_obs_tpobservacion", Integer.valueOf(7));
        oaasegsitedsobs.put("oaaseg_siteds_obs_identificador", Mapo.mstring(map, "coTiEspera"));
        oaasegsitedsobs.put("oaaseg_siteds_obs_diagnostico", Mapo.mstring(map, "deTiEspera"));
        oaasegsitedsobs.put("oaaseg_siteds_obs_obs_fincarencia", Mapo.mString(map, "teMsgTiEspera"));
        oaasegsitedsobs.put("oaaseg_siteds_obs_fcreacion", hoyts);
        oaasegsitedsobs.put("oaaseg_siteds_obs_ipcreacion", this.requestData.getRemoteAddress());
        oaasegsitedsobs.put("oaaseg_siteds_obs_usrcreacion", this.requestData.getUsuario());
        oaasegsitedsobs.put("oaaseg_siteds_obs_fechafin", Mapo.mString(map, "feFinVigencia"));
        SqlUtilNew.insert("sch_clinica", "tbl_oaaseg_siteds_obs", oaasegsitedsobs, cnx);
      }  
    if (lstProcEspecial != null && !lstProcEspecial.isEmpty())
      for (Map<String, Object> map : lstProcEspecial) {
        Map<String, Object> oaasegsitedscopagodif = new HashMap<>();
        oaasegsitedscopagodif.put("oaaseg_siteds_copagodif_oaas_cod", Integer.valueOf(oasitedscod));
        oaasegsitedscopagodif.put("oaaseg_siteds_copagodif_copagofijo", Mapo.mstring(map, "imDeducible"));
        oaasegsitedscopagodif.put("oaaseg_siteds_copagodif_copagovar", Mapo.mString(map, "poCuExDecimal"));
        oaasegsitedscopagodif.put("oaaseg_siteds_copagodif_frecuencia", Mapo.mString(map, "nuFrecuencia"));
        oaasegsitedscopagodif.put("oaaseg_siteds_copagodif_identificador", Mapo.mString(map, "coProcedimiento"));
        oaasegsitedscopagodif.put("oaaseg_siteds_copagodif_procedimiento", Mapo.mString(map, "deProcedimiento"));
        oaasegsitedscopagodif.put("oaaseg_siteds_copagodif_sexo", Mapo.mString(map, "coSexo"));
        oaasegsitedscopagodif.put("oaaseg_siteds_copagodif_tiempo", Mapo.mString(map, "deTiEspera"));
        oaasegsitedscopagodif.put("oaaseg_siteds_copagodif_fcreacion", hoyts);
        oaasegsitedscopagodif.put("oaaseg_siteds_copagodif_ipcreacion", this.requestData.getRemoteAddress());
        oaasegsitedscopagodif.put("oaaseg_siteds_copagodif_usrcreacion", this.requestData.getUsuario());
        SqlUtilNew.insert("sch_clinica", "tbl_oaaseg_siteds_copagodif", oaasegsitedscopagodif, cnx);
      }  
  }
  
  private String consultarParam(Connection cnx, String sprm) {
    return (String)SqlUtilNew.selectValor("sch_clinica", "tbl_appparametro", cnx, "appparametro_cod", (Object) sprm, 
    		"appparametro_valor");
  }
  
  public FullDataDto buscarPadre(Integer codTarifario, Integer codItem, Connection cnx) {
    String cadena = null;
    String segusCodigo = (String)SqlUtilNew.selectValor("SELECT s.segus_cod FROM sch_clinica.tbl_segus s WHERE                         s.segus_tarifariodet_cod = ? AND s.segus_tarifariodet_item = ?", cnx, 
        new Object[] { codTarifario, codItem });
    if (segusCodigo != null) {
      cadena = segusCodigo;
      boolean key = true;
      while (key) {
        if (cadena.length() != 0) {
          if (cadena.charAt(cadena.length() - 1) != '.') {
            cadena = cadena.substring(0, cadena.length() - 1);
            continue;
          } 
          cadena = cadena.substring(0, cadena.length() - 1);
          key = false;
          continue;
        } 
        key = false;
        cadena = null;
      } 
    } 
    FullDataDto fdto = new FullDataDto();
    if (cadena != null) {
      Map<String, Object> codigoSegus = SqlUtilNew.selectUnico("sch_clinica", "tbl_segus", cnx, "segus_cod", cadena);
      if (codigoSegus != null) {
        fdto = new FullDataDto();
        fdto.setInt1(((Integer)codigoSegus.get("segus_tarifariodet_cod")).intValue());
        fdto.setInt2(((Integer)codigoSegus.get("segus_tarifariodet_item")).intValue());
      } 
    } else {
      fdto = new FullDataDto();
    } 
    return fdto;
  }
  
  public TipoYvalorDto obtenerTipovYValorPorServicioParaAsegurado(Integer paCod, Integer codTarifario, Integer codItem, Integer tipoPaciente, Integer codNegociacion, Date fecha, int tpModalidadCons, Connection cnx) {
    TipoYvalorDto retorno = new TipoYvalorDto();
    if (tipoPaciente.intValue() == 2) {
      String strFecha = DateUtil.toStr(fecha, "yyyy-MM-dd");
      List<Map<String, Object>> lstConvenio = SqlUtilNew.execSelect("SELECT p.* FROM sch_clinica.tbl_profatencion_convenio p where  p.profatencion_convenio_pa_cod= ?            and ? >= to_char(p.profatencion_convenio_finicio,'YYYY-MM-DD')             and ? <= to_char(p.profatencion_convenio_ffinal,'YYYY-MM-DD')  ORDER BY p.profatencion_convenio_finicio DESC LIMIT 1", cnx, 
          new Object[] { paCod, strFecha, strFecha });
      if (lstConvenio != null && !lstConvenio.isEmpty()) {
        Map<String, Object> convenio = lstConvenio.get(0);
        Double valor4 = (Double)convenio.get("profatencion_convenio_valor4");
        Double valor41 = (Double)convenio.get("profatencion_convenio_valor41");
        if (codTarifario.intValue() == 1) {
          retorno.setTipoValor((Integer)convenio.get("profatencion_convenio_tp_valor3"));
          retorno.setValor(((Double)convenio.get("profatencion_convenio_valor3")).doubleValue());
          if (((Integer)convenio.get("profatencion_convenio_tp_valor3")).intValue() == 1) {
            retorno.setPorcentaje(0.0D);
          } else {
            retorno.setPorcentaje(((Double)convenio.get("profatencion_convenio_valor3")).doubleValue());
          } 
        } 
        if (codTarifario.intValue() == 2) {
          retorno.setTipoValor((Integer)convenio.get("profatencion_convenio_tp_valor4"));
          retorno.setValor((
              (tpModalidadCons == 0) ? valor4 : ((valor41 != null && valor41.doubleValue() != 0.0D) ? valor41 : valor4)).doubleValue());
          if (((Integer)convenio.get("profatencion_convenio_tp_valor4")).intValue() == 1) {
            retorno.setPorcentaje(0.0D);
          } else {
            retorno.setPorcentaje(((tpModalidadCons == 0) ? valor4 : (
                (valor41 != null && valor41.doubleValue() != 0.0D) ? valor41 : valor4)).doubleValue());
          } 
        } 
        List<Map<String, Object>> lstNegConvenio = SqlUtilNew.execSelect(
            "SELECT n.* FROM sch_clinica.tbl_negociacion_profatencionconvenio n              where n.tbl_negociacion_profatencion_convenio_codconvenio=?              and n.tbl_negociacion_profatencion_convenio_negociacioncod=?              and n.tbl_negociacion_profatencion_convenio_codigotarifario=?  ORDER BY n.tbl_negociacion_profatencion_convenio_negociacioncod", cnx, 
            new Object[] { convenio.get("profatencion_convenio_cod"), codNegociacion, codTarifario });
        if (lstNegConvenio != null && !lstNegConvenio.isEmpty()) {
          Map<String, Object> negConvenio = lstNegConvenio.get(0);
          Integer tpValor = (Integer)negConvenio.get("tbl_negociacion_profatencion_convenio_tpvalor");
          retorno.setTipoValor(tpValor);
          Double valor = (Double)negConvenio.get("tbl_negociacion_profatencion_convenio_valor");
          Double valorVirtual = (Double)negConvenio.get("tbl_negociacion_profatencion_convenio_valor_virtual");
          retorno.setValor(((tpModalidadCons == 0) ? valor : (
              (valorVirtual != null && valorVirtual.doubleValue() > 0.0D) ? valorVirtual : valor)).doubleValue());
          if (tpValor.intValue() == 1) {
            retorno.setPorcentaje(0.0D);
          } else {
            retorno.setPorcentaje(
                (tpModalidadCons == 0) ? valor.doubleValue() : ((valorVirtual != null) ? valorVirtual.doubleValue() : 0.0D));
          } 
          List<Map<String, Object>> lstConvenioDet = 
            SqlUtilNew.execSelect("SELECT p.* FROM sch_clinica.tbl_profatencion_convenio_det p where p.profatencion_convenio_det_cod=?             and p.profatencion_convenio_det_codtarifa= ? and p.profatencion_convenio_det_item= ? ", cnx, new Object[] { negConvenio.get("tbl_negociacion_profatencion_convenio_cod"), codTarifario, codItem });
          if (lstConvenioDet != null && !lstConvenioDet.isEmpty()) {
            Map<String, Object> negConvenioDet = lstConvenioDet.get(0);
            Integer tpValor2 = (Integer)negConvenioDet.get("profatencion_convenio_det_tpvalor");
            Double valor2 = (Double)negConvenioDet.get("profatencion_convenio_det_valor");
            retorno.setTipoValor(tpValor2);
            retorno.setValor(valor2.doubleValue());
            if (tpValor2.intValue() == 1) {
              retorno.setPorcentaje(0.0D);
            } else {
              retorno.setPorcentaje(valor2.doubleValue());
            } 
          } else {
            FullDataDto dto = buscarPadre(codTarifario, codItem, cnx);
            if (dto != null && dto.getInt1() != 0 && dto.getInt2() != 0) {
              TipoYvalorDto tv = obtenerTipovYValorPorServicioParaAsegurado(paCod, Integer.valueOf(dto.getInt1()), 
                  Integer.valueOf(dto.getInt2()), Integer.valueOf(2), codNegociacion, fecha, tpModalidadCons, cnx);
              if (tv != null) {
                retorno.setTipoValor(tv.getTipoValor());
                retorno.setValor(tv.getValor());
                if (tv.getTipoValor().intValue() == 1) {
                  retorno.setPorcentaje(0.0D);
                } else {
                  retorno.setPorcentaje(tv.getValor());
                } 
              } 
            } 
          } 
        } else {
          System.out.println("sin datos en Negociacion");
          if (codItem.intValue() == 1543) {
            retorno.setTipoValor(Integer.valueOf(2));
            retorno.setValor(70.0D);
            retorno.setPorcentaje(70.0D);
          } 
          if (codItem.intValue() == 2495) {
            retorno.setTipoValor(Integer.valueOf(2));
            retorno.setValor(55.0D);
            retorno.setPorcentaje(55.0D);
          } else {
            FullDataDto dto = buscarPadre(codTarifario, codItem, cnx);
            if (dto != null && dto.getInt1() != 0 && dto.getInt2() != 0) {
              TipoYvalorDto tv = obtenerTipovYValorPorServicioParaAsegurado(paCod, Integer.valueOf(dto.getInt1()), 
                  Integer.valueOf(dto.getInt2()), Integer.valueOf(2), codNegociacion, fecha, tpModalidadCons, cnx);
              retorno.setTipoValor(tv.getTipoValor());
              retorno.setValor(tv.getValor());
              if (tv.getTipoValor().intValue() == 1) {
                retorno.setPorcentaje(0.0D);
              } else {
                retorno.setPorcentaje(tv.getValor());
              } 
            } 
          } 
        } 
      } else {
        System.out.println("sin Convenio Actual");
        retorno.setTipoValor(Integer.valueOf(-1));
        retorno.setValor(-1.0D);
        retorno.setPorcentaje(-1.0D);
      } 
    } 
    return retorno;
  }
  
  protected double calcularPorcentajeEmpresa(int paCodigo, double monto, int tarifarioCodigo, int tarifarioItem, int tipoPaciente, Connection cnx) {
    double porcentajeEmpresa = 100.0D;
    Double porcClinica = (Double)SqlUtilNew.selectValor("SELECT convenio_profatencion_porcentaje_clinica FROM sch_clinica.tbl_convenio_profatencion c WHERE c.convenio_profatencion_pacod = ? AND c.convenio_profatencion_tarifario_cod = ? AND c.convenio_profatencion_tarifario_item = ? AND c.convenio_profatencion_tppaciente_cod = ?", cnx, 
        new Object[] { Integer.valueOf(paCodigo), Integer.valueOf(tarifarioCodigo), Integer.valueOf(tarifarioItem), Integer.valueOf(tipoPaciente) });
    if (porcClinica == null) {
      porcClinica = (Double)SqlUtilNew.selectValor("SELECT convenio_profatencion_porcentaje_clinica FROM sch_clinica.tbl_convenio_profatencion c WHERE c.convenio_profatencion_pacod = ? AND c.convenio_profatencion_tarifario_cod = ? AND c.convenio_profatencion_tarifario_item IS NULL AND c.convenio_profatencion_tppaciente_cod = ?", cnx, 
          new Object[] { Integer.valueOf(paCodigo), Integer.valueOf(tarifarioCodigo), Integer.valueOf(tipoPaciente) });
      if (porcClinica == null) {
        porcClinica = (Double)SqlUtilNew.selectValor("SELECT convenio_porcentaje_clinica FROM sch_clinica.tbl_convenio c WHERE c.convenio_tarifario_cod = ? AND c.convenio_tarifario_item = ? AND c.convenio_tppaciente_cod = ?", cnx, 
            new Object[] { Integer.valueOf(tarifarioCodigo), Integer.valueOf(tarifarioItem), Integer.valueOf(tipoPaciente) });
        if (porcClinica == null) {
          porcClinica = (Double)SqlUtilNew.selectValor("SELECT convenio_porcentaje_clinica FROM sch_clinica.tbl_convenio c WHERE c.convenio_tarifario_cod = ? AND c.convenio_tarifario_item IS NULL AND c.convenio_tppaciente_cod = ?", cnx, 
              new Object[] { Integer.valueOf(tarifarioCodigo), Integer.valueOf(tipoPaciente) });
          if (porcClinica != null)
            porcentajeEmpresa = porcClinica.doubleValue(); 
        } else {
          porcentajeEmpresa = porcClinica.doubleValue();
        } 
      } else {
        porcentajeEmpresa = porcClinica.doubleValue();
      } 
    } else {
      porcentajeEmpresa = porcClinica.doubleValue();
    } 
    return porcentajeEmpresa;
  }
  
  protected ConvenioMontoDto calcularConvenioMontoEmpresa(double monto, double porcentajeEmpresa) {
    ConvenioMontoDto dto = new ConvenioMontoDto();
    double montoClinica = NumberUtil.round(monto * porcentajeEmpresa / 100.0D, 2);
    dto.setMontoEmpresa(montoClinica);
    dto.setMontoPa(monto - montoClinica);
    return dto;
  }
  
  public ConvenioMontoDto consultarConvenioMontoConsulta_OLD(int paCodigo, double monto, int especialidadCodigo, int tipoPaciente, int tarifarioCodigo, int tarifarioItem, Connection cnx) throws ConvenioPreHonorarioException {
    ConvenioMontoDto dto = null;
    double porcentajeEmpresa = calcularPorcentajeEmpresa(paCodigo, monto, tarifarioCodigo, tarifarioItem, 
        tipoPaciente, cnx);
    dto = calcularConvenioMontoEmpresa(monto, porcentajeEmpresa);
    if (dto == null) {
      System.out.println(
          "CODIGO ESPECIALIDAD - Tp. PACIENTE :::::::::::::: " + especialidadCodigo + " - " + tipoPaciente);
      throw new ConvenioPreHonorarioException(
          "No existe convenio registrado para: especialidadCod " + especialidadCodigo);
    } 
    double montoClinica = NumberUtil.round(monto * porcentajeEmpresa / 100.0D, 2);
    dto.setMontoEmpresa(NumberUtil.round(montoClinica, 2));
    dto.setMontoPa(NumberUtil.round(monto - montoClinica, 2));
    dto.setTipoCalculo(1);
    return dto;
  }
  
  public ConvenioMontoDto consultarConvenioMontoConsultaParaAsegurado(int paCodigo, double monto, int especialidadCodigo, Integer tipoPaciente, Integer codOAoOIoEventual, Integer tipoOrden, Date fecha, int tpModalidadCons, Connection cnx, int negociacionCodigo, int tarifarioCodigo, int tarifarioItem) throws ConvenioPreHonorarioException {
    Integer modoPago = (Integer)SqlUtilNew.selectValor("SELECT profatencion_mod_pago_cat_gen_cod FROM sch_clinica.tbl_profatencion_mod_pago p WHERE p.profatencion_mod_pago_pa_cod = ? and p.profatencion_mod_pago_activo=1 ORDER BY p.profatencion_mod_pago_cod DESC LIMIT 1", cnx, 
        new Object[] { Integer.valueOf(paCodigo) });
    if (modoPago != null && (modoPago.intValue() == 876 || modoPago.intValue() == 879 || modoPago.intValue() == 877)) {
      Integer tarifario = Integer.valueOf(tarifarioCodigo);
      Integer item = Integer.valueOf(tarifarioItem);
      Integer negociacion = Integer.valueOf(1);
      TipoYvalorDto tipoYValor = null;
      if (tipoOrden.intValue() == 1)
        negociacion = Integer.valueOf(negociacionCodigo); 
      tipoYValor = obtenerTipovYValorPorServicioParaAsegurado(Integer.valueOf(paCodigo), tarifario, item, tipoPaciente, 
          negociacion, fecha, tpModalidadCons, cnx);
      ConvenioMontoDto dto = null;
      if (tipoYValor.getValor() == -1.0D && tipoYValor.getTipoValor().intValue() == -1 && tipoYValor.getPorcentaje() == -1.0D) {
        System.out.println("<<<<<<<<SIN DATOS DE CONTRATO REGISTRADO>>>>>>>>");
        dto = new ConvenioMontoDto();
        dto.setMontoEmpresa(-1.0D);
        dto.setMontoPa(-1.0D);
        dto.setPorcentajePa(-1.0D);
      } 
      if (tipoYValor.getTipoValor().intValue() == 1) {
        dto = new ConvenioMontoDto();
        dto.setMontoPa(NumberUtil.round(tipoYValor.getValor(), 2));
        dto.setMontoEmpresa(NumberUtil.round(monto - tipoYValor.getValor(), 2));
        dto.setPorcentajePa(0.0D);
      } 
      if (tipoYValor.getTipoValor().intValue() == 2) {
        dto = new ConvenioMontoDto();
        Double val = Double.valueOf(NumberUtil.round(monto * tipoYValor.getValor() / 100.0D, 2));
        dto.setMontoPa(val.doubleValue());
        dto.setMontoEmpresa(NumberUtil.round(monto - val.doubleValue(), 2));
        dto.setPorcentajePa(tipoYValor.getPorcentaje());
      } 
      if (tipoYValor.getTipoValor().intValue() == 3)
        dto = new ConvenioMontoDto(); 
      if (tipoYValor.getValor() < 0.0D && modoPago.intValue() != 877) {
        System.out.println("CODIGO ESPECIALIDAD - Tp. PACIENTE :::::::::::::: " + especialidadCodigo + " - " + 
            tipoPaciente);
        throw new ConvenioPreHonorarioException("No Existe Convenio Registrado Para Medico:" + paCodigo);
      } 
      if (tipoYValor.getValor() < 0.0D && modoPago.intValue() == 877) {
        dto = new ConvenioMontoDto();
        dto.setMontoPa(0.0D);
        dto.setMontoEmpresa(0.0D);
        dto.setPorcentajePa(0.0D);
      } 
      return dto;
    } 
    if (modoPago != null && modoPago.intValue() == 878) {
      ConvenioMontoDto convenioMontoDto = null;
      convenioMontoDto = new ConvenioMontoDto();
      if (tipoPaciente.intValue() == 2) {
        double paramPorcLiqMedEventuales = 
          Double.parseDouble((String)SqlUtilNew.selectValor("sch_clinica", "tbl_appparametro", cnx, "appparametro_cod", 
        		  (Object) "PORCENTAJE_LIQUIDACION_MED_EVENTUALES", "appparametro_valor"));
        convenioMontoDto.setMontoPa(NumberUtil.round(monto * paramPorcLiqMedEventuales / 100.0D, 2));
        convenioMontoDto.setMontoEmpresa(NumberUtil.round(monto - monto * paramPorcLiqMedEventuales / 100.0D, 2));
        convenioMontoDto.setPorcentajePa(paramPorcLiqMedEventuales);
      } 
      return convenioMontoDto;
    } 
    if (modoPago != null && modoPago.intValue() == 877) {
      ConvenioMontoDto convenioMontoDto = null;
      convenioMontoDto = new ConvenioMontoDto();
      convenioMontoDto.setMontoPa(0.0D);
      convenioMontoDto.setMontoEmpresa(0.0D);
      convenioMontoDto.setPorcentajePa(0.0D);
      return convenioMontoDto;
    } 
    if (modoPago != null && modoPago.intValue() == 875) {
      ConvenioMontoDto convenioMontoDto = null;
      System.out.println("Profesional De Atencion No Pertenece a Medicos De Staff   Codigo: " + paCodigo);
      convenioMontoDto = consultarConvenioMontoConsulta_OLD(paCodigo, monto, especialidadCodigo, tipoPaciente.intValue(), 
          tarifarioCodigo, tarifarioItem, cnx);
      if (convenioMontoDto != null)
        return convenioMontoDto; 
      convenioMontoDto = new ConvenioMontoDto();
      convenioMontoDto.setMontoPa(0.0D);
      convenioMontoDto.setMontoEmpresa(0.0D);
      convenioMontoDto.setPorcentajePa(0.0D);
      return convenioMontoDto;
    } 
    ConvenioMontoDto dto2 = null;
    dto2 = new ConvenioMontoDto();
    dto2.setMontoPa(0.0D);
    dto2.setMontoEmpresa(0.0D);
    dto2.setPorcentajePa(0.0D);
    return dto2;
  }
  
  private static String selectFechaPorPersonaYFechaCitaEfectiva = "select cm.citamedica_fhcita from sch_clinica.tbl_citamedica cm    inner join sch_clinica.tbl_ordatencionamb oa_amb on    (cm.citamedica_cod = oa_amb.ordatencionamb_citamedica_cod)    inner join sch_clinica.tbl_ordatenciondet oad on    (oa_amb.ordatencionamb_ordatenciondet_cod = oad.ordatenciondet_ordatencion_cod and     oa_amb.ordatencionamb_ordatenciondet_item = oad.ordatenciondet_item)    inner join sch_clinica.tbl_predocvnt pdv on    (oad.ordatenciondet_predocvnt_cod = pdv.predocvnt_cod and     pdv.predocvnt_estado <> 0 and pdv.predocvnt_estado <> 3) where cm.citamedica_estado = 1 and    cm.citamedica_persona_cod = ? and cm.citamedica_fhcita < ? order by cm.citamedica_fhcita desc limit 1";
  
  private static String selectFechaEmPorPacienteYFhCitaEfectiva = "SELECT e.emergencia_consulta_fcreacion FROM sch_clinica.tbl_emergencia_consulta e    inner join sch_clinica.tbl_ordatencion o on    (e.emergencia_consulta_oacod = o.ordatencion_cod)    inner join sch_clinica.tbl_ordatenciondet oad on    (e.emergencia_consulta_oacod = oad.ordatenciondet_ordatencion_cod and     e.emergencia_consulta_oaitem = oad.ordatenciondet_item)    inner join sch_clinica.tbl_predocvnt pdv on    (oad.ordatenciondet_predocvnt_cod = pdv.predocvnt_cod and     pdv.predocvnt_estado <> 0 and pdv.predocvnt_estado <> 3) WHERE e.emergencia_consulta_estado <> 2     AND o.ordatencion_paciente_cod = ?    AND e.emergencia_consulta_fcreacion < ? ORDER BY e.emergencia_consulta_fcreacion DESC LIMIT 1";
  
  private static final String selectFechaAperturaHstPorPersona = "SELECT h.hstclinica_fapertura FROM sch_clinica.tbl_hstclinica h \tINNER JOIN sch_clinica.tbl_paciente p ON p.paciente_hstclinica_cod=h.hstclinica_cod \tWHERE p.paciente_cod=?";
  
  public int consultarPersonaHisCondicionEstablecimientoFhCita(Connection cnx, int personaCodigo, Date fhCita) {
    Date hoy = new Date();
    int condicion = 1;
    Date fechaUltimoCita = (Date)SqlUtilNew.selectValor(selectFechaPorPersonaYFechaCitaEfectiva, cnx, 
        new Object[] { Integer.valueOf(personaCodigo), new AbstractMap.SimpleEntry<>(fhCita, Integer.valueOf(93)) });
    Date fechaUltimoEmergencia = (Date)SqlUtilNew.selectValor(selectFechaEmPorPacienteYFhCitaEfectiva, cnx, 
        new Object[] { Integer.valueOf(personaCodigo), new AbstractMap.SimpleEntry<>(fhCita, Integer.valueOf(93)) });
    Date ultimo = (fechaUltimoCita == null) ? null : fechaUltimoCita;
    if (fechaUltimoEmergencia != null)
      if (ultimo == null) {
        ultimo = fechaUltimoEmergencia;
      } else {
        ultimo = ultimo.after(fechaUltimoEmergencia) ? ultimo : fechaUltimoEmergencia;
      }  
    Timestamp tsApertura = (Timestamp)SqlUtilNew.selectValor("SELECT h.hstclinica_fapertura FROM sch_clinica.tbl_hstclinica h \tINNER JOIN sch_clinica.tbl_paciente p ON p.paciente_hstclinica_cod=h.hstclinica_cod \tWHERE p.paciente_cod=?", cnx, 
        new Object[] { Integer.valueOf(personaCodigo) });
    Date fechaApertura = new Date(tsApertura.getTime());
    if (ultimo == null && DateUtil.toStr(fechaApertura, "yyyy").equals(DateUtil.toStr(fhCita, "yyyy"))) {
      condicion = 1;
    } else if (ultimo != null && DateUtil.toStr(ultimo, "yyyy").equals(DateUtil.toStr(fhCita, "yyyy"))) {
      condicion = 2;
    } else {
      condicion = 3;
    } 
    return condicion;
  }
  
  String selectFechaEmPorPacienteFhCitaEfectivaEm = "SELECT e.emergencia_consulta_fcreacion FROM \tsch_clinica.tbl_emergencia_consulta e    inner join sch_clinica.tbl_ordatencion o on    (e.emergencia_consulta_oacod = o.ordatencion_cod)    inner join sch_clinica.tbl_ordatenciondet oad on    (e.emergencia_consulta_oacod = oad.ordatenciondet_ordatencion_cod and     e.emergencia_consulta_oaitem = oad.ordatenciondet_item)    inner join sch_clinica.tbl_predocvnt pdv on    (oad.ordatenciondet_predocvnt_cod = pdv.predocvnt_cod and     pdv.predocvnt_estado <> 0 and pdv.predocvnt_estado <> 3) WHERE e.emergencia_consulta_estado <> 2     AND o.ordatencion_paciente_cod = ?     AND e.emergencia_consulta_fcreacion < ?     AND e.emergencia_consulta_emcod = ? ORDER BY e.emergencia_consulta_fcreacion DESC LIMIT 1";
  
  String selectFechaPorPersonaFechaCitaEfectivaEm = "select cm.citamedica_fhcita from sch_clinica.tbl_citamedica cm    inner join sch_clinica.tbl_ordatencionamb oa_amb on    (cm.citamedica_cod = oa_amb.ordatencionamb_citamedica_cod)    inner join sch_clinica.tbl_ordatenciondet oad on    (oa_amb.ordatencionamb_ordatenciondet_cod = oad.ordatenciondet_ordatencion_cod and     oa_amb.ordatencionamb_ordatenciondet_item = oad.ordatenciondet_item)    inner join sch_clinica.tbl_predocvnt pdv on    (oad.ordatenciondet_predocvnt_cod = pdv.predocvnt_cod and     pdv.predocvnt_estado <> 0 and pdv.predocvnt_estado <> 3) where cm.citamedica_estado = 1 and    cm.citamedica_persona_cod = ? and     cm.citamedica_fhcita < ? and cm.citamedica_emcod = ? order by cm.citamedica_fhcita desc LIMIT 1";
  
  private static final String sTblTarifariodet = "tbl_tarifariodet";
  
  private static final String sTarifariodetDsc = "tarifariodet_dsc";
  
  private static final String sTarifariodetItem = "tarifariodet_item";
  
  private static final String sTarifariodetSepsrubrocod = "tarifariodet_sepsrubro_cod";
  
  private static final String sTarifariodetDsctostock = "tarifariodet_dscto_stock";
  
  private static final String sTarifariodetArea = "tarifariodet_area";
  
  private static final String sTarifariodetUni = "tarifariodet_uni";
  
  private static final String sTarifariodetCataux = "tarifariodet_cat_aux";
  
  private static final String sTarifariodetGrupocntcod = "tarifariodet_grupocnt_cod";
  
  private static final String sTarifariodetCoracle17 = "tarifariodet_coracle17";
  
  private static final String sTarifariodetCodunspsc = "tarifariodet_cod_unspsc";
  
  private static final String sTarifariodetPrc = "tarifariodet_prc";
  
  private static final String sTarifariodetAfectoigv = "tarifariodet_afectoigv";
  
  private static final String sTarifariodetTipo = "tarifariodet_tipo";
  
  private static final String sTarifariodetS8oracle = "tarifariodet_s8oracle";
  
  private static final String sTarifariodetRpt = "tarifariodet_rpt";
  
  private static final String sTarifariodetProductocodigo = "tarifariodet_producto_codigo";
  
  private static final String sTarifariodetCod = "tarifariodet_cod";
  
  private static final String sTarifariodetEstado = "tarifariodet_estado";
  
  private static final String sTblNegociacionprecio = "tbl_negociacionprecio";
  
  private static final String sNegociacionprecioTpfinanciador = "negociacionprecio_tpfinanciador";
  
  private static final String sNegociacionprecioIpcreacion = "negociacionprecio_ipcreacion";
  
  private static final String sNegociacionprecioMpcod = "negociacionprecio_mpcod";
  
  private static final String sNegociacionprecioHoracle = "negociacionprecio_horacle";
  
  private static final String sNegociacionprecioTpffac = "negociacionprecio_tpffac";
  
  private static final String sNegociacionprecioCod = "negociacionprecio_cod";
  
  private static final String sNegociacionprecioFfacturacion = "negociacionprecio_ffacturacion";
  
  private static final String sNegociacionprecioPagomeddiario = "negociacionprecio_pago_med_diario";
  
  private static final String sNegociacionprecioIse = "negociacionprecio_ise";
  
  private static final String sNegociacionprecioUsrcreacion = "negociacionprecio_usrcreacion";
  
  private static final String sNegociacionprecioFeecovid19hospitalizacion = "negociacionprecio_fee_covid19_hospitalizacion";
  
  private static final String sNegociacionprecioComisiontarjconsulta = "negociacionprecio_comision_tarj_consulta";
  
  private static final String sNegociacionprecioAseguradoracod = "negociacionprecio_aseguradora_cod";
  
  private static final String sNegociacionprecioFeecovid19quirofano = "negociacionprecio_fee_covid19_quirofano";
  
  private static final String sNegociacionprecioViginicio = "negociacionprecio_viginicio";
  
  private static final String sNegociacionprecioTipo = "negociacionprecio_tipo";
  
  private static final String sNegociacionprecioFactorcod = "negociacionprecio_factor_cod";
  
  private static final String sNegociacionprecioDescuento = "negociacionprecio_descuento";
  
  private static final String sNegociacionprecioTpacientecod = "negociacionprecio_tpaciente_cod";
  
  private static final String sNegociacionprecioFactautomatica = "negociacionprecio_fact_automatica";
  
  private static final String sNegociacionprecioFcreacion = "negociacionprecio_fcreacion";
  
  private static final String sNegociacionprecioPolizaplancodigo = "negociacionprecio_poliza_plan_codigo";
  
  private static final String sNegociacionprecioFacttitulogratuito = "negociacionprecio_fact_titulo_gratuito";
  
  private static final String sNegociacionprecioPerpago = "negociacionprecio_perpago";
  
  private static final String sNegociacionprecioInteres = "negociacionprecio_interes";
  
  private static final String sNegociacionprecioObligfirma = "negociacionprecio_oblig_firma";
  
  private static final String sNegociacionprecioEstado = "negociacionprecio_estado";
  
  private static final String sNegociacionprecioVigfin = "negociacionprecio_vigfin";
  
  private static final String sNegociacionprecioTpdetalle = "negociacionprecio_tpdetalle";
  
  private static final String sNegociacionprecioDsc = "negociacionprecio_dsc";
  
  private static final String sTblNegociacionpreciodet = "tbl_negociacionpreciodet";
  
  private static final String sNegociacionpreciodetPreciovirtual = "negociacionpreciodet_precio_virtual";
  
  private static final String sNegociacionpreciodetTcod = "negociacionpreciodet_tcod";
  
  private static final String sNegociacionpreciodetDscto = "negociacionpreciodet_dscto";
  
  private static final String sNegociacionpreciodetIpcreacion = "negociacionpreciodet_ipcreacion";
  
  private static final String sNegociacionpreciodetInafectocoaseguro = "negociacionpreciodet_inafecto_coaseguro";
  
  private static final String sNegociacionpreciodetUsrcreacion = "negociacionpreciodet_usrcreacion";
  
  private static final String sNegociacionpreciodetPfijo = "negociacionpreciodet_pfijo";
  
  private static final String sNegociacionpreciodetFcreacion = "negociacionpreciodet_fcreacion";
  
  private static final String sNegociacionpreciodetTditem = "negociacionpreciodet_tditem";
  
  private static final String sNegociacionpreciodetNcod = "negociacionpreciodet_ncod";
  
  private static final String sNegociacionpreciodetTpmov = "negociacionpreciodet_tpmov";
  
  private static final String sTblNegociacionpreciotarifario = "tbl_negociacionprecio_tarifario";
  
  private static final String sNegociacionprecioTarifariousrcreacion = "negociacionprecio_tarifario_usrcreacion";
  
  private static final String sNegociacionprecioTarifarioncod = "negociacionprecio_tarifario_ncod";
  
  private static final String sNegociacionprecioTarifariofcreacion = "negociacionprecio_tarifario_fcreacion";
  
  private static final String sNegociacionprecioTarifarioipcreacion = "negociacionprecio_tarifario_ipcreacion";
  
  private static final String sNegociacionprecioTarifariolstpreciocod = "negociacionprecio_tarifario_lstprecio_cod";
  
  private static final String sNegociacionprecioTarifariodsct = "negociacionprecio_tarifario_dsct";
  
  private static final String sNegociacionprecioTarifariotcod = "negociacionprecio_tarifario_tcod";
  
  private static final String sNegociacionprecioTarifarionodsctogenericos = "negociacionprecio_tarifario_no_dscto_genericos";
  
  private static final String sNegociacionprecioTarifariopreciovirtual = "negociacionprecio_tarifario_precio_virtual";
  
  private static final String selectVentaSunatPorCajaTpdoc = "SELECT  DOCVNTSUNATMANT_COD, DOCVNTSUNATMANT_SERIE,  DOCVNTSUNATMANT_NUMERO, DOCVNTSUNATMANT_TP_EMISION FROM SCH_CLINICA.TBL_DOCVNTSUNATMANT WHERE DOCVNTSUNATMANT_CAJA = ? AND DOCVNTSUNATMANT_TPDOC = ?";
  
  private static final String sTblDocvntsunatmant = "tbl_docvntsunatmant";
  
  private static final String sDocvntsunatmantNumero = "docvntsunatmant_numero";
  
  private static final String sDocvntsunatmantCod = "docvntsunatmant_cod";
  
  private static final String sDocvntsunatmantSerie = "docvntsunatmant_serie";
  
  private static final String sDocvntsunatmantTpimpresion = "docvntsunatmant_tp_impresion";
  
  private static final String sDocvntsunatmantCaja = "docvntsunatmant_caja";
  
  private static final String sDocvntsunatmantIpcreacion = "docvntsunatmant_ipcreacion";
  
  private static final String sDocvntsunatmantEquiponserie = "docvntsunatmant_equipo_nserie";
  
  private static final String sDocvntsunatmantFcreacion = "docvntsunatmant_fcreacion";
  
  private static final String sDocvntsunatmantEstablecimientocod = "docvntsunatmant_establecimientocod";
  
  private static final String sDocvntsunatmantUsrcreacion = "docvntsunatmant_usrcreacion";
  
  private static final String sDocvntsunatmantHoracle = "docvntsunatmant_horacle";
  
  private static final String sDocvntsunatmantTpdoc = "docvntsunatmant_tpdoc";
  
  private static final String sDocvntsunatmantTpemision = "docvntsunatmant_tp_emision";
  
  private static final String sTblCajaturno = "tbl_caja_turno";
  
  private static final String sCajaTurnocajacod = "caja_turno_caja_cod";
  
  private static final String sCajaTurnofinicio = "caja_turno_finicio";
  
  private static final String sCajaTurnovalctb = "caja_turno_val_ctb";
  
  private static final String sCajaTurnomtoinicial = "caja_turno_mtoinicial";
  
  private static final String sCajaTurnoestado = "caja_turno_estado";
  
  private static final String sCajaTurnoperhiscod = "caja_turno_perhis_cod";
  
  private static final String sCajaTurnofregistro = "caja_turno_fregistro";
  
  private static final String sCajaTurnoprueba = "caja_turno_prueba";
  
  private static final String sCajaTurnocod = "caja_turno_cod";
  
  private static final String sCajaTurnoffin = "caja_turno_ffin";
  
  private static final String sCajaTurnofcreacion = "caja_turno_fcreacion";
  
  private static final String sCajaTurnousrcreacion = "caja_turno_usrcreacion";
  
  private static final String sCajaTurnomtofinal = "caja_turno_mtofinal";
  
  private static final String sCajaTurnoipcreacion = "caja_turno_ipcreacion";
  
  private static final String sCajaTurnotpusuario = "caja_turno_tpusuario";
  
  private static final String selectUltimoCajaTurnoPorTpPersonaCaja = "SELECT * FROM sch_clinica.tbl_caja_turno where caja_turno_tpusuario=? AND caja_turno_perhis_cod=? AND caja_turno_caja_cod=? ORDER BY caja_turno_cod DESC LIMIT 1";
  
  public int consultarPersonaHisCondicionEspecialidadYFhCita(Connection cnx, int personaCodigo, int especialidadCodigo, Date fhCita) {
    Date hoy = new Date();
    int condicion = 1;
    Date fechaUltimoCita = (Date)SqlUtilNew.selectValor(this.selectFechaPorPersonaFechaCitaEfectivaEm, cnx, new Object[] { Integer.valueOf(personaCodigo), new AbstractMap.SimpleEntry<>(fhCita, Integer.valueOf(93)), Integer.valueOf(especialidadCodigo) });
    Date fechaUltimoEmergencia = (Date)SqlUtilNew.selectValor(this.selectFechaEmPorPacienteFhCitaEfectivaEm, cnx, 
        new Object[] { Integer.valueOf(personaCodigo), new AbstractMap.SimpleEntry<>(fhCita, Integer.valueOf(93)), 
          Integer.valueOf(especialidadCodigo) });
    Date ultimo = (fechaUltimoCita == null) ? null : fechaUltimoCita;
    if (fechaUltimoEmergencia != null)
      if (ultimo == null) {
        ultimo = fechaUltimoEmergencia;
      } else {
        ultimo = ultimo.after(fechaUltimoEmergencia) ? ultimo : fechaUltimoEmergencia;
      }  
    Timestamp tsApertura = (Timestamp)SqlUtilNew.selectValor("SELECT h.hstclinica_fapertura FROM sch_clinica.tbl_hstclinica h \tINNER JOIN sch_clinica.tbl_paciente p ON p.paciente_hstclinica_cod=h.hstclinica_cod \tWHERE p.paciente_cod=?", cnx, 
        new Object[] { Integer.valueOf(personaCodigo) });
    Date fechaApertura = new Date(tsApertura.getTime());
    if (ultimo == null) {
      condicion = 1;
    } else if (ultimo != null && DateUtil.toStr(ultimo, "yyyy").equals(DateUtil.toStr(fhCita, "yyyy"))) {
      condicion = 2;
    } else {
      condicion = 3;
    } 
    return condicion;
  }
  
  public PrecioDto consultarPrecioTdNoProcedimiento(Connection cnx, int negociacionCodigo, int tarifarioCodigo, int tarifarioItem) {
    double precio = 0.0D;
    PrecioDto dto = new PrecioDto();
    Map<String, Object> tarifarioDet = null;
    tarifarioDet = SqlUtilNew.selectUnico("sch_clinica", "tbl_tarifariodet", cnx, "tarifariodet_cod", Integer.valueOf(tarifarioCodigo), 
        "tarifariodet_item", Integer.valueOf(tarifarioItem));
    Map<String, Object> negociacion = null;
    Map<String, Object> npt = null;
    Map<String, Object> npd = null;
    try {
      double descuento = 0.0D;
      precio = ((Double)tarifarioDet.get("tarifariodet_prc")).doubleValue();
      negociacion = SqlUtilNew.selectUnico("sch_clinica", "tbl_negociacionprecio", cnx, "negociacionprecio_cod", 
          Integer.valueOf(negociacionCodigo));
      npt = SqlUtilNew.selectUnico("sch_clinica", "tbl_negociacionprecio_tarifario", cnx, "negociacionprecio_tarifario_ncod", 
          Integer.valueOf(negociacionCodigo), "negociacionprecio_tarifario_tcod", Integer.valueOf(tarifarioCodigo));
      double descuentoTarifario = ((Double)npt.get("negociacionprecio_tarifario_dsct")).doubleValue();
      if (npt != null) {
        npd = SqlUtilNew.selectUnico("sch_clinica", "tbl_negociacionpreciodet", cnx, "negociacionpreciodet_ncod", 
            Integer.valueOf(negociacionCodigo), "negociacionpreciodet_tcod", Integer.valueOf(tarifarioCodigo), "negociacionpreciodet_tditem", 
            Integer.valueOf(tarifarioItem));
        if (npd != null) {
          descuento = ((Double)npd.get("negociacionpreciodet_dscto")).doubleValue();
          if (descuento == 0.0D)
            descuento = descuentoTarifario; 
          Integer inafectoCoaseguro = (Integer)npd.get("negociacionpreciodet_inafecto_coaseguro");
          Double precioVirtual = (Double)npd.get("negociacionpreciodet_precio_virtual");
          dto.setInafectoCoaseguro((inafectoCoaseguro != null && inafectoCoaseguro.intValue() == 1));
          dto.setPrecioVirtual((precioVirtual != null) ? precioVirtual.doubleValue() : 0.0D);
        } else {
          descuento = descuentoTarifario;
        } 
        Double precioVirtualTarifario = (Double)npt.get("negociacionprecio_tarifario_precio_virtual");
        dto.setPrecioVirtual((dto.getPrecioVirtual() == 0.0D) ? (
            (precioVirtualTarifario != null) ? precioVirtualTarifario.doubleValue() : 0.0D) : 
            dto.getPrecioVirtual());
      } 
      dto.setAfectoIgv((((Integer)tarifarioDet.get("tarifariodet_afectoigv")).intValue() == 1));
      dto.setPrecioNegociado(precio);
      dto.setPrecioNegociadoConDescuento(precio - precio * descuento / 100.0D);
      dto.setPorcentajeDescuento(descuento);
    } catch (Exception e) {
      System.out.println("PRECIO UTIL NO PUEDE CALCULARSE PARA TDNOPROCEDIMIENTO- negociacion: " + 
          negociacionCodigo + ", npTarifario: " + tarifarioCodigo + ", tDetalle: " + tarifarioItem + 
          ", excMessage: " + e.getMessage() + ", excClass: " + e.getClass().getName());
    } 
    return dto;
  }
  
  public static double redondear(double value, int decimals) {
    double miles = 1.0D;
    String format = null;
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < decimals; i++) {
      miles *= 10.0D;
      sb.append("#");
    } 
    format = (sb.length() == 0) ? "" : sb.toString();
    DecimalFormat dfo = new DecimalFormat("#." + format);
    String valFormatted = dfo.format(value * miles);
    valFormatted = valFormatted.replaceAll(",", ".");
    return Math.round(Double.parseDouble(valFormatted)) / miles;
  }
  
  public Map<String, Object> generateSunatVentaReciboCobertura(Connection cnx, int tipoDocumento, int cajaCodigo, int tpEmision, int tpImpresion) {
    System.out.println("--> generateSunatVenta, tipoDocumento: " + tipoDocumento + ", cajaCodigo: " + cajaCodigo + 
        ", tpEmision: " + tpEmision + ", tpImpresion: " + tpImpresion);
    Map<String, Object> mapVenta = null;
    Object[] arrObj = SqlUtilNew.selectValores("SELECT  DOCVNTSUNATMANT_COD, DOCVNTSUNATMANT_SERIE,  DOCVNTSUNATMANT_NUMERO, DOCVNTSUNATMANT_TP_EMISION FROM SCH_CLINICA.TBL_DOCVNTSUNATMANT WHERE DOCVNTSUNATMANT_CAJA = ? AND DOCVNTSUNATMANT_TPDOC = ?", cnx, 
        new Object[] { Integer.valueOf(cajaCodigo), Integer.valueOf(tipoDocumento) });
    if (arrObj != null) {
      String codigo = null;
      String strTipoDoc = String.valueOf(tipoDocumento);
      strTipoDoc = StringDataUtil.completeStringLeft(strTipoDoc, 3, "0");
      int mantenimientoCodigo = Integer.parseInt(String.valueOf(arrObj[0]));
      String strSerie = (String)arrObj[1];
      int nNumero = Integer.parseInt((String)arrObj[2]);
      nNumero++;
      String strNumero = String.valueOf(nNumero);
      strNumero = StringDataUtil.completeStringLeft(strNumero, 10, "0");
      codigo = String.valueOf(strTipoDoc) + strSerie + strNumero;
      mapVenta = new HashMap<>();
      mapVenta.put("docvntsunat_cod", codigo);
      mapVenta.put("docvntsunat_tpdoc", Integer.valueOf(tipoDocumento));
      mapVenta.put("docvntsunat_serie", strSerie);
      mapVenta.put("docvntsunat_nro", strNumero);
      mapVenta.put("docvntsunat_tpref", Integer.valueOf(0));
      mapVenta.put("docvntsunat_tp_emision", Integer.valueOf(tpEmision));
      mapVenta.put("docvntsunat_cod", codigo);
      SqlUtilNew.update("sch_clinica", "tbl_docvntsunatmant", "docvntsunatmant_cod", Integer.valueOf(mantenimientoCodigo), 
          "docvntsunatmant_numero", strNumero, cnx);
    } else {
      System.out.println("CAJA: No se tiene el tipo de documento asignado a la caja");
    } 
    return mapVenta;
  }
  
  public Map<String, Object> obtenerTurno(Connection cnx, Timestamp hoyts, String hoyfecha) {
    int personalcod = 887872;
    int cajacod = 94;
    Map<String, Object> cajaturno = SqlUtilNew.execSelectUnico("SELECT * FROM sch_clinica.tbl_caja_turno where caja_turno_tpusuario=? AND caja_turno_perhis_cod=? AND caja_turno_caja_cod=? ORDER BY caja_turno_cod DESC LIMIT 1", cnx, 
        new Object[] { Integer.valueOf(1), Integer.valueOf(personalcod), Integer.valueOf(cajacod) });
    int abierto = 0;
    if (cajaturno != null) {
      Timestamp finicio = (Timestamp)cajaturno.get("caja_turno_finicio");
      Date fini = new Date(finicio.getTime());
      if (!hoyfecha.equals(DateUtil.toStr(fini, "yyyy-MM-dd"))) {
        if (((Integer)cajaturno.get("caja_turno_estado")).intValue() == abierto)
          cerrarTurno(cajaturno, cnx, hoyts, personalcod, cajacod); 
        cajaturno = crearTurno(cnx, hoyts, personalcod, cajacod);
      } 
    } else {
      cajaturno = crearTurno(cnx, hoyts, personalcod, cajacod);
    } 
    return cajaturno;
  }
  
  public void cerrarTurno(Map<String, Object> cajaturno, Connection cnx, Timestamp hoyts, int personalcod, int cajacod) {
    System.out.println("cerrando turno " + cajaturno.get("caja_turno_cod"));
    cajaturno.put("caja_turno_ffin", hoyts);
    cajaturno.put("caja_turno_estado", Integer.valueOf(1));
    cajaturno.put("caja_turno_fcreacion", hoyts);
    cajaturno.put("caja_turno_usrcreacion", this.requestData.getUsuario());
    cajaturno.put("caja_turno_ipcreacion", this.requestData.getRemoteAddress());
    SqlUtilNew.update("sch_clinica", "tbl_caja_turno", cajaturno, "caja_turno_cod", cnx);
  }
  
  public Map<String, Object> crearTurno(Connection cnx, Timestamp hoyts, int personalcod, int cajacod) {
    Map<String, Object> cajaturno = new HashMap<>();
    cajaturno.put("caja_turno_finicio", hoyts);
    cajaturno.put("caja_turno_ffin", null);
    cajaturno.put("caja_turno_estado", Integer.valueOf(0));
    cajaturno.put("caja_turno_perhis_cod", Integer.valueOf(personalcod));
    cajaturno.put("caja_turno_mtoinicial", Integer.valueOf(0));
    cajaturno.put("caja_turno_mtofinal", Integer.valueOf(0));
    cajaturno.put("caja_turno_fcreacion", hoyts);
    cajaturno.put("caja_turno_usrcreacion", this.requestData.getUsuario());
    cajaturno.put("caja_turno_ipcreacion", this.requestData.getRemoteAddress());
    cajaturno.put("caja_turno_fregistro", hoyts);
    cajaturno.put("caja_turno_prueba", Integer.valueOf(0));
    cajaturno.put("caja_turno_caja_cod", Integer.valueOf(cajacod));
    cajaturno.put("caja_turno_tpusuario", Integer.valueOf(1));
    cajaturno.put("caja_turno_val_ctb", Integer.valueOf(0));
    int cajaturnocod = ((Integer)SqlUtilNew.insert("sch_clinica", "tbl_caja_turno", cajaturno, cnx)).intValue();
    cajaturno.put("caja_turno_cod", Integer.valueOf(cajaturnocod));
    return cajaturno;
  }
}
