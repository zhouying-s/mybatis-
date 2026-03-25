package com.easyjava.builder;

import com.easyjava.bean.Constants;
import com.easyjava.bean.FieldInfo;
import com.easyjava.bean.TableInfo;
import com.easyjava.utils.JsonUtils;
import com.easyjava.utils.PropertiesUtils;
import com.easyjava.utils.StringUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BuliderTable {
    //日志
    private static final Logger logger= LoggerFactory.getLogger(BuliderTable.class);
    //连接
    private static Connection conn=null;

    private static String SQL_SHOW_TABLE_STATUS="show table status";//表格数量

    private static String SQL_SHOW_TABLE_FIELDS="show full fields from %s";

    private static String SQL_SHOW_TABLE_INDEX="show index from %s";
    static {
        String driverName= PropertiesUtils.getString("db.driver.name");
        String url=PropertiesUtils.getString("db.url");
        String user=PropertiesUtils.getString("db.username");
        String password=PropertiesUtils.getString("db.password");
        try {
            Class.forName(driverName);
            conn= DriverManager.getConnection(url,user,password);
        }catch (Exception e) {
            logger.error("数据库连接失败",e);
        }
    }

    public static List<TableInfo> getTables(){
        PreparedStatement ps=null;
        ResultSet tableResult=null;
        List<TableInfo> tableInfoList = new ArrayList();
        try {
            ps=conn.prepareStatement(SQL_SHOW_TABLE_STATUS);
            tableResult=ps.executeQuery();
            while (tableResult.next()){
                String tableName=tableResult.getString("name");
                String comment=tableResult.getString("comment");
                //logger.info("tableName:{},comment:{}",tableName,comment);

                String beanName=tableName;
                if(Constants.IGNORE_TABLE_PERFIX){
                    beanName=tableName.substring(beanName.indexOf("_")+1);
                }
                beanName=processFiled(beanName,true);
                TableInfo tableInfo=new TableInfo();
                tableInfo.setTableName(tableName);
                tableInfo.setBeanName(beanName);
                tableInfo.setComment(comment);
                tableInfo.setBeanParaName(beanName+Constants.SUFFIX_BEAN_QUERY);
                //logger.info("bean{}",beanName);
                readFieldInfo(tableInfo);
                getKeyIndexInfo(tableInfo);
                //logger.info("表:{}",JsonUtils.convertObj2Json(tableInfo));
                //logger.info("tableInfo:{}",JsonUtils.convertObj2Json(tableInfo));
                tableInfoList.add(tableInfo);
            }
        }catch (Exception e){
            logger.error("读表失败",e);
        }finally {
            if (tableResult !=null){
                try {
                    tableResult.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
            if (ps!=null){
                try {
                    ps.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
            if(conn!=null){
                try {
                    conn.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return tableInfoList;
    }
    private static void readFieldInfo(TableInfo tableInfo){
        PreparedStatement ps=null;
        ResultSet fieldResult=null;
        List<FieldInfo> fieldInfoList = new ArrayList();
        List<FieldInfo> filedExtendList = new ArrayList();
        try {
            ps=conn.prepareStatement(String.format(SQL_SHOW_TABLE_FIELDS,tableInfo.getTableName()));
            fieldResult=ps.executeQuery();
            Boolean haveDateTime=false;
            Boolean haveDate=false;
            Boolean haveBigDecimal=false;

            while (fieldResult.next()){
                String field=fieldResult.getString("field");
                String type=fieldResult.getString("type");
                String extra=fieldResult.getString("extra");
                String comment=fieldResult.getString("comment");
                if (type.indexOf("(")>0){
                    type=type.substring(0,type.indexOf("("));
                }
                String propertyName=processFiled(field,false);

                FieldInfo fieldInfo=new FieldInfo();
                fieldInfoList.add(fieldInfo);

                fieldInfo.setFieldName(field);
                fieldInfo.setComment(comment);
                fieldInfo.setSqlType(type);
                fieldInfo.setAutoIncrement("auto_increment".equalsIgnoreCase(extra)?true:false);
                fieldInfo.setPropertyName(propertyName);
                fieldInfo.setJavaType(processJavaType(type));

                if (ArrayUtils.contains(Constants.SQL_DATA_TIME_TYPES,type)){
                    haveDateTime=true;
                }
                if (ArrayUtils.contains(Constants.SQL_DATA_TYPES,type)){
                   haveDate=true;
                }
                if (ArrayUtils.contains(Constants.SQL_DECIMAL_TYPE,type)){
                    haveBigDecimal=true;
                }
                if (ArrayUtils.contains(Constants.SQL_STRING_TYPE,type)) {
                    FieldInfo fuzzyField = new FieldInfo();
                    fuzzyField.setJavaType(fieldInfo.getJavaType());
                    fuzzyField.setPropertyName(propertyName + Constants.SUFFIX_BEAN_QUERY_FUZZY);
                    fuzzyField.setFieldName(fieldInfo.getFieldName());
                    fuzzyField.setSqlType(type);
                    filedExtendList.add(fuzzyField);
                }
                if (ArrayUtils.contains(Constants.SQL_DATA_TIME_TYPES,type) || ArrayUtils.contains(Constants.SQL_DATA_TYPES,type)) {
                    FieldInfo timeStartField = new FieldInfo();
                    timeStartField.setJavaType("String");
                    timeStartField.setPropertyName(propertyName + Constants.SUFFIX_BEAN_QUERY_TIME_START);
                    timeStartField.setFieldName(fieldInfo.getFieldName());
                    timeStartField.setSqlType(type);
                    filedExtendList.add(timeStartField);

                    FieldInfo timeEndField = new FieldInfo();
                    timeEndField.setJavaType("String");
                    timeEndField.setPropertyName(propertyName + Constants.SUFFIX_BEAN_QUERY_TIME_END);
                    timeEndField.setFieldName(fieldInfo.getFieldName());
                    timeEndField.setSqlType(type);
                    filedExtendList.add(timeEndField);
                }
            }
            tableInfo.setHaveDate(haveDate);
            tableInfo.setHaveDateTime(haveDateTime);
            tableInfo.setHaveBigDecimal(haveBigDecimal);
            tableInfo.setFieldList(fieldInfoList);
            tableInfo.setFieldExtendList(filedExtendList);
        }catch (Exception e){
            logger.error("读表失败",e);
        }finally {
            if (fieldResult !=null){
                try {
                    fieldResult.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
            if (ps!=null){
                try {
                    ps.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        }

    }

    private static List<FieldInfo> getKeyIndexInfo(TableInfo tableInfo){
        PreparedStatement ps=null;
        ResultSet fieldResult=null;
        List<FieldInfo> fieldInfoList = new ArrayList();
        try {
            Map<String,FieldInfo> tempMap=new HashMap();
            for (FieldInfo fieldInfo: tableInfo.getFieldList()){
                tempMap.put(fieldInfo.getFieldName(),fieldInfo);
            }

            ps=conn.prepareStatement(String.format(SQL_SHOW_TABLE_INDEX,tableInfo.getTableName()));
            fieldResult=ps.executeQuery();
            while (fieldResult.next()){
                String keyName=fieldResult.getString("key_name");
                Integer nonUnique=fieldResult.getInt("non_unique");
                String columnName=fieldResult.getString("column_name");
                if (nonUnique == 1) {
                    continue;
                }
                List<FieldInfo> keyFieldList =tableInfo.getKeyIndexMap().get(keyName);
                if (keyFieldList==null){
                    keyFieldList=new ArrayList();
                    tableInfo.getKeyIndexMap().put(keyName,keyFieldList);
                }
                /*for (FieldInfo fieldInfo :tableInfo.getFieldList()){
                    if (fieldInfo.getFieldName().equals(columnName)){
                        keyFieldList.add(fieldInfo);
                    }
                }*/
                keyFieldList.add(tempMap.get(columnName));
            }
        }catch (Exception e){
            logger.error("读取索引失败",e);
        }finally {
            if (fieldResult !=null){
                try {
                    fieldResult.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
            if (ps!=null){
                try {
                    ps.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return fieldInfoList;
    }


    private static String processFiled(String field,Boolean uperCaseFistLetter){
        StringBuffer sb=new StringBuffer();
        String[] fields=field.split("_");
        sb.append(uperCaseFistLetter? StringUtils.uperCaseFirstLetter(fields[0]) :fields[0]);
        for (int i=1,len=fields.length;i<len;i++){
            sb.append(StringUtils.uperCaseFirstLetter(fields[i]));
        }
        return sb.toString();
    }
    private static String processJavaType(String type){
        if (ArrayUtils.contains(Constants.SQL_INTEGER_TYPES,type)){
            return "Integer";
        } else if (ArrayUtils.contains(Constants.SQL_LONG_TYPE,type)) {
            return "Long";
        }else if (ArrayUtils.contains(Constants.SQL_STRING_TYPE,type)) {
            return "String";
        }else if (ArrayUtils.contains(Constants.SQL_DECIMAL_TYPE,type)) {
            return "BigDecimal";
        }else if (ArrayUtils.contains(Constants.SQL_DATA_TIME_TYPES,type) || ArrayUtils.contains(Constants.SQL_DATA_TYPES,type)) {
            return "Date";
        }else {
            throw new RuntimeException("无法识别类型:"+type);
        }
    }
}
