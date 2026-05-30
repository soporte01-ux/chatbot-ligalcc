package pe.com.s2o.clinica.citas.rs.config;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebFilter(urlPatterns = {"/rs/config/v1/*"}, filterName = "FilterRsCitasConfigV1")
public class ConfigFilterRsCitasV1 implements Filter {
  private static final String sAuthorization = "Authorization";
  
  private static final String sTokenNoValido = "Token no valido. ";
  
  private static final String tokenDefault = "eyJhbGciOiJIUzI1NiJ9.eyJub21icmUiOiJKdWFuIE11cmlsbG8gTWVuZGV6IiwiZW1haWwiOiJkZXYyZGV2LnNvZnR3YXJlQGdtYWlsLmNvbSIsImFwcENsaUlkIjoxLCJzdWIiOiJ1c3VhYmMzIiwianRpIjoiNzlhNWI3YmUtMGM3Yi00Nzk3LWJhZGYtNzg3Njk5YzVkYTAwIiwiaWF0IjoxNjc2MzMyMDM1LCJleHAiOjE2NzYzNjgwMzV9.uUJ9Apn0WTDzlRRzlctCfqG22rX-msF4pNPiTpoo8BU";
  
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
    HttpServletRequest req = (HttpServletRequest)request;
    HttpServletResponse res = (HttpServletResponse)response;
    String token = req.getHeader("Authorization");
    boolean valido = (token != null && token.equals("eyJhbGciOiJIUzI1NiJ9.eyJub21icmUiOiJKdWFuIE11cmlsbG8gTWVuZGV6IiwiZW1haWwiOiJkZXYyZGV2LnNvZnR3YXJlQGdtYWlsLmNvbSIsImFwcENsaUlkIjoxLCJzdWIiOiJ1c3VhYmMzIiwianRpIjoiNzlhNWI3YmUtMGM3Yi00Nzk3LWJhZGYtNzg3Njk5YzVkYTAwIiwiaWF0IjoxNjc2MzMyMDM1LCJleHAiOjE2NzYzNjgwMzV9.uUJ9Apn0WTDzlRRzlctCfqG22rX-msF4pNPiTpoo8BU"));
    if (valido) {
      chain.doFilter(request, response);
    } else {
      res.sendError(401, "Token no valido. ");
    } 
  }
  
  public void init(FilterConfig filterConfig) throws ServletException {}
  
  public void destroy() {}
}
