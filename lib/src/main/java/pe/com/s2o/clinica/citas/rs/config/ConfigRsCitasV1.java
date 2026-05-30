package pe.com.s2o.clinica.citas.rs.config;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;
import java.util.function.Supplier;

import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

import pe.com.s2o.util.meta.SupplierCnxDriverManager;
import pe.com.s2o.util.meta.SupplierCnxJndi;
import pe.com.s2o.util.rs.client.Mapo;

/**
 * Session Bean implementation class RsToken
 */
@Path("config/v1")
@Stateless
@LocalBean
public class ConfigRsCitasV1 {

	
	//public static String urlValidacion = "http://200.39.148.200:8190/clinica-tokens/rs/tokenval/v1/validacion";
	//public static String urlValidacion = "http://localhost:8090/clinica-tokens/rs/tokenval/v1/validacion";
	//public static String urlValidacion = "http://localhost:8085/clinica-tokens/rs/tokenval/v1/validacion";
	//public static String urlValidacion = "http://200.39.148.101:8190/sofia-tokens/rs/tokenval/v1/validacion";
	//public static String urlValidacion = "https://sofia.s2o.pe/sofia-tokens/rs/tokenval/v1/validacion";
	public static String urlValidacion = "http://200.39.148.126:8170/sofia-tokens/rs/tokenval/v1/validacion";
	private static final String usuarioAppToken = "app_01";
	
	private static final String sCuenta = "cuenta";
	private static final String sPassword = "password";
	private static final String sUrl = "url";
	private static Supplier<Connection> supplierCnx;
	
	private static final String sDriverPostgresql = "org.postgresql.Driver";
	private static final String sSatisfactoriamente = "Operacion procesada satisfactoriamente";

	private static final String sJndi = "jndi";
	
	public ConfigRsCitasV1() {
    	
    }

    static {
//    	supplierCnx = new SupplierCnxDriverManager(
//				"jdbc:postgresql://172.16.12.50:5433/dbclinica_desarrollo", "emorocco", "emorocco",
//				sDriverPostgresql);
    	/*supplierCnx = new SupplierCnxDriverManager(
				"jdbc:postgresql://200.39.148.101:5433/dbprueba_exacta", "postgres", "DBLuxor.lx",
				sDriverPostgresql);*/
 //   	supplierCnx = new SupplierCnxDriverManager(
 //   			"jdbc:postgresql://localhost:5433/dbprueba_exacta", "postgres", "postgres",
 //   			sDriverPostgresql);
//    	supplierCnx = new SupplierCnxDriverManager(
//    			"jdbc:postgresql://localhost:5433/dbprueba_exacta", "postgres", "DBLuxor.aqp",
//    			sDriverPostgresql);
    	/*supplierCnx = new SupplierCnxDriverManager(
				"jdbc:postgresql://200.39.148.101:5433/dbprueba_ligalcc", "postgres", "DBLuxor.lx",
				sDriverPostgresql);*/
    	/*supplierCnx = new SupplierCnxDriverManager(
				"jdbc:postgresql://200.39.148.100:5433/dbgestion_ligalcc", "appluxor", "APPLuxor.aqp",
				sDriverPostgresql);*/
    	supplierCnx = new SupplierCnxDriverManager(
				"jdbc:postgresql://10.11.179.99:5433/dbgestion_ligalcc", "appportal", "APPLuxor.aqp",
				sDriverPostgresql);
    }
    
    @Path("actualizarUrlValidacion")
    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public String actualizarUrlValidacion(Map<String, Object> mapIn) {
    	urlValidacion = Mapo.mstring(mapIn, sUrl);
    	return sSatisfactoriamente;
    }
    
    @Path("actualizarDriverManager")
    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public String actualizarDriverManager(Map<String, Object> mapIn) {
    	SupplierCnxDriverManager supplier = new SupplierCnxDriverManager(
				Mapo.mstring(mapIn, sUrl), Mapo.mstring(mapIn, sCuenta), Mapo.mstring(mapIn, sPassword),
				sDriverPostgresql);
    	Connection cnx = null;
    	try {
    		cnx = supplier.get();
    	} catch (Exception e) {
    		return e.getMessage();
    	}
    	supplierCnx = supplier;
    	cerrarCnx(cnx);
    	return sSatisfactoriamente;
    }
    
    @Path("actualizarJndi")
    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public String actualizarJndi(Map<String, Object> mapIn) {
    	SupplierCnxJndi supplier = new SupplierCnxJndi(Mapo.mstring(mapIn, sJndi));
    	Connection cnx = null;
    	try {
    		cnx = supplier.get();
    	} catch (Exception e) {
    		return e.getMessage();
    	}
    	supplierCnx = supplier;
    	cerrarCnx(cnx);
    	return sSatisfactoriamente;
    }
    
    public Connection cnx() {
    	System.out.println("SUPPLIER: " + supplierCnx);
    	return supplierCnx.get();
    }
    
    @Path("origenData")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public boolean origenData() {
    	System.out.println(supplierCnx.toString());
    	return true;
    }

    public Connection txIni() {
    	try {
    		Connection cnx = supplierCnx.get();
			cnx.setAutoCommit(false);
			return cnx;
		} catch (SQLException e) {
			throw new RuntimeException(e.getMessage());
		}
	}
    
    public void txIni(Connection cnx) {
    	try {
			cnx.setAutoCommit(false);
		} catch (SQLException e) {
			throw new RuntimeException(e.getMessage());
		}
	}
    
    public void txFin(Connection cnx) {
    	try {
			cnx.commit();
		} catch (SQLException e) {
			throw new RuntimeException(e.getMessage());
		}
	}
    
    public void cerrarCnx(Connection cnx) {
    	try {
			cnx.close();
		} catch (SQLException e) {
			throw new RuntimeException(e.getMessage());
		}
	}

}
