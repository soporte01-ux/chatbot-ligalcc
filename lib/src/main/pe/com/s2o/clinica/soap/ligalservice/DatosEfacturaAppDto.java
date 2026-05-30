
package pe.com.s2o.clinica.soap.ligalservice;

import java.util.ArrayList;
import java.util.List;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for datosEfacturaAppDto complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="datosEfacturaAppDto">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="adi" type="{http://util.servicios.modulos.luxor.com/}datosEfactAdicionalDto" minOccurs="0"/>
 *         &lt;element name="cab" type="{http://util.servicios.modulos.luxor.com/}datosEfactCabeceraDto" minOccurs="0"/>
 *         &lt;element name="cob" type="{http://util.servicios.modulos.luxor.com/}datosEfactCobroDto" maxOccurs="unbounded" minOccurs="0"/>
 *         &lt;element name="cta" type="{http://util.servicios.modulos.luxor.com/}datosEfactCuentaDto" maxOccurs="unbounded" minOccurs="0"/>
 *         &lt;element name="det" type="{http://util.servicios.modulos.luxor.com/}datosEfactDetalleDto" maxOccurs="unbounded" minOccurs="0"/>
 *         &lt;element name="dscReporte" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="empLogo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="empNombre" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomDocumento" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="tpReporte" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         &lt;element name="urlXml" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "datosEfacturaAppDto", propOrder = {
    "adi",
    "cab",
    "cob",
    "cta",
    "det",
    "dscReporte",
    "empLogo",
    "empNombre",
    "nomDocumento",
    "tpReporte",
    "urlXml"
})
public class DatosEfacturaAppDto {

    protected DatosEfactAdicionalDto adi;
    protected DatosEfactCabeceraDto cab;
    @XmlElement(nillable = true)
    protected List<DatosEfactCobroDto> cob;
    @XmlElement(nillable = true)
    protected List<DatosEfactCuentaDto> cta;
    @XmlElement(nillable = true)
    protected List<DatosEfactDetalleDto> det;
    protected String dscReporte;
    protected String empLogo;
    protected String empNombre;
    protected String nomDocumento;
    protected int tpReporte;
    protected String urlXml;

    /**
     * Gets the value of the adi property.
     * 
     * @return
     *     possible object is
     *     {@link DatosEfactAdicionalDto }
     *     
     */
    public DatosEfactAdicionalDto getAdi() {
        return adi;
    }

    /**
     * Sets the value of the adi property.
     * 
     * @param value
     *     allowed object is
     *     {@link DatosEfactAdicionalDto }
     *     
     */
    public void setAdi(DatosEfactAdicionalDto value) {
        this.adi = value;
    }

    /**
     * Gets the value of the cab property.
     * 
     * @return
     *     possible object is
     *     {@link DatosEfactCabeceraDto }
     *     
     */
    public DatosEfactCabeceraDto getCab() {
        return cab;
    }

    /**
     * Sets the value of the cab property.
     * 
     * @param value
     *     allowed object is
     *     {@link DatosEfactCabeceraDto }
     *     
     */
    public void setCab(DatosEfactCabeceraDto value) {
        this.cab = value;
    }

    /**
     * Gets the value of the cob property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the cob property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getCob().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link DatosEfactCobroDto }
     * 
     * 
     */
    public List<DatosEfactCobroDto> getCob() {
        if (cob == null) {
            cob = new ArrayList<DatosEfactCobroDto>();
        }
        return this.cob;
    }

    /**
     * Gets the value of the cta property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the cta property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getCta().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link DatosEfactCuentaDto }
     * 
     * 
     */
    public List<DatosEfactCuentaDto> getCta() {
        if (cta == null) {
            cta = new ArrayList<DatosEfactCuentaDto>();
        }
        return this.cta;
    }

    /**
     * Gets the value of the det property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the det property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getDet().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link DatosEfactDetalleDto }
     * 
     * 
     */
    public List<DatosEfactDetalleDto> getDet() {
        if (det == null) {
            det = new ArrayList<DatosEfactDetalleDto>();
        }
        return this.det;
    }

    /**
     * Gets the value of the dscReporte property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDscReporte() {
        return dscReporte;
    }

    /**
     * Sets the value of the dscReporte property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDscReporte(String value) {
        this.dscReporte = value;
    }

    /**
     * Gets the value of the empLogo property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getEmpLogo() {
        return empLogo;
    }

    /**
     * Sets the value of the empLogo property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setEmpLogo(String value) {
        this.empLogo = value;
    }

    /**
     * Gets the value of the empNombre property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getEmpNombre() {
        return empNombre;
    }

    /**
     * Sets the value of the empNombre property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setEmpNombre(String value) {
        this.empNombre = value;
    }

    /**
     * Gets the value of the nomDocumento property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNomDocumento() {
        return nomDocumento;
    }

    /**
     * Sets the value of the nomDocumento property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNomDocumento(String value) {
        this.nomDocumento = value;
    }

    /**
     * Gets the value of the tpReporte property.
     * 
     */
    public int getTpReporte() {
        return tpReporte;
    }

    /**
     * Sets the value of the tpReporte property.
     * 
     */
    public void setTpReporte(int value) {
        this.tpReporte = value;
    }

    /**
     * Gets the value of the urlXml property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getUrlXml() {
        return urlXml;
    }

    /**
     * Sets the value of the urlXml property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setUrlXml(String value) {
        this.urlXml = value;
    }

}
