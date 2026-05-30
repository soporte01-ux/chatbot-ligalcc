package pe.com.s2o.clinica.citas.dto;

import pe.com.s2o.clinica.citas.dto.PrintTextGenerator;

public class PrintReprogramacion {
  public String generateText(String especialidad, String medico, int nroHc, String paciente, String pacienteTipo, String fechaAtencion, String horaAproximada, String nroOa, String emisor, String consultorio) {
    PrintTextGenerator pt = new PrintTextGenerator();
    pt.addText(" CONSULTA MEDICA: " + especialidad, 0, 0, 1, true);
    pt.addText("MEDICO: " + medico, 0, 0, 1, true);
    pt.addText("NUMERO HC: " + nroHc, 0, 0, 1, true);
    pt.addText("PACIENTE: " + paciente, 10, 0, 1, true);
    pt.addText("TIPO: " + pacienteTipo, 10, 0, 1, true);
    pt.addText("----------------------------------------", 10, 0, 1, true);
    pt.addText("FECHA ATENCION: " + fechaAtencion, 10, 0, 1, true);
    pt.addText("HORA APROXIMADA: " + horaAproximada, 10, 0, 1, true);
    pt.addText("CONSULTORIO: " + consultorio, 10, 0, 1, true);
    pt.addText("NRO OA: " + nroOa, 30, 0, 1, true);
    pt.addText("----------------------------------------", 10, 0, 1, true);
    pt.addText("EMITIDO POR: " + emisor, 10, 0, 1, true);
    return pt.getText();
  }
}
