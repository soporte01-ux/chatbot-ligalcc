
package pe.com.s2o.clinica.soap.ligalservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for datosEfactDetalleDto complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="datosEfactDetalleDto">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="cantidad" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="cntFpres" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="cntUnidad" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="codTpIgv" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="codUmedida" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="codigo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="descuento" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="dscProducto" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="identificador" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="item" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         &lt;element name="pbTotal" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="pbUnitario" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="porcIgv" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="precio" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="subTotal" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="subreportCobroA" type="{http://www.w3.org/2001/XMLSchema}anyType" minOccurs="0"/>
 *         &lt;element name="subreportCobroB" type="{http://www.w3.org/2001/XMLSchema}anyType" minOccurs="0"/>
 *         &lt;element name="subreportCuentaA" type="{http://www.w3.org/2001/XMLSchema}anyType" minOccurs="0"/>
 *         &lt;element name="subreportCuentaB" type="{http://www.w3.org/2001/XMLSchema}anyType" minOccurs="0"/>
 *         &lt;element name="subreportCuotaA" type="{http://www.w3.org/2001/XMLSchema}anyType" minOccurs="0"/>
 *         &lt;element name="subreportCuotaB" type="{http://www.w3.org/2001/XMLSchema}anyType" minOccurs="0"/>
 *         &lt;element name="validar" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         &lt;element name="vIgvTotal" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="vIgvUnitario" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "datosEfactDetalleDto", propOrder = {
    "cantidad",
    "cntFpres",
    "cntUnidad",
    "codTpIgv",
    "codUmedida",
    "codigo",
    "descuento",
    "dscProducto",
    "identificador",
    "item",
    "pbTotal",
    "pbUnitario",
    "porcIgv",
    "precio",
    "subTotal",
    "subreportCobroA",
    "subreportCobroB",
    "subreportCuentaA",
    "subreportCuentaB",
    "subreportCuotaA",
    "subreportCuotaB",
    "validar",
    "vIgvTotal",
    "vIgvUnitario"
})
public class DatosEfactDetalleDto {

    protected double cantidad;
    protected double cntFpres;
    protected double cntUnidad;
    protected String codTpIgv;
    protected String codUmedida;
    protected String codigo;
    protected double descuento;
    protected String dscProducto;
    protected String identificador;
    protected int item;
    protected double pbTotal;
    protected double pbUnitario;
    protected double porcIgv;
    protected double precio;
    protected double subTotal;
    protected Object subreportCobroA;
    protected Object subreportCobroB;
    protected Object subreportCuentaA;
    protected Object subreportCuentaB;
    protected Object subreportCuotaA;
    protected Object subreportCuotaB;
    protected int validar;
    protected double vIgvTotal;
    protected double vIgvUnitario;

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
     * Gets the value of the cntFpres property.
     * 
     */
    public double getCntFpres() {
        return cntFpres;
    }

    /**
     * Sets the value of the cntFpres property.
     * 
     */
    public void setCntFpres(double value) {
        this.cntFpres = value;
    }

    /**
     * Gets the value of the cntUnidad property.
     * 
     */
    public double getCntUnidad() {
        return cntUnidad;
    }

    /**
     * Sets the value of the cntUnidad property.
     * 
     */
    public void setCntUnidad(double value) {
        this.cntUnidad = value;
    }

    /**
     * Gets the value of the codTpIgv property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodTpIgv() {
        return codTpIgv;
    }

    /**
     * Sets the value of the codTpIgv property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodTpIgv(String value) {
        this.codTpIgv = value;
    }

    /**
     * Gets the value of the codUmedida property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodUmedida() {
        return codUmedida;
    }

    /**
     * Sets the value of the codUmedida property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodUmedida(String value) {
        this.codUmedida = value;
    }

    /**
     * Gets the value of the codigo property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Sets the value of the codigo property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodigo(String value) {
        this.codigo = value;
    }

    /**
     * Gets the value of the descuento property.
     * 
     */
    public double getDescuento() {
        return descuento;
    }

