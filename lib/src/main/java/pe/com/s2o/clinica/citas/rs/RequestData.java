package pe.com.s2o.clinica.citas.rs;

import java.util.Map;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;

@RequestScoped
public class RequestData {

	public static final String sTokenData = "tokenData";
	public static final String sNombre = "nombre";
	public static final String sEmail = "email";
	public static final String sAppCliId = "appCliId";
	public static final String sCuenta = "cuenta";
	
	@Inject
    private HttpServletRequest request;

    public String getRemoteAddress() {
        return request.getRemoteAddr();
    }
    
    public Map<String, Object> getTokenData() {
    	return (Map<String, Object>) request.getAttribute(sTokenData);
    }
    
    public String getUsuario() {
    	return ((Map<String, Object>) request.getAttribute(sTokenData)).get(sCuenta).toString();
    }
    
    public String getUsuario20() {
    	Map<String, Object> mapUser = (Map<String, Object>) request.getAttribute(sTokenData);
    	String username = mapUser.get(sCuenta).toString().split("@")[0];
    	
    	String formated = username.substring(0, Math.min(username.length(), 20));
    	return formated;
    }
}
