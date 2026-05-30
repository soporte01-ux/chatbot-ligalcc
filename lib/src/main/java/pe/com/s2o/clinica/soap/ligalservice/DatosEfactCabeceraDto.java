
package pe.com.s2o.clinica.soap.ligalservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for datosEfactCabeceraDto complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="datosEfactCabeceraDto">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="cajero" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="ciudad" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="codHash" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="codTpMoneda" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="codUbigeo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="ctaDetraccion" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="depCliente" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="dirCliente" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="dirPagina" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="direccion" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="disCliente" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="distrito" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="drNumero" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="drSerie" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="drTpDoc" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="dscCliente" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="dscPlaca" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="dscReporte" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="dscTpDocCli" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="dscTpDocumento" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="emailCliente" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="emailCopia" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="equipoSerie" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="estado" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         &lt;element name="idSunat" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="igv" type="{http://www.w3.org/2001/XMLSchema}double"/>
 *         &lt;element name="ncCodMotivo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="ncDscMotivo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="ncSustento" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomContacto" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomPersona" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nroDocCliente" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nroResolucion" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nroRuc" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="numero" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="organizacion" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="preventa" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="proCliente" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="provincia" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="razonSocial" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="serie" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="simTpMoneda" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="telefono" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="tpDocCliente" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         &lt;element name="tpDocumento" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="tpFactura" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="usrSunat" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="cUbiCliente" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="fEmision" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="fVencto" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="hEmision" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="rFecha" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="rUsuario" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="vDetraccion" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="vDscTotal" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="vDscto" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="vExonera" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="vGravada" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="vIgv" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="vInafecta" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="vNeto" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="vTotal" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "datosEfactCabeceraDto", propOrder = {
    "cajero",
    "ciudad",
    "codHash",
    "codTpMoneda",
    "codUbigeo",
    "ctaDetraccion",
    "depCliente",
    "dirCliente",
    "dirPagina",
    "direccion",
    "disCliente",
    "distrito",
    "drNumero",
    "drSerie",
    "drTpDoc",
    "dscCliente",
    "dscPlaca",
    "dscReporte",
    "dscTpDocCli",
    "dscTpDocumento",
    "emailCliente",
    "emailCopia",
    "equipoSerie",
    "estado",
    "idSunat",
    "igv",
    "ncCodMotivo",
    "ncDscMotivo",
    "ncSustento",
    "nomContacto",
    "nomPersona",
    "nroDocCliente",
    "nroResolucion",
    "nroRuc",
    "numero",
    "organizacion",
    "preventa",
    "proCliente",
    "provincia",
    "razonSocial",
    "serie",
    "simTpMoneda",
    "telefono",
    "tpDocCliente",
    "tpDocumento",
    "tpFactura",
    "usrSunat",
    "cUbiCliente",
    "fEmision",
    "fVencto",
    "hEmision",
    "rFecha",
    "rUsuario",
    "vDetraccion",
    "vDscTotal",
    "vDscto",
    "vExonera",
    "vGravada",
    "vIgv",
    "vInafecta",
    "vNeto",
    "vTotal"
})
public class DatosEfactCabeceraDto {

