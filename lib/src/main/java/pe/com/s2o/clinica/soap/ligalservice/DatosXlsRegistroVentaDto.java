
package pe.com.s2o.clinica.soap.ligalservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for datosXlsRegistroVentaDto complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="datosXlsRegistroVentaDto">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="actAsiento" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="ccCobrar" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="ccIngreso" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="codHash" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="codSunat" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="codTpDoc" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="drFemision" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="drNumero" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="drSerie" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="drTpDoc" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="dscArea" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="dscEstado" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="dscProducto" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="dscTpDoc" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="glosaVenta" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="msgSunat" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nroDocCliente" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="numero" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="rzCliente" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="serie" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="tpCambio" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="tpDocCliente" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="tpMoneda" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="tpRecibo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="aReferencia" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="cCosto" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="fAsiento" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="fEmision" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="fRecibo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="fVencido" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nRecibo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="sRecibo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="vBimponible" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="vCambio" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="vExonerado" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="vExportacion" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="vGravado" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="vIcbper" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="vIgv" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="vInafecto" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="vIsc" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="vNeto" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="vOtributos" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="vTotal" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "datosXlsRegistroVentaDto", propOrder = {
    "actAsiento",
    "ccCobrar",
    "ccIngreso",
    "codHash",
    "codSunat",
    "codTpDoc",
    "drFemision",
    "drNumero",
    "drSerie",
    "drTpDoc",
    "dscArea",
    "dscEstado",
    "dscProducto",
    "dscTpDoc",
    "glosaVenta",
    "msgSunat",
    "nroDocCliente",
    "numero",
    "rzCliente",
    "serie",
    "tpCambio",
    "tpDocCliente",
    "tpMoneda",
    "tpRecibo",
    "aReferencia",
    "cCosto",
    "fAsiento",
    "fEmision",
    "fRecibo",
    "fVencido",
    "nRecibo",
    "sRecibo",
    "vBimponible",
    "vCambio",
    "vExonerado",
    "vExportacion",
    "vGravado",
    "vIcbper",
    "vIgv",
    "vInafecto",
    "vIsc",
    "vNeto",
    "vOtributos",
    "vTotal"
})
public class DatosXlsRegistroVentaDto {

    protected String actAsiento;
    protected String ccCobrar;
    protected String ccIngreso;
    protected String codHash;
    protected String codSunat;
    protected String codTpDoc;
    protected String drFemision;
    protected String drNumero;
    protected String drSerie;
    protected String drTpDoc;
    protected String dscArea;
    protected String dscEstado;
    protected String dscProducto;
    protected String dscTpDoc;
    protected String glosaVenta;
    protected String msgSunat;
    protected String nroDocCliente;
    protected String numero;
    protected String rzCliente;
    protected String serie;
    protected String tpCambio;
    protected String tpDocCliente;
    protected String tpMoneda;
    protected String tpRecibo;
    protected String aReferencia;
    protected String cCosto;
    protected String fAsiento;
    protected String fEmision;
    protected String fRecibo;
    protected String fVencido;
    protected String nRecibo;
    protected String sRecibo;
    protected double vBimponible;
    protected double vCambio;
    protected double vExonerado;
    protected double vExportacion;
    protected double vGravado;
    protected double vIcbper;
    protected double vIgv;
    protected double vInafecto;
    protected double vIsc;
    protected double vNeto;
    protected double vOtributos;
    protected double vTotal;

