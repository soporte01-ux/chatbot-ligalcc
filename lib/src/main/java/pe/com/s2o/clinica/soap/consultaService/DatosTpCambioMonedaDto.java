
package pe.com.s2o.clinica.soap.consultaService;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for datosTpCambioMonedaDto complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="datosTpCambioMonedaDto">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="fecCambio" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="fecRefe" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="valCompra" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="valVenta" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "datosTpCambioMonedaDto", propOrder = {
    "fecCambio",
    "fecRefe",
    "valCompra",
    "valVenta"
})
public class DatosTpCambioMonedaDto {

    protected String fecCambio;
    protected String fecRefe;
    protected double valCompra;
    protected double valVenta;

    /**
     * Gets the value of the fecCambio property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getFecCambio() {
        return fecCambio;
    }

    /**
     * Sets the value of the fecCambio property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setFecCambio(String value) {
        this.fecCambio = value;
    }

    /**
     * Gets the value of the fecRefe property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getFecRefe() {
        return fecRefe;
    }

    /**
     * Sets the value of the fecRefe property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setFecRefe(String value) {
        this.fecRefe = value;
    }

    /**
     * Gets the value of the valCompra property.
     * 
     */
    public double getValCompra() {
        return valCompra;
    }

    /**
     * Sets the value of the valCompra property.
     * 
     */
    public void setValCompra(double value) {
        this.valCompra = value;
    }

    /**
     * Gets the value of the valVenta property.
     * 
     */
    public double getValVenta() {
        return valVenta;
    }

    /**
     * Sets the value of the valVenta property.
     * 
     */
    public void setValVenta(double value) {
        this.valVenta = value;
    }

}