    protected String cajero;
    protected String ciudad;
    protected String codHash;
    protected String codTpMoneda;
    protected String codUbigeo;
    protected String ctaDetraccion;
    protected String depCliente;
    protected String dirCliente;
    protected String dirPagina;
    protected String direccion;
    protected String disCliente;
    protected String distrito;
    protected String drNumero;
    protected String drSerie;
    protected String drTpDoc;
    protected String dscCliente;
    protected String dscPlaca;
    protected String dscReporte;
    protected String dscTpDocCli;
    protected String dscTpDocumento;
    protected String emailCliente;
    protected String emailCopia;
    protected String equipoSerie;
    protected int estado;
    protected String idSunat;
    protected double igv;
    protected String ncCodMotivo;
    protected String ncDscMotivo;
    protected String ncSustento;
    protected String nomContacto;
    protected String nomPersona;
    protected String nroDocCliente;
    protected String nroResolucion;
    protected String nroRuc;
    protected String numero;
    protected String organizacion;
    protected String preventa;
    protected String proCliente;
    protected String provincia;
    protected String razonSocial;
    protected String serie;
    protected String simTpMoneda;
    protected String telefono;
    protected int tpDocCliente;
    protected String tpDocumento;
    protected String tpFactura;
    protected String usrSunat;
    protected String cUbiCliente;
    protected String fEmision;
    protected String fVencto;
    protected String hEmision;
    protected String rFecha;
    protected String rUsuario;
    protected String vDetraccion;
    protected String vDscTotal;
    protected String vDscto;
    protected String vExonera;
    protected String vGravada;
    protected String vIgv;
    protected String vInafecta;
    protected String vNeto;
    protected String vTotal;

    /**
     * Gets the value of the cajero property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCajero() {
        return cajero;
    }

    /**
     * Sets the value of the cajero property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCajero(String value) {
        this.cajero = value;
    }

    /**
     * Gets the value of the ciudad property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCiudad() {
        return ciudad;
    }

    /**
     * Sets the value of the ciudad property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCiudad(String value) {
        this.ciudad = value;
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
     * Gets the value of the codTpMoneda property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodTpMoneda() {
        return codTpMoneda;
    }

    /**
     * Sets the value of the codTpMoneda property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodTpMoneda(String value) {
        this.codTpMoneda = value;
    }

    /**
     * Gets the value of the codUbigeo property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodUbigeo() {
        return codUbigeo;
    }

    /**
     * Sets the value of the codUbigeo property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodUbigeo(String value) {
        this.codUbigeo = value;
    }

    /**
     * Gets the value of the ctaDetraccion property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCtaDetraccion() {
        return ctaDetraccion;
    }

    /**
     * Sets the value of the ctaDetraccion property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCtaDetraccion(String value) {
        this.ctaDetraccion = value;
    }

    /**
     * Gets the value of the depCliente property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDepCliente() {
        return depCliente;
    }

    /**
     * Sets the value of the depCliente property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDepCliente(String value) {
        this.depCliente = value;
    }

    /**
     * Gets the value of the dirCliente property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDirCliente() {
        return dirCliente;
    }

    /**
     * Sets the value of the dirCliente property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDirCliente(String value) {
        this.dirCliente = value;
    }

    /**
     * Gets the value of the dirPagina property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDirPagina() {
        return dirPagina;
    }

    /**
     * Sets the value of the dirPagina property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDirPagina(String value) {
        this.dirPagina = value;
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
     * Gets the value of the disCliente property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDisCliente() {
        return disCliente;
    }

    /**
     * Sets the value of the disCliente property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDisCliente(String value) {
        this.disCliente = value;
    }

    /**
     * Gets the value of the distrito property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDistrito() {
        return distrito;
    }

    /**
     * Sets the value of the distrito property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDistrito(String value) {
        this.distrito = value;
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
     * Gets the value of the dscCliente property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDscCliente() {
        return dscCliente;
    }

    /**
     * Sets the value of the dscCliente property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDscCliente(String value) {
        this.dscCliente = value;
    }

    /**
     * Gets the value of the dscPlaca property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDscPlaca() {
        return dscPlaca;
    }

    /**
     * Sets the value of the dscPlaca property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDscPlaca(String value) {
        this.dscPlaca = value;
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
     * Gets the value of the dscTpDocCli property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDscTpDocCli() {
        return dscTpDocCli;
    }

    /**
     * Sets the value of the dscTpDocCli property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDscTpDocCli(String value) {
        this.dscTpDocCli = value;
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
     * Gets the value of the emailCliente property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getEmailCliente() {
        return emailCliente;
    }

    /**
     * Sets the value of the emailCliente property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setEmailCliente(String value) {
        this.emailCliente = value;
    }

    /**
     * Gets the value of the emailCopia property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getEmailCopia() {
        return emailCopia;
    }

    /**
     * Sets the value of the emailCopia property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setEmailCopia(String value) {
        this.emailCopia = value;
    }

    /**
     * Gets the value of the equipoSerie property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getEquipoSerie() {
        return equipoSerie;
    }

    /**
     * Sets the value of the equipoSerie property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setEquipoSerie(String value) {
        this.equipoSerie = value;
    }

    /**
     * Gets the value of the estado property.
     * 
     */
    public int getEstado() {
        return estado;
    }

