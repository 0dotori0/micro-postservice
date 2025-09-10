package com.example.postservice.property.createvo;

import com.example.postservice.property.createvo.constants.DBInfo;
import com.example.postservice.property.createvo.vo.CreateFileVO;
import com.example.postservice.property.createvo.vo.TableColumnVO;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.stream.IntStream;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VOService {

  private CreateFileVO fileVO;
  private Map<String, TableColumnVO> tableColumnMap;

  private StringBuffer headerBuffer = new StringBuffer(); //패키지, import 관련
  private StringBuffer parameterBuffer = new StringBuffer(); //테이블 컬럼 목록 변환
  private StringBuffer tailBuffer = new StringBuffer(); //종료

  public VOService(CreateFileVO fileVO, Map<String, TableColumnVO> tableColumnMap) {
    this.fileVO = fileVO;
    this.tableColumnMap = tableColumnMap;
  }

  public void createFile() {
    this.initHeader();
    this.initConstuctor();
    this.initTail();
    this.createFileVO();
  }

  private void initHeader() {
    SimpleDateFormat dateformat = new SimpleDateFormat("yyyy-MM-dd");

    headerBuffer.append(String.format("package %s;\r\n\r\n", fileVO.getPackagePath()));
    headerBuffer.append("import java.io.Serializable;\n");
    headerBuffer.append("import lombok.Getter;\n");
    headerBuffer.append("import lombok.Setter;\n");
    headerBuffer.append("import io.swagger.v3.oas.annotations.media.Schema;\r\n\r\n");

    parameterBuffer.append(
        "/**\n" +
            String.format(" * CLASS : %s\n", fileVO.getFileName().split("\\.")[0]) +
            String.format(" * USER : %s\n", fileVO.getUser()) +
            String.format(" * DATE : %s\n", dateformat.format(new Date())) +
            String.format(" * DESC : %s\n", fileVO.getDescription()) +
            " */" + "\r\n" +
            "@Getter\n" + "@Setter\n" +
            String.format("public class %s implements Serializable",
                fileVO.getFileName().split("\\.")[0])
    );
  }

  private void initConstuctor() {
    if (Objects.nonNull(tableColumnMap)) {
      parameterBuffer.append("{");

      try {
        Iterator iterator = tableColumnMap.keySet().iterator();

        while (iterator.hasNext()) {
          String key = (String) iterator.next();
          TableColumnVO tableColumnVO = tableColumnMap.getOrDefault(key, null);

          parameterBuffer.append(
              getParameterFormat(tableColumnVO.getDataType(), tableColumnVO.getColumnName(),
                  tableColumnVO.getColumnComment()));
        }

      } catch (Exception ex) {
        ex.printStackTrace();
      }
    }

  }

  private void initTail() {
    tailBuffer.append("\n}\n");
  }

  private String getParameterFormat(String dataType, String columnName, String comment) {
    String result;

    if (dataType.toUpperCase().equals(DBInfo.INT.toUpperCase())) {
      result = DBInfo.INT + "eger";
    } else if (dataType.toUpperCase().equals(DBInfo.FLOAT.toUpperCase())) {
      result = DBInfo.FLOAT;
    } else if (dataType.toUpperCase().equals(DBInfo.DOUBLE.toUpperCase())) {
      result = DBInfo.DOUBLE;
    } else if (dataType.toUpperCase().equals(DBInfo.DATE_TIME.toUpperCase())) {
      if (!headerBuffer.toString().contains("import java.time.LocalDateTime;")) { //import 없으면 선언
        int packageIdx = headerBuffer.indexOf(".Serializable;");
        headerBuffer.insert(packageIdx + ".Serializable;".length(),
            "\nimport java.time.LocalDateTime;\n");
      }

      result = DBInfo.LOCAL_DATE_TIME;
    } else if (dataType.toUpperCase().equals(DBInfo.DATE.toUpperCase())) {
      if (!headerBuffer.toString().contains("import java.time.LocalDate;")) { //import 없으면 선언
        int packageIdx = headerBuffer.indexOf(".Serializable;");
        headerBuffer.insert(packageIdx + ".Serializable;".length(),
            "\nimport java.time.LocalDate;\n");
      }

      result = DBInfo.LOCAL_DATE;
    } else {
      result = DBInfo.STRING;
    }
    String description = String.format("\n\t@Schema(description = \"%s\", example = \"\")\n",
        comment);

    return String.format("%s\tprivate %s %s;\n", description, result,
        this.getParameterName(columnName));
  }

  private String getParameterName(String columnName) {
    String[] names = columnName.split("_");
    StringBuffer stringBuffer = new StringBuffer();

    IntStream.range(0, names.length).forEach(idx -> {

      stringBuffer.append(Objects.equals(idx, 0) ? names[idx].toLowerCase()
          : names[idx].substring(0, 1).toUpperCase() + names[idx].substring(1).toLowerCase());
    });

    return stringBuffer.toString();
  }

  private void createFileVO() {

    Path currentRelativePath = Paths.get("");
    String mainPath = currentRelativePath.toAbsolutePath().toString();
    String subPath = "src" + File.separator + "main" + File.separator + "java" + File.separator
        + fileVO.getPackagePath().replace(".", File.separator);

    File createFile = new File(mainPath + File.separator + subPath);
    if (!createFile.exists()) {
      createFile.mkdirs();
    }

    Path filePath = Paths.get(
        String.format("%s/%s/%s", mainPath, subPath, fileVO.getFileName()));

    try {
      BufferedWriter writer = Files.newBufferedWriter(
          filePath, StandardCharsets.UTF_8,
          StandardOpenOption.CREATE
      );

      writer.write(headerBuffer.toString() + parameterBuffer.toString() + tailBuffer.toString());
      writer.flush();
      writer.close();
    } catch (IOException ex) {
      ex.printStackTrace();
    }
  }
}
