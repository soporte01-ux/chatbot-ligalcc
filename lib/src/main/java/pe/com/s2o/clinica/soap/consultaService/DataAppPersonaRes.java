
package pe.com.s2o.clinica.soap.consultaService;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for dataAppPersonaRes complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="dataAppPersonaRes">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="apPrimero" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="apSegundo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="codTpDocumento" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         &lt;element name="direccion" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="dscTpDocumento" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="fnacimiento" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nombre1" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nombre2" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nroDocumento" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="ubigeo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "dataAppPersonaRes", propOrder = {
    "apPrimero",
    "apSegundo",
    "codTpDocumento",
    "direccion",
    "dscTpDocumento",
    "fnacimiento",
    "nombre1",
    "nombre2",
    "nroDocumento",
    "ubigeo"
})
public class DataAppPersonaRes {

    protected String apPrimero;
    protected String apSegundo;
    protected int codTpDocumento;
    protected String direccion;
    protected String dscTpDocumento;
    protected String fnacimiento;
    protected String nombre1;
    protected String nombre2;
    protected String nroDocumento;
    protected String ubigeo;

    /**
     * Gets the value of the apPrimero property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getApPrimero() {
        return apPrimero;
    }

    /**
     * Sets the value of the apPrimero property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setApPrimero(String value) {
        this.apPrimero = value;
    }

    /**
     * Gets the value of the apSegundo property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getApSegundo() {
        return apSegundo;
    }

    /**
     * Sets the value of the apSegundo property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setApSegundo(String value) {
        this.apSegundo = value;
    }

    /**
     * Gets the value of the codTpDocumento property.
     * 
     */
    public int getCodTpDocumento() {
        return codTpDocumento;
    }

    /**
     * Sets the value of the codTpDocumento property.
     * 
     */
    public void setCodTpDocumento(int value) {
        this.codTpDocumento = value;
    }

    /**
     * Gets the value of the direccion property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDireccion() {
        return direccion;
    }

    /**
     * Sets the value of the direccion property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDireccion(String value) {
        this.direccion = value;
    }

    /**
     * Gets the value of the dscTpDocumento property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDscTpDocumento() {
        return dscTpDocumento;
    }

    /**
     * Sets the value of the dscTpDocumento property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDscTpDocumento(String value) {
        this.dscTpDocumento = value;
    }

    /**
     * Gets the value of the fnacimiento property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getFnacimiento() {
        return fnacimiento;
    }

    /**
     * Sets the value of the fnacimiento property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setFnacimiento(String value) {
        this.fnacimiento = value;
    }

    /**
     * Gets the value of the nombre1 property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNombre1() {
        return nombre1;
    }

    /**
     * Sets the value of the nombre1 property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNombre1(String value) {
        this.nombre1 = value;
    }

    /**
     * Gets the value of the nombre2 property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNombre2() {
        return nombre2;
    }

    /**
     * Sets the value of the nombre2 property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNombre2(String value) {
        this.nombre2 = value;
    }

    /**
     * Gets the value of the nroDocumento property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNroDocumento() {
        return nroDocumento;
    }

    /**
     * Sets the value of the nroDocumento property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNroDocumento(String value) {
        this.nroDocumento = value;
    }

    /**
     * Gets the value of the ubigeo property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getUbigeo() {
        return ubigeo;
    }

    /**
     * Sets the value of the ubigeo property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setUbigeo(String value) {
        this.ubigeo = value;
    }

}
