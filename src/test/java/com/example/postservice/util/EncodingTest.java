package com.example.postservice.util;//package com.example.postservice.util;
//
//import com.example.postservice.base.AbstractControllerTest;
//import org.jasypt.encryption.pbe.StandardPBEStringEncryptor;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Value;
//
//public class EncodingTest extends AbstractControllerTest {
//
//  @Value("${jasypt.encryptor.password}")
//  private String secretKey;
//
//  @Test
//  @DisplayName("1. DB URL, 아이디, 패스워드 암복호화")
//  void test1() {
//    String encryptUrl = jasyptEncrypt(
//        "jdbc:log4jdbc:mysql://localhost:3306/base_info_db?createDatabaseIfNotExist=true&autoReconnect=true&useUnicode=true&characterEncoding=utf8&serverTimezone=UTC&useSSL=false");
//    String encryptUserName = jasyptEncrypt("root");
//    String encryptPassword = jasyptEncrypt("psw0227!");
//
//    System.out.println("encryptUrl : " + encryptUrl);
//    System.out.println("encryptUsername : " + encryptUserName);
//    System.out.println("encryptPassword : " + encryptPassword);
//  }
//
//  private String jasyptEncrypt(String input) {
//    StandardPBEStringEncryptor encryptor = new StandardPBEStringEncryptor();
//    encryptor.setAlgorithm("PBEWithMD5AndDES");
//    encryptor.setPassword(secretKey);
//    return encryptor.encrypt(input);
//  }
//
//  private String jasyptDecryt(String input) {
//    StandardPBEStringEncryptor encryptor = new StandardPBEStringEncryptor();
//    encryptor.setAlgorithm("PBEWithMD5AndDES");
//    encryptor.setPassword(secretKey);
//    return encryptor.decrypt(input);
//  }
//}
