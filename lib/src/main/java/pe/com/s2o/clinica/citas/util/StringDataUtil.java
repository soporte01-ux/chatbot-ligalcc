package pe.com.s2o.clinica.citas.util;

import pe.com.s2o.clinica.citas.util.NumberUtil;

public class StringDataUtil {
  public static String completeString(String original, int newLength, String aggregate) {
    if (original == null)
      return null; 
    String newStr = original;
    int length = newStr.length();
    while (length < newLength) {
      newStr = String.valueOf(newStr) + aggregate;
      length = newStr.length();
    } 
    return newStr;
  }
  
  public static String completeStringLeft(String original, int newLength, String aggregate) {
    String newStr = original;
    int length = newStr.length();
    while (length < newLength) {
      newStr = String.valueOf(aggregate) + newStr;
      length = newStr.length();
    } 
    return newStr;
  }
  
  public static String completeDoubleDecimals(double value, int decimals) {
    String strValue = String.valueOf(value);
    int iPeriod = strValue.indexOf(".");
    if (iPeriod == -1) {
      strValue = String.valueOf(strValue) + ".";
      strValue = completeString(strValue, strValue.length() + decimals, "0");
    } else {
      int difference = strValue.length() - 1 - iPeriod;
      if (decimals - difference > 0)
        strValue = completeString(strValue, strValue.length() + decimals - difference, "0"); 
    } 
    return strValue;
  }
  
  public static int convertToInt(String string) {
    int value = 0;
    if (string != null && string.trim().length() > 0)
      try {
        value = Integer.parseInt(string);
      } catch (Exception exc) {
        System.out.println("Siteds - Exception converting to int: " + 
            exc.getMessage());
      }  
    return value;
  }
  
  public static double convertToDouble(String string) {
    double value = 0.0D;
    if (string != null && string.trim().length() > 0)
      try {
        value = Double.parseDouble(string);
      } catch (Exception exc) {
        System.out.println("Siteds - Exception converting to double: " + 
            exc.getMessage());
      }  
    return value;
  }
  
  public static double extractDoubleBeginning(String string) {
    if (string == null)
      return 0.0D; 
    double value = 0.0D;
    String str = string.trim();
    int i = 1;
    while (i <= str.length()) {
      double tmp = 0.0D;
      try {
        tmp = Double.parseDouble(str.substring(0, i));
      } catch (Exception e) {
        break;
      } 
      value = tmp;
      i++;
    } 
    return value;
  }
  
  public static boolean hasIpFormat(String ip) {
    boolean isIp = true;
    return isIp;
  }
  
  public static String randomLetter(String str) {
    String random = "";
    if (str != null && str.length() > 0) {
      int index = NumberUtil.random(0, str.length() - 1);
      random = str.substring(index, index + 1);
    } 
    return random;
  }
  
  public static String randomString(String strBase, int numberOfChars, int numberOfDigits) {
    String random = "";
    if (strBase != null && strBase.length() > 0) {
      int i;
      for (i = 0; i < numberOfChars; i++)
        random = String.valueOf(random) + randomLetter(strBase); 
      for (i = 0; i < numberOfDigits; i++)
        random = String.valueOf(random) + String.valueOf(NumberUtil.random(0, 9)); 
    } 
    return random;
  }
  
  public static String removeRepetitions(String str, String repeated) {
    String repstr = String.valueOf(repeated) + repeated;
    String newStr = str;
    while (newStr.indexOf(repstr) != -1)
      newStr = newStr.replaceAll(repstr, repeated); 
    return newStr;
  }
  
  public static String retrieveFileExtension(String fileName) {
    String ext = "";
    int index = fileName.lastIndexOf(".");
    if (index != -1)
      ext = fileName.substring(index, fileName.length()); 
    return ext;
  }
  
  public static String retrieveNumberText(int number) {
    String result = "";
    String strNumber = String.valueOf(number);
    if (strNumber.length() > 6)
      return "DIGIT QUANTITY NOT SUPPORTED"; 
    if (strNumber.length() > 3) {
      result = String.valueOf(result) + retrieveNumberTextMile(strNumber.substring(0, 
            strNumber.length() - 3)) + " ";
      strNumber = strNumber.substring(strNumber.length() - 3);
    } 
    if (strNumber.length() == 3) {
      result = String.valueOf(result) + retrieveNumberTextCent(strNumber) + " ";
    } else if (strNumber.length() == 2) {
      result = String.valueOf(result) + retrieveNumberTextTen(strNumber);
    } else {
      result = String.valueOf(result) + retrieveNumberTextUnit(strNumber);
    } 
    return result;
  }
  
