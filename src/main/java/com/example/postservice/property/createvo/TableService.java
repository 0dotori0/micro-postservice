package com.example.postservice.property.createvo;

import com.example.postservice.property.createvo.constants.DBInfo;
import com.example.postservice.property.createvo.vo.TableColumnVO;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class TableService {

  private String tableName;

  private Map<String, TableColumnVO> tableColumnMap = new LinkedHashMap<>();

  public TableService(String tableName) {
    this.tableName = tableName;
  }

  public void execute() {

    try {
      Connection connection = DriverManager.getConnection(DBInfo.URL, DBInfo.ID, DBInfo.PW);
      Statement statment = connection.createStatement();

      try {
        Class.forName("com.mysql.cj.jdbc.Driver");
        String sql =
            "SELECT" +
                " COLUMN_NAME AS columnName\n" +
                ",DATA_TYPE AS dataType\n" +
                ",COLUMN_COMMENT AS columnComment\n" +
                "FROM\n" +
                "INFORMATION_SCHEMA.columns\n" +
                "WHERE\n" +
                "TABLE_SCHEMA = " + String.format("'%s'\n", DBInfo.DB_NAME) +
                String.format(" AND TABLE_NAME = '%s'", tableName);

        ResultSet resultSet = statment.executeQuery(sql);
        this.tableColumnMap = this.getColumnMap(resultSet);

        resultSet.close();
        statment.close();
        connection.close();

      } catch (Exception ex) {
        ex.printStackTrace();
      } finally {
        try {
          statment.close();
        } catch (SQLException ex) {
          ex.printStackTrace();
        }

        try {
          connection.close();
        } catch (SQLException ex) {
          ex.printStackTrace();
        }
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
  }

  private Map<String, TableColumnVO> getColumnMap(ResultSet resultSet) throws Exception {

    Map tableColumnMap = new HashMap<String, TableColumnVO>();

    if (Objects.nonNull(resultSet)) {
      while (resultSet.next()) {
        TableColumnVO columnVO = new TableColumnVO(
            resultSet.getString("columnName"),
            resultSet.getString("dataType"),
            resultSet.getString("columnComment")
        );

        tableColumnMap.put(columnVO.getColumnName(), columnVO);
      }
    }
    return tableColumnMap;
  }

  public Map<String, TableColumnVO> geTableColumnMap() {
    return this.tableColumnMap;
  }
}
