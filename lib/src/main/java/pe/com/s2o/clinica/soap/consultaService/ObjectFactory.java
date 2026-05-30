
package pe.com.s2o.clinica.soap.consultaService;

import javax.xml.bind.JAXBElement;
import javax.xml.bind.annotation.XmlElementDecl;
import javax.xml.bind.annotation.XmlRegistry;
import javax.xml.namespace.QName;


/**
 * This object contains factory methods for each 
 * Java content interface and Java element interface 
 * generated in the pe.com.s2o.clinica.soap.consultaService package. 
 * <p>An ObjectFactory allows you to programatically 
 * construct new instances of the Java representation 
 * for XML content. The Java representation of XML 
 * content can consist of schema derived interfaces 
 * and classes representing the binding of schema 
 * type definitions, element declarations and model 
 * groups.  Factory methods for each of these are 
 * provided in this class.
 * 
 */
@XmlRegistry
public class ObjectFactory {

    private final static QName _ConsultarDataPersonaResponse_QNAME = new QName("http://ws.saturno.gestion.com/", "consultarDataPersonaResponse");
    private final static QName _ConsultarTpCambioResponse_QNAME = new QName("http://ws.saturno.gestion.com/", "consultarTpCambioResponse");
    private final static QName _ConsultarTpCambio_QNAME = new QName("http://ws.saturno.gestion.com/", "consultarTpCambio");
    private final static QName _ConsultarDataEmpresa_QNAME = new QName("http://ws.saturno.gestion.com/", "consultarDataEmpresa");
    private final static QName _RegistrarVenta_QNAME = new QName("http://ws.saturno.gestion.com/", "registrarVenta");
    private final static QName _ConsultarDataEmpresaResponse_QNAME = new QName("http://ws.saturno.gestion.com/", "consultarDataEmpresaResponse");
    private final static QName _RegistrarVentaResponse_QNAME = new QName("http://ws.saturno.gestion.com/", "registrarVentaResponse");
    private final static QName _ConsultarDataPersona_QNAME = new QName("http://ws.saturno.gestion.com/", "consultarDataPersona");

    /**
     * Create a new ObjectFactory that can be used to create new instances of schema derived classes for package: pe.com.s2o.clinica.soap.consultaService
     * 
     */
    public ObjectFactory() {
    }

    /**
     * Create an instance of {@link RegistrarVenta }
     * 
     */
    public RegistrarVenta createRegistrarVenta() {
        return new RegistrarVenta();
    }

    /**
     * Create an instance of {@link DataAppPersonaRes }
     * 
     */
    public DataAppPersonaRes createDataAppPersonaRes() {
        return new DataAppPersonaRes();
    }

    /**
     * Create an instance of {@link RegistrarVentaResponse }
     * 
     */
    public RegistrarVentaResponse createRegistrarVentaResponse() {
        return new RegistrarVentaResponse();
    }

    /**
     * Create an instance of {@link DataGeneralPerRes }
     * 
     */
    public DataGeneralPerRes createDataGeneralPerRes() {
        return new DataGeneralPerRes();
    }

    /**
     * Create an instance of {@link ConsultarTpCambioResponse }
     * 
     */
    public ConsultarTpCambioResponse createConsultarTpCambioResponse() {
        return new ConsultarTpCambioResponse();
    }

    /**
     * Create an instance of {@link DataAppEmpresaRes }
     * 
     */
    public DataAppEmpresaRes createDataAppEmpresaRes() {
        return new DataAppEmpresaRes();
    }

    /**
     * Create an instance of {@link ConsultarDataEmpresa }
     * 
     */
    public ConsultarDataEmpresa createConsultarDataEmpresa() {
        return new ConsultarDataEmpresa();
    }

    /**
     * Create an instance of {@link DatosTpCambioMonedaDto }
     * 
     */
    public DatosTpCambioMonedaDto createDatosTpCambioMonedaDto() {
        return new DatosTpCambioMonedaDto();
    }

    /**
     * Create an instance of {@link DatosEfacturacionDto }
     * 
     */
    public DatosEfacturacionDto createDatosEfacturacionDto() {
        return new DatosEfacturacionDto();
    }