    /**
     * Gets the value of the actAsiento property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getActAsiento() {
        return actAsiento;
    }

    /**
     * Sets the value of the actAsiento property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setActAsiento(String value) {
        this.actAsiento = value;
    }

    /**
     * Gets the value of the ccCobrar property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCcCobrar() {
        return ccCobrar;
    }

    /**
     * Sets the value of the ccCobrar property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCcCobrar(String value) {
        this.ccCobrar = value;
    }

    /**
     * Gets the value of the ccIngreso property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCcIngreso() {
        return ccIngreso;
    }

    /**
     * Sets the value of the ccIngreso property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCcIngreso(String value) {
        this.ccIngreso = value;
    }

    /**
     * Gets the value of the codHash property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodHash() {
        return codHash;
    }

    /**
     * Sets the value of the codHash property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodHash(String value) {
        this.codHash = value;
    }

    /**
     * Gets the value of the codSunat property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodSunat() {
        return codSunat;
    }

    /**
     * Sets the value of the codSunat property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodSunat(String value) {
        this.codSunat = value;
    }

    /**
     * Gets the value of the codTpDoc property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodTpDoc() {
        return codTpDoc;
    }

    /**
     * Sets the value of the codTpDoc property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodTpDoc(String value) {
        this.codTpDoc = value;
    }

    /**
     * Gets the value of the drFemision property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDrFemision() {
        return drFemision;
    }

    /**
     * Sets the value of the drFemision property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDrFemision(String value) {
        this.drFemision = value;
    }

    /**
     * Gets the value of the drNumero property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDrNumero() {
        return drNumero;
    }

    /**
     * Sets the value of the drNumero property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDrNumero(String value) {
        this.drNumero = value;
    }

    /**
     * Gets the value of the drSerie property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDrSerie() {
        return drSerie;
    }

    /**
     * Sets the value of the drSerie property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDrSerie(String value) {
        this.drSerie = value;
    }

    /**
     * Gets the value of the drTpDoc property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDrTpDoc() {
        return drTpDoc;
    }

    /**
     * Sets the value of the drTpDoc property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDrTpDoc(String value) {
        this.drTpDoc = value;
    }

    /**
     * Gets the value of the dscArea property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDscArea() {
        return dscArea;
    }

    /**
     * Sets the value of the dscArea property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDscArea(String value) {
        this.dscArea = value;
    }

    /**
     * Gets the value of the dscEstado property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDscEstado() {
        return dscEstado;
    }

    /**
     * Sets the value of the dscEstado property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDscEstado(String value) {
        this.dscEstado = value;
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
     * Gets the value of the dscTpDoc property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDscTpDoc() {
        return dscTpDoc;
    }

    /**
     * Sets the value of the dscTpDoc property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDscTpDoc(String value) {
        this.dscTpDoc = value;
    }

    /**
     * Gets the value of the glosaVenta property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getGlosaVenta() {
        return glosaVenta;
    }

    /**
     * Sets the value of the glosaVenta property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setGlosaVenta(String value) {
        this.glosaVenta = value;
    }

    /**
     * Gets the value of the msgSunat property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getMsgSunat() {
        return msgSunat;
    }

    /**
     * Sets the value of the msgSunat property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setMsgSunat(String value) {
        this.msgSunat = value;
    }

    /**
     * Gets the value of the nroDocCliente property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNroDocCliente() {
        return nroDocCliente;
    }

    /**
     * Sets the value of the nroDocCliente property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNroDocCliente(String value) {
        this.nroDocCliente = value;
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
     * Gets the value of the rzCliente property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getRzCliente() {
        return rzCliente;
    }

    /**
     * Sets the value of the rzCliente property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setRzCliente(String value) {
        this.rzCliente = value;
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
     * Gets the value of the tpCambio property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getTpCambio() {
        return tpCambio;
    }

    /**
     * Sets the value of the tpCambio property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setTpCambio(String value) {
        this.tpCambio = value;
    }

    /**
     * Gets the value of the tpDocCliente property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getTpDocCliente() {
        return tpDocCliente;
    }

    /**
     * Sets the value of the tpDocCliente property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setTpDocCliente(String value) {
        this.tpDocCliente = value;
    }

    /**
     * Gets the value of the tpMoneda property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getTpMoneda() {
        return tpMoneda;
    }

    /**
     * Sets the value of the tpMoneda property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setTpMoneda(String value) {
        this.tpMoneda = value;
    }

    /**
     * Gets the value of the tpRecibo property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getTpRecibo() {
        return tpRecibo;
    }

    /**
     * Sets the value of the tpRecibo property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setTpRecibo(String value) {
        this.tpRecibo = value;
    }

    /**
     * Gets the value of the aReferencia property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getAReferencia() {
        return aReferencia;
    }

    /**
     * Sets the value of the aReferencia property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setAReferencia(String value) {
        this.aReferencia = value;
    }

    /**
     * Gets the value of the cCosto property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCCosto() {
        return cCosto;
    }

    /**
     * Sets the value of the cCosto property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCCosto(String value) {
        this.cCosto = value;
    }

    /**
     * Gets the value of the fAsiento property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getFAsiento() {
        return fAsiento;
    }

    /**
     * Sets the value of the fAsiento property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setFAsiento(String value) {
        this.fAsiento = value;
    }

    /**
     * Gets the value of the fEmision property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getFEmision() {
        return fEmision;
    }

    /**
     * Sets the value of the fEmision property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setFEmision(String value) {
        this.fEmision = value;
    }

    /**
     * Gets the value of the fRecibo property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getFRecibo() {
        return fRecibo;
    }

    /**
     * Sets the value of the fRecibo property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setFRecibo(String value) {
        this.fRecibo = value;
    }

    /**
     * Gets the value of the fVencido property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getFVencido() {
        return fVencido;
    }

    /**
     * Sets the value of the fVencido property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setFVencido(String value) {
        this.fVencido = value;
    }

    /**
     * Gets the value of the nRecibo property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNRecibo() {
        return nRecibo;
    }

    /**
     * Sets the value of the nRecibo property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNRecibo(String value) {
        this.nRecibo = value;
    }

    /**
     * Gets the value of the sRecibo property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getSRecibo() {
        return sRecibo;
    }

    /**
     * Sets the value of the sRecibo property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setSRecibo(String value) {
        this.sRecibo = value;
    }

    /**
     * Gets the value of the vBimponible property.
     * 
     */
    public double getVBimponible() {
        return vBimponible;
    }

