
package pe.com.s2o.clinica.soap.ligalservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for datosEfactAdicionalDto complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="datosEfactAdicionalDto">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="coaseguro" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="codAmedico" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         &lt;element name="deducible" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomAseguro" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomEmpresa" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomPersona" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomPnegocio" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomUsuario" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nroDocumento" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nroHc" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="oaItem" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="preventa" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="referencia" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="tpPaciente" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "datosEfactAdicionalDto", propOrder = {
    "coaseguro",
    "codAmedico",
    "deducible",
    "nomAseguro",
    "nomEmpresa",
    "nomPersona",
    "nomPnegocio",
    "nomUsuario",
    "nroDocumento",
    "nroHc",
    "oaItem",
    "preventa",
    "referencia",
    "tpPaciente"
})
public class DatosEfactAdicionalDto {

    protected String coaseguro;
    protected int codAmedico;
    protected String deducible;
    protected String nomAseguro;
    protected String nomEmpresa;
    protected String nomPersona;
    protected String nomPnegocio;
    protected String nomUsuario;
    protected String nroDocumento;
    protected String nroHc;
    protected String oaItem;
    protected String preventa;
    protected String referencia;
    protected String tpPaciente;

    /**
     * Gets the value of the coaseguro property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCoaseguro() {
        return coaseguro;
    }

    /**
     * Sets the value of the coaseguro property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCoaseguro(String value) {
        this.coaseguro = value;
    }

    /**
     * Gets the value of the codAmedico property.
     * 
     */
    public int getCodAmedico() {
        return codAmedico;
    }

    /**
     * Sets the value of the codAmedico property.
     * 
     */
    public void setCodAmedico(int value) {
        this.codAmedico = value;
    }

    /**
     * Gets the value of the deducible property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDeducible() {
        return deducible;
    }

    /**
     * Sets the value of the deducible property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDeducible(String value) {
        this.deducible = value;
    }

    /**
     * Gets the value of the nomAseguro property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNomAseguro() {
        return nomAseguro;
    }

    /**
     * Sets the value of the nomAseguro property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNomAseguro(String value) {
        this.nomAseguro = value;
    }

    /**
     * Gets the value of the nomEmpresa property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNomEmpresa() {
        return nomEmpresa;
    }

    /**
     * Sets the value of the nomEmpresa property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNomEmpresa(String value) {
        this.nomEmpresa = value;
    }

    /**
     * Gets the value of the nomPersona property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNomPersona() {
        return nomPersona;
    }

    /**
     * Sets the value of the nomPersona property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNomPersona(String value) {
        this.nomPersona = value;
    }

    /**
     * Gets the value of the nomPnegocio property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNomPnegocio() {
        return nomPnegocio;
    }

    /**
     * Sets the value of the nomPnegocio property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNomPnegocio(String value) {
        this.nomPnegocio = value;
    }

    /**
     * Gets the value of the nomUsuario property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNomUsuario() {
        return nomUsuario;
    }

    /**
     * Sets the value of the nomUsuario property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNomUsuario(String value) {
        this.nomUsuario = value;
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
     * Gets the value of the nroHc property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNroHc() {
        return nroHc;
    }

    /**
     * Sets the value of the nroHc property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNroHc(String value) {
        this.nroHc = value;
    }

    /**
     * Gets the value of the oaItem property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getOaItem() {
        return oaItem;
    }

    /**
     * Sets the value of the oaItem property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setOaItem(String value) {
        this.oaItem = value;
    }

    /**
     * Gets the value of the preventa property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getPreventa() {
        return preventa;
    }

    /**
     * Sets the value of the preventa property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setPreventa(String value) {
        this.preventa = value;
    }

    /**
     * Gets the value of the referencia property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getReferencia() {
        return referencia;
    }

    /**
     * Sets the value of the referencia property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setReferencia(String value) {
        this.referencia = value;
    }

    /**
     * Gets the value of the tpPaciente property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getTpPaciente() {
        return tpPaciente;
    }

    /**
     * Sets the value of the tpPaciente property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setTpPaciente(String value) {
        this.tpPaciente = value;
    }

}