    /**
     * Create an instance of {@link ConsultarDataPersona }
     * 
     */
    public ConsultarDataPersona createConsultarDataPersona() {
        return new ConsultarDataPersona();
    }

    /**
     * Create an instance of {@link ConsultarTpCambio }
     * 
     */
    public ConsultarTpCambio createConsultarTpCambio() {
        return new ConsultarTpCambio();
    }

    /**
     * Create an instance of {@link ConsultarDataEmpresaResponse }
     * 
     */
    public ConsultarDataEmpresaResponse createConsultarDataEmpresaResponse() {
        return new ConsultarDataEmpresaResponse();
    }

    /**
     * Create an instance of {@link DataGeneralEmpRes }
     * 
     */
    public DataGeneralEmpRes createDataGeneralEmpRes() {
        return new DataGeneralEmpRes();
    }

    /**
     * Create an instance of {@link ConsultarDataPersonaResponse }
     * 
     */
    public ConsultarDataPersonaResponse createConsultarDataPersonaResponse() {
        return new ConsultarDataPersonaResponse();
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link ConsultarDataPersonaResponse }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://ws.saturno.gestion.com/", name = "consultarDataPersonaResponse")
    public JAXBElement<ConsultarDataPersonaResponse> createConsultarDataPersonaResponse(ConsultarDataPersonaResponse value) {
        return new JAXBElement<ConsultarDataPersonaResponse>(_ConsultarDataPersonaResponse_QNAME, ConsultarDataPersonaResponse.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link ConsultarTpCambioResponse }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://ws.saturno.gestion.com/", name = "consultarTpCambioResponse")
    public JAXBElement<ConsultarTpCambioResponse> createConsultarTpCambioResponse(ConsultarTpCambioResponse value) {
        return new JAXBElement<ConsultarTpCambioResponse>(_ConsultarTpCambioResponse_QNAME, ConsultarTpCambioResponse.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link ConsultarTpCambio }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://ws.saturno.gestion.com/", name = "consultarTpCambio")
    public JAXBElement<ConsultarTpCambio> createConsultarTpCambio(ConsultarTpCambio value) {
        return new JAXBElement<ConsultarTpCambio>(_ConsultarTpCambio_QNAME, ConsultarTpCambio.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link ConsultarDataEmpresa }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://ws.saturno.gestion.com/", name = "consultarDataEmpresa")
    public JAXBElement<ConsultarDataEmpresa> createConsultarDataEmpresa(ConsultarDataEmpresa value) {
        return new JAXBElement<ConsultarDataEmpresa>(_ConsultarDataEmpresa_QNAME, ConsultarDataEmpresa.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link RegistrarVenta }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://ws.saturno.gestion.com/", name = "registrarVenta")
    public JAXBElement<RegistrarVenta> createRegistrarVenta(RegistrarVenta value) {
        return new JAXBElement<RegistrarVenta>(_RegistrarVenta_QNAME, RegistrarVenta.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link ConsultarDataEmpresaResponse }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://ws.saturno.gestion.com/", name = "consultarDataEmpresaResponse")
    public JAXBElement<ConsultarDataEmpresaResponse> createConsultarDataEmpresaResponse(ConsultarDataEmpresaResponse value) {
        return new JAXBElement<ConsultarDataEmpresaResponse>(_ConsultarDataEmpresaResponse_QNAME, ConsultarDataEmpresaResponse.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link RegistrarVentaResponse }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://ws.saturno.gestion.com/", name = "registrarVentaResponse")
    public JAXBElement<RegistrarVentaResponse> createRegistrarVentaResponse(RegistrarVentaResponse value) {
        return new JAXBElement<RegistrarVentaResponse>(_RegistrarVentaResponse_QNAME, RegistrarVentaResponse.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link ConsultarDataPersona }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://ws.saturno.gestion.com/", name = "consultarDataPersona")
    public JAXBElement<ConsultarDataPersona> createConsultarDataPersona(ConsultarDataPersona value) {
        return new JAXBElement<ConsultarDataPersona>(_ConsultarDataPersona_QNAME, ConsultarDataPersona.class, null, value);
    }

}
