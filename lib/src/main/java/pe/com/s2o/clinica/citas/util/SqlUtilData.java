package pe.com.s2o.clinica.citas.util;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import pe.com.s2o.util.meta.DateUtil;
import pe.com.s2o.util.meta.MapOfMap;
import pe.com.s2o.util.meta.SupplierCnxDriverManager;
import pe.com.s2o.util.meta.exception.SqlMasDeUnRegistroException;

public class SqlUtilData {
  private static SimpleDateFormat df8601 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
  
  private static SimpleDateFormat df4y2m2d_2h2m = new SimpleDateFormat("yyyyMMdd HHmm");
  
  private static final String sPreInsertInto = "INSERT INTO ";
  
  private static final String sPreUpdate = "UPDATE  ";
  
  private static final String sSet = " SET ";
  
  private static final String sPreDelete = "DELETE FROM ";
  
  private static final String sPreSelect = "SELECT ";
  
  private static final String sPreFrom = " FROM ";
  
  private static final String sPreSelectFrom = "SELECT * FROM ";
  
  private static final String sPreSelectCount = "SELECT COUNT(*) FROM ";
  
  private static final String sWhere = " WHERE ";
  
  private static final String sAnd = " AND ";
  
  private static final String sInsertValues = ") VALUES( ";
  
  private static final String sNULL = "NULL";
  
  private static final String msgMasDeUnRegistro = "No se permite actualizar mas de un registro";
  
  private static final String sColumnName = "COLUMN_NAME";
  
  private static List<Map<String, Object>> rsToHashMap(ResultSet rs) throws SQLException {
    List<Map<String, Object>> lst = new ArrayList<>();
    ResultSetMetaData metaData = rs.getMetaData();
    int colCount = metaData.getColumnCount();
    while (rs.next()) {
      Map<String, Object> map = new HashMap<>();
      for (int i = 1; i <= colCount; i++)
        map.put(metaData.getColumnLabel(i), rs.getObject(i)); 
      lst.add(map);
    } 
    return lst;
  }
  
  private static Object[] rsToArray(ResultSet rs) throws SQLException {
    Object[] arr = null;
    ResultSetMetaData metaData = rs.getMetaData();
    int colCount = metaData.getColumnCount();
    if (rs.next()) {
      arr = new Object[colCount];
      for (int i = 1; i <= colCount; i++)
        arr[i - 1] = rs.getObject(i); 
    } 
    return arr;
  }
  
  private static List<Object[]> rsToList(ResultSet rs) throws SQLException {
    List<Object[]> lst = new ArrayList();
    Object[] arr = null;
    ResultSetMetaData metaData = rs.getMetaData();
    int colCount = metaData.getColumnCount();
    while (rs.next()) {
      arr = new Object[colCount];
      for (int i = 1; i <= colCount; i++)
        arr[i - 1] = rs.getObject(i); 
      lst.add(arr);
    } 
    return lst;
  }
  
  private static Map<String, Object> rsToHashMapUnico(ResultSet rs) throws SQLException {
    ResultSetMetaData metaData = rs.getMetaData();
    int colCount = metaData.getColumnCount();
    Map<String, Object> map = null;
    if (rs.next()) {
      map = new HashMap<>();
      for (int i = 1; i <= colCount; i++)
        map.put(metaData.getColumnLabel(i), rs.getObject(i)); 
    } 
    return map;
  }
  
  public static List<Map<String, Object>> selectTodos(String schema, String table, Connection cnx) {
    List<Map<String, Object>> lst = new ArrayList<>();
    String sql = "SELECT * FROM " + schema + "." + table;
    try {
      PreparedStatement pst = cnx.prepareStatement(sql);
      ResultSet rs = pst.executeQuery();
      lst = rsToHashMap(rs);
    } catch (SQLException e) {
      throw new RuntimeException(e);
    } 
    return lst;
  }
  
  public static List<Map<String, Object>> select(String schema, String table, Connection cnx, Map<String, Object> criterios) {
    List<Map<String, Object>> lst = new ArrayList<>();
    StringBuilder sb = new StringBuilder("SELECT * FROM " + schema + "." + table + " WHERE ");
    int n = criterios.entrySet().size();
    int i = 0;
    boolean esCadena = false;
    for (Map.Entry<String, Object> entry : criterios.entrySet()) {
      i++;
      esCadena = entry.getValue() instanceof String;
      sb.append(entry.getKey());
      sb.append("=");
      if (esCadena) {
        sb.append("'");
        sb.append(entry.getValue().toString());
        sb.append("'");
      } else {
        sb.append(entry.getValue().toString());
      } 
      if (i < n)
        sb.append(" AND "); 
    } 
    try {
      PreparedStatement pst = cnx.prepareStatement(sb.toString());
      ResultSet rs = pst.executeQuery();
      lst = rsToHashMap(rs);
    } catch (SQLException e) {
      throw new RuntimeException(e);
    } 
    return lst;
  }
  