    /**
     * Sets the value of the descuento property.
     * 
     */
    public void setDescuento(double value) {
        this.descuento = value;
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
     * Gets the value of the identificador property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getIdentificador() {
        return identificador;
    }

    /**
     * Sets the value of the identificador property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setIdentificador(String value) {
        this.identificador = value;
    }

    /**
     * Gets the value of the item property.
     * 
     */
    public int getItem() {
        return item;
    }

    /**
     * Sets the value of the item property.
     * 
     */
    public void setItem(int value) {
        this.item = value;
    }

    /**
     * Gets the value of the pbTotal property.
     * 
     */
    public double getPbTotal() {
        return pbTotal;
    }

    /**
     * Sets the value of the pbTotal property.
     * 
     */
    public void setPbTotal(double value) {
        this.pbTotal = value;
    }

    /**
     * Gets the value of the pbUnitario property.
     * 
     */
    public double getPbUnitario() {
        return pbUnitario;
    }

    /**
     * Sets the value of the pbUnitario property.
     * 
     */
    public void setPbUnitario(double value) {
        this.pbUnitario = value;
    }

    /**
     * Gets the value of the porcIgv property.
     * 
     */
    public double getPorcIgv() {
        return porcIgv;
    }

    /**
     * Sets the value of the porcIgv property.
     * 
     */
    public void setPorcIgv(double value) {
        this.porcIgv = value;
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
     * Gets the value of the subreportCobroA property.
     * 
     * @return
     *     possible object is
     *     {@link Object }
     *     
     */
    public Object getSubreportCobroA() {
        return subreportCobroA;
    }

    /**
     * Sets the value of the subreportCobroA property.
     * 
     * @param value
     *     allowed object is
     *     {@link Object }
     *     
     */
    public void setSubreportCobroA(Object value) {
        this.subreportCobroA = value;
    }

    /**
     * Gets the value of the subreportCobroB property.
     * 
     * @return
     *     possible object is
     *     {@link Object }
     *     
     */
    public Object getSubreportCobroB() {
        return subreportCobroB;
    }

    /**
     * Sets the value of the subreportCobroB property.
     * 
     * @param value
     *     allowed object is
     *     {@link Object }
     *     
     */
    public void setSubreportCobroB(Object value) {
        this.subreportCobroB = value;
    }

    /**
     * Gets the value of the subreportCuentaA property.
     * 
     * @return
     *     possible object is
     *     {@link Object }
     *     
     */
    public Object getSubreportCuentaA() {
        return subreportCuentaA;
    }

    /**
     * Sets the value of the subreportCuentaA property.
     * 
     * @param value
     *     allowed object is
     *     {@link Object }
     *     
     */
    public void setSubreportCuentaA(Object value) {
        this.subreportCuentaA = value;
    }

    /**
     * Gets the value of the subreportCuentaB property.
     * 
     * @return
     *     possible object is
     *     {@link Object }
     *     
     */
    public Object getSubreportCuentaB() {
        return subreportCuentaB;
    }

    /**
     * Sets the value of the subreportCuentaB property.
     * 
     * @param value
     *     allowed object is
     *     {@link Object }
     *     
     */
    public void setSubreportCuentaB(Object value) {
        this.subreportCuentaB = value;
    }

    /**
     * Gets the value of the subreportCuotaA property.
     * 
     * @return
     *     possible object is
     *     {@link Object }
     *     
     */
    public Object getSubreportCuotaA() {
        return subreportCuotaA;
    }

    /**
     * Sets the value of the subreportCuotaA property.
     * 
     * @param value
     *     allowed object is
     *     {@link Object }
     *     
     */
    public void setSubreportCuotaA(Object value) {
        this.subreportCuotaA = value;
    }

    /**
     * Gets the value of the subreportCuotaB property.
     * 
     * @return
     *     possible object is
     *     {@link Object }
     *     
     */
    public Object getSubreportCuotaB() {
        return subreportCuotaB;
    }

    /**
     * Sets the value of the subreportCuotaB property.
     * 
     * @param value
     *     allowed object is
     *     {@link Object }
     *     
     */
    public void setSubreportCuotaB(Object value) {
        this.subreportCuotaB = value;
    }

    /**
     * Gets the value of the validar property.
     * 
     */
    public int getValidar() {
        return validar;
    }

    /**
     * Sets the value of the validar property.
     * 
     */
    public void setValidar(int value) {
        this.validar = value;
    }

    /**
     * Gets the value of the vIgvTotal property.
     * 
     */
    public double getVIgvTotal() {
        return vIgvTotal;
    }

    /**
     * Sets the value of the vIgvTotal property.
     * 
     */
    public void setVIgvTotal(double value) {
        this.vIgvTotal = value;
    }

    /**
     * Gets the value of the vIgvUnitario property.
     * 
     */
    public double getVIgvUnitario() {
        return vIgvUnitario;
    }

    /**
     * Sets the value of the vIgvUnitario property.
     * 
     */
    public void setVIgvUnitario(double value) {
        this.vIgvUnitario = value;
    }

}
