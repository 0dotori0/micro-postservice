package com.example.postservice.property.createvo.constants;

public class DBInfo {

  //local
  public static final String URL = "jdbc:mysql://localhost:3306/base_info_db?createDatabaseIfNotExist=true&autoReconnect=true&useUnicode=true&characterEncoding=utf8&serverTimezone=UTC&useSSL=false";
  public static final String ID = "root";
  public static final String PW = "psw0227!";
  public static final String DB_NAME = "base_info_db";
  //dev
//    public static final String URL = "jdbc:log4jdbc:mysql://192.168.22.108:3306/base_info_db?autoReconnect=true&useUnicode=true&characterEncoding=utf8&serverTimezone=UTC&useSSL=false&allowMultiQueries=true";
//    public static final String ID = "111";
//    public static final String PW = "111111";
//    public static final String DB_NAME = "base_info_db";

  public static final String INT = "Int";

  public static final String FLOAT = "Float";

  public static final String DOUBLE = "Double";

  public static final String DATE_TIME = "datetime";

  public static final String DATE = "DATE";

  public static final String LOCAL_DATE_TIME = "LocalDateTime";

  public static final String LOCAL_DATE = "LocalDate";

  public static final String STRING = "String";
}