  public static Object selectValor(String schema, String table, Connection cnx, Map<String, Object> criterios, String campoNombre) {
    Object obj = null;
    StringBuilder sb = new StringBuilder("SELECT " + campoNombre + " FROM " + schema + "." + table + " WHERE ");
    int n = criterios.entrySet().size();
    int i = 0;
    boolean esCadena = false;
    for (Map.Entry<String, Object> entry : criterios.entrySet()) {
      i++;
      esCadena = entry.getValue() instanceof String;
      sb.append(entry.getKey());
      sb.append("=");
      if (esCadena) {
        sb.append("'");
        sb.append(entry.getValue().toString());
        sb.append("'");
      } else {
        sb.append(entry.getValue().toString());
      } 
      if (i < n)
        sb.append(" AND "); 
    } 
    try {
      PreparedStatement pst = cnx.prepareStatement(sb.toString());
      ResultSet rs = pst.executeQuery();
      if (rs.next())
        obj = rs.getObject(campoNombre); 
    } catch (SQLException e) {
      throw new RuntimeException(e);
    } 
    return obj;
  }
  
  public static Object selectValor(String schema, String table, Connection cnx, String campoNombre, String paramNombre, Object paramValor) {
    Object obj = null;
    StringBuilder sb = new StringBuilder("SELECT " + campoNombre + " FROM " + schema + "." + table + " WHERE ");
    int i = 0;
    boolean esCadena = false;
    esCadena = paramValor instanceof String;
    sb.append(paramNombre);
    sb.append("=");
    if (esCadena) {
      sb.append("'");
      sb.append(paramValor.toString());
      sb.append("'");
    } else {
      sb.append(paramValor.toString());
    } 
    try {
      PreparedStatement pst = cnx.prepareStatement(sb.toString());
      ResultSet rs = pst.executeQuery();
      if (rs.next())
        obj = rs.getObject(campoNombre); 
    } catch (SQLException e) {
      throw new RuntimeException(e);
    } 
    return obj;
  }
  
  public static Object selectValor(String sql, Connection cnx, Object[] paramVals) {
    Object obj = null;
    try {
      PreparedStatement pst = cnx.prepareStatement(sql);
      for (int i = 0; i < paramVals.length; i++) {
        if (paramVals[i] instanceof Map.Entry) {
          Map.Entry<Object, Integer> entry = (Map.Entry<Object, Integer>)paramVals[i];
          pst.setObject(i + 1, entry.getKey(), ((Integer)entry.getValue()).intValue());
        } else {
          pst.setObject(i + 1, paramVals[i]);
        } 
      } 
      ResultSet rs = pst.executeQuery();
      if (rs.next())
        obj = rs.getObject(1); 
    } catch (SQLException e) {
      throw new RuntimeException(e);
    } 
    return obj;
  }
  
  public static Object[] selectValores(String sql, Connection cnx, Object[] paramVals) {
    Object[] obj = null;
    try {
      PreparedStatement pst = cnx.prepareStatement(sql);
      for (int i = 0; i < paramVals.length; i++) {
        if (paramVals[i] instanceof Map.Entry) {
          Map.Entry<Object, Integer> entry = (Map.Entry<Object, Integer>)paramVals[i];
          pst.setObject(i + 1, entry.getKey(), ((Integer)entry.getValue()).intValue());
        } else {
          pst.setObject(i + 1, paramVals[i]);
        } 
      } 
      ResultSet rs = pst.executeQuery();
      obj = rsToArray(rs);
    } catch (SQLException e) {
      throw new RuntimeException(e);
    } 
    return obj;
  }
  
  public static Map<String, String> consultarColInfo(String schema, String table, Connection cnx) {
    Map<String, String> map = new HashMap<>();
    try {
      DatabaseMetaData metadata = cnx.getMetaData();
      ResultSet rsmd = metadata.getColumns(null, schema, table, null);
      while (rsmd.next()) {
        String name = rsmd.getString("COLUMN_NAME");
        String type = rsmd.getString("TYPE_NAME");
        int size = rsmd.getInt("COLUMN_SIZE");
        String info = String.valueOf(type) + "(" + size + ")";
        int nullable = rsmd.getInt("NULLABLE");
        if (nullable == 1) {
          info = String.valueOf(info) + " NULL";
        } else {
          info = String.valueOf(info) + " NOT NULL";
        } 
        String remarks = rsmd.getString("REMARKS");
        if (remarks != null) {
          remarks = remarks.replaceAll("(\\r|\\n)", ". ");
          info = String.valueOf(info) + " " + remarks;
        } 
        map.put(name, info);
      } 
    } catch (Exception e) {
      throw new RuntimeException(e.getMessage());
    } 
    return map;
  }
  