  protected static String retrieveNumberTextMile(String number3digits) {
    String result = "";
    if (number3digits.equals("1")) {
      result = "MIL";
    } else {
      result = String.valueOf(retrieveNumberTextCent(number3digits)) + " MIL";
    } 
    return result;
  }
  
  protected static String retrieveNumberTextCent(String number3digits) {
    String result = "";
    if (number3digits.length() == 1)
      return retrieveNumberTextUnit(number3digits); 
    if (number3digits.length() == 2)
      return retrieveNumberTextTen(number3digits); 
    if (number3digits.equals("100")) {
      result = "CIEN";
    } else if (number3digits.startsWith("1")) {
      result = "CIENTO";
    } else if (number3digits.startsWith("2")) {
      result = "DOSCIENTOS";
    } else if (number3digits.startsWith("3")) {
      result = "TRESCIENTOS";
    } else if (number3digits.startsWith("4")) {
      result = "CUATROCIENTOS";
    } else if (number3digits.startsWith("5")) {
      result = "QUINIENTOS";
    } else if (number3digits.startsWith("6")) {
      result = "SEISCIENTOS";
    } else if (number3digits.startsWith("7")) {
      result = "SETECIENTOS";
    } else if (number3digits.startsWith("8")) {
      result = "OCHOCIENTOS";
    } else if (number3digits.startsWith("9")) {
      result = "NOVECIENTOS";
    } 
    return String.valueOf(result) + " " + retrieveNumberTextTen(number3digits.substring(1));
  }
  
  protected static String retrieveNumberTextTen(String number2digits) {
    String result = "";
    if (number2digits.startsWith("01")) {
      result = "UNO";
    } else if (number2digits.startsWith("02")) {
      result = "DOS";
    } else if (number2digits.startsWith("03")) {
      result = "TRES";
    } else if (number2digits.startsWith("04")) {
      result = "CUATRO";
    } else if (number2digits.startsWith("05")) {
      result = "CINCO";
    } else if (number2digits.startsWith("06")) {
      result = "SEIS";
    } else if (number2digits.startsWith("07")) {
      result = "SIETE";
    } else if (number2digits.startsWith("08")) {
      result = "OCHO";
    } else if (number2digits.startsWith("09")) {
      result = "NUEVE";
    } else if (number2digits.startsWith("10")) {
      result = "DIEZ";
    } else if (number2digits.startsWith("11")) {
      result = "ONCE";
    } else if (number2digits.startsWith("12")) {
      result = "DOCE";
    } else if (number2digits.startsWith("13")) {
      result = "TRECE";
    } else if (number2digits.startsWith("14")) {
      result = "CATORCE";
    } else if (number2digits.startsWith("15")) {
      result = "QUINCE";
    } else if (number2digits.startsWith("16")) {
      result = "DIECISEIS";
    } else if (number2digits.startsWith("17")) {
      result = "DIECISIETE";
    } else if (number2digits.startsWith("18")) {
      result = "DIECIOCHO";
    } else if (number2digits.startsWith("19")) {
      result = "DIECINUEVE";
    } else if (number2digits.startsWith("20")) {
      result = "VEINTE";
    } else if (number2digits.startsWith("2")) {
      result = "VEINTI" + retrieveNumberTextUnit(
          number2digits.substring(1));
    } else if (number2digits.startsWith("30")) {
      result = "TREINTA";
    } else if (number2digits.startsWith("3")) {
      result = "TREINTA Y " + retrieveNumberTextUnit(
          number2digits.substring(1));
    } else if (number2digits.startsWith("40")) {
      result = "CUARENTA";
    } else if (number2digits.startsWith("4")) {
      result = "CUARENTA Y " + retrieveNumberTextUnit(
          number2digits.substring(1));
    } else if (number2digits.startsWith("50")) {
      result = "CINCUENTA";
    } else if (number2digits.startsWith("5")) {
      result = "CINCUENTA Y " + retrieveNumberTextUnit(
          number2digits.substring(1));
    } else if (number2digits.startsWith("60")) {
      result = "SESENTA";
    } else if (number2digits.startsWith("6")) {
      result = "SESENTA Y " + retrieveNumberTextUnit(
          number2digits.substring(1));
    } else if (number2digits.startsWith("70")) {
      result = "SETENTA";
    } else if (number2digits.startsWith("7")) {
      result = "SETENTA Y " + retrieveNumberTextUnit(
          number2digits.substring(1));
    } else if (number2digits.startsWith("80")) {
      result = "OCHENTA";
    } else if (number2digits.startsWith("8")) {
      result = "OCHENTA Y " + retrieveNumberTextUnit(
          number2digits.substring(1));
    } else if (number2digits.startsWith("90")) {
      result = "NOVENTA";
    } else if (number2digits.startsWith("9")) {
      result = "NOVENTA Y " + retrieveNumberTextUnit(
          number2digits.substring(1));
    } 
    return result;
  }
  
