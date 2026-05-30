package pe.com.s2o.clinica.citas.rs;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.json.Json;
import javax.json.JsonArray;
import javax.json.JsonArrayBuilder;
import javax.json.JsonObject;
import javax.json.JsonObjectBuilder;
import javax.json.JsonReader;
import javax.json.JsonValue;
import javax.json.JsonWriter;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
import javax.xml.ws.BindingProvider;

import com.lobo.interfaz.gestion.web.ws.DatosCitaMedicaDto;
import com.lobo.interfaz.gestion.web.ws.ServiceIapp_v2;
import com.lobo.interfaz.gestion.web.ws.ServiceIapp_v2Service;
import com.lobo.interfaz.gestion.web.ws.ServiceIapp_v2ServiceLocator;
import com.luxor.modulos.web.util.dev.UtilAppDate;
import com.luxor.modulos.web.util.dev.UtilAppNumber;
import com.luxor.modulos.web.util.dev.UtilAppString;

import pe.com.s2o.clinica.citas.dto.AutorizacionDto;
import pe.com.s2o.clinica.citas.dto.ConvenioMontoDto;
import pe.com.s2o.clinica.citas.dto.ConvenioPreHonorarioException;
import pe.com.s2o.clinica.citas.dto.DatosCitaMedicaDtoAnt;
import pe.com.s2o.clinica.citas.dto.DatosPasoDatosVPSDto;
import pe.com.s2o.clinica.citas.dto.FullDataDto;
import pe.com.s2o.clinica.citas.dto.PrecioDto;
import pe.com.s2o.clinica.citas.dto.PrintOaCoberturaTotal;
import pe.com.s2o.clinica.citas.dto.PrintReprogramacion;
import pe.com.s2o.clinica.citas.dto.SitedsSolAutorizacionExeCarDto;
import pe.com.s2o.clinica.citas.dto.SitedsSolAutorizacionProEspDto;
import pe.com.s2o.clinica.citas.dto.SitedsSolAutorizacionRestricDto;
import pe.com.s2o.clinica.citas.dto.SitedsSolAutorizacionTieEspDto;
import pe.com.s2o.clinica.citas.dto.TipoYvalorDto;
import pe.com.s2o.clinica.citas.rs.config.ConfigRsCitasV1;
import pe.com.s2o.clinica.citas.rs.config.ConstantsCitas;
import pe.com.s2o.clinica.citas.util.NumberUtil;
import pe.com.s2o.clinica.citas.util.SqlUtilData;
import pe.com.s2o.clinica.citas.util.StringDataUtil;
import pe.com.s2o.clinica.soap.consultaService.DataAppEmpresaRes;
import pe.com.s2o.clinica.soap.consultaService.DataAppPersonaRes;
import pe.com.s2o.clinica.soap.consultaService.DataGeneralEmpRes;
import pe.com.s2o.clinica.soap.consultaService.DataGeneralPerRes;
import pe.com.s2o.clinica.soap.consultaService.Rutas;
import pe.com.s2o.clinica.soap.consultaService.RutasService;
import pe.com.s2o.clinica.soap.ligalservice.DatosDocumentoVentaRps;
import pe.com.s2o.clinica.soap.ligalservice.WebServices;
import pe.com.s2o.clinica.soap.ligalservice.WebServicesService;
import pe.com.s2o.clinica.whatsapp.RsWhatsapp;
import pe.com.s2o.util.meta.DateUtil;
import pe.com.s2o.util.meta.SqlUtil;
import pe.com.s2o.util.meta.UtilClass;
import pe.com.s2o.util.rs.client.Mapo;
import pe.com.s2o.util.rs.client.UtilResponse;

@Path("citas/v1")
@Stateless
@LocalBean
public class RsCitasV1 {
  @Inject
  private RequestData requestData;
  
  @Inject
  private ConfigRsCitasV1 config;
  
  private static final String sListaEspecialidades = "SELECT DISTINCT E.* FROM sch_gestion.tbl_sia_cespecialidad E\r\n"
  		+ "  		INNER JOIN sch_gestion.tbl_sia_profesp PE ON (E.especialidad_codigo = PE.profesp_codesp)\r\n"
  		+ "  		INNER JOIN sch_gestion.tbl_sia_profesional P ON (PE.profesp_codprof = P.profesional_codigo) AND (P.profesional_estado = 1)\r\n"
  		+ "  		INNER JOIN sch_gestion.tbl_sia_profhorario PH  ON (P.profesional_codigo = PH.profhorario_codprof) AND (PH.profhorario_fecha >= CURRENT_DATE)\r\n"
  		+ "        INNER JOIN sch_gestion.tbl_sia_recinto re ON PH.profhorario_codrecinto = re.recinto_codigo\r\n"
  		+ "WHERE re.recinto_codedificio = ?\r\n"
  		+ "  		ORDER BY E.especialidad_dsc";
  private static final String sListaFechasDisponibles = "SELECT DISTINCT\r\n"
  		+ "    esp.especialidad_codigo,\r\n"
  		+ "    profh.profhorario_fecha,\r\n"
  		+ "    esp.especialidad_dsc\r\n"
  		+ "FROM sch_gestion.tbl_sia_profhorario profh\r\n"
  		+ "    INNER JOIN sch_gestion.tbl_sia_cespecialidad esp ON (profh.profhorario_codesp = esp.especialidad_codigo)\r\n"
  		+ "    INNER JOIN sch_gestion.tbl_sia_recinto rec ON (profh.profhorario_codrecinto = rec.recinto_codigo)\r\n"
  		+ "WHERE profh.profhorario_fecha >= CURRENT_DATE AND esp.especialidad_codigo = ? AND rec.recinto_codedificio = ?\r\n"
  		+ "ORDER BY 2;";
  private static final String sListaHorariosMedico = "SELECT\r\n"
  		+ "  		profh.profhorario_codigo AS cod_hora,\r\n"
  		+ "  		esp.especialidad_codigo,\r\n"
  		+ "  		profh.profhorario_codprof,\r\n"
  		+ "  		per.persona_apaterno || ' ' || per.persona_amaterno || ', ' || per.persona_nombre1 as prof_nombre,\r\n"
  		+ "  		per.persona_sexo,\r\n"
  		+ "  		profh.profhorario_fecha,\r\n"
  		+ "  		profh.profhorario_horaini,\r\n"
  		+ "  		profh.profhorario_horafin,\r\n"
  		+ "  		profh.profhorario_duracion,\r\n"
  		+ "  		esp.especialidad_dsc\r\n"
  		+ "  		FROM sch_gestion.tbl_sia_profhorario profh\r\n"
  		+ "  		INNER JOIN sch_gestion.tbl_sia_cespecialidad esp ON (profh.profhorario_codesp = esp.especialidad_codigo)\r\n"
  		+ "  		INNER JOIN sch_gestion.tbl_man_persona per ON (profh.profhorario_codprof = per.persona_codigo)\r\n"
  		+ "  		INNER JOIN sch_gestion.tbl_sia_recinto re ON (profh.profhorario_codrecinto = re.recinto_codigo)\r\n"
  		+ "  		WHERE TO_CHAR(profh.profhorario_fecha, 'YYYY-MM-DD') = ? AND esp.especialidad_codigo = ? AND  re.recinto_codedificio = ?;";
  /*private static final String sListaSedes = "SELECT\r\n"
  		+ "    cdet.cgenericodet_item AS codigo,\r\n"
  		+ "    cdet.cgenericodet_descripcion AS sede\r\n"
  		+ "    FROM sch_gestion.tbl_sia_cgenericodet cdet\r\n"
  		+ "    INNER JOIN sch_gestion.tbl_sia_cgenerico cgen ON cdet.cgenericodet_codcgeneric = cgen.cgenerico_codigo\r\n"
  		+ "WHERE cgen.cgenerico_codigo = 38";*/
  private static final String sListaSedes = "SELECT\r\n"
  		+ "    edificio_codigo AS codigo,\r\n"
  		+ "    edificio_descripcion AS sede,\r\n"
  		+ "    edificio_direccion AS direccion,\r\n"
  		+ "    edificio_codpnegocio AS negocio\r\n"
  		+ "FROM sch_gestion.tbl_sia_edificio WHERE edificio_estado = 1;";
  private static final String sListarHorasDispMedico = "SELECT COUNT(*) AS cant_reg\r\n"
  		+ "FROM\r\n"
  		+ "  sch_gestion.tbl_sia_profhorario PH\r\n"
  		+ "  left join sch_gestion.tbl_sia_cmedica CM ON (PH.profhorario_codigo = CM.cmedica_codhorario)\r\n"
  		+ "WHERE\r\n"
  		+ "  TO_CHAR(PH.profhorario_fecha, 'YYYY-MM-DD') = ? \r\n"
  		+ "  AND PH.profhorario_codprof = ? \r\n"
  		+ "  AND TO_CHAR(CM.cmedica_fcita, 'HH24:MI') = ?";
  
  private static final String sTarifarioEspecialidad = "SELECT s.* FROM sch_gestion.tbl_sia_planegociodet s \r\n"
  		+ "WHERE s.planegociodet_codplanego = ? \r\n"
  		+ "AND s.planegociodet_tptarifario = 1 \r\n"
  		+ "AND s.planegociodet_codtarifario = ?\r\n"
  		+ "AND s.planegociodet_codorg = ?";
  
  private static final String sListarSegurosSiteds = "SELECT \r\n"
		+ "	plann.planegocio_codigo,\r\n"
  		+ "	asegu.aseguradora_codigo,\r\n"
  		+ "    plann.planegocio_dsccorta,\r\n"
  		+ "    asegu.aseguradora_codiafa\r\n"
  		+ "FROM sch_gestion.tbl_sia_planegocio plann \r\n"
  		+ "INNER JOIN sch_gestion.tbl_sia_aseguradora asegu \r\n"
  		+ "    ON plann.planegocio_codaseg = asegu.aseguradora_codigo\r\n"
  		+ "WHERE asegu.aseguradora_codiafa IS NOT NULL\r\n"
  		+ "  AND asegu.aseguradora_codiafa <> '';";
  
  private static final String sCitaMismaHora = "SELECT COUNT(*) AS programadas FROM sch_gestion.tbl_sia_cmedica cm WHERE TO_CHAR(cm.cmedica_fcita,'YYYY-MM-DD HH24:MI') = ? AND cm.cmedica_codpaciente = ?";
  
  private static final String sPersonaFamiliares = "SELECT\r\n"
  		+ "	per.persona_apaterno,\r\n"
  		+ "    per.persona_amaterno,\r\n"
  		+ "    per.persona_nombre2,\r\n"
  		+ "    per.persona_nombre1,\r\n"
  		+ "    per.persona_codigo,\r\n"
  		+ "    per.persona_fnacimiento,\r\n"
  		+ "    per.persona_direccion,"
  		+ "	per.persona_nrodocumento,\r\n"
  		+ "    per.persona_nrocelular,\r\n"
  		+ "    CASE \r\n"
  		+ "    	WHEN per.persona_sexo = 'M' THEN 'MASCULINO'\r\n"
  		+ "    	WHEN per.persona_sexo = 'F' THEN 'FEMENINO'\r\n"
  		+ "    END AS persona_sexo,\r\n"
  		+ "    catdetdoc.catalogodet_descripcion AS persona_tpdocumento,\r\n"
  		+ "	catdet.catalogodet_descripcion AS pfamiliar_parentesco\r\n"
  		+ "FROM sch_gestion.tbl_man_persona per \r\n"
  		+ "	INNER JOIN sch_gestion.tbl_man_pfamiliar pfam ON (per.persona_codigo = pfam.pfamiliar_codpersona)\r\n"
  		+ "    INNER JOIN sch_gestion.tbl_sys_catalogodet catdet ON (pfam.pfamiliar_codparentesco = CAST(catdet.catalogodet_valor AS INTEGER)AND catdet.catalogodet_codcatalogo = 16)\r\n"
  		+ "    LEFT JOIN sch_gestion.tbl_sys_catalogodet catdetdoc ON (per.persona_tpdocumento = CAST(catdetdoc.catalogodet_valor AS INTEGER) AND catdetdoc.catalogodet_codcatalogo = 1)\r\n"
  		+ "WHERE pfam.pfamiliar_codfamiliar = ?";
  
  private static final String sCitaMedica = "SELECT \r\n"
  		+ "    cia.cmedica_codigo,\r\n"
  		+ "    per.persona_nombre1 || ' ' || per.persona_nombre2 || ' ' || per.persona_apaterno || ' ' || per.persona_amaterno AS cmedica_paciente,\r\n"
  		+ "    perprof.persona_nombre1 || ' ' || perprof.persona_nombre2 || ' ' || perprof.persona_apaterno || ' ' || perprof.persona_amaterno AS cmedica_profesional, \r\n"
        + "    perprof.persona_sexo,\r\n"
  		+ "    esp.especialidad_dsc,\r\n"
  		+ "    cia.cmedica_fcita,\r\n"
  		+ "    cia.cmedica_duracion,\r\n"
  		+ "    cia.cmedica_nroturno,\r\n"
  		+ "    cia.cmedica_fasistencia,\r\n"
  		+ "    CASE \r\n"
  		+ "    	WHEN cia.cmedica_estado = 0 THEN 'Anulado'\r\n"
  		+ "        WHEN cia.cmedica_estado = 1 THEN 'Programado'\r\n"
  		+ "        WHEN cia.cmedica_estado = 2 THEN 'Pagado'\r\n"
  		+ "        WHEN cia.cmedica_estado = 3 THEN 'Atendido'\r\n"
  		+ "        WHEN cia.cmedica_estado = 4 THEN 'Informado'\r\n"
  		+ "        ELSE 'Desconocido'\r\n"
  		+ "    END AS cmedica_estado\r\n"
  		+ "FROM \r\n"
  		+ "    sch_gestion.tbl_sia_cmedica cia\r\n"
  		+ "    INNER JOIN sch_gestion.tbl_man_persona per ON cia.cmedica_codpaciente = per.persona_codigo\r\n"
  		+ "    LEFT JOIN sch_gestion.tbl_sia_profesional prof ON cia.cmedica_codprof = prof.profesional_codigo\r\n"
  		+ "    LEFT JOIN sch_gestion.tbl_man_persona perprof ON prof.profesional_codigo = perprof.persona_codigo\r\n"
  		+ "    INNER JOIN sch_gestion.tbl_sia_cespecialidad esp ON cia.cmedica_codesp = esp.especialidad_codigo\r\n"
  		+ "WHERE TO_CHAR(cia.cmedica_fcita, 'YYYYMM') = ? AND per.persona_codigo = ? ORDER BY 6 DESC";
  
  private static final String sCitaProPa = "SELECT \r\n"
  		+ "  		    cia.cmedica_codigo,\r\n"
  		+ "  		    per.persona_nombre1 || ' ' || per.persona_nombre2 || ' ' || per.persona_apaterno || ' ' || per.persona_amaterno AS cmedica_paciente,\r\n"
  		+ "  		    perprof.persona_nombre1 || ' ' || perprof.persona_nombre2 || ' ' || perprof.persona_apaterno || ' ' || perprof.persona_amaterno AS cmedica_profesional, \r\n"
  		+ "            perprof.persona_sexo,\r\n"
  		+ "  		    esp.especialidad_dsc,\r\n"
  		+ "  		    cia.cmedica_fcita,\r\n"
  		+ "  		    cia.cmedica_duracion,\r\n"
  		+ "  		    cia.cmedica_nroturno,\r\n"
  		+ "  		    cia.cmedica_fasistencia,\r\n"
  		+ "  		    CASE \r\n"
  		+ "  		    	WHEN cia.cmedica_estado = 0 THEN 'Anulado'\r\n"
  		+ "  		        WHEN cia.cmedica_estado = 1 THEN 'Programado'\r\n"
  		+ "  		        WHEN cia.cmedica_estado = 2 THEN 'Pagado'\r\n"
  		+ "  		        WHEN cia.cmedica_estado = 3 THEN 'Atendido'\r\n"
  		+ "  		        WHEN cia.cmedica_estado = 4 THEN 'Informado'\r\n"
  		+ "  		        ELSE 'Desconocido'\r\n"
  		+ "  		    END AS cmedica_estado\r\n"
  		+ "  		FROM \r\n"
  		+ "  		    sch_gestion.tbl_sia_cmedica cia\r\n"
  		+ "  		    INNER JOIN sch_gestion.tbl_man_persona per ON cia.cmedica_codpaciente = per.persona_codigo\r\n"
  		+ "  		    LEFT JOIN sch_gestion.tbl_sia_profesional prof ON cia.cmedica_codprof = prof.profesional_codigo\r\n"
  		+ "  		    LEFT JOIN sch_gestion.tbl_man_persona perprof ON prof.profesional_codigo = perprof.persona_codigo\r\n"
  		+ "  		    INNER JOIN sch_gestion.tbl_sia_cespecialidad esp ON cia.cmedica_codesp = esp.especialidad_codigo\r\n"
  		+ "  		WHERE TO_CHAR(cia.cmedica_fcita, 'YYYYMM') = ? AND per.persona_codigo = ? AND cia.cmedica_estado = ? ORDER BY 6 DESC";
  
  
  private static final String sValidarHorario = "SELECT \r\n"
  		+ " COUNT (*) AS cant_reg\r\n"
  		+ "  		FROM\r\n"
  		+ "  		  sch_gestion.tbl_sia_profhorario PH\r\n"
  		+ "  		  left join sch_gestion.tbl_sia_cmedica CM ON (PH.profhorario_codigo = CM.cmedica_codhorario)\r\n"
  		+ "  		WHERE\r\n"
  		+ "          PH.profhorario_codprof = ?\r\n"
  		+ "          AND ph.profhorario_codigo = ?\r\n"
  		+ "  		  AND TO_CHAR(CM.cmedica_fcita, 'YYYY-MM-DD HH24:MI') = ?";
  
  private static final String obtenerTipoEstablecimiento = "SELECT " +
          "   COALESCE((SELECT " +
          "   CASE WHEN DATE_PART('Year', CONESTA.fecha) = ? THEN 2 ELSE 3 END AS tpestb " +
          "   FROM (SELECT " +
          "     C.cmedica_fcita AS fecha " +
          "   FROM " +
          "     sch_gestion.tbl_sia_cmedica C " +
          "   WHERE TO_CHAR(C.cmedica_fcita, 'YYYY-MM-DD HH24:MI') < ? AND C.cmedica_codorg = ? " +
          "   AND C.cmedica_codpaciente = ? AND C.cmedica_estado != 0 " +
          "   ORDER BY C.cmedica_fcita DESC LIMIT 1) AS CONESTA), 1) AS tpesta, " +
          "   COALESCE((SELECT " +
          "   CASE WHEN DATE_PART('Year', CONSERV.fecha) = ? THEN 2 ELSE 3 END AS tpestb " +
          "   FROM (SELECT " +
          "     C.cmedica_fcita AS fecha " +
          "   FROM " +
          "     sch_gestion.tbl_sia_cmedica C " +
          "   WHERE TO_CHAR(C.cmedica_fcita, 'YYYY-MM-DD HH24:MI') < ? AND C.cmedica_codorg = ? " +
          "   AND C.cmedica_codpaciente = ? AND C.cmedica_estado != 0 AND C.cmedica_codesp = ? " +
          "   ORDER BY C.cmedica_fcita DESC LIMIT 1) AS CONSERV), 1) AS tpserv";
  
  private static final String obtenerFechasDisponibles = "WITH horarios_disponibles AS (\r\n"
  		+ "    SELECT generate_series(\r\n"
  		+ "        p.profhorario_horaini,\r\n"
  		//+ "        p.profhorario_horafin,\r\n"
  		//+ "        --'20 minutes'::interval\r\n"
        + "        p.profhorario_horafin - (p.profhorario_duracion * INTERVAL '1 minute'),\r\n"
  		+ "        p.profhorario_duracion * INTERVAL '1 minute'\r\n"
  		+ "    ) AS horario_inicio\r\n"
  		+ "FROM sch_gestion.tbl_sia_profhorario p\r\n"
  		+ "WHERE p.profhorario_codesp = ?\r\n"
  		+ "AND TO_CHAR(p.profhorario_fecha, 'YYYY-MM-DD') = ?\r\n"
  		+ ")\r\n"
  		+ "SELECT hd.horario_inicio, ce.cmedica_duracion\r\n"
  		+ "FROM horarios_disponibles hd\r\n"
  		+ "LEFT JOIN sch_gestion.tbl_sia_cmedica ce\r\n"
  		+ "ON hd.horario_inicio >= ce.cmedica_fcita AND hd.horario_inicio < ce.cmedica_fcita + ce.cmedica_duracion * INTERVAL '1 minute'AND ce.cmedica_codesp = ?\r\n"
  		+ "WHERE ce.cmedica_fcita IS NULL\r\n"
  		+ "AND hd.horario_inicio >= CURRENT_TIMESTAMP + INTERVAL '1 hour';";
  
  private static final String obtenerHorariosDisponibles = "WITH horarios_disponibles AS (\r\n"
  		+ "    SELECT \r\n"
  		+ "        generate_series(\r\n"
  		+ "            p.profhorario_horaini,\r\n"
  		+ "            p.profhorario_horafin - (p.profhorario_duracion * INTERVAL '1 minute'),\r\n"
  		+ "            p.profhorario_duracion * INTERVAL '1 minute'\r\n"
  		+ "        ) AS horario_inicio,\r\n"
  		+ "        ROW_NUMBER() OVER (ORDER BY generate_series(\r\n"
  		+ "            p.profhorario_horaini,\r\n"
  		+ "            p.profhorario_horafin - (p.profhorario_duracion * INTERVAL '1 minute'),\r\n"
  		+ "            p.profhorario_duracion * INTERVAL '1 minute'\r\n"
  		+ "        )) AS numero_turno,\r\n"
  		+ "        p.profhorario_codigo AS codhorario,\r\n"
  		+ "        p.profhorario_codprof AS codprof        \r\n"
  		+ "    FROM sch_gestion.tbl_sia_profhorario p\r\n"
  		+ "    WHERE p.profhorario_codesp = ? \r\n"
  		+ "    AND p.profhorario_codprof = ?"
  		+ "    AND TO_CHAR(p.profhorario_fecha, 'YYYY-MM-DD') = ?\r\n"
  		+ ")\r\n"
  		+ "SELECT \r\n"
  		+ "    TO_CHAR(hd.horario_inicio, 'HH24:MI') AS hora, \r\n"
  		+ "    hd.numero_turno,\r\n"
  		+ "    CASE \r\n"
  		+ "        WHEN cmp.cmedicapro_codigo IS NOT NULL THEN 'PENDIENTE'\r\n"
  		+ "        ELSE 'LIBRE'\r\n"
  		+ "    END AS estado\r\n"
  		+ "FROM horarios_disponibles hd\r\n"
  		+ "LEFT JOIN sch_gestion.tbl_sia_cmedica ce \r\n"
  		+ "    ON hd.horario_inicio >= ce.cmedica_fcita \r\n"
  		+ "    AND hd.horario_inicio < ce.cmedica_fcita + ce.cmedica_duracion * INTERVAL '1 minute'\r\n"
  		+ "    AND ce.cmedica_codesp = ?\r\n"
  		+ "LEFT JOIN sch_gestion.tbl_sia_cmedicapro cmp\r\n"
  		+ "    ON hd.codprof = cmp.cmedicapro_codprof\r\n"
  		+ "    AND hd.codhorario = cmp.cmedicapro_codhorario\r\n"
  		+ "    AND cmp.cmedicapro_estado = 1\r\n"
  		+ "    AND TO_CHAR(cmp.cmedicapro_fcita, 'HH24:MI') = TO_CHAR(hd.horario_inicio, 'HH24:MI')\r\n"
  		+ "WHERE ce.cmedica_fcita IS NULL \r\n"
  		+ "AND hd.horario_inicio >= CURRENT_TIMESTAMP + INTERVAL '1 hour'\r\n"
  		+ "ORDER BY hd.horario_inicio;";
  
  private static final String validarLimiteCitas = "SELECT\r\n"
  		+ "    COALESCE(count(ci.cmedica_codhorario), 0) AS citas,\r\n"
  		+ "    ho.profhorario_limite AS limite\r\n"
  		+ "FROM sch_gestion.tbl_sia_profhorario ho\r\n"
  		+ "         LEFT JOIN sch_gestion.tbl_sia_cmedica ci ON ci.cmedica_codhorario = ho.profhorario_codigo\r\n"
  		+ "WHERE ho.profhorario_codigo = ?\r\n"
  		+ "GROUP BY ho.profhorario_limite;";
  
  private static final String schPersonaCod = "persona_codigo";
  private static final String schPersonaApePat = "persona_apaterno";
  private static final String schPersonaApeMat = "persona_amaterno";
  private static final String schPersonaNom1 = "persona_nombre1";
  private static final String schPersonaNom2 = "persona_nombre2";
  private static final String schPersonaSexo = "persona_sexo";
  private static final String schPersonaTipoDoc= "persona_tpdocumento";
  private static final String schPersonaNroDoc = "persona_nrodocumento";
  private static final String schPersonaNroRuc= "persona_nroruc";
  private static final String schPersonaNroTele= "persona_nrotelefono";
  private static final String schPersonaNroCelular= "persona_nrocelular";
  private static final String schPersonaUbiGeo= "persona_ubigeografica";
  private static final String schPersonaDireccion = "persona_direccion";
  private static final String schPersonaEmail= "persona_email";
  private static final String schPersonaFNacimiento= "persona_fnacimiento";
  private static final String schPersonaECivil= "persona_ecivil";
  private static final String schPersonaEstado= "persona_estado";
  private static final String schPersonaFoto = "persona_foto";
  private static final String schPersonaUsrRegistro= "persona_usrregistro";
  private static final String schPersonaIpRegistro= "persona_ipregistro";
  private static final String schPersonaFAuditoria = "persona_fauditoria";
  private static final String schPersonaFRegistro = "persona_fregistro";
  private static final String schPersonaUsrAuditoria= "persona_usrauditoria";
  private static final String schPersonaIpAuditoria= "persona_ipauditoria";
  private static final String schPersonaFirma = "persona_firma";
  
  private static final String schPacienteCod = "paciente_codigo";
  private static final String schPacienteCodApo = "paciente_codapoderado";
  private static final String schPacienteCodParentesco = "paciente_codparentesco";
  private static final String schPacienteCInformado = "paciente_cinformado";
  private static final String schPacienteCodOrg = "paciente_codorg";
  private static final String schPacienteRefMedico = "paciente_ref_otromedico";
  private static final String schPacienteRefPersona = "paciente_ref_otrapersona";
  private static final String schPacienteRefRadio = "paciente_ref_publiradio";
  private static final String schPacienteRefFace = "paciente_ref_publifacebook";
  private static final String schPacienteRefPubli = "paciente_ref_publilocal";
  private static final String schPacienteRefVolan = "paciente_ref_volantes";
  private static final String schPacienteRefOtro = "paciente_ref_otros";
  private static final String schPacienteRefAtendido = "paciente_ref_antendidoant";
  private static final String schPacienteGradoIns = "paciente_ginstruccion";
  private static final String schPacienteFFirma = "paciente_ffirmaci";
  private static final String schPacienteFRegistro = "paciente_fregistro";
  private static final String schPacienteFAuditoria = "paciente_fauditoria";
  private static final String schPacienteUrlClini = "paciente_urlhclinica";
  private static final String schPacienteNroHistoria = "paciente_nrohistoria";
  private static final String schPacienteNroHCSia = "paciente_nrohcsia";
  private static final String schPacienteUsrReg = "paciente_usrregistro";
  private static final String schPacienteIpReg = "paciente_ipregistro";
  private static final String schPacienteUsrAudi = "paciente_usrauditoria";
  private static final String schPacienteIpAudi = "paciente_ipauditoria";
  private static final String schPacienteOcupacion = "paciente_ocupacion";
  private static final String schPacienteTipoSangre = "paciente_tpsangre";
  
  private static final String schFamiliarCod = "pfamiliar_codigo";
  private static final String schFamiliarCodPersona = "pfamiliar_codpersona";
  private static final String schFamiliarCodFamiliar = "pfamiliar_codfamiliar";
  private static final String schFamiliarCodParentesco = "pfamiliar_codparentesco";
  private static final String schFamiliarParentesco = "pfamiliar_parentesco";
  private static final String schFamiliarUsrReg= "pfamiliar_usrregistro";
  private static final String schFamiliarIpReg = "pfamiliar_ipregistro";
  private static final String schFamiliarUsrAudi = "pfamiliar_usrauditoria";
  private static final String schFamiliarIpAudi = "pfamiliar_ipauditoria";
  private static final String schFamiliarFReg= "pfamiliar_fregistro";
  private static final String schFamiliarFAudi = "pfamiliar_fauditoria";
 
  
  private static final String schUsuarioEmail = "usrapp_cuenta";
  private static final String schUsuarioCodPersona = "usrapp_codentidad";
  private static final String schUsuarioPassword = "usrapp_clave";
  private static final String schUsuarioFAuditoria = "usrapp_fauditoria";
  private static final String schUsuarioIpAuditoria = "usrapp_ipauditoria";
  private static final String schUsuarioUsrAuditoria = "usrapp_usrauditoria";
  
  private static final String schTblUsuario = "tbl_app_usrapp";
  private static final String schMediCod = "cmedica_codigo";
  private static final String schMediPaciente = "cmedica_paciente";
  private static final String schMediProfesional = "cmedica_profesional";
  private static final String schMediEspecialidad = "especialidad_dsc";
  private static final String schMediFCita = "cmedica_fcita";
  private static final String schMediDuracion = "cmedica_duracion";
  private static final String schMediNroTurno = "cmedica_nroturno";
  private static final String schMediFAsistencia = "cmedica_fasistencia";
  private static final String schMediEstado = "cmedica_estado";
  
  
  private static final String schTblPFamiliar = "tbl_man_pfamiliar";
  private static final String schTblPaciente = "tbl_sia_paciente";
  private static final String schTblPersona= "tbl_man_persona";
  private static final String sTblProductos="tbl_sia_stsproducto";
  private static final String sTblOrgVal = "tbl_sia_orgvalor";
  private static final String sTblAseguradora = "tbl_sia_aseguradora";
  private static final String schGestion = "sch_gestion";
  
  
  private static final String sEspCod = "especialidad_codigo";
  private static final String sEspId = "especialidad_id";
  private static final String sEspDecripcion = "especialidad_dsc";
  private static final String sEspDuracion = "especialidad_duracion";
  private static final String sEspEstado = "especialidad_estado";
  private static final String sEspCodCosto = "especialidad_codccosto";
  private static final String sEspTipo = "especialidad_tipo";
  
  private static final String sProfFechaDis = "profhorario_fecha";
  private static final String sProfHorarioCod = "cod_hora";
  private static final String sProfHorarioEspCod = "especialidad_codigo";
  private static final String sProfHorarioProfCod = "profhorario_codprof";
  private static final String sProfHorarioProfNombre = "prof_nombre";
  private static final String sProfHorarioProfHoraInicio = "profhorario_horaini";
  private static final String sProfHorarioProfHoraFin = "profhorario_horafin";
  private static final String sProfHorarioDuracion = "profhorario_duracion";
  private static final String sProfHorarioEspDescripcion = "especialidad_dsc";
  
  private static final String idSoap = "20456254781";
  private static final String keySoap = "8U8Hgd8YYIY=";
  //private static final String sEspTipo = "especialidad_tipo";
 
  public static void main(String[] args)  {
	  /*try {
		  System.setProperty("com.sun.xml.ws.client.disableXmlSecurity", "true");
          WebServicesService service = new WebServicesService();
          WebServices port = service.getWebServicesPort();

          port.webFinEnviarEmailClienteApp("003B09900000020", "jeanfrancocabanah1233@gmail.com","20456254781","8U8Hgd8YYIY=");
          
          System.out.println("Correo Enviado Exitosamente");
      } catch (Exception e) {
          e.printStackTrace();
      }*/
	  
	  	/*try {
	        WebServicesService service = new WebServicesService();
	        WebServices port = service.getWebServicesPort();

	        DatosDocumentoVentaRps rps = port.webFinEnviarEmailClienteApp("003B09900000022", "jeanfrancocabanah1233@gmail.com",idSoap,keySoap);
	        System.out.println(rps.getMensaje());
	        System.out.println(rps.getCodError());
	        System.out.println(rps.getMsgError());
		  	} catch (Exception e) {
	        e.printStackTrace();
	    }*/
		  	
	  
	  /*try {
          WebServicesService service = new WebServicesService();
          WebServices port = service.getWebServicesPort();
          
          DatosDocumentoVentaRps rps =  port.webFinConsultarDocumentoVenta("20456254781", "8U8Hgd8YYIY=", "003B09900000017");
          //DatosDocumentoVentaRps rps = port.webFinEnviarEmailClienteApp("003B09900000019", "jeanfrancocabanah1233@gmail.com",idSoap,keySoap);
          System.out.println(rps.getMensaje());
          System.out.println(rps.getCodError());
          System.out.println(rps.getMsgError());
          
          System.out.println("Se ha registrado el documento de venta.");
	  }catch (Exception e) {
		  e.printStackTrace();
	  }*/
	  /*try {
		  RutasService service = new RutasService();
		  Rutas port = service.getRutasPort();
		  DataGeneralEmpRes empresa =  port.consultarDataEmpresa("20456254781");
		  DataAppEmpresaRes empr = empresa.getData();
		  System.out.println(empr.getDscEstado());
	  }catch(Exception ex) {
		  ex.printStackTrace();
	  }*/
}
  
  @POST
  @Path("webhoockChargued")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Map<String, Object> successCharguedWebhoock(Map<String, Object> mapIn){
	  System.out.println(mapIn);
	  return null;
  }
  
  private List<Map<String, Object>> timeInvertals(Integer profCod, String horaInicio, String horaFin, Integer intervalo, String fechaReg, Connection conn){
	  String[] inicioHora = horaInicio.split(":");
	  String[] finHora = horaFin.split(":");
	   LocalTime startTime = LocalTime.of(Integer.parseInt(inicioHora[0]), Integer.parseInt(inicioHora[1]));
       LocalTime endTime = LocalTime.of(Integer.parseInt(finHora[0]), Integer.parseInt(finHora[1]));
       int interval = intervalo;
       List<Map<String, Object>> mapTiempo = new ArrayList<Map<String,Object>>();
       int turnosDisponibles = 1;
       while (!startTime.isAfter(endTime)) {
    	   String horario = startTime.format(DateTimeFormatter.ofPattern("HH:mm"));
    	   Object [] param = new Object[] {fechaReg, profCod, horario};
    	   Map<String, Object> mapHora = SqlUtilData.execSelectUnico(sListarHorasDispMedico, conn, param);
    	   Map<String, Object> mapHorarioTurno = new HashMap<String, Object>();
    	   Integer hasOne = 1;
    	   Integer cantidad = 0;
    	   //Integer.parseInt(mapHora.get("cant_reg").toString());
    	   Object cantRegValue = mapHora.get("cant_reg");
    	   if (cantRegValue != null) {
    	       cantidad = Integer.parseInt(cantRegValue.toString());
    	   }
    	   if(cantidad != null && !cantidad.equals(hasOne)) {
    	   	   mapHorarioTurno.put("horaDisponible", startTime.format(DateTimeFormatter.ofPattern("HH:mm")));
    	   	   mapHorarioTurno.put("posibleTurno", turnosDisponibles); 	   	   
    		   mapTiempo.add(mapHorarioTurno);   
    	   }           
           startTime = startTime.plusMinutes(interval);
           turnosDisponibles++;
       }
       if(!mapTiempo.isEmpty()) {
    	   mapTiempo.remove(mapTiempo.size() - 1);
       }
       return mapTiempo;
  }
  
  private String dateConverted(String fechaObtenida) {
      String dateTimeString = fechaObtenida;
      //System.out.println(dateTimeString);
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
      LocalDateTime dateTime = LocalDateTime.parse(dateTimeString, formatter);
      LocalTime time = dateTime.toLocalTime();
      String formattedTime = time.format(DateTimeFormatter.ofPattern("H:mm"));
      return formattedTime;
  }
  
  @GET
  @Path("listar-especialidad")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public List<Map<String, Object>> listarEspecialidad(@QueryParam("codSede") Integer codSede) {
    //System.out.println("listarEspecialidad");
    Connection cnx = this.config.cnx();
    if (codSede == null) {
        codSede = 1;
    }
    List<Map<String, Object>> lst = new ArrayList<>();
    Object [] paramEmpty = new Object [] { codSede };
    List<Map<String, Object>> lstEspecialidades = SqlUtilData.execSelect(sListaEspecialidades, cnx, paramEmpty);
    for (Map<String, Object> esp : lstEspecialidades) {
      Map<String, Object> out = new HashMap<>();
      out.put("codEsp", esp.get(sEspCod));
      out.put("idEsp", esp.get(sEspId));
      out.put("descripcionEsp", esp.get(sEspDecripcion));
      out.put("duracionEsp", esp.get(sEspDuracion));
      out.put("estadoEsp", esp.get(sEspEstado));
      out.put("codCostoEsp", esp.get(sEspCodCosto));
      out.put("tipoEsp", esp.get(sEspTipo));
      lst.add(out);
    } 
    this.config.cerrarCnx(cnx);
    return lst;
  }
  
  
  
  
  @GET
  @Path("listar-fechas-disponibles-especialidad")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public List<Map<String, Object>> listarFechasDisponiblesEspecialidad(@QueryParam("codEsp") Integer espCod, @QueryParam("codSede") Integer codSede) {
    //System.out.println("listarEspecialidad");
	    if (codSede == null) {
	        codSede = 1;
	    }
    Connection cnx = this.config.cnx();
    List<Map<String, Object>> lst = new ArrayList<>();
    Object [] paramEmpty = new Object [] { espCod, codSede };
    LocalDate today = LocalDate.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    List<Map<String, Object>> lstEspecialidades = SqlUtilData.execSelect(sListaFechasDisponibles, cnx, paramEmpty);
    for (Map<String, Object> esp : lstEspecialidades) {
      Map<String, Object> out = new HashMap<>();
      String fechaProf = String.valueOf(esp.get("profhorario_fecha"));
      
      if (fechaProf != null && today.equals(LocalDate.parse(fechaProf, formatter))) {
          continue;
      }
      
      System.out.println(String.valueOf(esp.get("profhorario_fecha")));
      Object [] paramFecha = new Object [] { espCod , fechaProf, espCod };
      List<Map<String, Object>> mapFechasDisp = SqlUtilData.execSelect(obtenerFechasDisponibles, cnx, paramFecha);
      if(mapFechasDisp != null && !mapFechasDisp.isEmpty()) {    	  
    	  out.put("codEsp", esp.get(sEspCod));
    	  out.put("fechaDispProf", esp.get(sProfFechaDis));
    	  out.put("descripcionEsp", esp.get(sEspDecripcion));
    	  out.put("disponible", true);
    	  lst.add(out);
      }
      else {
    	  out.put("codEsp", esp.get(sEspCod));
    	  out.put("fechaDispProf", esp.get(sProfFechaDis));
    	  out.put("descripcionEsp", esp.get(sEspDecripcion));
    	  out.put("disponible", false);
    	  lst.add(out);
      }
    } 
    this.config.cerrarCnx(cnx);
    return lst;
  }
  
