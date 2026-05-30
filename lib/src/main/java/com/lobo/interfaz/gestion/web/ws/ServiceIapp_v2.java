/**
 * ServiceIapp_v2.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package com.lobo.interfaz.gestion.web.ws;

public interface ServiceIapp_v2 extends java.rmi.Remote {
    public java.lang.String validarInicioSesion(java.lang.String id, java.lang.String key) throws java.rmi.RemoteException;
    public java.lang.String consultarProgramacionHorario(java.lang.String id, java.lang.String key, java.lang.String fecha) throws java.rmi.RemoteException;
    public java.lang.String consultarAgendaPacientes(java.lang.String id, java.lang.String key, java.lang.String fecha) throws java.rmi.RemoteException;
    public java.lang.String consultarCantAgendaPacientes(java.lang.String id, java.lang.String key, java.lang.String fecha) throws java.rmi.RemoteException;
    public int administrarIUProfAtencion(int tipo, com.lobo.interfaz.gestion.web.ws.DatosProfAtencionDto data) throws java.rmi.RemoteException;
    public int administrarIUCitaMedica(int tipo, com.lobo.interfaz.gestion.web.ws.DatosCitaMedicaDto data) throws java.rmi.RemoteException;
    public java.lang.String administrarIDEspMedica(int tipo, com.lobo.interfaz.gestion.web.ws.DatosEspMedicaDto data) throws java.rmi.RemoteException;
    public int administrarIDProgHorario(int tipo, com.lobo.interfaz.gestion.web.ws.DatosProgHorarioDto data) throws java.rmi.RemoteException;
    public int administrarIUProgramacionQuirofano(int tipo, com.lobo.interfaz.gestion.web.ws.DatosQuirofanoDto data) throws java.rmi.RemoteException;
    public java.lang.String consultarCantQuirofanoPacientes(java.lang.String id, java.lang.String key, java.lang.String fecha) throws java.rmi.RemoteException;
    public java.lang.String consultarAgendaPacientesQuirofano(java.lang.String id, java.lang.String key, java.lang.String fecha) throws java.rmi.RemoteException;
    public java.lang.String consultarProgramacionHorarioQuirofano(java.lang.String id, java.lang.String key, java.lang.String fecha) throws java.rmi.RemoteException;
    public java.lang.String consultarDirectorioTodos(java.lang.String id, java.lang.String key) throws java.rmi.RemoteException;
    public java.lang.String consultarCierres(java.lang.String id, java.lang.String key) throws java.rmi.RemoteException;
    public java.lang.String consultarMensajeActivo(java.lang.String id, java.lang.String key, java.lang.String tipo) throws java.rmi.RemoteException;
    public java.lang.String registrarTokenId(java.lang.String id, java.lang.String key, java.lang.String token) throws java.rmi.RemoteException;
}