  public static Map<String, Object> selectUnico(String schema, String table, Connection cnx, Map<String, Object> criterios) {
    Map<String, Object> map = null;
    StringBuilder sb = new StringBuilder("SELECT * FROM " + schema + "." + table + " WHERE ");
    int n = criterios.entrySet().size();
    int i = 0;
    boolean esCadena = false;
    for (Map.Entry<String, Object> entry : criterios.entrySet()) {
      i++;
      esCadena = entry.getValue() instanceof String;
      sb.append(entry.getKey());
      sb.append("=");
      if (esCadena) {
        sb.append("'");
        sb.append(entry.getValue().toString());
        sb.append("'");
      } else {
        sb.append(entry.getValue().toString());
      } 
      if (i < n)
        sb.append(" AND "); 
    } 
    try {
      PreparedStatement pst = cnx.prepareStatement(sb.toString());
      ResultSet rs = pst.executeQuery();
      map = rsToHashMapUnico(rs);
    } catch (SQLException e) {
      throw new RuntimeException(e);
    } 
    return map;
  }
  
  public static Map<String, Object> selectUnico(String schema, String table, Connection cnx, String campoNombre, Object campoValor) {
    Map<String, Object> map = null;
    StringBuilder sb = new StringBuilder("SELECT * FROM " + schema + "." + table + " WHERE ");
    boolean esCadena = false;
    esCadena = campoValor instanceof String;
    sb.append(campoNombre);
    sb.append("=");
    if (esCadena) {
      sb.append("'");
      sb.append(campoValor.toString());
      sb.append("'");
    } else {
      sb.append(campoValor.toString());
    } 
    try {
      PreparedStatement pst = cnx.prepareStatement(sb.toString());
      ResultSet rs = pst.executeQuery();
      map = rsToHashMapUnico(rs);
    } catch (SQLException e) {
      throw new RuntimeException(e);
    } 
    return map;
  }
  
  public static Map<String, Object> selectUnico(String schema, String table, Connection cnx, String campoNombre, Object campoValor, String campoNombre2, Object campoValor2) {
    Map<String, Object> map = null;
    StringBuilder sb = new StringBuilder("SELECT * FROM " + schema + "." + table + " WHERE ");
    boolean esCadena = false;
    esCadena = campoValor instanceof String;
    sb.append(campoNombre);
    sb.append("=");
    if (esCadena) {
      sb.append("'");
      sb.append(campoValor.toString());
      sb.append("'");
    } else {
      sb.append(campoValor.toString());
    } 
    sb.append(" AND ");
    sb.append(" ");
    esCadena = campoValor2 instanceof String;
    sb.append(campoNombre2);
    sb.append("=");
    if (esCadena) {
      sb.append("'");
      sb.append(campoValor2.toString());
      sb.append("'");
    } else {
      sb.append(campoValor2.toString());
    }
    try {
      PreparedStatement pst = cnx.prepareStatement(sb.toString());
      ResultSet rs = pst.executeQuery();
      map = rsToHashMapUnico(rs);
    } catch (SQLException e) {
      throw new RuntimeException(e);
    } 
    return map;
  }
  
  public static Map<String, Object> selectUnico(String schema, String table, Connection cnx, String campoNombre, Object campoValor, String campoNombre2, Object campoValor2, String campoNombre3, Object campoValor3) {
    Map<String, Object> map = null;
    StringBuilder sb = new StringBuilder("SELECT * FROM " + schema + "." + table + " WHERE ");
    boolean esCadena = false;
    esCadena = campoValor instanceof String;
    sb.append(campoNombre);
    sb.append("=");
    if (esCadena) {
      sb.append("'");
      sb.append(campoValor.toString());
      sb.append("'");
    } else {
      sb.append(campoValor.toString());
    } 
    sb.append(" AND ");
    sb.append(" ");
    esCadena = campoValor2 instanceof String;
    sb.append(campoNombre2);
    sb.append("=");
    if (esCadena) {
      sb.append("'");
      sb.append(campoValor2.toString());
      sb.append("'");
    } else {
      sb.append(campoValor2.toString());
    } 
    sb.append(" AND ");
    sb.append(" ");
    esCadena = campoValor3 instanceof String;
    sb.append(campoNombre3);
    sb.append("=");
    if (esCadena) {
      sb.append("'");
      sb.append(campoValor3.toString());
      sb.append("'");
    } else {
      sb.append(campoValor3.toString());
    } 
    try {
      PreparedStatement pst = cnx.prepareStatement(sb.toString());
      ResultSet rs = pst.executeQuery();
      map = rsToHashMapUnico(rs);
    } catch (SQLException e) {
      throw new RuntimeException(e);
    } 
    return map;
  }
  
  public static Object selectValor(String schema, String table, Connection cnx, String campoNombre, Object campoValor, String campoRetornoNombre) {
    Object obj = null;
    StringBuilder sb = new StringBuilder("SELECT " + campoRetornoNombre + " FROM " + schema + "." + table + " WHERE ");
    boolean esCadena = false;
    esCadena = campoValor instanceof String;
    sb.append(campoNombre);
    sb.append("=");
    if (esCadena) {
      sb.append("'");
      sb.append(campoValor.toString());
      sb.append("'");
    } else {
      sb.append(campoValor.toString());
    } 
    try {
      PreparedStatement pst = cnx.prepareStatement(sb.toString());
      ResultSet rs = pst.executeQuery();
      if (rs.next())
        obj = rs.getObject(campoRetornoNombre); 
    } catch (SQLException e) {
      throw new RuntimeException(e);
    } 
    return obj;
  }
  
