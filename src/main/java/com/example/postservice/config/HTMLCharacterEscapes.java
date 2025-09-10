package com.example.postservice.config;

import com.fasterxml.jackson.core.SerializableString;
import com.fasterxml.jackson.core.io.CharacterEscapes;
import com.fasterxml.jackson.core.io.SerializedString;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.commons.text.translate.AggregateTranslator;
import org.apache.commons.text.translate.CharSequenceTranslator;
import org.apache.commons.text.translate.EntityArrays;
import org.apache.commons.text.translate.LookupTranslator;

public class HTMLCharacterEscapes extends CharacterEscapes {

    private final int[] asciiEscapes = CharacterEscapes.standardAsciiEscapesForJSON();
    private final CharSequenceTranslator translator;

    public HTMLCharacterEscapes() {
        this.init();

        Map<CharSequence, CharSequence> lookupMap = Stream.of(EntityArrays.HTML40_EXTENDED_ESCAPE,
                        EntityArrays.ISO8859_1_ESCAPE)
                .flatMap(map -> map.entrySet().stream())
                .collect(Collectors.toMap(
                        Map.Entry::getKey, // 키
                        Map.Entry::getValue // 값
                ));
        lookupMap.putAll(Map.of(
                "<", "&lt;",
                ">", "&gt;",
                "(", "&#40;",
                ")", "&#41;",
                "#", "&#35;",
                "'", "&#39;"
        ));

        // 2. XSS 방지 처리 특수 문자 인코딩 값 지정
        translator = new AggregateTranslator(
                new LookupTranslator(lookupMap)
        );
    }

    private void init() {
        // 1. XSS 방지 처리할 특수 문자 지정
        asciiEscapes['<'] = CharacterEscapes.ESCAPE_CUSTOM;
        asciiEscapes['>'] = CharacterEscapes.ESCAPE_CUSTOM;
        asciiEscapes['&'] = CharacterEscapes.ESCAPE_CUSTOM;
        asciiEscapes['('] = CharacterEscapes.ESCAPE_CUSTOM;
        asciiEscapes[')'] = CharacterEscapes.ESCAPE_CUSTOM;
        asciiEscapes['#'] = CharacterEscapes.ESCAPE_CUSTOM;
        asciiEscapes['\''] = CharacterEscapes.ESCAPE_CUSTOM;
    }

    @Override
    public int[] getEscapeCodesForAscii() {
        return asciiEscapes;
    }

    @Override
    public SerializableString getEscapeSequence(int ch) {
        return new SerializedString(translator.translate(Character.toString((char) ch)));
    }

    public String escape(String input) {
        return !Objects.isNull(input) ? translator.translate(input) : null;
    }

    public String escapeJson(String bodyString) {
        return !Objects.isNull(bodyString) ? bodyString.replaceAll("<", "&lt;")
                .replaceAll(">", "&gt;")
                .replaceAll("\\(", "&#40;")
                .replaceAll("\\)", "&#41;")
                .replaceAll("#", "&#35;")
                .replaceAll("'", "&#39;")
                : null;
    }
}
