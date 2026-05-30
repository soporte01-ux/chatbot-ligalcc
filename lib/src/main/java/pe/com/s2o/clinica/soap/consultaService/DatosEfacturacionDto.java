
package pe.com.s2o.clinica.soap.consultaService;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for datosEfacturacionDto complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="datosEfacturacionDto">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="control" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         &lt;element name="docFecha" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="docMonto" type="{http://www.w3.org/2001/XMLSchema}double" minOccurs="0"/>
 *         &lt;element name="docNumero" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="docRuta" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="docSerie" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="docTipo" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         &lt;element name="emiNroRuc" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="estado" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "datosEfacturacionDto", propOrder = {
    "control",
    "docFecha",
    "docMonto",
    "docNumero",
    "docRuta",
    "docSerie",
    "docTipo",
    "emiNroRuc",
    "estado"
})
public class DatosEfacturacionDto {

    protected int control;
    protected String docFecha;
    protected Double docMonto;
    protected String docNumero;
    protected String docRuta;
    protected String docSerie;
    protected int docTipo;
    protected String emiNroRuc;
    protected int estado;

    /**
     * Gets the value of the control property.
     * 
     */
    public int getControl() {
        return control;
    }

    /**
     * Sets the value of the control property.
     * 
     */
    public void setControl(int value) {
        this.control = value;
    }

    /**
     * Gets the value of the docFecha property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDocFecha() {
        return docFecha;
    }

    /**
     * Sets the value of the docFecha property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDocFecha(String value) {
        this.docFecha = value;
    }

    /**
     * Gets the value of the docMonto property.
     * 
     * @return
     *     possible object is
     *     {@link Double }
     *     
     */
    public Double getDocMonto() {
        return docMonto;
    }

    /**
     * Sets the value of the docMonto property.
     * 
     * @param value
     *     allowed object is
     *     {@link Double }
     *     
     */
    public void setDocMonto(Double value) {
        this.docMonto = value;
    }

    /**
     * Gets the value of the docNumero property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDocNumero() {
        return docNumero;
    }

    /**
     * Sets the value of the docNumero property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDocNumero(String value) {
        this.docNumero = value;
    }

    /**
     * Gets the value of the docRuta property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDocRuta() {
        return docRuta;
    }

    /**
     * Sets the value of the docRuta property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDocRuta(String value) {
        this.docRuta = value;
    }

    /**
     * Gets the value of the docSerie property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDocSerie() {
        return docSerie;
    }

    /**
     * Sets the value of the docSerie property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDocSerie(String value) {
        this.docSerie = value;
    }

    /**
     * Gets the value of the docTipo property.
     * 
     */
    public int getDocTipo() {
        return docTipo;
    }

    /**
     * Sets the value of the docTipo property.
     * 
     */
    public void setDocTipo(int value) {
        this.docTipo = value;
    }

    /**
     * Gets the value of the emiNroRuc property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getEmiNroRuc() {
        return emiNroRuc;
    }

    /**
     * Sets the value of the emiNroRuc property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setEmiNroRuc(String value) {
        this.emiNroRuc = value;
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

}