  public static int selectCount(String schema, String table, Connection cnx, String campoNombre, Object campoValor) {
    StringBuilder sb = new StringBuilder("SELECT COUNT(*) FROM " + schema + "." + table + " WHERE ");
    boolean esCadena = false;
    esCadena = campoValor instanceof String;
    sb.append(campoNombre);
    sb.append("=");
    if (esCadena) {
      sb.append("'");
      sb.append(campoValor.toString());
      sb.append("'");
    } else {
      sb.append(campoValor.toString());
    } 
    try {
      PreparedStatement pst = cnx.prepareStatement(sb.toString());
      ResultSet rs = pst.executeQuery();
      rs.next();
      return rs.getInt(1);
    } catch (SQLException e) {
      throw new RuntimeException(e);
    } 
  }
  
  public static int selectCount(String schema, String table, Connection cnx, String campoNombre, Object campoValor, String campoNombre2, Object campoValor2) {
    StringBuilder sb = new StringBuilder("SELECT COUNT(*) FROM " + schema + "." + table + " WHERE ");
    boolean esCadena = false;
    esCadena = campoValor instanceof String;
    sb.append(campoNombre);
    sb.append("=");
    if (esCadena) {
      sb.append("'");
      sb.append(campoValor.toString());
      sb.append("'");
    } else {
      sb.append(campoValor.toString());
    } 
    sb.append(" AND ");
    esCadena = campoValor2 instanceof String;
    sb.append(campoNombre2);
    sb.append("=");
    if (esCadena) {
      sb.append("'");
      sb.append(campoValor2.toString());
      sb.append("'");
    } else {
      sb.append(campoValor2.toString());
    } 
    try {
      PreparedStatement pst = cnx.prepareStatement(sb.toString());
      ResultSet rs = pst.executeQuery();
      rs.next();
      return rs.getInt(1);
    } catch (SQLException e) {
      throw new RuntimeException(e);
    } 
  }
  
  public static int selectCount(String schema, String table, Connection cnx, Map<String, Object> criterios) {
    List<Map<String, Object>> lst = new ArrayList<>();
    StringBuilder sb = new StringBuilder("SELECT COUNT(*) FROM " + schema + "." + table + " WHERE ");
    int n = criterios.entrySet().size();
    int i = 0;
    boolean esCadena = false;
    for (Map.Entry<String, Object> entry : criterios.entrySet()) {
      i++;
      esCadena = entry.getValue() instanceof String;
      sb.append(entry.getKey());
      sb.append("=");
      if (esCadena) {
        sb.append("'");
        sb.append(entry.getValue().toString());
        sb.append("'");
      } else {
        sb.append(entry.getValue().toString());
      } 
      if (i < n)
        sb.append(" AND "); 
    } 
    try {
      PreparedStatement pst = cnx.prepareStatement(sb.toString());
      ResultSet rs = pst.executeQuery();
      rs.next();
      return rs.getInt(1);
    } catch (SQLException e) {
      throw new RuntimeException(e);
    } 
  }
  
  public static Object insert(String schema, String table, Map<String, Object> map, Connection cnx) {
    int r = 0;
    StringBuilder sb = new StringBuilder();
    sb.append("INSERT INTO ");
    sb.append(schema);
    sb.append(".");
    sb.append(table);
    sb.append("(");
    int i = 0;
    int n = map.entrySet().size();
    for (Map.Entry<String, Object> e : map.entrySet()) {
      sb.append(e.getKey());
      if (++i < n)
        sb.append(","); 
    } 
    sb.append(") VALUES( ");
    Date fecha = null;
    String strFecha = null;
    i = 0;
    Map<Integer, Object> mapParam = new HashMap<>();
    for (Map.Entry<String, Object> e : map.entrySet()) {
      Object o = e.getValue();
      if (o instanceof String) {
        try {
          fecha = df8601.parse(o.toString());
          strFecha = df4y2m2d_2h2m.format(fecha);
          sb.append("TO_TIMESTAMP('");
          sb.append(strFecha);
          sb.append("','YYYYMMDD HH24MI')");
        } catch (ParseException e1) {
          sb.append("'");
          sb.append(o.toString());
          sb.append("'");
        } 
      } else if (o instanceof java.math.BigDecimal || o instanceof Integer || o instanceof Double) {
        sb.append(o.toString());
      } else if (o == null) {
        sb.append("NULL");
      } else {
        sb.append("?");
        mapParam.put(Integer.valueOf(mapParam.size() + 1), o);
      } 
      if (++i < n)
        sb.append(","); 
    } 
    sb.append(")");
    PreparedStatement pst = null;
    try {
      String sql = sb.toString();
      pst = cnx.prepareStatement(sql, 1);
      if (!mapParam.isEmpty())
        for (Map.Entry<Integer, Object> en : mapParam.entrySet())
          pst.setObject(((Integer)en.getKey()).intValue(), en.getValue());  
      r = pst.executeUpdate();
      ResultSet generatedKeys = pst.getGeneratedKeys();
      if (generatedKeys.next())
        return generatedKeys.getObject(1); 
      return null;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    } 
  }
  
