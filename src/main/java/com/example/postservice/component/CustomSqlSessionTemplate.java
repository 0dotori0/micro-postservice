package com.example.postservice.component;

import com.example.microcore.exception.SystemException;
import com.example.microcore.model.ApiCallTraceContextHolder;
import com.example.microcore.util.JsonUtil;
import com.example.postservice.domain.CustomUserDetails;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CustomSqlSessionTemplate extends SqlSessionTemplate {

    private final String CREATED_ID = "createdId";
    private final String UPDATED_ID = "updatedId";
    private final String TRAN_SRC = "tranSrc";

    private final JsonUtil jsonUtils;

    private final ObjectMapper objectMapper;

    public CustomSqlSessionTemplate(SqlSessionFactory sqlSessionFactory, JsonUtil jsonUtils,
            ObjectMapper objectMapper) {
        super(sqlSessionFactory);
        this.jsonUtils = jsonUtils;
        this.objectMapper = objectMapper;
    }

    @Override
    public int insert(String statement, Object parameter) {
        return this.executeWithJsonProcessing(statement, parameter, true);
    }

    @Override
    public int update(String statement, Object parameter) {
        return this.executeWithJsonProcessing(statement, parameter, false);
    }

    @Override
    public int delete(String statement, Object parameter) {
        return super.delete(statement, parameter);
    }

    private int executeWithJsonProcessing(String statement, Object parameter, boolean isInsert) {
        try {
            String jsonData = jsonUtils.convertJsonString(parameter);
            if (this.isValidJsonString(jsonData)) {
                jsonData = isInsert ? this.getCommon(jsonData) : this.getCommonUpdate(jsonData);
                parameter = copyProperty(jsonData, parameter);

                return isInsert ? super.insert(statement, parameter) : super.update(statement, parameter);
            }
        } catch (Exception e) {
            throw new SystemException(e.getMessage());
        }

        return 0;
    }

    private boolean isValidJsonString(String jsonData) {
        return !StringUtils.isEmpty(jsonData) &&
                !Objects.equals(jsonData, "{}") &&
                !Objects.equals(jsonData, "[]");
    }

    private CustomUserDetails getSession() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        try {
            return (!Objects.isNull(System.getProperty("junit.test"))) ? new CustomUserDetails(923456789L,
                    "junit", "$2a$10$uWv3nfq3pas3Cwcqh1NPWeOVWjI3p5BGCXE3Bj82lWmJ1fL9Z2T62", "junitTest",
                    "junit@test.com", List.of(new SimpleGrantedAuthority("ROLE_USER")))
                    : (CustomUserDetails) authentication.getPrincipal();
        } catch (Exception e) {
            throw new SystemException(e.getMessage());
        }
    }

    private String getCommonUpdate(String jsonData) {
        CustomUserDetails customUserDetails = this.getSession();
        String[] parameters = new String[]{"\"updatedId\":", "\"updatedAt\":", "\"tranSrc\":"};

        return this.getData(jsonData, parameters, customUserDetails);
    }

    private String getCommon(String jsonString) {
        CustomUserDetails customUserDetails = this.getSession();
        String jsonData = this.getCommonUpdate(jsonString);
        String[] parameters = new String[]{"\"createdId\":", "\"createdAt\":"};

        return this.getData(jsonData, parameters, customUserDetails);
    }


    private String getData(String jsonData, String[] parameters,
            CustomUserDetails customUserDetails) {
        for (String parameter : parameters) {
            int index = jsonData.indexOf(parameter);

            if (Objects.equals(index, -1)) {
                jsonData = this.setParameter(jsonData, parameter, customUserDetails);
            } else {
                while (index != -1) {
                    int commaIndex = jsonData.indexOf(",", index);
                    int endIndex = jsonData.indexOf("}", index);

                    //comma index 가 -1인경우 괄호 기준으로 subString
                    //두값이 있는경우 괄호가 콤마보다 작으면 괄호기준, 그 외엔 콤마기준
                    String data = Objects.equals(commaIndex, -1) ?
                            jsonData.substring(index, endIndex) : endIndex < commaIndex ?
                            jsonData.substring(index, endIndex) : jsonData.substring(index, commaIndex);

                    jsonData = this.replaceAll(jsonData, parameter, data, customUserDetails);
                    index = jsonData.indexOf(parameter, index + 1);
                }
            }
        }

        return jsonData;
    }

    private String getTranSrc() {

        return ApiCallTraceContextHolder.get();
    }

    private String setParameter(String jsonData, String parameter,
            CustomUserDetails customUserDetails) {
        if (parameter.contains(CREATED_ID) || parameter.contains(UPDATED_ID)) {
            return jsonData.replaceAll("}",
                    String.format(",%s%d}", parameter, customUserDetails.getUserId()));
        } else if (parameter.contains(TRAN_SRC)) {
            return jsonData.replaceAll("}",
                    String.format(",%s\"%s\"}", parameter, this.getTranSrc()));
        } else {
            return jsonData.replaceAll("}", String.format(",%s\"%s\"}", parameter,
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
        }
    }

    private String replaceAll(String jsonData, String parameter, String data,
            CustomUserDetails customUserDetails) {
        if (parameter.contains(CREATED_ID) || parameter.contains(UPDATED_ID)) {
            return jsonData.replaceAll(data,
                    String.format("%s%d", parameter, customUserDetails.getUserId()));
        } else if (parameter.contains(TRAN_SRC)) {
            return jsonData.replaceAll(data,
                    String.format("%s\"%s\"", parameter, this.getTranSrc()));
        } else {
            return jsonData.replaceAll(data, String.format("%s\"%s\"", parameter,
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
        }
    }

    private Object copyProperty(String jsonData, Object parameter) throws Exception {
        if (parameter instanceof Map<?, ?>) {
            //Map 설정된 데이터 각각 세팅
            Map<String, Object> paramMap = objectMapper.readValue(jsonData, new TypeReference<>() {
            });
            Map<String, Object> parameterMap = (Map<String, Object>) parameter;

            for (String key : paramMap.keySet()) {
                if (paramMap.get(key) instanceof List<?> dataList) {
                    Class<?> className = ((List<?>) parameterMap.get(key)).getFirst().getClass();
                    List<?> targetList = (List<?>) parameterMap.get(key);
                    for (int i = 0; i < dataList.size(); i++) {
                        BeanUtils.copyProperties(objectMapper.convertValue(dataList.get(i), className),
                                targetList.get(i));
                    }

                    parameterMap.put(key, targetList);
                }
            }
        } else {
            BeanUtils.copyProperties(jsonUtils.convertJsonToClass(jsonData, parameter.getClass()),
                    parameter);
        }

        return parameter;
    }
}