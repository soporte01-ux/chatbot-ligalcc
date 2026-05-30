/**
 * DatosEspMedicaDto.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package com.lobo.interfaz.gestion.web.ws;

public class DatosEspMedicaDto  implements java.io.Serializable {
    private java.lang.String creacionFecha;

    private java.lang.String creacionIp;

    private java.lang.String creacionUsuario;

    private int especialidadCodigo;

    private java.lang.String especialidadDescripcion;

    private int paCodigo;

    private int tipoGuardado;

    public DatosEspMedicaDto() {
    }

    public DatosEspMedicaDto(
           java.lang.String creacionFecha,
           java.lang.String creacionIp,
           java.lang.String creacionUsuario,
           int especialidadCodigo,
           java.lang.String especialidadDescripcion,
           int paCodigo,
           int tipoGuardado) {
           this.creacionFecha = creacionFecha;
           this.creacionIp = creacionIp;
           this.creacionUsuario = creacionUsuario;
           this.especialidadCodigo = especialidadCodigo;
           this.especialidadDescripcion = especialidadDescripcion;
           this.paCodigo = paCodigo;
           this.tipoGuardado = tipoGuardado;
    }


    /**
     * Gets the creacionFecha value for this DatosEspMedicaDto.
     * 
     * @return creacionFecha
     */
    public java.lang.String getCreacionFecha() {
        return creacionFecha;
    }


    /**
     * Sets the creacionFecha value for this DatosEspMedicaDto.
     * 
     * @param creacionFecha
     */
    public void setCreacionFecha(java.lang.String creacionFecha) {
        this.creacionFecha = creacionFecha;
    }


    /**
     * Gets the creacionIp value for this DatosEspMedicaDto.
     * 
     * @return creacionIp
     */
    public java.lang.String getCreacionIp() {
        return creacionIp;
    }


    /**
     * Sets the creacionIp value for this DatosEspMedicaDto.
     * 
     * @param creacionIp
     */
    public void setCreacionIp(java.lang.String creacionIp) {
        this.creacionIp = creacionIp;
    }


    /**
     * Gets the creacionUsuario value for this DatosEspMedicaDto.
     * 
     * @return creacionUsuario
     */
    public java.lang.String getCreacionUsuario() {
        return creacionUsuario;
    }


    /**
     * Sets the creacionUsuario value for this DatosEspMedicaDto.
     * 
     * @param creacionUsuario
     */
    public void setCreacionUsuario(java.lang.String creacionUsuario) {
        this.creacionUsuario = creacionUsuario;
    }


    /**
     * Gets the especialidadCodigo value for this DatosEspMedicaDto.
     * 
     * @return especialidadCodigo
     */
    public int getEspecialidadCodigo() {
        return especialidadCodigo;
    }


    /**
     * Sets the especialidadCodigo value for this DatosEspMedicaDto.
     * 
     * @param especialidadCodigo
     */
    public void setEspecialidadCodigo(int especialidadCodigo) {
        this.especialidadCodigo = especialidadCodigo;
    }


    /**
     * Gets the especialidadDescripcion value for this DatosEspMedicaDto.
     * 
     * @return especialidadDescripcion
     */
    public java.lang.String getEspecialidadDescripcion() {
        return especialidadDescripcion;
    }


    /**
     * Sets the especialidadDescripcion value for this DatosEspMedicaDto.
     * 
     * @param especialidadDescripcion
     */
    public void setEspecialidadDescripcion(java.lang.String especialidadDescripcion) {
        this.especialidadDescripcion = especialidadDescripcion;
    }


    /**
     * Gets the paCodigo value for this DatosEspMedicaDto.
     * 
     * @return paCodigo
     */
    public int getPaCodigo() {
        return paCodigo;
    }


    /**
     * Sets the paCodigo value for this DatosEspMedicaDto.
     * 
     * @param paCodigo
     */
    public void setPaCodigo(int paCodigo) {
        this.paCodigo = paCodigo;
    }


    /**
     * Gets the tipoGuardado value for this DatosEspMedicaDto.
     * 
     * @return tipoGuardado
     */
    public int getTipoGuardado() {
        return tipoGuardado;
    }


    /**
     * Sets the tipoGuardado value for this DatosEspMedicaDto.
     * 
     * @param tipoGuardado
     */
    public void setTipoGuardado(int tipoGuardado) {
        this.tipoGuardado = tipoGuardado;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof DatosEspMedicaDto)) return false;
        DatosEspMedicaDto other = (DatosEspMedicaDto) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.creacionFecha==null && other.getCreacionFecha()==null) || 
             (this.creacionFecha!=null &&
              this.creacionFecha.equals(other.getCreacionFecha()))) &&
            ((this.creacionIp==null && other.getCreacionIp()==null) || 
             (this.creacionIp!=null &&
              this.creacionIp.equals(other.getCreacionIp()))) &&
            ((this.creacionUsuario==null && other.getCreacionUsuario()==null) || 
             (this.creacionUsuario!=null &&
              this.creacionUsuario.equals(other.getCreacionUsuario()))) &&
            this.especialidadCodigo == other.getEspecialidadCodigo() &&
            ((this.especialidadDescripcion==null && other.getEspecialidadDescripcion()==null) || 
             (this.especialidadDescripcion!=null &&
              this.especialidadDescripcion.equals(other.getEspecialidadDescripcion()))) &&
            this.paCodigo == other.getPaCodigo() &&
            this.tipoGuardado == other.getTipoGuardado();
        __equalsCalc = null;
        return _equals;
    }

    private boolean __hashCodeCalc = false;
    public synchronized int hashCode() {
        if (__hashCodeCalc) {
            return 0;
        }
        __hashCodeCalc = true;
        int _hashCode = 1;
        if (getCreacionFecha() != null) {
            _hashCode += getCreacionFecha().hashCode();
        }
        if (getCreacionIp() != null) {
            _hashCode += getCreacionIp().hashCode();
        }
        if (getCreacionUsuario() != null) {
            _hashCode += getCreacionUsuario().hashCode();
        }
        _hashCode += getEspecialidadCodigo();
        if (getEspecialidadDescripcion() != null) {
            _hashCode += getEspecialidadDescripcion().hashCode();
        }
        _hashCode += getPaCodigo();
        _hashCode += getTipoGuardado();
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(DatosEspMedicaDto.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.web.gestion.interfaz.lobo.com/", "datosEspMedicaDto"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("creacionFecha");
        elemField.setXmlName(new javax.xml.namespace.QName("", "creacionFecha"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("creacionIp");
        elemField.setXmlName(new javax.xml.namespace.QName("", "creacionIp"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("creacionUsuario");
        elemField.setXmlName(new javax.xml.namespace.QName("", "creacionUsuario"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("especialidadCodigo");
        elemField.setXmlName(new javax.xml.namespace.QName("", "especialidadCodigo"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("especialidadDescripcion");
        elemField.setXmlName(new javax.xml.namespace.QName("", "especialidadDescripcion"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("paCodigo");
        elemField.setXmlName(new javax.xml.namespace.QName("", "paCodigo"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("tipoGuardado");
        elemField.setXmlName(new javax.xml.namespace.QName("", "tipoGuardado"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
    }

    /**
     * Return type metadata object
     */
    public static org.apache.axis.description.TypeDesc getTypeDesc() {
        return typeDesc;
    }

    /**
     * Get Custom Serializer
     */
    public static org.apache.axis.encoding.Serializer getSerializer(
           java.lang.String mechType, 
           java.lang.Class _javaType,  
           javax.xml.namespace.QName _xmlType) {
        return 
          new  org.apache.axis.encoding.ser.BeanSerializer(
            _javaType, _xmlType, typeDesc);
    }

    /**
     * Get Custom Deserializer
     */
    public static org.apache.axis.encoding.Deserializer getDeserializer(
           java.lang.String mechType, 
           java.lang.Class _javaType,  
           javax.xml.namespace.QName _xmlType) {
        return 
          new  org.apache.axis.encoding.ser.BeanDeserializer(
            _javaType, _xmlType, typeDesc);
    }

}
