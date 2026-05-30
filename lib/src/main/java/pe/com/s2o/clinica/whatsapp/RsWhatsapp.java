package pe.com.s2o.clinica.whatsapp;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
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
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import com.luxor.modulos.web.util.dev.UtilAppDate;
import com.luxor.modulos.web.util.dev.UtilAppEncrypt;
import com.luxor.modulos.web.util.dev.UtilAppString;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import pe.com.s2o.clinica.citas.rs.RequestData;
import pe.com.s2o.clinica.citas.rs.RsCitasV1;
import pe.com.s2o.clinica.citas.rs.config.ConfigRsCitasV1;
import pe.com.s2o.clinica.citas.rs.config.ConstantsCitas;
import pe.com.s2o.clinica.citas.util.SqlUtilData;
import pe.com.s2o.clinica.ws.RsWs;
import pe.com.s2o.util.meta.SqlUtil;
import pe.com.s2o.util.meta.StringUtil;
import pe.com.s2o.util.rs.client.Mapo;
import pe.com.s2o.util.rs.client.UtilResponse;

/**
 * Session Bean implementation class RsWhatsapp
 */
@Path("/whatsapp")
@Stateless
@LocalBean
public class RsWhatsapp {

	private static final String VERIFY_TOKEN = "EAAHAX9FaMMoBO4Ix9eJLRIfmvkmOgyFKlxX5LZBUoUNWzhbZCFfNZCs3RAwxUf1ZC79Na1taLT0L4EloAdtpu0ZArpbswiQ0WZCeYEZADbWb0kBRrWacty5ZAEEl4LGpTxZCD1CuxiAi1HiTuhZAnPhRl0VfE4BE0ci8qFcRWjP2t7AbvPL765UwXXNGn7JtES0M3liOdL0A9XNg1BDaFv4ub2sA7qnXdu";
	private static final String ACCESS_TOKEN  = "EAAHAX9FaMMoBO7aUq7V6HsZC3gkHMl5BxC9NiTxon57LyO3IzrSG6xp9jUUQ4PWgGlIjb5UllybHXmiZCq8TKdiexgLssxP81HQo0kxNea9f6Sd3SJUZAIT4ctFgqFPZAtGgcvndM4FBu3rdkPkZBj6VQwgEqTei8gTkqCvCmrZC7NtxIhCURf0j5qgDUPmrtTdQZDZD";
	
	private static final String secret = "asdfSFS34wfsdfsdfSDSD32dfsddDCliQSNSJ34SOWEK5354fdgdf4";
	private static final String appUser = "WhatsappBot";
	private static final Key hmacKey = new SecretKeySpec(Base64.getDecoder().decode(secret), SignatureAlgorithm.HS256.getJcaName());
	private static final ConcurrentHashMap<String, ConversationSession> userConversationState = new ConcurrentHashMap<>();
    private static final long SESSION_TIMEOUT_MINUTES = 15 * 60;   
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
	public static Integer codOrg = 1;
    private static final String SECRET_KEY_ENCRYPT = "OaTtkWdvFvGwgeHh";
    private static final String TYPE_ENCRYPT = "AES";
    private static final String ALGORITHM = "AES/ECB/PKCS5Padding";
	

	  
	@Inject
	private RequestData requestData;
	
	@Inject
	private ConfigRsCitasV1 config;
	
	
    public RsWhatsapp() {
    	scheduler.scheduleAtFixedRate(this::cleanExpiredSessions, 1, 1, TimeUnit.MINUTES);
    }

    @GET
    @Path("/webhook")
    public Response verifyWebhook(@QueryParam("hub.mode") String mode, @QueryParam("hub.challenge") String challenge, @QueryParam("hub.verify_token") String verifyToken) {
    	
    	if ("subscribe".equals(mode) && VERIFY_TOKEN.equals(verifyToken)) {
    		return Response.ok(challenge).build();
    	} else {
    		return Response.status(Response.Status.FORBIDDEN).build();
    	}
    }
    