  @GET
  @Path("listarHorariosMedicosEspecialidad")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public List<Map<String, Object>> listarHorariosMedicosEspecialidad(@QueryParam("codEsp") Integer espCod, @QueryParam("fechaReg") String fechaReg, @QueryParam("codSede") Integer codSede) {
	    if (codSede == null) {
	        codSede = 1;
	    }
    //System.out.println("listarEspecialidad");
    Connection cnx = this.config.cnx();
    List<Map<String, Object>> lst = new ArrayList<>();
    Object [] paramEmpty = new Object [] { fechaReg, espCod, codSede  };
    List<Map<String, Object>> lstEspecialidades = SqlUtilData.execSelect(sListaHorariosMedico, cnx, paramEmpty);
    for (Map<String, Object> esp : lstEspecialidades) {
      Map<String, Object> out = new HashMap<>();
      out.put("codHora", esp.get(sProfHorarioCod));
      out.put("codEsp", esp.get(sProfHorarioEspCod));
      out.put("codProf", esp.get(sProfHorarioProfCod));
      out.put("profNombre", esp.get(sProfHorarioProfNombre));
      String horaInicio = this.dateConverted(esp.get(sProfHorarioProfHoraInicio).toString().replace(".0", ""));
      String horaFin = this.dateConverted(esp.get(sProfHorarioProfHoraFin).toString().replace(".0", ""));
      out.put("horaInicio", horaInicio);
      out.put("genero", esp.get("persona_sexo"));
      out.put("horaFin", horaFin);
      Object [] param = new Object [] { espCod,  Integer.valueOf(esp.get(sProfHorarioProfCod).toString()) , fechaReg, espCod};
      List<Map<String, Object>> lstHorarios = new ArrayList<Map<String,Object>>();
      List<Map<String, Object>> horariosDisponibles = SqlUtilData.execSelect(obtenerHorariosDisponibles, cnx, param);
      for (Map<String, Object> map : horariosDisponibles) {
    	  Map<String, Object> horarios = new HashMap<String, Object>();
    	  horarios.put("horaDisponible", map.get("hora").toString());
    	  horarios.put("posibleTurno", Integer.valueOf(map.get("numero_turno").toString()));
    	  horarios.put("estado", map.get("estado").toString());
    	  lstHorarios.add(horarios);
      }
      //List<Map<String, Object>> horariosDisMed = new ArrayList<Map<String, Object>>(this.timeInvertals(Integer.parseInt(esp.get(sProfHorarioProfCod).toString()),horaInicio, horaFin, Integer.parseInt(esp.get(sProfHorarioDuracion).toString()), fechaReg, cnx));
      out.put("horariosDisponibles", lstHorarios);
      out.put("duracionCita", esp.get(sProfHorarioDuracion));
      out.put("descripcionEsp", esp.get(sProfHorarioEspDescripcion));
      lst.add(out);
    } 
    this.config.cerrarCnx(cnx);
    return lst;
  }

  
  @Path("validarEstadoCitas")
  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @Consumes(MediaType.APPLICATION_JSON)
  public Map<String, Object> consultarEstadoReserva() {
  	Map<String, Object> mapValidacion = new HashMap<String, Object>();
  	mapValidacion.put("activo", isAppWebActive());
  	return mapValidacion;
  }
  
  
  private boolean isAppWebActive() {
  	Connection cnx = this.config.txIni();
  	if(consultarParam(cnx, "SYS_VALIDAR_APORT").equals("1")) {
  		return true;
  	}  	
  	return false;
  }
  