    /**
     * Sets the value of the estado property.
     * 
     */
    public void setEstado(int value) {
        this.estado = value;
    }

    /**
     * Gets the value of the idSunat property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getIdSunat() {
        return idSunat;
    }

    /**
     * Sets the value of the idSunat property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setIdSunat(String value) {
        this.idSunat = value;
    }

    /**
     * Gets the value of the igv property.
     * 
     */
    public double getIgv() {
        return igv;
    }

    /**
     * Sets the value of the igv property.
     * 
     */
    public void setIgv(double value) {
        this.igv = value;
    }

    /**
     * Gets the value of the ncCodMotivo property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNcCodMotivo() {
        return ncCodMotivo;
    }

    /**
     * Sets the value of the ncCodMotivo property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNcCodMotivo(String value) {
        this.ncCodMotivo = value;
    }

    /**
     * Gets the value of the ncDscMotivo property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNcDscMotivo() {
        return ncDscMotivo;
    }

    /**
     * Sets the value of the ncDscMotivo property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNcDscMotivo(String value) {
        this.ncDscMotivo = value;
    }

    /**
     * Gets the value of the ncSustento property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNcSustento() {
        return ncSustento;
    }

    /**
     * Sets the value of the ncSustento property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNcSustento(String value) {
        this.ncSustento = value;
    }

    /**
     * Gets the value of the nomContacto property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNomContacto() {
        return nomContacto;
    }

    /**
     * Sets the value of the nomContacto property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNomContacto(String value) {
        this.nomContacto = value;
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
     * Gets the value of the nroResolucion property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNroResolucion() {
        return nroResolucion;
    }

    /**
     * Sets the value of the nroResolucion property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNroResolucion(String value) {
        this.nroResolucion = value;
    }

    /**
     * Gets the value of the nroRuc property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNroRuc() {
        return nroRuc;
    }

    /**
     * Sets the value of the nroRuc property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNroRuc(String value) {
        this.nroRuc = value;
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
     * Gets the value of the organizacion property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getOrganizacion() {
        return organizacion;
    }

    /**
     * Sets the value of the organizacion property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setOrganizacion(String value) {
        this.organizacion = value;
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
     * Gets the value of the proCliente property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getProCliente() {
        return proCliente;
    }

    /**
     * Sets the value of the proCliente property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setProCliente(String value) {
        this.proCliente = value;
    }

    /**
     * Gets the value of the provincia property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getProvincia() {
        return provincia;
    }

    /**
     * Sets the value of the provincia property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setProvincia(String value) {
        this.provincia = value;
    }

    /**
     * Gets the value of the razonSocial property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getRazonSocial() {
        return razonSocial;
    }

    /**
     * Sets the value of the razonSocial property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setRazonSocial(String value) {
        this.razonSocial = value;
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
     * Gets the value of the simTpMoneda property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getSimTpMoneda() {
        return simTpMoneda;
    }

    /**
     * Sets the value of the simTpMoneda property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setSimTpMoneda(String value) {
        this.simTpMoneda = value;
    }

    /**
     * Gets the value of the telefono property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getTelefono() {
        return telefono;
    }

    /**
     * Sets the value of the telefono property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setTelefono(String value) {
        this.telefono = value;
    }

    /**
     * Gets the value of the tpDocCliente property.
     * 
     */
    public int getTpDocCliente() {
        return tpDocCliente;
    }