  public static int update(String schema, String table, Map<String, Object> map, String campoUnico, Connection cnx) {
    int n = selectCount(schema, table, cnx, campoUnico, map.get(campoUnico));
    if (n > 1)
      throw new SqlMasDeUnRegistroException("No se permite actualizar mas de un registro"); 
    int r = 0;
    StringBuilder sb = new StringBuilder();
    sb.append("UPDATE  ");
    sb.append(schema);
    sb.append(".");
    sb.append(table);
    sb.append(" SET ");
    int i = 0;
    n = map.entrySet().size();
    Date fecha = null;
    String strFecha = null;
    i = 0;
    Map<Integer, Object> mapParam = new HashMap<>();
    for (Map.Entry<String, Object> e : map.entrySet()) {
      sb.append(e.getKey());
      sb.append("=");
      Object object = e.getValue();
      if (object == null) {
        sb.append("NULL");
      } else if (object instanceof String) {
        try {
          fecha = df8601.parse(object.toString());
          strFecha = df4y2m2d_2h2m.format(fecha);
          sb.append("TO_TIMESTAMP('");
          sb.append(strFecha);
          sb.append("','YYYYMMDD HH24MI')");
        } catch (ParseException e1) {
          sb.append("'");
          sb.append(object.toString());
          sb.append("'");
        } 
      } else if (object instanceof java.math.BigDecimal || object instanceof Integer || object instanceof Double) {
        sb.append(object.toString());
      } else {
        sb.append("?");
        mapParam.put(Integer.valueOf(mapParam.size() + 1), object);
      } 
      if (++i < n)
        sb.append(","); 
    } 
    sb.append(" WHERE ");
    sb.append(campoUnico);
    sb.append("=");
    Object o = map.get(campoUnico);
    if (o instanceof String) {
      sb.append("'");
      sb.append(o.toString());
      sb.append("'");
    } else if (o instanceof java.math.BigDecimal || o instanceof Integer || o instanceof Double) {
      sb.append(o.toString());
    } 
    PreparedStatement pst = null;
    try {
      pst = cnx.prepareStatement(sb.toString());
      if (!mapParam.isEmpty())
        for (Map.Entry<Integer, Object> en : mapParam.entrySet())
          pst.setObject(((Integer)en.getKey()).intValue(), en.getValue());  
      r = pst.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException(e);
    } 
    return r;
  }
  
  public static int update(String schema, String table, String campoUnico, Object campoUnicoValor, String campoActualizadoNombre, Object campoActualizadoValor, Connection cnx) {
    int n = selectCount(schema, table, cnx, campoUnico, campoUnicoValor);
    if (n > 1)
      throw new SqlMasDeUnRegistroException("No se permite actualizar mas de un registro"); 
    int r = 0;
    StringBuilder sb = new StringBuilder();
    sb.append("UPDATE  ");
    sb.append(schema);
    sb.append(".");
    sb.append(table);
    sb.append(" SET ");
    int i = 0;
    Date fecha = null;
    String strFecha = null;
    i = 0;
    Map<Integer, Object> mapParam = new HashMap<>();
    sb.append(campoActualizadoNombre);
    sb.append("=");
    Object o = campoActualizadoValor;
    if (o instanceof String) {
      try {
        fecha = df8601.parse(o.toString());
        strFecha = df4y2m2d_2h2m.format(fecha);
        sb.append("TO_TIMESTAMP('");
        sb.append(strFecha);
        sb.append("','YYYYMMDD HH24MI')");
      } catch (ParseException e1) {
        sb.append("'");
        sb.append(o.toString());
        sb.append("'");
      } 
    } else if (o instanceof java.math.BigDecimal || o instanceof Integer || o instanceof Double) {
      sb.append(o.toString());
    } else {
      sb.append("?");
      mapParam.put(Integer.valueOf(mapParam.size() + 1), o);
    } 
    sb.append(" WHERE ");
    sb.append(campoUnico);
    sb.append("=");
    o = campoUnicoValor;
    if (o instanceof String) {
      sb.append("'");
      sb.append(o.toString());
      sb.append("'");
    } else if (o instanceof java.math.BigDecimal || o instanceof Integer || o instanceof Double) {
      sb.append(o.toString());
    } 
    System.out.println(sb.toString());
    PreparedStatement pst = null;
    try {
      pst = cnx.prepareStatement(sb.toString());
      if (!mapParam.isEmpty())
        for (Map.Entry<Integer, Object> en : mapParam.entrySet())
          pst.setObject(((Integer)en.getKey()).intValue(), en.getValue());  
      r = pst.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException(e);
    } 
    return r;
  }
  
