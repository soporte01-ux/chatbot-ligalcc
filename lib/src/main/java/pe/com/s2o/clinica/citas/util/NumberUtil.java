package pe.com.s2o.clinica.citas.util;

import java.text.DecimalFormat;

public class NumberUtil {
  public static Integer convertToInteger(String numberText) {
    Integer number = null;
    try {
      number = new Integer(Integer.parseInt(numberText.trim()));
    } catch (Exception e) {
      number = null;
    } 
    return number;
  }
  
  public static Long convertToLong(String numberText) {
    Long number = null;
    try {
      number = new Long(Long.parseLong(numberText.trim()));
    } catch (Exception e) {
      number = null;
    } 
    return number;
  }
  
  public static Double convertToDouble(String numberText) {
    Double number = null;
    try {
      number = new Double(Double.parseDouble(numberText.trim()));
    } catch (Exception e) {
      number = null;
    } 
    return number;
  }
  
  public static int random(int start, int end) {
    double r = Math.random();
    int dif = end - start + 1;
    int n = (int)(r * 10000.0D) % dif;
    return n + start;
  }
  
  public static double round(double value, int decimals) {
    double miles = 1.0D;
    String format = "";
    for (int i = 0; i < decimals; i++) {
      miles *= 10.0D;
      format = String.valueOf(format) + "#";
    } 
    DecimalFormat dfo = new DecimalFormat("#." + format);
    String valFormatted = dfo.format(value * miles);
    valFormatted = valFormatted.replaceAll(",", ".");
    return Math.round(Double.parseDouble(valFormatted)) / miles;
  }
  
  public static String roundToString(double value, int decimals) {
    double miles = 1.0D;
    for (int i = 0; i < decimals; i++)
      miles *= 10.0D; 
    String str = String.valueOf(Math.round(value * miles) / miles);
    int completion = decimals - str.length() - 1 - str.indexOf(".");
    for (int j = 0; j < completion; j++)
      str = String.valueOf(str) + "0"; 
    return str;
  }
  
  public static String decimalPart(double value) {
    String strvalue = String.valueOf(value);
    int ipoint = strvalue.indexOf(".");
    return (ipoint != -1 && ipoint != strvalue.length() - 1) ? 
      strvalue.substring(ipoint + 1) : "00";
  }
  
  public static double ceil(double numberValue, int decimals) {
    boolean roundNormal = false;
    double rounded = 0.0D;
    String strSinRedondeo = "";
    String value = String.valueOf(numberValue);
    String strDec = "";
    String strEnt = value.substring(0, value.indexOf(".") + 1);
    String strDec2 = value.substring(value.indexOf(".") + 1, value.length());
    if (decimals != 0) {
      if (strDec2.length() < decimals)
        decimals = strDec2.length(); 
      if (strDec2.length() > decimals) {
        strDec = value.substring(value.indexOf(".") + 1, value.indexOf(".") + 1 + decimals);
        int[] nros = new int[strDec.length()];
        int x;
        for (x = 0; x < strDec.length(); x++) {
          String dec = strDec.substring(x, x + 1);
          nros[x] = Integer.parseInt(dec);
        } 
        for (x = strDec.length() - 1; x >= 0; x--) {
          if (x == strDec.length() - 1 && nros[x] != 9) {
            nros[x] = nros[x] + 1;
          } else if (x == strDec.length() - 1 && nros[x] == 9) {
            if (x - 1 < 0) {
              rounded = Math.ceil(numberValue);
              roundNormal = true;
              break;
            } 
            nros[x - 1] = nros[x - 1] + 1;
            nros[x] = 0;
          } 
          if (nros[x] == 10) {
            if (x - 1 < 0) {
              rounded = Math.ceil(numberValue);
              roundNormal = true;
              break;
            } 
            nros[x - 1] = nros[x - 1] + 1;
            nros[x] = 0;
          } 
        } 
        for (x = 0; x <= strDec.length() - 1; x++)
          strEnt = String.valueOf(strEnt) + nros[x]; 
        if (!roundNormal)
          rounded = Double.parseDouble(strEnt); 
      } else {
        strDec = value.substring(value.indexOf(".") + 1, value.indexOf(".") + 1 + decimals);
        strSinRedondeo = String.valueOf(strEnt) + strDec;
        rounded = Double.parseDouble(strSinRedondeo);
      } 
    } else {
      int[] nros = new int[strDec2.length()];
      for (int x = 0; x < strDec2.length(); x++) {
        String dec = strDec2.substring(x, x + 1);
        nros[x] = Integer.parseInt(dec);
      } 
      double v = Double.valueOf(strDec2).doubleValue();
      if (v > 0.0D) {
        rounded = Math.ceil(numberValue);
      } else {
        rounded = numberValue;
      } 
    } 
    return rounded;
  }
}
