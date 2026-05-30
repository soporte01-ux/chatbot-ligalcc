
package pe.com.s2o.clinica.soap.ligalservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for datosDocumentoVentaDetRqt complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="datosDocumentoVentaDetRqt">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="afectoIgv" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         &lt;element name="cantidad" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="ctrlLote" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         &lt;element name="dscProducto" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="idNroLote" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="idProducto" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="precio" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="subTotal" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="tpProducto" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "datosDocumentoVentaDetRqt", propOrder = {
    "afectoIgv",
    "cantidad",
    "ctrlLote",
    "dscProducto",
    "idNroLote",
    "idProducto",
    "precio",
    "subTotal",
    "tpProducto"
})
public class DatosDocumentoVentaDetRqt {

    protected int afectoIgv;
    protected double cantidad;
    protected int ctrlLote;
    protected String dscProducto;
    protected String idNroLote;
    protected String idProducto;
    protected double precio;
    protected double subTotal;
    protected int tpProducto;

    /**
     * Gets the value of the afectoIgv property.
     * 
     */
    public int getAfectoIgv() {
        return afectoIgv;
    }

    /**
     * Sets the value of the afectoIgv property.
     * 
     */
    public void setAfectoIgv(int value) {
        this.afectoIgv = value;
    }

    /**
     * Gets the value of the cantidad property.
     * 
     */
    public double getCantidad() {
        return cantidad;
    }

    /**
     * Sets the value of the cantidad property.
     * 
     */
    public void setCantidad(double value) {
        this.cantidad = value;
    }

    /**
     * Gets the value of the ctrlLote property.
     * 
     */
    public int getCtrlLote() {
        return ctrlLote;
    }

    /**
     * Sets the value of the ctrlLote property.
     * 
     */
    public void setCtrlLote(int value) {
        this.ctrlLote = value;
    }

    /**
     * Gets the value of the dscProducto property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDscProducto() {
        return dscProducto;
    }

    /**
     * Sets the value of the dscProducto property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDscProducto(String value) {
        this.dscProducto = value;
    }

    /**
     * Gets the value of the idNroLote property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getIdNroLote() {
        return idNroLote;
    }

    /**
     * Sets the value of the idNroLote property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setIdNroLote(String value) {
        this.idNroLote = value;
    }

    /**
     * Gets the value of the idProducto property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getIdProducto() {
        return idProducto;
    }

    /**
     * Sets the value of the idProducto property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setIdProducto(String value) {
        this.idProducto = value;
    }

    /**
     * Gets the value of the precio property.
     * 
     */
    public double getPrecio() {
        return precio;
    }

    /**
     * Sets the value of the precio property.
     * 
     */
    public void setPrecio(double value) {
        this.precio = value;
    }

    /**
     * Gets the value of the subTotal property.
     * 
     */
    public double getSubTotal() {
        return subTotal;
    }

    /**
     * Sets the value of the subTotal property.
     * 
     */
    public void setSubTotal(double value) {
        this.subTotal = value;
    }

    /**
     * Gets the value of the tpProducto property.
     * 
     */
    public int getTpProducto() {
        return tpProducto;
    }

    /**
     * Sets the value of the tpProducto property.
     * 
     */
    public void setTpProducto(int value) {
        this.tpProducto = value;
    }

}