  public static int delete(String schema, String table, String campoUnico, Object campoValor, Connection cnx) {
    int n = selectCount(schema, table, cnx, campoUnico, campoValor);
    if (n > 1)
      throw new SqlMasDeUnRegistroException("No se permite actualizar mas de un registro"); 
    int r = 0;
    StringBuilder sb = new StringBuilder();
    sb.append("DELETE FROM ");
    sb.append(schema);
    sb.append(".");
    sb.append(table);
    sb.append(" WHERE ");
    sb.append(campoUnico);
    sb.append("=");
    if (campoValor instanceof String) {
      sb.append("'");
      sb.append(campoValor.toString());
      sb.append("'");
    } else if (campoValor instanceof java.math.BigDecimal || campoValor instanceof Integer || campoValor instanceof Double) {
      sb.append(campoValor.toString());
    } 
    System.out.println(sb.toString());
    PreparedStatement pst = null;
    try {
      pst = cnx.prepareStatement(sb.toString());
      r = pst.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException(e);
    } 
    return r;
  }
  
  public static int delete(String schema, String table, String campoUnico, Object campoValor, String campoUnico2, Object campoValor2, Connection cnx) {
    int n = selectCount(schema, table, cnx, campoUnico, campoValor, campoUnico2, campoValor2);
    if (n > 1)
      throw new SqlMasDeUnRegistroException("No se permite actualizar mas de un registro"); 
    int r = 0;
    StringBuilder sb = new StringBuilder();
    sb.append("DELETE FROM ");
    sb.append(schema);
    sb.append(".");
    sb.append(table);
    sb.append(" WHERE ");
    sb.append(campoUnico);
    sb.append("=");
    if (campoValor instanceof String) {
      sb.append("'");
      sb.append(campoValor.toString());
      sb.append("'");
    } else if (campoValor instanceof java.math.BigDecimal || campoValor instanceof Integer || campoValor instanceof Double) {
      sb.append(campoValor.toString());
    } 
    sb.append(" AND ");
    sb.append(campoUnico2);
    sb.append("=");
    if (campoValor2 instanceof String) {
      sb.append("'");
      sb.append(campoValor2.toString());
      sb.append("'");
    } else if (campoValor2 instanceof java.math.BigDecimal || campoValor2 instanceof Integer || campoValor2 instanceof Double) {
      sb.append(campoValor2.toString());
    } 
    System.out.println(sb.toString());
    PreparedStatement pst = null;
    try {
      pst = cnx.prepareStatement(sb.toString());
      r = pst.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException(e);
    } 
    return r;
  }
  
  public static String getMd5(String input) {
    try {
      MessageDigest md = MessageDigest.getInstance("MD5");
      byte[] messageDigest = md.digest(input.getBytes());
      BigInteger no = new BigInteger(1, messageDigest);
      String hashtext = no.toString(16);
      while (hashtext.length() < 32)
        hashtext = "0" + hashtext; 
      return hashtext;
    } catch (NoSuchAlgorithmException e) {
      throw new RuntimeException(e);
    } 
  }
  