    @POST
    @Path("/webhook")
    @Consumes("application/json")
    public Response receiveWebhook(String payload) {
    	System.out.println("PAYLAOD BOT MENSAJE: " + payload);
        try (JsonReader jsonReader = Json.createReader(new StringReader(payload))) {
            JsonObject jsonObject = jsonReader.readObject();
            JsonArray entries = jsonObject.getJsonArray("entry");
            if (entries != null && !entries.isEmpty()) {
                JsonObject entry = entries.getJsonObject(0);  // Puedes ajustar el índice según la estructura del payload
                JsonArray changes = entry.getJsonArray("changes");
                if (changes != null && !changes.isEmpty()) {
                    JsonObject change = changes.getJsonObject(0); // Ajusta el índice según la estructura del payload
                    JsonObject value = change.getJsonObject("value");
                    JsonArray messages = value.getJsonArray("messages");
                    if (messages != null && !messages.isEmpty()) {
                        JsonObject message = messages.getJsonObject(0); // Ajusta el índice según la estructura del payload
                    	String from = message.getString("from");
                    	String type = message.getString("type");
                    	//String body = message.getJsonObject("text").getString("body");                        	    
                    	System.out.println("---------------------INICIO BODY CONTENIDO-------------------");
                        /*RsWs wsInstance = new RsWs();
                        wsInstance.handleIncomingWhatsAppMessage(from, body);*/
                    	bodyContentMessage(type, message, from);
                    	System.out.println("---------------------FINAL BODY CONTENIDO--------------------");
                    }
                }
            }
            return Response.ok().build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.BAD_REQUEST).entity("Error procesando el evento").build();
        }
    }
    public static void main(String[] args) {
    	String response = "";
		try {
			String inputJson = "{\"url\":\"http://localhost:4200/checkout-wsp?state=0p50V7uYSGdDLdaIYqQhWeVvVZJrAVTRRYBOz9%2F2%2BG0%3D&reference=%2BE%2BVdJcpxwkmyNpozc0CYw%3D%3D&code=fwUE%2F%2FCB5LIdjAejIk0ZA%2F9zip8iaaGofIDYNDYtOAhQXbrY4nkGIzZWSr%2Bys7ZZVzvXA%2B3zIXjXtNFsKTVFlxGbVOWzgadXEINAdc96rpg%3D&sessionToken=eyJhbGciOiJIUzI1NiJ9.eyJub21icmUiOiJKRUFOIENBQkFOQSBIVUFZSFVBIiwiZW1haWwiOiJqZWFuZnJhbmNvY2FiYW5haDEyMzNAZ21haWwuY29tIiwicGVyc29uYV9jb2RpZ28iOjEzOTcyOSwiYXBwQ2xpSWQiOjIsInBlckdlbmVybyI6Ik0iLCJzdWIiOiJlbWFpbCIsImp0aSI6IjYyYzRmMmI3LWEzMDktNDViOS05ZWVlLWJhYjA2YTlkNDA1MyIsImlhdCI6MTczMTA0Njg5NCwiZXhwIjoxNzMxMDgyODk0fQ.iA2MtYP3H2m3WKPhAgK0puqcAydAVKZPYmiYxmVnJ3M&currentUnixTime=1731046931\"}";
			String urlObjetivo = "http://localhost:8085/lib/rs/recorter/shorten";
			URL url = new URL(urlObjetivo);
			HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setDoOutput(true);
            
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = inputJson.getBytes("utf-8");
                os.write(input, 0, input.length);
            }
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
			
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		System.out.println(response);
    }
    
    private void updateUserSession(String from, ConversationSession session) {
        session.updateLastActivity();
        userConversationState.put(from, session);
    }
    
    private ConversationSession getUserSessionFrom(String from) {
        return userConversationState.computeIfAbsent(from, k -> new ConversationSession(new ConcurrentHashMap<>()));
    }
    
    /* CONTROL DE ACTIVIDAD DE MENSAJES */
    

    private static class ConversationSession {
        Map<String, Object> state;
        Instant lastActivity;
        boolean conversationEnded;
        
        ConversationSession(Map<String, Object> state) {
            this.state = state;
            this.lastActivity = Instant.now();
            this.conversationEnded = false;
        }

        void endConversation() {
            this.conversationEnded = true; // Marcar que la conversación terminó
        }
        
        boolean isConversationEnded() {
            return this.conversationEnded;
        } 
        
        void updateLastActivity() {
            this.lastActivity = Instant.now();
        }

        boolean isExpired() {
            return Instant.now().isAfter(lastActivity.plusSeconds(SESSION_TIMEOUT_MINUTES));
        }
    }
    
    private void cleanExpiredSessions() {
        userConversationState.entrySet().removeIf(entry -> {
            ConversationSession session = entry.getValue();
            
            if (session.isExpired() && !session.isConversationEnded()) {
                sendSessionExpiredMessage(entry.getKey());
                Map<String, Object> conversationState = session.state;
                if (conversationState.containsKey("codeVenta")) {
                    String codeVenta = conversationState.get("codeVenta").toString();
                    eliminarVentaWsp(codeVenta);
                }
                session.endConversation();
                return true;
            }
            return session.isConversationEnded();
        });
        if (userConversationState.isEmpty()) {
            shutdown();
        }
    }

    public void shutdown() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(60, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
        }
    }
    
    private void sendSessionExpiredMessage(String to) {
        String message = "Tu sesión ha expirado debido a inactividad. Por favor, inicia una nueva conversación si necesitas ayuda.";
        sendMessage(to, message);
    }
    
    private void sendFueraDeServicio(String to, ConversationSession sesion) {
    	String message = "¡El servicio de citas se encuentra en mantenimiento 😥, pronto estaremos de vuelta 😓!";
        sendMessage(to, message);
    	userConversationState.remove(to);
    	sesion.endConversation();
    }
		
    private boolean isBotActive() throws SQLException {
    	Connection cnx = this.config.txIni();
    	System.out.println("CNX: " + cnx.getClientInfo());
    	RsCitasV1 citas = new RsCitasV1();
    	if(citas.consultarParam(cnx, "SYS_VALIDAR_APORT").equals("1")) {
    		return true;
    	}
    	
    	return false;
    }
    
    /* CONTENIDO DEL MENSAJE PARA ENVIAR AL USUARIO */
    
    public void bodyContentMessage(String type, JsonObject message, String from) {
    	ConversationSession session = getUserSessionFrom(from);
    	try {
    		 Map<String, Object> conversationState = session.state;
            System.out.println("Estado antes de procesar mensaje: " + conversationState);  
            if(type.equals("text")) {
                String userMessage = message.getJsonObject("text").getString("body");
                System.out.println("Mensaje Enviado: " + userMessage);                              
                Boolean acceptedDefault = (Boolean) conversationState.getOrDefault("accepted", false);
                if (acceptedDefault) {
                	
                    if (userMessage.trim().equalsIgnoreCase("retornar")) {
                        handlePreviousStep(from, conversationState);
                        return;
                    }
                	
                	String currentModule = (String) conversationState.getOrDefault("modulo", "");
                	switch(currentModule) {
                	case "reservar_cita":
                		processReservaCita(from, userMessage, conversationState);
                		break;
                	case "consulta_fecha":
                		processReservaCita(from, userMessage, conversationState);
                		break;
                	case "consulta_horarios":
                		processSubReservaFecha(from, userMessage, conversationState);
                		break;
                	case "sub_reserva_fecha":
                		processSubReservaFecha(from, userMessage, conversationState);
                		break;
                	case "vista_horarios":
                		break;
                	case "sub_reserva_horario":
                		processSubReservaHorario(from, userMessage, conversationState);
                		break;
                	case "sub_reserva_seguro":
                		processSubReservaSeguro(from, userMessage, conversationState);
                		break;
                	case "sub_reserva_especialidad":
                		processListEspecialidades(from, userMessage, conversationState);
                		break;
                	case "consulta_especialidad":
                		processListEspecialidades(from, userMessage, conversationState);
                		break;
                	case "citas_programadas":
                	case "historial_citas":
                		processHistorialCita(from, userMessage, conversationState);
                		break;
                	case "obtener_mes":
                		processObtenerCitas(from, userMessage, conversationState);
                		break;
                	case "registrar_otro_cliente":
                		processNuevoCliente(from, userMessage, conversationState);
                		break;
                	case "encargado":
                		proccessHablarEncargado(from, userMessage, conversationState);
                		break;
                	default:
                		processDocumentInput(from, userMessage, conversationState);
                		break;
                	}
                } else {
                    sendAcceptTermins(from);
                }
            }else if (type.equals("interactive")) {
                JsonObject interactive = message.getJsonObject("interactive");
                String typeInteractive = interactive.getString("type");
                
                if (typeInteractive.equals("button_reply")) {
                    String buttonId = interactive.getJsonObject("button_reply").getString("id");
                    switch(buttonId) {
                    case "accept_terms":
                        conversationState.put("accepted", true);
                        sendTypeDocumet(from);
                        break;
                    case "decline_terms":
                    	sendDeclinarTerminos(from, session);
                    	break;
                    case "doc_dni":
                    case "doc_ce":
                    case "doc_pasaporte":
                    	if(handleEmptyConversationIsFull(from, conversationState)) {
                    		processRegDocumento(from, interactive, conversationState);
                    	}
                        break;
                    case "registrar_cita_seguro":
                    	if(handleEmptyConversationIsFull(from, conversationState)) {
                        	sendRegistroCita(from, conversationState, session);
                    	}
                    	break;
                    case "registrar_cita":
                    	if(handleEmptyConversationIsFull(from, conversationState)) {
                    		sendBFRequerido(from);
                    	}
                    	break;
                    case "factura":
                    	if(handleEmptyConversationIsFull(from, conversationState)) {
                    		conversationState.put("tipoDocEmision", buttonId);
                    		sendDocTypeDocEmiBo(from, "factura");
                    		//sendFormatoNuevoCliente(from, conversationState);
                    	}
                    	break;
                    case "boleta":
                    	if(handleEmptyConversationIsFull(from, conversationState)) {
                    		conversationState.put("tipoDocEmision", buttonId);
                    		conversationState.put("otroCliente", false);
                        	sendDetallesBFAndOtroUsuario(from, conversationState);
                    	}
                    	break;
                    case "otro_cliente":
                    	if(handleEmptyConversationIsFull(from, conversationState)) {
                    		sendDocTypeDocEmiBo(from, "boleta");
                        	//sendFormatoNuevoCliente(from, conversationState);
                    	}
                    	break;
                    case "continuar_pago":
                    	if(handleEmptyConversationIsFull(from, conversationState)) {
                    		sendPagoLink(from, conversationState);
                    	}
                    	break;
                    case "retornar":
                    	if(handleEmptyConversationIsFull(from, conversationState)) {
                        	if(conversationState.get("codeVenta") != null) {
                        		String codeVenta = conversationState.get("codeVenta").toString();
                        		eliminarVentaWsp(codeVenta);
                        	}
                    		handlePreviousStep(from, conversationState);
                    	}
                    	break;
                    case "realizar_venta":
                    	if(handleEmptyConversationIsFull(from, conversationState)) {
                    		boolean pago = validarPago(from, conversationState, session);
                    		if(pago) {
                    			sendRegistroCita(from, conversationState, session);
                    		}
                    	}
                    	break;
                    case "terminar_sesion":
                    	if(conversationState.get("codeVenta") != null) {
                    		String codeVenta = conversationState.get("codeVenta").toString();
                    		eliminarVentaWsp(codeVenta);
                    	}
                    	sendTerminoDeSesion(from, session);
                    	break;
                    }
                }
                else if (typeInteractive.equals("list_reply")) {
                	String buttonId = interactive.getJsonObject("list_reply").getString("id");
                	switch (buttonId) {
                    case "reservar_cita":
                    	if(handleEmptyConversationIsFull(from, conversationState)) {
                            if(!isBotActive()) {
                            	sendFueraDeServicio(from, session);
                            	return;
                            }
                            conversationState.put("userDocumentType","");
                            processSendListaSede(from, buttonId, conversationState);
                        	//processSendListaEspecialidad(from, buttonId, conversationState);
                    	}
                    	break;
                    case "citas_programadas":
                    	if(handleEmptyConversationIsFull(from, conversationState)) {
                    		conversationState.put("userDocumentType","");
                    		conversationState.put("tipoCita","pagados");
                    		processHistorialCitas(from, buttonId, conversationState);
                    	}
                    	break;
                    case "historial_citas":
                    	if(handleEmptyConversationIsFull(from, conversationState)) {
                    		conversationState.put("userDocumentType","");
                    		conversationState.put("tipoCita","general");
                    		processHistorialCitas(from, buttonId, conversationState);
                    	}
                    	break;
                    case "info_horarios":
	                	if(handleEmptyConversationIsFull(from, conversationState)) {
	                		conversationState.put("userDocumentType","");
	                		processSendListaSede(from, buttonId, conversationState);
	                		//processSendListaEspecialidad(from, buttonId, conversationState);
	                	}
                    	break;
                    case "contactar_soporte":
	                	if(handleEmptyConversationIsFull(from, conversationState)) {
	                		conversationState.put("userDocumentType","");
	                		proccessEncargado(from, buttonId, conversationState);
	                	}
                    	break;
                    case "DNI":
                    case "RUC":
                    case "PASAPORTE":
                    case "CE":
	                	if(handleEmptyConversationIsFull(from, conversationState)) {
	                		conversationState.put("docEmisionTipoGeneral", buttonId);
	                		sendFormatoNuevoCliente(from, conversationState);
	                		//procces(from, buttonId, conversationState);
	                	}
                    	break;
					}
                }
            }
            System.out.println("Estado después de procesar mensaje: " + conversationState);
            if (userConversationState.containsKey(from)) {
                updateUserSession(from, session);
            }
    	}catch(Exception ex) {
    		ex.printStackTrace();
    	}
    }
    
    private boolean handleEmptyConversationIsFull(String from, Map<String, Object> conversationState) {
    	if(!conversationState.isEmpty()) {
    		return true;
    	}
		sendAcceptTermins(from);
		return false;
    }
    
    private void handlePreviousStep(String from, Map<String, Object> conversationState) {
        String currentModule = (String) conversationState.getOrDefault("modulo", "");
        String token = (String) conversationState.get("token");
        switch(currentModule) {
        	case "encargado":
        	case "sin_encargado":
	        case "citas_programadas":
	        case "historial_citas":
	        case "reservar_cita":
	        case "consulta_fecha":
	    		String nombrePersona = conversationState.get("perNombre1").toString() + " "
	    				+ obtenerPrimeraLetra(conversationState.get("perNombre2").toString()) + " "
	    				+ conversationState.get("perApePaterno").toString() + " " + obtenerPrimeraLetra(conversationState.get("perApeMaterno").toString());
	    		String nombre = capitalizeFirstLetter(nombrePersona);
	        	conversationState.put("modulo", "elegir_modulo");
	        	sendButtonsModulos(from, nombre);
	        	break;
            case "sub_reserva_horario":
            	conversationState.put("modulo", "sub_reserva_fecha");
                sendMessage(from, "🔁 Retornando a la selección de fecha.");
                sendListFechas(from, token, conversationState);
                break;
            case "vista_horarios":
            	conversationState.put("modulo", "consulta_horarios");
                sendMessage(from, "🔁 Retornando a la selección de fecha.");
                sendListFechas(from, token, conversationState);
                break;
            case "consulta_horarios":
            	conversationState.put("modulo", "consulta_especialidad");
            	sendMessage(from, "🔁 Retornando a la selección de especialidad.");
            	sendListEspecialidad(from, token, conversationState);
            	break;
            case "sub_reserva_especialidad":
            	conversationState.put("modulo", "reservar_cita");
                sendMessage(from, "🔁 Retornando a la selección de sede.");
    			sendListSedes(from, token, conversationState);
                break;
            case "consulta_especialidad":
            	conversationState.put("modulo", "consulta_fecha");
                sendMessage(from, "🔁 Retornando a la selección de especialidad.");
    			sendListSedes(from, token, conversationState);
                break;
            case "sub_reserva_fecha":
            	conversationState.put("modulo", "sub_reserva_especialidad");
                sendMessage(from, "🔁 Retornando a la selección de especialidad.");
    			sendListEspecialidad(from, token, conversationState);
                break;
            case "sub_reserva_seguro":
            	conversationState.put("modulo", "sub_reserva_horario");
                sendMessage(from, "🔁 Retornando a la selección de horario.");
                sendListHorarios(from, token, conversationState);
                break;
            case "obtener_mes":
            	conversationState.put("modulo", "historial_citas");
                sendMessage(from, "🔁 Retornando a obtener año.");
    			String requestBody = "{\r\n"
        				+ "    \"messaging_product\": \"whatsapp\",\r\n"
        				+ "    \"recipient_type\": \"individual\",\r\n"
        				+ "    \"to\": \""+from+"\",\r\n"
        				+ "    \"type\": \"interactive\",\r\n"
        				+ "    \"interactive\": {\r\n"
        				+ "        \"type\": \"button\",\r\n"
        				+ "        \"body\": {\r\n"
        				+ "            \"text\": \"¡Excelente! 😊 Por favor, indícanos el año del cual te gustaría recibir tu historial. ¡Estamos aquí para ayudarte! (Ejm: 2024)\"\r\n"
        				+ "        },\r\n"
        				+ "        \"action\": {\r\n"
        				+ "            \"buttons\": [\r\n"
        				+ "                {\r\n"
        				+ "                    \"type\": \"reply\",\r\n"
        				+ "                    \"reply\": {\r\n"
        				+ "                        \"id\": \"retornar\",\r\n"
        				+ "                        \"title\": \"🔁 Retornar\"\r\n"
        				+ "                    }\r\n"
        				+ "                },\r\n"
        				+ "                {\r\n"
        				+ "                    \"type\": \"reply\",\r\n"
        				+ "                    \"reply\": {\r\n"
        				+ "                        \"id\": \"terminar_sesion\",\r\n"
        				+ "                        \"title\": \"🔚 Finalizar\"\r\n"
        				+ "                    }\r\n"
        				+ "                }\r\n"
        				+ "            ]\r\n"
        				+ "        }\r\n"
        				+ "    }\r\n"
        				+ "}";
    			sendHttpRequest(requestBody);
                break;
            case "obtener_citas_general":
            	conversationState.put("modulo", "obtener_mes");
                sendMessage(from, "🔁 Retornando a seleccionar mes.");
                sendListMeses(from, conversationState);
                break;
            default:
            	sendMessage(from, "No se puede volver más atrás.");
                break;
        }
    }
    
    private void processSendListaSede(String from, String buttonId ,Map<String, Object> conversationState) {
    	try {							
    		if ("reservar_cita".equals(buttonId) || "info_horarios".equals(buttonId)) {
    			System.out.println("MODULO ESPECIALIDAD:" + conversationState.get("modulo").toString());
    			if("info_horarios".equals(buttonId)) {
    				conversationState.put("modulo", "consulta_fecha");
    			}
    			else {    				
    				conversationState.put("modulo", "reservar_cita");
    			}
    			String token = (String) conversationState.get("token");
    			sendListSedes(from, token, conversationState);
    		}
		} catch (Exception e) {
			e.printStackTrace();
			sendMessage(from, "❌ Error al enviar la lista de sedes. Por favor, intenta de nuevo.");
		}
    }
    
    /*private void processSendListaEspecialidad(String from, String buttonId ,Map<String, Object> conversationState) {
    	try {							
    		if ("reservar_cita".equals(buttonId) || "info_horarios".equals(buttonId)) {
    			System.out.println("MODULO ESPECIALIDAD:" + conversationState.get("modulo").toString());
    			if("info_horarios".equals(buttonId)) {
    				conversationState.put("modulo", "consulta_fecha");
    			}
    			else {    				
    				conversationState.put("modulo", "reservar_cita");
    			}
    			String token = (String) conversationState.get("token");
    			sendListEspecialidad(from, token, conversationState);
    		}
		} catch (Exception e) {
			e.printStackTrace();
			sendMessage(from, "❌ Error al enviar la lista de especialidades. Por favor, intenta de nuevo.");
		}
    }*/
    
    private void processRegDocumento(String from, JsonObject interactive ,Map<String, Object> conversationState) {
    	try {
            String tipoDocumento = interactive.getJsonObject("button_reply").getString("title").toUpperCase();
            conversationState.put("userDocumentType", tipoDocumento);
            String mensaje = "*¡Perfecto!* 🎉\\n\\n"
                    + "Ahora, por favor, *ingresa tu número de " + tipoDocumento + "* para continuar.\\n\\n"
                    + "🔢 Asegúrate de que sea el número correcto y completo.\\n\\n"
                    + "¡Gracias!";
            sendMessage(from, mensaje);
		} catch (Exception e) {
            e.printStackTrace();
            sendMessage(from, "❌ Error al procesar tu documento. Por favor, intenta de nuevo.");
		}

    }
    
    
    private void processReservaCita(String from, String userMessage, Map<String, Object> conversationState) {
        try {
            int opcion = Integer.parseInt(userMessage) - 1;
            List<Map<String, Object>> lstSedes = (List<Map<String, Object>>) conversationState.get("lstSedes");
            if (lstSedes != null && opcion >= 0 && opcion < lstSedes.size()) {
                Map<String, Object> mapSedes = (Map<String, Object>) lstSedes.get(opcion).get(userMessage);
                conversationState.put("sede", mapSedes);
    			if(conversationState.get("modulo").toString().equals("consulta_fecha")) {
    				conversationState.put("modulo", "consulta_especialidad");
    			}
    			else {    				
    				conversationState.put("modulo", "sub_reserva_especialidad");
    			}
    			System.out.println("MODULO RESERVA CITA:" + conversationState.get("modulo").toString());
                String token = (String) conversationState.get("token");
                sendListEspecialidad(from, token, conversationState);
            } else {
                sendMessage(from, "❌ Opción no válida. Por favor, selecciona una opción de la lista.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendMessage(from, "❌ Error al procesar tu selección. Por favor, intenta de nuevo.");
        }
    }
    
    private void processListEspecialidades(String from, String userMessage, Map<String, Object> conversationState) {
        try {
            int opcion = Integer.parseInt(userMessage) - 1;
            List<Map<String, Object>> lstEsp = (List<Map<String, Object>>) conversationState.get("lstEspecialidades");
            if (lstEsp != null && opcion >= 0 && opcion < lstEsp.size()) {
                Map<String, Object> mapEspecialidad = (Map<String, Object>) lstEsp.get(opcion).get(userMessage);
                conversationState.put("especialidad", mapEspecialidad);
    			if(conversationState.get("modulo").toString().equals("consulta_especialidad")) {
    				conversationState.put("modulo", "consulta_horarios");
    			}
    			else {    				
    				conversationState.put("modulo", "sub_reserva_fecha");
    			}
    			System.out.println("MODULO RESERVA ESPECIALIDAD:" + conversationState.get("modulo").toString());
                String token = (String) conversationState.get("token");
                sendListFechas(from, token, conversationState);
            } else {
                sendMessage(from, "❌ Opción no válida. Por favor, selecciona una opción de la lista.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendMessage(from, "❌ Error al procesar tu selección. Por favor, intenta de nuevo.");
        }
    }
    
    private void processSubReservaFecha(String from, String userMessage, Map<String, Object> conversationState) {
        try {
            int opcion = Integer.parseInt(userMessage) - 1;
            List<Map<String, Object>> lstEspFecha = (List<Map<String, Object>>) conversationState.get("especialidadesFechas");
            if (lstEspFecha != null && opcion >= 0 && opcion < lstEspFecha.size()) {        	
            	Map<String, Object> mapEspecialidadFecha = (Map<String, Object>) lstEspFecha.get(opcion).get(userMessage);
            	conversationState.put("especialidad_fecha", mapEspecialidadFecha);
            	String token = (String) conversationState.get("token");
    			if(conversationState.get("modulo").toString().equals("consulta_horarios")) {
    				conversationState.put("modulo", "vista_horarios");
    				sendListHorariosVista(from, token, conversationState);
    			}
    			else {    				
    				conversationState.put("modulo", "sub_reserva_horario");
    				sendListHorarios(from, token, conversationState);
    			}
    			System.out.println("MODULO RESERVA HORARIO:" + conversationState.get("modulo").toString());
            }else {
            	sendMessage(from, "❌ Opción no válida. Por favor, selecciona una opción de la lista.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendMessage(from, "❌ Error al procesar la fecha seleccionada. Por favor, intenta de nuevo.");
        }
    }
    
    private void processSubReservaHorario(String from, String userMessage, Map<String, Object> conversationState) {
        try {
            int opcion = Integer.parseInt(userMessage) - 1;
            List<Map<String, Object>> lstEspHorario = (List<Map<String, Object>>) conversationState.get("lstHorarios");
            if (lstEspHorario != null && opcion >= 0 && opcion < lstEspHorario.size()) {           	
            	Map<String, Object> mapEspecialidadHorario = (Map<String, Object>) lstEspHorario.get(opcion).get(userMessage);
            	conversationState.put("especialidad_horario", mapEspecialidadHorario);
            	String nroDoc = (String) conversationState.get("nroDocumento");
            	Integer inDocumento = (Integer) conversationState.get("tipoDocumento");
            	String token = (String) conversationState.get("token");
            	conversationState.put("modulo", "sub_reserva_seguro"); 
            	//Registrar Reserva
            	Map<String, Object> especialidad = (Map<String, Object>) conversationState.get("especialidad");
            	Map<String, Object> especialidadFecha = (Map<String, Object>) conversationState.get("especialidad_fecha");
            	Map<String, Object> especialidadHorario = (Map<String, Object>) conversationState.get("especialidad_horario");
            	String precio = "36.0";/*conversationState.get("tarifaConsulta").toString();*/
            	//String token = conversationState.get("token").toString();
            	Integer pacienteCod = Integer.valueOf(conversationState.get("pacienteCod").toString());
            	String producto = especialidadFecha.get("descripcionEsp").toString().replace("\"", "");
            	Integer codEsp = Integer.valueOf(especialidad.get("codEsp").toString());
            	String especialidadHorarioElegido = especialidadHorario.get("horario").toString();
            	Integer codProf = Integer.valueOf(especialidadHorario.get("codProf").toString());
            	Integer codHorario = Integer.valueOf(especialidadHorario.get("codHora").toString());
            	String fecha = especialidadFecha.get("fechaDispProf").toString().replace("Z", "");
        		fecha = fecha.replace("\"", "");
            	String fechaHoraString = fecha + " " + especialidadHorarioElegido;
                LocalDateTime fechaHora = LocalDateTime.parse(fechaHoraString, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                ZoneId zonaHoraria = ZoneId.of("America/Lima");
                ZonedDateTime fechaHoraZoned = fechaHora.atZone(zonaHoraria);
                Timestamp timestampCita = Timestamp.valueOf(fechaHoraZoned.toLocalDateTime());
            	UUID uuid = UUID.randomUUID();
            	String id = generarSHA256(uuid.toString());
            	
            	String hora = especialidadHorario.get("horario").toString();
            	String fechaForm = especialidadFecha.get("fechaDispProf").toString().replace("Z", "");
            	fechaForm = fechaForm.replace("\"", "");
            	String fechaProgramada = String.format("%sT%s:00.0Z", fechaForm, hora);
            	
            	Map<String, Object> validacionCita = validarCitaRegistro(fechaProgramada, codProf, codHorario, pacienteCod);
            	if(validacionCita != null) {
            		Boolean success = (Boolean) validacionCita.get("success");
            		if(Boolean.FALSE.equals(success)) {
            			String motivo = (String) validacionCita.get("message");
            	        String requestBody = "{\r\n"
            	        		+ "    \"messaging_product\": \"whatsapp\",\r\n"
            	        		+ "    \"recipient_type\": \"individual\",\r\n"
            	        		+ "    \"to\": \""+ from +"\",\r\n"
            	        		+ "    \"type\": \"interactive\",\r\n"
            	        		+ "    \"interactive\": {\r\n"
            	        		+ "        \"type\": \"button\",\r\n"
            	        		+ "        \"body\": {\r\n"
            	        		+ "            \"text\": \""+ motivo +"\"\r\n"
            	        		+ "        },\r\n"
            	        		+ "        \"action\": {\r\n"
            	        		+ "            \"buttons\": [\r\n"
            	        		+ "                {\r\n"
            	        		+ "                    \"type\": \"reply\",\r\n"
            	        		+ "                    \"reply\": {\r\n"
            	        		+ "                        \"id\": \"retornar\",\r\n"
            	        		+ "                        \"title\": \"🔁 Retornar\"\r\n"
            	        		+ "                    }\r\n"
            	        		+ "                },\r\n"
            	        		+ "                {\r\n"
            	        		+ "                    \"type\": \"reply\",\r\n"
            	        		+ "                    \"reply\": {\r\n"
            	        		+ "                        \"id\": \"terminar_sesion\",\r\n"
            	        		+ "                        \"title\": \"🔚 Finalizar\"\r\n"
            	        		+ "                    }\r\n"
            	        		+ "                }\r\n"
            	        		+ "            ]\r\n"
            	        		+ "        }\r\n"
            	        		+ "    }\r\n"
            	        		+ "}";
            	        sendHttpRequest(requestBody);
            			return;
            		}
            		
                	int codVenta = registrarPagoLink(codProf, codEsp, pacienteCod, codHorario, timestampCita, producto, Double.valueOf(precio), id);
                	if(codVenta == 0) {
                		sendMessage(from, "❌ Húbo un error al generar la venta");
                		return;
                	}
            		
            	}
            	conversationState.put("codeVenta", id);
            	//Informacion
            	
            	        	
            	sendSeguros(from, token, COD_APP_CITAS, nroDoc, inDocumento, conversationState);
            }else {
            	sendMessage(from, "❌ Opción no válida. Por favor, selecciona una opción de la lista.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendMessage(from, "❌ Error al procesar el horario seleccionado. Por favor, intenta de nuevo.");
        }
    }
    
    private void processObtenerCitas(String from, String userMessage, Map<String, Object> conversationState) {
        try {
            int opcion = Integer.parseInt(userMessage) - 1;
            List<Map<String, Object>> lstMeses = (List<Map<String, Object>>) conversationState.get("lstMeses");
            if (lstMeses != null && opcion >= 0 && opcion < lstMeses.size()) {           	
            	Map<String, Object> mapMes = (Map<String, Object>) lstMeses.get(opcion).get(userMessage);
            	conversationState.put("mesSeleccionado", mapMes);
            	conversationState.put("modulo", "obtener_citas_general");
            	Integer codPersona = Integer.valueOf(conversationState.get("codPersona").toString());
            	String mes = (String) mapMes.get("numero");
            	String token = (String) conversationState.get("token");
            	String year = (String) conversationState.get("year");
            	String tipoHistorial = (String) conversationState.get("tipoCita");
            	sendCitas(from, codPersona, token, mes, year, tipoHistorial, conversationState);
            }else {
            	sendMessage(from, "❌ Opción no válida. Por favor, selecciona una opción de la lista.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendMessage(from, "❌ Error al procesar el mes seleccionado. Por favor, intenta de nuevo.");
        }
    }
    
    private void processSubReservaSeguro(String from, String userMessage, Map<String, Object> conversationState) {
        try {
            int opcion = Integer.parseInt(userMessage) - 1;
            List<Map<String, Object>> lstSeguros = (List<Map<String, Object>>) conversationState.get("lstSeguros");
            if (lstSeguros != null && opcion >= 0 && opcion < lstSeguros.size()) {             	
            	Map<String, Object> mapSeguro = (Map<String, Object>) lstSeguros.get(opcion).get(userMessage);
            	conversationState.put("especialidad_seguro", mapSeguro);
            	String token = (String) conversationState.get("token");
            	sendInformacionCita(from, token, conversationState);
            }
            else {
            	sendMessage(from, "❌ Opción no válida. Por favor, selecciona una opción de la lista.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendMessage(from, "❌ Error al procesar el seguro seleccionado. Por favor, intenta de nuevo.");
        }
    }
    
    
    private void processHistorialCitas(String from, String buttonId ,Map<String, Object> conversationState) {
    	try {							
    		if ("historial_citas".equals(buttonId) || "citas_programadas".equals(buttonId)) {
    			conversationState.put("modulo", "historial_citas");
    			String requestBody = "{\r\n"
        				+ "    \"messaging_product\": \"whatsapp\",\r\n"
        				+ "    \"recipient_type\": \"individual\",\r\n"
        				+ "    \"to\": \""+from+"\",\r\n"
        				+ "    \"type\": \"interactive\",\r\n"
        				+ "    \"interactive\": {\r\n"
        				+ "        \"type\": \"button\",\r\n"
        				+ "        \"body\": {\r\n"
        				+ "            \"text\": \"¡Excelente! 😊 Por favor, indícanos el año del cual te gustaría recibir tu historial. ¡Estamos aquí para ayudarte! (Ejm: 2024)\"\r\n"
        				+ "        },\r\n"
        				+ "        \"action\": {\r\n"
        				+ "            \"buttons\": [\r\n"
        				+ "                {\r\n"
        				+ "                    \"type\": \"reply\",\r\n"
        				+ "                    \"reply\": {\r\n"
        				+ "                        \"id\": \"retornar\",\r\n"
        				+ "                        \"title\": \"🔁 Retornar\"\r\n"
        				+ "                    }\r\n"
        				+ "                },\r\n"
        				+ "                {\r\n"
        				+ "                    \"type\": \"reply\",\r\n"
        				+ "                    \"reply\": {\r\n"
        				+ "                        \"id\": \"terminar_sesion\",\r\n"
        				+ "                        \"title\": \"🔚 Finalizar\"\r\n"
        				+ "                    }\r\n"
        				+ "                }\r\n"
        				+ "            ]\r\n"
        				+ "        }\r\n"
        				+ "    }\r\n"
        				+ "}";
    			sendHttpRequest(requestBody);
    		}
		} catch (Exception e) {
			e.printStackTrace();
			sendMessage(from, "❌ Error al enviar el mensaje. Por favor, intenta de nuevo.");
		}
    }
    
    private void processHistorialCita(String from, String userMessage ,Map<String, Object> conversationState) {
    	try {							
    		if (userMessage.matches("\\b(201[0-9]|202[0-4])\\b")) {
    			conversationState.put("year", userMessage);
    			conversationState.put("modulo", "obtener_mes");
    			sendListMeses(from, conversationState);
    		}
		} catch (Exception e) {
			e.printStackTrace();
			sendMessage(from, "❌ Error al enviar los meses. Por favor, intenta de nuevo.");
		}
    }
    
    private void processDocumentInput(String from, String userMessage, Map<String, Object> conversationState) {
        String tipoDocumento = (String) conversationState.getOrDefault("userDocumentType", "");
        if (!tipoDocumento.isEmpty()) {
        	System.out.println("PROCESO DE DOCUMENTO");
            if (userMessage.matches("\\d+") || ("PASAPORTE".equalsIgnoreCase(tipoDocumento) && userMessage.matches("[A-Z]\\d+"))) {
                int longitud = userMessage.trim().length();                     
                int InDocumento = 0;
                if (tipoDocumento.contains("DNI") && longitud == 8) {
                    InDocumento = 1;
                } else if (tipoDocumento.contains("PASAPORTE")) {
                    InDocumento = 7;
                } else if (tipoDocumento.contains("C.E.")) {
                    InDocumento = 4;
                } else {
                    sendMessage(from, "❌ Longitud incorrecta para " + tipoDocumento + ". Por favor, ingresa el número correcto.");
                }
                
                if (InDocumento != 0) {
                    String mensaje = "*Estamos validando tus datos...* 🔍\\r\\n"
                            + "\\r\\n"
                            + "Por favor, espera un momento mientras procesamos la información. ⏳\\r\\n"
                            + "\\r\\n"
                            + "Te notificaremos en breve. ¡Gracias por tu paciencia!";
                    sendMessage(from, mensaje);
                    try {                           	
                    	Map<String, Object> mapDatosPersona = wspAutenticacion(userMessage, InDocumento, COD_APP_CITAS, from);
                    	System.out.println(mapDatosPersona);
                    	if (mapDatosPersona.get("excepcion") != null && mapDatosPersona.get("excepcion").toString().equals("null")) {
                    		mensaje = "❌ ¡No se púdo validar tu número de documento, intentalo más tarde!";
                    		sendMessage(from, mensaje);
                    	} else {
                    		Map<String, Object> mapDatosInfoPersona = (Map<String, Object>) mapDatosPersona.get("personaInfo");
                    		String nombrePersona = mapDatosInfoPersona.get("perNombre1").toString() + " "
                    				+ obtenerPrimeraLetra(mapDatosInfoPersona.get("perNombre2").toString()) + " "
                    				+ mapDatosInfoPersona.get("perApePaterno").toString() + " " + obtenerPrimeraLetra(mapDatosInfoPersona.get("perApeMaterno").toString());
                    		String nombre = capitalizeFirstLetter(nombrePersona);
                    				
                    				/*"*¡Validación exitosa!* ✅\\r\\n"
                    				+ "\\r\\n"
                    				+ "¡Hola *" + capitalizeFirstLetter(nombrePersona)+ "*! 👋\\r\\n"
                    				+ "\\r\\n"
                    				+ "Ahora puedes continuar utilizando nuestros servicios. ¡Gracias por confiar en nosotros! 😊\\n\\n"
                    				+ "\\r\\n"
                    				+ "Elige una opción para continuar 👇";*/
                    				
                    		conversationState.put("token", mapDatosPersona.get("token").toString());
                    		conversationState.put("perNombre1", mapDatosInfoPersona.get("perNombre1").toString());
                    		conversationState.put("perNombre2", mapDatosInfoPersona.get("perNombre2").toString());
                    		conversationState.put("perApePaterno", mapDatosInfoPersona.get("perApePaterno").toString());
                    		conversationState.put("perApeMaterno", mapDatosInfoPersona.get("perApeMaterno").toString());
                    		conversationState.put("codPersona", mapDatosInfoPersona.get("perCod").toString());
                    		conversationState.put("nroDocumento", mapDatosInfoPersona.get("nroDocumento").toString());                  
                    		conversationState.put("pacienteCod", mapDatosInfoPersona.get("pacienteCod").toString());                  
                    		conversationState.put("tipoDocumento", InDocumento);
                    		conversationState.put("modulo", "elegir_modulo");
                    		sendButtonsModulos(from, nombre);
                    	}
                    }
                    catch(Exception ex) {
                    	ex.printStackTrace();
                    	sendMessage(from, "❌ ¡El documento ingresado no se encuentra registrado en el servicio o no se pudo consultar la información, contactate con el area de soporte!");
                    }
                }
            } else {
                sendMessage(from, "❌ ¡Ingresa correctamente tu número de documento!");
            }
        } else {
            sendMessage(from, "❌ Por favor, selecciona primero el tipo de documento.");
        }
    }
   
    private void processNuevoCliente(String from, String userMessage, Map<String, Object> conversationState) {
    	String regex = "^\\d+$";
    	String tipoDocumento = conversationState.get("docEmisionTipoGeneral").toString();
    	String token = conversationState.get("token").toString();
    	Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(userMessage);
        if(matcher.find()){
            String numeroDocumento = userMessage;
            String tipoDocEmision = conversationState.get("tipoDocEmision").toString();
            Set<String> documentosNoPermitidos = new HashSet<>(Arrays.asList("DNI", "CE", "PASAPORTE"));
            if(tipoDocEmision.equals("factura") && documentosNoPermitidos.contains(tipoDocumento)) {
            	sendMessage(from, "❌ No se puede emitir una factura con "+ tipoDocumento +".");
            	return;
            }
            if (!validarDocumento(tipoDocumento, numeroDocumento)) {
                sendMessage(from, "❌ El tipo y número de documento no son equivalentes.");
                return;
            }
            
            String inputJson = "";
            String response = "";
            JsonReader jsonReader = null;
            JsonObject jsonObject = null;
    		String cliente = "";
    		if(tipoDocumento.equals("RUC")) {
    			
        		try {
        			URL url = new URL(ConstantsCitas.ENDPOINT_CITAS + "obtenerEmpresaSunat?nroRuc=" + numeroDocumento);
        			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        			conn.setRequestMethod("GET");
        			conn.setRequestProperty("Authorization", token);
        			conn.setRequestProperty("Content-Type", "application/json");
        			conn.setConnectTimeout(30000);
        			conn.setReadTimeout(30000);
        			int responseCode = conn.getResponseCode();
        			if (responseCode == HttpURLConnection.HTTP_OK) {
        				System.out.println("Datos obtenidos");
        				try (BufferedReader br = new BufferedReader(
        						new InputStreamReader(conn.getInputStream(), "utf-8"))) {
        					StringBuilder responseBuilder = new StringBuilder();
        					String responseLine;
        					while ((responseLine = br.readLine()) != null) {
        						responseBuilder.append(responseLine.trim());
        					}
        					response = responseBuilder.toString();
        				}
        			} else {
        				System.out.println(url);
        				System.out.println("Error al obtener los datos");
        			}
        			
        			
        		} catch (Exception e) {
        			e.printStackTrace();
        		}
        		System.out.println("RESPONSE OBTENER CODIGO EMPRESA: " + response);
        		jsonReader = Json.createReader(new StringReader(response));
        		jsonObject = jsonReader.readObject();
    			
        		String razonSocial = jsonObject.getString("razonSocial");
        		String estado = jsonObject.getString("estado");
        		cliente = razonSocial;
        		if(!estado.equals("ACTIVO")) {
        			sendMessage(from, "❌ La empresa no se encuentra activa o no esta registrada.");
        			return;
        		}
        		
        		String direccion = jsonObject.getString("direccion");
        		String ubigeo = jsonObject.getString("ubigeo");
        		String nombreComercial = jsonObject.getString("nombreComercial");
	      	  	  try {
	  	    		inputJson = String.format("{\"direccionEmpresa\":\"%s\",\"nombreEmpresa\":\"%s\",\"nroRuc\":\"%s\",\"ubigeoEmpresa\":\"%s\"}",
	  	    				direccion, nombreComercial, numeroDocumento, ubigeo);
	  			  URL url = new URL(ConstantsCitas.ENDPOINT_CITAS + "registrarEmpresa");
	  	          HttpURLConnection connection = (HttpURLConnection) url.openConnection();
	  	          connection.setRequestMethod("POST");
	  	          connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
	  	          connection.addRequestProperty("Authorization", token);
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
		  		  }
	      	  	conversationState.put("tipoDocCliente", 6);
    		}
    		else {
	      	  	  Integer tipoDoc = 0;
	      	  	  Integer tipoDocSiteds = 0;
	      	  	  switch(tipoDocumento) {
	      	  	  case "DNI":
	      	  		  tipoDoc = 1;
	      	  		tipoDocSiteds = 1;
	      	  		  break;
	      	  	  case "CE":
	      	  		  tipoDoc = 4;
	      	  		tipoDocSiteds = 2;
	      	  		  break;
	      	  	  case "PASAPORTE":
	      	  		  tipoDoc = 7;
	      	  		tipoDocSiteds = 3;
	      	  		  break;
	      	  		  
	      	  	  }
    			response = obtenerDatosSited(numeroDocumento, tipoDocSiteds);
    			System.out.println("RESPONSE SITEDS: " + response);
        		jsonReader = Json.createReader(new StringReader(response));
        		jsonObject = jsonReader.readObject();
        		String noPersona = jsonObject.getString("noPersona");
	  	        String[] nombres = extraerNombres(noPersona);
	  	        String nombre1 = nombres[0];
	  	        String nombre2 = nombres[1];
        		String apellidoM = jsonObject.isNull("apMaterno") ? "" : jsonObject.getString("apMaterno");
        		String apellidoP = jsonObject.getString("apPaterno");
        		String direccion = jsonObject.isNull("deDistrito") ? "" : jsonObject.getString("deDistrito");
        		cliente = nombre1 + " " + obtenerPrimeraLetra(nombre2) + " " + apellidoP + " " +obtenerPrimeraLetra(apellidoM); 
	      	  	  try {
	  	    		inputJson = String.format("{\"perApMaterno\":\"%s\",\"perApPaterno\":\"%s\",\"perDireccion\":\"%s\",\"perEmail\":\"\",\"perNom1\":\"%s\",\"perNom2\":\"%s\",\"perNroDoc\":\"%s\",\"perTipoDoc\":%s,\"perGenero\":\"\",\"perNumCelular\":\"\",\"perFNacimiento\":null}",
	  	    				apellidoM, apellidoP, direccion, nombre1, nombre2, numeroDocumento, 1);
	  			  URL url = new URL(ConstantsCitas.ENDPOINT_CITAS + "registrarPersona");
	  	          HttpURLConnection connection = (HttpURLConnection) url.openConnection();
	  	          connection.setRequestMethod("POST");
	  	          connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
	  	          connection.addRequestProperty("Authorization", token);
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
		  		  }
	          	conversationState.put("tipoDocCliente", tipoDoc);
    			
    		}
    		jsonReader = Json.createReader(new StringReader(response));
    		jsonObject = jsonReader.readObject();
        	
    		if (jsonObject.containsKey("personCod") && (tipoDocumento.equals("DNI") || tipoDocumento.equals("CE") || tipoDocumento.equals("PASAPORTE"))) {
    		    Integer codCliente = jsonObject.getInt("personCod");
    		    conversationState.put("codCliente", codCliente);
    		} else if (jsonObject.containsKey("empresaCod") && tipoDocumento.equals("RUC")) {
    		    Integer codCliente = jsonObject.getInt("empresaCod");
    		    conversationState.put("codCliente", codCliente);
    		} else {
    		    sendMessage(from, "⚠️ ¡En caso de obtener este mensaje, enviar nuevamente el número de documento, si persiste el evnío contactate con un encargado!.");
    		    return;
    		}
    		conversationState.put("nroDocCliente", numeroDocumento);
        	conversationState.put("clienteNombre", cliente);        	
        	conversationState.put("otroCliente", true);
        	//conversationState.put("modulo", "");
        	sendDetallesBFAndOtroUsuario(from, conversationState);
        }
        else {
        	sendMessage(from, "❌ El formato de tipo y número de documento no son correctos.");
        }
    }
    
    private void proccessEncargado(String from, String userMessage, Map<String, Object> conversationState) {
    	try {
    		RsWs wsInstance = new RsWs();
    		if(!wsInstance.obtenerClientesActivos()) {
    			String requestBody = "{\r\n"
    					+ "    \"messaging_product\": \"whatsapp\",\r\n"
    					+ "    \"recipient_type\": \"individual\",\r\n"
    					+ "    \"to\": \""+from+"\",\r\n"
    					+ "    \"type\": \"interactive\",\r\n"
    					+ "    \"interactive\": {\r\n"
    					+ "        \"type\": \"button\",\r\n"
    					+ "        \"body\": {\r\n"
    					+ "            \"text\": \"¡En estos momentos no hay un encargado conectado para antenderte 😓, intentalo nuevamente más tarde 🙏!\"\r\n"
    					+ "        },\r\n"
    					+ "        \"action\": {\r\n"
    					+ "            \"buttons\": [\r\n"
    					+ "                {\r\n"
    					+ "                    \"type\": \"reply\",\r\n"
    					+ "                    \"reply\": {\r\n"
    					+ "                        \"id\": \"retornar\",\r\n"
    					+ "                        \"title\": \"🔁 Retornar\"\r\n"
    					+ "                    }\r\n"
    					+ "                },\r\n"
    					+ "                {\r\n"
    					+ "                    \"type\": \"reply\",\r\n"
    					+ "                    \"reply\": {\r\n"
    					+ "                        \"id\": \"terminar_sesion\",\r\n"
    					+ "                        \"title\": \"🔚 Finalizar\"\r\n"
    					+ "                    }\r\n"
    					+ "                }\r\n"
    					+ "            ]\r\n"
    					+ "        }\r\n"
    					+ "    }\r\n"
    					+ "}";
    			sendHttpRequest(requestBody);
                conversationState.put("modulo", "sin_encargado");
    			return;
    		}
			sendMessage(from, "¡Hola! 😊\\r\\n"
					+ "\\r\\n"
					+ "Gracias por ponerte en contacto con nosotros. Un encargado se comunicará contigo en breve. ¡Agradecemos tu paciencia! 📲✨");
			
    		String nombrePersona = conversationState.get("perNombre1").toString() + " "
    				+ conversationState.get("perNombre2").toString() + " "
    				+ conversationState.get("perApePaterno").toString() + " " + conversationState.get("perApeMaterno").toString();
    		String nombre = capitalizeFirstLetter(nombrePersona);
            String recurso = "NEW_SESSION:¡Hola! Soy "+ nombre.toUpperCase() +", y quiero comunicarme contigo para resolver algunas dudas. ¿En qué momento podrías atenderme? 😁👍";
            wsInstance.handleIncomingWhatsAppMessage(from, recurso);
            conversationState.put("modulo", "encargado");
		} catch (Exception e) {
			e.printStackTrace();
		}
    }
    
    private void proccessHablarEncargado(String from, String userMessage, Map<String, Object> conversationState) {
    	try {			
    		RsWs wsInstance = new RsWs();
    		if(wsInstance.isConversationClosed(from)) {
    			String requestBody = "{\r\n"
    					+ "    \"messaging_product\": \"whatsapp\",\r\n"
    					+ "    \"recipient_type\": \"individual\",\r\n"
    					+ "    \"to\": \""+from+"\",\r\n"
    					+ "    \"type\": \"interactive\",\r\n"
    					+ "    \"interactive\": {\r\n"
    					+ "        \"type\": \"button\",\r\n"
    					+ "        \"body\": {\r\n"
    					+ "            \"text\": \"¡La sesión con el encargado ha finalizado! estas de vuelta con Sofia, puedes hacer lo siguiente 👇\"\r\n"
    					+ "        },\r\n"
    					+ "        \"action\": {\r\n"
    					+ "            \"buttons\": [\r\n"
    					+ "                {\r\n"
    					+ "                    \"type\": \"reply\",\r\n"
    					+ "                    \"reply\": {\r\n"
    					+ "                        \"id\": \"retornar\",\r\n"
    					+ "                        \"title\": \"🔁 Retornar\"\r\n"
    					+ "                    }\r\n"
    					+ "                },\r\n"
    					+ "                {\r\n"
    					+ "                    \"type\": \"reply\",\r\n"
    					+ "                    \"reply\": {\r\n"
    					+ "                        \"id\": \"terminar_sesion\",\r\n"
    					+ "                        \"title\": \"🔚 Finalizar\"\r\n"
    					+ "                    }\r\n"
    					+ "                }\r\n"
    					+ "            ]\r\n"
    					+ "        }\r\n"
    					+ "    }\r\n"
    					+ "}";
    			sendHttpRequest(requestBody);
    			return;
    		}
    		wsInstance.handleIncomingWhatsAppMessage(from, userMessage);
		} catch (Exception e) {
			e.printStackTrace();
		}
    }
    
    
    /* ENVIO DE BOTONES, TEXTOS, REGISTROS AL USUARIO*/
    
    public void sendPagoLink(String to, Map<String, Object> mapDatos ) {
    	Map<String, Object> especialidadFecha = (Map<String, Object>) mapDatos.get("especialidad_fecha");
    	Map<String, Object> especialidadHorario = (Map<String,Object>) mapDatos.get("especialidad_horario");
    	String codProfesional = especialidadHorario.get("codProf").toString();
    	String codHorario = especialidadHorario.get("codHora").toString();
    	String codPersona = mapDatos.get("codPersona").toString();
    	String hora = especialidadHorario.get("horario").toString();
    	String fecha = especialidadFecha.get("fechaDispProf").toString().replace("Z", "");
    	fecha = fecha.replace("\"", "");
    	String fechaProgramada = String.format("%sT%s:00.0", fecha, hora);
    	String nombres = mapDatos.get("perNombre1").toString() + " " + mapDatos.get("perNombre2").toString();
    	String apellidos = mapDatos.get("perApePaterno").toString() + " " + mapDatos.get("perApeMaterno").toString();
    	String precio = mapDatos.get("tarifaConsulta").toString();
    	String token = mapDatos.get("token").toString();
    	String producto = especialidadFecha.get("descripcionEsp").toString().replace("\"", "");
    	String id = mapDatos.get("codeVenta").toString();
    	String celular = extraerNumeroTelefonico(to);
    	long unixTimeSeconds = Instant.now().getEpochSecond();
    	String link =  ConstantsCitas.ENDPOINT_PAGOS + "?state="+ URLEncoder.encode(encrypt(producto)) + "&celular="+ URLEncoder.encode(encrypt(celular)) + "&apellidos="+ URLEncoder.encode(encrypt(apellidos)) + "&nombres="+ URLEncoder.encode(encrypt(nombres)) + "&reference="+ URLEncoder.encode(encrypt(precio)) +"&code=" + URLEncoder.encode(encrypt(id)) + "&codHorario=" + URLEncoder.encode(encrypt(codHorario)) + "&codProfesional=" + URLEncoder.encode(encrypt(codProfesional)) + "&codPaciente=" + URLEncoder.encode(encrypt(codPersona)) + "&fecha=" + URLEncoder.encode(encrypt(fechaProgramada)) + "&sessionToken=" + token + "&currentUnixTime=" + unixTimeSeconds;
    	link = obtenerUrlAcortada(link);
    	String requestBody = "{\r\n"
    			+ "    \"messaging_product\": \"whatsapp\",\r\n"
    			+ "    \"recipient_type\": \"individual\",\r\n"
    			+ "    \"to\": \""+ to +"\",\r\n"
    			+ "    \"type\": \"interactive\",\r\n"
    			+ "    \"interactive\": {\r\n"
    			+ "        \"type\": \"button\",\r\n"
    			+ "        \"body\": {\r\n"
    			+ "            \"text\": \"🤗 Se ha generado el siguiente link de pago: \\n\\n 👉 "+ link +"\\n\\nRealiza el pago y cuando termines presiona *Pago Realizado* procederemos a validar el pago y posteriormente a registrar la cita.\\n\\nTienes *10 minutos* para realizarlo de lo contrario procederemos a cerrar la conversación.👌\"\r\n"
    			+ "        },\r\n"
    			+ "        \"action\": {\r\n"
    			+ "            \"buttons\": [\r\n"
    			+ "                {\r\n"
    			+ "                    \"type\": \"reply\",\r\n"
    			+ "                    \"reply\": {\r\n"
    			+ "                        \"id\": \"realizar_venta\",\r\n"
    			+ "                        \"title\": \"✔️ Pago Realizado\"\r\n"
    			+ "                    }\r\n"
    			+ "                },\r\n"
    			+ "                {\r\n"
    			+ "                    \"type\": \"reply\",\r\n"
    			+ "                    \"reply\": {\r\n"
    			+ "                        \"id\": \"terminar_sesion\",\r\n"
    			+ "                        \"title\": \"❌ Cancelar\"\r\n"
    			+ "                    }\r\n"
    			+ "                }\r\n"
    			+ "            ]\r\n"
    			+ "        }\r\n"
    			+ "    }\r\n"
    			+ "}";
    	sendHttpRequest(requestBody);
    }
    
    public void sendRegistroCita(String to, Map<String, Object> mapDatos, ConversationSession sesion) {
    	sendMessage(to, "📅✨ ¡Estamos registrando tu cita! Por favor, espera un momento mientras procesamos la información. 🕒😊");
    	String token = (String) mapDatos.get("token");
    	String response = "";
    	//Map<String, Object> codpersona = (Map<String,Object>) mapDatos.get("codPersona");
    	Map<String, Object> seguro = (Map<String,Object>) mapDatos.get("especialidad_seguro");
    	Map<String, Object> especialidad = (Map<String,Object>) mapDatos.get("especialidad");
    	Map<String, Object> especialidadHorario = (Map<String,Object>) mapDatos.get("especialidad_horario");
    	Map<String, Object> especialidadFecha= (Map<String,Object>) mapDatos.get("especialidad_fecha");
		Map<String, Object> selectSede = (Map<String, Object>) mapDatos.get("sede");
		String  descripcionSede = selectSede.get("sedeDescripcion").toString();
		descripcionSede = descripcionSede.replace("\"", "");
		Integer codPlanSede = Integer.parseInt(selectSede.get("planNegocio").toString());
    	Integer codPlan = Integer.valueOf(seguro.get("codPlanNegocio").toString());
    	Integer codEspecialidad = Integer.valueOf(especialidad.get("codEsp").toString());
    	Integer codProfesional = Integer.valueOf(especialidadHorario.get("codProf").toString());
    	Integer codSeguro = 1;
    	Integer codPersona = Integer.valueOf(mapDatos.get("codPersona").toString());
    	Integer codAseguradora = Integer.valueOf(seguro.get("codAseguradora").toString());
    	Integer duracion = Integer.valueOf(especialidadHorario.get("duracionCita").toString());
    	String fecha = especialidadFecha.get("fechaDispProf").toString().replace("Z", "");
    	fecha = fecha.replace("\"", "");
    	String hora = especialidadHorario.get("horario").toString();
    	String fechaProgramada = String.format("%sT%s:00.0Z", fecha, hora);
    	Integer codHorario = Integer.valueOf(especialidadHorario.get("codHora").toString());
    	Double tarifario = Double.valueOf(mapDatos.get("tarifaConsulta").toString());
    	Integer turnoSeleccionado = Integer.valueOf(especialidadHorario.get("turno").toString());//FIXME
    	Integer tipoDocCliente = Integer.valueOf(mapDatos.get("tipoDocCliente").toString());
    	Integer codCliente = Integer.valueOf(mapDatos.get("codCliente").toString());
    	String documentoEmision = mapDatos.get("tipoDocEmision").toString().toUpperCase(); 
    	String informacionSeguro = null;
    	String informacionSeguroPersona = null;
    	String inputJson = "";
    	
    	String tokenVentaRealizada = null;

    	if (mapDatos.containsKey("tokenVentaRealizada")) { // Validar si existe la clave
    	    Object value = mapDatos.get("tokenVentaRealizada");
    	    if (value != null && !value.toString().isEmpty()) { // Validar si no es null o vacía
    	        tokenVentaRealizada = value.toString();
    	    }
    	}
		if(!codPlanSede.equals(1)) {
			codSeguro = 2;
		}
    	if(!codPlan.equals(1)) {
    		codSeguro = 2;
    		informacionSeguro = mapDatos.get("informacionObtenida").toString();
    		informacionSeguroPersona = mapDatos.get("informacionFormateada").toString();
    	}
	  	  try {
	  		  String newPost = "{\"codEspecialidad\":%s,\"codProfesional\":%s,\"codSeguro\":%s,\"codPaciente\":%s,\"tpPaciente\":%s,\"duracion\":%s,\"fechaProgramacion\":\"%s\",\"appClient\":%s,\"codHorario\":%s,\"informacionSeguro\":%s,\"informacionPersonaSeguro\":%s,\"precioCMedica\":%s,\"tipoDocCliente\":\"%s\",\"codCliente\":%s,\"emisionDocumento\":\"%s\",\"nroTurno\":%s,\"pagado\":%s,\"tokenVenta\":\"%s\",\"codPlanNegocio\":%s}"
	  		  		+ "";
	    		/*inputJson = String.format("{\"codEspecialidad\":%s,\"codProfesional\":%s,\"codSeguro\":%s,\"codPaciente\":%s,\"tpPaciente\":%s,\"duracion\":%s,\"fechaProgramacion\":\"%s\",\"appClient\":%s,\"codHorario\":%s,\"informacionSeguro\":%s,\"informacionPersonaSeguro\":%s,\"precioCMedica\":%s}",
	    				codEspecialidad, codProfesional, codSeguro, codPersona, codAseguradora, duracion, fechaProgramada, COD_APP_CITAS, codHorario, informacionSeguro, informacionSeguroPersona, tarifario);*/
	  		  inputJson = String.format(newPost, codEspecialidad, codProfesional, codSeguro, codPersona, codAseguradora, duracion, fechaProgramada, COD_APP_CITAS, codHorario, informacionSeguro, informacionSeguroPersona, tarifario, tipoDocCliente, codCliente, documentoEmision, turnoSeleccionado, true, tokenVentaRealizada, codPlanSede);
			  System.out.println(inputJson);
			  URL url = new URL(ConstantsCitas.ENDPOINT_CITAS + "guardar-cita");
	          HttpURLConnection connection = (HttpURLConnection) url.openConnection();
	          connection.setRequestMethod("POST");
	          connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
	          connection.addRequestProperty("Authorization", token);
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
			  //throw UtilResponse.rsException(Response.Status.BAD_REQUEST, "Error al registrar la cita");
		  }
	  	  
	  	 if(response.contains("success\":true")) {
	  		 sendMessage(to, "📝 ¡Cita registrada con éxito! 🎉\\r\\n"
	  		 		+ "Te esperamos en la fecha y hora acordadas. ⏰👨‍⚕️\\r\\n"
	  		 		+ "Si necesitas realizar algún cambio, no dudes en contactarnos. 📞");
	  		 
	    		Double precioIGV = Double.valueOf(mapDatos.get("tarifaConsulta").toString());
	    		String nombrePersona = mapDatos.get("perNombre1").toString() + " "
	    				+ obtenerPrimeraLetra(mapDatos.get("perNombre2").toString()) + " "
	    				+ mapDatos.get("perApePaterno").toString() + " " + obtenerPrimeraLetra(mapDatos.get("perApeMaterno").toString());
	    		String nombreProfesional = especialidadHorario.get("profNombre").toString();
	    		String nroDocumento = mapDatos.get("nroDocumento").toString();
	    		String especialidadHorarioElegido = especialidadHorario.get("horario").toString();
	    		String turnoPosible = especialidadHorario.get("turno").toString();
	    		String especialidadFechaElegido = especialidadFecha.get("fechaDispProf").toString().replace("Z", "");
	    		especialidadFechaElegido = especialidadFechaElegido.replace("\"", "");
	    		String especialidadElegida = especialidadFecha.get("descripcionEsp").toString().replace("\"", "");
	    		String seguroElegido = seguro.get("descripcionSeguro").toString();
	  		 
	  		 
	    		String informacionCita = "😄 ¡Genial, *"+ capitalizeFirstLetter(nombrePersona) +"*, este es un resúmen de tu cita!\\r\\n"
	    				+ "\\r\\n"
	    				+ "🩺 Especialidad: *"+ capitalizeFirstLetter(especialidadElegida) +"*\\r\\n"
	    				+ "📅 Fecha: *"+ formaterDate(especialidadFechaElegido) +"*\\r\\n"
	    				+ "🕒 Hora: *"+ formaterDatePMAM(especialidadHorarioElegido) +"*\\r\\n"
	    				+ "👨‍⚕️ Médico: *"+ capitalizeFirstLetter(nombreProfesional) +"*\\r\\n"
	    				+ "💬 Tipo de Consulta: *Presencial*\\r\\n"
    					+ "🏢 Sede: *"+ capitalizeFirstLetter(descripcionSede) +"*\\r\\n"
	    				+ "🆔 Documento: *"+ nroDocumento +"*\\r\\n"
	    				+ "🔢 Turno: *"+ turnoPosible +"*\\r\\n"
	    				+ "🏥 Seguro: *"+ seguroElegido +"*\\r\\n"
	    				+ "💲 Precio: *S/. "+ precioIGV +"*\\r\\n\\r\\n";
	    		sendMessage(to, informacionCita);

	  	 }else {
	  		 sendMessage(to, "⚠️ Lo sentimos, no pudimos registrar tu cita. 😕\\r\\n"
	  		 		+ "Por favor, intenta nuevamente más tarde o contáctanos para obtener ayuda. 📞\\r\\n"
	  		 		+ "¡Estamos aquí para asistirte! 😊");		 
	  	 }	 
	  	userConversationState.remove(to);
	  	sesion.endConversation();
    }

    public void sendTerminoDeSesion(String to, ConversationSession sesion) {
    	sendMessage(to, "💬 ¡Gracias por usar nuestro servicio! 🙌\\r\\n"
    			+ "Esperamos haber sido de ayuda. Si necesitas algo más, no dudes en escribirnos. ¡Te esperamos pronto! 😊\\r\\n"
    			+ "🌟 ¡Que tengas un excelente día! 🌟");
    	userConversationState.remove(to);
    	sesion.endConversation();
    }
    
    public void sendDeclinarTerminos(String to, ConversationSession sesion) {
    	sendMessage(to, "⚠️ ¡Ups! Parece que aún no has aceptado nuestros términos y condiciones. 📄\\r\\n"
    			+ "\\r\\n"
    			+ "✅ Por favor, revisa y acepta los términos para continuar. ¡Es un pequeño paso para seguir adelante! 🚀");
    	userConversationState.remove(to);
    	sesion.endConversation();
    }
    
    public void sendModuloProduccion(String to, ConversationSession sesion) {
    	sendMessage(to, "🛠️ Estamos trabajando duro para traerlo pronto. ¡Gracias por tu paciencia!");
    	userConversationState.remove(to);
    	sesion.endConversation();
    }
    
    public void sendListMeses(String to,  Map<String, Object> mapDatos) {
    	try {
    		String meses = "";
    		List<Map<String, Object>> lstMeses = new ArrayList<>();
    		for (int i = 1; i <= 12; i++) {
    		    Map<String, Object> mes = new HashMap<>();
    		    Map<String, Object> mesOption = new HashMap<>();
    		    mes.put("numero", String.format("%02d", i));
    		    mes.put("nombre", getNombreMes(i));
    		    meses += "*" + i + ".* " + getNombreMes(i) + "\\n";
    		    mesOption.put(String.valueOf(i), mes);
    		    lstMeses.add(mesOption);
    		}
    		mapDatos.put("lstMeses", lstMeses);
    		String requestBody = "{\r\n"
    				+ "    \"messaging_product\": \"whatsapp\",\r\n"
    				+ "    \"recipient_type\": \"individual\",\r\n"
    				+ "    \"to\": \""+ to +"\",\r\n"
    				+ "    \"type\": \"interactive\",\r\n"
    				+ "    \"interactive\": {\r\n"
    				+ "        \"type\": \"button\",\r\n"
    				+ "        \"body\": {\r\n"
    				+ "            \"text\": \"A continuación, te mostramos la *lista de meses*.\\n\\n"+ meses +"\\nPor favor, elige el mes del cual deseas obtener las citas registradas, escribe *retornar* para volver a digitar el año. 🗓️\"\r\n"
    				+ "        },\r\n"
    				+ "        \"action\": {\r\n"
    				+ "            \"buttons\": [\r\n"
    				+ "                {\r\n"
    				+ "                    \"type\": \"reply\",\r\n"
    				+ "                    \"reply\": {\r\n"
    				+ "                        \"id\": \"retornar\",\r\n"
    				+ "                        \"title\": \"🔁 Retornar\"\r\n"
    				+ "                    }\r\n"
    				+ "                },\r\n"
    				+ "                {\r\n"
    				+ "                    \"type\": \"reply\",\r\n"
    				+ "                    \"reply\": {\r\n"
    				+ "                        \"id\": \"terminar_sesion\",\r\n"
    				+ "                        \"title\": \"🔚 Finalizar\"\r\n"
    				+ "                    }\r\n"
    				+ "                }\r\n"
    				+ "            ]\r\n"
    				+ "        }\r\n"
    				+ "    }\r\n"
    				+ "}";
    		sendHttpRequest(requestBody);
		} catch (Exception e) {
			e.printStackTrace();
		}
    }
    
    public void sendCitas(String to, Integer codPersona, String token, String month, String year, String tipoHistorial,  Map<String, Object> mapDatos) {
    	try {	
    		String response = "";
    		String Url = "";
    		if(tipoHistorial.equals("general")) {
    			Url = ConstantsCitas.ENDPOINT_CITAS + "historialCitas?codPersona="+ codPersona +"&year="+ year + "&month=" + month;
    		}else {
    			Url = ConstantsCitas.ENDPOINT_CITAS + "historialCitas?codPersona="+ codPersona +"&year="+ year + "&month=" + month + "&codEstado=2";
    		}
    		try {
    			month = month.replace("\"", "");
    			year = year.replace("\"", "");
    			URL url = new URL(Url);
    			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
    			conn.setRequestMethod("GET");
    			conn.setRequestProperty("Authorization", token);
    			conn.setRequestProperty("Content-Type", "application/json");
    			conn.setConnectTimeout(30000);
    			conn.setReadTimeout(30000);
    			System.out.println(token);
    			int responseCode = conn.getResponseCode();
    			System.out.println(responseCode);
    			if (responseCode == HttpURLConnection.HTTP_OK) {
    				System.out.println("Datos obtenidos");
    				try (BufferedReader br = new BufferedReader(
    						new InputStreamReader(conn.getInputStream(), "utf-8"))) {
    					StringBuilder responseBuilder = new StringBuilder();
    					String responseLine;
    					while ((responseLine = br.readLine()) != null) {
    						responseBuilder.append(responseLine.trim());
    					}
    					response = responseBuilder.toString();
    				}
    			} else {
    				System.out.println(url);
    				System.out.println("Error al obtener los datos");
    			}
    			
    			
    		} catch (Exception e) {
    			e.printStackTrace();
    		}
    		
    		JsonReader jsonReader = Json.createReader(new StringReader(response));
    		JsonObject jsonObject = jsonReader.readObject();
    		JsonArray jsonArray = jsonObject.getJsonArray("listaDeCitas");
    		String requestBody = "";
    		if(jsonArray.size() > 0) {
    			String citas = "";
    			for (int i = 0; i < jsonArray.size() && i < 3; i++) {
					JsonObject jsonObjectArray = jsonArray.getJsonObject(i);
					System.out.println(jsonObjectArray);
					String[] fecha = jsonObjectArray.getString("cmediFechaCita").split("T");
					String estado = jsonObjectArray.getString("cmediEstado");
					String especialidad = jsonObjectArray.getString("cmediEspecialidad");
					Integer duracion = jsonObjectArray.getInt("cmediDuracion");
					String fechaFormateada = formatearFechaCita(fecha[0]);
	    			String icono = "";
	    			if(jsonObjectArray.getString("cmediProfGenero").equals("M")) {
	    				icono = "👨‍⚕️";
	    			}else {
	    				icono = "👩‍⚕️";
	    			}
					String medico = jsonObjectArray.getString("cmediProfGenero").equals("F") ? "Dra. " + jsonObjectArray.getString("cmediProfesional") : "Dr. " + jsonObjectArray.getString("cmediProfesional");
					citas += "╔═════════════════════════════╗\\n"
							+ "   🗓️ *Fecha: "+ fechaFormateada +"*\\n"
							+ "   🏥 *Especialidad: "+especialidad+"*\\n"
							+ "   "+icono +" *Especialista: "+ medico +"*\\n"
							+ "   🕐 *Horario: "+ fecha[1].split("Z")[0] +"*\\n"
							+ "   📊 *Estado: "+ estado +"*             \\n"
							+ "   ⏳ *Duración cita: "+ duracion +" min.*\\n"
							+ "╚═════════════════════════════╝\\n\\n";
				}
    			/*requestBody = "{\r\n"
        				+ "    \"messaging_product\": \"whatsapp\",    \r\n"
        				+ "    \"recipient_type\": \"individual\",\r\n"
        				+ "    \"to\": \"" + to +  "\",\r\n"
        				+ "    \"type\": \"text\",\r\n"
        				+ "    \"text\": {\r\n"
        				+ "        \"body\": \"A continuación, te mostramos tus ultimas *5 citas del mes*.\\n\\n"+ citas +" \\nSi deseas volver a los meses escribe *retornar*. ↩️\"\r\n"
        				+ "    }\r\n"
        				+ "}";*/
    			requestBody = "{\r\n"
        				+ "    \"messaging_product\": \"whatsapp\",\r\n"
        				+ "    \"recipient_type\": \"individual\",\r\n"
        				+ "    \"to\": \""+ to +"\",\r\n"
        				+ "    \"type\": \"interactive\",\r\n"
        				+ "    \"interactive\": {\r\n"
        				+ "        \"type\": \"button\",\r\n"
        				+ "        \"body\": {\r\n"
        				+ "            \"text\": \"A continuación, te mostramos tus *ultimas 3 citas del mes*.\\n\\n"+ citas + "\"\r\n"
        				+ "        },\r\n"
        				+ "        \"action\": {\r\n"
        				+ "            \"buttons\":[\r\n"
                		+ "                {\r\n"
                		+ "                    \"type\": \"reply\",\r\n"
                		+ "                    \"reply\": {\r\n"
                		+ "                        \"id\": \"retornar\",\r\n"
                		+ "                        \"title\": \"🔁 Retornar\"\r\n"
                		+ "                    }\r\n"
                		+ "                },\r\n"
                		+ "                {\r\n"
                		+ "                    \"type\": \"reply\",\r\n"
                		+ "                    \"reply\": {\r\n"
                		+ "                        \"id\": \"terminar_sesion\",\r\n"
                		+ "                        \"title\": \"🔚 Finalizar\"\r\n"
                		+ "                    }\r\n"
                		+ "                }\r\n"
                		+ "            ]\r\n"
        				+ "        }\r\n"
        				+ "    }\r\n"
        				+ "}";
    		}else {
    			/*requestBody = "{\r\n"
        				+ "    \"messaging_product\": \"whatsapp\",    \r\n"
        				+ "    \"recipient_type\": \"individual\",\r\n"
        				+ "    \"to\": \"" + to +  "\",\r\n"
        				+ "    \"type\": \"text\",\r\n"
        				+ "    \"text\": {\r\n"
        				+ "        \"body\": \"Lo sentimos, no hay citas disponibles para esta fecha. 😔 Si deseas consultar con otra escribe *retornar* ↩️\"\r\n"
        				+ "    }\r\n"
        				+ "}";
    			*/
    			requestBody = "{\r\n"
        				+ "    \"messaging_product\": \"whatsapp\",\r\n"
        				+ "    \"recipient_type\": \"individual\",\r\n"
        				+ "    \"to\": \""+ to +"\",\r\n"
        				+ "    \"type\": \"interactive\",\r\n"
        				+ "    \"interactive\": {\r\n"
        				+ "        \"type\": \"button\",\r\n"
        				+ "        \"body\": {\r\n"
        				+ "            \"text\": \"Lo sentimos, no hay citas disponibles para esta fecha. ☹️ Si deseas consultar presiona el botón *retornar* ↩️\"\r\n"
        				+ "        },\r\n"
        				+ "        \"action\": {\r\n"
        				+ "            \"buttons\": [\r\n"
        				+ "                {\r\n"
        				+ "                    \"type\": \"reply\",\r\n"
        				+ "                    \"reply\": {\r\n"
        				+ "                        \"id\": \"terminar_sesion\",\r\n"
        				+ "                        \"title\": \"Terminar\"\r\n"
        				+ "                    }\r\n"
        				+ "                }\r\n"
        				+ "            ]\r\n"
        				+ "        }\r\n"
        				+ "    }\r\n"
        				+ "}";
    		}
    		//mapDatos.put("lstMeses", lstMeses);
    		sendHttpRequest(requestBody);
		} catch (Exception e) {
			e.printStackTrace();
		}
    }
    
    public void sendInformacionCita(String to, String token, Map<String, Object> mapDatos) {
    	try {		
    		String response = "";
    		Map<String, Object> seguro = (Map<String, Object>) mapDatos.get("especialidad_seguro");
    		Map<String, Object> especialidad = (Map<String, Object>) mapDatos.get("especialidad");
    		Map<String, Object> especialidadHorario = (Map<String, Object>) mapDatos.get("especialidad_horario");
    		Map<String, Object> especialidadFecha = (Map<String, Object>) mapDatos.get("especialidad_fecha");
    		Map<String, Object> selectSede = (Map<String, Object>) mapDatos.get("sede");
    		String  descripcionSede = selectSede.get("sedeDescripcion").toString();
    		descripcionSede = descripcionSede.replace("\"", "");
    		Integer codPlanSede = Integer.parseInt(selectSede.get("planNegocio").toString());
    		double precioIGV = 0;
    		Integer codPlan = Integer.valueOf(seguro.get("codPlanNegocio").toString());
    		Integer codEsp = Integer.valueOf(especialidad.get("codEsp").toString());
    		String nombrePersona = mapDatos.get("perNombre1").toString() + " "
    				+ obtenerPrimeraLetra(mapDatos.get("perNombre2").toString()) + " "
    				+ mapDatos.get("perApePaterno").toString() + " " + obtenerPrimeraLetra(mapDatos.get("perApeMaterno").toString());
    		String nombreProfesional = especialidadHorario.get("profNombre").toString();
    		String nroDocumento = mapDatos.get("nroDocumento").toString();
    		String especialidadHorarioElegido = especialidadHorario.get("horario").toString();
    		String turnoPosible = especialidadHorario.get("turno").toString();
    		String especialidadFechaElegido = especialidadFecha.get("fechaDispProf").toString().replace("Z", "");
    		especialidadFechaElegido = especialidadFechaElegido.replace("\"", "");
    		String especialidadElegida = especialidadFecha.get("descripcionEsp").toString().replace("\"", "");
    		String seguroElegido = seguro.get("descripcionSeguro").toString();
    		
    		String URL = ConstantsCitas.ENDPOINT_CITAS + "obtenerPrecioEspecialidad?codPlan=" + codPlanSede + "&codEsp=" + codEsp + "&codOrg=" + codOrg;
    		mapDatos.put("informacionObtenida", "");
    		mapDatos.put("informacionFormateada", "");
    		try {
    			URL url = new URL(URL);
    			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
    			conn.setRequestMethod("GET");
    			conn.setRequestProperty("Authorization", token);
    			conn.setRequestProperty("Content-Type", "application/json");
    			conn.setConnectTimeout(30000);
    			conn.setReadTimeout(30000);
    			int responseCode = conn.getResponseCode();
    			if (responseCode == HttpURLConnection.HTTP_OK) {
    				System.out.println("Datos obtenidos");
    				try (BufferedReader br = new BufferedReader(
    						new InputStreamReader(conn.getInputStream(), "utf-8"))) {
    					StringBuilder responseBuilder = new StringBuilder();
    					String responseLine;
    					while ((responseLine = br.readLine()) != null) {
    						responseBuilder.append(responseLine.trim());
    					}
    					response = responseBuilder.toString();
    				}
    			} else {
    				System.out.println(url);
    				System.out.println("Error al obtener los datos");
    			}
    			
    			
    		} catch (Exception e) {
    			e.printStackTrace();
    		}
    		JsonReader jsonReader = Json.createReader(new StringReader(response));
    		JsonObject jsonObject = jsonReader.readObject();
    		double precio = jsonObject.getJsonNumber("precio").doubleValue();
    		precioIGV = (precio * 0.18) + precio;

    		if(codPlan.intValue() != 1) {
    			sendMessage(to, "📅✨ Por favor, espera un momento mientras obtenemos la información. 🕒😊");
    			Integer codAseguradora = Integer.valueOf(seguro.get("codAseguradora").toString());
    			Integer codPersona = Integer.valueOf(mapDatos.get("codPersona").toString());
    			URL = ConstantsCitas.ENDPOINT_CITAS + "obtenerDatosSitets?codAseguradora=" + codAseguradora + "&codPersona=" + codPersona;
        		try {
        			URL url = new URL(URL);
        			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        			conn.setRequestMethod("GET");
        			conn.setRequestProperty("Authorization", token);
        			conn.setRequestProperty("Content-Type", "application/json");
        			conn.setConnectTimeout(30000);
        			conn.setReadTimeout(30000);
        			int responseCode = conn.getResponseCode();
        			if (responseCode == HttpURLConnection.HTTP_OK) {
        				System.out.println("Datos obtenidos");
        				try (BufferedReader br = new BufferedReader(
        						new InputStreamReader(conn.getInputStream(), "utf-8"))) {
        					StringBuilder responseBuilder = new StringBuilder();
        					String responseLine;
        					while ((responseLine = br.readLine()) != null) {
        						responseBuilder.append(responseLine.trim());
        					}
        					response = responseBuilder.toString();
        				}
        			} else {
        				System.out.println(url);
        				System.out.println("Error al obtener los datos");
        			}
        			
        			
        		} catch (Exception e) {
        			e.printStackTrace();
        		}
        		
        		JsonReader jsonReaderSiteds = Json.createReader(new StringReader(response));
        		JsonObject jsonObjectSiteds = jsonReaderSiteds.readObject();
        		JsonObject jsonInfoObtenida = jsonObjectSiteds.getJsonObject("informacionObtenida");
        		JsonObject jsonInfoObtenidaFormateada = jsonObjectSiteds.getJsonObject("informacionFormateada");
        		mapDatos.put("informacionObtenida", jsonInfoObtenida);
        		mapDatos.put("informacionFormateada", jsonInfoObtenidaFormateada);
        		JsonArray detalleCoberturaArray = jsonInfoObtenida.getJsonArray("detalleCobertura");
        		JsonObject jsonInfoCobertura = detalleCoberturaArray.getJsonObject(0);
        		precioIGV = jsonInfoCobertura.getJsonNumber("deducible").doubleValue();
    		}
    		mapDatos.put("tarifaConsulta", precioIGV);
    		String informacionCita = "😄 ¡Genial, *"+ capitalizeFirstLetter(nombrePersona) +"*, estas a un paso de registrar tu cita!\\r\\n"
    				+ "\\r\\n"
    				+ "🩺 Especialidad: *"+ capitalizeFirstLetter(especialidadElegida) +"*\\r\\n"
    				+ "📅 Fecha: *"+ formaterDate(especialidadFechaElegido) +"*\\r\\n"
    				+ "🕒 Hora: *"+ formaterDatePMAM(especialidadHorarioElegido) +"*\\r\\n"
    				+ "👨‍⚕️ Médico: *"+ capitalizeFirstLetter(nombreProfesional) +"*\\r\\n"
    				+ "💬 Tipo de Consulta: *Presencial*\\r\\n"
    				+ "🏢 Sede: *"+ capitalizeFirstLetter(descripcionSede) +"*\\r\\n"
    				+ "🆔 Documento: *"+ nroDocumento +"*\\r\\n"
    				+ "🔢 Turno: *"+ turnoPosible +"*\\r\\n"
    				+ "🏥 Seguro: *"+ seguroElegido +"*\\r\\n"
    				+ "💲 Precio: *S/. "+ precioIGV +"*\\r\\n\\r\\n";
    		String proceso = "";
    		if(precioIGV > 0) {
    			informacionCita += "💳 Recuerda: La cita será confirmada una vez que realices el pago.";
    			proceso = "registrar_cita";
    		}else {
    			proceso = "registrar_cita_seguro";
    			mapDatos.put("tipoDocCliente",Integer.valueOf(mapDatos.get("tipoDocumento").toString()));
    			mapDatos.put("tipoDocEmision", "coberturado");
    			mapDatos.put("codCliente", Integer.valueOf(mapDatos.get("codPersona").toString()));
    		}
    		String requestBody = "{\r\n"
    				+ "    \"messaging_product\": \"whatsapp\",\r\n"
    				+ "    \"recipient_type\": \"individual\",\r\n"
    				+ "    \"to\": \""+ to +"\",\r\n"
    				+ "    \"type\": \"interactive\",\r\n"
    				+ "    \"interactive\": {\r\n"
    				+ "        \"type\": \"button\",\r\n"
    				+ "        \"body\": {\r\n"
    				+ "            \"text\": \""+ informacionCita +"\"\r\n"
    				+ "        },\r\n"
    				+ "        \"action\": {\r\n"
    				+ "            \"buttons\": [\r\n"
    				+ "                {\r\n"
    				+ "                    \"type\": \"reply\",\r\n"
    				+ "                    \"reply\": {\r\n"
    				+ "                        \"id\": \""+ proceso +"\",\r\n"
    				+ "                        \"title\": \"➡️ Continuar\"\r\n"
    				+ "                    }\r\n"
    				+ "                },\r\n"
    				+ "                {\r\n"
    				+ "                    \"type\": \"reply\",\r\n"
    				+ "                    \"reply\": {\r\n"
    				+ "                        \"id\": \"terminar_sesion\",\r\n"
    				+ "                        \"title\": \"❌ Cancelar\"\r\n"
    				+ "                    }\r\n"
    				+ "                }\r\n"
    				+ "            ]\r\n"
    				+ "        }\r\n"
    				+ "    }\r\n"
    				+ "}";
    		sendHttpRequest(requestBody);
		} catch (Exception e) {
			e.printStackTrace();
		}
    }
    
    public void sendSeguros(String to, String token, int appClient, String nroDoc, int tipoDoc, Map<String, Object> mapData) {
  	    Connection cnx = this.config.cnx();
  	  List<Map<String, Object>> lstSeguros = new ArrayList<>();
      	String response = "";
      	Map<String, Object> mapOrg = SqlUtil.selectUnico("sch_gestion", "tbl_sia_orgvalor", cnx, "orgvalor_codigo", Integer.valueOf(1));
	 	Date hoy = new Date();
	    Timestamp hoyts = new Timestamp(hoy.getTime());
        List<Map<String, Object>> lst = null;
  		Map<String, Object> map = null;
  		map = new HashMap<String, Object>();
  		map.put("aplicacion_codigo", Integer.valueOf(appClient));
  		lst = SqlUtil.select("sch_gestion", "tbl_sys_aplicacion", cnx, map);
  		if (lst.isEmpty()) {
  			throw UtilResponse.rsException(Status.UNAUTHORIZED, "El Id de la aplicacion no es valida.");
  		}    
  		String admision = mapOrg.get("orgvalor_admision").toString();
		String nroDocumento = mapOrg.get("orgvalor_nrodoc").toString();    	       
	    String inputJson = "{\"doConsultante\":\""+ admision  +"\",\"idInstitucion\":\""+nroDocumento+"\",\"nuDocumento\":\""+ nroDoc +"\",\"tiDocumento\":\""+ String.valueOf(tipoDoc).replace("4", "2").replace("7", "3")+"\"}";
	    System.out.println("INPUT A ENVIAR SEGUROS: " + inputJson);
	    Map<String, Object> mapResponse = new HashMap<String, Object>();
	    try {
	    	URL url = new URL("http://200.39.148.126:8180/sofia-ws-common/rs/afl/qoAfiliado");
	        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

	        connection.setRequestMethod("POST");
	        connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
	        connection.addRequestProperty("Authorization", "1tFTQwISn4c=");
	        connection.setDoOutput(true);

	        try (OutputStream os = connection.getOutputStream()) {	        	
	            byte[] input = inputJson.getBytes("utf-8");
	            os.write(input, 0, input.length);
	        }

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
	        String errorResponse ="{\"error\": \"Error al obtener los datos del paciente\"}";
	        response = errorResponse;
	        throw UtilResponse.rsException(Status.CONFLICT, "No se pudo obtener los datos de la persona.");
	    }
	    
	    JsonReader jsonReader = Json.createReader(new StringReader(response));
	    JsonObject jsonObject = jsonReader.readObject();
	    String coError = jsonObject.getString("coError");
	    if(coError.equals("1002")) {
	        throw UtilResponse.rsException(Status.CONFLICT, "No se han encontrado datos para este documento, revisa los datos correctamente y vuelve a intentarlo.");
	    }
	    
	    JsonArray afiliaciones;

	    if (jsonObject.containsKey("Afiliaciones") && 
	    	    jsonObject.get("Afiliaciones").getValueType() == JsonValue.ValueType.OBJECT) {

	    	    JsonObject afiliacionesObject = jsonObject.getJsonObject("Afiliaciones");

	    	    if (afiliacionesObject.containsKey("afiliacion") &&
	    	        afiliacionesObject.get("afiliacion").getValueType() == JsonValue.ValueType.ARRAY) {

	    	        afiliaciones = afiliacionesObject.getJsonArray("afiliacion");
	    	    } else {
	    	        afiliaciones = Json.createArrayBuilder().build(); // Arreglo vacío
	    	    }
	    	} else {
	    	    afiliaciones = Json.createArrayBuilder().build(); // Arreglo vacío
	    	}
	    
	    Set<String> deIafasSet = new HashSet<String>();
        List<JsonObject> filteredAfiliaciones = new ArrayList<>();
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        LocalDate currentDate = LocalDate.now();
        
        for (int i = 0; i < afiliaciones.size(); i++) {
            JsonObject afiliacion = afiliaciones.getJsonObject(i);
            String deIafas = afiliacion.getString("deIafas");
            String tiPlanSalud = afiliacion.getString("tiPlanSalud");
            String feFinAfiliacion = afiliacion.getString("feFinAfiliacion").trim();
            
            // Filtrar si es SCTR o EsSalud
            if ("SCTR".equals(afiliacion.getString("dePlanSalud")) || "EsSalud".equals(deIafas) || "SIS".equals(deIafas)) {
                continue;
            }
            
            // Filtrar por fecha de fin de afiliación
            if (!feFinAfiliacion.isEmpty()) {
                LocalDate finAfiliacionDate = LocalDate.parse(feFinAfiliacion, formatter);
                if (finAfiliacionDate.isBefore(currentDate)) {
                    continue;
                }
            }
            
            // Eliminar duplicados por "deIafas"
            if (!deIafasSet.contains(deIafas)) {
                deIafasSet.add(deIafas);
                filteredAfiliaciones.add(afiliacion);
            }
        }
        
	    try {
	    	URL url = new URL(ConstantsCitas.ENDPOINT_CITAS + "listarSegurosSiteds");
	        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

	        connection.setRequestMethod("GET");
	        connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
	        connection.addRequestProperty("Authorization", token);

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                System.out.println("Datos obtenidos");
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(connection.getInputStream(), "utf-8"))) {
                    StringBuilder responseBuilder = new StringBuilder();
                    String responseLine;
                    while ((responseLine = br.readLine()) != null) {
                        responseBuilder.append(responseLine.trim());
                    }
                    response = responseBuilder.toString();
                }
            } else {
                System.out.println("Error al obtener los datos");
            }

	    } catch (Exception e) {
	    	e.printStackTrace();
	        String errorResponse ="{\"error\": \"Error al obtener los datos del paciente\"}";
	        response = errorResponse;
	        throw UtilResponse.rsException(Status.CONFLICT, "Error al obtener los seguros.");
	    }
	    System.out.println("Response de los seguros: " + response);
	    jsonReader = Json.createReader(new StringReader(response));
	    JsonArray arraySitedsSeguros = jsonReader.readArray();
	    for (Iterator iterator = arraySitedsSeguros.iterator(); iterator.hasNext();) {
			JsonValue jsonValue = (JsonValue) iterator.next();
			System.out.println("Valor del json: " + jsonValue.asJsonObject());
		}
	    String mensaje = "";
	    String siConvenio = "";
	    String noConvenio = "";
	    int flag = 1;
	    siConvenio = "*1.* Particular 🏥\\n";
	    Map<String, Object> seguroOpciones= new HashMap<String, Object>();
	    Map<String, Object> mapSeguro = new HashMap<String, Object>();
		mapSeguro.put("codIafa", 1);
		mapSeguro.put("descripcionSeguro", "Particular");
		mapSeguro.put("codAseguradora", 1);
		mapSeguro.put("codPlanNegocio", 1);
		seguroOpciones.put(String.valueOf(flag), mapSeguro);
		lstSeguros.add(seguroOpciones);
        for (JsonObject afiliacion : filteredAfiliaciones) {	
        	boolean foundMatch = false;
    	    for (Iterator iterator = arraySitedsSeguros.iterator(); iterator.hasNext();) {
    			JsonValue jsonValue = (JsonValue) iterator.next();
    			JsonObject jsonObjectAse = jsonValue.asJsonObject();
    			String codIafas = afiliacion.getString("coIafas");
    			System.out.println("Valor del json: " + jsonValue);
    			String codIafasSeguro = jsonObjectAse.getString("codIafaAseguradora");
    			if(codIafas.equals(codIafasSeguro)) {
        			mapSeguro = new HashMap<String, Object>();
        			seguroOpciones= new HashMap<String, Object>();
        			siConvenio += "*" + (flag + 1) + ".* " + afiliacion.getString("deIafas") + " 🏥\\n";
        			mapSeguro.put("codIafa", codIafasSeguro);
        			mapSeguro.put("descripcionSeguro", afiliacion.getString("deIafas"));
        			mapSeguro.put("codAseguradora", jsonObjectAse.get("codAseguradora"));
        			mapSeguro.put("codPlanNegocio", jsonObjectAse.get("codPlanNegocio"));
        			seguroOpciones.put(String.valueOf((flag + 1)), mapSeguro);
        			lstSeguros.add(seguroOpciones);
        			flag++;
        			foundMatch = true;
        			//break;
        		}
        		
    		}
    	    
    	    if(!foundMatch) {
    	    	noConvenio += afiliacion.getString("deIafas") + " 🏥\\n";
    	    }       	
        }
        
        String mensajeConvenios = "Seguros disponibles: ✅\\n\\n" + siConvenio + "\\n\\n";
        mapData.put("lstSeguros", lstSeguros);
        if(!noConvenio.isEmpty()) {
        	mensajeConvenios += "Seguros sin convenio: ❌\\n\\n" + noConvenio + "\\n\\n";
        }
        
    	/*String requestBody = "{\r\n"
    			+ "    \"messaging_product\": \"whatsapp\",    \r\n"
    			+ "    \"recipient_type\": \"individual\",\r\n"
    			+ "    \"to\": \"" + to +  "\",\r\n"
    			+ "    \"type\": \"text\",\r\n"
    			+ "    \"text\": {\r\n"
    			+ "        \"body\": \"A continuación, te mostramos tu *lista de seguros afiliados a nuestra clínica*.\\n\\n"+ mensajeConvenios +"Por favor, elige el número correspondiente al seguro del cual dispongas, para continuar al ultimo paso. 😊\\n\\nSi deseas volver al paso anterior para elegir otro horario escribe *Retornar* ↩️\"\r\n"
    			+ "    }\r\n"
    			+ "}";*/
        String requestBody = "{\r\n"
        		+ "    \"messaging_product\": \"whatsapp\",\r\n"
        		+ "    \"recipient_type\": \"individual\",\r\n"
        		+ "    \"to\": \""+ to +"\",\r\n"
        		+ "    \"type\": \"interactive\",\r\n"
        		+ "    \"interactive\": {\r\n"
        		+ "        \"type\": \"button\",\r\n"
        		+ "        \"body\": {\r\n"
        		+ "            \"text\": \"A continuación, te mostramos tu *lista de seguros afiliados a nuestra clínica*.\\n\\n"+ mensajeConvenios +"Por favor, elige el número correspondiente al seguro del cual dispongas, para continuar al ultimo paso. 😊\"\r\n"
        		+ "        },\r\n"
        		+ "        \"action\": {\r\n"
        		+ "            \"buttons\": [\r\n"
        		+ "                {\r\n"
        		+ "                    \"type\": \"reply\",\r\n"
        		+ "                    \"reply\": {\r\n"
        		+ "                        \"id\": \"retornar\",\r\n"
        		+ "                        \"title\": \"🔁 Retornar\"\r\n"
        		+ "                    }\r\n"
        		+ "                },\r\n"
        		+ "                {\r\n"
        		+ "                    \"type\": \"reply\",\r\n"
        		+ "                    \"reply\": {\r\n"
        		+ "                        \"id\": \"terminar_sesion\",\r\n"
        		+ "                        \"title\": \"🔚 Finalizar\"\r\n"
        		+ "                    }\r\n"
        		+ "                }\r\n"
        		+ "            ]\r\n"
        		+ "        }\r\n"
        		+ "    }\r\n"
        		+ "}";
        sendHttpRequest(requestBody);
    }
       
    public void sendMessage(String to, String message) {
        String requestBody = "{\r\n"
        		+ "    \"messaging_product\": \"whatsapp\",    \r\n"
        		+ "    \"recipient_type\": \"individual\",\r\n"
        		+ "    \"to\": \""+ to +"\",\r\n"
        		+ "    \"type\": \"text\",\r\n"
        		+ "    \"text\": {\r\n"
        		+ "        \"body\": \""+ message +"\"\r\n"
        		+ "    }\r\n"
        		+ "}";

        sendHttpRequest(requestBody);
    }
    
    public void sendListEspecialidad(String to, String token, Map<String, Object> mapConversation) {
    	try {  		
    		Map<String, Object> selectSede = (Map<String, Object>) mapConversation.get("sede");
    		Integer codSede = Integer.parseInt(selectSede.get("codSede").toString());
    		String response = "";
    		List<Map<String, Object>> lstEspecialidades = new ArrayList<>();
    		try {
    			URL url = new URL(ConstantsCitas.ENDPOINT_CITAS + "listar-especialidad?codSede=" + codSede);
    			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
    			conn.setRequestMethod("GET");
    			conn.setRequestProperty("Authorization", token);
    			conn.setRequestProperty("Content-Type", "application/json");
    			conn.setConnectTimeout(30000);
    			conn.setReadTimeout(30000);
    			System.out.println(token);
    			int responseCode = conn.getResponseCode();
    			System.out.println(responseCode);
    			if (responseCode == HttpURLConnection.HTTP_OK) {
    				System.out.println("Datos obtenidos");
    				try (BufferedReader br = new BufferedReader(
    						new InputStreamReader(conn.getInputStream(), "utf-8"))) {
    					StringBuilder responseBuilder = new StringBuilder();
    					String responseLine;
    					while ((responseLine = br.readLine()) != null) {
    						responseBuilder.append(responseLine.trim());
    					}
    					response = responseBuilder.toString();
    				}
    			} else {
    				System.out.println(url);
    				System.out.println("Error al obtener los datos");
    			}
    			
    			
    		} catch (Exception e) {
    			e.printStackTrace();
    		}
    		JsonReader jsonReader = Json.createReader(new StringReader(response));
    		JsonArray jsonArray = jsonReader.readArray();
    		
    		String requestBody = "";
    		
    		if(jsonArray.size() == 0) {
    			requestBody = "{\r\n"
        				+ "    \"messaging_product\": \"whatsapp\",\r\n"
        				+ "    \"recipient_type\": \"individual\",\r\n"
        				+ "    \"to\": \""+to+"\",\r\n"
        				+ "    \"type\": \"interactive\",\r\n"
        				+ "    \"interactive\": {\r\n"
        				+ "        \"type\": \"button\",\r\n"
        				+ "        \"body\": {\r\n"
        				+ "            \"text\": \"😓 No hay especialidades habilitadas por el momento.\"\r\n"
        				+ "        },\r\n"
        				+ "        \"action\": {\r\n"
        				+ "            \"buttons\": [\r\n"
        				+ "                {\r\n"
        				+ "                    \"type\": \"reply\",\r\n"
        				+ "                    \"reply\": {\r\n"
        				+ "                        \"id\": \"terminar_sesion\",\r\n"
        				+ "                        \"title\": \"🔚 Finalizar\"\r\n"
        				+ "                    }\r\n"
        				+ "                }\r\n"
        				+ "            ]\r\n"
        				+ "        }\r\n"
        				+ "    }\r\n"
        				+ "}";
        		sendHttpRequest(requestBody);
        		return;
    		}
    		
    		String especialidad = "";
    		for (int i = 0; i < jsonArray.size(); i++) {
    			Map<String, Object> mapEspecialidad = new HashMap<String, Object>();
    			JsonObject jsonObject = jsonArray.getJsonObject(i);
    			especialidad += "*" + (i + 1) + ".*" + " " + capitalizeFirstLetter(jsonObject.getString("descripcionEsp")) + "\\n";
    			mapEspecialidad.put(String.valueOf((i + 1)), jsonObject);
    			lstEspecialidades.add(mapEspecialidad);
    		}
    		
    		mapConversation.put("lstEspecialidades", lstEspecialidades);
    		
    		requestBody = "{\r\n"
    				+ "    \"messaging_product\": \"whatsapp\",\r\n"
    				+ "    \"recipient_type\": \"individual\",\r\n"
    				+ "    \"to\": \""+to+"\",\r\n"
    				+ "    \"type\": \"interactive\",\r\n"
    				+ "    \"interactive\": {\r\n"
    				+ "        \"type\": \"button\",\r\n"
    				+ "        \"body\": {\r\n"
    				+ "            \"text\": \"A continuación, te mostramos la *lista de especialidades* con las que cuenta nuestra clínica.\\n\\n"+ especialidad +" \\nPor favor, elige el número correspondiente a la especialidad que deseas 😊\"\r\n"
    				+ "        },\r\n"
    				+ "        \"action\": {\r\n"
    				+ "            \"buttons\": [\r\n"
    				+ "                {\r\n"
    				+ "                    \"type\": \"reply\",\r\n"
    				+ "                    \"reply\": {\r\n"
    				+ "                        \"id\": \"retornar\",\r\n"
    				+ "                        \"title\": \"🔁 Retornar\"\r\n"
    				+ "                    }\r\n"
    				+ "                },\r\n"
    				+ "                {\r\n"
    				+ "                    \"type\": \"reply\",\r\n"
    				+ "                    \"reply\": {\r\n"
    				+ "                        \"id\": \"terminar_sesion\",\r\n"
    				+ "                        \"title\": \"🔚 Finalizar\"\r\n"
    				+ "                    }\r\n"
    				+ "                }\r\n"
    				+ "            ]\r\n"
    				+ "        }\r\n"
    				+ "    }\r\n"
    				+ "}";
    		
    		sendHttpRequest(requestBody);
    	}
    	catch(Exception ex){
    		ex.printStackTrace();
    	}
    }
    
    public void sendListSedes(String to, String token, Map<String, Object> mapConversation) {
    	try {  		
    		String response = "";
    		List<Map<String, Object>> lstSedes = new ArrayList<>();
    		try {
    			URL url = new URL(ConstantsCitas.ENDPOINT_CITAS + "sedesClinica");
    			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
    			conn.setRequestMethod("GET");
    			conn.setRequestProperty("Authorization", token);
    			conn.setRequestProperty("Content-Type", "application/json");
    			conn.setConnectTimeout(30000);
    			conn.setReadTimeout(30000);
    			System.out.println(token);
    			int responseCode = conn.getResponseCode();
    			System.out.println(responseCode);
    			if (responseCode == HttpURLConnection.HTTP_OK) {
    				System.out.println("Datos obtenidos");
    				try (BufferedReader br = new BufferedReader(
    						new InputStreamReader(conn.getInputStream(), "utf-8"))) {
    					StringBuilder responseBuilder = new StringBuilder();
    					String responseLine;
    					while ((responseLine = br.readLine()) != null) {
    						responseBuilder.append(responseLine.trim());
    					}
    					response = responseBuilder.toString();
    				}
    			} else {
    				System.out.println(url);
    				System.out.println("Error al obtener los datos");
    			}
    			
    			
    		} catch (Exception e) {
    			e.printStackTrace();
    		}
    		System.out.println("RESPONSE SEDES: " + response);
    		JsonReader jsonReader = Json.createReader(new StringReader(response));
    		JsonArray jsonArray = jsonReader.readArray();
    		
    		String requestBody = "";
    		
    		if(jsonArray.size() == 0) {
    			requestBody = "{\r\n"
        				+ "    \"messaging_product\": \"whatsapp\",\r\n"
        				+ "    \"recipient_type\": \"individual\",\r\n"
        				+ "    \"to\": \""+to+"\",\r\n"
        				+ "    \"type\": \"interactive\",\r\n"
        				+ "    \"interactive\": {\r\n"
        				+ "        \"type\": \"button\",\r\n"
        				+ "        \"body\": {\r\n"
        				+ "            \"text\": \"😓 No hay sedes habilitadas por el momento.\"\r\n"
        				+ "        },\r\n"
        				+ "        \"action\": {\r\n"
        				+ "            \"buttons\": [\r\n"
        				+ "                {\r\n"
        				+ "                    \"type\": \"reply\",\r\n"
        				+ "                    \"reply\": {\r\n"
        				+ "                        \"id\": \"terminar_sesion\",\r\n"
        				+ "                        \"title\": \"🔚 Finalizar\"\r\n"
        				+ "                    }\r\n"
        				+ "                }\r\n"
        				+ "            ]\r\n"
        				+ "        }\r\n"
        				+ "    }\r\n"
        				+ "}";
        		sendHttpRequest(requestBody);
        		return;
    		}
    		
    		String especialidad = "";
    		for (int i = 0; i < jsonArray.size(); i++) {
    			Map<String, Object> mapSedes = new HashMap<String, Object>();
    			JsonObject jsonObject = jsonArray.getJsonObject(i);
    			especialidad += "*" + (i + 1) + ".*" + " " + capitalizeFirstLetter(jsonObject.getString("sedeDescripcion")) + "\\n";
    			mapSedes.put(String.valueOf((i + 1)), jsonObject);
    			lstSedes.add(mapSedes);
    		}
    		
    		mapConversation.put("lstSedes", lstSedes);
    		
    		requestBody = "{\r\n"
    				+ "    \"messaging_product\": \"whatsapp\",\r\n"
    				+ "    \"recipient_type\": \"individual\",\r\n"
    				+ "    \"to\": \""+to+"\",\r\n"
    				+ "    \"type\": \"interactive\",\r\n"
    				+ "    \"interactive\": {\r\n"
    				+ "        \"type\": \"button\",\r\n"
    				+ "        \"body\": {\r\n"
    				+ "            \"text\": \"A continuación, te mostramos la *lista de sedes* con las que cuenta nuestra clínica.\\n\\n"+ especialidad +" \\nPor favor, elige el número correspondiente a la sede que se encuentre mas cerca de ti 😊\"\r\n"
    				+ "        },\r\n"
    				+ "        \"action\": {\r\n"
    				+ "            \"buttons\": [\r\n"
    				+ "                {\r\n"
    				+ "                    \"type\": \"reply\",\r\n"
    				+ "                    \"reply\": {\r\n"
    				+ "                        \"id\": \"retornar\",\r\n"
    				+ "                        \"title\": \"🔁 Retornar\"\r\n"
    				+ "                    }\r\n"
    				+ "                },\r\n"
    				+ "                {\r\n"
    				+ "                    \"type\": \"reply\",\r\n"
    				+ "                    \"reply\": {\r\n"
    				+ "                        \"id\": \"terminar_sesion\",\r\n"
    				+ "                        \"title\": \"🔚 Finalizar\"\r\n"
    				+ "                    }\r\n"
    				+ "                }\r\n"
    				+ "            ]\r\n"
    				+ "        }\r\n"
    				+ "    }\r\n"
    				+ "}";
    		
    		sendHttpRequest(requestBody);
    	}
    	catch(Exception ex){
    		ex.printStackTrace();
    	}
    }
    
    public String obtenerUrlAcortada(String link) {
    	String response = "";
		try {
			String inputJson = "{\"url\":\""+ link +"\"}";
			
			String urlObjetivo = ConstantsCitas.END_POINT_URL + "/rs/recorter/shorten";
			URL url = new URL(urlObjetivo);
			HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setDoOutput(true);
            
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = inputJson.getBytes("utf-8");
                os.write(input, 0, input.length);
            }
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
                return response;
            }
			
			
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
    }
    
    
    public void sendListHorarios(String to, String token, Map<String, Object> mapDatos) {
    	try {		
    		Map<String, Object> selectSede = (Map<String, Object>) mapDatos.get("sede");
    		Integer codSede = Integer.parseInt(selectSede.get("codSede").toString());
    		String response = "";
    		Map<String, Object> especialidadFechas = (Map<String, Object>) mapDatos.get("especialidad_fecha");
    		List<Map<String, Object>> lstEspecialisadesHorarios = new ArrayList<Map<String,Object>>();
    		String fecha = "";
    		try {
    			fecha = especialidadFechas.get("fechaDispProf").toString().replace("Z", "");
    			fecha = fecha.replace("\"", "");
    			URL url = new URL(ConstantsCitas.ENDPOINT_CITAS + "listarHorariosMedicosEspecialidad?codEsp=" + especialidadFechas.get("codEsp").toString() + "&fechaReg=" + fecha + "&codSede=" + codSede);
    			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
    			conn.setRequestMethod("GET");
    			conn.setRequestProperty("Authorization", token);
    			conn.setRequestProperty("Content-Type", "application/json");
    			conn.setConnectTimeout(30000);
    			conn.setReadTimeout(30000);
    			int responseCode = conn.getResponseCode();
    			if (responseCode == HttpURLConnection.HTTP_OK) {
    				System.out.println("Datos obtenidos");
    				try (BufferedReader br = new BufferedReader(
    						new InputStreamReader(conn.getInputStream(), "utf-8"))) {
    					StringBuilder responseBuilder = new StringBuilder();
    					String responseLine;
    					while ((responseLine = br.readLine()) != null) {
    						responseBuilder.append(responseLine.trim());
    					}
    					response = responseBuilder.toString();
    				}
    			} else {
    				System.out.println(url);
    				System.out.println("Error al obtener los datos");
    			}
    			
    			
    		} catch (Exception e) {
    			e.printStackTrace();
    		}
    		JsonReader jsonReader = Json.createReader(new StringReader(response));
    		JsonArray jsonArray = jsonReader.readArray();
    		String horarios = "";
    		Map<String, Object> mapHorariosPadre = new HashMap<String, Object>();
    		int flag = 0;
    		
    		for (int i = 0; i < jsonArray.size(); i++) {
    		    JsonObject jsonObjectPrincipal = jsonArray.getJsonObject(i);
    		    System.out.println(jsonObjectPrincipal);
    		    String icono = "";
    		    if (jsonObjectPrincipal.getString("genero").equals("M")) {
    		        icono = "👨‍⚕️";
    		    } else {
    		        icono = "👩‍⚕️";
    		    }
    		    horarios = "Profesional: *" + jsonObjectPrincipal.getString("profNombre") + "* " + icono +
    		               "\\nDuración: *" + jsonObjectPrincipal.getInt("duracionCita") + " min.*\\nHorario: *" +
    		               formaterDatePMAM(jsonObjectPrincipal.getString("horaInicio")) + " - " +
    		               formaterDatePMAM(jsonObjectPrincipal.getString("horaFin")) + "* ⌛\\n\\n";
    		    
    		    JsonArray arrayHoras = jsonObjectPrincipal.getJsonArray("horariosDisponibles");
    		    
    		    if (arrayHoras.size() != 0) {
    		        int horariosMostrados = 0;
    		        for (int j = 0; j < arrayHoras.size(); j++) {
    		            if (horariosMostrados >= 5) {
    		                break;
    		            }
    		            
    		            JsonObject jsonObjectSecundario = arrayHoras.getJsonObject(j);
    		            Map<String, Object> mapHorarios = new HashMap<String, Object>();
    		            mapHorariosPadre = new HashMap<String, Object>();
    		            
    		            if (jsonObjectSecundario.getString("estado").equals("PENDIENTE")) {
    		                horarios += "⏳ *" + formaterDatePMAM(jsonObjectSecundario.getString("horaDisponible")) +
    		                            " (Reservándose...)*\\n";
    		            } else {
    		                horarios += "*" + (flag + 1) + ".* " +
    		                            formaterDatePMAM(jsonObjectSecundario.getString("horaDisponible")) + "\\n";
    		                mapHorarios.put("horario", jsonObjectSecundario.getString("horaDisponible"));
    		                mapHorarios.put("turno", jsonObjectSecundario.getInt("posibleTurno"));
    		                mapHorarios.put("codHora", jsonObjectPrincipal.getInt("codHora"));
    		                mapHorarios.put("codProf", jsonObjectPrincipal.getInt("codProf"));
    		                mapHorarios.put("profNombre", jsonObjectPrincipal.getString("profNombre"));
    		                mapHorarios.put("duracionCita", jsonObjectPrincipal.getInt("duracionCita"));
    		                mapHorariosPadre.put(String.valueOf((flag + 1)), mapHorarios);
    		                lstEspecialisadesHorarios.add(mapHorariosPadre);
    		                flag++;
    		            }
    		            horariosMostrados++;
    		        }
    		        sendMessage(to, horarios);
    		    } else {
    		        horarios += "\\n\\n El especialista no cuenta con horarios disponibles por el momento. ☹️";
    		        sendMessage(to, horarios);
    		    }
    		}
    		
    		
    		if(lstEspecialisadesHorarios.size() == 0) {
        		String requestBody = "{\r\n"
        				+ "    \"messaging_product\": \"whatsapp\",\r\n"
        				+ "    \"recipient_type\": \"individual\",\r\n"
        				+ "    \"to\": \""+ to +"\",\r\n"
        				+ "    \"type\": \"interactive\",\r\n"
        				+ "    \"interactive\": {\r\n"
        				+ "        \"type\": \"button\",\r\n"
        				+ "        \"body\": {\r\n"
        				+ "            \"text\": \"😓 La fecha seleccionado no cuenta con horarios disponibles para este día, puedes volver al paso anterior para poder elegir otro.\"\r\n"
        				+ "        },\r\n"
        				+ "        \"action\": {\r\n"
        				+ "            \"buttons\": [\r\n"
        				+ "                {\r\n"
        				+ "                    \"type\": \"reply\",\r\n"
        				+ "                    \"reply\": {\r\n"
        				+ "                        \"id\": \"retornar\",\r\n"
        				+ "                        \"title\": \"🔁 Retornar\"\r\n"
        				+ "                    }\r\n"
        				+ "                },\r\n"
        				+ "                {\r\n"
        				+ "                    \"type\": \"reply\",\r\n"
        				+ "                    \"reply\": {\r\n"
        				+ "                        \"id\": \"terminar_sesion\",\r\n"
        				+ "                        \"title\": \"🔚 Finalizar\"\r\n"
        				+ "                    }\r\n"
        				+ "                }\r\n"
        				+ "            ]\r\n"
        				+ "        }\r\n"
        				+ "    }\r\n"
        				+ "}";
        		sendHttpRequest(requestBody);
        		return;
    		}
    		
    		mapDatos.put("lstHorarios", lstEspecialisadesHorarios);
    		String requestBody = "{\r\n"
    				+ "    \"messaging_product\": \"whatsapp\",\r\n"
    				+ "    \"recipient_type\": \"individual\",\r\n"
    				+ "    \"to\": \""+ to +"\",\r\n"
    				+ "    \"type\": \"interactive\",\r\n"
    				+ "    \"interactive\": {\r\n"
    				+ "        \"type\": \"button\",\r\n"
    				+ "        \"body\": {\r\n"
    				+ "            \"text\": \"Ahora puedes visualizar la *lista de horarios disponibles* y los medicos asignados. 👨‍💼\\n\\nPor favor, elige el número correspondiente a la hora que desees 😊\"\r\n"
    				+ "        },\r\n"
    				+ "        \"action\": {\r\n"
    				+ "            \"buttons\": [\r\n"
    				+ "                {\r\n"
    				+ "                    \"type\": \"reply\",\r\n"
    				+ "                    \"reply\": {\r\n"
    				+ "                        \"id\": \"retornar\",\r\n"
    				+ "                        \"title\": \"🔁 Retornar\"\r\n"
    				+ "                    }\r\n"
    				+ "                },\r\n"
    				+ "                {\r\n"
    				+ "                    \"type\": \"reply\",\r\n"
    				+ "                    \"reply\": {\r\n"
    				+ "                        \"id\": \"terminar_sesion\",\r\n"
    				+ "                        \"title\": \"🔚 Finalizar\"\r\n"
    				+ "                    }\r\n"
    				+ "                }\r\n"
    				+ "            ]\r\n"
    				+ "        }\r\n"
    				+ "    }\r\n"
    				+ "}";
    		sendHttpRequest(requestBody);
		} catch (Exception e) {
			e.printStackTrace();
		}
    }
    
    public void sendListHorariosVista(String to, String token, Map<String, Object> mapDatos) {
    	try {		
    		Map<String, Object> selectSede = (Map<String, Object>) mapDatos.get("sede");
    		Integer codSede = Integer.parseInt(selectSede.get("codSede").toString());
    		String response = "";
    		Map<String, Object> especialidadFechas = (Map<String, Object>) mapDatos.get("especialidad_fecha");
    		List<Map<String, Object>> lstEspecialisadesHorarios = new ArrayList<Map<String,Object>>();
    		String fecha = "";
    		try {
    			fecha = especialidadFechas.get("fechaDispProf").toString().replace("Z", "");
    			fecha = fecha.replace("\"", "");
    			URL url = new URL(ConstantsCitas.ENDPOINT_CITAS + "listarHorariosMedicosEspecialidad?codEsp=" + especialidadFechas.get("codEsp").toString() + "&fechaReg=" + fecha + "&codSede=" + codSede);
    			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
    			conn.setRequestMethod("GET");
    			conn.setRequestProperty("Authorization", token);
    			conn.setRequestProperty("Content-Type", "application/json");
    			conn.setConnectTimeout(30000);
    			conn.setReadTimeout(30000);
    			int responseCode = conn.getResponseCode();
    			if (responseCode == HttpURLConnection.HTTP_OK) {
    				System.out.println("Datos obtenidos");
    				try (BufferedReader br = new BufferedReader(
    						new InputStreamReader(conn.getInputStream(), "utf-8"))) {
    					StringBuilder responseBuilder = new StringBuilder();
    					String responseLine;
    					while ((responseLine = br.readLine()) != null) {
    						responseBuilder.append(responseLine.trim());
    					}
    					response = responseBuilder.toString();
    				}
    			} else {
    				System.out.println(url);
    				System.out.println("Error al obtener los datos");
    			}
    			
    			
    		} catch (Exception e) {
    			e.printStackTrace();
    		}
    		JsonReader jsonReader = Json.createReader(new StringReader(response));
    		JsonArray jsonArray = jsonReader.readArray();
    		String horarios = "";
    		Map<String, Object> mapHorariosPadre = new HashMap<String, Object>();
    		int flag = 0;
    		
    		for (int i = 0; i < jsonArray.size(); i++) {
    		    JsonObject jsonObjectPrincipal = jsonArray.getJsonObject(i);
    		    System.out.println(jsonObjectPrincipal);
    		    String icono = "";
    		    if (jsonObjectPrincipal.getString("genero").equals("M")) {
    		        icono = "👨‍⚕️";
    		    } else {
    		        icono = "👩‍⚕️";
    		    }
    		    horarios += "\\n\\nProfesional: *" + jsonObjectPrincipal.getString("profNombre") + "* " + icono +
    		               "\\nDuración: *" + jsonObjectPrincipal.getInt("duracionCita") + " min.*\\nHorario: *" +
    		               formaterDatePMAM(jsonObjectPrincipal.getString("horaInicio")) + " - " +
    		               formaterDatePMAM(jsonObjectPrincipal.getString("horaFin")) + "* ⌛\\n\\n";
    		}
    		
    		
    		if(jsonArray.size() == 0) {
        		String requestBody = "{\r\n"
        				+ "    \"messaging_product\": \"whatsapp\",\r\n"
        				+ "    \"recipient_type\": \"individual\",\r\n"
        				+ "    \"to\": \""+ to +"\",\r\n"
        				+ "    \"type\": \"interactive\",\r\n"
        				+ "    \"interactive\": {\r\n"
        				+ "        \"type\": \"button\",\r\n"
        				+ "        \"body\": {\r\n"
        				+ "            \"text\": \"😓 La fecha seleccionado no cuenta con horarios disponibles para este día, puedes volver al paso anterior para poder elegir otro.\"\r\n"
        				+ "        },\r\n"
        				+ "        \"action\": {\r\n"
        				+ "            \"buttons\": [\r\n"
        				+ "                {\r\n"
        				+ "                    \"type\": \"reply\",\r\n"
        				+ "                    \"reply\": {\r\n"
        				+ "                        \"id\": \"retornar\",\r\n"
        				+ "                        \"title\": \"🔁 Retornar\"\r\n"
        				+ "                    }\r\n"
        				+ "                },\r\n"
        				+ "                {\r\n"
        				+ "                    \"type\": \"reply\",\r\n"
        				+ "                    \"reply\": {\r\n"
        				+ "                        \"id\": \"terminar_sesion\",\r\n"
        				+ "                        \"title\": \"🔚 Finalizar\"\r\n"
        				+ "                    }\r\n"
        				+ "                }\r\n"
        				+ "            ]\r\n"
        				+ "        }\r\n"
        				+ "    }\r\n"
        				+ "}";
        		sendHttpRequest(requestBody);
        		return;
    		}
    		
    		mapDatos.put("lstHorarios", lstEspecialisadesHorarios);
    		String requestBody = "{\r\n"
    				+ "    \"messaging_product\": \"whatsapp\",\r\n"
    				+ "    \"recipient_type\": \"individual\",\r\n"
    				+ "    \"to\": \""+ to +"\",\r\n"
    				+ "    \"type\": \"interactive\",\r\n"
    				+ "    \"interactive\": {\r\n"
    				+ "        \"type\": \"button\",\r\n"
    				+ "        \"body\": {\r\n"
    				+ "            \"text\": \"Ahora puedes visualizar el *horario de trabajo* de los medicos asignados. 👨‍💼 " + horarios + "\"\r\n"
    				+ "        },\r\n"
    				+ "        \"action\": {\r\n"
    				+ "            \"buttons\": [\r\n"
    				+ "                {\r\n"
    				+ "                    \"type\": \"reply\",\r\n"
    				+ "                    \"reply\": {\r\n"
    				+ "                        \"id\": \"retornar\",\r\n"
    				+ "                        \"title\": \"🔁 Retornar\"\r\n"
    				+ "                    }\r\n"
    				+ "                },\r\n"
    				+ "                {\r\n"
    				+ "                    \"type\": \"reply\",\r\n"
    				+ "                    \"reply\": {\r\n"
    				+ "                        \"id\": \"terminar_sesion\",\r\n"
    				+ "                        \"title\": \"🔚 Finalizar\"\r\n"
    				+ "                    }\r\n"
    				+ "                }\r\n"
    				+ "            ]\r\n"
    				+ "        }\r\n"
    				+ "    }\r\n"
    				+ "}";
    		sendHttpRequest(requestBody);
		} catch (Exception e) {
			e.printStackTrace();
		}
    }

    public void sendListFechas(String to, String token, Map<String, Object> mapDatos) {
    	try {		
    		Map<String, Object> selectSede = (Map<String, Object>) mapDatos.get("sede");
    		Integer codSede = Integer.parseInt(selectSede.get("codSede").toString());
    		String response = "";
    		Map<String, Object> especialidad = (Map<String, Object>) mapDatos.get("especialidad");
    		List<Map<String, Object>> lstEspecialidadesFechas = new ArrayList<>();
    		String URL = ConstantsCitas.ENDPOINT_CITAS + "listar-fechas-disponibles-especialidad?codEsp=" + especialidad.get("codEsp").toString() + "&codSede=" + codSede;
    		try {
    			
    			URL url = new URL(URL);
    			System.out.println(url);
    			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
    			conn.setRequestMethod("GET");
    			conn.setRequestProperty("Authorization", token);
    			conn.setRequestProperty("Content-Type", "application/json");
    			conn.setConnectTimeout(30000);
    			conn.setReadTimeout(30000);
    			int responseCode = conn.getResponseCode();
    			if (responseCode == HttpURLConnection.HTTP_OK) {
    				System.out.println("Datos obtenidos");
    				try (BufferedReader br = new BufferedReader(
    						new InputStreamReader(conn.getInputStream(), "utf-8"))) {
    					StringBuilder responseBuilder = new StringBuilder();
    					String responseLine;
    					while ((responseLine = br.readLine()) != null) {
    						responseBuilder.append(responseLine.trim());
    					}
    					response = responseBuilder.toString();
    				}
    			} else {
    				System.out.println("Error al obtener los datos");
    			}
    			
    			
    		} catch (Exception e) {
    			e.printStackTrace();
    		}
    		JsonReader jsonReader = Json.createReader(new StringReader(response));
    		JsonArray jsonArray = jsonReader.readArray();
    		
    		String requestBody = "";
    		
    		if(jsonArray.size() == 0) {
    			requestBody = "{\r\n"
        				+ "    \"messaging_product\": \"whatsapp\",\r\n"
        				+ "    \"recipient_type\": \"individual\",\r\n"
        				+ "    \"to\": \""+to+"\",\r\n"
        				+ "    \"type\": \"interactive\",\r\n"
        				+ "    \"interactive\": {\r\n"
        				+ "        \"type\": \"button\",\r\n"
        				+ "        \"body\": {\r\n"
        				+ "            \"text\": \"😓 La especialidad seleccionada no cuenta con horarios disponibles por el momento.\"\r\n"
        				+ "        },\r\n"
        				+ "        \"action\": {\r\n"
        				+ "            \"buttons\": [\r\n"
        				+ "                {\r\n"
        				+ "                    \"type\": \"reply\",\r\n"
        				+ "                    \"reply\": {\r\n"
        				+ "                        \"id\": \"retornar\",\r\n"
        				+ "                        \"title\": \"🔁 Retornar\"\r\n"
        				+ "                    }\r\n"
        				+ "                },\r\n"
        				+ "                {\r\n"
        				+ "                    \"type\": \"reply\",\r\n"
        				+ "                    \"reply\": {\r\n"
        				+ "                        \"id\": \"terminar_sesion\",\r\n"
        				+ "                        \"title\": \"🔚 Finalizar\"\r\n"
        				+ "                    }\r\n"
        				+ "                }\r\n"
        				+ "            ]\r\n"
        				+ "        }\r\n"
        				+ "    }\r\n"
        				+ "}";
        		sendHttpRequest(requestBody);
        		return;
    		}
    		
    		
    		String especialidadFecha = "";
    		for (int i = 0; i < jsonArray.size(); i++) {
    			Map<String, Object> mapEspecialidadFecha = new HashMap<String, Object>();
    			JsonObject jsonObject = jsonArray.getJsonObject(i);
    			especialidadFecha += "*" + (i + 1) + ".*" + " " + formaterDate(jsonObject.getString("fechaDispProf").replace("Z", "")) + "\\n";
    			mapEspecialidadFecha.put(String.valueOf((i + 1)), jsonObject);
    			lstEspecialidadesFechas.add(mapEspecialidadFecha);
    		}
    		mapDatos.put("especialidadesFechas", lstEspecialidadesFechas);
    		/*String requestBody = "{\r\n"
    				+ "    \"messaging_product\": \"whatsapp\",    \r\n"
    				+ "    \"recipient_type\": \"individual\",\r\n"
    				+ "    \"to\": \"" + to +  "\",\r\n"
    				+ "    \"type\": \"text\",\r\n"
    				+ "    \"text\": {\r\n"
    				+ "        \"body\": \"Aquí tienes las *fechas disponibles* para la especialidad que seleccionaste. Por favor, revisa la lista de opciones a continuación y elige la fecha que mejor te convenga. ¡Estamos aquí para ayudarte a coordinar tu cita de la mejor manera posible! 📅.\\n\\n"+ especialidadFecha +" \\nSelecciona el número de la fecha que prefieras. 😊\\n\\nSi deseas volver al paso anterior para elegir otra especialidad escribe *Retornar* ↩️\"\r\n"
    				+ "    }\r\n"
    				+ "}";*/
    		requestBody = "{\r\n"
    				+ "    \"messaging_product\": \"whatsapp\",\r\n"
    				+ "    \"recipient_type\": \"individual\",\r\n"
    				+ "    \"to\": \""+to+"\",\r\n"
    				+ "    \"type\": \"interactive\",\r\n"
    				+ "    \"interactive\": {\r\n"
    				+ "        \"type\": \"button\",\r\n"
    				+ "        \"body\": {\r\n"
    				+ "            \"text\": \"Aquí tienes las *fechas disponibles* para la especialidad que seleccionaste. Por favor, revisa la lista de opciones a continuación y elige la fecha que mejor te convenga. ¡Estamos aquí para ayudarte a coordinar tu cita de la mejor manera posible! 📅.\\n\\n"+ especialidadFecha +" \\nSelecciona el número de la fecha que prefieras. 😊\"\r\n"
    				+ "        },\r\n"
    				+ "        \"action\": {\r\n"
    				+ "            \"buttons\": [\r\n"
    				+ "                {\r\n"
    				+ "                    \"type\": \"reply\",\r\n"
    				+ "                    \"reply\": {\r\n"
    				+ "                        \"id\": \"retornar\",\r\n"
    				+ "                        \"title\": \"🔁 Retornar\"\r\n"
    				+ "                    }\r\n"
    				+ "                },\r\n"
    				+ "                {\r\n"
    				+ "                    \"type\": \"reply\",\r\n"
    				+ "                    \"reply\": {\r\n"
    				+ "                        \"id\": \"terminar_sesion\",\r\n"
    				+ "                        \"title\": \"🔚 Finalizar\"\r\n"
    				+ "                    }\r\n"
    				+ "                }\r\n"
    				+ "            ]\r\n"
    				+ "        }\r\n"
    				+ "    }\r\n"
    				+ "}";
    		sendHttpRequest(requestBody);
		} catch (Exception e) {
			e.printStackTrace();
		}
    }
    
    public void sendButtonsModulos(String to, String message) {
    	
    	String requestBody = "{\r\n"
    			+ "    \"messaging_product\": \"whatsapp\",\r\n"
    			+ "    \"recipient_type\": \"individual\",\r\n"
    			+ "    \"to\": \""+ to +"\",\r\n"
    			+ "    \"type\": \"interactive\",\r\n"
    			+ "    \"interactive\": {\r\n"
    			+ "        \"type\": \"list\",\r\n"
    			+ "        \"header\": {\r\n"
    			+ "            \"type\": \"text\",\r\n"
    			+ "            \"text\": \"¡Validación exitosa! ✅\"\r\n"
    			+ "        },\r\n"
    			+ "        \"body\": {\r\n"
    			+ "            \"text\": \"¡Hola *"+ message +"*! 👋\\n\\nAhora puedes continuar utilizando nuestros servicios. ¡Gracias por confiar en nosotros! 😊\\n\\n\"\r\n"
    			+ "        },\r\n"
    			+ "        \"footer\": {\r\n"
    			+ "            \"text\": \"Elige una opción para continuar 👇\"\r\n"
    			+ "        },\r\n"
    			+ "        \"action\": {\r\n"
    			+ "            \"button\": \"Módulos Disponibles\",\r\n"
    			+ "            \"sections\": [\r\n"
    			+ "                {\r\n"
    			+ "                    \"title\": \"👨‍⚕️ Principal\",\r\n"
    			+ "                    \"rows\": [\r\n"
    			+ "                        {\r\n"
    			+ "                            \"id\": \"reservar_cita\",\r\n"
    			+ "                            \"title\": \"👩‍⚕️ Reservar Cita\",\r\n"
    			+ "                            \"description\": \"Podrás reservar tu cita para cualquier especialidad y medico.\"\r\n"
    			+ "                        },\r\n"
    			+ "                        {\r\n"
    			+ "                            \"id\": \"citas_programadas\",\r\n"
    			+ "                            \"title\": \"🗓️ Citas Programadas\",\r\n"
    			+ "                            \"description\": \"Obtendrás las ultimas citas programadas que tengas.\"\r\n"
    			+ "                        },\r\n"
    			+ "                        {\r\n"
    			+ "                            \"id\": \"historial_citas\",\r\n"
    			+ "                            \"title\": \"📋 Historial de Citas\",\r\n"
    			+ "                            \"description\": \"Obtendrás las 3 ultimas citas que has tenido.\"\r\n"
    			+ "                        },\r\n"
    			+ "                        {\r\n"
    			+ "                            \"id\": \"info_horarios\",\r\n"
    			+ "                            \"title\": \"🔍 Consulta de Horarios\",\r\n"
    			+ "                            \"description\": \"Consultar información de horarios disponibles.\"\r\n"
    			+ "                        },\r\n"
    			+ "                    ]\r\n"
    			+ "                },\r\n"
    			+ "                {\r\n"
    			+ "                    \"title\": \"🧑‍💻 Soporte\",\r\n"
    			+ "                    \"rows\": [\r\n"
    			+ "                        {\r\n"
    			+ "                            \"id\": \"contactar_soporte\",\r\n"
    			+ "                            \"title\": \"📞 Otras Consultas\",\r\n"
    			+ "                            \"description\": \"Podrás comunicarte con un encargado para consultar tus dudas.\"\r\n"
    			+ "                        }\r\n"
    			+ "                    ]\r\n"
    			+ "                }\r\n"
    			+ "            ]\r\n"
    			+ "        }\r\n"
    			+ "    }\r\n"
    			+ "}";

        sendHttpRequest(requestBody);
    }
    
    public void sendAcceptTermins(String to) {
        String requestBody = "{\r\n"
        		+ "    \"messaging_product\": \"whatsapp\",\r\n"
        		+ "    \"recipient_type\": \"individual\",\r\n"
        		+ "    \"to\": \""+ to +"\",\r\n"
        		+ "    \"type\": \"interactive\",\r\n"
        		+ "    \"interactive\": {\r\n"
        		+ "        \"type\": \"button\",\r\n"
        		+ "        \"header\": {\r\n"
        		+ "            \"type\": \"text\",\r\n"
        		+ "            \"text\": \"¡Bienvenido! 👋\"\r\n"
        		+ "        },\r\n"
        		+ "        \"body\": {\r\n"
        		+ "            \"text\": \"¡Hola, soy Sofia! tu asistente virtual 🤗\\nPara continuar, debes aceptar los términos y condiciones del uso de nuestro servicio.\\n\\nhttps://ligalcc.net.pe/politicas\\n\\n¿Deseas continuar? \"\r\n"
        		+ "        },\r\n"
        		+ "        \"action\": {\r\n"
        		+ "            \"buttons\": [\r\n"
        		+ "                {\r\n"
        		+ "                    \"type\": \"reply\",\r\n"
        		+ "                    \"reply\": {\r\n"
        		+ "                        \"id\": \"accept_terms\",\r\n"
        		+ "                        \"title\": \"✔️ Aceptar\"\r\n"
        		+ "                    }\r\n"
        		+ "                },\r\n"
        		+ "                {\r\n"
        		+ "                    \"type\": \"reply\",\r\n"
        		+ "                    \"reply\": {\r\n"
        		+ "                        \"id\": \"decline_terms\",\r\n"
        		+ "                        \"title\": \"❌ Declinar\"\r\n"
        		+ "                    }\r\n"
        		+ "                }\r\n"
        		+ "            ]\r\n"
        		+ "        }\r\n"
        		+ "    }\r\n"
        		+ "}";

        sendHttpRequest(requestBody);
    }    
    
    public void sendTypeDocumet(String to) {
        String requestBody = "{\r\n"
        		+ "    \"messaging_product\": \"whatsapp\",\r\n"
        		+ "    \"recipient_type\": \"individual\",\r\n"
        		+ "    \"to\": \""+ to +"\",\r\n"
        		+ "    \"type\": \"interactive\",\r\n"
        		+ "    \"interactive\": {\r\n"
        		+ "        \"type\": \"button\",\r\n"
        		+ "        \"header\": {\r\n"
        		+ "            \"type\": \"text\",\r\n"
        		+ "            \"text\": \"¡Genial! 😉\"\r\n"
        		+ "        },\r\n"
        		+ "        \"body\": {\r\n"
        		+ "            \"text\": \"Para brindarte una mejor atención, por favor elige el *tipo de documento* con el que deseas identificarte 👇\"\r\n"
        		+ "        },\r\n"
        		+ "        \"action\": {\r\n"
        		+ "            \"buttons\": [\r\n"
        		+ "                {\r\n"
        		+ "                    \"type\": \"reply\",\r\n"
        		+ "                    \"reply\": {\r\n"
        		+ "                        \"id\": \"doc_dni\",\r\n"
        		+ "                        \"title\": \"👨‍💼 DNI\"\r\n"
        		+ "                    }\r\n"
        		+ "                },\r\n"
        		+ "                {\r\n"
        		+ "                    \"type\": \"reply\",\r\n"
        		+ "                    \"reply\": {\r\n"
        		+ "                        \"id\": \"doc_ce\",\r\n"
        		+ "                        \"title\": \"🆔 C.E.\"\r\n"
        		+ "                    }\r\n"
        		+ "                },\r\n"
        		+ "                {\r\n"
        		+ "                    \"type\": \"reply\",\r\n"
        		+ "                    \"reply\": {\r\n"
        		+ "                        \"id\": \"doc_pasaporte\",\r\n"
        		+ "                        \"title\": \"🛂 Pasaporte\"\r\n"
        		+ "                    }\r\n"
        		+ "                }\r\n"
        		+ "            ]\r\n"
        		+ "        }\r\n"
        		+ "    }\r\n"
        		+ "}";

        sendHttpRequest(requestBody);
    }  
    
    public void sendBFRequerido(String to) {
    	String requestBody = "{\r\n"
    			+ "    \"messaging_product\": \"whatsapp\",\r\n"
    			+ "    \"recipient_type\": \"individual\",\r\n"
    			+ "    \"to\": \""+ to +"\",\r\n"
    			+ "    \"type\": \"interactive\",\r\n"
    			+ "    \"interactive\": {\r\n"
    			+ "        \"type\": \"button\",\r\n"
    			+ "        \"body\": {\r\n"
    			+ "            \"text\": \"🤗 A continuación elige si deseas factura o boleta para tu reserva. 👇\"\r\n"
    			+ "        },\r\n"
    			+ "        \"action\": {\r\n"
    			+ "            \"buttons\": [\r\n"
    			+ "                {\r\n"
    			+ "                    \"type\": \"reply\",\r\n"
    			+ "                    \"reply\": {\r\n"
    			+ "                        \"id\": \"boleta\",\r\n"
    			+ "                        \"title\": \"🧾 Boleta\"\r\n"
    			+ "                    }\r\n"
    			+ "                },\r\n"
    			+ "                {\r\n"
    			+ "                    \"type\": \"reply\",\r\n"
    			+ "                    \"reply\": {\r\n"
    			+ "                        \"id\": \"factura\",\r\n"
    			+ "                        \"title\": \"📇 Factura\"\r\n"
    			+ "                    }\r\n"
    			+ "                }\r\n"
    			+ "            ]\r\n"
    			+ "        }\r\n"
    			+ "    }\r\n"
    			+ "}";

        sendHttpRequest(requestBody);
    }
    
    /*public void sendDocTypeDocEmiBo(String to) {
    	String requestBody = "{\r\n"
    			+ "    \"messaging_product\": \"whatsapp\",\r\n"
    			+ "    \"recipient_type\": \"individual\",\r\n"
    			+ "    \"to\": \""+ to +"\",\r\n"
    			+ "    \"type\": \"interactive\",\r\n"
    			+ "    \"interactive\": {\r\n"
    			+ "        \"type\": \"list\",\r\n"
    			+ "        \"header\": {\r\n"
    			+ "            \"type\": \"text\",\r\n"
    			+ "            \"text\": \"¡Elección de documento! 🆔\"\r\n"
    			+ "        },\r\n"
    			+ "        \"body\": {\r\n"
    			+ "            \"text\": \"Para realizar la boleta a otro nombre se requiere de un tipo de documento para su emisión, gracias.😊\\n\\n\"\r\n"
    			+ "        },\r\n"
    			+ "        \"footer\": {\r\n"
    			+ "            \"text\": \"Elige una opción para continuar 👇\"\r\n"
    			+ "        },\r\n"
    			+ "        \"action\": {\r\n"
    			+ "            \"button\": \"Tipos de Documento\",\r\n"
    			+ "            \"sections\": [\r\n"
    			+ "                {\r\n"
    			+ "                    \"title\": \"🆔 Documentos\",\r\n"
    			+ "                    \"rows\": [\r\n"
    			+ "                        {\r\n"
    			+ "                            \"id\": \"DNI\",\r\n"
    			+ "                            \"title\": \"👨‍💼 D.N.I\",\r\n"
    			+ "                            \"description\": \"Emitir documento de emisión con D.N.I.\"\r\n"
    			+ "                        },\r\n"
    			+ "                        {\r\n"
    			+ "                            \"id\": \"CE\",\r\n"
    			+ "                            \"title\": \"🆔 Carnet de Extranjería\",\r\n"
    			+ "                            \"description\": \"Emitir documento de emisión con C.E.\"\r\n"
    			+ "                        },\r\n"
    			+ "                        {\r\n"
    			+ "                            \"id\": \"PASAPORTE\",\r\n"
    			+ "                            \"title\": \"🛂 Pasaporte\",\r\n"
    			+ "                            \"description\": \"Emitir documento de emisión con Pasaporte\"\r\n"
    			+ "                        },\r\n"
    			+ "                        {\r\n"
    			+ "                            \"id\": \"RUC\",\r\n"
    			+ "                            \"title\": \"🚹 R.U.C.\",\r\n"
    			+ "                            \"description\": \"Emitir documento de emisión con R.U.C.\"\r\n"
    			+ "                        },\r\n"
    			+ "                    ]\r\n"
    			+ "                },\r\n"
    			+ "            ]\r\n"
    			+ "        }\r\n"
    			+ "    }\r\n"
    			+ "}";

        sendHttpRequest(requestBody);
    }*/

    public void sendDocTypeDocEmiBo(String to, String tipoEmision) {
        String rows;

        if ("factura".equalsIgnoreCase(tipoEmision)) {
            // Solo RUC habilitado
            rows = "{" +
                    "\"id\": \"RUC\"," +
                    "\"title\": \"🚹 R.U.C.\"," +
                    "\"description\": \"Emitir documento de emisión con R.U.C.\"" +
                    "}";
        } else {
            // Todos los documentos
            rows = "{\r\n"
                    + "    \"id\": \"DNI\",\r\n"
                    + "    \"title\": \"👨‍💼 D.N.I\",\r\n"
                    + "    \"description\": \"Emitir documento de emisión con D.N.I.\"\r\n"
                    + "},\r\n"
                    + "{\r\n"
                    + "    \"id\": \"CE\",\r\n"
                    + "    \"title\": \"🆔 Carnet de Extranjería\",\r\n"
                    + "    \"description\": \"Emitir documento de emisión con C.E.\"\r\n"
                    + "},\r\n"
                    + "{\r\n"
                    + "    \"id\": \"PASAPORTE\",\r\n"
                    + "    \"title\": \"🛂 Pasaporte\",\r\n"
                    + "    \"description\": \"Emitir documento de emisión con Pasaporte\"\r\n"
                    + "},\r\n"
                    + "{\r\n"
                    + "    \"id\": \"RUC\",\r\n"
                    + "    \"title\": \"🚹 R.U.C.\",\r\n"
                    + "    \"description\": \"Emitir documento de emisión con R.U.C.\"\r\n"
                    + "}";
        }

        String requestBody = "{\r\n"
                + "    \"messaging_product\": \"whatsapp\",\r\n"
                + "    \"recipient_type\": \"individual\",\r\n"
                + "    \"to\": \"" + to + "\",\r\n"
                + "    \"type\": \"interactive\",\r\n"
                + "    \"interactive\": {\r\n"
                + "        \"type\": \"list\",\r\n"
                + "        \"header\": {\r\n"
                + "            \"type\": \"text\",\r\n"
                + "            \"text\": \"¡Elección de documento! 🆔\"\r\n"
                + "        },\r\n"
                + "        \"body\": {\r\n"
                + "            \"text\": \"Para realizar la " + tipoEmision + " se requiere de un tipo de documento para su emisión, gracias.😊\\n\\n\"\r\n"
                + "        },\r\n"
                + "        \"footer\": {\r\n"
                + "            \"text\": \"Elige una opción para continuar 👇\"\r\n"
                + "        },\r\n"
                + "        \"action\": {\r\n"
                + "            \"button\": \"Tipos de Documento\",\r\n"
                + "            \"sections\": [\r\n"
                + "                {\r\n"
                + "                    \"title\": \"🆔 Documentos\",\r\n"
                + "                    \"rows\": [\r\n"
                + rows + "\r\n"
                + "                    ]\r\n"
                + "                }\r\n"
                + "            ]\r\n"
                + "        }\r\n"
                + "    }\r\n"
                + "}";

        sendHttpRequest(requestBody);
    }
    
    public void sendDetallesBFAndOtroUsuario(String to, Map<String, Object> mapConversacion) {
    	boolean otroUsuario = Boolean.valueOf(mapConversacion.get("otroCliente").toString());
    	String nroDocumento = "";
    	String nombreCompleto = "";
    	if(otroUsuario) {
    		nroDocumento = mapConversacion.get("nroDocCliente").toString();
    		nombreCompleto = mapConversacion.get("clienteNombre").toString();
    	}else {
    		Integer codCliente = Integer.valueOf(mapConversacion.get("codPersona").toString());
    		mapConversacion.put("codCliente", codCliente);
    		mapConversacion.put("tipoDocCliente", Integer.valueOf(mapConversacion.get("tipoDocumento").toString()));
    		nroDocumento = mapConversacion.get("nroDocumento").toString();    		
    		nombreCompleto = mapConversacion.get("perNombre1").toString() + " " + obtenerPrimeraLetra(mapConversacion.get("perNombre2").toString()) + " " + mapConversacion.get("perApePaterno").toString() + " " + obtenerPrimeraLetra(mapConversacion.get("perApeMaterno").toString());
    	}
    	String requestBody = "{\r\n"
    			+ "    \"messaging_product\": \"whatsapp\",\r\n"
    			+ "    \"recipient_type\": \"individual\",\r\n"
    			+ "    \"to\": \""+ to +"\",\r\n"
    			+ "    \"type\": \"interactive\",\r\n"
    			+ "    \"interactive\": {\r\n"
    			+ "        \"type\": \"button\",\r\n"
    			+ "        \"body\": {\r\n"
    			+ "            \"text\": \"La "+ mapConversacion.get("tipoDocEmision").toString() +" saldrá con los siguientes datos: \\n\\n *Número de Documento: " + nroDocumento + "*\\n *Cliente: " + nombreCompleto + "*\\n\\n Si la "+ mapConversacion.get("tipoDocEmision").toString() +" será para otro cliente, presiona el botón *Otro Cliente*. 👇\"\r\n"
    			+ "        },\r\n"
    			+ "        \"action\": {\r\n"
    			+ "            \"buttons\": [\r\n"
    			+ "                {\r\n"
    			+ "                    \"type\": \"reply\",\r\n"
    			+ "                    \"reply\": {\r\n"
    			+ "                        \"id\": \"otro_cliente\",\r\n"
    			+ "                        \"title\": \"🤵 Otro Cliente\"\r\n"
    			+ "                    }\r\n"
    			+ "                },\r\n"
    			+ "                {\r\n"
    			+ "                    \"type\": \"reply\",\r\n"
    			+ "                    \"reply\": {\r\n"
    			+ "                        \"id\": \"continuar_pago\",\r\n"
    			+ "                        \"title\": \"➡️ Continuar\"\r\n"
    			+ "                    }\r\n"
    			+ "                }\r\n"	
    			+ "            ]\r\n"
    			+ "        }\r\n"
    			+ "    }\r\n"
    			+ "}";
    	
        sendHttpRequest(requestBody);
    }
    
    public void sendFormatoNuevoCliente(String to, Map<String, Object> mapConversacion) {
    	mapConversacion.put("modulo", "registrar_otro_cliente");
    	sendMessage(to, "💁 Envía el *número de documento* de la persona/empresa para asignar la boleta/factura.");
    }
       
    /*public void sendHttpRequest(String requestBody) {
        try {
            URL url = new URL("https://graph.facebook.com/v20.0/" + ConstantsCitas.PHONE_NUMBER_ID + "/messages");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", "Bearer " + ACCESS_TOKEN);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
			conn.setConnectTimeout(30000);
			conn.setReadTimeout(30000);
            OutputStream os = conn.getOutputStream();
            os.write(requestBody.getBytes());
            os.flush();
            os.close();

            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                System.out.println("Mensaje enviado con éxito");
            } else {
            	System.out.println(requestBody);
                System.out.println("Error al enviar mensaje: " + responseCode);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }*/
    
    public String sendHttpRequest(String requestBody) {
        HttpURLConnection conn = null;
        String result = null;
        try {
            URL url = new URL("https://graph.facebook.com/v20.0/" +ConstantsCitas.PHONE_NUMBER_ID + "/messages");
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", "Bearer " + ACCESS_TOKEN);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setDoOutput(true);

            // Siempre usa UTF-8 explícito
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = requestBody.getBytes(StandardCharsets.UTF_8);
                os.write(input);
                os.flush();
            }

            int responseCode = conn.getResponseCode();

            InputStream is = (responseCode < HttpURLConnection.HTTP_BAD_REQUEST) ?
                    conn.getInputStream() : conn.getErrorStream();

            // Leer la respuesta
            StringBuilder response = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    response.append(line.trim());
                }
            }

            if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                System.out.println("✅ Mensaje enviado con éxito");
                result = response.toString();
            } else {
                System.out.println("❌ Error al enviar mensaje: " + responseCode);
                System.out.println("🔍 Response: " + response.toString());
                result = response.toString();
            }

        } catch (Exception e) {
            System.err.println("🚨 Excepción al enviar mensaje:");
            e.printStackTrace();
            result = e.getMessage();
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
            
        }
        return result;
    }
    
    public static String generarSHA256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error: Algoritmo de hash no encontrado.", e);
        }
    }
    
    private static boolean validarDocumento(String tipo, String numero) {
        switch (tipo) {
            case "DNI":
                return numero.matches("\\d{8}"); // DNI debe tener 8 dígitos
            case "RUC":
                return numero.matches("\\d{11}"); // RUC debe tener 11 dígitos
            case "CE":
            case "PASAPORTE":
                return numero.matches("\\d+"); // CE o PAS solo deben ser números (sin longitud específica)
            default:
                return false;
        }
    } 
     
    public boolean validarPago(String to, Map<String, Object> mapConversacion, ConversationSession session) {
    	int intentoPagar = (int) mapConversacion.getOrDefault("intento_pagar", 0);
    	mapConversacion.put("intento_pagar", intentoPagar + 1);   	
    	
    	if (intentoPagar >= 3) {
    	    sendMessage(to, "❌ ¡Has alcanzado el máximo de intentos de pago, se procederá a cerrar el registro de cita!");
        	if(mapConversacion.get("codeVenta") != null) {
        		String codeVenta = mapConversacion.get("codeVenta").toString();
        		eliminarVentaWsp(codeVenta);
        	}
        	sendTerminoDeSesion(to, session);
    	    return false;
    	}
    	
    	String code = mapConversacion.get("codeVenta").toString();
    	Connection cnx = this.config.cnx();
    	Map<String, Object> mapVenta = SqlUtilData.selectUnico("sch_gestion", "tbl_sia_cmedicapro", cnx, "cmedicapro_hash", code);
    	this.config.cerrarCnx(cnx);
    	if(mapVenta == null) {
    		sendMessage(to, "❌ ¡No hay una venta registrada con ese codigo!");
    		return false;
    	}
    	
    	if(mapVenta.get("cmedicapro_token") == null){
    		String requestBody = "{\r\n"
        			+ "    \"messaging_product\": \"whatsapp\",\r\n"
        			+ "    \"recipient_type\": \"individual\",\r\n"
        			+ "    \"to\": \""+ to +"\",\r\n"
        			+ "    \"type\": \"interactive\",\r\n"
        			+ "    \"interactive\": {\r\n"
        			+ "        \"type\": \"button\",\r\n"
        			+ "        \"body\": {\r\n"
        			+ "            \"text\": \"❌ ¡El pago no se ha realizado! \\n\\n🔄 Intento número " + mapConversacion.get("intento_pagar") + " \"\r\n"
        			+ "        },\r\n"
        			+ "        \"action\": {\r\n"
        			+ "            \"buttons\": [\r\n"
        			+ "                {\r\n"
        			+ "                    \"type\": \"reply\",\r\n"
        			+ "                    \"reply\": {\r\n"
        			+ "                        \"id\": \"realizar_venta\",\r\n"
        			+ "                        \"title\": \"🔄 Reintentar\"\r\n"
        			+ "                    }\r\n"
        			+ "                },\r\n"
        			+ "                {\r\n"
        			+ "                    \"type\": \"reply\",\r\n"
        			+ "                    \"reply\": {\r\n"
        			+ "                        \"id\": \"terminar_sesion\",\r\n"
        			+ "                        \"title\": \"❌ Cancelar\"\r\n"
        			+ "                    }\r\n"
        			+ "                }\r\n"
        			+ "            ]\r\n"
        			+ "        }\r\n"
        			+ "    }\r\n"
        			+ "}";
        	sendHttpRequest(requestBody);
    		return false;
    	}
    	String token_chr = mapVenta.get("cmedicapro_token").toString();
    	mapConversacion.put("tokenVentaRealizada", token_chr);
    	String response = "";
    	try {
    	    URL url = new URL("https://api.culqi.com/v2/charges/" + token_chr);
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
    	    System.out.println("RESPUESTA DE TOKEN DE VENTA BOT: " + response);
    	    if (responseCode == HttpURLConnection.HTTP_OK && (response.contains("\"type\":\"venta_exitosa\"") || response.contains("\"type\":\"venta_autorizada\""))) {
    	    	sendMessage(to, "✔️ El cargo ha sido procesado existosamente, se procederá a registrar la cita.");
    	    } else {
    	    	sendMessage(to, "❌ No existe una venta realizada con este codigo.");
    	        return false;
    	    }

    	} catch (Exception e) {
    	    e.printStackTrace();
    	    sendMessage(to, "❌ Ocurrio un error al validar el pago, contactate con un administrador.");
    	    return false;
    	}
    	
    	//No existe el cargo que intentas consultar
    	
    	return true;
    }
    
    /* AUTENTICACION Y FUNCIONES PARA CADENAS, FECHAS, ETC. */
    
	public int registrarPagoLink(Integer codProf, Integer codEsp, Integer codPaciente, Integer codHorario, Timestamp fechaCita, String producto, Double precio, String hash) {
		
		try {
			Connection cnx = this.config.txIni();
			Map<String, Object> mapDatosVenta = new HashMap<String, Object>();
			mapDatosVenta.put("cmedicapro_codprof", codProf);
			mapDatosVenta.put("cmedicapro_codesp", codEsp);
			mapDatosVenta.put("cmedicapro_codpaciente", codPaciente);
			mapDatosVenta.put("cmedicapro_codhorario", codHorario);
			mapDatosVenta.put("cmedicapro_fcita", fechaCita);
			mapDatosVenta.put("cmedicapro_producto", producto);
			mapDatosVenta.put("cmedicapro_precio", precio);
			mapDatosVenta.put("cmedicapro_codorg", Integer.valueOf(1));
			mapDatosVenta.put("cmedicapro_hash", hash);
			mapDatosVenta.put("cmedicapro_estado", Integer.valueOf(1));
			mapDatosVenta.put("cmedicapro_usrregistro", sEmail);
			mapDatosVenta.put("cmedicapro_ipregistro", this.requestData.getRemoteAddress());
			mapDatosVenta.put("cmedicapro_usrauditoria", sEmail);
			mapDatosVenta.put("cmedicapro_ipauditoria", this.requestData.getRemoteAddress());
			SqlUtilData.insert("sch_gestion", "tbl_sia_cmedicapro", mapDatosVenta, cnx);
			this.config.txFin(cnx);
			this.config.cerrarCnx(cnx);
			
			return 1;
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		
		return 0;
	}
	
	public int eliminarVentaWsp (String code){
		try {
			Connection cnx = this.config.txIni();
			Map<String, Object> mapVenta = SqlUtilData.selectUnico("sch_gestion", "tbl_sia_cmedicapro", cnx, "cmedicapro_hash",code);
			if(mapVenta.get("cmedicapro_token") == null) {				
				//Integer estadoVenta = Integer.valueOf(mapVenta.get("cmedicapro_estado").toString());
				SqlUtilData.delete("sch_gestion", "tbl_sia_cmedicapro", "cmedicapro_hash", code , cnx);
				//if(estadoVenta.equals(1)) {					
				//}
			}
			this.config.txFin(cnx);
			this.config.cerrarCnx(cnx);
			return 1;
		} catch (Exception e) {
			e.printStackTrace();
		}
				  
		return 0;
	}
	
    public String obtenerDatosSited(String nroDoc, Integer tipoDoc) {
    	try {
    		String response = "";
        	Connection cnx = this.config.txIni();
        	Map<String, Object> mapOrg = SqlUtil.selectUnico("sch_gestion", "tbl_sia_orgvalor", cnx, "orgvalor_codigo", Integer.valueOf(1));
        	String admision = mapOrg.get("orgvalor_admision").toString();
    		String nroDocumento = mapOrg.get("orgvalor_nrodoc").toString();
  	    	String inputJson = "{\"doConsultante\":\""+ admision  +"\",\"idInstitucion\":\""+nroDocumento+"\",\"nuDocumento\":\""+ nroDoc +"\",\"tiDocumento\":\""+ String.valueOf(tipoDoc).replace("4", "2").replace("7", "3")+"\"}";	
  	        try {	
  	            URL url = new URL("http://200.39.148.126:8180/sofia-ws-common/rs/afl/qoAfiliado");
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
  	            return "No se pudo obtener los datos de la persona.";
  	        }
  	        JsonReader jsonReader = Json.createReader(new StringReader(response));
  	        JsonObject jsonObject = jsonReader.readObject();
  	        String coError = jsonObject.getString("coError");
  	        if(coError.equals("1002")) {
  	        	return "No se han encontrado datos para este documento, revisa los datos correctamente y vuelve a intentarlo.";
  	        }
  	        
  	        return response;
    	}
    	catch (Exception e) {
			e.printStackTrace();
			return "Ocurrio un error";
		}
  
    }
	
	
    public Map<String, Object> wspAutenticacion(String nroDoc, int tipoDoc, int appClient, String numPersona){
		Map<String, Object> mapResponse = null;
		try {
			mapResponse = new HashMap<String, Object>();
			Connection cnx = this.config.txIni();
	      	String response = "";
	      	Map<String, Object> mapOrg = SqlUtil.selectUnico("sch_gestion", "tbl_sia_orgvalor", cnx, "orgvalor_codigo", Integer.valueOf(1));
		 	Date hoy = new Date();
		    Timestamp hoyts = new Timestamp(hoy.getTime());
	        List<Map<String, Object>> lst = null;
	  		Map<String, Object> map = null;
	  		map = new HashMap<String, Object>();
	  		map.put("aplicacion_codigo", Integer.valueOf(appClient));
	  		lst = SqlUtil.select("sch_gestion", "tbl_sys_aplicacion", cnx, map);
	  		if (lst.isEmpty()) {
	  			throw UtilResponse.rsException(Status.UNAUTHORIZED, "El Id de la aplicacion no es valida.");
	  		}    
	  	    
	  	    Map<String, Object> mapPersona = SqlUtilData.selectUnico("sch_gestion", "tbl_man_persona", cnx, "persona_nrodocumento", nroDoc, "persona_tpdocumento", Integer.valueOf(tipoDoc));
  	    	
	  	    Integer codPersona = null;
	  	    if(mapPersona == null){
	  	    	String admision = mapOrg.get("orgvalor_admision").toString();
	  			String nroDocumento = mapOrg.get("orgvalor_nrodoc").toString();    	       
	  	    	String inputJson = "{\"doConsultante\":\""+ admision  +"\",\"idInstitucion\":\""+nroDocumento+"\",\"nuDocumento\":\""+ nroDoc +"\",\"tiDocumento\":\""+ String.valueOf(tipoDoc).replace("4", "2").replace("7", "3")+"\"}";	
	  	        try {	
	  	            URL url = new URL("http://200.39.148.126:8180/sofia-ws-common/rs/afl/qoAfiliado");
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
	  	            String errorResponse ="{\"error\": \"Error al obtener los datos del paciente\"}";
	  	            response = errorResponse;
	  	            throw UtilResponse.rsException(Status.CONFLICT, "No se pudo obtener los datos de la persona.");
	  	        }
	  	        JsonReader jsonReader = Json.createReader(new StringReader(response));
	  	        JsonObject jsonObject = jsonReader.readObject();
	  	        String coError = jsonObject.getString("coError");
	  	        if(coError.equals("1002")) {
	  	        	throw UtilResponse.rsException(Status.CONFLICT, "No se han encontrado datos para este documento, revisa los datos correctamente y vuelve a intentarlo.");
	  	        }
	  	        String apPaterno = jsonObject.getString("apPaterno");
	  	        String apMaterno = jsonObject.isNull("apMaterno") ? "" : jsonObject.getString("apMaterno");
	  	        String noPersona = jsonObject.getString("noPersona");
	  	        String feNacimiento = jsonObject.getString("feNacimiento");
	  	        String deSexo = jsonObject.getString("deSexo");
	  	        String genero = deSexo.equals("2") ? "F" : "M";
	  	        String[] nombres = extraerNombres(noPersona);
	  	        String nombre1 = nombres[0];
	  	        String nombre2 = nombres[1]; 
	  	        System.out.println(apPaterno);
	  	        //mapPersona.clear();
	  	        mapPersona = new HashMap<String, Object>();
	  	    	mapPersona.put("persona_apaterno", apPaterno);
	  	    	mapPersona.put("persona_amaterno", apMaterno);
	  	    	mapPersona.put("persona_nombre1", nombre1);
	  	    	mapPersona.put("persona_nombre2", nombre2);
	  	    	mapPersona.put("persona_sexo", genero);
	  	    	mapPersona.put("persona_tpdocumento", Integer.valueOf(tipoDoc));
	  	    	mapPersona.put("persona_nrodocumento", nroDoc);
	  	    	mapPersona.put("persona_nrocelular", extraerNumeroTelefonico(numPersona));
	  	    	mapPersona.put("persona_direccion", String.valueOf(""));
	  	    	mapPersona.put("persona_email", String.valueOf(""));
	  	    	mapPersona.put("persona_fnacimiento", new java.sql.Date(UtilAppDate.convertStringToDate(feNacimiento, "yyyyMMdd").getTime()));
	  	    	mapPersona.put("persona_usrregistro", appUser);
	  	    	mapPersona.put("persona_ipregistro", this.requestData.getRemoteAddress());
	  	    	mapPersona.put("persona_fregistro", hoyts);
	  	    	mapPersona.put("persona_usrauditoria", appUser);
	  	    	mapPersona.put("persona_ipauditoria", this.requestData.getRemoteAddress());
	  	    	mapPersona.put("persona_fauditoria", hoyts);
	  	    	
	  	    	codPersona = ((Integer)SqlUtilData.insert("sch_gestion", "tbl_man_persona", mapPersona, cnx)).intValue();	  	    	
	  	    }
	  	    else {  	    	
	  	    	codPersona = Integer.valueOf(mapPersona.get("persona_codigo").toString());
	  	    }
	  	    
	  	    Map<String, Object> mapPer = SqlUtilData.selectUnico("sch_gestion", schTblPaciente , cnx, schPacienteNroHistoria, nroDoc);
	  	    Integer famHc = null;
	    	if(mapPer == null){
	    		Map<String, Object> mapPaciente = new HashMap<String, Object>();
	    		mapPaciente.put(schPacienteCod, codPersona);
	    		mapPaciente.put(schPacienteNroHistoria, nroDoc);
	    		mapPaciente.put(schPacienteCodApo, null);
	    		mapPaciente.put(schPacienteCodParentesco, Integer.valueOf(-1));
	    		mapPaciente.put(schPacienteCInformado, Integer.valueOf(0));
	    		mapPaciente.put(schPacienteCodOrg, Integer.valueOf(1));
	    		mapPaciente.put(schPacienteFRegistro, hoyts);
	    		mapPaciente.put(schPacienteUsrReg, appUser);
	    		mapPaciente.put(schPacienteIpReg, this.requestData.getRemoteAddress());
	    		mapPaciente.put(schPacienteFAuditoria, hoyts);
	    		mapPaciente.put(schPacienteUsrAudi, appUser);
	    		mapPaciente.put(schPacienteIpAudi, this.requestData.getRemoteAddress());
	    		/*mapPaciente.put(schPacienteRefAtendido, Integer.valueOf(0));
	    		mapPaciente.put(schPacienteRefFace, Integer.valueOf(0));
	    		mapPaciente.put(schPacienteRefMedico,Integer.valueOf(0));
	    		mapPaciente.put(schPacienteRefOtro,Integer.valueOf(0));
	    		mapPaciente.put(schPacienteRefPersona,Integer.valueOf(0));
	    		mapPaciente.put(schPacienteRefPubli, Integer.valueOf(0));
	    		mapPaciente.put(schPacienteRefRadio, Integer.valueOf(0));
	    		mapPaciente.put(schPacienteRefVolan, Integer.valueOf(0));*/
	    		mapPaciente.put("paciente_valhclinica", Integer.valueOf(0));
	    		
	    		famHc = ((Integer)SqlUtilData.insert("sch_gestion", schTblPaciente, mapPaciente, cnx)).intValue();
	    	}
	    	else {
	    		famHc = Integer.valueOf(mapPer.get("paciente_codigo").toString());
	    	}
	  	    Instant now = Instant.now();
	  	    Map<String, Object> mapPersonaDetail = new HashMap<String, Object>();
	  	    mapPersonaDetail.put("perCod", codPersona);
	  	    mapPersonaDetail.put("perNombre1", mapPersona.get("persona_nombre1"));
	  	    mapPersonaDetail.put("perNombre2", mapPersona.get("persona_nombre2"));
	  	    mapPersonaDetail.put("perApePaterno", mapPersona.get("persona_apaterno"));
	  	 	mapPersonaDetail.put("perApeMaterno", mapPersona.get("persona_amaterno"));
	  	    mapPersonaDetail.put("nroDocumento", mapPersona.get("persona_nrodocumento"));
	  	    mapPersonaDetail.put("pacienteCod", famHc);
	  	    Date expiracion = Date.from(now.plus(tokenExpiracionHoras, ChronoUnit.HOURS));
			String jwtToken = Jwts.builder()
					.claim(sNombre, mapPersona.get("persona_nombre1")+StringUtil.espacio+mapPersona.get("persona_apaterno")+StringUtil.espacio+mapPersona.get("persona_amaterno"))
					.claim(sEmail, mapPersona.get("persona_email"))
					.claim(sPersonaCod, codPersona)
					.claim(sAppCliId, appClient)
					.claim(sPerGenero, mapPersona.get("persona_sexo"))
					.setSubject(sEmail)
					.setId(UUID.randomUUID().toString()).setIssuedAt(Date.from(now))
					.setExpiration(expiracion).signWith(hmacKey).compact();
	  	    this.config.txFin(cnx);
	  	    mapResponse.put(sToken, jwtToken);
			mapResponse.put(sCreacion, Mapo.dateToIso8601(Date.from(now)));
			mapResponse.put(sExpiracion, Mapo.dateToIso8601(expiracion));
			mapResponse.put("personaInfo", mapPersonaDetail);
	  	    return mapResponse;
		} catch (Exception e) {
			e.printStackTrace();
		}
  	    return null;
    }

    
    public String extraerNumeroTelefonico(String numero) {
    	return numero.startsWith("51") && numero.length() > 2 ? numero.substring(2) : "Número no válido";
    }
    
    public String[] extraerNombres(String noPersona) {
        String[] partes = noPersona.trim().split("\\s+");
        String nombre1 = partes.length > 0 ? partes[0] : "";
        String nombre2 = partes.length > 1 ? partes[1] : "";
        return new String[]{nombre1, nombre2};
    }
    
    public String obtenerPrimeraLetra(String noPersona) {
        if (noPersona == null || noPersona.trim().isEmpty()) {
            return "";
        }
        return noPersona.substring(0, 1) + ".";
    }
    
    public String formaterDatePMAM(String hora) {
    	String horaNueva = UtilAppString.completeStringLeft(hora, 5, "0");
    	LocalTime time = LocalTime.parse(horaNueva, DateTimeFormatter.ofPattern("HH:mm"));
    	String sufijo = time.getHour() < 12 ? "a.m." : "p.m.";
    	DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
    	String horaConSufijo = time.format(formatter) + " " + sufijo;
    	return horaConSufijo;
    }
    
    public String formaterDate(String dateString) {
    	LocalDate date = LocalDate.parse(dateString, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    	String day = String.valueOf(date.getDayOfMonth());
    	String month = date.getMonth().getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es"));
    	String year = String.valueOf(date.getYear());
    	String formattedDate = String.format("%s de %s del %s", day, month, year);	
    	return formattedDate;
    }
    
    public String capitalizeFirstLetter(String str) {
        String[] words = str.split(" ");
        StringBuilder capitalizedText = new StringBuilder();
        for (String word : words) {
            if (word.length() > 0) {
                capitalizedText.append(Character.toUpperCase(word.charAt(0)))
                               .append(word.substring(1).toLowerCase())
                               .append(" ");
            }
        }
        return capitalizedText.toString().trim();
    }
    
    public String getNombreMes(int mes) {
        String[] nombresMeses = {
            "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
            "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
        };
        return nombresMeses[mes - 1];
    }
    
    public static String formatearFechaCita(String fecha) {
        SimpleDateFormat formatoEntrada = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat formatoSalida = new SimpleDateFormat("dd/MM/yyyy");
        try {
            Date fechaDate = formatoEntrada.parse(fecha);
            return formatoSalida.format(fechaDate);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public static String encrypt(String data) {
    	try {
    		SecretKeySpec secretKey = new SecretKeySpec(SECRET_KEY_ENCRYPT.getBytes(), TYPE_ENCRYPT);
    		Cipher cipher = Cipher.getInstance(ALGORITHM);
    		cipher.init(Cipher.ENCRYPT_MODE, secretKey);
    		
    		byte[] encryptedData = cipher.doFinal(data.getBytes("UTF-8"));
    		return Base64.getEncoder().encodeToString(encryptedData);			
		} catch (Exception e) {
			return data;
		}
    }

    public static String decrypt(String encryptedData)  {
    	try {			
    		SecretKeySpec secretKey = new SecretKeySpec(SECRET_KEY_ENCRYPT.getBytes(), TYPE_ENCRYPT);
    		Cipher cipher = Cipher.getInstance(ALGORITHM);
    		cipher.init(Cipher.DECRYPT_MODE, secretKey);
    		
    		byte[] decodedData = Base64.getDecoder().decode(encryptedData);
    		byte[] originalData = cipher.doFinal(decodedData);
    		
    		return new String(originalData, "UTF-8");
		} catch (Exception e) {
			return encryptedData;
		}
    }
  
    public Map<String, Object> validarCitaRegistro(String fechaProg, Integer codProf, Integer codHorario, Integer codPaciente) {
  	  Connection cnx = this.config.txIni();
  	  Map<String, Object> response = new HashMap<String, Object>();
  	    String dispoDate = fechaProg.replace("T", " ");
  	    String newDispoDate = dispoDate.replace(":00.0", "");
  	    newDispoDate = newDispoDate.replace("Z", "");
  	    Object[] parametros = new Object[] {Integer.valueOf(codProf), Integer.valueOf(codHorario), newDispoDate };
  	    Map<String, Object> mapHorario= SqlUtilData.execSelectUnico(sValidarHorario, cnx, parametros);
  	    if(mapHorario != null) {
  	        Object cantRegObj = mapHorario.get("cant_reg");
  	        if (cantRegObj != null) {
  	            if (cantRegObj.toString().equals("1")) {
  	        	    this.config.cerrarCnx(cnx);
  	        	    response.put("success", false);
  	        	    response.put("message", "Ya hay una reserva para este horario, selecciona otro.");
  	        	    return response;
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
  	        	    this.config.cerrarCnx(cnx);
  	        	    response.put("success", false);
  	        	    response.put("message", "Tienes un horario programado para esta hora, no puedes agendar otro al mismo tiempo.");
  	        	    return response;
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
  	    	    this.config.cerrarCnx(cnx);
  	    	    response.put("success", false);
  	    	    response.put("message", "Se ha alcanzado el limite de citas para este horario, intenta con otra fecha.");
  	    	    return response;
  	        }
  	    }
  	    
  	    this.config.cerrarCnx(cnx);
  	    response.put("success", true);
  	    response.put("message", "Horario disponible para la recepción");
  	    return response;
    }
    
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
	  private static final String schTblPaciente = "tbl_sia_paciente";
	  
	  private static final String sValidarHorario = "SELECT \r\n"
		  		+ " COUNT (*) AS cant_reg\r\n"
		  		+ "  		FROM\r\n"
		  		+ "  		  sch_gestion.tbl_sia_profhorario PH\r\n"
		  		+ "  		  left join sch_gestion.tbl_sia_cmedica CM ON (PH.profhorario_codigo = CM.cmedica_codhorario)\r\n"
		  		+ "  		WHERE\r\n"
		  		+ "          PH.profhorario_codprof = ?\r\n"
		  		+ "          AND ph.profhorario_codigo = ?\r\n"
		  		+ "  		  AND TO_CHAR(CM.cmedica_fcita, 'YYYY-MM-DD HH24:MI') = ?";
	  
	  private static final String sCitaMismaHora = "SELECT COUNT(*) AS programadas FROM sch_gestion.tbl_sia_cmedica cm WHERE TO_CHAR(cm.cmedica_fcita,'YYYY-MM-DD HH24:MI') = ? AND cm.cmedica_codpaciente = ?";
	  private static final String validarLimiteCitas = "SELECT\r\n"
		  		+ "    COALESCE(count(ci.cmedica_codhorario), 0) AS citas,\r\n"
		  		+ "    ho.profhorario_limite AS limite\r\n"
		  		+ "FROM sch_gestion.tbl_sia_profhorario ho\r\n"
		  		+ "         LEFT JOIN sch_gestion.tbl_sia_cmedica ci ON ci.cmedica_codhorario = ho.profhorario_codigo\r\n"
		  		+ "WHERE ho.profhorario_codigo = ?\r\n"
		  		+ "GROUP BY ho.profhorario_limite;";
	  
		private static final Integer COD_APP_CITAS = 2;
		private static final int tokenExpiracionHoras = 10;
		private static final String sToken = "token";
		private static final String sNombre = "nombre";
		private static final String sEmail = "Whatsapp";
		private static final String sAppCliId = "appCliId";
		private static final String sCreacion = "creacion";
		private static final String sExpiracion = "expiracion";
		private static final String sCuenta = "cuenta";
		private static final String sPassword = "password";
		private static final String sPersonaCod = "persona_codigo";
		private static final String sPerGenero = "perGenero";
    
}

