package pe.com.s2o.clinica.citas.dto;

import java.util.Date;
import pe.com.s2o.clinica.citas.dto.PrintTextGenerator;
import pe.com.s2o.util.meta.DateUtil;

public class PrintOaCoberturaTotal {
  public String generateText(String numeroSerie, String numeroRecibo, String codOa, String itemOa, String fechaEmision, String generadoPor, String pacienteHc, String pacienteNombre, String aseguradoraNombre, String especialidad, String medicoNombre, String fechaAtencion, String horaAtencion, String correlativo, int tpOrdAten, String nroConsultorio, int nroVoucher, String periodo) {
    PrintTextGenerator pt = new PrintTextGenerator();
    Date hoy = new Date();
    pt.addText("CORRELATIVO: " + correlativo, 0, 0, 1, true);
    pt.addText("NRO. RECIBO: " + numeroSerie + " " + numeroRecibo, 0, 0, 1, true);
    pt.addText("ORDEN ATEN: " + codOa + "-" + itemOa + "   " + fechaEmision, 0, 0, 1, true);
    pt.addText("NRO. CONSULTORIO: " + nroConsultorio, 0, 0, 1, true);
    pt.addText("GENERADO POR: " + generadoPor, 0, 0, 1, true);
    pt.addText("----------------------------------------", 10, 0, 1, true);
    pt.addText("PACIENTE: ", 0, 0, 1, true);
    pt.addText(String.valueOf(pacienteHc) + " " + pacienteNombre, 0, 0, 1, true);
    pt.addText("Tipo: ASEGURADO", 10, 0, 1, true);
    if (aseguradoraNombre != null || !aseguradoraNombre.equals("")) {
      pt.addText("ASEGURADORA: ", 0, 0, 1, true);
      pt.addText((aseguradoraNombre.length() > 39) ? aseguradoraNombre.substring(0, 39) : aseguradoraNombre, 0, 0, 1, true);
    } 
    pt.addText("----------------------------------------", 10, 0, 1, true);
    pt.addText("ESPECIALIDAD: " + especialidad, 0, 0, 1, true);
    pt.addText("Dr: " + medicoNombre, 0, 0, 1, true);
    pt.addText("Atencion: " + fechaAtencion + " Hora Aprox: " + horaAtencion, 0, 0, 1, true);
    pt.addText("ATENCION COBERTURADA AL 100%: ", 0, 0, 2, true);
    pt.addText("", 0, 0, 2, true);
    pt.addText("", 0, 0, 2, true);
    pt.addText("Fecha Impresi" + DateUtil.toStr(hoy, "yyyy-MM-dd HH:mm"), 0, 0, 2, true);
    pt.addText("", 0, 0, 2, true);
    pt.addText("Reprogramacion de citas medicas hasta 24 horas despues de la cita. Tramites con comprobante de pago original y DNI.", 0, 0, 1, true);
    pt.addText("    VIGENCIA DE FICHA: 7 DIAS   ", 0, 0, 1, true);
    return String.valueOf(pt.getText()) + "\\n\\n";
  }
}