    /**
     * Sets the value of the tpDocCliente property.
     * 
     */
    public void setTpDocCliente(int value) {
        this.tpDocCliente = value;
    }

    /**
     * Gets the value of the tpDocumento property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getTpDocumento() {
        return tpDocumento;
    }

    /**
     * Sets the value of the tpDocumento property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setTpDocumento(String value) {
        this.tpDocumento = value;
    }

    /**
     * Gets the value of the tpFactura property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getTpFactura() {
        return tpFactura;
    }

    /**
     * Sets the value of the tpFactura property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setTpFactura(String value) {
        this.tpFactura = value;
    }

    /**
     * Gets the value of the usrSunat property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getUsrSunat() {
        return usrSunat;
    }

    /**
     * Sets the value of the usrSunat property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setUsrSunat(String value) {
        this.usrSunat = value;
    }

    /**
     * Gets the value of the cUbiCliente property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCUbiCliente() {
        return cUbiCliente;
    }

    /**
     * Sets the value of the cUbiCliente property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCUbiCliente(String value) {
        this.cUbiCliente = value;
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
     * Gets the value of the fVencto property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getFVencto() {
        return fVencto;
    }

    /**
     * Sets the value of the fVencto property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setFVencto(String value) {
        this.fVencto = value;
    }

    /**
     * Gets the value of the hEmision property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getHEmision() {
        return hEmision;
    }

    /**
     * Sets the value of the hEmision property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setHEmision(String value) {
        this.hEmision = value;
    }

    /**
     * Gets the value of the rFecha property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getRFecha() {
        return rFecha;
    }

    /**
     * Sets the value of the rFecha property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setRFecha(String value) {
        this.rFecha = value;
    }

    /**
     * Gets the value of the rUsuario property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getRUsuario() {
        return rUsuario;
    }

    /**
     * Sets the value of the rUsuario property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setRUsuario(String value) {
        this.rUsuario = value;
    }

    /**
     * Gets the value of the vDetraccion property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getVDetraccion() {
        return vDetraccion;
    }

    /**
     * Sets the value of the vDetraccion property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setVDetraccion(String value) {
        this.vDetraccion = value;
    }

    /**
     * Gets the value of the vDscTotal property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getVDscTotal() {
        return vDscTotal;
    }

    /**
     * Sets the value of the vDscTotal property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setVDscTotal(String value) {
        this.vDscTotal = value;
    }

    /**
     * Gets the value of the vDscto property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getVDscto() {
        return vDscto;
    }

    /**
     * Sets the value of the vDscto property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setVDscto(String value) {
        this.vDscto = value;
    }

    /**
     * Gets the value of the vExonera property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getVExonera() {
        return vExonera;
    }

    /**
     * Sets the value of the vExonera property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setVExonera(String value) {
        this.vExonera = value;
    }

    /**
     * Gets the value of the vGravada property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getVGravada() {
        return vGravada;
    }

    /**
     * Sets the value of the vGravada property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setVGravada(String value) {
        this.vGravada = value;
    }

    /**
     * Gets the value of the vIgv property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getVIgv() {
        return vIgv;
    }

    /**
     * Sets the value of the vIgv property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setVIgv(String value) {
        this.vIgv = value;
    }

    /**
     * Gets the value of the vInafecta property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getVInafecta() {
        return vInafecta;
    }

    /**
     * Sets the value of the vInafecta property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setVInafecta(String value) {
        this.vInafecta = value;
    }

    /**
     * Gets the value of the vNeto property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getVNeto() {
        return vNeto;
    }

    /**
     * Sets the value of the vNeto property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setVNeto(String value) {
        this.vNeto = value;
    }

    /**
     * Gets the value of the vTotal property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getVTotal() {
        return vTotal;
    }

    /**
     * Sets the value of the vTotal property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setVTotal(String value) {
        this.vTotal = value;
    }

}
