package com.example.postservice.property.createvo;

import com.example.postservice.property.createvo.vo.CreateFileVO;
import java.io.IOException;
import java.security.GeneralSecurityException;

public class VOMain {

  public static void main(String[] args) throws IOException, GeneralSecurityException {
    TableService tableService = new TableService("tb_user");
    tableService.execute();
    VOService voService = new VOService(
        new CreateFileVO("UserVO" + ".java",
            "com.example.postservice.user.domain.vo",
            "swpark",
            "권한 정보"),
        tableService.geTableColumnMap()
    );
    voService.createFile();
  }
}
