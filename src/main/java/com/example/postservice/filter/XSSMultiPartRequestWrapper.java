package com.example.postservice.filter;

import com.example.postservice.config.HTMLCharacterEscapes;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import org.springframework.web.multipart.MultipartHttpServletRequest;

public class XSSMultiPartRequestWrapper extends HttpServletRequestWrapper {

    private final MultipartHttpServletRequest multipartRequest;

    private final HTMLCharacterEscapes characterEscapes = new HTMLCharacterEscapes();

    public XSSMultiPartRequestWrapper(HttpServletRequest request) {
        super(request);
        this.multipartRequest = (MultipartHttpServletRequest) request;
    }

    @Override
    public String getParameter(String name) {
        return characterEscapes.escape(super.getParameter(name));
    }

    @Override
    public String[] getParameterValues(String name) {
        String[] values = super.getParameterValues(name);
        if (Objects.isNull(values)) {
            return null;
        }
        String[] escaped = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            escaped[i] = characterEscapes.escape(values[i]);
        }
        return escaped;
    }

    @Override
    public Map<String, String[]> getParameterMap() {
        Map<String, String[]> parameterMap = multipartRequest.getParameterMap();
        Map<String, String[]> resultMap = new HashMap<>();
        for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
            resultMap.put(entry.getKey(),
                    Arrays.stream(entry.getValue()).map(characterEscapes::escape)
                            .toArray(String[]::new));
        }
        return resultMap;
    }
}
