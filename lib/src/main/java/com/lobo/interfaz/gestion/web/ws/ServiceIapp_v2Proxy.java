package com.lobo.interfaz.gestion.web.ws;

public class ServiceIapp_v2Proxy implements com.lobo.interfaz.gestion.web.ws.ServiceIapp_v2 {
  private String _endpoint = null;
  private com.lobo.interfaz.gestion.web.ws.ServiceIapp_v2 serviceIapp_v2 = null;
  
  public ServiceIapp_v2Proxy() {
    _initServiceIapp_v2Proxy();
  }
  
  public ServiceIapp_v2Proxy(String endpoint) {
    _endpoint = endpoint;
    _initServiceIapp_v2Proxy();
  }
  
  private void _initServiceIapp_v2Proxy() {
    try {
      serviceIapp_v2 = (new com.lobo.interfaz.gestion.web.ws.ServiceIapp_v2ServiceLocator()).getServiceIapp_v2Port();
      if (serviceIapp_v2 != null) {
        if (_endpoint != null)
          ((javax.xml.rpc.Stub)serviceIapp_v2)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
        else
          _endpoint = (String)((javax.xml.rpc.Stub)serviceIapp_v2)._getProperty("javax.xml.rpc.service.endpoint.address");
      }
      
    }
    catch (javax.xml.rpc.ServiceException serviceException) {}
  }
  
  public String getEndpoint() {
    return _endpoint;
  }
  
  public void setEndpoint(String endpoint) {
    _endpoint = endpoint;
    if (serviceIapp_v2 != null)
      ((javax.xml.rpc.Stub)serviceIapp_v2)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
    
  }
  
  public com.lobo.interfaz.gestion.web.ws.ServiceIapp_v2 getServiceIapp_v2() {
    if (serviceIapp_v2 == null)
      _initServiceIapp_v2Proxy();
    return serviceIapp_v2;
  }
  
  public java.lang.String validarInicioSesion(java.lang.String id, java.lang.String key) throws java.rmi.RemoteException{
    if (serviceIapp_v2 == null)
      _initServiceIapp_v2Proxy();
    return serviceIapp_v2.validarInicioSesion(id, key);
  }
  
  public java.lang.String consultarProgramacionHorario(java.lang.String id, java.lang.String key, java.lang.String fecha) throws java.rmi.RemoteException{
    if (serviceIapp_v2 == null)
      _initServiceIapp_v2Proxy();
    return serviceIapp_v2.consultarProgramacionHorario(id, key, fecha);
  }
  
  public java.lang.String consultarAgendaPacientes(java.lang.String id, java.lang.String key, java.lang.String fecha) throws java.rmi.RemoteException{
    if (serviceIapp_v2 == null)
      _initServiceIapp_v2Proxy();
    return serviceIapp_v2.consultarAgendaPacientes(id, key, fecha);
  }
  
  public java.lang.String consultarCantAgendaPacientes(java.lang.String id, java.lang.String key, java.lang.String fecha) throws java.rmi.RemoteException{
    if (serviceIapp_v2 == null)
      _initServiceIapp_v2Proxy();
    return serviceIapp_v2.consultarCantAgendaPacientes(id, key, fecha);
  }
  
  public int administrarIUProfAtencion(int tipo, com.lobo.interfaz.gestion.web.ws.DatosProfAtencionDto data) throws java.rmi.RemoteException{
    if (serviceIapp_v2 == null)
      _initServiceIapp_v2Proxy();
    return serviceIapp_v2.administrarIUProfAtencion(tipo, data);
  }
  
  public int administrarIUCitaMedica(int tipo, com.lobo.interfaz.gestion.web.ws.DatosCitaMedicaDto data) throws java.rmi.RemoteException{
    if (serviceIapp_v2 == null)
      _initServiceIapp_v2Proxy();
    return serviceIapp_v2.administrarIUCitaMedica(tipo, data);
  }
  
  public java.lang.String administrarIDEspMedica(int tipo, com.lobo.interfaz.gestion.web.ws.DatosEspMedicaDto data) throws java.rmi.RemoteException{
    if (serviceIapp_v2 == null)
      _initServiceIapp_v2Proxy();
    return serviceIapp_v2.administrarIDEspMedica(tipo, data);
  }
  
  public int administrarIDProgHorario(int tipo, com.lobo.interfaz.gestion.web.ws.DatosProgHorarioDto data) throws java.rmi.RemoteException{
    if (serviceIapp_v2 == null)
      _initServiceIapp_v2Proxy();
    return serviceIapp_v2.administrarIDProgHorario(tipo, data);
  }
  
  public int administrarIUProgramacionQuirofano(int tipo, com.lobo.interfaz.gestion.web.ws.DatosQuirofanoDto data) throws java.rmi.RemoteException{
    if (serviceIapp_v2 == null)
      _initServiceIapp_v2Proxy();
    return serviceIapp_v2.administrarIUProgramacionQuirofano(tipo, data);
  }
  
  public java.lang.String consultarCantQuirofanoPacientes(java.lang.String id, java.lang.String key, java.lang.String fecha) throws java.rmi.RemoteException{
    if (serviceIapp_v2 == null)
      _initServiceIapp_v2Proxy();
    return serviceIapp_v2.consultarCantQuirofanoPacientes(id, key, fecha);
  }
  
  public java.lang.String consultarAgendaPacientesQuirofano(java.lang.String id, java.lang.String key, java.lang.String fecha) throws java.rmi.RemoteException{
    if (serviceIapp_v2 == null)
      _initServiceIapp_v2Proxy();
    return serviceIapp_v2.consultarAgendaPacientesQuirofano(id, key, fecha);
  }
  
  public java.lang.String consultarProgramacionHorarioQuirofano(java.lang.String id, java.lang.String key, java.lang.String fecha) throws java.rmi.RemoteException{
    if (serviceIapp_v2 == null)
      _initServiceIapp_v2Proxy();
    return serviceIapp_v2.consultarProgramacionHorarioQuirofano(id, key, fecha);
  }
  
  public java.lang.String consultarDirectorioTodos(java.lang.String id, java.lang.String key) throws java.rmi.RemoteException{
    if (serviceIapp_v2 == null)
      _initServiceIapp_v2Proxy();
    return serviceIapp_v2.consultarDirectorioTodos(id, key);
  }
  
  public java.lang.String consultarCierres(java.lang.String id, java.lang.String key) throws java.rmi.RemoteException{
    if (serviceIapp_v2 == null)
      _initServiceIapp_v2Proxy();
    return serviceIapp_v2.consultarCierres(id, key);
  }
  
  public java.lang.String consultarMensajeActivo(java.lang.String id, java.lang.String key, java.lang.String tipo) throws java.rmi.RemoteException{
    if (serviceIapp_v2 == null)
      _initServiceIapp_v2Proxy();
    return serviceIapp_v2.consultarMensajeActivo(id, key, tipo);
  }
  
  public java.lang.String registrarTokenId(java.lang.String id, java.lang.String key, java.lang.String token) throws java.rmi.RemoteException{
    if (serviceIapp_v2 == null)
      _initServiceIapp_v2Proxy();
    return serviceIapp_v2.registrarTokenId(id, key, token);
  }
  
  
}