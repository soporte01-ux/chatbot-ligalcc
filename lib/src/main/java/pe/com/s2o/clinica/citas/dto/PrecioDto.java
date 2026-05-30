package pe.com.s2o.clinica.citas.dto;

public class PrecioDto {

	/**
     * Precio segun negociacion pero sin el descuento
     */
    private double precioNegociado;

    /**
     * Precio segun negociacion con descuento
     */
    private double precioNegociadoConDescuento;

    /**
     * Precio segun negociacion con aplicacion del descuento y coaseguro.
     * Solo es establecido para asegurados y sociales
     */
    private double precioNegociadoConDescuentoCoaseguro;

    /**
     * Tipo de calculo que se aplica para el item
     * Para procedimientos se emplea:
     * 0 precio
     * 1 factor
     */
    private int tipoCalculo;

    /**
     * Porcentaje de descuento aplicado. Para segus puede ser un porcentaje
     * aplicado sobre el factor.
     */
    private double porcentajeDescuento;

    /**
     * Coaseguro que aplica para el servicio, en caso sea una excepción,
     * en Hospitalización.
     */
    private double coaseguro;

    /*
     * Indica si el SEGUS es inafecto a coaseguro, es decir que al precio negociado
     * no se le aplicará coaseguro.
     */
    private boolean inafectoCoaseguro;
    private boolean afectoIgv;

    /*
     *
     * COMISION PAGO EFECTIVO
     */
    private double comisionPagoEfectivo;


    /*
     * Monto por atención virtual
     */
    private double precioVirtual;

    public double getComisionPagoEfectivo() {
        return comisionPagoEfectivo;
    }

    public void setComisionPagoEfectivo(double comisionPagoEfectivo) {
        this.comisionPagoEfectivo = comisionPagoEfectivo;
    }

    public boolean getAfectoIgv() {
        return afectoIgv;
    }

    public void setAfectoIgv(boolean afectoIgv) {
        this.afectoIgv = afectoIgv;
    }

    public double getPrecioNegociado() {
        return precioNegociado;
    }

    public void setPrecioNegociado(double precioNegociado) {
        this.precioNegociado = precioNegociado;
    }

    public double getPrecioNegociadoConDescuento() {
        return precioNegociadoConDescuento;
    }

    public void setPrecioNegociadoConDescuento(double precioNegociadoConDescuento) {
        this.precioNegociadoConDescuento = precioNegociadoConDescuento;
    }

    public double getPrecioNegociadoConDescuentoCoaseguro() {
        return precioNegociadoConDescuentoCoaseguro;
    }

    public void setPrecioNegociadoConDescuentoCoaseguro(double precioNegociadoConDescuentoCoaseguro) {
        this.precioNegociadoConDescuentoCoaseguro = precioNegociadoConDescuentoCoaseguro;
    }

    public int getTipoCalculo() {
        return tipoCalculo;
    }

    public void setTipoCalculo(int tipoCalculo) {
        this.tipoCalculo = tipoCalculo;
    }

    public double getPorcentajeDescuento() {
        return porcentajeDescuento;
    }

    public void setPorcentajeDescuento(double porcentajeDescuento) {
        this.porcentajeDescuento = porcentajeDescuento;
    }

    public double getCoaseguro() {
        return coaseguro;
    }

    public void setCoaseguro(double coaseguro) {
        this.coaseguro = coaseguro;
    }

    public boolean getInafectoCoaseguro() {
        return inafectoCoaseguro;
    }

    public void setInafectoCoaseguro(boolean inafectoCoaseguro) {
        this.inafectoCoaseguro = inafectoCoaseguro;
    }

    public double getPrecioVirtual() {
        return precioVirtual;
    }

    public void setPrecioVirtual(double precioVirtual) {
        this.precioVirtual = precioVirtual;
    }

    @Override
    public String toString() {
        return "PrecioDto{" + "precioNegociado=" + precioNegociado +
                ", precioNegociadoConDescuento=" + precioNegociadoConDescuento +
                ", precioNegociadoConDescuentoCoaseguro=" + precioNegociadoConDescuentoCoaseguro + '}';
    }
}