  @POST
  @Path("procesarReserva")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Map<String, Object> procesarReserva (Map<String, Object> mapIn) {
	  Integer codProf = Mapo.mint(mapIn, "codProf");  
	  Integer codEsp= Mapo.mint(mapIn, "codEsp"); 
	  Integer codPaciente= Mapo.mint(mapIn, "codPaciente"); 
	  Integer codHorario= Mapo.mint(mapIn, "codHorario"); 
	  String fechaCita= Mapo.mstring(mapIn, "fechaCita"); 
	  LocalDateTime dateTime = LocalDateTime.parse(fechaCita.replace("Z",""), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
	  Timestamp timestamp = Timestamp.valueOf(dateTime);
	  String producto= Mapo.mstring(mapIn, "producto");
	  Double precio = Mapo.mdouble(mapIn, "precio"); 
	  String hash = Mapo.mstring(mapIn, "code");
	  Connection cnx = null;
	  Map<String, Object> mapResponse = new HashMap<>();
		try {
			cnx = this.config.txIni();
			Map<String, Object> mapDatosVenta = new HashMap<String, Object>();
			mapDatosVenta.put("cmedicapro_codprof", codProf);
			mapDatosVenta.put("cmedicapro_codesp", codEsp);
			mapDatosVenta.put("cmedicapro_codpaciente", codPaciente);
			mapDatosVenta.put("cmedicapro_codhorario", codHorario);
			mapDatosVenta.put("cmedicapro_fcita", timestamp);
			mapDatosVenta.put("cmedicapro_producto", producto);
			mapDatosVenta.put("cmedicapro_precio", precio);
			mapDatosVenta.put("cmedicapro_codorg", Integer.valueOf(1));
			mapDatosVenta.put("cmedicapro_hash", hash);
			mapDatosVenta.put("cmedicapro_estado", Integer.valueOf(1));
			mapDatosVenta.put("cmedicapro_usrregistro", String.valueOf("PortalWeb"));
			mapDatosVenta.put("cmedicapro_ipregistro", this.requestData.getRemoteAddress());			
			mapDatosVenta.put("cmedicapro_usrauditoria", String.valueOf("PortalWeb"));
			mapDatosVenta.put("cmedicapro_ipauditoria", this.requestData.getRemoteAddress());
			SqlUtilData.insert("sch_gestion", "tbl_sia_cmedicapro", mapDatosVenta, cnx);
			this.config.txFin(cnx);
	        mapResponse.put("descripcion", "Se ha actualizado el campo correctamente.");
			return mapResponse;
	    } catch (Exception e) {
	        if (cnx != null) {
	            this.config.txFin(cnx);
	        }
	        mapResponse.put("descripcion", "Error al insertar el campo: " + e.getMessage());
	    } finally {
	        if (cnx != null) {
	            this.config.cerrarCnx(cnx);
	        }
	    }
		
		
		return mapResponse;
	}
  
  
  @GET
  @Path("obtenerDatosFamiliar")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Map<String, Object> obtenerDatosFamiliar(@QueryParam("nroDoc") String nroDoc, @QueryParam("tipoDoc") int tipoDoc, @QueryParam("codTitular") int codTitular){
	    Connection cnx = this.config.cnx();
	    //Object [] paramEmpty = new Object [] { codPersona };
	    
	    Map<String, Object> mapPersona = SqlUtilData.selectUnico(schGestion, schTblPersona, cnx, schPersonaNroDoc, nroDoc, schPersonaTipoDoc, Integer.valueOf(tipoDoc));
	    
	    if(mapPersona == null){
	    this.config.cerrarCnx(cnx);
	    	throw UtilResponse.rsException(Response.Status.OK, "No hay datos encontrados para el documento.");
	    }
	    
	    Integer codPersona = Integer.valueOf(mapPersona.get(schPersonaCod).toString());
	    Integer titular = Integer.valueOf(codTitular);
	    
	    if(codPersona.equals(titular)) {
	    	throw UtilResponse.rsException(Response.Status.OK, "No puedes registrar al titular como un familiar.");
	    }
	    
	    Map<String, Object> mapPersonaDetail = new HashMap<String, Object>();
	    mapPersonaDetail.put("perCod",mapPersona.get(schPersonaCod));
	    mapPersonaDetail.put("perNombre1", mapPersona.get(schPersonaNom1));
	    mapPersonaDetail.put("perNombre2", mapPersona.get(schPersonaNom2));
	    mapPersonaDetail.put("perApePat", mapPersona.get(schPersonaApePat));
	    mapPersonaDetail.put("perApeMat", mapPersona.get(schPersonaApeMat));
	    mapPersonaDetail.put("perDireccion",mapPersona.get(schPersonaDireccion));
	    mapPersonaDetail.put("perCivil",mapPersona.get(schPersonaECivil));
	    mapPersonaDetail.put("perEmail",mapPersona.get(schPersonaEmail));
	    mapPersonaDetail.put("perEstado",mapPersona.get(schPersonaEstado));
	    mapPersonaDetail.put("perFNacimiento",mapPersona.get(schPersonaFNacimiento));
	    mapPersonaDetail.put("perNroCelular",mapPersona.get(schPersonaNroCelular));
	    mapPersonaDetail.put("perNroDoc",mapPersona.get(schPersonaNroDoc));
	    mapPersonaDetail.put("perNroRuc",mapPersona.get(schPersonaNroRuc));
	    mapPersonaDetail.put("perNroTel",mapPersona.get(schPersonaNroTele));
	    mapPersonaDetail.put("perGenero",mapPersona.get(schPersonaSexo));
	    mapPersonaDetail.put("perTipoDoc",mapPersona.get(schPersonaTipoDoc));
	    mapPersonaDetail.put("perUbigeo",mapPersona.get(schPersonaUbiGeo));
	    mapPersona = SqlUtilData.selectUnico(schGestion, schTblPFamiliar , cnx, schFamiliarCodFamiliar, Integer.valueOf(codTitular), schFamiliarCodPersona, mapPersona.get(schPersonaCod) );
		
		if(mapPersona != null) {
			mapPersonaDetail.put("esFamiliar", true);
		}
		else {
			mapPersonaDetail.put("esFamiliar", false);
		}
	    this.config.cerrarCnx(cnx);
	    return mapPersonaDetail;
  }
  
  @GET
  @Path("obtenerDatosReniecSunat")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Map<String, Object> obtenerDatosReniecSunat(@QueryParam("nroDoc") String nroDoc, @QueryParam("tipoDoc") int tipoDoc){
	    Map<String, Object> mapResponse = new HashMap<String, Object>();
	    if(tipoDoc == 1) {
	  	  try {
			  RutasService service = new RutasService();
			  Rutas port = service.getRutasPort();
			  DataGeneralPerRes persona =  port.consultarDataPersona(nroDoc);
			  DataAppPersonaRes per = persona.getData();
			  mapResponse.put("nombreCompleto", per.getApPrimero() + " " + per.getApSegundo() + " " + per.getNombre1() + " " + per.getNombre2());
			  mapResponse.put("nombre1", per.getNombre1());
			  mapResponse.put("nombre2", per.getNombre2());
			  mapResponse.put("apellidoP", per.getApPrimero());
			  mapResponse.put("apellidoM", per.getApSegundo());
			  mapResponse.put("direccion", per.getDireccion());
			  mapResponse.put("fechaNacimiento", per.getFnacimiento());
			  mapResponse.put("ubigeo", per.getUbigeo());
		  }catch(Exception ex) {
			  ex.printStackTrace();
		  }
	    }
	    else {
	  	  try {
			  RutasService service = new RutasService();
			  Rutas port = service.getRutasPort();
			  DataGeneralEmpRes empresa =  port.consultarDataEmpresa("20456254781");
			  DataAppEmpresaRes empre = empresa.getData();
			  mapResponse.put("razonSocial", empre.getRazonSocial());
			  mapResponse.put("nombreComercial", empre.getNombreComercial());
			  mapResponse.put("direccion", empre.getDireccion());
			  mapResponse.put("ubigeo", empre.getCodUbigeo());
			  mapResponse.put("estado", empre.getDscEstado());
			  
		  }catch(Exception ex) {
			  ex.printStackTrace();
		  }
	    }
	    return mapResponse;
  }
  
  @GET
  @Path("obtenerEmpresaSunat")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Map<String, Object> obtenerEmpresaSunat(@QueryParam("nroRuc") String nroRuc){
	  Connection cnx = this.config.txIni();
	  Map<String, Object> mapOut = new HashMap<String, Object>();
	  String response = "";
	  Date hoy = new Date();
	  Timestamp hoyts = new Timestamp(hoy.getTime());
	  Map<String, Object> mapEmpresa = new HashMap<String, Object>();
	  mapOut = SqlUtil.selectUnico(schGestion, "tbl_man_empresa", cnx, "empresa_nroruc", nroRuc);
      if(mapOut == null) {    	  
    	  try {
    		  URL url = new URL("https://api.apis.net.pe/v2/sunat/ruc?numero=" + nroRuc);
              HttpURLConnection connection = (HttpURLConnection) url.openConnection();
              connection.setRequestMethod("GET");
              connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
              connection.addRequestProperty("Authorization", "Bearer apis-token-10201.WOTduxgAqiGlp9a-DNvfhpnWJpB62uj-");
              connection.setDoOutput(true);
              try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), "utf-8"))) {
                  StringBuilder responseBuilder = new StringBuilder();
                  String responseLine;
                  while ((responseLine = br.readLine()) != null) {
                      responseBuilder.append(responseLine.trim());
                  }
                  response = responseBuilder.toString();
              }
    	  } catch (Exception e) {
              e.printStackTrace();
              throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "Error al consultar servicio Sunat.");
    	  }
    	  
          JsonReader jsonReader = Json.createReader(new StringReader(response));
          JsonValue jsonValue = jsonReader.readValue();
          JsonObject jsonObject = jsonValue.asJsonObject();

    	  mapEmpresa.put("razonSocial", String.valueOf(jsonObject.getString("razonSocial")));
    	  mapEmpresa.put("nombreComercial", String.valueOf(jsonObject.getString("razonSocial")));
    	  mapEmpresa.put("direccion", String.valueOf(jsonObject.getString("direccion")));
    	  mapEmpresa.put("ubigeo", String.valueOf(jsonObject.getString("ubigeo")));
    	  mapEmpresa.put("estado", String.valueOf(jsonObject.getString("estado")));
    	  
      }else {
    	  mapEmpresa.put("razonSocial", String.valueOf(mapOut.get("empresa_razonsocial").toString()));
    	  mapEmpresa.put("nombreComercial", String.valueOf(mapOut.get("empresa_nombrecomercial").toString()));
    	  mapEmpresa.put("direccion", String.valueOf(mapOut.get("empresa_direccion").toString()));
    	  mapEmpresa.put("ubigeo", String.valueOf(mapOut.get("empresa_ubigeografica").toString()));
    	  mapEmpresa.put("estado", String.valueOf("ACTIVO"));
      }
	  this.config.txFin(cnx);
	  this.config.cerrarCnx(cnx);
      return mapEmpresa;
  }
  
  
  
  
  @GET
  @Path("listarFamiliaresTitular")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public List<Map<String, Object>> listarFamiliaresTitular(@QueryParam("codTitular") int codTitular){
	    Connection cnx = this.config.cnx();
	    Object [] paramEmpty = new Object [] { codTitular };
	    List<Map<String, Object>> mapPersona = SqlUtilData.execSelect(sPersonaFamiliares, cnx, paramEmpty);
	    
	    if(mapPersona == null || mapPersona.isEmpty()) {
			  throw UtilResponse.rsException(Response.Status.OK, "No hay familiares registrador para el titular.");
	    }
	    
	    List<Map<String, Object>> lst = new ArrayList<>();
	    
	    for (Map<String, Object> map : mapPersona) {
	    	 Map<String, Object> mapPersonaDetail = new HashMap<String, Object>();
	    	 mapPersonaDetail.put("perCod", map.get(schPersonaCod));
	 	     mapPersonaDetail.put("perNombre", map.get(schPersonaNom1.toString()) + " " + map.get(schPersonaNom2.toString()) + " " + map.get(schPersonaApePat.toString()) + " " + map.get(schPersonaApeMat.toString()));
	    	 mapPersonaDetail.put("perNroDoc", map.get(schPersonaNroDoc));
	    	 mapPersonaDetail.put("perTipoDoc", map.get(schPersonaTipoDoc));
	    	 mapPersonaDetail.put("perNroCelular", map.get(schPersonaNroCelular));
	    	 mapPersonaDetail.put("perGenero", map.get(schPersonaSexo));	    	 
	    	 mapPersonaDetail.put("perParentesco", map.get(schFamiliarParentesco));
	    	 mapPersonaDetail.put("perDireccion", map.get(schPersonaDireccion));
	    	 mapPersonaDetail.put("perFNacimiento", map.get(schPersonaFNacimiento));
	    	 lst.add(mapPersonaDetail);	    	 
		}	    	    
	    this.config.cerrarCnx(cnx);
	    return lst;
  }
  
  @POST
  @Path("actualizarTokenCarga")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Map<String, Object> enviarTokenCarga (Map<String, Object> mapIn){
	    Connection cnx = null;
	    Map<String, Object> mapResponse = new HashMap<>();
	    try {
	        cnx = this.config.txIni();
	        String token = Mapo.mstring(mapIn, "tokenCarga");
	        String code = Mapo.mstring(mapIn, "code");	
	        
	        // Validar los valores
	        if (token == null || code == null) {
	            mapResponse.put("descripcion", "Token o código no pueden ser nulos.");
	            return mapResponse;
	        }
	        
	        Date hoy = new Date();
	        Timestamp hoyts = new Timestamp(hoy.getTime());
	        
	        Map<String, Object> updToken = new HashMap<>();
	        updToken.put("cmedicapro_hash", code);
	        updToken.put("cmedicapro_token", token);
	        updToken.put("cmedicapro_estado", Integer.valueOf(2));
	        updToken.put("cmedicapro_usrauditoria", this.requestData.getUsuario20());
	        updToken.put("cmedicapro_ipauditoria", this.requestData.getRemoteAddress());
	        updToken.put("cmedicapro_fauditoria", hoyts);
	        
	        SqlUtilData.update(schGestion, "tbl_sia_cmedicapro", updToken, "cmedicapro_hash", cnx);
	        
	        this.config.txFin(cnx);
	        mapResponse.put("descripcion", "Se ha actualizado el campo correctamente.");
	    } catch (Exception e) {
	        if (cnx != null) {
	            this.config.txFin(cnx);
	        }
	        mapResponse.put("descripcion", "Error al actualizar el campo: " + e.getMessage());
	    } finally {
	        if (cnx != null) {
	            this.config.cerrarCnx(cnx);
	        }
	    }
	    return mapResponse;
  }
  
  @GET
  @Path("eliminarVentaWsp")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Map<String, Object> eliminarVentaWsp(@QueryParam("code") String code) {
	    Map<String, Object> mapResponse = new HashMap<>();
	    
	    // Validar que el código no sea nulo o vacío
	    if (code == null || code.isEmpty()) {
	        mapResponse.put("descripcion", "El código no puede estar vacío.");
	        mapResponse.put("success", false);
	        return mapResponse;
	    }

	    Connection cnx = null;
	    try {
	        cnx = this.config.txIni();
	        Map<String, Object> mapVenta = SqlUtilData.selectUnico("sch_gestion", "tbl_sia_cmedicapro", cnx, "cmedicapro_hash", code);

	        if (mapVenta != null && mapVenta.get("cmedicapro_token") == null) {
	            SqlUtilData.delete("sch_gestion", "tbl_sia_cmedicapro", "cmedicapro_hash", code, cnx);
	            mapResponse.put("descripcion", "Se ha eliminado el campo correctamente.");
	            mapResponse.put("success", true);
	        } else {
	            mapResponse.put("descripcion", "No hay una venta registrada para el code");
	            mapResponse.put("success", false);
	        }
	    } catch (Exception e) {
	        // Manejar excepciones y devolver un mensaje de error
	        mapResponse.put("descripcion", "Error al eliminar la venta: " + e.getMessage());
	        mapResponse.put("success", false);
	    } finally {
	        // Asegurarse de cerrar la conexión en el bloque finally
	        if (cnx != null) {
	            this.config.txFin(cnx);
	            this.config.cerrarCnx(cnx);
	        }
	    }
	    
	    return mapResponse;
	}
  
  
  
  @POST
  @Path("actualizarInformacionPaciente")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Map<String, Object> actualizarInformacionPaciente(Map<String, Object> mapIn){
	    Connection cnx = this.config.txIni();
	 	Date hoy = new Date();
	    Timestamp hoyts = new Timestamp(hoy.getTime());
	    Integer perCod = Mapo.mint(mapIn, "perCod");
	    Integer perTipoDoc = Mapo.mint(mapIn, "perTipoDoc");
	    String perNroDoc = Mapo.mstring(mapIn, "perNroDoc");
	    String perNom1= Mapo.mstring(mapIn, "perNom1").trim().toUpperCase();
	    String perNom2 = Mapo.mstring(mapIn, "perNom2").trim().toUpperCase();
	    String apPaterno = Mapo.mstring(mapIn, "perApePat").trim().toUpperCase();
	    String apMaterno = Mapo.mstring(mapIn, "perApeMat").trim().toUpperCase();
	    String perNroCelular = Mapo.mstring(mapIn, "perNumCel");
	    String perGenero = Mapo.mstring(mapIn, "perGen");
	    Date perFNacimiento = Mapo.mdate(mapIn, "perFNacimiento");
	    String perDireccion = Mapo.mstring(mapIn, "perDireccion").toUpperCase();
	    
	    Map<String, Object> mapPersona = new HashMap<String, Object>();
    	mapPersona.put(schPersonaCod, perCod);
    	mapPersona.put(schPersonaApePat, apPaterno);
    	mapPersona.put(schPersonaApeMat, apMaterno);
    	mapPersona.put(schPersonaNom1, perNom1);
    	mapPersona.put(schPersonaNom2, perNom2);
    	mapPersona.put(schPersonaSexo, perGenero);
    	mapPersona.put(schPersonaTipoDoc, perTipoDoc);
    	mapPersona.put(schPersonaNroDoc, perNroDoc);
    	mapPersona.put(schPersonaNroCelular, perNroCelular);
    	mapPersona.put(schPersonaDireccion, perDireccion);
    	//mapPersona.put(schPersonaEmail, perEmail);
    	mapPersona.put(schPersonaFNacimiento, new java.sql.Date(perFNacimiento.getTime()));
    	mapPersona.put(schPersonaUsrAuditoria, this.requestData.getUsuario20());
    	mapPersona.put(schPersonaIpAuditoria, this.requestData.getRemoteAddress());
    	mapPersona.put(schPersonaFAuditoria, hoyts);
	    
    	SqlUtilData.update(schGestion, schTblPersona, mapPersona, schPersonaCod, cnx);
	    this.config.txFin(cnx);
	    this.config.cerrarCnx(cnx);
	    mapPersona.clear();	    
	    mapPersona.put("descripcion", "Se ha actualizado al paciente correctamente");
	    mapPersona.put("codPersona", perCod);
	    mapPersona.put("success", true);
	    return mapPersona;
  }
  
  @POST
  @Path("acutalizarPassword")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Map<String, Object> acutalizarPassword(Map<String, Object> mapIn){
	  
	  
	  
	    Connection cnx = this.config.txIni();
	 	Date hoy = new Date();
	    Timestamp hoyts = new Timestamp(hoy.getTime());
	    Integer perCod = Mapo.mint(mapIn, "perCod");
	    String perEmail = Mapo.mstring(mapIn, "perEmail").trim();
	    String perAntiguaPass= Mapo.mstring(mapIn, "perAntiguaPass").trim();
	    String perNuevaPass = Mapo.mstring(mapIn, "perNuevaPass").trim();
	    
	    Map<String, Object> mapPersona = new HashMap<String, Object>();
	    
	    mapPersona = SqlUtilData.selectUnico(schGestion, schTblUsuario, cnx, schUsuarioEmail, perEmail, schUsuarioCodPersona, perCod);
	    
	    if(mapPersona == null) {
	    	throw UtilResponse.rsException(Response.Status.CONFLICT, "El correo ingresado no coincide con el registrado.");
	    }
	    
	    mapPersona.clear();
	    
	    mapPersona = SqlUtilData.selectUnico(schGestion, schTblUsuario, cnx, schUsuarioPassword, SqlUtil.getMd5(perAntiguaPass), schUsuarioCodPersona, perCod);
	    
	    if(mapPersona == null) {
	    	throw UtilResponse.rsException(Response.Status.CONFLICT, "La contraseña ingresada no coincide con la registrada.");
	    }
	    
	    mapPersona.clear();
	    
    	mapPersona.put(schUsuarioCodPersona, perCod);
    	mapPersona.put(schUsuarioPassword, SqlUtil.getMd5(perNuevaPass));
    	mapPersona.put(schUsuarioUsrAuditoria, this.requestData.getUsuario20());
    	mapPersona.put(schUsuarioIpAuditoria, this.requestData.getRemoteAddress());
    	mapPersona.put(schUsuarioFAuditoria, hoyts);
	    
    	SqlUtilData.update(schGestion, schTblUsuario, mapPersona, schUsuarioCodPersona, cnx);
	    this.config.txFin(cnx);
	    this.config.cerrarCnx(cnx);
	    mapPersona.clear();	    
	    mapPersona.put("descripcion", "Se ha actualizado la contraseña correctamente.");
	    mapPersona.put("codPersona", perCod);
	    mapPersona.put("success", true);
	    return mapPersona;
  }
  
  @GET
  @Path("obtenerDatosPaciente")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Map<String, Object> obtenerDatosPaciente(@QueryParam("codPersona") int codPersona){
	    Connection cnx = this.config.cnx();
	    //Object [] paramEmpty = new Object [] { codPersona };
	    Map<String, Object> mapPersona = SqlUtilData.selectUnico(schGestion, schTblPersona, cnx, schPersonaCod, Integer.valueOf(codPersona));
	    Map<String, Object> mapPersonaDetail = new HashMap<String, Object>();
	    
	    if(mapPersona == null) {
			  throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "No hay datos registrados para este paciente.");
	    }
	    
	    mapPersonaDetail.put("perCod",mapPersona.get(schPersonaCod));
	    mapPersonaDetail.put("perFullName", mapPersona.get(schPersonaNom1.toString()) + " " + mapPersona.get(schPersonaNom2.toString()) + " " + mapPersona.get(schPersonaApePat.toString()) + " " + mapPersona.get(schPersonaApeMat.toString()));
	    mapPersonaDetail.put("perNombre1", mapPersona.get(schPersonaNom1));
	    mapPersonaDetail.put("perNombre2", mapPersona.get(schPersonaNom2));
	    mapPersonaDetail.put("perApePat", mapPersona.get(schPersonaApePat));
	    mapPersonaDetail.put("perApeMat", mapPersona.get(schPersonaApeMat));
	    mapPersonaDetail.put("perDireccion",mapPersona.get(schPersonaDireccion));	    	    
	    mapPersonaDetail.put("perCivil",mapPersona.get(schPersonaECivil));
	    mapPersonaDetail.put("perEmail",mapPersona.get(schPersonaEmail));
	    mapPersonaDetail.put("perEstado",mapPersona.get(schPersonaEstado));
	    mapPersonaDetail.put("perFNacimiento",mapPersona.get(schPersonaFNacimiento));
	    mapPersonaDetail.put("perNroCelular",mapPersona.get(schPersonaNroCelular));
	    mapPersonaDetail.put("perNroDoc",mapPersona.get(schPersonaNroDoc));
	    mapPersonaDetail.put("perNroRuc",mapPersona.get(schPersonaNroRuc));
	    mapPersonaDetail.put("perNroTel",mapPersona.get(schPersonaNroTele));
	    mapPersonaDetail.put("perGenero",mapPersona.get(schPersonaSexo));
	    mapPersonaDetail.put("perTipoDoc",mapPersona.get(schPersonaTipoDoc));
	    mapPersonaDetail.put("perUbigeo",mapPersona.get(schPersonaUbiGeo));
	    this.config.cerrarCnx(cnx);
	    return mapPersonaDetail;
  }
  
  @GET
  @Path("validarCodeVenta")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Map<String, Object> validarCodeVenta(@QueryParam("code") String codVenta){
	    Connection cnx = this.config.cnx();
	    //Object [] paramEmpty = new Object [] { codPersona };
	    Map<String, Object> mapCode = SqlUtilData.selectUnico(schGestion, "tbl_sia_cmedicapro", cnx, "cmedicapro_hash", codVenta);
	    Map<String, Object> mapResponse = new HashMap<String, Object>();
	    
	    if(mapCode == null) {
	    	throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "No hay orden de cita registrada.");
	    }
	    
	    if(mapCode.get("cmedicapro_token") != null) {
	    	throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "La orden ya fue pagada.");
	    }
	    
	    
	    this.config.cerrarCnx(cnx);
	    
	    mapResponse.put("existe", true);	    
	    return mapResponse;
  }
  
  @GET
  @Path("historialCitas")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Map<String, Object> historialCitas(@QueryParam("codPersona") int codPersona,@QueryParam("year") String year,@QueryParam("month") String month, @QueryParam("codEstado") Integer codEstado){
	    Connection cnx = this.config.cnx();
	    String fecha = year + month;
	    List<Map<String, Object>> mapCitaMedica = null;
	    Object [] paramEmpty = new Object [] { fecha,  Integer.valueOf(codPersona) };
	    if(codEstado != null) {
	    	paramEmpty = new Object [] { fecha,  Integer.valueOf(codPersona), Integer.valueOf(codEstado) };
	    	mapCitaMedica = SqlUtilData.execSelect(sCitaProPa,cnx, paramEmpty);
	    }else {
	    	
		    mapCitaMedica = SqlUtilData.execSelect(sCitaMedica,cnx, paramEmpty);
	    }

	    List<Map<String, Object>> mapCita = new ArrayList<Map<String,Object>>();
	    Map<String, Object> mapResponse = new HashMap<String, Object>();
	    for (Map<String, Object> map : mapCitaMedica) {
	    	Map<String, Object> mapPersonaDetail = new HashMap<String, Object>();
	    	mapPersonaDetail.put("cmediCod", map.get(schMediCod));	    	
	    	mapPersonaDetail.put("cmediPaciente", map.get(schMediPaciente));
	    	mapPersonaDetail.put("cmediProfGenero", map.get(schPersonaSexo));
	    	mapPersonaDetail.put("cmediProfesional", map.get(schMediProfesional));
	    	mapPersonaDetail.put("cmediEspecialidad", map.get(schMediEspecialidad));
	    	mapPersonaDetail.put("cmediFechaCita", map.get(schMediFCita));
	    	mapPersonaDetail.put("cmediDuracion", map.get(schMediDuracion));
	    	mapPersonaDetail.put("cmediNroTurno", map.get(schMediNroTurno));
	    	mapPersonaDetail.put("cmediFechaAsistencia", map.get(schMediFAsistencia));
	    	mapPersonaDetail.put("cmediEstado", map.get(schMediEstado));
	    	mapCita.add(mapPersonaDetail);
		}
	    mapResponse.put("descripcion", "Se han encontrado resultados para esta fecha.");
	    mapResponse.put("success", true);
	    mapResponse.put("listaDeCitas", mapCita);
	    this.config.cerrarCnx(cnx);
	    return mapResponse;
  }
  
  @GET
  @Path("sedesClinica")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public List<Map<String, Object>> obtenerSedes(){
	    Connection cnx = this.config.cnx();
	    List<Map<String, Object>> lst = new ArrayList<>();
	    Object [] paramEmpty = new Object [] {};
	    List<Map<String, Object>> lstEspecialidades = SqlUtilData.execSelect(sListaSedes, cnx, paramEmpty);
	    for (Map<String, Object> esp : lstEspecialidades) {
	      Map<String, Object> out = new HashMap<>();
	      out.put("codSede", esp.get("codigo"));
	      out.put("sedeDescripcion", esp.get("sede"));
	      out.put("sedeDireccion", esp.get("direccion"));
	      out.put("planNegocio", esp.get("negocio"));
	      lst.add(out);
	    } 
	    this.config.cerrarCnx(cnx);
	    return lst;
  }
  
  @GET
  @Path("obtenerPrecioEspecialidad")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Map<String, Object> obtenerPrecioEspecialidad(@QueryParam("codPlan") int codPlan, @QueryParam("codEsp") int codEsp,@QueryParam("codOrg") int codOrg){
      Connection conn = this.config.cnx();
	  Object [] parametros = new Object [] {Integer.valueOf(codPlan), Integer.valueOf(codEsp), Integer.valueOf(codOrg)};
	  Map<String, Object> tarifario = SqlUtilData.execSelectUnico(sTarifarioEspecialidad, conn, parametros);
	  Map<String, Object> infoTarifario = new HashMap<String, Object>();
	  if(tarifario == null) {
	  		parametros = new Object [] {Integer.valueOf(codPlan), Integer.valueOf(0), Integer.valueOf(codOrg)};
	  		tarifario = SqlUtilData.execSelectUnico(sTarifarioEspecialidad, conn, parametros);
	  }
	  
	  infoTarifario.put("codPlanNegocioDet", tarifario.get("planegociodet_codigo"));
	  infoTarifario.put("codPlanNegocio", tarifario.get("planegociodet_codplanego"));
	  infoTarifario.put("codTarifario", tarifario.get("planegociodet_codtarifario"));
	  infoTarifario.put("precio", tarifario.get("planegociodet_precio"));
	  infoTarifario.put("precioFijo", tarifario.get("planegociodet_pfijo"));
	  infoTarifario.put("codEstado", tarifario.get("planegociodet_estado"));
	  infoTarifario.put("codOrg", tarifario.get("planegociodet_codorg"));
	  infoTarifario.put("tpTarifario", tarifario.get("planegociodet_tptarifario"));
	  infoTarifario.put("tpCalculo", tarifario.get("planegociodet_tpcalculo"));
	  infoTarifario.put("descuento", tarifario.get("planegociodet_descuento"));
	  infoTarifario.put("valDsc2", tarifario.get("planegociodet_valdcto2"));
	  infoTarifario.put("codLPrecio", tarifario.get("planegociodet_codlprecio"));		 
	  this.config.cerrarCnx(conn);
	  return infoTarifario;
  }
  
  @POST
  @Path("registrarFamiliar")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Map<String, Object> registrarFamiliar(Map<String, Object> mapFam){
	Connection cnx = this.config.txIni();
 	Date hoy = new Date();
    Timestamp hoyts = new Timestamp(hoy.getTime());
    String codTitular = Mapo.mstring(mapFam, "codTitular");
    String apPaterno = Mapo.mstring(mapFam, "perApPaterno");
    apPaterno = apPaterno.trim().toUpperCase();
    String apMaterno = Mapo.mstring(mapFam, "perApMaterno");
    apMaterno = apMaterno.trim().toUpperCase();
    String perNom1 = Mapo.mstring(mapFam, "perNom1").trim().toUpperCase();
    String perNom2 = Mapo.mstring(mapFam, "perNom2").trim().toUpperCase();
    String perGenero = Mapo.mstring(mapFam, "perGenero");
    Integer perTipoDoc = Mapo.mint(mapFam, "perTipoDoc");
    String perNroDoc = Mapo.mstring(mapFam, "perNroDoc");
    String perNroCelular = Mapo.mstring(mapFam, "perNumCelular");
    String perDireccion = Mapo.mstring(mapFam, "perDireccion").toUpperCase();
    String perEmail = Mapo.mstring(mapFam, "perEmail");
    Date perFNacimiento = Mapo.mdate(mapFam, "perFNacimiento");
    Integer codParentesco = Mapo.mint(mapFam, "codParentesco");
    Object[] parametros = new Object[] {apPaterno, apMaterno, perNroDoc, perTipoDoc};
    Map<String, Object> mapResponse = new HashMap<String, Object>();
    int famCod = 0;
    int famPCod = 0;
    int famHc = 0;
    Map<String, Object> mapPer = SqlUtilData.execSelectUnico("SELECT * FROM sch_gestion.tbl_man_persona WHERE persona_apaterno = ? AND persona_amaterno = ? AND persona_nrodocumento = ? AND persona_tpdocumento = ?;", cnx, parametros);
    Map<String, Object> mapPersona = new HashMap<String, Object>();
    if(mapPer == null){
    	mapPersona.put(schPersonaApePat, apPaterno);
    	mapPersona.put(schPersonaApeMat, apMaterno);
    	mapPersona.put(schPersonaNom1, perNom1);
    	mapPersona.put(schPersonaNom2, perNom2);
    	mapPersona.put(schPersonaSexo, perGenero);
    	mapPersona.put(schPersonaTipoDoc, perTipoDoc);
    	mapPersona.put(schPersonaNroDoc, perNroDoc);
    	mapPersona.put(schPersonaNroCelular, perNroCelular);
    	mapPersona.put(schPersonaDireccion, perDireccion);
    	mapPersona.put(schPersonaEmail, perEmail);
    	mapPersona.put(schPersonaFNacimiento, new java.sql.Date(perFNacimiento.getTime()));
    	mapPersona.put(schPersonaUsrRegistro, this.requestData.getUsuario20());
    	mapPersona.put(schPersonaIpRegistro, this.requestData.getRemoteAddress());
    	mapPersona.put(schPersonaFRegistro, hoyts);
    	mapPersona.put(schPersonaUsrAuditoria, this.requestData.getUsuario20());
    	mapPersona.put(schPersonaIpAuditoria, this.requestData.getRemoteAddress());
    	mapPersona.put(schPersonaFAuditoria, hoyts);
    	
    	famCod = ((Integer)SqlUtilData.insert(schGestion, schTblPersona, mapPersona, cnx)).intValue();
    	mapPersona.clear();
    	
    	mapPersona.put(schFamiliarCodFamiliar, codTitular);
    	mapPersona.put(schFamiliarCodParentesco, codParentesco);
    	mapPersona.put(schFamiliarCodPersona, famCod);
    	mapPersona.put(schFamiliarFAudi, hoyts);
    	mapPersona.put(schFamiliarFReg, hoyts);
    	mapPersona.put(schFamiliarIpAudi, this.requestData.getRemoteAddress());
    	mapPersona.put(schFamiliarIpReg, this.requestData.getRemoteAddress());
    	mapPersona.put(schFamiliarUsrReg, this.requestData.getUsuario20());
    	mapPersona.put(schFamiliarUsrAudi, this.requestData.getUsuario20());
    	
    	famPCod = ((Integer)SqlUtilData.insert(schGestion, schTblPFamiliar, mapPersona, cnx)).intValue();
    	mapPersona.clear();
    	
    	mapPersona.put(schPacienteCod, famCod);
    	mapPersona.put(schPacienteNroHistoria, perNroDoc);
    	mapPersona.put(schPacienteCodApo, codTitular);
    	mapPersona.put(schPacienteCodParentesco, codParentesco);
    	mapPersona.put(schPacienteCInformado, Integer.valueOf(0));
    	mapPersona.put(schPacienteCodOrg, Integer.valueOf(1));
    	mapPersona.put(schPacienteFRegistro, hoyts);
    	mapPersona.put(schPacienteUsrReg, this.requestData.getUsuario20());
    	mapPersona.put(schPacienteIpReg, this.requestData.getRemoteAddress());
    	mapPersona.put(schPacienteFAuditoria, hoyts);
    	mapPersona.put(schPacienteUsrAudi, this.requestData.getUsuario20());
    	mapPersona.put(schPacienteIpAudi, this.requestData.getRemoteAddress());
    	/*mapPersona.put(schPacienteRefAtendido, Integer.valueOf(0));
    	mapPersona.put(schPacienteRefFace, Integer.valueOf(0));
    	mapPersona.put(schPacienteRefMedico,Integer.valueOf(0));
    	mapPersona.put(schPacienteRefOtro,Integer.valueOf(0));
    	mapPersona.put(schPacienteRefPersona,Integer.valueOf(0));
    	mapPersona.put(schPacienteRefPubli, Integer.valueOf(0));
    	mapPersona.put(schPacienteRefRadio, Integer.valueOf(0));
    	mapPersona.put(schPacienteRefVolan, Integer.valueOf(0));*/
    	mapPersona.put("paciente_valhclinica", Integer.valueOf(0));
    	
    	famHc = ((Integer)SqlUtilData.insert(schGestion, schTblPaciente, mapPersona, cnx)).intValue();
    	
    }else{
    	
    	
    	String codPersona =  mapPer.get(schPersonaCod).toString();
    	if(codPersona.equals(codTitular)) {
    		throw UtilResponse.rsException(Response.Status.OK, "No puedes registrar al titular como un familiar.");
    	}
    	
		mapPer = SqlUtilData.selectUnico(schGestion, schTblPFamiliar , cnx, schFamiliarCodFamiliar, codTitular, schFamiliarCodPersona, codPersona );
		
		if(mapPer != null) {
			throw UtilResponse.rsException(Response.Status.OK, "Ya tienes registrado a este familiar.");
		}
		
    	mapPer = SqlUtilData.selectUnico(schGestion, schTblPaciente , cnx, schPacienteNroHistoria, perNroDoc);
    	if(mapPer == null){
    		mapPersona.put(schPacienteCod, codPersona);
    	    mapPersona.put(schPacienteNroHistoria, perNroDoc);
	    	mapPersona.put(schPacienteCodApo, codTitular);
	    	mapPersona.put(schPacienteCodParentesco, codParentesco);
	    	mapPersona.put(schPacienteCInformado, Integer.valueOf(0));
	    	mapPersona.put(schPacienteCodOrg, Integer.valueOf(1));
	    	mapPersona.put(schPacienteFRegistro, hoyts);
	    	mapPersona.put(schPacienteUsrReg, this.requestData.getUsuario20());
	    	mapPersona.put(schPacienteIpReg, this.requestData.getRemoteAddress());
	    	mapPersona.put(schPacienteFAuditoria, hoyts);
	    	mapPersona.put(schPacienteUsrAudi, this.requestData.getUsuario20());
	    	mapPersona.put(schPacienteIpAudi, this.requestData.getRemoteAddress());
	    	/*mapPersona.put(schPacienteRefAtendido, Integer.valueOf(0));
	    	mapPersona.put(schPacienteRefFace, Integer.valueOf(0));
	    	mapPersona.put(schPacienteRefMedico,Integer.valueOf(0));
	    	mapPersona.put(schPacienteRefOtro,Integer.valueOf(0));
	    	mapPersona.put(schPacienteRefPersona,Integer.valueOf(0));
	    	mapPersona.put(schPacienteRefPubli, Integer.valueOf(0));
	    	mapPersona.put(schPacienteRefRadio, Integer.valueOf(0));
	    	mapPersona.put(schPacienteRefVolan, Integer.valueOf(0));*/
	    	mapPersona.put("paciente_valhclinica", Integer.valueOf(0));
	    	
    		famHc = ((Integer)SqlUtilData.insert(schGestion, schTblPaciente, mapPersona, cnx)).intValue();
    		mapPersona.clear();
    		
    		mapPer = SqlUtilData.selectUnico(schGestion, schTblPFamiliar , cnx, schFamiliarCodFamiliar, codTitular, schFamiliarCodPersona, codPersona );
    		
    		if(mapPer == null){		
    		    mapPersona.put(schFamiliarCodFamiliar, codTitular);
		    	mapPersona.put(schFamiliarCodParentesco, codParentesco);
		    	mapPersona.put(schFamiliarCodPersona, codPersona);
		    	mapPersona.put(schFamiliarFAudi, hoyts);
		    	mapPersona.put(schFamiliarFReg, hoyts);
		    	mapPersona.put(schFamiliarIpAudi, this.requestData.getRemoteAddress());
		    	mapPersona.put(schFamiliarIpReg, this.requestData.getRemoteAddress());
		    	mapPersona.put(schFamiliarUsrReg, this.requestData.getUsuario20());
		    	mapPersona.put(schFamiliarUsrAudi, this.requestData.getUsuario20());
		    	
		    	famPCod = ((Integer)SqlUtilData.insert(schGestion, schTblPFamiliar, mapPersona, cnx)).intValue();
		    	mapPersona.clear();
    		}else{
    		    mapPersona.put(schFamiliarCod, mapPer.get(schFamiliarCod));
    		    mapPersona.put(schFamiliarCodFamiliar, codTitular);
		    	mapPersona.put(schFamiliarCodParentesco, codParentesco);
		    	mapPersona.put(schFamiliarCodPersona, codPersona);
		    	mapPersona.put(schFamiliarFAudi, hoyts);
		    	mapPersona.put(schFamiliarIpAudi, this.requestData.getRemoteAddress());
		    	mapPersona.put(schFamiliarUsrAudi, this.requestData.getUsuario20());
		    	
		    	SqlUtilData.update(schGestion, schTblPFamiliar, mapPersona, schFamiliarCod,cnx);
		    	mapPersona.clear();
    		
    		}

    	}
    	else{
    		mapPersona.put(schPacienteCod, codPersona);
	    	mapPersona.put(schPacienteCodApo, codTitular);
	    	mapPersona.put(schPacienteCodParentesco, codParentesco);
	    	mapPersona.put(schPacienteFAuditoria, hoyts);
	    	mapPersona.put(schPacienteUsrAudi, this.requestData.getUsuario20());
	    	mapPersona.put(schPacienteIpAudi, this.requestData.getRemoteAddress());
	    
    		SqlUtilData.update(schGestion, schTblPaciente, mapPersona, schPacienteCod ,cnx);
    		mapPersona.clear();
    		
    		mapPer = SqlUtilData.selectUnico(schGestion, schTblPFamiliar , cnx, schFamiliarCodFamiliar, codTitular, schFamiliarCodPersona, codPersona );
    		
    		if(mapPer == null){		
    		    mapPersona.put(schFamiliarCodFamiliar, codTitular);
		    	mapPersona.put(schFamiliarCodParentesco, codParentesco);
		    	mapPersona.put(schFamiliarCodPersona, codPersona);
		    	mapPersona.put(schFamiliarFAudi, hoyts);
		    	mapPersona.put(schFamiliarFReg, hoyts);
		    	mapPersona.put(schFamiliarIpAudi, this.requestData.getRemoteAddress());
		    	mapPersona.put(schFamiliarIpReg, this.requestData.getRemoteAddress());
		    	mapPersona.put(schFamiliarUsrReg, this.requestData.getUsuario20());
		    	mapPersona.put(schFamiliarUsrAudi, this.requestData.getUsuario20());
		    	
		    	famPCod = ((Integer)SqlUtilData.insert(schGestion, schTblPFamiliar, mapPersona, cnx)).intValue();
		    	mapPersona.clear();
    		}else{
    		    mapPersona.put(schFamiliarCod, mapPer.get(schFamiliarCod));
    		    mapPersona.put(schFamiliarCodFamiliar, codTitular);
		    	mapPersona.put(schFamiliarCodParentesco, codParentesco);
		    	mapPersona.put(schFamiliarCodPersona, codPersona);
		    	mapPersona.put(schFamiliarFAudi, hoyts);
		    	mapPersona.put(schFamiliarIpAudi, this.requestData.getRemoteAddress());
		    	mapPersona.put(schFamiliarUsrAudi, this.requestData.getUsuario20());
		    	
		    	SqlUtilData.update(schGestion, schTblPFamiliar, mapPersona, schFamiliarCodFamiliar  ,cnx);
		    	mapPersona.clear();
    		
    		}
    	}
    }
    this.config.txFin(cnx);
    this.config.cerrarCnx(cnx);
    mapResponse.put("descripcion", "Se registro al familiar correctamente.");
    mapResponse.put("newPersonCod", famCod);
    mapResponse.put("newFamCod", famPCod);
    mapResponse.put("newFamHcCod", famHc);
    return mapResponse;
    
  }
  
  @POST
  @Path("registrarPersona")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Map<String, Object> registrarPersona(Map<String, Object> mapFam){
	Connection cnx = this.config.txIni();
 	Date hoy = new Date();
    Timestamp hoyts = new Timestamp(hoy.getTime());
    String apPaterno = Mapo.mstring(mapFam, "perApPaterno");
    apPaterno = apPaterno.trim().toUpperCase();
    String apMaterno = Mapo.mstring(mapFam, "perApMaterno");
    apMaterno = apMaterno.trim().toUpperCase();
    String perNom1 = Mapo.mstring(mapFam, "perNom1").trim().toUpperCase();
    String perNom2 = Mapo.mstring(mapFam, "perNom2").trim().toUpperCase();
    String perGenero = Mapo.mstring(mapFam, "perGenero");
    Integer perTipoDoc = Mapo.mint(mapFam, "perTipoDoc");
    String perNroDoc = Mapo.mstring(mapFam, "perNroDoc");
    String perNroCelular = Mapo.mstring(mapFam, "perNumCelular");
    String perDireccion = Mapo.mstring(mapFam, "perDireccion").toUpperCase();
    String perEmail = Mapo.mstring(mapFam, "perEmail");
    //Date perFNacimiento = Mapo.mdate(mapFam, "perFNacimiento");
    Date perFNacimiento = (Date) (mapFam.getOrDefault("perFNacimiento", hoy) == null ? hoy : hoy);
    Object[] parametros = new Object[] {apPaterno, apMaterno, perNroDoc, perTipoDoc, perNom1, perNom2};
    Map<String, Object> mapResponse = new HashMap<String, Object>();
    int famCod = 0;
    Map<String, Object> mapPer = SqlUtilData.execSelectUnico("SELECT * FROM sch_gestion.tbl_man_persona WHERE persona_apaterno = ? AND persona_amaterno = ? AND persona_nrodocumento = ? AND persona_tpdocumento = ? AND persona_nombre1 = ? AND persona_nombre2 = ?;", cnx, parametros);
    if(mapPer == null){
    	Map<String, Object> mapPersona = new HashMap<String, Object>();
    	mapPersona.put(schPersonaApePat, apPaterno);
    	mapPersona.put(schPersonaApeMat, apMaterno);
    	mapPersona.put(schPersonaNom1, perNom1);
    	mapPersona.put(schPersonaNom2, perNom2);
    	mapPersona.put(schPersonaSexo, perGenero);
    	mapPersona.put(schPersonaTipoDoc, perTipoDoc);
    	mapPersona.put(schPersonaNroDoc, perNroDoc);
    	mapPersona.put(schPersonaNroCelular, perNroCelular);
    	mapPersona.put(schPersonaDireccion, perDireccion);
    	mapPersona.put(schPersonaEmail, perEmail);
    	mapPersona.put(schPersonaFNacimiento, new java.sql.Date(perFNacimiento.getTime()));
    	mapPersona.put(schPersonaUsrRegistro, this.requestData.getUsuario20());
    	mapPersona.put(schPersonaIpRegistro, this.requestData.getRemoteAddress());
    	mapPersona.put(schPersonaFRegistro, hoyts);
    	mapPersona.put(schPersonaUsrAuditoria, this.requestData.getUsuario20());
    	mapPersona.put(schPersonaIpAuditoria, this.requestData.getRemoteAddress());
    	mapPersona.put(schPersonaFAuditoria, hoyts);
    	
    	famCod = ((Integer)SqlUtilData.insert(schGestion, schTblPersona, mapPersona, cnx)).intValue();
    }
    else {
    	famCod = ((Integer)mapPer.get("persona_codigo")).intValue();
        mapResponse.put("descripcion", "Persona ya registrada, se enviara los datos obtenidos.");
        mapResponse.put("personCod", famCod);
        return mapResponse;
    }
    this.config.txFin(cnx);
    this.config.cerrarCnx(cnx);
    mapResponse.put("descripcion", "Se registro al familiar correctamente.");
    mapResponse.put("newPersonCod", famCod);
    return mapResponse;
    
  }
  
  @POST
  @Path("registrarEmpresa")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Map<String, Object> registrarEmpresa(Map<String, Object> mapEmpresa){
	Connection cnx = this.config.txIni();
 	Date hoy = new Date();
    Timestamp hoyts = new Timestamp(hoy.getTime());
    String nombreEmpresa = Mapo.mstring(mapEmpresa, "nombreEmpresa");
    String numeroRuc = Mapo.mstring(mapEmpresa, "nroRuc");
    String direcionEmpresa = Mapo.mstring(mapEmpresa, "direccionEmpresa");
    String ubigeoEmpresa = Mapo.mstring(mapEmpresa, "ubigeoEmpresa");
    Map<String, Object> mapResponse = new HashMap<String, Object>();
    int empresaCod = 0;
    Map<String, Object> mapEmpr = SqlUtilData.selectUnico(schGestion, "tbl_man_empresa", cnx, "empresa_nroruc", numeroRuc);
    if(mapEmpr == null){
  	  	Map<String, Object> mapEmpresaReg = new HashMap<String, Object>();
	  	mapEmpresaReg.put("empresa_razonsocial", nombreEmpresa);
	  	mapEmpresaReg.put("empresa_tpdocumento", Integer.valueOf(6));
	  	mapEmpresaReg.put("empresa_nroruc", numeroRuc);
	  	mapEmpresaReg.put("empresa_nombrecomercial", nombreEmpresa);
	  	mapEmpresaReg.put("empresa_direccion", direcionEmpresa);
	  	mapEmpresaReg.put("empresa_ubigeografica", ubigeoEmpresa);
	  	mapEmpresaReg.put("empresa_usrregistro", this.requestData.getUsuario20());
	  	mapEmpresaReg.put("empresa_ipregistro", this.requestData.getRemoteAddress());
	  	mapEmpresaReg.put("empresa_fregistro", hoyts);
	  	mapEmpresaReg.put("empresa_usrauditoria", this.requestData.getUsuario20());
	  	mapEmpresaReg.put("empresa_ipauditoria", this.requestData.getRemoteAddress());
	  	mapEmpresaReg.put("empresa_fauditoria", hoyts);
	  	empresaCod = ((Integer)SqlUtilData.insert(schGestion, "tbl_man_empresa", mapEmpresaReg, cnx)).intValue();
    }
    else {
        this.config.txFin(cnx);
        this.config.cerrarCnx(cnx);
        empresaCod = ((Integer)mapEmpr.get("empresa_codigo")).intValue();
        mapResponse.put("descripcion", "Empresa ya registrada, se enviara los datos obtenidos.");
        mapResponse.put("empresaCod", empresaCod);
    	return mapResponse;
    }
    this.config.txFin(cnx);
    this.config.cerrarCnx(cnx);
    mapResponse.put("descripcion", "Se registro a la empresa correctamente.");
    mapResponse.put("empresaCod", empresaCod);
    return mapResponse;
    
  }
  
  
  @GET
  @Path("obtenerDatosSitets")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Map<String, Object> obtenerDatosSitets(@QueryParam("codAseguradora") int codAseguradora, @QueryParam("codPersona") int codPersona){
	  Integer aseguradora = Integer.valueOf(codAseguradora);
	  Integer persona = Integer.valueOf(codPersona);
	  Date hoy = new Date();
	  Timestamp hoyts = new Timestamp(hoy.getTime());
	  Connection cnx = this.config.cnx();
	  String response = "";
	  String inputJson = "";
	  Map<String, Object> mapOut = SqlUtil.selectUnico(schGestion, sTblAseguradora, cnx, "aseguradora_codigo", aseguradora);
	  System.out.println("COBERTURA: " + mapOut);
	  String codIafa = mapOut.get("aseguradora_codiafa").toString();
	  Object codAppObj = mapOut.get("aseguradora_codapp");
	  String coAplicativoTx = (codAppObj != null && !codAppObj.toString().isEmpty()) ? codAppObj.toString() : "123";
	  
	  mapOut = SqlUtil.selectUnico(schGestion, "tbl_sia_planegocio", cnx, "planegocio_codaseg", aseguradora);
	  Integer codPlanNegocio = Integer.valueOf(mapOut.get("planegocio_codigo").toString());
	  
	  mapOut.clear();  
	  mapOut = SqlUtil.selectUnico(schGestion, sTblOrgVal, cnx, "orgvalor_codigo", Integer.valueOf(1));
	  
	  String sitedsNonce = mapOut.get("orgvalor_sitedsnonce").toString();
	  String sitedsUser =  mapOut.get("orgvalor_sitedsuser").toString();
	  String sitedsPass =  mapOut.get("orgvalor_sitedspass").toString();
	  String idRemitente =  mapOut.get("orgvalor_idremitente").toString();
	  String caIPRESS = "2";
	  String noIPRESS =  mapOut.get("orgvalor_rsocial").toString();
	  String tiDoIPRESS =  String.valueOf(consultarParam(cnx, "CODIGO_TPDOC_RUC"));
	  String nuRucIPRESS =  mapOut.get("orgvalor_nrodoc").toString();
	  String idReceptor = codIafa.replace("40007", "20001");
	  
	  try {
		  inputJson = String.format("{\"sitedsNonce\":\"%s\",\"sitedsPassword\":\"%s\",\"sitedsUser\":\"%s\",\"idRemitente\":\"%s\",\"idReceptor\":\"%s\",\"caIPRESS\":\"%s\",\"noIPRESS\":\"%s\",\"tiDoIPRESS\":\"%s\",\"nuRucIPRESS\":\"%s\",\"nuRucRemitente\":\"%s\"}", 
				  sitedsNonce, sitedsPass, sitedsUser, idRemitente, idReceptor, caIPRESS, noIPRESS, tiDoIPRESS, nuRucIPRESS, nuRucIPRESS);
		  System.out.println(inputJson);
		  URL url = new URL("http://200.39.148.101:8190/sofia-ws-common/rs/srs/qoEntidadVinculada");
          HttpURLConnection connection = (HttpURLConnection) url.openConnection();
          connection.setRequestMethod("POST");
          connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
          connection.addRequestProperty("Authorization", "1tFTQwISn4c=");
          connection.setDoOutput(true);
          try (OutputStream os = connection.getOutputStream()) {
              byte[] input = inputJson.getBytes("utf-8");
              os.write(input, 0, input.length);
          }
          try (BufferedReader br = new BufferedReader(
                  new InputStreamReader(connection.getInputStream(), "utf-8"))) {
              StringBuilder responseBuilder = new StringBuilder();
              String responseLine;
              while ((responseLine = br.readLine()) != null) {
                  responseBuilder.append(responseLine.trim());
              }
              response = responseBuilder.toString();
          }
	  } catch (Exception e) {
          e.printStackTrace();
		  throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "Error al consultar el servicio EntVin.");
	  }
	  
	  
	  if(response == null || !response.contains("respuesta\":\"Y\"")) {
		  throw UtilResponse.rsException(Response.Status.UNAUTHORIZED, "El paciente no cuenta con afiliación al seguro.");
	  }
	  
	  
	  
	  mapOut = SqlUtil.selectUnico(schGestion, schTblPersona, cnx, schPersonaCod, persona);
	  
	  //String apPaternoPaciente = mapOut.get(schPersonaApePat).toString();
	  String apPaternoPaciente = "";
	  //String apMaternoPaciente = mapOut.get(schPersonaApeMat).toString();
	  String apMaternoPaciente = "";
	  String nombrePaciente = mapOut.get(schPersonaNom1).toString() + " " + mapOut.get(schPersonaNom2).toString();
	  String tipoDocPaciente = mapOut.get(schPersonaTipoDoc).toString();
	  String numeroDocPaciente = mapOut.get(schPersonaNroDoc).toString();
	  
	  try {
		  inputJson = String.format("{\"sitedsNonce\":\"%s\",\"sitedsPassword\":\"%s\",\"sitedsUser\":\"%s\",\"idRemitente\":\"%s\",\"idReceptor\":\"%s\",\"apPaternoPaciente\":\"%s\",\"apMaternoPaciente\":\"%s\",\"noPaciente\":\"%s\",\"tiDocumento\":\"%s\",\"nuDocumento\":\"%s\",\"nuRucRemitente\":\"%s\"}", 
				  sitedsNonce, sitedsPass, sitedsUser, idRemitente, idReceptor, apPaternoPaciente, apMaternoPaciente, nombrePaciente, tipoDocPaciente, numeroDocPaciente, nuRucIPRESS);
		  URL url = new URL("http://200.39.148.101:8190/sofia-ws-common/rs/srs/qlAseguradoPorNombre");
          HttpURLConnection connection = (HttpURLConnection) url.openConnection();
          connection.setRequestMethod("POST");
          connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
          connection.addRequestProperty("Authorization", "1tFTQwISn4c=");
          connection.setDoOutput(true);
          try (OutputStream os = connection.getOutputStream()) {
              byte[] input = inputJson.getBytes("utf-8");
              os.write(input, 0, input.length);
          }
          try (BufferedReader br = new BufferedReader(
                  new InputStreamReader(connection.getInputStream(), "utf-8"))) {
              StringBuilder responseBuilder = new StringBuilder();
              String responseLine;
              while ((responseLine = br.readLine()) != null) {
                  responseBuilder.append(responseLine.trim());
              }
              response = responseBuilder.toString();
          }
	  } catch (Exception e) {
          e.printStackTrace();
          throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "Error al consultar servicio ConNom.");
	  }
      JsonReader jsonReader = Json.createReader(new StringReader(response));
      JsonArray jsonArray = jsonReader.readArray();
      JsonObject jsonObject = null;
      String coAfPaciente = "";
      String caPaciente = "";
      String coEsPaciente = "";
      String tiDoPaciente = "";
      String nuDoPaciente = "";
      String nuContratoPaciente = "";
      String coProducto = "";
      String coDescripcion = "";
      String nuSCTR ="";
      String coParentesco ="";
      String nuPlan = "";
      String feNacimiento ="";
      String genero = "";
      String esMarital = "";
      String tiCaContratante = "";
      String noPaContratante = "";
      String noContratante = "";
      String noMaContratante = "";
      String tiDoContratante = "";
      String idReContratante = "";
      String coReContratante = "";
      boolean haySeguroSalud = false;
      for (int i = 0; i < jsonArray.size(); i++) {
    	 jsonObject = jsonArray.getJsonObject(i);
    	 coProducto = jsonObject.getString("coProducto");
         coEsPaciente = jsonObject.getString("coEsPaciente");
         nuDoPaciente = jsonObject.getString("nuDoPaciente");
         
         if(nuDoPaciente.equals(numeroDocPaciente) && coEsPaciente.equals("1")) {
              coAfPaciente = jsonObject.getString("coAfPaciente");
              caPaciente = jsonObject.getString("caPaciente");
              tiDoPaciente = jsonObject.getString("tiDoPaciente");
              nuContratoPaciente = jsonObject.getString("nuContratoPaciente");
              coDescripcion = jsonObject.getString("coDescripcion");
              nuSCTR = jsonObject.getString("nuSCTR");
              coParentesco = jsonObject.getString("coParentesco");
              nuPlan = jsonObject.getString("nuPlan");
              feNacimiento = jsonObject.getString("feNacimiento");
              genero = jsonObject.getString("genero");
              esMarital = jsonObject.getString("esMarital");
              tiCaContratante = jsonObject.getString("tiCaContratante");
              noPaContratante = jsonObject.getString("noPaContratante");
              noContratante = jsonObject.getString("noContratante");
              noMaContratante = jsonObject.getString("noMaContratante");
              tiDoContratante = jsonObject.getString("tiDoContratante");
              idReContratante = jsonObject.getString("idReContratante");
              coReContratante = jsonObject.getString("coReContratante");
              haySeguroSalud = true;
        	 break;
         }
         
      }
      
      if(!haySeguroSalud) {
    	  throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "No hay seguros activos para el paciente.");
      }
      
      //coReContratante
      mapOut = SqlUtil.selectUnico(schGestion, "tbl_man_empresa", cnx, "empresa_nroruc", String.valueOf(coReContratante));
      Integer codEmpresa = 0;
      if(mapOut == null) {  
    	  
    	  try {
    		  URL url = new URL("https://api.apis.net.pe/v2/sunat/ruc?numero=" + coReContratante);
              HttpURLConnection connection = (HttpURLConnection) url.openConnection();
              connection.setRequestMethod("GET");
              connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
              connection.addRequestProperty("Authorization", "Bearer apis-token-10201.WOTduxgAqiGlp9a-DNvfhpnWJpB62uj-");
              connection.setDoOutput(true);
              try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), "utf-8"))) {
                  StringBuilder responseBuilder = new StringBuilder();
                  String responseLine;
                  while ((responseLine = br.readLine()) != null) {
                      responseBuilder.append(responseLine.trim());
                  }
                  response = responseBuilder.toString();
              }
    	  } catch (Exception e) {
              e.printStackTrace();
              throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "Error al consultar servicio Sunat.");
    	  }
    	  
          jsonReader = Json.createReader(new StringReader(response));
          JsonValue jsonValue = jsonReader.readValue();
          jsonObject = jsonValue.asJsonObject();
        
    	  Map<String, Object> mapEmpresa = new HashMap<String, Object>();
    	  mapEmpresa.put("empresa_razonsocial", String.valueOf(jsonObject.getString("razonSocial")));
    	  mapEmpresa.put("empresa_tpdocumento", Integer.valueOf(jsonObject.getString("tipoDocumento")));
    	  mapEmpresa.put("empresa_nroruc", String.valueOf(jsonObject.getString("numeroDocumento")));
    	  mapEmpresa.put("empresa_nombrecomercial", String.valueOf(jsonObject.getString("razonSocial")));
    	  mapEmpresa.put("empresa_direccion", String.valueOf(jsonObject.getString("direccion")));
    	  mapEmpresa.put("empresa_ubigeografica", String.valueOf(jsonObject.getString("ubigeo")));
    	  mapEmpresa.put("empresa_usrregistro", this.requestData.getUsuario20());
    	  mapEmpresa.put("empresa_ipregistro", this.requestData.getRemoteAddress());
    	  mapEmpresa.put("empresa_fregistro", hoyts);
    	  mapEmpresa.put("empresa_usrauditoria", this.requestData.getUsuario20());
    	  mapEmpresa.put("empresa_ipauditoria", this.requestData.getRemoteAddress());
    	  mapEmpresa.put("empresa_fauditoria", hoyts);
    	  codEmpresa = ((Integer)SqlUtilData.insert(schGestion, "tbl_man_empresa", mapEmpresa, cnx)).intValue();
      }else {
    	  codEmpresa = Integer.valueOf(mapOut.get("empresa_codigo").toString());
      }
      
      

      Map<String, Object> mapProducto = new HashMap<String, Object>();
      mapProducto.put("stsproducto_codproducto", coProducto);
      mapProducto.put("stsproducto_codiafa", codIafa);
	  mapOut = SqlUtil.selectUnico(schGestion, sTblProductos, cnx, mapProducto);
	  String deProducto = (mapOut != null && mapOut.get("stsproducto_descripcion") != null)
		        ? mapOut.get("stsproducto_descripcion").toString()
		        : "";
	  try {
		  inputJson = String.format("{\"sitedsNonce\":\"%s\",\"sitedsPassword\":\"%s\",\"sitedsUser\":\"%s\",\"idRemitente\":\"%s\",\"idReceptor\":\"%s\",\"tiDocumento\":\"%s\",\"nuDocumento\":\"%s\",\"coAfPaciente\":\"%s\",\"coProducto\":\"%s\",\"deProducto\":\"%s\",\"coEspecialidad\":\"%s\",\"coParentesco\":\"%s\",\"nuPlan\":\"%s\",\"tiCaContratante\":\"%s\",\"noPaContratante\":\"%s\",\"noContratante\":\"%s\",\"noMaContratante\":\"%s\",\"tiDoContratante\":\"%s\",\"idReContratante\":\"%s\",\"coReContratante\":\"%s\",\"nuRucRemitente\":\"%s\"}", 
				  sitedsNonce, sitedsPass, sitedsUser, idRemitente, idReceptor, tiDoPaciente, numeroDocPaciente, coAfPaciente, coProducto, deProducto, coEsPaciente, coParentesco, nuPlan, tiCaContratante, noPaContratante,noContratante, noMaContratante, tiDoContratante, idReContratante, coReContratante, nuRucIPRESS);
		  URL url = new URL("http://200.39.148.101:8190/sofia-ws-common/rs/srs/qoAseguradoPorCodigo");
          HttpURLConnection connection = (HttpURLConnection) url.openConnection();
          connection.setRequestMethod("POST");
          connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
          connection.addRequestProperty("Authorization", "1tFTQwISn4c=");
          connection.setDoOutput(true);
          try (OutputStream os = connection.getOutputStream()) {
              byte[] input = inputJson.getBytes("utf-8");
              os.write(input, 0, input.length);
          }
          try (BufferedReader br = new BufferedReader(
                  new InputStreamReader(connection.getInputStream(), "utf-8"))) {
              StringBuilder responseBuilder = new StringBuilder();
              String responseLine;
              while ((responseLine = br.readLine()) != null) {
                  responseBuilder.append(responseLine.trim());
              }
              response = responseBuilder.toString();
          }
	  } catch (Exception e) {
          e.printStackTrace();
          throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "Error al consultar servicio ConCod.");
	  }
	  String fechaSolo = feNacimiento.substring(0, 10);
      LocalDate fechaNacimiento = LocalDate.parse(fechaSolo, DateTimeFormatter.ISO_LOCAL_DATE);
      LocalDate fechaActual = LocalDate.now();
      Period periodo = Period.between(fechaNacimiento, fechaActual);
      Integer edad = periodo.getYears();
      
      jsonReader = Json.createReader(new StringReader(response));
      JsonValue jsonValue = jsonReader.readValue();
      jsonObject = jsonValue.asJsonObject();
      String coberturaFull = response;
      JsonArrayBuilder nuevoDetalleCoberturaArrayBuilder = Json.createArrayBuilder();
      for (int i = 0; i < jsonObject.getJsonArray("detalleCobertura").size(); i++) {
          JsonObject cobertura = jsonObject.getJsonArray("detalleCobertura").getJsonObject(i);
          if (cobertura.getString("coberturaCodigo").equals("4100")) {
              nuevoDetalleCoberturaArrayBuilder.add(cobertura);
              break;
          }
      }
      JsonObjectBuilder nuevoJsonObjectBuilder = Json.createObjectBuilder(jsonObject);
      nuevoJsonObjectBuilder.add("detalleCobertura", nuevoDetalleCoberturaArrayBuilder);
      JsonObject nuevoJsonObject = nuevoJsonObjectBuilder.build();   

      String fechaIniVigencia = this.timeConvertToIso(jsonObject.getString("feIniVigencia"));
      String fechaFinVigencia = this.timeConvertToIso(jsonObject.getString("feFinVigencia"));
      String fechaAfiliacion = this.timeConvertToIso(jsonObject.getString("feInsTitular"));
      String nroDocTitular = jsonObject.getString("nuDoPaciente");
      String coMoneda = jsonObject.getString("coMoneda");
      
      JsonArray detalleCoberturaArray = nuevoJsonObject.getJsonArray("detalleCobertura");
      JsonObject cobertura = detalleCoberturaArray.getJsonObject(0);
      
      String nuCobertura = cobertura.getString("nuCobertura");
      String deCobertura = "CONSULTA AMBULATORIA";
      String caServicio = "1";
      String coCalServicio = cobertura.getString("coCalServicio");
      String beMaxInicial = cobertura.getString("beMaxInicial");
      String coTiCobertura = cobertura.getString("coTiCobertura");
      String coSuTiCobertura = cobertura.getString("coSubTiCobertura");
      String coEspecialidad = "";

      mapOut = SqlUtil.selectUnico(schGestion, schTblPersona, cnx, "persona_nrodocumento", nroDocTitular);
      Integer codTitularPersona = Integer.valueOf(mapOut.get("persona_codigo").toString());
      
	  try {
		  inputJson = String.format("{\"sitedsNonce\":\"%s\",\"sitedsPassword\":\"%s\",\"sitedsUser\":\"%s\",\"idRemitente\":\"%s\",\"idReceptor\":\"%s\",\"tiDocumento\":\"%s\",\"nuDocumento\":\"%s\",\"coAfPaciente\":\"%s\",\"coProducto\":\"%s\",\"deProducto\":\"%s\",\"coParentesco\":\"%s\",\"nuPlan\":\"%s\",\"tiCaContratante\":\"%s\",\"noPaContratante\":\"%s\",\"noContratante\":\"%s\",\"noMaContratante\":\"%s\",\"tiDoContratante\":\"%s\",\"idReContratante\":\"%s\",\"coReContratante\":\"%s\",\"nuRucRemitente\":\"%s\"}", 
				 sitedsNonce, sitedsPass, sitedsUser, idRemitente, idReceptor, tiDoPaciente, nuDoPaciente, coAfPaciente, coProducto, deProducto, coParentesco, nuPlan, tiCaContratante, noPaContratante, noContratante, noMaContratante, tiDoContratante, idReContratante, coReContratante, nuRucIPRESS);
		  URL url = new URL("http://200.39.148.101:8190/sofia-ws-common/rs/srs/qoObservaciones");
          HttpURLConnection connection = (HttpURLConnection) url.openConnection();
          connection.setRequestMethod("POST");
          connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
          connection.addRequestProperty("Authorization", "1tFTQwISn4c=");
          connection.setDoOutput(true);
          try (OutputStream os = connection.getOutputStream()) {
              byte[] input = inputJson.getBytes("utf-8");
              os.write(input, 0, input.length);
          }
          try (BufferedReader br = new BufferedReader(
                  new InputStreamReader(connection.getInputStream(), "utf-8"))) {
              StringBuilder responseBuilder = new StringBuilder();
              String responseLine;
              while ((responseLine = br.readLine()) != null) {
                  responseBuilder.append(responseLine.trim());
              }
              response = responseBuilder.toString();
          }
	  } catch (Exception e) {
          e.printStackTrace();
          throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "Error al consultar servicio qoObserva.");
	  }
	  
	  System.out.println("RESPONSE OBSERVACIONES: " + response);
	  
	  jsonReader = Json.createReader(new StringReader(response));
	  jsonObject = jsonReader.readObject();
	  
	  String obsAsegurado = jsonObject.isNull("teMsgLibre1") ? null : jsonObject.getString("teMsgLibre1").trim().isEmpty() ? jsonObject.getString("teMsgLibre1").trim() + " " + jsonObject.getString("rptObs").trim() : !jsonObject.isNull("rptObs") ? jsonObject.getString("rptObs").trim() : "";
	  String obsAdicional = jsonObject.isNull("teMsgLibre2") ? null : jsonObject.getString("teMsgLibre2").trim().isEmpty() ? "" : jsonObject.getString("teMsgLibre2") ;
	  
	  /*try {
		  inputJson = String.format("{\"sitedsNonce\":\"%s\",\"sitedsPassword\":\"%s\",\"sitedsUser\":\"%s\",\"idRemitente\":\"%s\",\"idReceptor\":\"%s\",\"tiDocumento\":\"%s\",\"nuDocumento\":\"%s\",\"coAfPaciente\":\"%s\",\"coProducto\":\"%s\",\"deProducto\":\"%s\",\"nuPlan\":\"%s\",\"tiCaContratante\":\"%s\",\"noPaContratante\":\"%s\",\"noContratante\":\"%s\",\"noMaContratante\":\"%s\",\"tiDoContratante\":\"%s\",\"idReContratante\":\"%s\",\"coReContratante\":\"%s\"}", 
				 sitedsNonce, sitedsPass, sitedsUser, idRemitente, idReceptor, tiDoPaciente, nuDoPaciente, coAfPaciente, coProducto, deProducto, nuPlan, tiCaContratante, noPaContratante, noContratante, noMaContratante, tiDoContratante, idReContratante, coReContratante);
		  URL url = new URL("http://200.39.148.101:8190/sofia-ws-common/rs/srs/qlCondicionMedica");
          HttpURLConnection connection = (HttpURLConnection) url.openConnection();
          connection.setRequestMethod("POST");
          connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
          connection.addRequestProperty("Authorization", "1tFTQwISn4c=");
          connection.setDoOutput(true);
          try (OutputStream os = connection.getOutputStream()) {
              byte[] input = inputJson.getBytes("utf-8");
              os.write(input, 0, input.length);
          }
          try (BufferedReader br = new BufferedReader(
                  new InputStreamReader(connection.getInputStream(), "utf-8"))) {
              StringBuilder responseBuilder = new StringBuilder();
              String responseLine;
              while ((responseLine = br.readLine()) != null) {
                  responseBuilder.append(responseLine.trim());
              }
              response = responseBuilder.toString();
          }
	  } catch (Exception e) {
          e.printStackTrace();
          throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "Error al consultar servicio ConMedica.");
	  }*/
	  
	  try {
		  inputJson = String.format("{\"sitedsNonce\":\"%s\",\"sitedsPassword\":\"%s\",\"sitedsUser\":\"%s\",\"idRemitente\":\"%s\",\"idReceptor\":\"%s\",\"tiDocumento\":\"%s\",\"nuDocumento\":\"%s\",\"coAfPaciente\":\"%s\",\"coProducto\":\"%s\",\"deProducto\":\"%s\",\"nuPlan\":\"%s\",\"tiCaContratante\":\"%s\",\"noPaContratante\":\"%s\",\"noContratante\":\"%s\",\"noMaContratante\":\"%s\",\"tiDoContratante\":\"%s\",\"idReContratante\":\"%s\",\"coReContratante\":\"%s\",\"nuCobertura\":\"%s\",\"deCobertura\":\"%s\",\"caServicio\":\"%s\",\"coCalservicio\":\"%s\",\"beMaxInicial\":\"%s\",\"coTiCobertura\":\"%s\",\"coSuTiCobertura\":\"%s\",\"coAplicativoTx\":\"%s\",\"coEspecialidad\":\"%s\",\"coParentesco\":\"%s\",\"nuRucRemitente\":\"%s\"}", 
				 sitedsNonce, sitedsPass, sitedsUser, idRemitente, idReceptor, tiDoPaciente, nuDoPaciente, coAfPaciente, coProducto, deProducto, nuPlan, tiCaContratante, noPaContratante, noContratante, noMaContratante, tiDoContratante, idReContratante, coReContratante, nuCobertura, deCobertura, caServicio, coCalServicio, beMaxInicial, coTiCobertura, coSuTiCobertura, coAplicativoTx, coEspecialidad, coParentesco, nuRucIPRESS);
		  System.out.println(inputJson);
		  URL url = new URL("http://200.39.148.101:8190/sofia-ws-common/rs/srs/qlProcedimientos");
          HttpURLConnection connection = (HttpURLConnection) url.openConnection();
          connection.setRequestMethod("POST");
          connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
          connection.addRequestProperty("Authorization", "1tFTQwISn4c=");
          connection.setDoOutput(true);
          try (OutputStream os = connection.getOutputStream()) {
              byte[] input = inputJson.getBytes("utf-8");
              os.write(input, 0, input.length);
          }
          try (BufferedReader br = new BufferedReader(
                  new InputStreamReader(connection.getInputStream(), "utf-8"))) {
              StringBuilder responseBuilder = new StringBuilder();
              String responseLine;
              while ((responseLine = br.readLine()) != null) {
                  responseBuilder.append(responseLine.trim());
              }
              response = responseBuilder.toString();
          }
	  } catch (Exception e) {
          e.printStackTrace();
          throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "Error al consultar servicio qlProc.");
	  }
	  
	  System.out.println(response);
	  
	  Map<String, Object> mapDatosProcedimientos = new HashMap<String, Object>();
	  List<Map<String, Object>> lstCpDiferen = new LinkedList<Map<String,Object>>();
	  List<Map<String, Object>> lstExCarencia = new LinkedList<Map<String,Object>>();
	  List<Map<String, Object>> lstTiEspera = new LinkedList<Map<String,Object>>();
      String fechaVigFin = "";
      jsonReader = Json.createReader(new StringReader(response));
      JsonArray aseguradoProcedimientos = jsonReader.readArray();
      
      for (int i = 0; i < aseguradoProcedimientos.size(); i++) {
    	  JsonObject procesos = aseguradoProcedimientos.getJsonObject(i);
    	  if(!procesos.getString("coProcedimiento").trim().isEmpty()) {
  			Map<String, Object> regCpDif = new HashMap<String, Object>();
  			regCpDif.put("identificador", procesos.getString("coProcedimiento"));
  			Map<String, Object> procIafa = SqlUtilData.selectUnico(schGestion, "tbl_sia_stsprocedimiento", cnx, "stsprocedimiento_codiafa", codIafa, "stsprocedimiento_identificador", procesos.getString("coProcedimiento"));
  			regCpDif.put("procedimiento", procIafa != null ? procIafa.get("stsprocedimiento_descripcion").toString(): "");
  			regCpDif.put("genero", procesos.getString("coSexo").trim().isEmpty() ? "F/M" : procesos.getString("coSexo"));
  			Map<String, Object> catTpMon = SqlUtilData.selectUnico(schGestion, "tbl_sys_catalogodet", cnx, "catalogodet_codcatalogo", Integer.valueOf(consultarParam(cnx, "CODIGO_CAT_TPMONEDA")), "catalogodet_valor", coMoneda);
  			regCpDif.put("cpFijo", procesos.getString("imDeducible") + " " + (catTpMon != null ? catTpMon.get("catalogodet_dsclarga").toString() : "") + " POR ATENCIÓN");
  			regCpDif.put("deducible", procesos.getString("imDeducible"));
  			regCpDif.put("cpVariable", procesos.getString("poCuExDecimal") + " %");
  			regCpDif.put("coAseguro", procesos.getString("poCuExDecimal"));
  			regCpDif.put("frecuencia", procesos.getString("nuFrecuencia").trim().isEmpty() ? "0" : procesos.getString("nuFrecuencia"));
  			regCpDif.put("tiempo", procesos.getString("tiNuDias").trim().isEmpty() ? "0" : procesos.getString("tiNuDias"));
  			regCpDif.put("observacion", procesos.getString("teMsgObservacion"));
  			lstCpDiferen.add(regCpDif);
  			
  		}
  		fechaVigFin = procesos.getString("feFinVigencia");
  		
  		if(!procesos.getString("coExCarencia").trim().isEmpty()) {
  			Map<String, Object> regExCar = new HashMap<String, Object>();
  			regExCar.put("tipo", "CA");
  			regExCar.put("identificador", procesos.getString("coExCarencia"));
  			regExCar.put("descripcion", procesos.getString("deExCarencia"));
  			regExCar.put("observacion", procesos.getString("teMsgExCarencia"));
  			if (fechaVigFin != null && fechaVigFin.trim().length() == 8 && !fechaVigFin.equals("00000000")) {
  				regExCar.put("fechaVigFin", UtilAppDate.convertStringToDate(fechaVigFin, "yyyyMMdd"));
  			}
  			lstExCarencia.add(regExCar);
  		}
  		if(!procesos.getString("coTiEspera").trim().isEmpty()) {
  			Map<String, Object> regTiEsp = new HashMap<String, Object>();
  			regTiEsp.put("tipo", "TE");
  			regTiEsp.put("identificador", procesos.getString("coTiEspera"));
  			regTiEsp.put("descripcion", procesos.getString("deTiEspera"));
  			regTiEsp.put("observacion", procesos.getString("teMsgTiEspera"));
  			if (fechaVigFin != null && fechaVigFin.trim().length() == 8 && !fechaVigFin.equals("00000000")) {
  			    regTiEsp.put("fechaVigFin", UtilAppDate.convertStringToDate(fechaVigFin, "yyyyMMdd"));
  			}
  			lstTiEspera.add(regTiEsp);
  		}
	}
      
	  mapDatosProcedimientos.put("detalleCoPagoDife", lstCpDiferen);
      if (lstExCarencia != null && !lstExCarencia.isEmpty()) {
          Map<String, Object> procCond = new HashMap<String, Object>();
          procCond.put("tipo","CA");
          procCond.put("descripcion","EXCEPCIÓN A LA CARENCIA");
          procCond.put("detalleCondicion", lstExCarencia);
          mapDatosProcedimientos.put("detalleProcEspRes", procCond);
      }
      if (lstTiEspera != null && !lstTiEspera.isEmpty()) {
    	  Map<String, Object> procCond = new HashMap<String, Object>();
          procCond.put("tipo","TE");
          procCond.put("descripcion","TIEMPO DE ESPERA");
          procCond.put("detalleCondicion",lstTiEspera);
          mapDatosProcedimientos.put("detalleProcEspRes", procCond);
      }
	  
      
      Map<String, Object> mapAsegurado = new HashMap<String, Object>();
      mapAsegurado.put("codEmpresa", codEmpresa);
      mapAsegurado.put("tipoDeAtencion", Integer.valueOf(4));
      mapAsegurado.put("tipoPaciente", Integer.valueOf(2));
      mapAsegurado.put("coberturaDescripcion", String.valueOf("CONSULTA AMBULATORIA"));
      mapAsegurado.put("edadPaciente", edad);
      mapAsegurado.put("descProducto", deProducto);
      mapAsegurado.put("feFinVigencia", fechaFinVigencia);
      mapAsegurado.put("feIniVigencia", fechaIniVigencia);
      mapAsegurado.put("obsAsegurado",obsAsegurado);
      mapAsegurado.put("obsAseguradoAdicional",obsAdicional);
      mapAsegurado.put("codTitularPersona",codTitularPersona);
      mapAsegurado.put("codPlanNegocio",codPlanNegocio);
      mapAsegurado.put("feAfiliacion", fechaAfiliacion);
      mapAsegurado.put("procedimientosCobertura", mapDatosProcedimientos);
      mapAsegurado.put("fullCoberturaPaciente", coberturaFull);
      
	  Map<String, Object> mapResponse = new HashMap<String, Object>();

	  mapResponse.put("descripcion", "Se obtuvieron los resultados");
	  mapResponse.put("informacionObtenida", nuevoJsonObject);
	  mapResponse.put("informacionFormateada", mapAsegurado);
	  
	   
	  //this.config.txFin(cnx);
	  this.config.cerrarCnx(cnx);
	  return mapResponse;
  }
  
  
  private String timeConvertToIso(String fechaObtenida) {
	  if(fechaObtenida.trim().isEmpty() || fechaObtenida.equals("00000000")) {
		  
		  return "";
	  }
      DateTimeFormatter formatoOriginal = DateTimeFormatter.ofPattern("yyyyMMdd");
      LocalDate fecha = LocalDate.parse(fechaObtenida, formatoOriginal);
      DateTimeFormatter formatoNuevo = DateTimeFormatter.ofPattern("dd/MM/yyyy");
      String fechaFormateada = fecha.format(formatoNuevo);
      return fechaFormateada;
  }
    
  @GET
  @Path("listar-medicos-por-especialidad")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public List<Map<String, Object>> listarMedicosPorEspecialidad(@QueryParam("tabEspecialidad") int emCod) {
    List<Map<String, Object>> lstMedico = new ArrayList<>();
    Connection cnx = this.config.cnx();
    List<Map<String, Object>> lstPersonas = SqlUtilData.execSelect("SELECT DISTINCT(p.*) FROM sch_clinica.tbl_profatencion_espmedica pa, sch_clinica.tbl_persona p,sch_clinica.tbl_profatencion a \r\nWHERE p.persona_cod = pa.profatencion_espmedica_pacod AND pa.profatencion_espmedica_pacod = a.profatencion_persona_cod AND pa.profatencion_espmedica_emcod = ?AND a.profatencion_estado = 1 AND a.profatencion_generaconsulta = 1 ORDER BY p.persona_apep ASC, p.persona_apem ASC, p.persona_nmb1 ASC, p.persona_nmb2 ASC", cnx, 
        new Object[] { Integer.valueOf(emCod) });
    Map<String, Object> mapEsp = SqlUtilData.selectUnico(ssch_clinica, "tbl_espprofatencion", cnx, sespprofatencion_cod, 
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
    Map<String, Object> medico = SqlUtilData.selectUnico(ssch_clinica, "tbl_persona", cnx, "persona_cod", paCod);
    Map<String, Object> especialidad = SqlUtilData.selectUnico(ssch_clinica, "tbl_espprofatencion", cnx, sespprofatencion_cod, 
        emCod);
    List<Map<String, Object>> lstFechasHora = SqlUtilData.execSelect("select distinct to_char(hpad.hraprofatenciondet_hinicio, 'YYYY-MM-DD HH24:MI') as fecha,  mrd.maprecintodet_cod AS maprecintodet_cod, pat.profatencion_turno_cod AS profatencion_turno_cod from sch_clinica.tbl_hraprofatencion hpa inner join sch_clinica.tbl_hraprofatenciondet hpad on (hpa.hraprofatencion_cod = hpad.hraprofatenciondet_cod)  LEFT JOIN sch_clinica.tbl_maprecintodet mrd ON (hpad.hraprofatenciondet_maprecintodet_cod = mrd.maprecintodet_cod)  LEFT JOIN sch_clinica.tbl_profatencion_turno pat ON (hpa.hraprofatencion_pacod = pat.profatencion_turno_pacod  and hpa.hraprofatencion_emcod = pat.profatencion_turno_emcod and hpad.hraprofatenciondet_hinicio between pat.profatencion_turno_hinicioprog and pat.profatencion_turno_hfinprog)  where hpa.hraprofatencion_emcod = ? and hpa.hraprofatencion_pacod = ? and hpad.hraprofatenciondet_hinicio >= TO_TIMESTAMP(?,'YYYY-MM-DD') and hpad.hraprofatenciondet_modalidad <> 1 order by  1", cnx, 
        new Object[] { emCod, paCod, DateUtil.toStr(fecha, "yyyy-MM-dd") });
    System.out.println("nhorarios=" + lstFechasHora.size());
    List<Map<String, Object>> lstCitas = SqlUtilData.execSelect("SELECT c.* FROM sch_clinica.tbl_citamedica c WHERE c.citamedica_emcod = ? AND c.citamedica_pacod = ? AND c.citamedica_fhcita >= TO_TIMESTAMP(?,'YYYY-MM-DD') AND c.citamedica_estado = ? ORDER BY c.citamedica_fhcita ASC", cnx, 
        new Object[] { emCod, paCod, DateUtil.toStr(fecha, "yyyy-MM-dd"), Integer.valueOf(1) });
    System.out.println("ncitas=" + lstCitas.size());
    Map<String, Map<String, Object>> mapMap = new HashMap<>();
    int contcitaslibres=0;
    for (Map<String, Object> ofecha : lstFechasHora) {
      if(contcitaslibres==3) {break;}	//SALGO EN CASO HAYA 3 CITAS LIBRES
      Date fechaHora = DateUtil.toDate((String)ofecha.get("fecha"), "yyyy-MM-dd HH:mm");
      
      if (!hayCita(fechaHora, paCod.intValue(), lstCitas, cnx)) {
    	contcitaslibres++;  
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
    Map<String, Object> medico = SqlUtilData.selectUnico(ssch_clinica, "tbl_persona", cnx, "persona_cod", paCod);
    List<Map<String, Object>> lstHoraRes = SqlUtilData.execSelect("select to_char(hpad.hraprofatenciondet_hinicio, 'YYYY-MM-DD HH24:MI') as fecha, hpa.hraprofatencion_emcod,  mrd.maprecintodet_cod AS maprecintodet_cod, pat.profatencion_turno_cod AS profatencion_turno_cod from sch_clinica.tbl_hraprofatencion hpa inner join sch_clinica.tbl_hraprofatenciondet hpad on (hpa.hraprofatencion_cod = hpad.hraprofatenciondet_cod)  LEFT JOIN sch_clinica.tbl_maprecintodet mrd ON (hpad.hraprofatenciondet_maprecintodet_cod = mrd.maprecintodet_cod)  LEFT JOIN sch_clinica.tbl_profatencion_turno pat ON (hpa.hraprofatencion_pacod = pat.profatencion_turno_pacod  and hpa.hraprofatencion_emcod = pat.profatencion_turno_emcod and hpad.hraprofatenciondet_hinicio between pat.profatencion_turno_hinicioprog and pat.profatencion_turno_hfinprog) where hpa.hraprofatencion_pacod = ? and hpad.hraprofatenciondet_hinicio >= TO_TIMESTAMP(?,'YYYY-MM-DD') order by  1", cnx, 
        new Object[] { paCod, DateUtil.toStr(fecha, "yyyy-MM-dd") });
    System.out.println("nhorarios=" + lstHoraRes.size());
    List<Map<String, Object>> lstCitas = SqlUtilData.execSelect("SELECT c.* FROM sch_clinica.tbl_citamedica c WHERE c.citamedica_pacod = ? AND c.citamedica_fhcita >= TO_TIMESTAMP(?,'YYYY-MM-DD') AND c.citamedica_estado = ? ORDER BY c.citamedica_fhcita ASC", cnx, 
        new Object[] { paCod, DateUtil.toStr(fecha, "yyyy-MM-dd"), Integer.valueOf(1) });
    System.out.println("ncitas=" + lstCitas.size());
    Map<String, Map<String, Object>> mapMap = new HashMap<>();
    for (Map<String, Object> ohorarioMin : lstHoraRes) {
      Date fechaHora = DateUtil.toDate((String)ohorarioMin.get("fecha"), "yyyy-MM-dd HH:mm");
      if (!hayCita(fechaHora, paCod.intValue(), lstCitas, cnx)) {
        Map<String, Object> especialidad = SqlUtilData.selectUnico(ssch_clinica, "tbl_espprofatencion", cnx, 
            sespprofatencion_cod, Integer.valueOf(((Integer)ohorarioMin.get("hraprofatencion_emcod")).intValue()));
        int emCod = ((Integer)especialidad.get(sespprofatencion_cod)).intValue();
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
    Map<String, Object> especialidad = SqlUtilData.selectUnico(ssch_clinica, "tbl_espprofatencion", cnx, sespprofatencion_cod, 
        emCod);
    List<Map<String, Object>> lstHoraRes = SqlUtilData.execSelect("select to_char(hpad.hraprofatenciondet_hinicio, 'YYYY-MM-DD HH24:MI') as fecha, hpa.hraprofatencion_pacod,  mrd.maprecintodet_cod AS maprecintodet_cod, pat.profatencion_turno_cod AS profatencion_turno_cod from sch_clinica.tbl_hraprofatencion hpa inner join sch_clinica.tbl_hraprofatenciondet hpad on (hpa.hraprofatencion_cod = hpad.hraprofatenciondet_cod)  LEFT JOIN sch_clinica.tbl_maprecintodet mrd ON (hpad.hraprofatenciondet_maprecintodet_cod = mrd.maprecintodet_cod)  LEFT JOIN sch_clinica.tbl_profatencion_turno pat ON (hpa.hraprofatencion_pacod = pat.profatencion_turno_pacod  and hpa.hraprofatencion_emcod = pat.profatencion_turno_emcod and hpad.hraprofatenciondet_hinicio between pat.profatencion_turno_hinicioprog and pat.profatencion_turno_hfinprog) where hpa.hraprofatencion_emcod = ? and hpad.hraprofatenciondet_hinicio >= TO_TIMESTAMP(?,'YYYY-MM-DD') order by  1", cnx, 
        new Object[] { emCod, DateUtil.toStr(fecha, "yyyy-MM-dd") });
    System.out.println("nhorarios=" + lstHoraRes.size());
    List<Map<String, Object>> lstCitas = SqlUtilData.execSelect("SELECT c.* FROM sch_clinica.tbl_citamedica c WHERE c.citamedica_emcod = ? AND c.citamedica_fhcita >= TO_TIMESTAMP(?,'YYYY-MM-DD') AND c.citamedica_estado = ? ORDER BY c.citamedica_fhcita ASC", cnx, 
        new Object[] { emCod, DateUtil.toStr(fecha, "yyyy-MM-dd"), Integer.valueOf(1) });
    System.out.println("ncitas=" + lstCitas.size());
    Map<String, Map<String, Object>> mapMap = new HashMap<>();
    for (Map<String, Object> ohorarioMin : lstHoraRes) {
      Date fechaHora = DateUtil.toDate((String)ohorarioMin.get("fecha"), "yyyy-MM-dd HH:mm");
      int paCod = ((Integer)ohorarioMin.get("hraprofatencion_pacod")).intValue();
      if (!hayCita(fechaHora, paCod, lstCitas, cnx)) {
        String paEm = String.valueOf(paCod) + "&" + emCod;
        Map<String, Object> medico = SqlUtilData.selectUnico(ssch_clinica, "tbl_persona", cnx, "persona_cod", Integer.valueOf(paCod));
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
    List<Map<String, Object>> lstCitas = SqlUtilData.execSelect("SELECT c.* FROM sch_clinica.tbl_citamedica c WHERE c.citamedica_persona_cod = ? AND c.citamedica_fhcita >= TO_TIMESTAMP(?,'YYYY-MM-DD') AND c.citamedica_estado = ? ORDER BY c.citamedica_fhcita ASC", cnx, 
        new Object[] { Integer.valueOf(perCod), DateUtil.toStr(hoy, "yyyy-MM-dd"), Integer.valueOf(1) });
    System.out.println("ncitas=" + lstCitas.size());
    Map<String, Object> persona = SqlUtilData.selectUnico(ssch_clinica, "tbl_persona", cnx, "persona_cod", Integer.valueOf(perCod));
    Map<String, Object> tipoIdentidad = SqlUtilData.selectUnico(ssch_clinica, "tbl_tpidensunat", cnx, "tpidensunat_cod", 
        persona.get("persona_tpidentidad"));
    Date fechaNac = (Date)persona.get("persona_fecnac");
    LocalDate ldfechanac = (new Date(fechaNac.getTime())).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    int edad = Period.between(ldfechanac, ldhoy).getYears();
    Map<String, Object> medico = null;
    Map<String, Object> especialidad = null;
    Map<String, Object> tipoPaciente = null;
    int paCod = 0;
    int emCod = 0;
    SqlUtilData sq = new SqlUtilData();
    for (Map<String, Object> cita : lstCitas) {
      paCod = ((Integer)cita.get("citamedica_pacod")).intValue();
      medico = sq.byId(ssch_clinica, "tbl_persona", cnx, "persona_cod", paCod);
      emCod = ((Integer)cita.get("citamedica_emcod")).intValue();
      especialidad = sq.byId(ssch_clinica, "tbl_espprofatencion", cnx, sespprofatencion_cod, emCod);
      tipoPaciente = sq.byId(ssch_clinica, "tbl_tppaciente", cnx, "tppaciente_cod", (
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
    Map<String, Object> persona = SqlUtilData.selectUnico(ssch_clinica, "tbl_persona", cnx, "persona_cod", Integer.valueOf(perCod));
    Map<String, Object> tipoIdentidad = SqlUtilData.selectUnico(ssch_clinica, "tbl_tpidensunat", cnx, "tpidensunat_cod", 
        persona.get("persona_tpidentidad"));
    Date fechaNac = (Date)persona.get("persona_fecnac");
    LocalDate ldfechanac = (new Date(fechaNac.getTime())).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    int edad = Period.between(ldfechanac, ldhoy).getYears();
    List<Map<String, Object>> lstCitas = SqlUtilData.execSelect("SELECT c.* FROM sch_clinica.tbl_citamedica c WHERE c.citamedica_persona_cod = ? AND EXTRACT (YEAR FROM c.citamedica_fhcita) = ? AND c.citamedica_estado = ? ORDER BY c.citamedica_fhcita ASC", cnx, 
        new Object[] { Integer.valueOf(perCod), Integer.valueOf(anio), Integer.valueOf(1) });
    System.out.println("ncitas=" + lstCitas.size());
    Map<String, Object> medico = null;
    Map<String, Object> especialidad = null;
    Map<String, Object> tipoPaciente = null;
    int paCod = 0;
    int emCod = 0;
    SqlUtilData sq = new SqlUtilData();
    for (Map<String, Object> cita : lstCitas) {
      paCod = ((Integer)cita.get("citamedica_pacod")).intValue();
      medico = sq.byId(ssch_clinica, "tbl_persona", cnx, "persona_cod", paCod);
      emCod = ((Integer)cita.get("citamedica_emcod")).intValue();
      especialidad = sq.byId(ssch_clinica, "tbl_espprofatencion", cnx, sespprofatencion_cod, emCod);
      tipoPaciente = sq.byId(ssch_clinica, "tbl_tppaciente", cnx, "tppaciente_cod", (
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
    List<Map<String, Object>> lstEmpresas = SqlUtilData.execSelect("SELECT e.* FROM sch_clinica.tbl_aseguradora a INNER JOIN sch_clinica.tbl_empresa e ON e.empresa_cod=a.aseguradora_cod WHERE a.aseguradora_codiafas IS NOT NULL AND TRIM(a.aseguradora_codiafas) != '' AND a.aseguradora_wdsiteds = 1", cnx, new Object[0]);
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
    Map<String, Object> citamedica = SqlUtilData.selectUnico(ssch_clinica, "tbl_citamedica", cnx, "citamedica_cod", Integer.valueOf(citaCod));
    int emCod = ((Integer)citamedica.get("citamedica_emcod")).intValue();
    int paCod = ((Integer)citamedica.get("citamedica_pacod")).intValue();
    int aseguradoraCod = ((Integer)citamedica.get("citamedica_aseguradora_cod")).intValue();
    System.out.println("cita=" + citamedica);
    System.out.println("personacod=" + citamedica.get("citamedica_persona_cod"));
    int perCod = ((Integer)citamedica.get("citamedica_persona_cod")).intValue();
    Map<String, Object> persona = SqlUtilData.selectUnico(ssch_clinica, "tbl_persona", cnx, "persona_cod", Integer.valueOf(perCod));
    Map<String, Object> especialidad = SqlUtilData.selectUnico(ssch_clinica, "tbl_espprofatencion", cnx, sespprofatencion_cod, 
        Integer.valueOf(emCod));
    Map<String, Object> medico = SqlUtilData.selectUnico(ssch_clinica, "tbl_persona", cnx, "persona_cod", Integer.valueOf(paCod));
    Map<String, Object> aseguradora = SqlUtilData.selectUnico(ssch_clinica, "tbl_empresa", cnx, "empresa_cod", Integer.valueOf(aseguradoraCod));
    Map<String, Object> paciente = SqlUtilData.selectUnico(ssch_clinica, "tbl_paciente", cnx, "paciente_cod", Integer.valueOf(perCod));
    Map<String, Object> oaamb = SqlUtilData.selectUnico(ssch_clinica, "tbl_ordatencionamb", cnx, "ordatencionamb_citamedica_cod", 
        Integer.valueOf(citaCod));
    int oacod = ((Integer)oaamb.get("ordatencionamb_ordatenciondet_cod")).intValue();
    int oaitem = ((Integer)oaamb.get("ordatencionamb_ordatenciondet_item")).intValue();
    Map<String, Object> oa = SqlUtilData.selectUnico(ssch_clinica, "tbl_ordatencion", cnx, "ordatencion_cod", Integer.valueOf(oacod));
    Map<String, Object> oaaseg = SqlUtilData.selectUnico(ssch_clinica, "tbl_ordatencionaseg", cnx, "ordatencionaseg_cod", 
        Integer.valueOf(oacod));
    Map<String, Object> oadet = SqlUtilData.selectUnico(ssch_clinica, "tbl_ordatenciondet", cnx, 
        "ordatenciondet_ordatencion_cod", Integer.valueOf(oacod), "ordatenciondet_item", Integer.valueOf(oaitem));
    String preventacod = (String)oadet.get("ordatenciondet_predocvnt_cod");
    Map<String, Object> preventa = SqlUtilData.selectUnico(ssch_clinica, "tbl_predocvnt", cnx, "predocvnt_cod", preventacod);
    Map<String, Object> sunatventa = SqlUtilData.execSelectUnico("SELECT * FROM sch_clinica.tbl_docvntsunat WHERE docvntsunat_predocvnt_cod = ? \tORDER BY docvntsunat_femision DESC", cnx, 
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
      SqlUtilData.update(ssch_clinica, "tbl_docvntsunat", sunatventa, "docvntsunat_cod", cnx);
      int tpRegistroVenta = 20;
      List<Map<String, Object>> lst = SqlUtilData.execSelect("SELECT * FROM sch_clinica.tbl_cont_asiento WHERE cont_asiento_seriedocref_inicio=? AND cont_asiento_seriedocref_fin = ? AND cont_asiento_nrodocref_inicio=? AND cont_asiento_nrodocref_fin=? AND cont_asiento_tpdocref=? AND cont_asiento_tpregistro=?", cnx, 
          new Object[] { sunatventa.get("docvntsunat_serie"), sunatventa.get("docvntsunat_serie"), 
            sunatventa.get("docvntsunat_nro"), sunatventa.get("docvntsunat_nro"), 
            sunatventa.get("docvntsunat_tpdoc"), Integer.valueOf(tpRegistroVenta) });
      if (lst != null && !lst.isEmpty()) {
        Map<String, Object> contAsiento = lst.get(0);
        contAsiento.put("cont_asiento_estado", Integer.valueOf(1));
        contAsiento.put("cont_asiento_fcreacion", hoyts);
        contAsiento.put("cont_asiento_ipcreacion", this.requestData.getRemoteAddress());
        contAsiento.put("cont_asiento_usrcreacion", this.requestData.getUsuario());
        SqlUtilData.update(ssch_clinica, "tbl_cont_asiento", contAsiento, "cont_asiento_cod", cnx);
      } 
    } 
    citamedica.put("citamedica_estado", Integer.valueOf(0));
    citamedica.put("citamedica_pagado", Integer.valueOf(0));
    citamedica.put("citamedica_paturno_cod", null);
    citamedica.put("citamedica_fcreacion", hoyts);
    citamedica.put("citamedica_ipcreacion", this.requestData.getRemoteAddress());
    citamedica.put("citamedica_usrcreacion", this.requestData.getUsuario());
    int id = SqlUtilData.update(ssch_clinica, "tbl_citamedica", citamedica, "citamedica_cod", cnx);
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
    Map<String, Object> paPrehonorario = SqlUtilData.selectUnico(ssch_clinica, "tbl_profatencion_prehonorario", cnx, 
        "profatencion_prehonorario_oacod", Integer.valueOf(oacod), "profatencion_prehonorario_oaitem", Integer.valueOf(oaitem));
    if (paPrehonorario != null) {
      paPrehonorario.put("profatencion_prehonorario_estado", Integer.valueOf(4));
      paPrehonorario.put("profatencion_prehonorario_fanulacion", hoyts);
      paPrehonorario.put("profatencion_prehonorario_fcreacion", hoyts);
      paPrehonorario.put("profatencion_prehonorario_ipcreacion", this.requestData.getRemoteAddress());
      paPrehonorario.put("profatencion_prehonorario_usrcreacion", this.requestData.getUsuario());
      SqlUtilData.update(ssch_clinica, "tbl_profatencion_prehonorario", paPrehonorario, "profatencion_prehonorario_cod", cnx);
    } 
    oa.put("ordatencion_estado", Integer.valueOf(1));
    oa.put("ordatencion_cierre_obs", "Cerrado Administrativo");
    oa.put("ordatencion_fcreacion", hoyts);
    oa.put("ordatencion_ipcreacion", this.requestData.getRemoteAddress());
    oa.put("ordatencion_usrcreacion", this.requestData.getUsuario());
    SqlUtilData.update(ssch_clinica, "tbl_ordatencion", oa, "ordatencion_cod", cnx);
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
    SqlUtilData.insert(ssch_clinica, "tbl_ordatencion_historial", oaHis, cnx);
    if (preventa != null) {
      preventa.put("predocvnt_estado", Integer.valueOf(3));
      preventa.put("predocvnt_fcreacion", hoyts);
      preventa.put("predocvnt_ipcreacion", this.requestData.getRemoteAddress());
      preventa.put("predocvnt_usrcreacion", this.requestData.getUsuario());
      SqlUtilData.update(ssch_clinica, "tbl_predocvnt", preventa, "predocvnt_cod", cnx);
    } 
    datos.setDatosCitaMedica(datosCitaMedica);
    datos.setDatosCitaMedicaV2(datosCitaMedicaV2);
    if (prmEnvioVpsV2 == 1 && 
      datos.getDatosCitaMedicaV2() != null) {
      ServiceIapp_v2Service wsVps = new ServiceIapp_v2ServiceLocator();
      ServiceIapp_v2 servicio;
	try {
		servicio = wsVps.getServiceIapp_v2Port();
		servicio.administrarIUCitaMedica(datos.getDatosCitaMedicaV2().getTipoGuardado(), 
		          datos.getDatosCitaMedicaV2());
	} catch (Exception e) {
		System.out.println("ERROR en el VPS");
		e.printStackTrace();
	}
      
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
    map = SqlUtilData.selectUnico(ssch_clinica, "tbl_usuario_app", cnx, "usuario_cuenta", cuenta);
    int personaCod = ((Integer)map.get("usuario_persona_cod")).intValue();
    List<Map<String, Object>> lst = listarFamiliaresPorPersonaCod(personaCod);
    Map<String, Object> mapPersona = SqlUtilData.selectUnico(ssch_clinica, "tbl_persona", cnx, "persona_cod", Integer.valueOf(personaCod));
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
    map = SqlUtilData.selectUnico(ssch_clinica, "tbl_usuario_app", cnx, "usuario_cuenta", cuenta);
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
      Map<String, Object> mapPersona = SqlUtilData.selectUnico(ssch_clinica, "tbl_persona", cnx, "persona_cod", famCod);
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
      SqlUtilData.update(ssch_clinica, "tbl_persona", mapPersona, "persona_cod", cnx);
    } else {
      Map<String, Object> personafamilia = null;
      if (famCod != null)
        personafamilia = SqlUtilData.selectUnico(ssch_clinica, "tbl_persona_familia", cnx, "persona_familia_percod", 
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
    map = SqlUtilData.selectUnico(ssch_clinica, "tbl_usuario_app", cnx, "usuario_cuenta", cuenta);
    int titularCod = ((Integer)map.get("usuario_persona_cod")).intValue();
    Date hoy = new Date();
    Timestamp hoyts = new Timestamp(hoy.getTime());
    String apPaterno = Mapo.mstring(mapIn, "perApPaterno");
    apPaterno = apPaterno.trim().toUpperCase();
    String apMaterno = Mapo.mstring(mapIn, "perApMaterno");
    apMaterno = apMaterno.trim().toUpperCase();
    Integer personaCod = (Integer)SqlUtilData.selectValor("SELECT persona_cod FROM sch_clinica.tbl_persona p \tINNER JOIN sch_clinica.tbl_paciente pac ON pac.paciente_cod=persona_cod\tWHERE UPPER(persona_apep)=? AND UPPER(persona_apem)=? \tAND persona_tpidentidad = ? AND persona_nrodoc=? ORDER BY persona_cod ASC LIMIT 1", cnx, 
        new Object[] { apPaterno, apMaterno, Integer.valueOf(Mapo.mint(mapIn, "perDocTipo")), Mapo.mstring(mapIn, "perDocNro") });
    Map<String, Object> mapPersona = null;
    int famCod = 0;
    if (personaCod != null) {
      mapPersona = SqlUtilData.selectUnico(ssch_clinica, "tbl_persona", cnx, "persona_cod", personaCod);
      famCod = personaCod.intValue();
      int n = SqlUtilData.selectCount(ssch_clinica, "tbl_persona_familia", cnx, "persona_familia_percod", Integer.valueOf(titularCod), 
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
      famCod = ((Integer)SqlUtilData.insert(ssch_clinica, "tbl_persona", mapPersona, cnx)).intValue();
    } 
    Map<String, Object> personafamilia = new HashMap<>();
    personafamilia.put("persona_familia_facod", Integer.valueOf(famCod));
    personafamilia.put("persona_familia_parentesco_cod", Integer.valueOf(Mapo.mint(mapIn, "tabParent")));
    personafamilia.put("persona_familia_percod", Integer.valueOf(titularCod));
    personafamilia.put("persona_familia_fcreacion", hoyts);
    personafamilia.put("persona_familia_ipcreacion", this.requestData.getRemoteAddress());
    personafamilia.put("persona_familia_usrcreacion", this.requestData.getUsuario());
    SqlUtilData.insert(ssch_clinica, "tbl_persona_familia", personafamilia, cnx);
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
    map = SqlUtilData.selectUnico(ssch_clinica, "tbl_usuario_app", cnx, "usuario_cuenta", cuenta);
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
    Map<String, Object> mapPersona = SqlUtilData.selectUnico(ssch_clinica, "tbl_persona", cnx, "persona_cod", Integer.valueOf(famCod));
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
    SqlUtilData.update(ssch_clinica, "tbl_persona", mapPersona, "persona_cod", cnx);
    Map<String, Object> personafamilia = SqlUtilData.selectUnico(ssch_clinica, "tbl_persona_familia", cnx, 
        "persona_familia_percod", Integer.valueOf(titularCod), "persona_familia_facod", Integer.valueOf(famCod));
    personafamilia.put("persona_familia_parentesco_cod", Integer.valueOf(Mapo.mint(mapIn, "tabParent")));
    SqlUtilData.update(ssch_clinica, "tbl_persona_familia", personafamilia, "persona_familia_cod", cnx);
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
    map = SqlUtilData.selectUnico(ssch_clinica, "tbl_usuario_app", cnx, "usuario_cuenta", cuenta);
    int titularCod = ((Integer)map.get("usuario_persona_cod")).intValue();
    int famCod = Mapo.mint(mapIn, "perId");
    int n = SqlUtilData.delete(ssch_clinica, "tbl_persona_familia", "persona_familia_percod", Integer.valueOf(titularCod), "persona_familia_facod", 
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
    List<Map<String, Object>> lstPersonas = SqlUtilData.execSelect("SELECT p.*, f.persona_familia_parentesco_cod FROM sch_clinica.tbl_persona_familia AS f INNER JOIN sch_clinica.tbl_persona p ON p.persona_cod=persona_familia_facod WHERE f.persona_familia_percod=?", cnx, 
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
  
  @GET
  @Path("listarSegurosSiteds")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public List<Map<String, Object>> listarSegurosSiteds() {
	    Connection cnx = this.config.cnx();
	    List<Map<String, Object>> lst = new ArrayList<>();
	    List<Map<String, Object>> lstEmpresas = SqlUtilData.execSelect(sListarSegurosSiteds, cnx, new Object[0]);
	    for (Map<String, Object> empresa : lstEmpresas) {
	      Map<String, Object> out = new HashMap<>();
	      out.put("codAseguradora", empresa.get("aseguradora_codigo"));
	      out.put("codPlanNegocio", empresa.get("planegocio_codigo"));
	      out.put("descAseguradora", empresa.get("planegocio_dsccorta"));
	      out.put("codIafaAseguradora", empresa.get("aseguradora_codiafa"));
	      lst.add(out);
	    } 
	    this.config.cerrarCnx(cnx);
	    return lst;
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
          ServiceIapp_v2Service wsVps = new ServiceIapp_v2ServiceLocator();
          ServiceIapp_v2 servicio = wsVps.getServiceIapp_v2Port();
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
    Map<String, Object> cita = SqlUtilData.selectUnico(ssch_clinica, "tbl_citamedica", cnx, "citamedica_cod", Integer.valueOf(citaCod));
    int perCod = ((Integer)cita.get("citamedica_persona_cod")).intValue();
    int emOrigenCod = ((Integer)cita.get("citamedica_emcod")).intValue();
    int emDestinoCod = ((Integer)cita.get("citamedica_emcod")).intValue();
    int paOrigenCod = ((Integer)cita.get("citamedica_pacod")).intValue();
    int aseguradoraCod = ((Integer)cita.get("citamedica_aseguradora_cod")).intValue();
    System.out.println("cita=" + cita);
    System.out.println("personacod=" + cita.get("citamedica_persona_cod"));
    Timestamp fechaCitaAnteriorts = (Timestamp)cita.get("citamedica_fhcita");
    Map<String, Object> persona = SqlUtilData.selectUnico(ssch_clinica, "tbl_persona", cnx, "persona_cod", Integer.valueOf(perCod));
    Map<String, Object> especialidadDestino = SqlUtilData.selectUnico(ssch_clinica, "tbl_espprofatencion", cnx, 
        sespprofatencion_cod, Integer.valueOf(emDestinoCod));
    Map<String, Object> medicoDestino = SqlUtilData.selectUnico(ssch_clinica, "tbl_persona", cnx, "persona_cod", Integer.valueOf(paDestinoCod));
    Map<String, Object> aseguradora = SqlUtilData.selectUnico(ssch_clinica, "tbl_empresa", cnx, "empresa_cod", Integer.valueOf(aseguradoraCod));
    Map<String, Object> paciente = SqlUtilData.selectUnico(ssch_clinica, "tbl_paciente", cnx, "paciente_cod", Integer.valueOf(perCod));
    Map<String, Object> personaPaDestino = SqlUtilData.selectUnico(ssch_clinica, "tbl_persona", cnx, "persona_cod", 
        Integer.valueOf(paDestinoCod));
    Map<String, Object> oaamb = SqlUtilData.selectUnico(ssch_clinica, "tbl_ordatencionamb", cnx, "ordatencionamb_citamedica_cod", 
        Integer.valueOf(citaCod));
    int oacod = ((Integer)oaamb.get("ordatencionamb_ordatenciondet_cod")).intValue();
    int oaitem = ((Integer)oaamb.get("ordatencionamb_ordatenciondet_item")).intValue();
    Map<String, Object> oa = SqlUtilData.selectUnico(ssch_clinica, "tbl_ordatencion", cnx, "ordatencion_cod", Integer.valueOf(oacod));
    Map<String, Object> oaaseg = SqlUtilData.selectUnico(ssch_clinica, "tbl_ordatencionaseg", cnx, "ordatencionaseg_cod", 
        Integer.valueOf(oacod));
    Map<String, Object> oadet = SqlUtilData.selectUnico(ssch_clinica, "tbl_ordatenciondet", cnx, 
        "ordatenciondet_ordatencion_cod", Integer.valueOf(oacod), "ordatenciondet_item", Integer.valueOf(oaitem));
    String preventacod = (String)oadet.get("ordatenciondet_predocvnt_cod");
    Map<String, Object> preventa = SqlUtilData.selectUnico(ssch_clinica, "tbl_predocvnt", cnx, "predocvnt_cod", preventacod);
    Map<String, Object> sunatventa = 
      SqlUtilData.execSelect("SELECT * FROM sch_clinica.tbl_docvntsunat WHERE docvntsunat_predocvnt_cod = ? \tORDER BY docvntsunat_femision DESC", cnx, new Object[] { preventacod }).get(0);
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
      Map<String, Object> paPrehonorario = SqlUtilData.selectUnico(ssch_clinica, "tbl_profatencion_prehonorario", cnx, 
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
        SqlUtilData.insert(ssch_clinica, "tbl_profatencion_prehonorario", nuevoPrehonorario, cnx);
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
          SqlUtilData.insert(ssch_clinica, "tbl_prehonorario_dscto", pd, cnx);
        } 
        paPrehonorario.put("profatencion_prehonorario_oacod", null);
        paPrehonorario.put("profatencion_prehonorario_oaitem", null);
        paPrehonorario.put("profatencion_prehonorario_estado", Integer.valueOf(4));
        paPrehonorario.put("profatencion_prehonorario_fanulacion", hoyts);
        SqlUtilData.update(ssch_clinica, "tbl_profatencion_prehonorario", paPrehonorario, "profatencion_prehonorario_cod", 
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
    SqlUtilData.update(ssch_clinica, "tbl_citamedica", cita, "citamedica_cod", cnx);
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
    int reprogcod = ((Integer)SqlUtilData.insert(ssch_clinica, "tbl_hraprofatencion_reprog", hraprofatencionreprog, cnx)).intValue();
    List<Map<String, Object>> lst = SqlUtilData.execSelect("SELECT * FROM sch_clinica.tbl_hstclinica_movimiento WHERE hstclinica_movimiento_oacod=? AND hstclinica_movimiento_oaitem=? ORDER BY hstclinica_movimiento_fmovimiento DESC LIMIT 1", cnx, new Object[] { Integer.valueOf(oacod), Integer.valueOf(oaitem) });
    if (lst != null && !lst.isEmpty()) {
      Map<String, Object> hstclinicamovimiento = lst.get(0);
      hstclinicamovimiento.put("hstclinica_movimiento_estado", Integer.valueOf(1));
      hstclinicamovimiento.put("hstclinica_movimiento_hrapa_reprog_cod", Integer.valueOf(reprogcod));
      SqlUtilData.update(ssch_clinica, "tbl_hstclinica_movimiento", hstclinicamovimiento, "hstclinica_movimiento_cod", cnx);
    } 
    if (oaPagada) {
      String consultorio = "";
      lst = SqlUtilData.execSelect("SELECT hd.* FROM sch_clinica.tbl_hraprofatenciondet AS hd INNER JOIN sch_clinica.tbl_hraprofatencion ON hraprofatenciondet_cod=hraprofatencion_cod WHERE hraprofatencion_emcod=? AND hraprofatencion_pacod=? AND TO_CHAR(hraprofatenciondet_hinicio, 'YYYY-MM-DD HH24:MI')=? AND  hraprofatenciondet_tpagenda=? ORDER BY hraprofatenciondet_hinicio ASC", cnx, new Object[] { Integer.valueOf(emDestinoCod), 
            Integer.valueOf(paDestinoCod), DateUtil.toStr(fechaCitaNueva, "yyyy-MM-dd HH:mm"), Integer.valueOf(0) });
      if (lst != null && !lst.isEmpty()) {
        Map<String, Object> hpad = lst.get(0);
        Integer maprecintodetcod = (Integer)hpad.get("hraprofatenciondet_maprecintodet_cod");
        Map<String, Object> recintodet = SqlUtilData.selectUnico(ssch_clinica, "tbl_maprecintodet", cnx, 
            "maprecintodet_cod", maprecintodetcod);
        if (recintodet != null) {
          int mapaCodigo = ((Integer)SqlUtilData.selectValor("SELECT maprecinto_map_cod FROM sch_clinica.tbl_maprecinto where maprecinto_cod=?", cnx, 
              new Object[] { recintodet.get("maprecintodet_recinto_cod") })).intValue();
          int edificioCodigo = ((Integer)SqlUtilData.selectValor("SELECT map_edificio_cod\tFROM sch_clinica.tbl_map WHERE map_cod=?", cnx, 
              new Object[] { Integer.valueOf(mapaCodigo) })).intValue();
          String edificioDsc = (String)SqlUtilData.selectValor("select edificio_dsc from sch_clinica.tbl_edificio where edificio_cod=?", cnx, 
              new Object[] { Integer.valueOf(edificioCodigo) });
          consultorio = (new StringBuilder()).append(recintodet.get("maprecintodet_dsc")).append(" - ").append(edificioDsc).toString();
        } 
      } 
      String emDsc = (String)SqlUtilData.selectValor("SELECT espprofatencion_dsc FROM sch_clinica.tbl_espprofatencion where espprofatencion_cod=?", cnx, new Object[] { Integer.valueOf(emDestinoCod) });
      Map<String, Object> map = SqlUtilData.selectUnico(ssch_clinica, "tbl_usuario_app", cnx, "usuario_cuenta", 
          this.requestData.getUsuario());
      int usuarioPersonaCod = ((Integer)map.get("usuario_persona_cod")).intValue();
      Map<String, Object> personaUsuario = SqlUtilData.selectUnico(ssch_clinica, "tbl_persona", cnx, "persona_cod", 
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
  
  /*@GET
  @Path("enviarComprobante")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Map<String, Object> enviarComprobante(@QueryParam("docVenta") String docVenta) {
	Map<String, Object> mapResponse = new HashMap<String, Object>();
	String mensaje = "";
  	try {
  		int maxRetries = 3;
  		int attempts = 0;
  		boolean success = false;

  		while (attempts < maxRetries && !success) {
  		    attempts++;
  		    try {
  		        WebServicesService service = new WebServicesService();
  		        WebServices port = service.getWebServicesPort();
  		        System.out.println(docVenta);
  		        System.out.println(this.requestData.getUsuario());
  		        DatosDocumentoVentaRps rps = port.webFinEnviarEmailClienteApp(docVenta, this.requestData.getUsuario(), idSoap, keySoap);
  		        if (rps.getMensaje().trim().isEmpty() && rps.getMsgError().trim().isEmpty() && rps.getCodError() == 0) {
  		            success = true;
  		        } else {
	  		        try {
	  		        	service = new WebServicesService();
	  		            port = service.getWebServicesPort();
	  		            
	  		            rps = port.webFinConsultarDocumentoVenta(idSoap, keySoap, docVenta);
	  		              System.out.println(rps.getMensaje());
	  		              System.out.println(rps.getCodError());
	  		              System.out.println(rps.getMsgError());
	  		    	}catch (Exception e) {
	  		    		e.printStackTrace();
	  		    	}   	
  		            System.out.println("Intento " + attempts + " fallido.");
  		            System.out.println(rps.getMensaje());
  		            System.out.println(rps.getCodError());
  		            System.out.println(rps.getMsgError());
  		        }
  		        if (!success && attempts < maxRetries) {
  		            System.out.println("Esperando 3 segundos antes de reintentar...");
  		            Thread.sleep(3000); // 3000 milisegundos = 3 segundos
  		        }
  		    } catch (Exception e) {
  		        e.printStackTrace(); // Imprime el error para depuración
  		        System.out.println("Error en intento " + attempts);
	  		      if (attempts < maxRetries) {
	  	            try {
	  	                System.out.println("Esperando 3 segundos antes de reintentar...");
	  	                Thread.sleep(3000); // Pausa de 3 segundos
	  	            } catch (InterruptedException ie) {
	  	                Thread.currentThread().interrupt(); // Manejo de interrupción
	  	            }
	  	        }
  		    }
  		}
  		if (!success) {
  		    mensaje = "El proceso falló después de " + maxRetries + " intentos.";
  		    mapResponse.put("mensaje", mensaje);
  		} else {
  			mensaje = "El proceso fue exitoso después de " + attempts + " intento(s).";
  			mapResponse.put("mensaje", mensaje);
  		}
  		
	} catch (Exception e) {
        e.printStackTrace();
			mensaje = "Hubo un error al enviar el mensaje.";
			mapResponse.put("mensaje", mensaje);
    }
	  	
    return mapResponse;
  }*/
  
  @GET
  @Path("validarCita")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Map<String, Object> validarCitaRegistro(@QueryParam("fechaProgramacion") String fechaProg,@QueryParam("codProf") Integer codProf,@QueryParam("codHorario") Integer codHorario,@QueryParam("codPaciente") Integer codPaciente) {
	  Connection cnx = this.config.txIni();
	    String dispoDate = fechaProg.replace("T", " ");
	    String newDispoDate = dispoDate.replace(":00.0", "");
	    newDispoDate = newDispoDate.replace("Z", "");
	    Object[] parametros = new Object[] {Integer.valueOf(codProf), Integer.valueOf(codHorario), newDispoDate };
	    Map<String, Object> mapHorario= SqlUtilData.execSelectUnico(sValidarHorario, cnx, parametros);
	    if(mapHorario != null) {
	        Object cantRegObj = mapHorario.get("cant_reg");
	        if (cantRegObj != null) {
	            if (cantRegObj.toString().equals("1")) {
	                throw UtilResponse.rsException(Response.Status.CONFLICT, "Ya hay una reserva para este horario, selecciona otro.");
	            }
	        }
	    }
	    
	    mapHorario.clear();
	    parametros = new Object[] {newDispoDate,Integer.valueOf(codPaciente) };
	    mapHorario= SqlUtilData.execSelectUnico(sCitaMismaHora, cnx, parametros);
	    if(mapHorario != null) {
	        Object cantRegObj = mapHorario.get("programadas");
	        if (cantRegObj != null) {
	            if (cantRegObj.toString().equals("1")) {
	                throw UtilResponse.rsException(Response.Status.CONFLICT, "Tienes un horario programado para esta hora, no puedes agendar otro al mismo tiempo.");
	            }
	        }
	    }
	    
	    
	    mapHorario.clear();
	    parametros = new Object[] { Integer.valueOf(codHorario) };
	    mapHorario = SqlUtilData.execSelectUnico(validarLimiteCitas, cnx, parametros);
	    if (mapHorario != null) {
	        Integer limite = mapHorario.get("limite") != null ? Integer.valueOf(mapHorario.get("limite").toString()) : null;
	        Integer citas = Integer.valueOf(mapHorario.get("citas").toString());
	        if (limite != null && limite.equals(citas)) {
	            throw UtilResponse.rsException(Response.Status.CONFLICT, "Se ha alcanzado el limite de citas para este horario, intenta con otra fecha.");
	        }
	    }
	    
	    this.config.cerrarCnx(cnx);
	    Map<String, Object> response = new HashMap<String, Object>();
	    response.put("success", true);
	    response.put("message", "Horario disponible para la recepción");
	    return response;
  }
  
  
  @POST
  @Path("guardar-cita")
  @Produces({"application/json"})
  @Consumes({"application/json"})
  public Map<String, Object> guardarCita(Map<String, Object> mapIn) {
    Connection cnx = this.config.txIni();
    Map<String, Object> mapResponse = new HashMap<String, Object>();
    //Integer codCita = null;
    mapResponse = exeGuardarCitaLuxor(mapIn, cnx);
	//mapResponse.put("codCitaMedica", codCita);
	//mapResponse.put("descripcion", "Se ha registrado la cita correctamente.");
	//mapResponse.put("success", true);
    /*try {
        codCita = exeGuardarCitaLuxor(mapIn, cnx);
    	mapResponse.put("codCitaMedica", codCita);
    	mapResponse.put("descripcion", "Se ha registrado la cita correctamente.");
    	mapResponse.put("success", true);
      DatosPasoDatosVPSDto vps = r.getValue();
      try {
        enviarDatosVPS(vps, cnx);
      } catch (Exception e) {
        System.out.println("Ocurrio un error al enviar cita " + citacod + " al VPS. " + e.getMessage());
      } 
    } catch (Exception e) {
      e.printStackTrace();
      throw UtilResponse.rsException(Response.Status.INTERNAL_SERVER_ERROR, String.valueOf(e.getClass().getName()) + "." + 
          e.getMessage() + "." + DateUtil.toStr(new Date(), "yyyy-MM-dd HH:mm:ss"));
  	
    } finally {
    	this.config.txFin(cnx);
	    this.config.cerrarCnx(cnx);
    }*/
	this.config.txFin(cnx);
    this.config.cerrarCnx(cnx);
    
    if(!mapIn.get("emisionDocumento").toString().equals("COBERTURADO")) {    	
    	try {
    		WebServicesService service = new WebServicesService();
    		WebServices port = service.getWebServicesPort();
    		
    		DatosDocumentoVentaRps rps = port.webFinConsultarDocumentoVenta(idSoap, keySoap, mapResponse.get("docVenta").toString());
    		System.out.println(rps.getMensaje());
    		System.out.println(rps.getCodError());
    		System.out.println(rps.getMsgError());
    	}catch (Exception e) {
    		e.printStackTrace();
    	}   	  	
    }
    
    return mapResponse;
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
  
  public static String completeStringLeft(String input, int totalLength, String padChar) {
      if (input.length() >= totalLength) {
          return input;
      }
      int padLength = totalLength - input.length();
      StringBuilder padding = new StringBuilder();
      for (int i = 0; i < padLength; i++) {
          padding.append(padChar);
      }
      return padding.toString() + input;
  }
  
  public Map<String, Object> generarComprobanteVente(int tCodDocumento, Connection cnx, Timestamp hoyts) {
	  Map<String, Object> mapSelectCajaIp = SqlUtilData.selectUnico(schGestion, "tbl_cja_cajaipdet", cnx, "cajaipdet_codigo", Integer.valueOf(tCodDocumento), "cajaipdet_codorg", Integer.valueOf(1));
	  Map<String, Object> mapCreateDocVenta = new HashMap<String, Object>();
	  if(mapSelectCajaIp != null) {
		  System.out.println("Map Caja IP: " + mapSelectCajaIp);
		  String codDocVenta = null;
		  Integer codigo = Integer.valueOf(mapSelectCajaIp.get("cajaipdet_codigo").toString());
		  String serie = mapSelectCajaIp.get("cajaipdet_serie").toString();
		  String numero = mapSelectCajaIp.get("cajaipdet_numero").toString();
		  Integer tpDocumento = Integer.valueOf(mapSelectCajaIp.get("cajaipdet_tpdocumento").toString());
		  String strTpDocumento = String.valueOf(tpDocumento);
          strTpDocumento = UtilAppString.completeStringLeft(strTpDocumento, 3, "0");
          
          codDocVenta = strTpDocumento + serie + numero;
		  
		  mapCreateDocVenta.put("docventa_codigo", codDocVenta);
		  mapCreateDocVenta.put("docventa_tpdocumento", tpDocumento);
		  mapCreateDocVenta.put("docventa_serie", serie);
		  mapCreateDocVenta.put("docventa_numero", numero);
		  mapCreateDocVenta.put("docventa_tpcalculo", Integer.valueOf(consultarParam(cnx, "SYS_VALIDAR_TPCAL")));
		  
		  Integer correlativo = UtilAppNumber.convertStringToInteger(numero);
		  System.out.println("Correlativo: " + correlativo);
		  if(correlativo != null) {
			  correlativo++;
			  String strNumero = completeStringLeft(correlativo.toString(), 8, "0");
			  System.out.println("Correlativo STR: " + strNumero);
			  String sql = "UPDATE sch_gestion.tbl_cja_cajaipdet \r\n"
					  + "                                  SET \r\n"
					  + "                                  cajaipdet_numero = ?, \r\n"
					  + "                                  cajaipdet_fauditoria = ?, \r\n"
					  + "                                  cajaipdet_usrauditoria = ?, \r\n"
					  + "                                  cajaipdet_ipauditoria = ? \r\n"
					  + "                                  WHERE cajaipdet_serie = ? AND \r\n"
					  + "                                  cajaipdet_tpdocumento = ? AND \r\n"
					  + "                                  cajaipdet_codorg = ?";
			  
			  try (PreparedStatement pstmt = cnx.prepareStatement(sql)) {
				  pstmt.setString(1, strNumero); 
				  pstmt.setTimestamp(2, hoyts);      
				  pstmt.setString(3, this.requestData.getUsuario20());  
				  pstmt.setString(4, this.requestData.getRemoteAddress()); 
				  pstmt.setString(5, serie);              
				  pstmt.setInt(6, tpDocumento);                  
				  pstmt.setInt(7, 1);                  		    
				  int affectedRows = pstmt.executeUpdate();
				  System.out.println(affectedRows);
			  } catch (Exception e) {
				  e.printStackTrace();
			  }
			  
		  }
	  }
	  
	    
	  
	  return mapCreateDocVenta;
  }
  
  public Map<String, Object> consultarProfReciboporTpRefCodigo(int tTpReferencia, int tCodReferencia, int tCodOrg, Connection cnx){
	  Map<String, Object> mapParametros = new HashMap<String, Object>();
	  mapParametros.put("profrecibo_tpreferencia", Integer.valueOf(tTpReferencia));
	  mapParametros.put("profrecibo_codreferencia", Integer.valueOf(tCodReferencia));
	  mapParametros.put("profrecibo_codorg", Integer.valueOf(tCodOrg));
	  Map<String, Object> mapConsulta = SqlUtilData.selectUnico(schGestion, "tbl_sia_profrecibo", cnx, mapParametros);
	  
	  return mapConsulta;
  }
  
  public String generateReciboProfesional(int tCodProfesional, int codOrg,  Connection cnx, Timestamp hoyts) {
	  
	  String codRecibo = null;
	  Map<String, Object> mapParametros = new HashMap<String, Object>();
	  mapParametros.put("profesional_codigo", Integer.valueOf(tCodProfesional));
	  mapParametros.put("profesional_codorg", Integer.valueOf(codOrg));
	  Map<String, Object> mapReciboProf = SqlUtilData.selectUnico(schGestion, "tbl_sia_profesional", cnx, mapParametros);
	  
	  if(mapReciboProf != null) {
		  Integer correlativo = UtilAppNumber.convertStringToInteger(mapReciboProf.get("profesional_correlativo").toString());
		  
		  if(correlativo != null) {
			  correlativo++;
			  codRecibo = UtilAppString.completeStringLeft(correlativo.toString(), 8, "0");
			  String sql = "UPDATE sch_gestion.tbl_sia_profesional SET"
			  		+ "                                                        profesional_correlativo = ?, "
			  		+ "                                                        profesional_fauditoria = ?, "
			  		+ "                                                        profesional_usrauditoria = ?, "
			  		+ "                                                        profesional_ipauditoria = ? "
			  		+ "                                                        WHERE profesional_codigo = ? AND profesional_codorg = ?";

			  try (PreparedStatement pstmt = cnx.prepareStatement(sql)) {
				    pstmt.setInt(1, correlativo); 
				    pstmt.setTimestamp(2, hoyts);      
				    pstmt.setString(3, this.requestData.getUsuario20());  
				    pstmt.setString(4, this.requestData.getRemoteAddress());         
				    pstmt.setInt(5, tCodProfesional);                  
				    pstmt.setInt(6, 1);                  		    
				    int affectedRows = pstmt.executeUpdate();
				} catch (Exception e) {
				    e.printStackTrace();
				}
			  
		  }
	  }
	  
	  
	  return codRecibo;
  }
  
  public String generateReciboCaja (int tTpDocumento, int tCodCaja, Timestamp hoyts , Connection cnx) {
	  String codRecibo = null;
	  Map<String, Object> mapCajaParam = new HashMap<String, Object>();
	  mapCajaParam.put("cajaipdet_tpdocumento", Integer.valueOf(tTpDocumento));
	  mapCajaParam.put("cajaipdet_codcaja", Integer.valueOf(tCodCaja));
	  mapCajaParam.put("cajaipdet_codorg", Integer.valueOf(1));
	  Map<String, Object> mapCajaIpDet = SqlUtilData.selectUnico(schGestion, "tbl_cja_cajaipdet", cnx, mapCajaParam);
	  
	  if(mapCajaIpDet != null) {
		  //int codigo = Integer.parseInt(mapCajaIpDet.get("cajaipdet_codigo").toString());
		  String serie = mapCajaIpDet.get("cajaipdet_serie").toString();
		  String numero = mapCajaIpDet.get("cajaipdet_numero").toString();
		  System.out.println(numero);
		  //String equipoSerie = mapCajaIpDet.get("cajaipdet_equiposerie").toString();
		  codRecibo = serie + numero;
		  Integer correlativo = UtilAppNumber.convertStringToInteger(numero);
		  
		  if(correlativo != null) {
			  correlativo++;
			  String strNumero = UtilAppString.completeStringLeft(correlativo.toString(), 8, "0");
			  System.out.println(strNumero);
			  String sql = "UPDATE sch_gestion.tbl_cja_cajaipdet "
                      + "SET "
                      + "cajaipdet_numero = ?, "
                      + "cajaipdet_fauditoria = ?, "
                      + "cajaipdet_usrauditoria = ?, "
                      + "cajaipdet_ipauditoria = ? "
                      + "WHERE cajaipdet_serie = ? AND "
                      + "cajaipdet_tpdocumento = ? AND "
                      + "cajaipdet_codorg = ?";

				  try (PreparedStatement pstmt = cnx.prepareStatement(sql)) {
					    pstmt.setString(1, strNumero); 
					    pstmt.setTimestamp(2, hoyts);      
					    pstmt.setString(3, this.requestData.getUsuario20());  
					    pstmt.setString(4, this.requestData.getRemoteAddress());         
					    pstmt.setString(5, serie);                  
					    pstmt.setInt(6, tTpDocumento);                  		    
					    pstmt.setInt(7, 1);                  		    
					    int affectedRows = pstmt.executeUpdate();
					    System.out.println(affectedRows);
					} catch (Exception e) {
					    e.printStackTrace();
					}
		  }
	  }
	  
	  return codRecibo;
  }
  
  public  List<Map<String, Object>> obtenerDetalleCondicionMedica(int tCodOa, Connection cnx){
	  
	  Map<String, Object> oaCondicion = new HashMap<String, Object>();
	  oaCondicion.put("oacondicion_codoamed", Integer.valueOf(tCodOa));
	  List<Map<String, Object>> lstConMed = new LinkedList<Map<String,Object>>();
	  List<Map<String, Object>> lstCondicion = SqlUtilData.select(schGestion, "tbl_sia_oacondicion", cnx, oaCondicion);
	  
	  if(lstCondicion != null && !lstCondicion.isEmpty()) {
		   Map<String, Map<String, Object>> grupoMap = new HashMap<>(); // Para almacenar los grupos por tipo

		    for (Map<String, Object> mapCondicion : lstCondicion) {
		        String tipoCondicion = mapCondicion.get("oacondicion_tipo") != null ? 
		                               mapCondicion.get("oacondicion_tipo").toString().toUpperCase() : "";

		        Map<String, Object> grupoSel = grupoMap.get(tipoCondicion);

		        if (grupoSel == null) {
		            grupoSel = new HashMap<>();
		            grupoSel.put("tipo", tipoCondicion);

		            // Descripciones por tipo
		            Map<String, String> tipoDescripcionMap = new HashMap<>();
		            tipoDescripcionMap.put("PR", "PREEXISTENCIA");
		            tipoDescripcionMap.put("EX", "EXCLUSIONES");
		            tipoDescripcionMap.put("CA", "CARENCIAS");
		            tipoDescripcionMap.put("CM", "OBSERVACIONES");
		            tipoDescripcionMap.put("EN", "ENFERMEDAD");
		            tipoDescripcionMap.put("TE", "TIEMPO ESPERA");

		            grupoSel.put("descripcionTipo", tipoDescripcionMap.getOrDefault(tipoCondicion, "DESCONOCIDO"));
		            grupoSel.put("detalle", new ArrayList<Map<String, Object>>()); // Inicializa lista de detalles
		            grupoMap.put(tipoCondicion, grupoSel);
		        }

		        Map<String, Object> regCmed = new HashMap<>();
		        regCmed.put("tipo", tipoCondicion);
		        regCmed.put("identificador", mapCondicion.get("oacondicion_identificador").toString());
		        regCmed.put("descripcion", mapCondicion.get("oacondicion_descripcion").toString());
		        regCmed.put("observacion", mapCondicion.get("oacondicion_observacion").toString());

		        // Añadir detalle a la lista
		        List<Map<String, Object>> detalles = (List<Map<String, Object>>) grupoSel.get("detalle");
		        detalles.add(regCmed);
		    }

		    // Convertir mapa a lista para lstConMed
		    lstConMed.addAll(grupoMap.values());
	  }
	  
	  return lstConMed;
  }
 
  public int validarInicioTurno(String audiUsuario, Integer codOrg, String audiIp, Connection cnx) {
	  int codTurno = 0;
      Date hoy = new Date();
      Map<String, Object> mapCuenta = SqlUtilData.selectUnico(schGestion, "tbl_app_usrapp", cnx, "usrapp_cuenta", audiUsuario);
      
      if(mapCuenta == null) {
          throw UtilResponse.rsException(Response.Status.CONFLICT, "No hay una cuenta registrada con ese usuario.");
      }
        
      Map<String, Object> mapPersona = SqlUtilData.selectUnico(schGestion, "tbl_man_persona", cnx, "persona_codigo", Integer.valueOf(mapCuenta.get("usrapp_codentidad").toString()));
      
      if(mapPersona == null) {
          throw UtilResponse.rsException(Response.Status.CONFLICT, "No hay persona registrada con el codigo de identidad.");

      }
      /**/
      Object [] params = new Object [] { Integer.valueOf(mapPersona.get("persona_codigo").toString()), Integer.valueOf(1), codOrg};
      Map<String, Object> mapTurno = SqlUtilData.execSelectUnico("SELECT * FROM sch_gestion.tbl_cja_turno tur  WHERE tur.turno_codpersona = ? AND tur.turno_estado = ? AND tur.turno_codorg = ? ORDER BY tur.turno_codigo ASC", cnx, params);
      System.out.println(mapTurno);
      if(mapTurno != null) {
    	  
    	  if(!validarFechaTurno(mapTurno.get("turno_finicio").toString(), hoy)) {
    		  
    		  Map<String, Object> mapUpdTurno = new HashMap<String, Object>();
    		  mapUpdTurno.put("turno_codigo",Integer.valueOf(mapTurno.get("turno_codigo").toString()));
    	      Timestamp fechaFin = obtenerFechaFin(mapTurno.get("turno_finicio"));
    	      mapUpdTurno.put("turno_ffin", fechaFin);
    		  mapUpdTurno.put("turno_habilitado", Integer.valueOf(0));
    		  mapUpdTurno.put("turno_estado", Integer.valueOf(0));
    		  mapUpdTurno.put("turno_fauditoria", new Timestamp(hoy.getTime()));
    		  mapUpdTurno.put("turno_usrauditoria", audiUsuario);
    		  mapUpdTurno.put("turno_ipauditoria", audiIp);
    		  
    		  SqlUtilData.update(schGestion, "tbl_cja_turno", mapUpdTurno, "turno_codigo", cnx);
    		  
    		  codTurno = 0;
    	  }else {
    		  codTurno = Integer.valueOf(mapTurno.get("turno_codigo").toString());
    	  }
      }
      
	  return codTurno;
  }
  
  public Map<String, Object> obtenerInfoCajero(String usuario, Connection cnx) {
      Map<String, Object> mapCuenta = SqlUtilData.selectUnico(schGestion, "tbl_app_usrapp", cnx, "usrapp_cuenta", usuario);
      
      if(mapCuenta == null) {
          throw UtilResponse.rsException(Response.Status.CONFLICT, "No hay una cuenta registrada con ese usuario.");
      }
        
      Map<String, Object> mapPersona = SqlUtilData.selectUnico(schGestion, "tbl_man_persona", cnx, "persona_codigo", Integer.valueOf(mapCuenta.get("usrapp_codentidad").toString()));
      
      if(mapPersona == null) {
          throw UtilResponse.rsException(Response.Status.CONFLICT, "No hay persona registrada con el codigo de identidad.");

      }
      
      return mapPersona;
  }
  
  public Timestamp obtenerFechaFin(Object turnoInicio) {
	    try {
	        Timestamp timestamp = (Timestamp) turnoInicio;
	        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
	        String fechaFormateada = dateFormat.format(timestamp) + " 23:59:59";	        
	        SimpleDateFormat fullFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	        Date fechaConHora = fullFormat.parse(fechaFormateada);
	        return new Timestamp(fechaConHora.getTime());
	    } catch (Exception e) {
	        e.printStackTrace();
	        return null;
	    }
  }
  
  public boolean validarFechaTurno(String fechaIni, Date fechaHoy) {
      try {
          SimpleDateFormat originalFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
          Date fechaInicio = originalFormat.parse(fechaIni);
          SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
          String fechaInicioStr = sdf.format(fechaInicio);
          String hoyStr = sdf.format(fechaHoy);
          System.out.println(hoyStr);
          System.out.println(fechaInicioStr);
          
          if (fechaInicioStr.equals(hoyStr)) {
              return true;
          } else {
              return false;
          }
      } catch (Exception e) {
          e.printStackTrace();
          return false;
      }
  }
  
  public Map<String, Object> exeGuardarCitaLuxor(Map<String, Object> mapIn, Connection cnx) {
    Date hoy = new Date();
    Timestamp hoyts = new Timestamp(hoy.getTime());
    boolean pagado = Mapo.mbool(mapIn, "pagado");
    int codEsp = Mapo.mint(mapIn, "codEspecialidad");
    int paCod = Mapo.mint(mapIn, "codProfesional");
    int aseguradoraCod = Mapo.mint(mapIn, "codSeguro");
    int codPaciente = Mapo.mint(mapIn, "codPaciente");
    int tpPaciente = Mapo.mint(mapIn, "tpPaciente");
    int duracion = Mapo.mint(mapIn, "duracion");
    int appClient = Mapo.mint(mapIn, "appClient");
    int codHorario = Mapo.mint(mapIn, "codHorario");
    String tipoDocCliente = Mapo.mstring(mapIn, "tipoDocCliente");
    int codCliente = Mapo.mint(mapIn, "codCliente");
    int nroTurno = Mapo.mint(mapIn, "nroTurno");
    double precioConsulta = Mapo.mdouble(mapIn, "precioCMedica");
    String fechaProg = Mapo.mstring(mapIn, "fechaProgramacion");
    String tipoDocumentoEmision = Mapo.mstring(mapIn, "emisionDocumento");
    Object infoSeguro = mapIn.get("informacionSeguro");
    Object infoPersonaSeguro = mapIn.get("informacionPersonaSeguro");
    String tokenVenta = Mapo.mString(mapIn, "tokenVenta");
    Map<String, Object> mapInfoSeguroPersona = new HashMap<String, Object>();
    Map<String, Object> mapInfo = new HashMap<String, Object>();
    List<Map<String, Object>> detalleCobertura = new ArrayList<Map<String,Object>>();
    Map<String, Object> mapCobertura = new HashMap<String, Object>();
    Map<String, Object> mapProcedimientosGeneral = null;
    List<Map<String, Object>> detalleCoPagoDife = null;
    Map<String, Object> detalleProcEspRes = null;
    List<Map<String, Object>> detalleCondicion = null;
    //Integer codPnegocio = Integer.parseInt(consultarParam(cnx, "CODIGO_NEG_PARTICULAR"));
    int codPnegocio = Mapo.mint(mapIn, "codPlanNegocio");
    String usuarioCaja = consultarParam(cnx, "CODIGO_CJ_USR_VIRTUAL");
    Integer codCaja = Integer.valueOf(consultarParam(cnx, "CODIGO_CJ_VIRTUAL"));
    if(infoPersonaSeguro != null && infoSeguro != null) {
    	
    	mapInfoSeguroPersona = (Map<String, Object>) mapIn.get("informacionPersonaSeguro");
    	codPnegocio = Integer.valueOf(mapInfoSeguroPersona.get("codPlanNegocio").toString());
    	
        mapInfo = (Map<String, Object>) mapIn.get("informacionSeguro");

        detalleCobertura = (List<Map<String, Object>>) mapInfo.get("detalleCobertura");
        mapCobertura = detalleCobertura.get(0);
        
        mapProcedimientosGeneral = (Map<String, Object>) mapInfoSeguroPersona.get("procedimientosCobertura");
        if(mapProcedimientosGeneral != null) {
        	detalleCoPagoDife = (List<Map<String, Object>>) mapProcedimientosGeneral.get("detalleCoPagoDife");
        	System.out.println(detalleCoPagoDife);
        	detalleProcEspRes = (Map<String, Object>) mapProcedimientosGeneral.get("detalleProcEspRes");
        }

    }
    
    if (codCliente == 0) {
        codCliente = codPaciente;
    }
    
    boolean ver = false;
    if(ver) {
    	throw UtilResponse.rsException(Response.Status.CONFLICT, "Excepcion controlada");
    }
    
    String clienteRegistro = "";
    
    if(appClient == 2) {
    	clienteRegistro = "whatsapp";
    }
    else if (appClient == 1) {
    	clienteRegistro = "portalweb";
    }
    
    
    Map<String, Object> datosCajero = obtenerInfoCajero(usuarioCaja, cnx);
    
    LocalDateTime dateTime = LocalDateTime.parse(fechaProg.replace("Z",""), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    Timestamp timestamp = Timestamp.valueOf(dateTime);
    String dispoDate = fechaProg.replace("T", " ");
    String newDispoDate = dispoDate.replace(":00.0", "");
    newDispoDate = newDispoDate.replace("Z", "");
    Object[] parametros = new Object[] {Integer.valueOf(paCod), Integer.valueOf(codHorario), newDispoDate };
    Map<String, Object> mapHorario= SqlUtilData.execSelectUnico(sValidarHorario, cnx, parametros);
    if(mapHorario != null) {
        Object cantRegObj = mapHorario.get("cant_reg");
        if (cantRegObj != null) {
            if (cantRegObj.toString().equals("1")) {
                throw UtilResponse.rsException(Response.Status.CONFLICT, "Ya hay una reserva para este horario, selecciona otro.");
            }
        }
    }
    
    mapHorario.clear();
    parametros = new Object[] {newDispoDate,Integer.valueOf(codPaciente) };
    mapHorario= SqlUtilData.execSelectUnico(sCitaMismaHora, cnx, parametros);
    if(mapHorario != null) {
        Object cantRegObj = mapHorario.get("programadas");
        if (cantRegObj != null) {
            if (cantRegObj.toString().equals("1")) {
                throw UtilResponse.rsException(Response.Status.CONFLICT, "Tienes un horario programado para esta hora, no puedes agendar otro al mismo tiempo.");
            }
        }
    }

    
    Map<String, Object> persona = SqlUtilData.selectUnico(schGestion, "tbl_man_persona", cnx, "persona_codigo", Integer.valueOf(codPaciente));
    String personaNombreCompleto = (new StringBuilder()).append(persona.get("persona_apaterno")).append(" ").append(persona.get("persona_amaterno"))
      .append(",").append(" ").append(persona.get("persona_nombre1")).append(" ")
      .append((persona.get("persona_nombre2") != null) ? persona.get("persona_nombre2") : "").toString();
    
    
    Map<String, Object> especialidad = SqlUtilData.selectUnico(schGestion, "tbl_sia_cespecialidad", cnx, sespprofatencion_cod, 
        Integer.valueOf(codEsp));
    String emdsc = (String)especialidad.get("especialidad_dsc");
    
    
    //int tarifarioCodigo = ((Integer)especialidad.get("espprofatencion_tarifariodet_cod")).intValue();
    //int tarifarioItem = ((Integer)especialidad.get("espprofatencion_tarifariodet_item")).intValue();
    Map<String, Object> medicoPersona = SqlUtilData.selectUnico(schGestion, "tbl_man_persona", cnx, "persona_codigo", Integer.valueOf(paCod));
    String medicoNombreCompleto = (new StringBuilder()).append(medicoPersona.get("persona_apaterno")).append(" ")
      .append(medicoPersona.get("persona_amaterno")).append(",").append(" ")
      .append(medicoPersona.get("persona_nombre1")).append(" ")
      .append((medicoPersona.get("persona_nombre2") != null) ? medicoPersona.get("persona_nombre2") : "").toString();
    
    
    Map<String, Object> aseguradora = SqlUtilData.selectUnico(schGestion, "tbl_man_empresa", cnx, "empresa_codigo", Integer.valueOf(aseguradoraCod));
    String aseguradorarazonsoc = (String)aseguradora.get("empresa_razonsocial");
    
    Map<String, Object> paciente = SqlUtilData.selectUnico(schGestion, "tbl_sia_paciente", cnx, "paciente_codigo", Integer.valueOf(codPaciente));
    
    Map<String, Object> medicoPa = SqlUtilData.selectUnico(schGestion, "tbl_sia_profesional", cnx, "profesional_codigo", Integer.valueOf(paCod));
    //Map<String, Object> usuario = SqlUtilData.selectUnico(schGestion, "tbl_app_usrapp", cnx, "usrapp_cuenta", this.requestData.getUsuario());
    //int usuarioPersonaCod = ((Integer)usuario.get("usrapp_codentidad")).intValue();
    Map<String, Object> personaUsuario = SqlUtilData.selectUnico(schGestion, "tbl_man_persona", cnx, "persona_codigo", Integer.valueOf(codPaciente));
    String usuarioNombreCompleto = (new StringBuilder()).append(personaUsuario.get("persona_apaterno")).append(" ")
      .append(personaUsuario.get("persona_amaterno")).append(",").append(" ")
      .append(personaUsuario.get("persona_nombre1")).append(" ")
      .append((personaUsuario.get("persona_nombre2") != null) ? personaUsuario.get("persona_nombre2") : "").toString();
    
    String hccod = "";
    hccod = paciente.get("paciente_nrohistoria").toString();

    
    Integer codEmpresa = 1;
    Integer codASeguro = 1;
    Integer tipoAtencion = 4;
    String codCobertura = null;
    String dscCobertura = null;
    Double deducible = null;
    Double coaSeguro = 0.0;
    String nroAsegurado = null;
    String edadPaciente = null;
    String fechaIniVigencia = null;
    String fechaFinVigencia = null;
    String nroSOrigen = null;
    String nroAccidente = null;
    String nroContrato = null;
    String nroCertificado = null;
    String restriccion = null;
    String finCarencia = null;
    String obsConDesp = null;
    String observacion = null;
    String observacionAsegurado = null;
    String observacionAsegAdicional = null;
    String nroPlan = null;
    String nomTitular = null;
    String nomEntidad = null;
    String direcMedico = null;
    String jsonAsegurado = null;
    String fechaAfiliacion = null;
    Double cConsulta = null;
    String tipoAutorizacion = null;
    String tipoAutorizacion2 = null;
    String nroAutorizacion = null;
    String nroAutorizacion2 = null;
    String codPlanSalud = "0";
    String codParentesco = "1";
    String codProducto = null;
    String dscProducto = null;
    Integer codEntidad = 1;
    Integer codTitularPersona = codPaciente;
    Integer codAfiliacion = 1;
    Integer codECivil = Integer.parseInt(consultarParam(cnx, "DEFAULT_SII_ID"));
    Integer tipoMoneda = 1;
    Integer fSiteds = 0;
    String descripcionEspecialidad = "";
    
    if(aseguradoraCod == 2 && infoSeguro != null && infoPersonaSeguro != null) {
    	
    	nroSOrigen = "";
    	nroAccidente = "";
    	jsonAsegurado = (String) mapInfoSeguroPersona.get("fullCoberturaPaciente");
    	cConsulta = 100.00;
    	codEmpresa = ((BigDecimal) mapInfoSeguroPersona.get("codEmpresa")).intValue();
    	codASeguro = tpPaciente;
    	codPnegocio = ((BigDecimal) mapInfoSeguroPersona.get("codPlanNegocio")).intValue();
    	dscCobertura = (String) mapInfoSeguroPersona.get("coberturaDescripcion").toString();
    	edadPaciente = mapInfoSeguroPersona.get("edadPaciente").toString();
    	fechaIniVigencia = (String) mapInfoSeguroPersona.get("feIniVigencia").toString();
    	fechaFinVigencia = (String) mapInfoSeguroPersona.get("feFinVigencia").toString();
    	dscProducto = (String) mapInfoSeguroPersona.get("descProducto").toString();       
    	codTitularPersona = ((BigDecimal) mapInfoSeguroPersona.get("codTitularPersona")).intValue();
    	codEntidad = ((BigDecimal) mapInfoSeguroPersona.get("codEmpresa")).intValue();
    	fechaAfiliacion = (String) mapInfoSeguroPersona.get("feAfiliacion").toString();
    	observacion = "";
    	observacionAsegurado = mapInfoSeguroPersona.get("obsAsegurado").toString().trim().isEmpty() ? "0" : mapInfoSeguroPersona.get("obsAsegurado").toString() ;
    	observacionAsegAdicional = (String) mapInfoSeguroPersona.get("obsAseguradoAdicional").toString();
    	direcMedico = "Dpto:              Provincia:             Distrito:                 Direccion:";
    	
    	
    	nomTitular = mapInfo.get("noPaTitular").toString() + " " +  mapInfo.get("noMaTitular").toString() + " " + mapInfo.get("noTitular").toString();
    	nomEntidad = mapInfo.get("noPaContratante").toString();
    	nroAsegurado = mapInfo.get("coAfPaciente").toString();
    	codParentesco = mapInfo.get("coParentesco").toString();
    	nroContrato = mapInfo.get("nuContratoPaciente").toString().trim().isEmpty() ? mapInfo.get("nuPoliza").toString() : mapInfo.get("nuContratoPaciente").toString() ;
    	nroCertificado = mapInfo.get("nuCertificado").toString();
    	nroPlan = mapInfo.get("nuPlan").toString();
    	codPlanSalud = mapInfo.get("tiPlanSalud").toString();
    	codProducto = mapInfo.get("coProducto").toString();
    	codAfiliacion = Integer.valueOf(mapInfo.get("coTiPoliza").toString());
    	Object estadoCivil = mapInfo.get("esMarital");
    	codECivil = (estadoCivil != null && !estadoCivil.toString().trim().isEmpty())
    	        ? Integer.valueOf(estadoCivil.toString().trim())
    	        : 0;
    	tipoMoneda = Integer.valueOf(mapInfo.get("coMoneda").toString());
    	
    	
    	
    	
    	codCobertura = mapCobertura.get("coberturaCodigo").toString();
    	restriccion = mapCobertura.get("coInRestriccion").toString();
    	deducible = Double.valueOf(mapCobertura.get("deducible").toString());
    	coaSeguro = Double.valueOf(mapCobertura.get("coaseguro").toString()); //coSubTiCobertura
    	
    	
    	Map<String, Object> mapOut = SqlUtil.selectUnico(schGestion, sTblAseguradora, cnx, "aseguradora_codigo", Integer.valueOf(tpPaciente));
    	String codIafa = mapOut.get("aseguradora_codiafa").toString();
    	mapOut.clear();  
    	mapOut = SqlUtil.selectUnico(schGestion, sTblOrgVal, cnx, "orgvalor_codigo", Integer.valueOf(1));
    	
    	String sitedsNonce = mapOut.get("orgvalor_sitedsnonce").toString();
    	String sitedsUser =  mapOut.get("orgvalor_sitedsuser").toString();
    	String sitedsPass =  mapOut.get("orgvalor_sitedspass").toString();
    	String idRemitente =  mapOut.get("orgvalor_idremitente").toString();
    	String nroRucIPRESS =  mapOut.get("orgvalor_nrodoc").toString();
    	String caPaciente = "1";
    	String idReceptor = codIafa.replace("40007", "20001");
    	String tiDoPaciente = mapInfo.get("tiDoPaciente").toString();
    	String nuDoPaciente = mapInfo.get("nuDoPaciente").toString();
    	String apPaternoPaciente = mapInfo.get("apPaternoPaciente").toString();
    	String apMaternoPaciente = mapInfo.get("apMaternoPaciente").toString();
    	String noPaciente = mapInfo.get("noPaciente").toString();
    	String coAdmisionista = mapOut.get("orgvalor_admision").toString();
    	String coAfPaciente = mapInfo.get("coAfPaciente").toString();
    	String coEsPaciente = mapInfo.get("coEsPaciente").toString();
    	String nuIdEmpleador = "00001";
    	String nuContratoPaciente = mapInfo.get("nuContratoPaciente").toString();
    	String nuPoliza = mapInfo.get("nuPoliza").toString();
    	String nuCertificado = mapInfo.get("nuCertificado").toString();
    	String coTiPoliza = mapInfo.get("coTiPoliza").toString();
    	String coProducto = mapInfo.get("coProducto").toString();
    	String deProducto = mapInfo.get("deProducto").toString();
    	String nuPlan = mapInfo.get("nuPlan").toString();
    	String tiPlanSalud = mapInfo.get("tiPlanSalud").toString();
    	String coMoneda = mapInfo.get("coMoneda").toString();
    	String coParentesco = mapInfo.get("coParentesco").toString();
    	String soBeneficio = mapInfo.get("soBeneficio").toString();
    	String nuSoBeneficio = mapInfo.get("nuSoBeneficio").toString();
    	mapOut = SqlUtil.selectUnico(schGestion, "tbl_sia_cespecialidad", cnx, "especialidad_codigo", Integer.valueOf(codEsp));
    	String coEspecialidad = (mapOut.get("especialidad_id") != null) ? mapOut.get("especialidad_id").toString() : "";	
    	descripcionEspecialidad = (mapOut.get("especialidad_dsc") != null) ? mapOut.get("especialidad_dsc").toString() : "";	
    	String feNacimiento = mapInfo.get("feNacimiento").toString();
    	String genero = mapInfo.get("genero").toString();
    	String esMarital = mapInfo.get("esMarital").toString();
    	String feIniVigencia = mapInfo.get("feIniVigencia").toString();
    	String feFinVigencia = mapInfo.get("feFinVigencia") != null ?mapInfo.get("feFinVigencia").toString() : "" ;
    	String esCobertura = "";
    	String nuDecAccidente = "";
    	String idInfAccidente = "";
    	String deTiAccidente = "";
    	String feAfiliacion = "";
    	String feOcuAccidente = "";
    	String nuAtencion = "";
    	String idDerFarmacia = "";
    	String tiProducto = "";
    	String deProductoDeFarmacia = "";
    	String feAtencion = "";
    	int nroDoc = (mapInfo.get("coReContratante") != null ? mapInfo.get("coReContratante").toString().trim().length() : 0);
    	String caContrantante = (nroDoc == 8) ? "1" : "2";
    	String noPaContratante = mapInfo.get("noPaContratante").toString();
    	String noMaContratante = mapInfo.get("noMaContratante").toString();
    	String noContratante = mapInfo.get("noContratante").toString();
    	String tiDoContratante = mapInfo.get("tiDoContratante").toString();
    	String idReContratante = mapInfo.get("idReContratante").toString();
    	String coReContratante = mapInfo.get("coReContratante").toString();
    	String caTitular = mapInfo.get("caTitular").toString();
    	String noPaTitular = mapInfo.get("noPaTitular").toString();
    	String coAfTitular = mapInfo.get("coAfTitular").toString();
    	String noMaTitular = mapInfo.get("noMaTitular").toString();
    	String tiDoTitular = mapInfo.get("tiDoTitular").toString();
    	String noTitular =  mapInfo.get("noTitular").toString();
    	String idReTitular = "";
    	String nuDoTitular = mapInfo.get("nuDoTitular").toString();
    	String feInsTitular = mapInfo.get("feInsTitular").toString();
    	
    	String nuCobertura = mapCobertura.get("coberturaCodigo").toString();
    	String obsCobertura = "";
    	String msgObs = "";
    	String msgConEspeciales= "";
    	String nuCobPreExistencia = "";
    	String beMaxInicial = mapCobertura.get("beMaxInicial").toString();
    	String canServicio = "1";
    	String idProducto = mapCobertura.get("idProducto").toString();
    	String coTiCobertura = mapCobertura.get("coTiCobertura").toString();
    	String coSubTiCobertura = mapCobertura.get("coSubTiCobertura").toString();
    	String msgObsPre = mapCobertura.get("msgObs").toString();
    	String msgConEspecialesPre = mapCobertura.get("msgConEspeciales").toString();
    	String coTiMoneda = mapCobertura.get("coTiMoneda").toString();
    	String coPagoFijo = mapCobertura.get("coPagoFijo").toString();
    	String coCalServicio = mapCobertura.get("coCalServicio").toString();
    	String canCalServicio = mapCobertura.get("canCalServicio").toString();
    	String coPagoVariable = mapCobertura.get("coPagoVariable").toString();
    	String flagCG = mapCobertura.get("flagCaGarantia").toString();
    	String detFlagCG = mapCobertura.get("deflagCaGarantia").toString();
    	String feFinCarencia = mapCobertura.get("carenciaFechaFin") != null ? mapCobertura.get("carenciaFechaFin").toString() : "";
    	String feFinEspera = mapCobertura.get("feFinEspera").toString();
    	String detalleProEsp = "[{\"coInProcedimiento\":\"1\",\"coTiProConAmbulatoria\":\"\",\"nuPlanConAmbulatoria\":\"\",\"imDeducible\":\"\",\"poConAmbulatoria\":\"\",\"frConAmbulatoria\":\"\",\"geConAmbulatoria\":\"\",\"caConAmbulatoria\":\"\",\"msgConAmbulatoria\":\"\"}]";
    	String detalleTieEsp = "[{\"coTiEspera\":\"1\",\"idTiEspera\":\"\",\"deTiEspera\":\"\",\"feFinVigenciaTiEspera\":\"\",\"msgTiEspera\":\"\"}]";
    	String detalleExeCar = "[{\"coExCarencia\":\"1\",\"idExCarencia\":\"\",\"deExCarencia\":\"\",\"msgExCarencia\":\"\"}]";
    	String detalleRestric = "[{\"cie10Restricciones\":\"\",\"idRestricciones\":\"\",\"obsRestricciones\":\"\",\"deRestricciones\":\"\",\"msgRestricciones\":\"\",\"monTopeRestricciones\":\"\",\"feFinEsperaRestricciones\":\"\"},{\"cie10Restricciones\":\"\",\"idRestricciones\":\"\",\"obsRestricciones\":\"\",\"deRestricciones\":\"\",\"msgRestricciones\":\"\",\"monTopeRestricciones\":\"\",\"feFinEsperaRestricciones\":\"\"},{\"cie10Restricciones\":\"\",\"idRestricciones\":\"\",\"obsRestricciones\":\"\",\"deRestricciones\":\"\",\"msgRestricciones\":\"\",\"monTopeRestricciones\":\"\",\"feFinEsperaRestricciones\":\"\"},{\"cie10Restricciones\":\"\",\"idRestricciones\":\"\",\"obsRestricciones\":\"\",\"deRestricciones\":\"\",\"msgRestricciones\":\"\",\"monTopeRestricciones\":\"\",\"feFinEsperaRestricciones\":\"\"},{\"cie10Restricciones\":\"\",\"idRestricciones\":\"\",\"obsRestricciones\":\"\",\"deRestricciones\":\"\",\"msgRestricciones\":\"\",\"monTopeRestricciones\":\"\",\"feFinEsperaRestricciones\":\"\"}]";
    	String caRegafi = "";
    	String noPaRegafi = "";
    	String noRegafi = "";
    	String coAfRegafi = "";
    	String noMaRegafi = "";
    	String tiDoRegafi = "";
    	String nuDoRegafi = "";
    	String feNaRegafi = "";
    	String geRegafi = "";
    	String coPaisRegafi = "";
    	String idReRegafi = "";
    	String response = "";
    	String jsonTemplate = "{\"sitedsNonce\":\"%s\",\"sitedsPassword\":\"%s\",\"sitedsUser\":\"%s\",\"idRemitente\":\"%s\",\"idReceptor\":\"%s\",\"apPaternoPaciente\":\"%s\",\"apMaternoPaciente\":\"%s\",\"noPaciente\":\"%s\",\"tiDoPaciente\":\"%s\",\"nuDoPaciente\":\"%s\",\"caPaciente\":\"%s\",\"coAfPaciente\":\"%s\",\"coEsPaciente\":\"%s\",\"coAdmisionista\":\"%s\",\"nuIdenEmpleador\":\"%s\",\"nuContratoPaciente\":\"%s\",\"nuPoliza\":\"%s\",\"nuCertificado\":\"%s\",\"coTiPolizaAfiliacion\":\"%s\",\"coProducto\":\"%s\",\"deProducto\":\"%s\",\"nuPlan\":\"%s\",\"tiPlanSalud\":\"%s\",\"coMoneda\":\"%s\",\"coParentesco\":\"%s\",\"soBeneficio\":\"%s\",\"nuSoBeneficio\":\"%s\",\"coEspecialidad\":\"%s\",\"feNacimiento\":\"%s\",\"genero\":\"%s\",\"esMarital\":\"%s\",\"feIniVigencia\":\"%s\",\"feFinVigencia\":\"%s\",\"esCobertura\":\"%s\",\"nuDecAccidente\":\"%s\",\"idInfAccidente\":\"%s\",\"deTiAccidente\":\"%s\",\"feAfiliacion\":\"%s\",\"feOcuAccidente\":\"%s\",\"nuAtencion\":\"%s\",\"idDerFarmacia\":\"%s\",\"tiProducto\":\"%s\",\"deProductoDeFarmacia\":\"%s\",\"feAtencion\":\"%s\",\"caContratante\":\"%s\",\"noPaContratante\":\"%s\",\"noMaContratante\":\"%s\",\"noContratante\":\"%s\",\"tiDoContratante\":\"%s\",\"idReContratante\":\"%s\",\"coReContratante\":\"%s\",\"caTitular\":\"%s\",\"noPaTitular\":\"%s\",\"noTitular\":\"%s\",\"coAfTitular\":\"%s\",\"noMaTitular\":\"%s\",\"tiDoTitular\":\"%s\",\"idReTitular\":\"%s\",\"nuDoTitular\":\"%s\",\"feIncTitular\":\"%s\",\"nuCobertura\":\"%s\",\"obsCobertura\":\"%s\",\"msgObs\":\"%s\",\"msgConEspeciales\":\"%s\",\"nuCobPreExistencia\":\"%s\",\"beMaxInicial\":\"%s\",\"canServicio\":\"%s\",\"idDeProducto\":\"%s\",\"coTiCobertura\":\"%s\",\"coSubTiCobertura\":\"%s\",\"msgObsPre\":\"%s\",\"msgConEspecialesPre\":\"%s\",\"coTiMoneda\":\"%s\",\"coPagoFijo\":\"%s\",\"coCalServicio\":\"%s\",\"canCalServicio\":\"%s\",\"coPagoVariable\":\"%s\",\"flagCG\":\"%s\",\"deflagCG\":\"%s\",\"feFinCarencia\":\"%s\",\"feFinEspera\":\"%s\",\"caRegafi\":\"%s\",\"noPaRegafi\":\"%s\",\"noRegafi\":\"%s\",\"coAfRegafi\":\"%s\",\"noMaRegafi\":\"%s\",\"tiDoRegafi\":\"%s\",\"nuDoRegafi\":\"%s\",\"feNaRegafi\":\"%s\",\"geRegafi\":\"%s\",\"coPaisRegafi\":\"%s\",\"idReRegafi\":\"%s\",\"detalleProEsp\":%s,\"detalleTieEsp\":%s,\"detalleExeCar\":%s,\"detalleRes\":%s,\"nuRucRemitente\":\"%s\"}";
    	String jsonFormated = String.format(jsonTemplate, sitedsNonce, sitedsPass, sitedsUser, idRemitente, idReceptor, apPaternoPaciente, apMaternoPaciente, noPaciente, tiDoPaciente, nuDoPaciente, caPaciente, coAfPaciente, coEsPaciente, coAdmisionista, nuIdEmpleador, nuContratoPaciente, nuPoliza, nuCertificado, coTiPoliza, coProducto, deProducto, nuPlan, tiPlanSalud, coMoneda, coParentesco, soBeneficio, nuSoBeneficio, coEspecialidad, feNacimiento, genero, esMarital, feIniVigencia, feFinVigencia,esCobertura, nuDecAccidente, idInfAccidente, deTiAccidente, feAfiliacion, feOcuAccidente, nuAtencion, idDerFarmacia, tiProducto, deProductoDeFarmacia, feAtencion, caContrantante, noPaContratante, noMaContratante, noContratante, tiDoContratante, idReContratante, coReContratante, caTitular, noPaTitular, noTitular, coAfTitular, noMaTitular, tiDoTitular, idReTitular, nuDoTitular, feInsTitular, nuCobertura, obsCobertura, msgObs, msgConEspeciales, nuCobPreExistencia, beMaxInicial, canServicio, idProducto, coTiCobertura, coSubTiCobertura, msgObsPre, msgConEspecialesPre, coTiMoneda, coPagoFijo, coCalServicio, canCalServicio, coPagoVariable, flagCG, detFlagCG, feFinCarencia, feFinEspera, caRegafi, noPaRegafi, noRegafi, coAfRegafi, noMaRegafi, tiDoRegafi, nuDoRegafi, feNaRegafi, geRegafi, coPaisRegafi, idReRegafi, detalleProEsp, detalleTieEsp, detalleExeCar, detalleRestric, nroRucIPRESS);
    	System.out.println(jsonFormated);
    	try {
    		
    		URL url = new URL("http://200.39.148.101:8190/sofia-ws-common/rs/srs/qoSolicitudAutorizacion");
    		HttpURLConnection connection = (HttpURLConnection) url.openConnection();
    		connection.setRequestMethod("POST");
    		connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
    		connection.addRequestProperty("Authorization", "1tFTQwISn4c=");
    		connection.setDoOutput(true);
    		try (OutputStream os = connection.getOutputStream()) {
    			byte[] input = jsonFormated.getBytes("utf-8");
    			os.write(input, 0, input.length);
    		}
    		try (BufferedReader br = new BufferedReader(
    				new InputStreamReader(connection.getInputStream(), "utf-8"))) {
    			StringBuilder responseBuilder = new StringBuilder();
    			String responseLine;
    			while ((responseLine = br.readLine()) != null) {
    				responseBuilder.append(responseLine.trim());
    			}
    			response = responseBuilder.toString();
    		}
    	} catch (Exception e) {
    		e.printStackTrace();
    		throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "Error al consultar servicio SoliAutorizacion.");
    	}
    	System.out.println(response);
    	JsonReader jsonReader = Json.createReader(new StringReader(response));
    	JsonObject jsonObject = jsonReader.readObject();
    	tipoAutorizacion = "01";
    	nroAutorizacion = jsonObject.getString("nuAutorizacion");
    	//nroAutorizacion = "2480755530";
    	fSiteds = 1;
    }
    
    int tipoEntidad = 1; //PÉRSONA
    String codPreventa = "";
    
    boolean itemAfectoIgv = true;
    int itemPorcionUnidad = 1;
    double itemCntFPres = 1.00;
    double itemCntUnidad = 0.00;
    String itemIdentificadorEspecialidad = "";
    String itemDescripcionEspecialidad = "";
  	Map<String, Object> mapOutEsp = SqlUtil.selectUnico(schGestion, "tbl_sia_cespecialidad", cnx, "especialidad_codigo", Integer.valueOf(codEsp));
  	if(mapOutEsp != null && mapOutEsp.get("especialidad_id") != null) {
  		itemIdentificadorEspecialidad = mapOutEsp.get("especialidad_id").toString();
  		itemDescripcionEspecialidad = mapOutEsp.get("especialidad_dsc").toString();
  	}
    int tpReferencia = 1; //CONSULTA
    
	Object [] parametrosPrecio = new Object [] {codPnegocio, Integer.valueOf(codEsp), Integer.valueOf(1)}; //FIXME
	Map<String, Object> tarifario = SqlUtilData.execSelectUnico(sTarifarioEspecialidad, cnx, parametrosPrecio);
	if(tarifario == null) {
		parametrosPrecio = new Object [] {codPnegocio, Integer.valueOf(0), Integer.valueOf(1)};
	  	tarifario = SqlUtilData.execSelectUnico(sTarifarioEspecialidad, cnx, parametrosPrecio);
	}
    double itemPrecioUnidad = 0.00;
    int itemCodNroLote = 0;
	int itemCodPrecioDet = Integer.valueOf(tarifario.get("planegociodet_codigo").toString());
	double itemPrecioFPres = precioConsulta; //PRECIO CLIENTE
	double itemSubNeto = precioConsulta;//PRECIO CLIENTE
	double itemSubTotal = (Double.valueOf(tarifario.get("planegociodet_precio").toString()) * Double.valueOf(consultarParam(cnx, "IGV"))) + Double.valueOf(tarifario.get("planegociodet_precio").toString());//PRECIO ESPECIALIDAD
	double sumaTotal = precioConsulta;//PRECIO CLIENTE
	boolean valPEfectivo = false;
	Integer tpMoneda = Integer.parseInt(consultarParam(cnx, "CODIGO_TPMONEDA_SOLES"));
	
	int preventaCodOrg = 1;
	
	Map<String, Object> preDocVent = new HashMap<String, Object>();
	preDocVent.put("predocventa_codcliente", codPaciente);
	preDocVent.put("predocventa_igv", Double.valueOf(consultarParam(cnx, "IGV")));
	preDocVent.put("predocventa_tpentidad", Integer.valueOf(appClient));
	preDocVent.put("predocventa_tneto", Double.valueOf(sumaTotal));
	preDocVent.put("predocventa_tventa", Double.valueOf(itemSubTotal));
	preDocVent.put("predocventa_estado", Integer.valueOf(1));
	preDocVent.put("predocventa_tpmoneda", tpMoneda);
	preDocVent.put("predocventa_tppreventa", Integer.valueOf(1));
	preDocVent.put("predocventa_codorg", Integer.valueOf(1));
	preDocVent.put("predocventa_fregistro", hoyts);
	preDocVent.put("predocventa_usrregistro", clienteRegistro);
	preDocVent.put("predocventa_ipregistro", this.requestData.getRemoteAddress());
	preDocVent.put("predocventa_fauditoria", hoyts);
	preDocVent.put("predocventa_usrauditoria", clienteRegistro);
	preDocVent.put("predocventa_ipauditoria", this.requestData.getRemoteAddress());
	
	codPreventa = String.valueOf(SqlUtilData.insert(schGestion, "tbl_vnt_predocventa", preDocVent, cnx));
	
	Map<String, Object> preVntDet = new HashMap<String, Object>();
	preVntDet.put("predocventadet_codigo", codPreventa);
	preVntDet.put("predocventadet_item", Integer.valueOf(1));
	double cantidad = (itemCntFPres  * itemPorcionUnidad) + itemCntUnidad;
	System.out.println("Cantidad Item: " + cantidad);
	preVntDet.put("predocventadet_cantidad", Double.valueOf(cantidad));
	preVntDet.put("predocventadet_tpreferencia", Integer.valueOf(tpReferencia));
	preVntDet.put("predocventadet_codpprecio", Integer.valueOf(itemCodPrecioDet));
	preVntDet.put("predocventadet_codreferencia", Integer.valueOf(codEsp));
	preVntDet.put("predocventadet_codproducto", Integer.valueOf(codEsp));

    double biUniNeto = 0.00;
    double biUniVenta = 0.00;
    double subTotal = 0.00;
    double biSubTneto = 0.00;
    double biSubTotal = 0.00;
    
	if(itemAfectoIgv) {
		biSubTneto = UtilAppNumber.round(UtilAppNumber.round(itemSubNeto, 2) / (1 + Double.valueOf(consultarParam(cnx, "IGV"))), Integer.valueOf(consultarParam(cnx, "DIG_REDONDEO_REGISTRO")));
		biSubTotal = UtilAppNumber.round(UtilAppNumber.round(itemSubTotal, 2) / (1 + Double.valueOf(consultarParam(cnx, "IGV"))), Integer.valueOf(consultarParam(cnx, "DIG_REDONDEO_REGISTRO")));
	}
	else {
		biSubTneto = UtilAppNumber.round(UtilAppNumber.round(itemSubNeto, 2), Integer.valueOf(consultarParam(cnx, "DIG_REDONDEO_REGISTRO")));
		biSubTotal = UtilAppNumber.round(UtilAppNumber.round(itemSubTotal, 2), Integer.valueOf(consultarParam(cnx, "DIG_REDONDEO_REGISTRO")));
	}
	subTotal = subTotal + itemSubTotal;
	biUniNeto = UtilAppNumber.round(biSubTneto / cantidad, Integer.valueOf(consultarParam(cnx, "DIG_REDONDEO_REGISTRO")));
	biUniVenta = UtilAppNumber.round(biSubTotal / cantidad, Integer.valueOf(consultarParam(cnx, "DIG_REDONDEO_REGISTRO")));
	System.out.println("BiUniNeto: " + biUniNeto);
	System.out.println("biUniVenta: " + biUniVenta);
	
	preVntDet.put("predocventadet_pneto", Double.valueOf(biSubTneto));
	preVntDet.put("predocventadet_punineto", Double.valueOf(biUniNeto));
	preVntDet.put("predocventadet_puniventa", Double.valueOf(biUniVenta));
	preVntDet.put("predocventadet_afectoigv", Integer.valueOf(1));
	preVntDet.put("predocventadet_interfaceid", itemIdentificadorEspecialidad);
	preVntDet.put("predocventadet_descripcion", itemDescripcionEspecialidad);
	preVntDet.put("predocventadet_porcionunidad", Integer.valueOf(itemPorcionUnidad));
	preVntDet.put("predocventadet_codnrolote", Integer.valueOf(itemCodNroLote));
	preVntDet.put("predocventadet_codorg", Integer.valueOf(1));
	preVntDet.put("predocventadet_fregistro", hoyts);
	preVntDet.put("predocventadet_usrregistro", clienteRegistro);
	preVntDet.put("predocventadet_ipregistro", this.requestData.getRemoteAddress());
	preVntDet.put("predocventadet_fauditoria", hoyts);
	preVntDet.put("predocventadet_usrauditoria", clienteRegistro);
	preVntDet.put("predocventadet_ipauditoria", this.requestData.getRemoteAddress());
	
	String codPreVntDet = String.valueOf(SqlUtilData.insert(schGestion, "tbl_vnt_predocventadet", preVntDet, cnx));
	
    ZonedDateTime zonedDateTime = ZonedDateTime.parse(fechaProg);
    int anioCita = zonedDateTime.getYear();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    String fechaCita = zonedDateTime.format(formatter);

	Object[] parametrosCentro = new Object []{  Integer.valueOf(anioCita), String.valueOf(fechaCita), Integer.valueOf(1),  Integer.valueOf(codPaciente) , Integer.valueOf(anioCita), String.valueOf(fechaCita),Integer.valueOf(1),  Integer.valueOf(codPaciente), Integer.valueOf(codEsp)} ;
	Map<String, Object> tpAteCentro = SqlUtilData.execSelectUnico(obtenerTipoEstablecimiento, cnx, parametrosCentro);
	
    Map<String, Object> citaMedica = new HashMap<>();
    citaMedica.put("cmedica_codpaciente", Integer.valueOf(codPaciente));
    citaMedica.put("cmedica_codprof", Integer.valueOf(paCod));
    citaMedica.put("cmedica_codesp", Integer.valueOf(codEsp));
    citaMedica.put("cmedica_codpreventa", codPreventa);
    citaMedica.put("cmedica_fcita", timestamp);
    citaMedica.put("cmedica_codamedico", null);
    citaMedica.put("cmedica_coddocventa", null);
    citaMedica.put("cmedica_duracion", Integer.valueOf(duracion));
    citaMedica.put("cmedica_estado", Integer.valueOf(2));
    citaMedica.put("cmedica_origen", Integer.valueOf(appClient));
    citaMedica.put("cmedica_observacion", String.valueOf(""));
    citaMedica.put("cmedica_codhorario", Integer.valueOf(codHorario));
    citaMedica.put("cmedica_codoa", Integer.valueOf(0));
    citaMedica.put("cmedica_item", Integer.valueOf(0));
    citaMedica.put("cmedica_nroturno", Integer.valueOf(nroTurno));
    citaMedica.put("cmedica_tpestablec", Integer.valueOf(tpAteCentro.get("tpesta").toString()));
    citaMedica.put("cmedica_tpservicio", Integer.valueOf(tpAteCentro.get("tpserv").toString()));
    citaMedica.put("cmedica_codorg", Integer.valueOf(1));//FIXME
    citaMedica.put("cmedica_fregistro", hoyts);
    citaMedica.put("cmedica_ipregistro", this.requestData.getRemoteAddress());
    citaMedica.put("cmedica_usrregistro", clienteRegistro);
    citaMedica.put("cmedica_fauditoria", hoyts);
    citaMedica.put("cmedica_ipauditoria", this.requestData.getRemoteAddress());
    citaMedica.put("cmedica_usrauditoria", clienteRegistro);
    int codCita = ((Integer)SqlUtilData.insert(schGestion, "tbl_sia_cmedica", citaMedica, cnx)).intValue();
    
//1, codCmedica, tAuditoria.getCodOrg()
    Map<String, Object> mapRecibo = new HashMap<String, Object>(); //consultarProfReciboporTpRefCodigo(1, codCita, 1, cnx);
    mapRecibo.put("profrecibo_codesp", Integer.valueOf(codEsp));
    mapRecibo.put("profrecibo_codprof", Integer.valueOf(paCod));
    mapRecibo.put("profrecibo_codpaciente", Integer.valueOf(codPaciente));
    mapRecibo.put("profrecibo_tpreferencia", Integer.valueOf(1));
    mapRecibo.put("profrecibo_codreferencia", Integer.valueOf(codCita));
    mapRecibo.put("profrecibo_codcierre", null);
    mapRecibo.put("profrecibo_estado", Integer.valueOf(1));
    mapRecibo.put("profrecibo_fanulado", null);
    mapRecibo.put("profrecibo_fhabilitado", null);
    mapRecibo.put("profrecibo_nrorecibo", generateReciboProfesional(paCod, 1, cnx, hoyts));
    double preBase = itemSubTotal / (1 + Double.valueOf(consultarParam(cnx, "IGV")));
    mapRecibo.put("profrecibo_vventa", Double.valueOf(preBase));
    mapRecibo.put("profrecibo_vdscto", Double.valueOf(0.00));
    mapRecibo.put("profrecibo_vneto", Double.valueOf(preBase));
    mapRecibo.put("profrecibo_tpcalculo", Integer.valueOf(1));
    Map<String, Object> profesional = SqlUtilData.selectUnico(schGestion, "tbl_sia_profesional", cnx, "profesional_codigo" ,Integer.valueOf(paCod));
    double porCmed = (profesional != null) ? 100 - Double.valueOf(profesional.get("profesional_vcomision").toString()) : 0.00;
    double porProf = (profesional != null) ? Double.valueOf(profesional.get("profesional_vcomision").toString()) : 0.00;
    mapRecibo.put("profrecibo_vcmedico", Double.valueOf(Double.valueOf(mapRecibo.get("profrecibo_vneto").toString()) * (porCmed / 100.00)));
    mapRecibo.put("profrecibo_vprofesional", Double.valueOf(Double.valueOf(mapRecibo.get("profrecibo_vneto").toString()) * (porProf / 100.00)));
    mapRecibo.put("profrecibo_codorg", Integer.valueOf(1));
    mapRecibo.put("profrecibo_fregistro", hoyts);
    mapRecibo.put("profrecibo_usrregistro", clienteRegistro);
    mapRecibo.put("profrecibo_ipregistro", this.requestData.getRemoteAddress());
    mapRecibo.put("profrecibo_fauditoria", hoyts);
    mapRecibo.put("profrecibo_usrauditoria", clienteRegistro);
    mapRecibo.put("profrecibo_ipauditoria", this.requestData.getRemoteAddress());
    
    int recibo = ((Integer)SqlUtilData.insert(schGestion, "tbl_sia_profrecibo", mapRecibo, cnx)).intValue();
    
    
    String codDocVenta = null;
    Map<String, Object> dtoDocVentaDet = new HashMap<String, Object>();
    if((deducible != null &&  deducible == 0.00) || pagado) {
    	
    	Map<String, Object> mapCliente= new HashMap<String, Object>();
    	String rsCliente = "";
    	String direccionCliente = "";
    	String ubigeoCliente = "";
    	String nroDocCliente = "";
    	Integer tpEntidad = 0;
        String emailCliente = "";
        String numRefVenta = "CQ";
        
    	if (tipoDocCliente.equals("6")) {
    		mapCliente = SqlUtilData.selectUnico(schGestion, "tbl_man_empresa", cnx, "empresa_codigo", Integer.valueOf(codCliente));
    		rsCliente = Objects.toString(mapCliente.get("empresa_razonsocial"), "");
    		direccionCliente = Objects.toString(mapCliente.get("empresa_direccion"), "");
    		ubigeoCliente = Objects.toString(mapCliente.get("empresa_ubigeografica"), "");
    		emailCliente = Objects.toString(mapCliente.get("empresa_email"), "");
    		nroDocCliente = Objects.toString(mapCliente.get("empresa_nroruc"), "");
    		tpEntidad = 2;
    	} else {
    		mapCliente = SqlUtilData.selectUnico(schGestion, "tbl_man_persona", cnx, "persona_codigo", Integer.valueOf(codCliente));
    		rsCliente = Objects.toString(mapCliente.get("persona_apaterno"), "") + " " +
    				Objects.toString(mapCliente.get("persona_amaterno"), "") + ", " +
    				Objects.toString(mapCliente.get("persona_nombre1"), "") + " " +
    				Objects.toString(mapCliente.get("persona_nombre2"), "");
    		direccionCliente = Objects.toString(mapCliente.get("persona_direccion"), "");
    		ubigeoCliente = Objects.toString(mapCliente.get("persona_ubigeografica"), "");
    		emailCliente = Objects.toString(mapCliente.get("persona_email"), "");
    		nroDocCliente = Objects.toString(mapCliente.get("persona_nrodocumento"), "");
    		tpEntidad = 1;
    	}
    	

        
        if(tokenVenta != null) {
        	String response = "";
            try {
        	    URL url = new URL("https://api.culqi.com/v2/charges/" + tokenVenta);
        	    HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        	    connection.setRequestMethod("GET");
        	    connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        	    connection.addRequestProperty("Authorization", "Bearer " + ConstantsCitas.API_KEY_CULQI);

        	    int responseCode = connection.getResponseCode();
        	    InputStream inputStream;
        	    if (responseCode == HttpURLConnection.HTTP_OK) {
        	        inputStream = connection.getInputStream();
        	    } else {
        	        inputStream = connection.getErrorStream();
        	    }

        	    try (BufferedReader br = new BufferedReader(new InputStreamReader(inputStream, "utf-8"))) {
        	        StringBuilder responseBuilder = new StringBuilder();
        	        String responseLine;
        	        while ((responseLine = br.readLine()) != null) {
        	            responseBuilder.append(responseLine.trim());
        	        }
        	        response = responseBuilder.toString();
        	    }

        	    System.out.println("RESPUESTA DE TOKEN DE VENTA REGISTRO DE CITA: " + response);
        	    if (responseCode == HttpURLConnection.HTTP_OK && (response.contains("\"type\":\"venta_exitosa\"") || response.contains("\"type\":\"venta_autorizada\""))) {
        	    	JsonReader jsonReader = Json.createReader(new StringReader(response));
        	    	JsonObject jsonObject = jsonReader.readObject();
        	    	emailCliente = jsonObject.getString("email");
        	    	numRefVenta += jsonObject.getString("reference_code");
        	    } else {
                    throw UtilResponse.rsException(Response.Status.CONFLICT, "No hay un venta realizada para el codigo ingresado.");
        	    }
        	    

        	} catch (Exception e) {
        	    e.printStackTrace();
                throw UtilResponse.rsException(Response.Status.CONFLICT, "Ha ocurrido un error al revisar el pago, contacte con un administrador.");
        	}
        }
    	
    	Integer codTurno = validarInicioTurno(usuarioCaja, 1, this.requestData.getRemoteAddress(), cnx);
    	
    	if(codTurno.equals(0)) {
    		Map<String, Object> turno = new HashMap<String, Object>();
    		turno.put("turno_codcaja", codCaja);
    		turno.put("turno_codpersona", Integer.valueOf(datosCajero.get("persona_codigo").toString()));
    		turno.put("turno_finicio", hoyts);
    		turno.put("turno_ffin", null);
    		turno.put("turno_estado", Integer.valueOf(1));
    		turno.put("turno_habilitado", Integer.valueOf(1));
    		turno.put("turno_vinicio", Double.valueOf(0.00));
    		turno.put("turno_vtermino", Double.valueOf(0.00));
    		turno.put("turno_codorg", Integer.valueOf(1));
    		turno.put("turno_fregistro", hoyts);
    		turno.put("turno_usrregistro", clienteRegistro);
    		turno.put("turno_ipregistro", this.requestData.getRemoteAddress());
    		turno.put("turno_fauditoria", hoyts);
    		turno.put("turno_usrauditoria", clienteRegistro);
    		turno.put("turno_ipauditoria", this.requestData.getRemoteAddress());
    		
    		codTurno = ((Integer)SqlUtilData.insert(schGestion, "tbl_cja_turno", turno, cnx)).intValue();
    	}
    	
    	//Integer codTurno = 1;
    	Map<String, Object> mapCaja = SqlUtilData.selectUnico(schGestion, "tbl_cja_cajaip", cnx, "cajaip_codigo", codCaja , "cajaip_codorg", Integer.valueOf(1));
    	
    	
    	Map<String, Object> mapDatosCajaDoc = new HashMap<String, Object>();
    	if(tipoDocumentoEmision.equals("BOLETA")) {
    		mapDatosCajaDoc.put("cajaipdet_tpdocumento", Integer.valueOf(consultarParam(cnx, "CODIGO_TPSUNAT_BOLETA")));
    		mapDatosCajaDoc.put("cajaipdet_tpemision", Integer.valueOf(2));

    	}
    	else if(tipoDocumentoEmision.equals("FACTURA")) {
    		mapDatosCajaDoc.put("cajaipdet_tpdocumento", Integer.valueOf(consultarParam(cnx, "CODIGO_TPSUNAT_FACTURA")));
    		mapDatosCajaDoc.put("cajaipdet_tpemision", Integer.valueOf(2));

    	}
    	else if(tipoDocumentoEmision.equals("COBERTURADO")) {
    		
    		mapDatosCajaDoc.put("cajaipdet_tpdocumento", Integer.valueOf(consultarParam(cnx, "CODIGO_TPSUNAT_C100P")));
    		mapDatosCajaDoc.put("cajaipdet_tpemision", Integer.valueOf(1));
    	}
    	mapDatosCajaDoc.put("cajaipdet_codcaja", codCaja);
    	mapDatosCajaDoc.put("cajaipdet_codorg", Integer.valueOf(1));
    	
    	Map<String, Object> mapCajaDoc = SqlUtilData.selectUnico(schGestion, "tbl_cja_cajaipdet", cnx, mapDatosCajaDoc);
    	
    	/*if(mapCaja.get("cajaip_dscreporte") != null || mapCaja.get("cajaip_dscreporte").toString().trim().length() == 0) {
    		
    	}*/
    	
    	Map<String, Object> mapCatDet = SqlUtilData.selectUnico(schGestion, "tbl_sys_catalogodet", cnx, "catalogodet_codcatalogo", consultarParam(cnx, "CODIGO_CAT_DOCSUNAT"), "catalogodet_valor", String.valueOf(mapCajaDoc.get("cajaipdet_tpdocumento")));
    	String dscRptTmp = (mapCatDet != null && mapCatDet.get("catalogodet_atributo1") != null && mapCatDet.get("catalogodet_atributo1").toString().trim().length() > 0) ? mapCatDet.get("catalogodet_atributo1").toString() : mapCaja.get("cajaip_dscreporte").toString();
    	dtoDocVentaDet.put("dscReporte", dscRptTmp);
    	
    	Map<String, Object> mapDocVenta = generarComprobanteVente(Integer.valueOf(mapCajaDoc.get("cajaipdet_codigo").toString()), cnx, hoyts);
    
    	mapDocVenta.put("docventa_codpersona", Integer.valueOf(codPaciente));
    	mapDocVenta.put("docventa_nompersona", personaNombreCompleto);
    	mapDocVenta.put("docventa_codcliente", Integer.valueOf(codCliente));
    	mapDocVenta.put("docventa_tpdoccliente", Integer.valueOf(tipoDocCliente));
    	mapDocVenta.put("docventa_nrodoccliente", nroDocCliente);
    	mapDocVenta.put("docventa_rscliente", rsCliente);
    	mapDocVenta.put("docventa_dircliente", direccionCliente);
    	mapDocVenta.put("docventa_ubigcliente", ubigeoCliente);
    	mapDocVenta.put("docventa_emailcliente", emailCliente);
    	mapDocVenta.put("docventa_codturno", codTurno);
    	mapDocVenta.put("docventa_codpreventa", codPreventa);    	
    	mapDocVenta.put("docventa_codresponsable", Integer.valueOf(datosCajero.get("persona_codigo").toString())); //usuario.get("usrapp_codigo").toString()
    	mapDocVenta.put("docventa_nomresponsable", "CAJA VIRTUAL");  	
    	mapDocVenta.put("docventa_estado", Integer.valueOf(3));
    	mapDocVenta.put("docventa_femision", hoyts);
    	mapDocVenta.put("docventa_fvencto", hoyts);
    	mapDocVenta.put("docventa_igv", Double.valueOf(preDocVent.get("predocventa_igv").toString()));
    	mapDocVenta.put("docventa_tventa",Double.valueOf(preDocVent.get("predocventa_tventa").toString()));
    	mapDocVenta.put("docventa_tpentidad", tpEntidad);
    	mapDocVenta.put("docventa_tpemision", Integer.valueOf(mapCajaDoc.get("cajaipdet_tpemision").toString()));
    	mapDocVenta.put("docventa_tpmoneda", Integer.valueOf(consultarParam(cnx, "CODIGO_TPMONEDA_SOLES")));
    	mapDocVenta.put("docventa_vafecto", Double.valueOf(0.00));
    	mapDocVenta.put("docventa_vigv", Double.valueOf(0.00));
    	mapDocVenta.put("docventa_vinafecto", Double.valueOf(0.00));
    	mapDocVenta.put("docventa_reporte", dscRptTmp);
    	mapDocVenta.put("docventa_codorg", Integer.valueOf(1));
    	mapDocVenta.put("docventa_celcliente", String.valueOf(personaUsuario.get("persona_nrocelular")));
    	
    	mapDocVenta.put("docventa_fregistro", hoyts);
    	mapDocVenta.put("docventa_usrregistro", clienteRegistro);
    	mapDocVenta.put("docventa_ipregistro", this.requestData.getRemoteAddress());
    	mapDocVenta.put("docventa_fauditoria", hoyts);
    	mapDocVenta.put("docventa_usrauditoria", clienteRegistro);
    	mapDocVenta.put("docventa_ipauditoria", this.requestData.getRemoteAddress());
    	
    	codDocVenta = SqlUtilData.insert(schGestion, "tbl_vnt_docventa", mapDocVenta, cnx).toString();
    	
    	dtoDocVentaDet.put("docVenta", codDocVenta);
    	
    	Map<String, Object> mapUpPreDocVent = new HashMap<String, Object>();
    	mapUpPreDocVent.put("predocventa_estado", Integer.valueOf(2));
    	mapUpPreDocVent.put("predocventa_codigo", codPreventa);
    	mapUpPreDocVent.put("predocventa_fauditoria", hoyts);
    	mapUpPreDocVent.put("predocventa_usrauditoria", clienteRegistro);
    	mapUpPreDocVent.put("predocventa_ipauditoria", this.requestData.getRemoteAddress());
    	
    	SqlUtilData.update(schGestion, "tbl_vnt_predocventa", mapUpPreDocVent, "predocventa_codigo", cnx);
    	
    	mapUpPreDocVent.clear();
    	mapUpPreDocVent.put("predocventadet_codigo", codPreventa);
    	mapUpPreDocVent.put("predocventadet_codorg", Integer.valueOf(1));
    	
    	List<Map<String,Object>> lstPreventaDet = SqlUtilData.select(schGestion, "tbl_vnt_predocventadet", cnx, mapUpPreDocVent);
    	
        Double porcDetrac = null;
        Double valDetrac = null;
        String tpBserv = null;
        double valAfecto = 0.00;
        double valInafecto = 0.00;
        double totalVenta = 0.00;
        
    	if (lstPreventaDet != null && !lstPreventaDet.isEmpty()) {
    		int item = 0;
    		for (Map<String, Object> map : lstPreventaDet) {
				item++;
				System.out.println("MAP PREVENTA: " + map);
				Map<String, Object> mapDocVntDet = new HashMap<String, Object>();
				mapDocVntDet.put("docventadet_codigo", codDocVenta);
				mapDocVntDet.put("docventadet_item", Integer.valueOf(item));
				mapDocVntDet.put("docventadet_interfaceid", Objects.toString(map.get("predocventadet_interfaceid"), ""));
				mapDocVntDet.put("docventadet_descripcion", Objects.toString(map.get("predocventadet_descripcion"), ""));
				mapDocVntDet.put("docventadet_afectoigv", Integer.valueOf(1));
				mapDocVntDet.put("docventadet_cantidad", Double.valueOf(map.get("predocventadet_cantidad").toString()));
				mapDocVntDet.put("docventadet_tpreferencia", Integer.valueOf(map.get("predocventadet_tpreferencia").toString()));
				mapDocVntDet.put("docventadet_codreferencia", Integer.valueOf(map.get("predocventadet_codreferencia").toString()));
				mapDocVntDet.put("docventadet_codproducto", Integer.valueOf(map.get("predocventadet_codproducto").toString()));
				mapDocVntDet.put("docventadet_codpprecio", Integer.valueOf(map.get("predocventadet_codpprecio").toString()));
				mapDocVntDet.put("docventadet_pneto", Double.valueOf(map.get("predocventadet_pneto").toString()));
				mapDocVntDet.put("docventadet_punineto", Double.valueOf(map.get("predocventadet_punineto").toString()));
				double precioUniVenta = Double.valueOf(map.get("predocventadet_punineto").toString());
				System.out.println(precioUniVenta);
				if(precioUniVenta <= 0.00 && Integer.valueOf(mapDocVenta.get("docventa_tpemision").toString()).equals(2)) {
					throw UtilResponse.rsException(Response.Status.CONFLICT, "El valor de venta es incorrecto.");
				}
				mapDocVntDet.put("docventadet_puniventa", Double.valueOf(map.get("predocventadet_puniventa").toString()));
				int afectoIgv = Integer.valueOf(map.get("predocventadet_afectoigv").toString());
				if(afectoIgv == 1) {
					valAfecto = valAfecto + UtilAppNumber.round(Double.valueOf(map.get("predocventadet_pneto").toString()), Integer.valueOf(consultarParam(cnx, "DIG_REDONDEO_PANTALLA")));
					double pNetoImp = UtilAppNumber.round(Double.valueOf(map.get("predocventadet_pneto").toString()) * (1 + Double.valueOf(mapDocVenta.get("docventa_igv").toString())), Integer.valueOf(consultarParam(cnx, "DIG_REDONDEO_PANTALLA")));
					mapDocVntDet.put("docventadet_pnetoimp", Double.valueOf(pNetoImp));
					double pUniNetoImp = UtilAppNumber.round(Double.valueOf(map.get("predocventadet_punineto").toString()) * (1 + Double.valueOf(mapDocVenta.get("docventa_igv").toString())), Integer.valueOf(consultarParam(cnx, "DIG_REDONDEO_PANTALLA")));		
					mapDocVntDet.put("docventadet_puninetoimp", Double.valueOf(pUniNetoImp));
				}
				else {
					valInafecto = valInafecto + UtilAppNumber.round(Double.valueOf(map.get("predocventadet_pneto").toString()), Integer.valueOf(consultarParam(cnx, "DIG_REDONDEO_PANTALLA")));
					double pNetoImp = UtilAppNumber.round(Double.valueOf(map.get("predocventadet_pneto").toString()), Integer.valueOf(consultarParam(cnx, "DIG_REDONDEO_PANTALLA")));
					mapDocVntDet.put("docventadet_pnetoimp", Double.valueOf(pNetoImp));
					double pUniNetoImp = UtilAppNumber.round(Double.valueOf(map.get("predocventadet_punineto").toString()), Integer.valueOf(consultarParam(cnx, "DIG_REDONDEO_PANTALLA")));		
					mapDocVntDet.put("docventadet_puninetoimp", Double.valueOf(pUniNetoImp));
				}
				//docVntDet.getTpReferencia(), docVntDet.getCodReferencia()
				totalVenta = totalVenta + Double.valueOf(mapDocVntDet.get("docventadet_puninetoimp").toString());
				deducible = totalVenta;
				mapDocVntDet.put("docventadet_porcionunidad", Double.valueOf(map.get("predocventadet_porcionunidad").toString()));
				mapDocVntDet.put("docventadet_descuento", Double.valueOf(0.00));
				mapDocVntDet.put("docventadet_codccosto", Integer.valueOf(mapOutEsp.get("especialidad_codccosto") != null ? mapOutEsp.get("especialidad_codccosto").toString() : "0" ));
				mapDocVntDet.put("docventadet_descuento", Double.valueOf(0.00));
				mapDocVntDet.put("docventadet_codorg", Integer.valueOf(1));
				mapDocVntDet.put("docventadet_fregistro", hoyts);
				mapDocVntDet.put("docventadet_usrregistro ", clienteRegistro);
				mapDocVntDet.put("docventadet_ipregistro", this.requestData.getRemoteAddress());
				mapDocVntDet.put("docventadet_fauditoria", hoyts);
				mapDocVntDet.put("docventadet_usrauditoria", clienteRegistro);
				mapDocVntDet.put("docventadet_ipauditoria", this.requestData.getRemoteAddress());
				
				SqlUtilData.insert(schGestion, "tbl_vnt_docventadet", mapDocVntDet, cnx);
			}
    		
    	}
    	
    	Map<String, Object> updateDocVenta = new HashMap<String, Object>();
    	updateDocVenta.put("docventa_codigo", codDocVenta);
    	updateDocVenta.put("docventa_detraccion", porcDetrac);
    	updateDocVenta.put("docventa_vdetraccion", valDetrac);
    	updateDocVenta.put("docventa_catalogo54", tpBserv);
    	updateDocVenta.put("docventa_vafecto", Double.valueOf(valAfecto));
    	updateDocVenta.put("docventa_vinafecto", Double.valueOf(valInafecto));
    	double docTotalVenta = mapDocVenta.get("docventa_tventa") != null ? Double.valueOf(mapDocVenta.get("docventa_tventa").toString()) : 0;
    	System.out.println("Venta Total: " + totalVenta); //118
    	System.out.println("Venta Doc Total: " + docTotalVenta); //118
    	/*if(totalVenta != docTotalVenta) {
    		updateDocVenta.put("docventa_tventa",Double.valueOf(totalVenta));
    		double valIgv = UtilAppNumber.round(totalVenta - valAfecto, Integer.valueOf(consultarParam(cnx, "DIG_REDONDEO_PANTALLA")));
    		updateDocVenta.put("docventa_vigv",Double.valueOf(valIgv));
    	}*/
    	
		updateDocVenta.put("docventa_tventa",Double.valueOf(totalVenta));
		double valIgv = UtilAppNumber.round(totalVenta - valAfecto, Integer.valueOf(consultarParam(cnx, "DIG_REDONDEO_PANTALLA")));
		updateDocVenta.put("docventa_vigv",Double.valueOf(valIgv));
		
    	if(valDetrac != null && docTotalVenta > valDetrac) {
    		updateDocVenta.put("docventa_catalogo51", consultarParam(cnx, "CODIGO_C51_OSDETRACCION"));
    	}else {
    		updateDocVenta.put("docventa_catalogo51", mapCajaDoc.get("cajaipdet_tpfacturacion").toString());
    	}
    	
    	SqlUtilData.update(schGestion, "tbl_vnt_docventa", updateDocVenta, "docventa_codigo", cnx);

    	String codRCaja = generateReciboCaja(Integer.valueOf(consultarParam(cnx, "CODIGO_TPSUNAT_RCAJA")), 4, hoyts, cnx);
    	
    	if(codRCaja == null) {
    		throw UtilResponse.rsException(Response.Status.CONFLICT, "El tipo de documento recibo de caja no tiene caja asignada.");
    	}
    	else {
    		Map<String, Object> mapDocRecibo = SqlUtilData.selectUnico(schGestion, "tbl_cja_docrecibo", cnx, "docrecibo_codigo", codRCaja);
    		if(mapDocRecibo != null) {
    			throw UtilResponse.rsException(Response.Status.CONFLICT, "Error recibo interno: " + codRCaja + ", comuníquese con el Adm. de Sistemas.");
    		}
    	}
    	
    	
    	Map<String, Object> mapRCaja = new HashMap<String, Object>();
    	mapRCaja.put("docrecibo_tpmovimiento",Integer.valueOf(1));
    	mapRCaja.put("docrecibo_codigo", codRCaja);
    	mapRCaja.put("docrecibo_codcaja", Integer.valueOf(4));
    	mapRCaja.put("docrecibo_codpersona", Integer.valueOf(codPaciente));
    	mapRCaja.put("docrecibo_femision",hoyts);
    	mapRCaja.put("docrecibo_codorg",Integer.valueOf(1));
    	mapRCaja.put("docrecibo_fregistro", hoyts);
    	mapRCaja.put("docrecibo_usrregistro", clienteRegistro);
    	mapRCaja.put("docrecibo_ipregistro",this.requestData.getRemoteAddress());
    	mapRCaja.put("docrecibo_fauditoria", hoyts);
    	mapRCaja.put("docrecibo_usrauditoria", clienteRegistro);
    	mapRCaja.put("docrecibo_ipauditoria",this.requestData.getRemoteAddress());
    	String codReciboCaja = SqlUtilData.insert(schGestion, "tbl_cja_docrecibo", mapRCaja, cnx).toString();
    	
    	Map<String, Object> mapFrmPago = new HashMap<String, Object>();
    	mapFrmPago.put("formapago_monto", Double.valueOf(mapDocVenta.get("docventa_tventa").toString()));
    	mapFrmPago.put("formapago_coddocrecibo", codReciboCaja);
    	mapFrmPago.put("formapago_coddocventa", codDocVenta);
    	mapFrmPago.put("formapago_codturno", codTurno);
    	mapFrmPago.put("formapago_estado", Integer.valueOf(1));
    	mapFrmPago.put("formapago_tipo", Integer.valueOf(0));
    	mapFrmPago.put("formapago_ftransaccion", hoyts);
    	mapFrmPago.put("formapago_tptarjeta", Integer.valueOf(-1));
    	mapFrmPago.put("formapago_noperacion", numRefVenta);
    	mapFrmPago.put("formapago_ncuenta", String.valueOf("215-9843628-0-00"));
    	if(tipoDocumentoEmision.equals("COBERTURADO")) {
        	mapFrmPago.put("formapago_tpcondicion", Integer.valueOf(8));
    	}
    	else {
        	mapFrmPago.put("formapago_tpcondicion", Integer.valueOf(2));
    	}
    	mapFrmPago.put("formapago_codorg", Integer.valueOf(1));
    	mapFrmPago.put("formapago_fregistro", hoyts);
    	mapFrmPago.put("formapago_usrregistro", clienteRegistro);
    	mapFrmPago.put("formapago_ipregistro",this.requestData.getRemoteAddress());
    	mapFrmPago.put("formapago_fauditoria", hoyts);
    	mapFrmPago.put("formapago_usrauditoria", clienteRegistro);
    	mapFrmPago.put("formapago_ipauditoria",this.requestData.getRemoteAddress());
    	
    	int codFormaPago = ((Integer) SqlUtilData.insert(schGestion, "tbl_cja_formapago", mapFrmPago, cnx)).intValue();
    	
    	dtoDocVentaDet.put("codTpDocumento", mapDocVenta.get("docventa_tpdocumento"));
    	dtoDocVentaDet.put("serie", mapDocVenta.get("docventa_serie"));
    	dtoDocVentaDet.put("numero", mapDocVenta.get("docventa_numero"));
    }
    
    
    Map<String, Object> mapOutUser = SqlUtil.selectUnico(schGestion, "tbl_app_usrapp", cnx, "usrapp_cuenta", this.requestData.getUsuario());
    //Integer codUsuario = Integer.valueOf(mapOutUser.get("usrapp_codigo") != null ? mapOutUser.get("usrapp_codigo").toString() : "0" );
    
    Map<String, Object> oa = new HashMap<>();
    oa.put("oamedica_codpaciente", Integer.valueOf(codPaciente));
    oa.put("oamedica_codamedico", null);
    oa.put("oamedica_codcmedica", Integer.valueOf(codCita));
    oa.put("oamedica_codempresa", codEmpresa);
    oa.put("oamedica_codaseguro", 1); //FIXME
    oa.put("oamedica_codpnegocio", codPnegocio);
    oa.put("oamedica_tpatencion", tipoAtencion);
    oa.put("oamedica_tppaciente", Integer.valueOf(aseguradoraCod));
    oa.put("oamedica_codcobertura", codCobertura);
    oa.put("oamedica_dsccobertura", dscCobertura);
    oa.put("oamedica_deducible", deducible);
    oa.put("oamedica_coaseguro", coaSeguro);
    oa.put("oamedica_nroasegurado", nroAsegurado);
    oa.put("oamedica_edad", edadPaciente);
    oa.put("oamedica_finivigencia", fechaIniVigencia);
    oa.put("oamedica_ffinvigencia", fechaFinVigencia);
    oa.put("oamedica_nrosorigen", nroSOrigen);
    oa.put("oamedica_nroaccidente", nroAccidente);
    oa.put("oamedica_codestado", Integer.valueOf(1));
    oa.put("oamedica_codecivil", codECivil);
    oa.put("oamedica_nrocontrato", nroContrato);
    oa.put("oamedica_nrocertificado", nroCertificado);
    oa.put("oamedica_restriccion", restriccion);
    oa.put("oamedica_ffincarencia", finCarencia);
    oa.put("oamedica_obscondesp", obsConDesp);
    oa.put("oamedica_nroplan", nroPlan);   
    oa.put("oamedica_codpsalud", codPlanSalud);
    oa.put("oamedica_codespecialidad", Integer.valueOf(codEsp));
    oa.put("oamedica_tpmoneda", tipoMoneda);
    oa.put("oamedica_codproducto", codProducto);
    oa.put("oamedica_dscproducto", dscProducto);
    oa.put("oamedica_codparentesco", codParentesco);
    oa.put("oamedica_codafiliacion", codAfiliacion);
    oa.put("oamedica_codtitular", codTitularPersona);
    oa.put("oamedica_nomtitular", nomTitular);
    oa.put("oamedica_codentidad", codEntidad);
    oa.put("oamedica_nomentidad", nomEntidad);
    oa.put("oamedica_usrautoadm", null);
    oa.put("oamedica_fautoadm", null);
    oa.put("oamedica_usrfactura", null);
    oa.put("oamedica_fautoadm", null);
    oa.put("oamedica_usrfactura", null);
    oa.put("oamedica_usrcierre", null);
    oa.put("oamedica_fcierre", null);
    oa.put("oamedica_observacion", observacion);
    oa.put("oamedica_obsasegurado", observacionAsegurado);
    oa.put("oamedica_obsadicional", observacionAsegAdicional);
    oa.put("oamedica_codusuario", Integer.valueOf(1)); //FIXME
    oa.put("oamedica_dircmedico", direcMedico);
    oa.put("oamedica_estado", Integer.valueOf(1));
    oa.put("oamedica_json", jsonAsegurado);
    oa.put("oamedica_fafiliacion", fechaAfiliacion);
    oa.put("oamedica_cconsulta", cConsulta);
    oa.put("oamedica_codventa", null); //FIXME
    oa.put("oamedica_itemventa", null); //FIXME
    oa.put("oamedica_srvestado", Integer.valueOf(1));
    oa.put("oamedica_fsiteds", fSiteds);
    oa.put("oamedica_tpautorizacion", tipoAutorizacion);
    oa.put("oamedica_nroautorizacion", nroAutorizacion);
    oa.put("oamedica_codorg", Integer.valueOf(1));//FIXME
    oa.put("oamedica_tpentidad", Integer.valueOf(2));//FIXME  
    oa.put("oamedica_item", Integer.valueOf(1));
    oa.put("oamedica_fregistro", hoyts);
    oa.put("oamedica_ipregistro", this.requestData.getRemoteAddress());
    oa.put("oamedica_usrregistro", clienteRegistro);
    oa.put("oamedica_fauditoria", hoyts);
    oa.put("oamedica_ipauditoria", this.requestData.getRemoteAddress());
    oa.put("oamedica_usrauditoria", clienteRegistro);
    int codOa = ((Integer)SqlUtilData.insert(schGestion, "tbl_sia_oamedica", oa, cnx)).intValue();

    int tpConsServ = 1;
    int codServicio = 0;
    
    Map<String, Object> oaMedica = SqlUtilData.selectUnico(schGestion, "tbl_sia_oamedica", cnx, "oamedica_codigo", Integer.valueOf(codOa));
    int codPNegocio = (oaMedica.get("oamedica_codpnegocio") != null) ? Integer.valueOf(oaMedica.get("oamedica_codpnegocio").toString()) : 0;
    
    Map<String, Object> oaDetalle = new HashMap<>();
    oaDetalle.put("oamedicadet_codigo", Integer.valueOf(codOa));
    oaDetalle.put("oamedicadet_item", BigDecimal.valueOf(1));
    oaDetalle.put("oamedicadet_descripcion", descripcionEspecialidad);
    oaDetalle.put("oamedicadet_vtotal", Double.valueOf(itemSubTotal));
    oaDetalle.put("oamedicadet_vpaciente", Double.valueOf(precioConsulta));
    oaDetalle.put("oamedicadet_vseguro", Double.valueOf(itemSubTotal) - Double.valueOf(precioConsulta));
    oaDetalle.put("oamedicadet_vneto", Double.valueOf(itemSubTotal));
    oaDetalle.put("oamedicadet_tipo", Integer.valueOf(0));
    oaDetalle.put("oamedicadet_ejecutado", Integer.valueOf(0));
    oaDetalle.put("oamedicadet_estado", Integer.valueOf(1));
    oaDetalle.put("oamedicadet_codorg", Integer.valueOf(1));//FIXME
    oaDetalle.put("oamedicadet_fregistro", hoyts);
    oaDetalle.put("oamedicadet_ipregistro", this.requestData.getRemoteAddress());
    oaDetalle.put("oamedicadet_usrregistro", clienteRegistro);
    oaDetalle.put("oamedicadet_fauditoria", hoyts);
    oaDetalle.put("oamedicadet_ipauditoria", this.requestData.getRemoteAddress());
    oaDetalle.put("oamedicadet_usrauditoria", clienteRegistro);
    SqlUtilData.insert(schGestion, "tbl_sia_oamedicadet", oaDetalle, cnx);
    Map<String, Object> updCitaMedica = new HashMap<>();
    
    Map<String, Object> mapOaVenta = new HashMap<String, Object>();
    mapOaVenta.put("oadocventa_codoa", Integer.valueOf(oaDetalle.get("oamedicadet_codigo").toString()));
    mapOaVenta.put("oadocventa_item", Integer.valueOf(oaDetalle.get("oamedicadet_item").toString()));
    mapOaVenta.put("oadocventa_codpreventa", codPreventa);
    mapOaVenta.put("oadocventa_codventa", null);
    mapOaVenta.put("oadocventa_codorg", Integer.valueOf(1));
    mapOaVenta.put("oadocventa_fregistro", hoyts);
    mapOaVenta.put("oadocventa_usrregistro", clienteRegistro);
    mapOaVenta.put("oadocventa_ipregistro", this.requestData.getRemoteAddress());
    mapOaVenta.put("oadocventa_fauditoria", hoyts);
    mapOaVenta.put("oadocventa_usrauditoria", clienteRegistro);
    mapOaVenta.put("oadocventa_ipauditoria", this.requestData.getRemoteAddress());
    
    int codOaVenta = ((Integer)SqlUtilData.insert(schGestion, "tbl_sia_oadocventa", mapOaVenta, cnx)).intValue();
    
    updCitaMedica.clear();
    updCitaMedica.put("cmedica_codigo", Integer.valueOf(codCita));
    updCitaMedica.put("cmedica_estado", Integer.valueOf(1));
    updCitaMedica.put("cmedica_coddocventa", null);
    updCitaMedica.put("cmedica_codoa", Integer.valueOf(codOa));
    updCitaMedica.put("cmedica_item",  Mapo.mint(oaDetalle, "oamedicadet_item"));
    SqlUtilData.update(schGestion, "tbl_sia_cmedica", updCitaMedica, "cmedica_codigo", cnx);
    
    if(codDocVenta != null) {
    	//dtoDocVentaDet
    	Map<String, Object> docVntDetConsulta = SqlUtilData.selectUnico(schGestion, "tbl_vnt_docventadet" , cnx, "docventadet_codigo", dtoDocVentaDet.get("docVenta").toString(), "docventadet_codorg", Integer.valueOf(1));
    	
    	if(docVntDetConsulta != null) {
    		Map<String, Object> updateDocVntDet = new HashMap<String, Object>();
    		updateDocVntDet.put("docventadet_codigo", dtoDocVentaDet.get("docVenta").toString());
    		updateDocVntDet.put("docventadet_itemoa", Integer.valueOf(1));
    		updateDocVntDet.put("docventadet_fauditoria", hoyts);
    		updateDocVntDet.put("docventadet_usrauditoria", clienteRegistro);
    		updateDocVntDet.put("docventadet_ipauditoria", this.requestData.getRemoteAddress());
    		
    		SqlUtilData.update(schGestion, "tbl_vnt_docventadet", updateDocVntDet, "docventadet_codigo", cnx);
    	}
    	
    	Map<String, Object> updOaMedica = new HashMap<String, Object>();
    	updOaMedica.put("oamedica_codigo", Integer.valueOf(codOa));
    	updOaMedica.put("oamedica_codventa", codDocVenta);
    	updOaMedica.put("oamedica_itemventa",  Integer.valueOf(1));
    	updOaMedica.put("oamedica_srvestado", Integer.valueOf(2));
        SqlUtilData.update(schGestion, "tbl_sia_oamedica", updOaMedica, "oamedica_codigo", cnx);
        
        
        Map<String, Object> updProdRecibo = new HashMap<String, Object>();
        updProdRecibo.put("profrecibo_codigo", Integer.valueOf(recibo));
        updProdRecibo.put("profrecibo_coddocventa", codDocVenta);
        SqlUtilData.update(schGestion, "tbl_sia_profrecibo", updProdRecibo, "profrecibo_codigo", cnx);
        
        updCitaMedica.clear();
        updCitaMedica.put("cmedica_codigo", Integer.valueOf(codCita));
        updCitaMedica.put("cmedica_estado", Integer.valueOf(2));
        updCitaMedica.put("cmedica_coddocventa", codDocVenta != null ? codDocVenta : null);
        SqlUtilData.update(schGestion, "tbl_sia_cmedica", updCitaMedica, "cmedica_codigo", cnx);

	        
        Map<String, Object> updOaVenta = new HashMap<String, Object>();
        updOaVenta.put("oadocventa_codigo", Integer.valueOf(codOaVenta));
        updOaVenta.put("oadocventa_codventa", codDocVenta != null ? codDocVenta : null);
        updOaVenta.put("oadocventa_fauditoria", hoyts);
        updOaVenta.put("oadocventa_usrauditoria", clienteRegistro);
        updOaVenta.put("oadocventa_ipauditoria", this.requestData.getRemoteAddress());
        
        SqlUtilData.update(schGestion, "tbl_sia_oadocventa", updOaVenta, "oadocventa_codigo" ,cnx);
        
        
        if(aseguradoraCod == 2 && infoSeguro != null && infoPersonaSeguro != null) {
        	List<Map<String,Object>> lstConMedica = obtenerDetalleCondicionMedica(codOa, cnx);
            
            if(lstConMedica != null && !lstConMedica.isEmpty()) {
            	for (Map<String, Object> map : lstConMedica) {
            		List<Map<String, Object>> detalles = (List<Map<String, Object>>) map.get("detalle");
            		for (Map<String, Object> map2 : detalles) {
            			Map<String, Object> mapOaCond = new HashMap<String, Object>();
            			mapOaCond.put("oacondicion_codoamed", Integer.valueOf(codOa));
            			mapOaCond.put("oacondicion_tipo", String.valueOf(map2.get("tipo")));
            	 		mapOaCond.put("oacondicion_identificador", String.valueOf(map2.get("identificador")));
            			mapOaCond.put("oacondicion_descripcion", String.valueOf(map2.get("descripcion")));
            			mapOaCond.put("oacondicion_observacion", String.valueOf(map2.get("observacion")));
            			mapOaCond.put("oacondicion_ffvigencia", null);
            			mapOaCond.put("oacondicion_fregistro", hoyts);
            			mapOaCond.put("oacondicion_usrregistro", clienteRegistro);
            			mapOaCond.put("oacondicion_ipregistro", this.requestData.getRemoteAddress());
            			mapOaCond.put("oacondicion_fauditoria", hoyts);
            			mapOaCond.put("oacondicion_usrauditoria", clienteRegistro);
            			mapOaCond.put("oacondicion_ipauditoria", this.requestData.getRemoteAddress());
            			SqlUtilData.insert(schGestion, "tbl_sia_oacondicion", mapOaCond, cnx);
            		}
            	}
            }
            
            
            if(mapProcedimientosGeneral != null) {
            	System.out.println("Hay Procedimiento");
            	if(detalleCoPagoDife != null && !detalleCoPagoDife.isEmpty()) {
            		System.out.println("Hay Pago Co Dife");
            		for (Map<String, Object> map : detalleCoPagoDife) {
            			Map<String, Object> oaCpDif = new HashMap<String, Object>();
            			oaCpDif.put("oacopagodif_codoamed", Integer.valueOf(codOa));
            			oaCpDif.put("oacopagodif_identificador", map.get("identificador").toString());
            			oaCpDif.put("oacopagodif_procedimiento", map.get("procedimiento").toString());
            			oaCpDif.put("oacopagodif_sexo", map.get("genero").toString());
            			oaCpDif.put("oacopagodif_deducible", Double.valueOf(map.get("deducible").toString()));
            			oaCpDif.put("oacopagodif_coaseguro", Double.valueOf(map.get("coAseguro").toString()));
            			oaCpDif.put("oacopagodif_frecuencia", map.get("frecuencia").toString());
            			oaCpDif.put("oacopagodif_tiempo", map.get("tiempo").toString());
            			oaCpDif.put("oacopagodif_observacion", map.get("observacion").toString());
            			oaCpDif.put("oacopagodif_fregistro", hoyts);
            			oaCpDif.put("oacopagodif_usrregistro", clienteRegistro);
            			oaCpDif.put("oacopagodif_ipregistro", this.requestData.getRemoteAddress());
            			oaCpDif.put("oacopagodif_fauditoria", hoyts);
            			oaCpDif.put("oacopagodif_usrauditoria", clienteRegistro);
            			oaCpDif.put("oacopagodif_ipauditoria", this.requestData.getRemoteAddress());
            			SqlUtilData.insert(schGestion, "tbl_sia_oacopagodif", oaCpDif, cnx);
            		}
            	}
            	if(detalleProcEspRes != null){
            		detalleCondicion = (List<Map<String, Object>>) detalleProcEspRes.get("detalleCondicion");
            		if(detalleCondicion != null && !detalleCondicion.isEmpty()) {
            			for (Map<String, Object> map : detalleCondicion) {
            				Map<String, Object> oaCond = new HashMap<String, Object>();
            				Object fechaObj = map.get("fechaVigFin");
            				Date fechaVigFin;
            				oaCond.put("oacondicion_codoamed", Integer.valueOf(codOa));
            				oaCond.put("oacondicion_tipo", map.get("tipo").toString());
            				oaCond.put("oacondicion_identificador", map.get("identificador").toString());
            				oaCond.put("oacondicion_descripcion", map.get("descripcion").toString());
            				oaCond.put("oacondicion_observacion", map.get("observacion").toString());
            				if (fechaObj != null && !fechaObj.toString().trim().isEmpty()) {
            				    try {
            				        fechaVigFin = new Date(new Date(fechaObj.toString()).getTime());
            				    } catch (Exception e) {
            				        fechaVigFin = Date.from(LocalDate.of(-2, 11, 30)
            				                .atStartOfDay(ZoneId.systemDefault()).toInstant());
            				    }
            				} else {
            				    fechaVigFin = Date.from(LocalDate.of(-2, 11, 30)
            				            .atStartOfDay(ZoneId.systemDefault()).toInstant());
            				}
            				oaCond.put("oacondicion_fregistro", hoyts);
            				oaCond.put("oacondicion_usrregistro", clienteRegistro);
            				oaCond.put("oacondicion_ipregistro", this.requestData.getRemoteAddress());
            				oaCond.put("oacondicion_fauditoria", hoyts);
            				oaCond.put("oacondicion_usrauditoria", clienteRegistro);
            				oaCond.put("oacondicion_ipauditoria", this.requestData.getRemoteAddress());
            				SqlUtilData.insert(schGestion, "tbl_sia_oacondicion", oaCond, cnx);
            			}
            		}
            	}
            }
            
            List<Map<String, Object>> lstCondSts = obtenerDetalleCondicionMedica(codOa, cnx);
            
            String obsCondSts  = "";
            for (Map<String, Object> detGrp : lstCondSts) {
            	obsCondSts = obsCondSts + " " + detGrp.get("tipo").toString() + ": ";
            	List<Map<String, Object>> detalles = (List<Map<String, Object>>) detGrp.get("detalle");
            	for (Map<String, Object> det : detalles) {
            		obsCondSts = obsCondSts + det.get("identificador").toString() + " " + det.get("descripcion").toString() + " " +
            				((det.get("fechaFinVig") != null) ? (UtilAppDate.convertDateToString(new Date(det.get("fechaFinVig").toString()), "dd/MM/yyyy")  + " ") : "")
            				+ det.get("observacion").toString() + " || ";
            	}
            }
            
            obsCondSts = (obsCondSts != null && obsCondSts.length() > 4) ? obsCondSts.substring(0, obsCondSts.length() - 4) : "";
            oa.put("oamedica_observacion", (oa.get("oamedica_observacion").toString() + " " + obsCondSts).trim());
            eliminarSiaOamedicaDifporCodigo(codOa, 1, cnx);
            Map<String,Object> parametrosServ = new HashMap<String, Object>();
            parametrosServ.put("aseguroserv_codseguro", Integer.valueOf(codPNegocio));
            List<Map<String,Object>> lstServ = new LinkedList<Map<String,Object>>();
            List<Map<String,Object>> lstSegServ = SqlUtilData.select(schGestion, "tbl_sia_aseguroserv", cnx, parametrosServ);
            if (lstSegServ != null && !lstSegServ.isEmpty()) {
            	Map<String, Object> reg = null;
            	Map<String, Object> area = null;
            	Map<String, Object> oaDif = null;
            	for (Map<String, Object> det : lstSegServ) {
            		reg = new HashMap<String, Object>();
            		reg.put("codServicio", det.get("aseguroserv_codarea").toString());
            		area = SqlUtilData.selectUnico(schGestion, "tbl_sia_carea", cnx, "area_codigo", Integer.valueOf(det.get("aseguroserv_codarea").toString())); //em.find(SiaArea.class, det.getCodArea());
            		reg.put("descripcionServicio", (area != null) ? area.get("area_dsc").toString() : "");           
            		oaDif = SqlUtilData.selectUnico(schGestion, "tbl_sia_oamedicadif", cnx, "oamedicadif_codigo", Integer.valueOf(codOa),"oamedicadif_codservicio",Integer.valueOf(det.get("aseguroserv_codarea").toString()));
            		if(oaDif != null) {
            			reg.put("codOa", oaDif.get("oamedicadif_codigo"));
            			reg.put("item", oaDif.get("oamedicadif_item"));
            			reg.put("deducible", oaDif.get("oamedicadif_deducible") != null ? oaDif.get("oamedicadif_deducible") : 0.00);
            			reg.put("coaSeguro", oaDif.get("oamedicadif_coaseguro"));
            			reg.put("nroAutorizacion", oaDif.get("oamedicadif_nroautorizacion"));
            			reg.put("idCobertura", oaDif.get("oamedicadif_codcobertura"));
            			reg.put("dscCobertura", oaDif.get("oamedicadif_dsccobertura"));
            			reg.put("restriccion", oaDif.get("oamedicadif_restriccion"));
            			reg.put("finCarencia", oaDif.get("oamedicadif_ffincarencia"));
            			reg.put("observacion", oaDif.get("oamedicadif_obscondesp"));
            		}
            		
            		lstServ.add(reg);
            	}
            }
            
            if(lstServ != null && !lstServ.isEmpty()) {
            	for (Map<String, Object> map : lstSegServ) {
            		Map<String, Object> oaCoaDif = new HashMap<String, Object>();
            		oaCoaDif.put("oamedicadif_codigo", Integer.valueOf(codOa));
            		oaCoaDif.put("oamedicadif_item", Integer.valueOf(1)); //FIXME
            		oaCoaDif.put("oamedicadif_codservicio", Integer.valueOf(map.get("codServicio").toString()));
            		oaCoaDif.put("oamedicadif_tpautorizacion", String.valueOf("01"));
            		oaCoaDif.put("oamedicadif_nroautorizacion", map.get("nroAutorizacion").toString());
            		oaCoaDif.put("oamedicadif_deducible", Double.valueOf(map.get("deducible").toString()));
            		oaCoaDif.put("oamedicadif_coaseguro", Double.valueOf(map.get("coaSeguro").toString()));
            		oaCoaDif.put("oamedicadif_codcobertura", map.get("idCobertura").toString());
            		oaCoaDif.put("oamedicadif_dsccobertura", map.get("dscCobertura").toString());
            		oaCoaDif.put("oamedicadif_restriccion", map.get("restriccion").toString());
            		oaCoaDif.put("oamedicadif_ffincarencia", map.get("finCarencia").toString());
            		oaCoaDif.put("oamedicadif_obscondesp", map.get("observacion").toString());
            		oaCoaDif.put("oamedicadif_codusuario", Integer.valueOf(1)); //usuario.get("usrapp_codigo").toString()
            		oaCoaDif.put("oamedicadif_json", null);
            		oaCoaDif.put("oamedicadif_fsiteds", Integer.valueOf(0));
            		oaCoaDif.put("oamedicadif_estado", Integer.valueOf(1));
            		oaCoaDif.put("oamedicadif_codorg", Integer.valueOf(1));
            		oaCoaDif.put("oamedicadif_fregistro", hoyts);
            		oaCoaDif.put("oamedicadif_usrregistro", clienteRegistro);
            		oaCoaDif.put("oamedicadif_ipregistro", this.requestData.getRemoteAddress());
            		oaCoaDif.put("oamedicadif_fauditoria", hoyts);
            		oaCoaDif.put("oamedicadif_usrauditoria", clienteRegistro);
            		oaCoaDif.put("oamedicadif_ipauditoria", this.requestData.getRemoteAddress());
            		SqlUtilData.insert(schGestion, "tbl_sia_oamedicadif", oaCoaDif, cnx);
            	}
            }
        }
    }
    Map<String, Object> mapResponse = new HashMap<String, Object>();
    mapResponse.put("docVenta", codDocVenta);
    mapResponse.put("codCitaMedica", codCita);
    mapResponse.put("descripcion", "Se ha registrado la cita correctamente.");
    mapResponse.put("success", true);
    return mapResponse;
  }
  
  public void eliminarSiaOamedicaDifporCodigo(int tCodOa, int tCodOrg, Connection cnx) {
	  Map<String,Object> param = new HashMap<String, Object>();
	  param.put("oamedicadif_codigo", Integer.valueOf(tCodOa));
	  param.put("oamedicadif_codorg", Integer.valueOf(tCodOrg));
      List<Map<String,Object>> lstRegistro = SqlUtilData.select(schGestion, "tbl_sia_oamedicadif", cnx, param);
      if (lstRegistro != null && !lstRegistro.isEmpty()) {
          for (Map<String,Object> det : lstRegistro) {
        	  SqlUtilData.delete(schGestion, "tbl_sia_oamedicadif", "oamedicadif_codigo", Integer.valueOf(det.get("oamedicadif_codigo").toString()) , cnx);
          }
      }
  }

  
  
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
	    
	    Map<String, Object> persona = SqlUtilData.selectUnico(ssch_clinica, "tbl_persona", cnx, "persona_cod", Integer.valueOf(perCod));
	    String personaNombreCompleto = (new StringBuilder()).append(persona.get("persona_apep")).append(" ").append(persona.get("persona_apem"))
	      .append(",").append(" ").append(persona.get("persona_nmb1")).append(" ")
	      .append((persona.get("persona_nmb2") != null) ? persona.get("persona_nmb2") : "").toString();
	    Map<String, Object> especialidad = SqlUtilData.selectUnico(ssch_clinica, "tbl_espprofatencion", cnx, sespprofatencion_cod, 
	        Integer.valueOf(emCod));
	    String emdsc = (String)especialidad.get("espprofatencion_dsc");
	    int tarifarioCodigo = ((Integer)especialidad.get("espprofatencion_tarifariodet_cod")).intValue();
	    int tarifarioItem = ((Integer)especialidad.get("espprofatencion_tarifariodet_item")).intValue();
	    Map<String, Object> medicoPersona = SqlUtilData.selectUnico(ssch_clinica, "tbl_persona", cnx, "persona_cod", Integer.valueOf(paCod));
	    String medicoNombreCompleto = (new StringBuilder()).append(medicoPersona.get("persona_apep")).append(" ")
	      .append(medicoPersona.get("persona_apem")).append(",").append(" ")
	      .append(medicoPersona.get("persona_nmb1")).append(" ")
	      .append((medicoPersona.get("persona_nmb2") != null) ? medicoPersona.get("persona_nmb2") : "").toString();
	    Map<String, Object> aseguradora = SqlUtilData.selectUnico(ssch_clinica, "tbl_empresa", cnx, "empresa_cod", Integer.valueOf(aseguradoraCod));
	    String aseguradorarazonsoc = (String)aseguradora.get("empresa_rznsocial");
	    Map<String, Object> paciente = SqlUtilData.selectUnico(ssch_clinica, "tbl_paciente", cnx, "paciente_cod", Integer.valueOf(perCod));
	    Map<String, Object> medicoPa = SqlUtilData.selectUnico(ssch_clinica, "tbl_profatencion", cnx, "profatencion_persona_cod", 
	        Integer.valueOf(paCod));
	    Map<String, Object> usuario = SqlUtilData.selectUnico(ssch_clinica, "tbl_usuario_app", cnx, "usuario_cuenta", 
	        this.requestData.getUsuario());
	    int usuarioPersonaCod = ((Integer)usuario.get("usuario_persona_cod")).intValue();
	    Map<String, Object> personaUsuario = SqlUtilData.selectUnico(ssch_clinica, "tbl_persona", cnx, "persona_cod", 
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
	      hccod = ((Integer)SqlUtilData.insert(ssch_clinica, "tbl_hstclinica", hstclinica, cnx)).intValue();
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
	      SqlUtilData.insert(ssch_clinica, "tbl_paciente", paciente, cnx);
	    } else {
	      hccod = ((Integer)paciente.get("paciente_hstclinica_cod")).intValue();
	    } 
	    int negCod = Integer.parseInt(consultarParam(cnx, "CODIGO_NEGOCIACION_CVERDE"));
	    int tpPacienteAsegurado = 2;
	    int tpAtencion = 1;
	    int tpProcedencia = 1;
	    String ruc = Mapo.mstring(peticionSited, "coReContratante");
	    Integer empresaCod = (Integer)SqlUtilData.selectValor(ssch_clinica, "tbl_empresa", cnx, "empresa_ruc", (Object) ruc, 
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
	      empresaCod = Integer.valueOf(((Integer)SqlUtilData.insert(ssch_clinica, "tbl_empresa", empresa, cnx)).intValue());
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
	    int oaCod = ((Integer)SqlUtilData.insert(ssch_clinica, "tbl_ordatencion", ordatencion, cnx)).intValue();
	    int tpmoneda = Integer.parseInt(Mapo.mstring(peticionSited, "coTiMoneda"));
	    String codigoPoliza = Mapo.mString(peticionSited, "nuPoliza");
	    codigoPoliza = (codigoPoliza != null) ? codigoPoliza : " ";
	    String coTiCobertura = Mapo.mstring(peticionSited, "coTiCobertura");
	    String coSubtiCobertura = Mapo.mstring(peticionSited, "coSubTiCobertura");
	    String codigoCobertura = String.valueOf(coTiCobertura) + coSubtiCobertura;
	    String dscCobertura = (String)SqlUtilData.selectValor(ssch_clinica, "tbl_sitedscobertura", cnx, "sitedscobertura_cod", 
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
	    SqlUtilData.insert(ssch_clinica, "tbl_ordatencionaseg", ordatencionaseg, cnx);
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
	      maprecintodetdsc = (String)SqlUtilData.selectValor(ssch_clinica, "tbl_maprecintodet", cnx, "maprecintodet_cod", 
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
	    String preventaCod = (String)SqlUtilData.insert(ssch_clinica, "tbl_predocvnt", predocvnt, cnx);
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
	    SqlUtilData.insert(ssch_clinica, "tbl_predocvntdet", predocvntdet, cnx);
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
	    int citaMedicaCod = ((Integer)SqlUtilData.insert(ssch_clinica, "tbl_citamedica", citamedica, cnx)).intValue();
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
	    SqlUtilData.insert(ssch_clinica, "tbl_ordatenciondet", ordatenciondet, cnx);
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
	    SqlUtilData.insert(ssch_clinica, "tbl_ordatencionasegdet", ordatencionasegdet, cnx);
	    Map<String, Object> ordatencionamb = new HashMap<>();
	    ordatencionamb.put("ordatencionamb_ordatenciondet_cod", Integer.valueOf(oaCod));
	    ordatencionamb.put("ordatencionamb_ordatenciondet_item", ordatenciondet.get("ordatenciondet_item"));
	    ordatencionamb.put("ordatencionamb_citamedica_cod", Integer.valueOf(citaMedicaCod));
	    ordatencionamb.put("ordatencionamb_fcreacion", hoyts);
	    ordatencionamb.put("ordatencionamb_ipcreacion", this.requestData.getRemoteAddress());
	    ordatencionamb.put("ordatencionamb_usrcreacion", this.requestData.getUsuario());
	    SqlUtilData.insert(ssch_clinica, "tbl_ordatencionamb", ordatencionamb, cnx);
	    int paramTpClientePaciente = 1;
	    int phCodigo = 590789;
	    int tipoDocumento = 105;
	    int cajaCodigo = 5;
	    int tipoEmision = ((Integer)SqlUtilData.selectValor(ssch_clinica, "tbl_caja", cnx, "caja_cod", Integer.valueOf(cajaCodigo), "caja_tp_emision")).intValue();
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
	    SqlUtilData.insert(ssch_clinica, "tbl_docvntsunat", docvntsunat, cnx);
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
	    SqlUtilData.insert(ssch_clinica, "tbl_docvntsunatdet", docvntsunatdet, cnx);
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
	        SqlUtilData.update(ssch_clinica, "tbl_profatencion", medicoPa, "profatencion_persona_cod", cnx);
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
	      SqlUtilData.insert(ssch_clinica, "tbl_profatencion_prehonorario", profatencionprehonorario, cnx);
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
	    SqlUtilData.insert(ssch_clinica, "tbl_ordatencion_historial", ordatencionhistorial, cnx);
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
    Object[] vals = SqlUtilData.selectValores("SELECT 1 FROM sch_clinica.tbl_citamedica WHERE citamedica_estado=1 AND citamedica_cod <> ? AND to_char(citamedica_fhcita, 'YYYY-MM-DD HH24:MI')=? AND citamedica_persona_cod=? UNION SELECT 2 FROM sch_clinica.tbl_citamedica WHERE citamedica_estado=1 AND citamedica_cod <> ? AND to_char(citamedica_fhcita, 'YYYY-MM-DD')=? AND citamedica_persona_cod=? AND citamedica_emcod=? UNION SELECT 3 FROM sch_clinica.tbl_citamedica WHERE citamedica_estado=1 AND citamedica_cod <> ? AND to_char(citamedica_fhcita, 'YYYY-MM-DD HH24:MI')=? AND citamedica_emcod=? AND citamedica_pacod=? ", cnx, new Object[] { 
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
  
  /*public void enviarDatosVPS(DatosPasoDatosVPSDto vps, Connection cnx) {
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
        ServiceIapp_v2Service wsVps = new ServiceIapp_v2ServiceLocator();
        ServiceIapp_v2 servicio = wsVps.getServiceIapp_v2Port();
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
  }*/
  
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
    int oasitedscod = ((Integer)SqlUtilData.insert(ssch_clinica, "tbl_ordatencionaseg_siteds", ordatencionasegsiteds, cnx)).intValue();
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
        SqlUtilData.insert(ssch_clinica, "tbl_oaaseg_siteds_obs", oaasegsitedsobs, cnx);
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
        SqlUtilData.insert(ssch_clinica, "tbl_oaaseg_siteds_obs", oaasegsitedsobs, cnx);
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
        SqlUtilData.insert(ssch_clinica, "tbl_oaaseg_siteds_obs", oaasegsitedsobs, cnx);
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
        SqlUtilData.insert(ssch_clinica, "tbl_oaaseg_siteds_copagodif", oaasegsitedscopagodif, cnx);
      }  
  }
  
  public String consultarParam(Connection cnx, String sprm) {
	  
    return (String)SqlUtilData.selectValor(schGestion, "tbl_sys_appvalor", cnx, "appvalor_codigo", (Object) sprm, "appvalor_valor");
  }
  
  public FullDataDto buscarPadre(Integer codTarifario, Integer codItem, Connection cnx) {
    String cadena = null;
    String segusCodigo = (String)SqlUtilData.selectValor("SELECT s.segus_cod FROM sch_clinica.tbl_segus s WHERE s.segus_tarifariodet_cod = ? AND s.segus_tarifariodet_item = ?", cnx, 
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
      Map<String, Object> codigoSegus = SqlUtilData.selectUnico(ssch_clinica, "tbl_segus", cnx, "segus_cod", cadena);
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
      List<Map<String, Object>> lstConvenio = SqlUtilData.execSelect("SELECT p.* FROM sch_clinica.tbl_profatencion_convenio p where  p.profatencion_convenio_pa_cod= ?            and ? >= to_char(p.profatencion_convenio_finicio,'YYYY-MM-DD')             and ? <= to_char(p.profatencion_convenio_ffinal,'YYYY-MM-DD')  ORDER BY p.profatencion_convenio_finicio DESC LIMIT 1", cnx, 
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
        List<Map<String, Object>> lstNegConvenio = SqlUtilData.execSelect(
            "SELECT n.* FROM sch_clinica.tbl_negociacion_profatencionconvenio n where n.tbl_negociacion_profatencion_convenio_codconvenio=? and n.tbl_negociacion_profatencion_convenio_negociacioncod=? and n.tbl_negociacion_profatencion_convenio_codigotarifario=?  ORDER BY n.tbl_negociacion_profatencion_convenio_negociacioncod", cnx, 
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
            SqlUtilData.execSelect("SELECT p.* FROM sch_clinica.tbl_profatencion_convenio_det p where p.profatencion_convenio_det_cod=? and p.profatencion_convenio_det_codtarifa= ? and p.profatencion_convenio_det_item= ? ", cnx, new Object[] { negConvenio.get("tbl_negociacion_profatencion_convenio_cod"), codTarifario, codItem });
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
    Double porcClinica = (Double)SqlUtilData.selectValor("SELECT convenio_profatencion_porcentaje_clinica FROM sch_clinica.tbl_convenio_profatencion c WHERE c.convenio_profatencion_pacod = ? AND c.convenio_profatencion_tarifario_cod = ? AND c.convenio_profatencion_tarifario_item = ? AND c.convenio_profatencion_tppaciente_cod = ?", cnx, 
        new Object[] { Integer.valueOf(paCodigo), Integer.valueOf(tarifarioCodigo), Integer.valueOf(tarifarioItem), Integer.valueOf(tipoPaciente) });
    if (porcClinica == null) {
      porcClinica = (Double)SqlUtilData.selectValor("SELECT convenio_profatencion_porcentaje_clinica FROM sch_clinica.tbl_convenio_profatencion c WHERE c.convenio_profatencion_pacod = ? AND c.convenio_profatencion_tarifario_cod = ? AND c.convenio_profatencion_tarifario_item IS NULL AND c.convenio_profatencion_tppaciente_cod = ?", cnx, 
          new Object[] { Integer.valueOf(paCodigo), Integer.valueOf(tarifarioCodigo), Integer.valueOf(tipoPaciente) });
      if (porcClinica == null) {
        porcClinica = (Double)SqlUtilData.selectValor("SELECT convenio_porcentaje_clinica FROM sch_clinica.tbl_convenio c WHERE c.convenio_tarifario_cod = ? AND c.convenio_tarifario_item = ? AND c.convenio_tppaciente_cod = ?", cnx, 
            new Object[] { Integer.valueOf(tarifarioCodigo), Integer.valueOf(tarifarioItem), Integer.valueOf(tipoPaciente) });
        if (porcClinica == null) {
          porcClinica = (Double)SqlUtilData.selectValor("SELECT convenio_porcentaje_clinica FROM sch_clinica.tbl_convenio c WHERE c.convenio_tarifario_cod = ? AND c.convenio_tarifario_item IS NULL AND c.convenio_tppaciente_cod = ?", cnx, 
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
    Integer modoPago = (Integer)SqlUtilData.selectValor("SELECT profatencion_mod_pago_cat_gen_cod FROM sch_clinica.tbl_profatencion_mod_pago p WHERE p.profatencion_mod_pago_pa_cod = ? and p.profatencion_mod_pago_activo=1 ORDER BY p.profatencion_mod_pago_cod DESC LIMIT 1", cnx, 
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
          Double.parseDouble((String)SqlUtilData.selectValor(ssch_clinica, "tbl_appparametro", cnx, "appparametro_cod", 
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
    Date fechaUltimoCita = (Date)SqlUtilData.selectValor(selectFechaPorPersonaYFechaCitaEfectiva, cnx, 
        new Object[] { Integer.valueOf(personaCodigo), new AbstractMap.SimpleEntry<>(fhCita, Integer.valueOf(93)) });
    Date fechaUltimoEmergencia = (Date)SqlUtilData.selectValor(selectFechaEmPorPacienteYFhCitaEfectiva, cnx, 
        new Object[] { Integer.valueOf(personaCodigo), new AbstractMap.SimpleEntry<>(fhCita, Integer.valueOf(93)) });
    Date ultimo = (fechaUltimoCita == null) ? null : fechaUltimoCita;
    if (fechaUltimoEmergencia != null)
      if (ultimo == null) {
        ultimo = fechaUltimoEmergencia;
      } else {
        ultimo = ultimo.after(fechaUltimoEmergencia) ? ultimo : fechaUltimoEmergencia;
      }  
    Timestamp tsApertura = (Timestamp)SqlUtilData.selectValor("SELECT h.hstclinica_fapertura FROM sch_clinica.tbl_hstclinica h \tINNER JOIN sch_clinica.tbl_paciente p ON p.paciente_hstclinica_cod=h.hstclinica_cod \tWHERE p.paciente_cod=?", cnx, 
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
  
  public int consultarPersonaHisCondicionEspecialidadYFhCita(Connection cnx, int personaCodigo, int especialidadCodigo, Date fhCita) {
    Date hoy = new Date();
    int condicion = 1;
    Date fechaUltimoCita = (Date)SqlUtilData.selectValor(this.selectFechaPorPersonaFechaCitaEfectivaEm, cnx, new Object[] { Integer.valueOf(personaCodigo), new AbstractMap.SimpleEntry<>(fhCita, Integer.valueOf(93)), Integer.valueOf(especialidadCodigo) });
    Date fechaUltimoEmergencia = (Date)SqlUtilData.selectValor(this.selectFechaEmPorPacienteFhCitaEfectivaEm, cnx, 
        new Object[] { Integer.valueOf(personaCodigo), new AbstractMap.SimpleEntry<>(fhCita, Integer.valueOf(93)), 
          Integer.valueOf(especialidadCodigo) });
    Date ultimo = (fechaUltimoCita == null) ? null : fechaUltimoCita;
    if (fechaUltimoEmergencia != null)
      if (ultimo == null) {
        ultimo = fechaUltimoEmergencia;
      } else {
        ultimo = ultimo.after(fechaUltimoEmergencia) ? ultimo : fechaUltimoEmergencia;
      }  
    Timestamp tsApertura = (Timestamp)SqlUtilData.selectValor("SELECT h.hstclinica_fapertura FROM sch_clinica.tbl_hstclinica h \tINNER JOIN sch_clinica.tbl_paciente p ON p.paciente_hstclinica_cod=h.hstclinica_cod \tWHERE p.paciente_cod=?", cnx, 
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
    tarifarioDet = SqlUtilData.selectUnico(ssch_clinica, "tbl_tarifariodet", cnx, "tarifariodet_cod", Integer.valueOf(tarifarioCodigo), 
        "tarifariodet_item", Integer.valueOf(tarifarioItem));
    Map<String, Object> negociacion = null;
    Map<String, Object> npt = null;
    Map<String, Object> npd = null;
    try {
      double descuento = 0.0D;
      precio = ((Double)tarifarioDet.get("tarifariodet_prc")).doubleValue();
      negociacion = SqlUtilData.selectUnico(ssch_clinica, "tbl_negociacionprecio", cnx, "negociacionprecio_cod", 
          Integer.valueOf(negociacionCodigo));
      npt = SqlUtilData.selectUnico(ssch_clinica, "tbl_negociacionprecio_tarifario", cnx, "negociacionprecio_tarifario_ncod", 
          Integer.valueOf(negociacionCodigo), "negociacionprecio_tarifario_tcod", Integer.valueOf(tarifarioCodigo));
      double descuentoTarifario = ((Double)npt.get("negociacionprecio_tarifario_dsct")).doubleValue();
      if (npt != null) {
        npd = SqlUtilData.selectUnico(ssch_clinica, "tbl_negociacionpreciodet", cnx, "negociacionpreciodet_ncod", 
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
    Object[] arrObj = SqlUtilData.selectValores("SELECT  DOCVNTSUNATMANT_COD, DOCVNTSUNATMANT_SERIE,  DOCVNTSUNATMANT_NUMERO, DOCVNTSUNATMANT_TP_EMISION FROM SCH_CLINICA.TBL_DOCVNTSUNATMANT WHERE DOCVNTSUNATMANT_CAJA = ? AND DOCVNTSUNATMANT_TPDOC = ?", cnx, 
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
      SqlUtilData.update(ssch_clinica, "tbl_docvntsunatmant", "docvntsunatmant_cod", Integer.valueOf(mantenimientoCodigo), 
          "docvntsunatmant_numero", strNumero, cnx);
    } else {
      System.out.println("CAJA: No se tiene el tipo de documento asignado a la caja");
    } 
    return mapVenta;
  }
  
  public Map<String, Object> obtenerTurno(Connection cnx, Timestamp hoyts, String hoyfecha) {
    int personalcod = 887872;
    int cajacod = 94;
    Map<String, Object> cajaturno = SqlUtilData.execSelectUnico("SELECT * FROM sch_clinica.tbl_caja_turno where caja_turno_tpusuario=? AND caja_turno_perhis_cod=? AND caja_turno_caja_cod=? ORDER BY caja_turno_cod DESC LIMIT 1", cnx, 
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
    SqlUtilData.update(ssch_clinica, "tbl_caja_turno", cajaturno, "caja_turno_cod", cnx);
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
    int cajaturnocod = ((Integer)SqlUtilData.insert(ssch_clinica, "tbl_caja_turno", cajaturno, cnx)).intValue();
    cajaturno.put("caja_turno_cod", Integer.valueOf(cajaturnocod));
    return cajaturno;
  }
  
  private static final String ssch_clinica = "sch_clinica";
  
  private static final String stabId = "tabId";
  
  private static final String stabNombre = "tabNombre";
  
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
  
  private static final String scitamedica_solo_receta = "citamedica_solo_receta";
  
  private static final String scitamedica_telfijo = "citamedica_telfijo";
  
  private static final String scitamedica_usrcreacion = "citamedica_usrcreacion";
  
  private static final String scitamedica_tipo = "citamedica_tipo";
  
  private static final String scitamedica_usrregistro = "citamedica_usrregistro";
  
  private static final String scitamedica_maprecintodet_cod = "citamedica_maprecintodet_cod";
  
  private static final String scitamedica_motivo_reprog = "citamedica_motivo_reprog";
  
  private static final String scitamedica_ipcreacion = "citamedica_ipcreacion";
  
  private static final String scitamedica_tp_pac_med = "citamedica_tp_pac_med";
  
  private static final String scitamedica_estado_atencion = "citamedica_estado_atencion";
  
  private static final String scitamedica_hcdigital = "citamedica_hcdigital";
  
  private static final String sperNombre = "perNombre";
  
  private static final String scelular = "celular";
  
  private static final String smedicoId = "medicoId";
  
  private static final String sfechaProgramacion = "fechaProgramacion";
  
  private static final String speticionSited = "peticionSited";
  
  private static final String srespuestaSited = "respuestaSited";
  
  private static final String stbl_espprofatencion = "tbl_espprofatencion";
  
  private static final String sespprofatencion_tipo = "espprofatencion_tipo";
  
  private static final String sespprofatencion_dsc = "espprofatencion_dsc";
  
  private static final String sespprofatencion_permiteconsulta = "espprofatencion_permiteconsulta";
  
  private static final String sespprofatencion_idigital = "espprofatencion_idigital";
  
  private static final String sespprofatencion_horacle = "espprofatencion_horacle";
  
  private static final String sespprofatencion_cod = "especialidad_codigo";
  
  private static final String sespprofatencion_tipo_atencion = "espprofatencion_tipo_atencion";
  
  private static final String sespprofatencion_tipo_emergencia_curia = "espprofatencion_tipo_emergencia_curia";
  
  private static final String sespprofatencion_upss = "espprofatencion_upss";
  
  private static final String sespprofatencion_ipmodificacion = "espprofatencion_ipmodificacion";
  
  private static final String sespprofatencion_agenda_tipo = "espprofatencion_agenda_tipo";
  
  private static final String sespprofatencion_usrmodificacion = "espprofatencion_usrmodificacion";
  
  private static final String sespprofatencion_idsiteds10 = "espprofatencion_idsiteds10";
  
  private static final String sespprofatencion_fmodificacion = "espprofatencion_fmodificacion";
  
  private static final String sespprofatencion_centrocostocod = "espprofatencion_centrocostocod";
  
  private static final String sespprofatencion_duracion = "espprofatencion_duracion";
  
  private static final String sespprofatencion_tarifariodet_cod = "espprofatencion_tarifariodet_cod";
  
  private static final String sespprofatencion_upss2 = "espprofatencion_upss2";
  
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

  private static final String selectFechaEmPorPacienteFhCitaEfectivaEm = "SELECT e.emergencia_consulta_fcreacion FROM \tsch_clinica.tbl_emergencia_consulta e    inner join sch_clinica.tbl_ordatencion o on    (e.emergencia_consulta_oacod = o.ordatencion_cod)    inner join sch_clinica.tbl_ordatenciondet oad on    (e.emergencia_consulta_oacod = oad.ordatenciondet_ordatencion_cod and     e.emergencia_consulta_oaitem = oad.ordatenciondet_item)    inner join sch_clinica.tbl_predocvnt pdv on    (oad.ordatenciondet_predocvnt_cod = pdv.predocvnt_cod and     pdv.predocvnt_estado <> 0 and pdv.predocvnt_estado <> 3) WHERE e.emergencia_consulta_estado <> 2     AND o.ordatencion_paciente_cod = ?     AND e.emergencia_consulta_fcreacion < ?     AND e.emergencia_consulta_emcod = ? ORDER BY e.emergencia_consulta_fcreacion DESC LIMIT 1";
  
  private static final String selectFechaPorPersonaFechaCitaEfectivaEm = "select cm.citamedica_fhcita from sch_clinica.tbl_citamedica cm    inner join sch_clinica.tbl_ordatencionamb oa_amb on    (cm.citamedica_cod = oa_amb.ordatencionamb_citamedica_cod)    inner join sch_clinica.tbl_ordatenciondet oad on    (oa_amb.ordatencionamb_ordatenciondet_cod = oad.ordatenciondet_ordatencion_cod and     oa_amb.ordatencionamb_ordatenciondet_item = oad.ordatenciondet_item)    inner join sch_clinica.tbl_predocvnt pdv on    (oad.ordatenciondet_predocvnt_cod = pdv.predocvnt_cod and     pdv.predocvnt_estado <> 0 and pdv.predocvnt_estado <> 3) where cm.citamedica_estado = 1 and    cm.citamedica_persona_cod = ? and     cm.citamedica_fhcita < ? and cm.citamedica_emcod = ? order by cm.citamedica_fhcita desc LIMIT 1";
  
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
  
}
