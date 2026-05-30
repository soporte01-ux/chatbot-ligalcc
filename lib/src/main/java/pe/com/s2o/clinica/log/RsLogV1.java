package pe.com.s2o.clinica.log;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;

import pe.com.s2o.clinica.citas.rs.RequestData;
import pe.com.s2o.clinica.citas.rs.config.ConfigRsCitasV1;
import pe.com.s2o.clinica.citas.util.SqlUtilData;

/**
 * Session Bean implementation class RsLogV1
 */
@Path("catalogo/v1")
@Stateless
@LocalBean
public class RsLogV1 {

    public RsLogV1() {
        // TODO Auto-generated constructor stub
    }
    
    @Inject
    private RequestData requestData;
    
    @Inject
    private ConfigRsCitasV1 config;
    
    private static final String sListaTipoDocumentos = "SELECT * FROM sch_gestion.tbl_sys_catalogodet c WHERE c.catalogodet_codcatalogo = 1 ORDER BY c.catalogodet_valor";
    private static final String sListaFamiliarParentesco = "SELECT * FROM sch_gestion.tbl_sys_catalogodet c WHERE c.catalogodet_codcatalogo = 16 ORDER BY c.catalogodet_valor";
    private static final String sListaGenero = "SELECT * FROM sch_gestion.tbl_sys_catalogodet c WHERE c.catalogodet_codcatalogo = 2 ORDER BY c.catalogodet_valor";
    private static final String sCatalogoCod = "catalogodet_codcatalogo";
    private static final String sCatalogoItem = "catalogodet_item";
    private static final String sCatalogoValor = "catalogodet_valor";
    private static final String sCatalogoDescripcion = "catalogodet_descripcion";
    private static final String sCatalogoSimbolo= "catalogodet_simbolo";
    private static final String sCatalogoDescripcionLong = "catalogodet_dsclarga";
    
    
    private List<Map<String, Object>> obtenerCatalogo(String query, Connection cnx, Object[] params) {
        List<Map<String, Object>> lista = new ArrayList<>();
        List<Map<String, Object>> lstCatalogo = SqlUtilData.execSelect(query, cnx, params);

        for (Map<String, Object> esp : lstCatalogo) {
            Map<String, Object> out = new HashMap<>();
            out.put("codCat", esp.get(sCatalogoCod));
            out.put("itemCat", esp.get(sCatalogoItem));
            out.put("valorCat", esp.get(sCatalogoValor));
            out.put("descripcionCat", esp.get(sCatalogoDescripcion));
            out.put("simboloCat", esp.get(sCatalogoSimbolo));
            out.put("dscLongCat", esp.get(sCatalogoDescripcionLong));
            lista.add(out);
        }

        return lista;
    }
    
    @GET
    @Path("obtener-catalogo")
    @Produces({"application/json"})
    @Consumes({"application/json"})
    public Map<String, Object> listarEspecialidad() {
      Connection cnx = this.config.cnx();
      Object [] paramEmpty = new Object [] {};
      Map<String, Object> mapRes = new HashMap<String, Object>();
      mapRes.put("listaTipoDocumento", obtenerCatalogo(sListaTipoDocumentos, cnx, paramEmpty));
      mapRes.put("listaFamiliarParentesco", obtenerCatalogo(sListaFamiliarParentesco, cnx, paramEmpty));
      mapRes.put("listaGenero", obtenerCatalogo(sListaGenero, cnx, paramEmpty));
      this.config.cerrarCnx(cnx);
      return mapRes;
    }
    
    

}
