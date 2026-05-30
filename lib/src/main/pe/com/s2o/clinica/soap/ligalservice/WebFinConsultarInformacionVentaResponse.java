
package pe.com.s2o.clinica.soap.ligalservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for webFinConsultarInformacionVentaResponse complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="webFinConsultarInformacionVentaResponse">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="return" type="{http://util.servicios.modulos.luxor.com/}validarConsultaDocVntRps" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "webFinConsultarInformacionVentaResponse", propOrder = {
    "_return"
})
public class WebFinConsultarInformacionVentaResponse {

    @XmlElement(name = "return")
    protected ValidarConsultaDocVntRps _return;

    /**
     * Gets the value of the return property.
     * 
     * @return
     *     possible object is
     *     {@link ValidarConsultaDocVntRps }
     *     
     */
    public ValidarConsultaDocVntRps getReturn() {
        return _return;
    }

    /**
     * Sets the value of the return property.
     * 
     * @param value
     *     allowed object is
     *     {@link ValidarConsultaDocVntRps }
     *     
     */
    public void setReturn(ValidarConsultaDocVntRps value) {
        this._return = value;
    }

}
