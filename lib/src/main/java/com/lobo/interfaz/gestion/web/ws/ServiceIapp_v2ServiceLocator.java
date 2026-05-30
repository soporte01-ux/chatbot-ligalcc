/**
 * ServiceIapp_v2ServiceLocator.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package com.lobo.interfaz.gestion.web.ws;

public class ServiceIapp_v2ServiceLocator extends org.apache.axis.client.Service implements com.lobo.interfaz.gestion.web.ws.ServiceIapp_v2Service {

    public ServiceIapp_v2ServiceLocator() {
    }


    public ServiceIapp_v2ServiceLocator(org.apache.axis.EngineConfiguration config) {
        super(config);
    }

    public ServiceIapp_v2ServiceLocator(java.lang.String wsdlLoc, javax.xml.namespace.QName sName) throws javax.xml.rpc.ServiceException {
        super(wsdlLoc, sName);
    }

    // Use to get a proxy class for ServiceIapp_v2Port
    private java.lang.String ServiceIapp_v2Port_address = "http://200.39.148.200:7071/ServiceIapp_v2Service/ServiceIapp_v2";

    public java.lang.String getServiceIapp_v2PortAddress() {
        return ServiceIapp_v2Port_address;
    }

    // The WSDD service name defaults to the port name.
    private java.lang.String ServiceIapp_v2PortWSDDServiceName = "ServiceIapp_v2Port";

    public java.lang.String getServiceIapp_v2PortWSDDServiceName() {
        return ServiceIapp_v2PortWSDDServiceName;
    }

    public void setServiceIapp_v2PortWSDDServiceName(java.lang.String name) {
        ServiceIapp_v2PortWSDDServiceName = name;
    }

    public com.lobo.interfaz.gestion.web.ws.ServiceIapp_v2 getServiceIapp_v2Port() throws javax.xml.rpc.ServiceException {
       java.net.URL endpoint;
        try {
            endpoint = new java.net.URL(ServiceIapp_v2Port_address);
        }
        catch (java.net.MalformedURLException e) {
            throw new javax.xml.rpc.ServiceException(e);
        }
        return getServiceIapp_v2Port(endpoint);
    }

    public com.lobo.interfaz.gestion.web.ws.ServiceIapp_v2 getServiceIapp_v2Port(java.net.URL portAddress) throws javax.xml.rpc.ServiceException {
        try {
            com.lobo.interfaz.gestion.web.ws.ServiceIapp_v2PortBindingStub _stub = new com.lobo.interfaz.gestion.web.ws.ServiceIapp_v2PortBindingStub(portAddress, this);
            _stub.setPortName(getServiceIapp_v2PortWSDDServiceName());
            return _stub;
        }
        catch (org.apache.axis.AxisFault e) {
            return null;
        }
    }

    public void setServiceIapp_v2PortEndpointAddress(java.lang.String address) {
        ServiceIapp_v2Port_address = address;
    }

    /**
     * For the given interface, get the stub implementation.
     * If this service has no port for the given interface,
     * then ServiceException is thrown.
     */
    public java.rmi.Remote getPort(Class serviceEndpointInterface) throws javax.xml.rpc.ServiceException {
        try {
            if (com.lobo.interfaz.gestion.web.ws.ServiceIapp_v2.class.isAssignableFrom(serviceEndpointInterface)) {
                com.lobo.interfaz.gestion.web.ws.ServiceIapp_v2PortBindingStub _stub = new com.lobo.interfaz.gestion.web.ws.ServiceIapp_v2PortBindingStub(new java.net.URL(ServiceIapp_v2Port_address), this);
                _stub.setPortName(getServiceIapp_v2PortWSDDServiceName());
                return _stub;
            }
        }
        catch (java.lang.Throwable t) {
            throw new javax.xml.rpc.ServiceException(t);
        }
        throw new javax.xml.rpc.ServiceException("There is no stub implementation for the interface:  " + (serviceEndpointInterface == null ? "null" : serviceEndpointInterface.getName()));
    }

    /**
     * For the given interface, get the stub implementation.
     * If this service has no port for the given interface,
     * then ServiceException is thrown.
     */
    public java.rmi.Remote getPort(javax.xml.namespace.QName portName, Class serviceEndpointInterface) throws javax.xml.rpc.ServiceException {
        if (portName == null) {
            return getPort(serviceEndpointInterface);
        }
        java.lang.String inputPortName = portName.getLocalPart();
        if ("ServiceIapp_v2Port".equals(inputPortName)) {
            return getServiceIapp_v2Port();
        }
        else  {
            java.rmi.Remote _stub = getPort(serviceEndpointInterface);
            ((org.apache.axis.client.Stub) _stub).setPortName(portName);
            return _stub;
        }
    }

    public javax.xml.namespace.QName getServiceName() {
        return new javax.xml.namespace.QName("http://ws.web.gestion.interfaz.lobo.com/", "ServiceIapp_v2Service");
    }

    private java.util.HashSet ports = null;

    public java.util.Iterator getPorts() {
        if (ports == null) {
            ports = new java.util.HashSet();
            ports.add(new javax.xml.namespace.QName("http://ws.web.gestion.interfaz.lobo.com/", "ServiceIapp_v2Port"));
        }
        return ports.iterator();
    }

    /**
    * Set the endpoint address for the specified port name.
    */
    public void setEndpointAddress(java.lang.String portName, java.lang.String address) throws javax.xml.rpc.ServiceException {
        
if ("ServiceIapp_v2Port".equals(portName)) {
            setServiceIapp_v2PortEndpointAddress(address);
        }
        else 
{ // Unknown Port Name
            throw new javax.xml.rpc.ServiceException(" Cannot set Endpoint Address for Unknown Port" + portName);
        }
    }

    /**
    * Set the endpoint address for the specified port name.
    */
    public void setEndpointAddress(javax.xml.namespace.QName portName, java.lang.String address) throws javax.xml.rpc.ServiceException {
        setEndpointAddress(portName.getLocalPart(), address);
    }

}
