package com.example.postservice.filter;

import com.example.postservice.config.HTMLCharacterEscapes;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.stream.Collectors;

public class XSSRequestWrapper extends HttpServletRequestWrapper {

    private final HTMLCharacterEscapes characterEscapes = new HTMLCharacterEscapes();
    private final byte[] rawData;

    public XSSRequestWrapper(HttpServletRequest request) throws IOException {
        super(request);
        String requestBody = new BufferedReader(new InputStreamReader(request.getInputStream()))
                .lines()
                .collect(Collectors.joining("\n"));

        this.rawData = characterEscapes.escapeJson(requestBody).getBytes(StandardCharsets.UTF_8);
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
    public String getHeader(String name) {
        return characterEscapes.escape(super.getHeader(name));
    }

    @Override
    public ServletInputStream getInputStream() {
        final ByteArrayInputStream byteStream = new ByteArrayInputStream(rawData);
        return new ServletInputStream() {
            @Override
            public int read() {
                return byteStream.read();
            }

            @Override
            public boolean isFinished() {
                return byteStream.available() == 0;
            }

            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setReadListener(ReadListener readListener) {
            }
        };
    }
}