    /**
     * Sets the value of the vBimponible property.
     * 
     */
    public void setVBimponible(double value) {
        this.vBimponible = value;
    }

    /**
     * Gets the value of the vCambio property.
     * 
     */
    public double getVCambio() {
        return vCambio;
    }

    /**
     * Sets the value of the vCambio property.
     * 
     */
    public void setVCambio(double value) {
        this.vCambio = value;
    }

    /**
     * Gets the value of the vExonerado property.
     * 
     */
    public double getVExonerado() {
        return vExonerado;
    }

    /**
     * Sets the value of the vExonerado property.
     * 
     */
    public void setVExonerado(double value) {
        this.vExonerado = value;
    }

    /**
     * Gets the value of the vExportacion property.
     * 
     */
    public double getVExportacion() {
        return vExportacion;
    }

    /**
     * Sets the value of the vExportacion property.
     * 
     */
    public void setVExportacion(double value) {
        this.vExportacion = value;
    }

    /**
     * Gets the value of the vGravado property.
     * 
     */
    public double getVGravado() {
        return vGravado;
    }

    /**
     * Sets the value of the vGravado property.
     * 
     */
    public void setVGravado(double value) {
        this.vGravado = value;
    }

    /**
     * Gets the value of the vIcbper property.
     * 
     */
    public double getVIcbper() {
        return vIcbper;
    }

    /**
     * Sets the value of the vIcbper property.
     * 
     */
    public void setVIcbper(double value) {
        this.vIcbper = value;
    }

    /**
     * Gets the value of the vIgv property.
     * 
     */
    public double getVIgv() {
        return vIgv;
    }

    /**
     * Sets the value of the vIgv property.
     * 
     */
    public void setVIgv(double value) {
        this.vIgv = value;
    }

    /**
     * Gets the value of the vInafecto property.
     * 
     */
    public double getVInafecto() {
        return vInafecto;
    }

    /**
     * Sets the value of the vInafecto property.
     * 
     */
    public void setVInafecto(double value) {
        this.vInafecto = value;
    }

    /**
     * Gets the value of the vIsc property.
     * 
     */
    public double getVIsc() {
        return vIsc;
    }

    /**
     * Sets the value of the vIsc property.
     * 
     */
    public void setVIsc(double value) {
        this.vIsc = value;
    }

    /**
     * Gets the value of the vNeto property.
     * 
     */
    public double getVNeto() {
        return vNeto;
    }

    /**
     * Sets the value of the vNeto property.
     * 
     */
    public void setVNeto(double value) {
        this.vNeto = value;
    }

    /**
     * Gets the value of the vOtributos property.
     * 
     */
    public double getVOtributos() {
        return vOtributos;
    }

    /**
     * Sets the value of the vOtributos property.
     * 
     */
    public void setVOtributos(double value) {
        this.vOtributos = value;
    }

    /**
     * Gets the value of the vTotal property.
     * 
     */
    public double getVTotal() {
        return vTotal;
    }

    /**
     * Sets the value of the vTotal property.
     * 
     */
    public void setVTotal(double value) {
        this.vTotal = value;
    }

}
