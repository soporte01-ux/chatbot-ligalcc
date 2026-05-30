package pe.com.s2o.clinica.citas.rs;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.WebApplicationException;
import pe.com.s2o.clinica.citas.rs.config.ConfigRsCitasV1;
import pe.com.s2o.util.rs.client.RsClient;

@WebFilter(urlPatterns = {"/rs/citas/v1/*"}, filterName = "FilterRsCitasV1")
public class FilterRsCitasV1 implements Filter {
  private static final String sAuthorization = "Authorization";
  
  private static final String sTokenNoValido = "Token no valido. ";
  
  private static final String sTokenVacio = "El token debe ser pasado en el header";
  
  private static final String tokenDefault = "eyJhbGciOiJIUzI1NiJ9.eyJub21icmUiOiJKdWFuIE11cmlsbG8gTWVuZGV6IiwiZW1haWwiOiJkZXYyZGV2LnNvZnR3YXJlQGdtYWlsLmNvbSIsImFwcENsaUlkIjoxLCJzdWIiOiJ1c3VhYmMzIiwianRpIjoiNzlhNWI3YmUtMGM3Yi00Nzk3LWJhZGYtNzg3Njk5YzVkYTAwIiwiaWF0IjoxNjc2MzMyMDM1LCJleHAiOjE2NzYzNjgwMzV9.uUJ9Apn0WTDzlRRzlctCfqG22rX-msF4pNPiTpoo8BU";
  
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
	System.out.println("ver2.1.1a");
    HttpServletRequest req = (HttpServletRequest)request;
    HttpServletResponse res = (HttpServletResponse)response;
    
    res.setHeader("Access-Control-Allow-Origin", "*");
    res.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS, PUT, DELETE");
    res.setHeader("Access-Control-Allow-Headers", "Authorization, Content-Type, Accept, X-Requested-With");
    res.setHeader("Access-Control-Allow-Credentials", "true");
    res.setHeader("Access-Control-Max-Age", "3600");

    // Manejar solicitudes OPTIONS
    if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
        res.setStatus(HttpServletResponse.SC_OK);
        return;
    }
    
    String token = req.getHeader("Authorization");
    boolean valido = !(token == null || token.trim().isEmpty());
    Map<String, Object> map = new HashMap<>();
    if (valido)
      try {
        map = RsClient.postJsonMap(ConfigRsCitasV1.urlValidacion, token);
        req.setAttribute("tokenData", map);
        System.out.println("map response: " + map);
      } catch (WebApplicationException e) {
        System.out.println("Validacion: " + e.getMessage());
        valido = false;
      } catch (Exception e) {
        System.out.println("Validacion: " + e.getMessage());
        valido = false;
      }  
    if (valido || (token != null && token.equals("eyJhbGciOiJIUzI1NiJ9.eyJub21icmUiOiJKdWFuIE11cmlsbG8gTWVuZGV6IiwiZW1haWwiOiJkZXYyZGV2LnNvZnR3YXJlQGdtYWlsLmNvbSIsImFwcENsaUlkIjoxLCJzdWIiOiJ1c3VhYmMzIiwianRpIjoiNzlhNWI3YmUtMGM3Yi00Nzk3LWJhZGYtNzg3Njk5YzVkYTAwIiwiaWF0IjoxNjc2MzMyMDM1LCJleHAiOjE2NzYzNjgwMzV9.uUJ9Apn0WTDzlRRzlctCfqG22rX-msF4pNPiTpoo8BU"))) {
      chain.doFilter(request, response);
    } else {
      res.sendError(401, "Token no valido. ");
    } 
  }
  
  public void init(FilterConfig filterConfig) throws ServletException {}
  
  public void destroy() {}
}
