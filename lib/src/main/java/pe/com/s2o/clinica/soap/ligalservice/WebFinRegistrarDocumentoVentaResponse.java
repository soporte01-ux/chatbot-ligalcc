
package pe.com.s2o.clinica.soap.ligalservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for webFinRegistrarDocumentoVentaResponse complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="webFinRegistrarDocumentoVentaResponse">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="return" type="{http://util.servicios.modulos.luxor.com/}datosDocumentoVentaRps" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "webFinRegistrarDocumentoVentaResponse", propOrder = {
    "_return"
})
public class WebFinRegistrarDocumentoVentaResponse {

    @XmlElement(name = "return")
    protected DatosDocumentoVentaRps _return;

    /**
     * Gets the value of the return property.
     * 
     * @return
     *     possible object is
     *     {@link DatosDocumentoVentaRps }
     *     
     */
    public DatosDocumentoVentaRps getReturn() {
        return _return;
    }

    /**
     * Sets the value of the return property.
     * 
     * @param value
     *     allowed object is
     *     {@link DatosDocumentoVentaRps }
     *     
     */
    public void setReturn(DatosDocumentoVentaRps value) {
        this._return = value;
    }

}