  private static void imprimirCodigoTbl(String tbl, Connection cnx, boolean incluirAuditoria) {
    Map<String, String> mapCol = consultarColInfo("sch_clinica", tbl, cnx);
    String variable = String.valueOf(tbl.substring(0, 1).toUpperCase()) + tbl.substring(1);
    while (variable.indexOf("_") >= 0) {
      int index = variable.indexOf("_");
      variable = variable.replace("_", "");
      variable = String.valueOf(variable.substring(0, index)) + variable.substring(index, index + 1).toUpperCase() + variable.substring(index + 1);
    } 
    System.out.println("private static final String s" + variable + " = \"" + tbl + "\";");
    if (!incluirAuditoria)
      mapCol = (Map<String, String>)mapCol.entrySet().stream().filter(e -> (!((String)e.getKey()).endsWith("fcreacion") && !((String)e.getKey()).endsWith("usrcreacion") && !((String)e.getKey()).endsWith("ipcreacion") && !((String)e.getKey()).endsWith("fregistro") && !((String)e.getKey()).endsWith("usrregistro") && !((String)e.getKey()).endsWith("ipregistro"))).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)); 
    for (String columna : mapCol.keySet()) {
      String info = mapCol.get(columna);
      variable = String.valueOf(columna.substring(0, 1).toUpperCase()) + columna.substring(1);
      while (variable.indexOf("_") >= 0) {
        int index = variable.indexOf("_");
        variable = variable.replace("_", "");
        variable = String.valueOf(variable.substring(0, index)) + variable.substring(index, index + 1).toUpperCase() + variable.substring(index + 1);
      } 
      variable = "s" + variable;
      System.out.println("private static final String " + variable + " = \"" + columna + "\"; // " + info);
    } 
  }
  
  private static void imprimirCodigoTblInsert(String tbl, Connection cnx) {
    Map<String, String> mapCol = consultarColInfo("sch_clinica", tbl, cnx);
    String variable = String.valueOf(tbl.substring(0, 1).toUpperCase()) + tbl.substring(1);
    while (variable.indexOf("_") >= 0) {
      int index = variable.indexOf("_");
      variable = variable.replace("_", "");
      variable = String.valueOf(variable.substring(0, index)) + variable.substring(index, index + 1).toUpperCase() + variable.substring(index + 1);
    } 
    String varMap = String.valueOf(variable.substring(3).substring(0, 1).toLowerCase()) + variable.substring(4);
    String varTbl = "s" + variable;
    String codigo = "";
    codigo = String.valueOf(codigo) + "Date hoy = new Date();\njava.sql.Timestamp hoyts = new java.sql.Timestamp(hoy.getTime());\n";
    codigo = String.valueOf(codigo) + "Map<String, Object> " + varMap + " = new HashMap<String, Object>();\n";
    List<String> lstCol = (List<String>)mapCol.keySet().stream().collect(Collectors.toList());
    Collections.sort(lstCol);
    for (String columna : lstCol) {
      String info = mapCol.get(columna);
      variable = String.valueOf(columna.substring(0, 1).toUpperCase()) + columna.substring(1);
      while (variable.indexOf("_") >= 0) {
        int index = variable.indexOf("_");
        variable = variable.replace("_", "");
        variable = String.valueOf(variable.substring(0, index)) + variable.substring(index, index + 1).toUpperCase() + variable.substring(index + 1);
      } 
      variable = "s" + variable;
      boolean esAudFecha = !(!columna.endsWith("fcreacion") && !columna.endsWith("fregistro"));
      boolean esAudUsr = !(!columna.endsWith("usrcreacion") && !columna.endsWith("usrregistro"));
      boolean esAudIp = !(!columna.endsWith("ipcreacion") && !columna.endsWith("ipregistro"));
      if (esAudFecha) {
        codigo = String.valueOf(codigo) + varMap + ".put(" + variable + ", hoyts);\n";
        continue;
      } 
      if (esAudIp) {
        codigo = String.valueOf(codigo) + varMap + ".put(" + variable + ", requestData.getRemoteAddress());\n";
        continue;
      } 
      if (esAudUsr) {
        codigo = String.valueOf(codigo) + varMap + ".put(" + variable + ", requestData.getUsuario());\n";
        continue;
      } 
      String metodo = null;
      if (info.startsWith("int") || info.startsWith("serial")) {
        metodo = "mint";
      } else if (info.startsWith("varchar")) {
        metodo = "mString";
      } else if (info.startsWith("timestamp")) {
        metodo = "mString";
      } 
      if (metodo == null) {
        codigo = String.valueOf(codigo) + varMap + ".put(" + variable + ", Mapo.m(mapIn, " + variable + ")); // " + info + "\n";
        continue;
      } 
      codigo = String.valueOf(codigo) + varMap + ".put(" + variable + ", Mapo." + metodo + "(mapIn, " + variable + ")); // " + info + "\n";
    } 
    codigo = String.valueOf(codigo) + "SqlUtil.insert(sEsquema, " + varTbl + ", " + varMap + ", cnx);\nconfig.txFin(cnx);\n";
    System.out.println(codigo);
  }
  
  public static List<Map<String, Object>> execSelect(String sqlSelect, Connection cnx, Object[] paramVal) {
    List<Map<String, Object>> lst = new ArrayList<>();
    try {
      PreparedStatement pst = cnx.prepareStatement(sqlSelect);
      for (int i = 0; i < paramVal.length; i++) {
        Object object = paramVal[i];
        pst.setObject(i + 1, object);
      } 
      ResultSet rs = pst.executeQuery();
      lst = rsToHashMap(rs);
    } catch (SQLException e) {
      throw new RuntimeException(e);
    } 
    return lst;
  }
  
  public static Map<String, Object> execSelectUnico(String sqlSelect, Connection cnx, Object[] paramVal) {
    Map<String, Object> map = null;
    try {
      PreparedStatement pst = cnx.prepareStatement(sqlSelect);
      for (int i = 0; i < paramVal.length; i++) {
        Object object = paramVal[i];
        pst.setObject(i + 1, object);
      } 
      ResultSet rs = pst.executeQuery();
      map = rsToHashMapUnico(rs);
    } catch (SQLException e) {
      throw new RuntimeException(e);
    } 
    return map;
  }
  
  public static Object execSelectVal(String sqlSelect, Connection cnx, Object[] paramVal) {
    Object obj = null;
    try {
      PreparedStatement pst = cnx.prepareStatement(sqlSelect);
      for (int i = 0; i < paramVal.length; i++) {
        Object object = paramVal[i];
        pst.setObject(i + 1, object);
      } 
      ResultSet rs = pst.executeQuery();
      rs.next();
      obj = rs.getObject(1);
    } catch (SQLException e) {
      throw new RuntimeException(e);
    } 
    return obj;
  }
  
  private MapOfMap<String, Integer, Map<String, Object>> mapCache = new MapOfMap();
  
  public Map<String, Object> byId(String schema, String table, Connection cnx, String campoNombre, int id) {
    Map<String, Object> map = (Map<String, Object>)this.mapCache.get(table, Integer.valueOf(id));
    if (map == null) {
      map = selectUnico(schema, table, cnx, campoNombre, Integer.valueOf(id));
      this.mapCache.add(table, Integer.valueOf(id), map);
    } 
    return map;
  }
  
  private static String selectFechaPorPersonaYFechaCitaEfectiva = "select cm.citamedica_fhcita from \tsch_clinica.tbl_citamedica cm    inner join sch_clinica.tbl_ordatencionamb oa_amb on    (cm.citamedica_cod = oa_amb.ordatencionamb_citamedica_cod)    inner join sch_clinica.tbl_ordatenciondet oad on    (oa_amb.ordatencionamb_ordatenciondet_cod = oad.ordatenciondet_ordatencion_cod and     oa_amb.ordatencionamb_ordatenciondet_item = oad.ordatenciondet_item)    inner join sch_clinica.tbl_predocvnt pdv on    (oad.ordatenciondet_predocvnt_cod = pdv.predocvnt_cod and     pdv.predocvnt_estado <> 0 and pdv.predocvnt_estado <> 3) where cm.citamedica_estado = 1 and    cm.citamedica_fhcita < ? and cm.citamedica_persona_cod = ? order by cm.citamedica_fhcita desc limit 1";
  
  private static String selectFechaEmPorPacienteYFhCitaEfectiva = "SELECT e.emergencia_consulta_fcreacion FROM sch_clinica.tbl_emergencia_consulta e    inner join sch_clinica.tbl_ordatencion o on    (e.emergencia_consulta_oacod = o.ordatencion_cod)    inner join sch_clinica.tbl_ordatenciondet oad on    (e.emergencia_consulta_oacod = oad.ordatenciondet_ordatencion_cod and     e.emergencia_consulta_oaitem = oad.ordatenciondet_item)    inner join sch_clinica.tbl_predocvnt pdv on    (oad.ordatenciondet_predocvnt_cod = pdv.predocvnt_cod and     pdv.predocvnt_estado <> 0 and pdv.predocvnt_estado <> 3) WHERE e.emergencia_consulta_estado <> 2     AND o.ordatencion_paciente_cod = ?    AND e.emergencia_consulta_fcreacion < ? ORDER BY e.emergencia_consulta_fcreacion DESC LIMIT 1";
  
  public static void main(String[] args) throws SQLException {
    SupplierCnxDriverManager cnxsup = new SupplierCnxDriverManager(
        "jdbc:postgresql://172.16.12.50:5433/dbclinica_desarrollo", "emorocco", "emorocco", 
        "org.postgresql.Driver");
    List<Map<String, Object>> lst = null;
    String ip = "192.168.1.12";
    Connection cnx = cnxsup.get();
    String tbl = "tbl_citamedica";
    tbl = "tbl_espprofatencion";
    tbl = "tbl_paciente";
    tbl = "tbl_persona_familia";
    tbl = "tbl_ordatencion";
    tbl = "tbl_ordatencionaseg";
    tbl = "tbl_predocvnt";
    tbl = "tbl_predocvntdet";
    tbl = "tbl_ordatenciondet";
    tbl = "tbl_ordatencionasegdet";
    tbl = "tbl_ordatencionaseg_siteds";
    tbl = "tbl_caja_turno";
    imprimirCodigoTbl(tbl, cnx, true);
    imprimirCodigoTblInsert(tbl, cnx);
    System.out.println("NEGO: " + selectValor("sch_clinica", "tbl_aseguradora", cnx, "aseguradora_cod", Integer.valueOf(2), "aseguradora_negociacionprecio_coddflt"));
    System.out.println("NEGO: " + selectValor("sch_clinica", "tbl_aseguradora", cnx, "aseguradora_cod", Integer.valueOf(2), "aseguradora_negociacionprecio_coddflt"));
    Date fhCita = DateUtil.toDate("2023-02-01 22:00", "yyyy-MM-dd HH:mm");
    int personaCodigo = 4314;
    Date fechaUltimoCita = (Date)selectValor(selectFechaPorPersonaYFechaCitaEfectiva, cnx, new Object[] { new AbstractMap.SimpleEntry<>(fhCita, Integer.valueOf(93)), Integer.valueOf(personaCodigo) });
    System.out.println("fechaUltimoCita " + fechaUltimoCita);
    Date fechaUltimoEmergencia = (Date)selectValor(selectFechaEmPorPacienteYFhCitaEfectiva, cnx, new Object[] { Integer.valueOf(personaCodigo), new AbstractMap.SimpleEntry<>(fhCita, Integer.valueOf(93)) });
    System.out.println("fechaUltimoEmergencia " + fechaUltimoEmergencia);
  }
}