  protected static String retrieveNumberTextUnit(String digit) {
    String result = "";
    if (digit.startsWith("1")) {
      result = "UNO";
    } else if (digit.startsWith("2")) {
      result = "DOS";
    } else if (digit.startsWith("3")) {
      result = "TRES";
    } else if (digit.startsWith("4")) {
      result = "CUATRO";
    } else if (digit.startsWith("5")) {
      result = "CINCO";
    } else if (digit.startsWith("6")) {
      result = "SEIS";
    } else if (digit.startsWith("7")) {
      result = "SIETE";
    } else if (digit.startsWith("8")) {
      result = "OCHO";
    } else if (digit.startsWith("9")) {
      result = "NUEVE";
    } 
    return result;
  }
  
  public static String retrieveLevelUp(String code, String separator) {
    String level = "";
    int index = code.lastIndexOf(separator);
    if (index != -1)
      level = code.substring(0, index); 
    return level;
  }
  
  public static int retrieveOcurrences(String str, String occurrence) {
    int n = 1;
    int index = str.indexOf(occurrence, 0);
    while (index != -1) {
      n++;
      if (index + 1 >= str.length())
        break; 
      index = str.indexOf(occurrence, index + 1);
    } 
    return n;
  }
  
  public static String stretchDoubleLeft(double value, int decimals, int newLength, String aggregate) {
    String strValue = String.valueOf(NumberUtil.round(value, decimals));
    return stretchStringLeft(strValue, newLength, aggregate);
  }
  
  public static String stretchDoubleRight(double value, int decimals, int newLength, String aggregate) {
    String strValue = String.valueOf(NumberUtil.round(value, decimals));
    return stretchStringRight(strValue, newLength, aggregate);
  }
  
  public static String stretchStringLeft(String original, int newLength, String aggregate) {
    String newStr = "";
    int oldLength = original.length();
    int actualLength = 0;
    if (oldLength < newLength) {
      int difference = newLength - oldLength;
      while (actualLength < difference) {
        newStr = String.valueOf(newStr) + aggregate;
        actualLength++;
      } 
    } 
    int i = 0;
    while (actualLength < newLength) {
      newStr = String.valueOf(newStr) + original.charAt(i++);
      actualLength++;
    } 
    return newStr;
  }
  
  public static String stretchStringRight(String original, int newLength, String aggregate) {
    String newStr = "";
    int oldLength = original.length();
    int actualLength = 0;
    int minor = (oldLength <= newLength) ? oldLength : newLength;
    int i = 0;
    while (actualLength < minor) {
      newStr = String.valueOf(newStr) + original.charAt(i++);
      actualLength++;
    } 
    while (actualLength < newLength) {
      newStr = String.valueOf(newStr) + aggregate;
      actualLength++;
    } 
    return newStr;
  }
  
  public boolean validateSuffix(String string, String suffix) {
    return string.endsWith(suffix);
  }
  
  public boolean validateSuffixNoCase(String string, String suffix) {
    String upper = string.toUpperCase();
    return upper.endsWith(suffix.toUpperCase());
  }
  
  public static void main(String[] args) {
    int n = 12375;
    System.out.println(retrieveNumberText(n));
  }
}
