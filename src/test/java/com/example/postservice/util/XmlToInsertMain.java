package com.example.postservice.util;//package com.example.postservice.common.property.createvo;
//
//import java.io.File;
//import java.io.FileNotFoundException;
//import java.util.ArrayList;
//import java.util.List;
//import org.dbunit.dataset.Column;
//import org.dbunit.dataset.IDataSet;
//import org.dbunit.dataset.ITable;
//import org.dbunit.dataset.ITableMetaData;
//import org.dbunit.dataset.xml.FlatXmlDataSetBuilder;
//
//public class XmlToInsertMain {
//    public static void main(String[] args) throws Exception {
//        String rootPath = System.getProperty("user.dir");
//        String dbunitPath = "/src/test/resources/dbunit/";
//        String fileName = "company_permission.xml";
//
//        File file = new File(rootPath + dbunitPath + fileName);
//        if (!file.exists()) {
//            throw new FileNotFoundException(String.format("%s not found in classpath", fileName));
//        }
//        FlatXmlDataSetBuilder builder = new FlatXmlDataSetBuilder();
//        IDataSet dataSet = builder.build(file);
//        createInsertSql(dataSet);
//    }
//
//    private static void createInsertSql(IDataSet dataSet) throws Exception {
//        for (String tableName : dataSet.getTableNames()) {
//            ITable table = dataSet.getTable(tableName);
//            ITableMetaData metaData = table.getTableMetaData();
//
//            for (int row = 0; row < table.getRowCount(); row++) {
//                List<String> columns = new ArrayList<>();
//                List<String> values = new ArrayList<>();
//
//                for (Column column : metaData.getColumns()) {
//                    String colName = column.getColumnName();
//                    Object value = table.getValue(row, colName);
//
//                    columns.add(colName);
//                    values.add(value == null || value.toString().equals("[null]") ? "NULL"
//                            : "'" + value.toString().replace("'", "''") + "'");
//                }
//
//                String sql = String.format("INSERT INTO %s (%s) VALUES (%s);",
//                        tableName,
//                        String.join(", ", columns),
//                        String.join(", ", values));
//                System.out.println(sql);
//            }
//        }
//    }
//}
