package com.easyjava.builder;

import com.easyjava.bean.Constants;

import com.easyjava.bean.FieldInfo;
import com.easyjava.bean.TableInfo;

import com.easyjava.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.List;
import java.util.Map;

public class BuildService {
    private static final Logger logger= LoggerFactory.getLogger(BuildService.class);
    public static void execute(TableInfo tableInfo){
        File folder=new File(Constants.PATH_SERVICE);
        if (!folder.exists()){
            folder.mkdirs();
        }
        String className = tableInfo.getBeanName() + "Service";
        File poFile=new File(folder, className +".java");
        OutputStream out=null;
        OutputStreamWriter outw=null;
        BufferedWriter bw=null;
        try {
            out =new FileOutputStream(poFile);
            outw=new OutputStreamWriter(out,"utf8");
            bw=new BufferedWriter(outw);

            bw.write("package "+Constants.PACKAGE_SERVICE +";");
            bw.newLine();
            bw.newLine();


            /*if (tableInfo.getHaveDate() || tableInfo.getHaveDateTime()){
                bw.write("import " + Constants.PACKAGE_ENUMS + ".DateTimePatternEnums;");
                bw.newLine();
                bw.write("import " +Constants.PACKAGE_UTILS + ".DateUtils;");
                bw.newLine();

                bw.write(Constants.BEAN_DATE_FORMAT_CLASS+";");
                bw.newLine();
                bw.write(Constants.BEAN_DATE_UNFORMAT_CLASS+";");
                bw.newLine();

            }*/

            //导包
            bw.write("import " + Constants.PACKAGE_VO + ".PaginationResultVO;");
            bw.newLine();
            bw.write("import " + Constants.PACKAGE_PO + "." + tableInfo.getBeanName()+ ";");
            bw.newLine();
            bw.write("import " + Constants.PACKAGE_QUERY + "." + tableInfo.getBeanParaName()+ ";");
            bw.newLine();
            bw.write("import java.util.List;");
            bw.newLine();
            BuildComment.createClassComment(bw, tableInfo.getComment() + "Service");
            bw.write("public interface " + className + "{");
            bw.newLine();

            BuildComment.createFieldComment(bw, "根据条件查询列表");
            bw.write("\tList<" + tableInfo.getBeanName() +"> findListByParam(" + tableInfo.getBeanParaName() + " query);");
            bw.newLine();

            BuildComment.createFieldComment(bw, "根据条件查询数量");
            bw.write("\tInteger findCountByParam(" + tableInfo.getBeanParaName() + " query);");
            bw.newLine();

            BuildComment.createFieldComment(bw, "分页查询");
            bw.write("\tPaginationResultVO<" + tableInfo.getBeanName() + "> findListByPage(" + tableInfo.getBeanParaName() +" query);");
            bw.newLine();

            BuildComment.createFieldComment(bw, "新增");
            bw.write("\tInteger add(" + tableInfo.getBeanName() + " bean);");
            bw.newLine();

            BuildComment.createFieldComment(bw, "批量新增");
            bw.write("\tInteger addBatch(List<" + tableInfo.getBeanName() + "> listBean);");
            bw.newLine();

            BuildComment.createFieldComment(bw, "批量新增或修改");
            bw.write("\tInteger addOrUpdateBatch(List<" + tableInfo.getBeanName() + "> listBean);");
            bw.newLine();

            for (Map.Entry<String, List<FieldInfo>> entry : tableInfo.getKeyIndexMap().entrySet()) {
                List<FieldInfo> keyFieldInfoList = entry.getValue();

                Integer index=0;
                StringBuffer methodName = new StringBuffer();
                StringBuffer methodParsms = new StringBuffer();

                for (FieldInfo fieldInfo :keyFieldInfoList){
                    index ++;
                    methodName.append(StringUtils.uperCaseFirstLetter(fieldInfo.getPropertyName()));
                    if (index < keyFieldInfoList.size()){
                        methodName.append("And");
                    }
                    methodParsms.append( fieldInfo.getJavaType()+ " " + fieldInfo.getPropertyName());
                    if (index < keyFieldInfoList.size()){
                        methodName.append(", ");
                    }
                }
                BuildComment.createFieldComment(bw,"根据" + methodName + "查询");
                bw.write("\t"+ tableInfo.getBeanName() +" get" + tableInfo.getBeanName() + "By" + methodName + "(" + methodParsms + ");");
                bw.newLine();
                bw.newLine();

                BuildComment.createFieldComment(bw,"根据" + methodName + "更新");
                bw.write("\tInteger update" + tableInfo.getBeanName() + "By" + methodName + "(" + tableInfo.getBeanName() +" bean," + methodParsms + ");");
                bw.newLine();
                bw.newLine();

                BuildComment.createFieldComment(bw,"根据" + methodName + "删除");
                bw.write("\tInteger delete" + tableInfo.getBeanName() + "By" + methodName + "(" + methodParsms + ");");
                bw.newLine();
                bw.newLine();
            }

            bw.write("}");
            bw.newLine();
            bw.flush();
        }catch (Exception e){
            logger.error("创建servic失败",e);
        }finally {
            if (bw!=null){
                try {
                    bw.close();
                }catch (IOException e){
                    e.printStackTrace();
                }
            }
            if (outw!=null){
                try {
                    outw.close();
                }catch (IOException e){
                    e.printStackTrace();
                }
            }
            if (out!=null){
                try {
                    out.close();
                }catch (IOException e){
                    e.printStackTrace();
                }
            }
        }
    }
}
