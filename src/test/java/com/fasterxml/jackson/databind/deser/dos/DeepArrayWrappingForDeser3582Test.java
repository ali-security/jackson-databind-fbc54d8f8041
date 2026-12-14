package com.fasterxml.jackson.databind.deser.dos;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

public class DeepArrayWrappingForDeser3582Test extends BaseMapTest
{
    // Builder-based POJO: `BuilderBasedDeserializer` shares `deserializeFromArray()`
    // with `BeanDeserializer`, so must be bounded the same way
    @JsonDeserialize(builder=BuiltPointBuilder.class)
    static class BuiltPoint
    {
        final int x, y;

        protected BuiltPoint(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    static class BuiltPointBuilder
    {
        protected int x, y;

        public BuiltPointBuilder withX(int x0) {
            x = x0;
            return this;
        }

        public BuiltPointBuilder withY(int y0) {
            y = y0;
            return this;
        }

        public BuiltPoint build() {
            return new BuiltPoint(x, y);
        }
    }

    // 23-Aug-2022, tatu: Before fix, failed with 5000
    private final static int TOO_DEEP_NESTING = 9999;
    private final static int NOT_TOO_DEEP_NESTING = 9;

    private final ObjectMapper MAPPER = new ObjectMapper()
            .enable(DeserializationFeature.UNWRAP_SINGLE_VALUE_ARRAYS);

    public void testArrayWrapping() throws Exception
    {
        final String doc = _nestedDoc(TOO_DEEP_NESTING, "[ ", "] ", "{}");
        try {
            MAPPER.readValue(doc, Point.class);
            fail("Should not pass");
        } catch (JsonMappingException e) {
            verifyException(e, "Cannot deserialize");
            verifyException(e, "nested Array");
        }
    }

    public void testArrayWrappingPass() throws Exception
    {
        final String doc = _nestedDoc(NOT_TOO_DEEP_NESTING, "[ ", "] ", "{}");
        try {
            MAPPER.readValue(doc, Point.class);
        } catch (JsonMappingException e) {
            fail("Should not throw exception");
        }
    }

    public void testArrayWrappingForBuilder() throws Exception
    {
        final String doc = _nestedDoc(TOO_DEEP_NESTING, "[ ", "] ", "{\"x\":1,\"y\":2}");
        try {
            MAPPER.readValue(doc, BuiltPoint.class);
            fail("Should not pass");
        } catch (JsonMappingException e) {
            verifyException(e, "Cannot deserialize");
            verifyException(e, "nested Array");
        }
    }

    private String _nestedDoc(int nesting, String open, String close, String content) {
        StringBuilder sb = new StringBuilder(nesting * (open.length() + close.length()));
        for (int i = 0; i < nesting; ++i) {
            sb.append(open);
            if ((i & 31) == 0) {
                sb.append("\n");
            }
        }
        sb.append("\n").append(content).append("\n");
        for (int i = 0; i < nesting; ++i) {
            sb.append(close);
            if ((i & 31) == 0) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }

}
