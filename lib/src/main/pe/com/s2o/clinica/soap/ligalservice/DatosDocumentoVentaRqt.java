
package pe.com.s2o.clinica.soap.ligalservice;

import java.util.ArrayList;
import java.util.List;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for datosDocumentoVentaRqt complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="datosDocumentoVentaRqt">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="detalleProd" type="{http://util.servicios.modulos.luxor.com/}datosDocumentoVentaDetRqt" maxOccurs="unbounded" minOccurs="0"/>
 *         &lt;element name="dirEntidad" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="dscEntidad" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nroDocEntidad" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="numero" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="serie" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="strFemision" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="strFvencto" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="tpDocEntidad" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         &lt;element name="tpDocumento" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         &lt;element name="tpEntidad" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         &lt;element name="tpFormaCobro" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         &lt;element name="tpMoneda" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         &lt;element name="valorAfecto" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="valorIgv" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="valorInafecto" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "datosDocumentoVentaRqt", propOrder = {
    "detalleProd",
    "dirEntidad",
    "dscEntidad",
    "nroDocEntidad",
    "numero",
    "serie",
    "strFemision",
    "strFvencto",
    "tpDocEntidad",
    "tpDocumento",
    "tpEntidad",
    "tpFormaCobro",
    "tpMoneda",
    "valorAfecto",
    "valorIgv",
    "valorInafecto"
})
public class DatosDocumentoVentaRqt {

    @XmlElement(nillable = true)
    protected List<DatosDocumentoVentaDetRqt> detalleProd;
    protected String dirEntidad;
    protected String dscEntidad;
    protected String nroDocEntidad;
    protected String numero;
    protected String serie;
    protected String strFemision;
    protected String strFvencto;
    protected int tpDocEntidad;
    protected int tpDocumento;
    protected int tpEntidad;
    protected int tpFormaCobro;
    protected int tpMoneda;
    protected double valorAfecto;
    protected double valorIgv;
    protected double valorInafecto;

    /**
     * Gets the value of the detalleProd property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the detalleProd property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getDetalleProd().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link DatosDocumentoVentaDetRqt }
     * 
     * 
     */
    public List<DatosDocumentoVentaDetRqt> getDetalleProd() {
        if (detalleProd == null) {
            detalleProd = new ArrayList<DatosDocumentoVentaDetRqt>();
        }
        return this.detalleProd;
    }

    /**
     * Gets the value of the dirEntidad property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDirEntidad() {
        return dirEntidad;
    }

    /**
     * Sets the value of the dirEntidad property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDirEntidad(String value) {
        this.dirEntidad = value;
    }

    /**
     * Gets the value of the dscEntidad property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDscEntidad() {
        return dscEntidad;
    }

    /**
     * Sets the value of the dscEntidad property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDscEntidad(String value) {
        this.dscEntidad = value;
    }

    /**
     * Gets the value of the nroDocEntidad property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNroDocEntidad() {
        return nroDocEntidad;
    }

    /**
     * Sets the value of the nroDocEntidad property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNroDocEntidad(String value) {
        this.nroDocEntidad = value;
    }

    /**
     * Gets the value of the numero property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNumero() {
        return numero;
    }

    /**
     * Sets the value of the numero property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNumero(String value) {
        this.numero = value;
    }

    /**
     * Gets the value of the serie property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getSerie() {
        return serie;
    }

    /**
     * Sets the value of the serie property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setSerie(String value) {
        this.serie = value;
    }

    /**
     * Gets the value of the strFemision property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getStrFemision() {
        return strFemision;
    }

    /**
     * Sets the value of the strFemision property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setStrFemision(String value) {
        this.strFemision = value;
    }

    /**
     * Gets the value of the strFvencto property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getStrFvencto() {
        return strFvencto;
    }

    /**
     * Sets the value of the strFvencto property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setStrFvencto(String value) {
        this.strFvencto = value;
    }

    /**
     * Gets the value of the tpDocEntidad property.
     * 
     */
    public int getTpDocEntidad() {
        return tpDocEntidad;
    }

    /**
     * Sets the value of the tpDocEntidad property.
     * 
     */
    public void setTpDocEntidad(int value) {
        this.tpDocEntidad = value;
    }

    /**
     * Gets the value of the tpDocumento property.
     * 
     */
    public int getTpDocumento() {
        return tpDocumento;
    }

    /**
     * Sets the value of the tpDocumento property.
     * 
     */
    public void setTpDocumento(int value) {
        this.tpDocumento = value;
    }

    /**
     * Gets the value of the tpEntidad property.
     * 
     */
    public int getTpEntidad() {
        return tpEntidad;
    }

    /**
     * Sets the value of the tpEntidad property.
     * 
     */
    public void setTpEntidad(int value) {
        this.tpEntidad = value;
    }

    /**
     * Gets the value of the tpFormaCobro property.
     * 
     */
    public int getTpFormaCobro() {
        return tpFormaCobro;
    }

    /**
     * Sets the value of the tpFormaCobro property.
     * 
     */
    public void setTpFormaCobro(int value) {
        this.tpFormaCobro = value;
    }

    /**
     * Gets the value of the tpMoneda property.
     * 
     */
    public int getTpMoneda() {
        return tpMoneda;
    }

    /**
     * Sets the value of the tpMoneda property.
     * 
     */
    public void setTpMoneda(int value) {
        this.tpMoneda = value;
    }

    /**
     * Gets the value of the valorAfecto property.
     * 
     */
    public double getValorAfecto() {
        return valorAfecto;
    }

    /**
     * Sets the value of the valorAfecto property.
     * 
     */
    public void setValorAfecto(double value) {
        this.valorAfecto = value;
    }

    /**
     * Gets the value of the valorIgv property.
     * 
     */
    public double getValorIgv() {
        return valorIgv;
    }

    /**
     * Sets the value of the valorIgv property.
     * 
     */
    public void setValorIgv(double value) {
        this.valorIgv = value;
    }

    /**
     * Gets the value of the valorInafecto property.
     * 
     */
    public double getValorInafecto() {
        return valorInafecto;
    }

    /**
     * Sets the value of the valorInafecto property.
     * 
     */
    public void setValorInafecto(double value) {
        this.valorInafecto = value;
    }

}
