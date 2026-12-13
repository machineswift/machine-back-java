package com.machine.starter.search.query;

import co.elastic.clients.elasticsearch._types.FieldValue;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.machine.starter.search.exception.SearchErrorCode;
import com.machine.starter.search.exception.SearchException;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * 深分页游标编解码：PIT（可选） + 上一页最后一条的排序值。
 */
public class SearchAfterCodec {

    private final ObjectMapper objectMapper;

    public SearchAfterCodec(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String encode(String pitId,
                         List<FieldValue> sortValues) {
        if (sortValues == null || sortValues.isEmpty()) {
            return null;
        }
        Token token = new Token();
        token.setPit(pitId);
        List<Object> after = new ArrayList<>(sortValues.size());
        for (FieldValue value : sortValues) {
            after.add(value._get());
        }
        token.setAfter(after);
        try {
            String json = objectMapper.writeValueAsString(token);
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(json.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new SearchException(SearchErrorCode.QUERY_FAILED, "生成深分页游标失败", e);
        }
    }

    public Token decode(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        try {
            String json = new String(Base64.getUrlDecoder().decode(token), StandardCharsets.UTF_8);
            return objectMapper.readValue(json, Token.class);
        } catch (Exception e) {
            return null;
        }
    }

    @Data
    @NoArgsConstructor
    public static class Token {

        /**
         * PIT ID，深分页时用于固定快照
         */
        private String pit;

        /**
         * 上一页最后一条的排序值
         */
        private List<Object> after;

        public boolean hasAfter() {
            return after != null && !after.isEmpty();
        }

    }

}
