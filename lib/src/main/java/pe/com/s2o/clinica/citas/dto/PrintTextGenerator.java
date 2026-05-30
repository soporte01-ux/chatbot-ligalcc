package pe.com.s2o.clinica.citas.dto;

import pe.com.s2o.clinica.citas.dto.StringDataUtil;

public class PrintTextGenerator {
  protected String text = "";
  
  public void addText(String someText, int spaceLength, int incrementH, int incrementV, boolean withCarReturn) {
    if (someText == null)
      someText = ""; 
    this.text = String.valueOf(this.text) + retrieveTextForPrint(someText, spaceLength, incrementH, 
        incrementV, withCarReturn);
  }
  
  public static String retrieveTextForPrint(String someText, int spaceLength, int incrementH, int incrementV, boolean withCarReturn) {
    String txt = "";
    if (someText == null)
      someText = ""; 
    if (withCarReturn)
      txt = "\\r"; 
    int i;
    for (i = 1; i <= incrementV; i++)
      txt = String.valueOf(txt) + "\\n"; 
    for (i = 1; i <= incrementH; i++)
      txt = String.valueOf(txt) + " "; 
    txt = String.valueOf(txt) + StringDataUtil.completeString(someText, spaceLength, " ");
    return txt;
  }
  
  public String getText() {
    return this.text;
  }
  
  public void setText(String text) {
    this.text = text;
  }
}
