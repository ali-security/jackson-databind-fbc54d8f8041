package com.fasterxml.jackson.databind.deser.dos;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.*;

/**
 * Additional tests for [databind#3590]: deep nesting of single-element wrapper
 * Arrays with {@link DeserializationFeature#UNWRAP_SINGLE_VALUE_ARRAYS} must be
 * bounded for all scalar deserializers, including elements of primitive arrays
 * and other scalar types unwrapped via {@code StdScalarDeserializer._deserializeFromArray}.
 */
public class DeepArrayWrappingForDeser3590ScalarsTest extends BaseMapTest
{
    enum ABC { A, B, C; }

    // Max allowed nesting with default limit
    private final static int MAX_OK_NESTING = 11;

    private final static int TOO_DEEP_NESTING = 12;

    // Way beyond what would fit in the stack without the limit
    private final static int WAY_TOO_DEEP_NESTING = 50000;

    private final ObjectMapper MAPPER = new ObjectMapper()
            .enable(DeserializationFeature.UNWRAP_SINGLE_VALUE_ARRAYS);

    /*
    /**********************************************************
    /* Elements of primitive arrays (`_parseXxxPrimitive()`)
    /**********************************************************
     */

    public void testPrimitiveArrayElementWrapping() throws Exception
    {
        _testTooDeep(_inArray(_nestedDoc(TOO_DEEP_NESTING, "true")), boolean[].class);
        _testTooDeep(_inArray(_nestedDoc(TOO_DEEP_NESTING, "12")), byte[].class);
        _testTooDeep(_inArray(_nestedDoc(TOO_DEEP_NESTING, "12")), short[].class);
        _testTooDeep(_inArray(_nestedDoc(TOO_DEEP_NESTING, "12")), int[].class);
        _testTooDeep(_inArray(_nestedDoc(TOO_DEEP_NESTING, "12")), long[].class);
        _testTooDeep(_inArray(_nestedDoc(TOO_DEEP_NESTING, "1.25")), float[].class);
        _testTooDeep(_inArray(_nestedDoc(TOO_DEEP_NESTING, "1.25")), double[].class);
    }

    public void testPrimitiveArrayElementWrappingVeryDeep() throws Exception
    {
        _testTooDeep(_inArray(_nestedDoc(WAY_TOO_DEEP_NESTING, "true")), boolean[].class);
        _testTooDeep(_inArray(_nestedDoc(WAY_TOO_DEEP_NESTING, "12")), int[].class);
        _testTooDeep(_inArray(_nestedDoc(WAY_TOO_DEEP_NESTING, "12")), long[].class);
        _testTooDeep(_inArray(_nestedDoc(WAY_TOO_DEEP_NESTING, "1.25")), float[].class);
        _testTooDeep(_inArray(_nestedDoc(WAY_TOO_DEEP_NESTING, "1.25")), double[].class);
    }

    public void testPrimitiveArrayElementWrappingPass() throws Exception
    {
        boolean[] b = MAPPER.readValue(_inArray(_nestedDoc(MAX_OK_NESTING, "true")), boolean[].class);
        assertEquals(1, b.length);
        assertTrue(b[0]);
        int[] i = MAPPER.readValue(_inArray(_nestedDoc(MAX_OK_NESTING, "12")), int[].class);
        assertEquals(1, i.length);
        assertEquals(12, i[0]);
        long[] l = MAPPER.readValue(_inArray(_nestedDoc(MAX_OK_NESTING, "12")), long[].class);
        assertEquals(1, l.length);
        assertEquals(12L, l[0]);
        double[] d = MAPPER.readValue(_inArray(_nestedDoc(MAX_OK_NESTING, "1.25")), double[].class);
        assertEquals(1, d.length);
        assertEquals(1.25, d[0], 0.0);
    }

    /*
    /**********************************************************
    /* Other scalars (`_deserializeFromArray()`)
    /**********************************************************
     */

    public void testOtherScalarWrapping() throws Exception
    {
        _testTooDeep(_nestedDoc(TOO_DEEP_NESTING, quote("abc")), String.class);
        _testTooDeep(_nestedDoc(TOO_DEEP_NESTING, quote("B")), ABC.class);
        _testTooDeep(_nestedDoc(TOO_DEEP_NESTING, quote("x")), Character.class);
        _testTooDeep(_nestedDoc(TOO_DEEP_NESTING, quote("x")), Character.TYPE);
        _testTooDeep(_nestedDoc(TOO_DEEP_NESTING, "123"), Number.class);
        _testTooDeep(_nestedDoc(TOO_DEEP_NESTING, "123"), BigInteger.class);
        _testTooDeep(_nestedDoc(TOO_DEEP_NESTING, "1.25"), BigDecimal.class);
        _testTooDeep(_nestedDoc(TOO_DEEP_NESTING,
                quote("8a2f9b2c-1f43-4ab6-9a3a-5e0f1d1f2c3b")), UUID.class);
    }

    public void testScalarWrappingVeryDeep() throws Exception
    {
        _testTooDeep(_nestedDoc(WAY_TOO_DEEP_NESTING, "123"), Integer.class);
        _testTooDeep(_nestedDoc(WAY_TOO_DEEP_NESTING, "123"), Integer.TYPE);
        _testTooDeep(_nestedDoc(WAY_TOO_DEEP_NESTING, "true"), Boolean.class);
        _testTooDeep(_nestedDoc(WAY_TOO_DEEP_NESTING, "123"), Long.class);
        _testTooDeep(_nestedDoc(WAY_TOO_DEEP_NESTING, "1.25"), Double.class);
        _testTooDeep(_nestedDoc(WAY_TOO_DEEP_NESTING, "123"), java.util.Date.class);
        _testTooDeep(_nestedDoc(WAY_TOO_DEEP_NESTING, quote("abc")), String.class);
    }

    static class FormattedDates {
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd", timezone = "UTC")
        public java.util.Date date;

        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd", timezone = "UTC")
        public java.util.Calendar calendar;
    }

    // 2.8 only: custom-format Date/Calendar unwrap arrays in DateBasedDeserializer._parseDate
    public void testCustomFormatDateWrapping() throws Exception
    {
        _testTooDeep("{\"date\":" + _nestedDoc(TOO_DEEP_NESTING, quote("2020-01-02")) + "}",
                FormattedDates.class);
        _testTooDeep("{\"calendar\":" + _nestedDoc(TOO_DEEP_NESTING, quote("2020-01-02")) + "}",
                FormattedDates.class);
        _testTooDeep("{\"date\":" + _nestedDoc(WAY_TOO_DEEP_NESTING, quote("2020-01-02")) + "}",
                FormattedDates.class);
        _testTooDeep("{\"calendar\":" + _nestedDoc(WAY_TOO_DEEP_NESTING, quote("2020-01-02")) + "}",
                FormattedDates.class);

        FormattedDates ok = MAPPER.readValue("{\"date\":" + _nestedDoc(MAX_OK_NESTING, quote("2020-01-02"))
                + ",\"calendar\":" + _nestedDoc(MAX_OK_NESTING, quote("2020-01-02")) + "}",
                FormattedDates.class);
        assertEquals(1577923200000L, ok.date.getTime());
        assertEquals(1577923200000L, ok.calendar.getTimeInMillis());
    }

    public void testScalarWrappingPass() throws Exception
    {
        assertEquals(Integer.valueOf(123),
                MAPPER.readValue(_nestedDoc(MAX_OK_NESTING, "123"), Integer.class));
        assertEquals(Boolean.TRUE,
                MAPPER.readValue(_nestedDoc(MAX_OK_NESTING, "true"), Boolean.class));
        assertEquals("abc",
                MAPPER.readValue(_nestedDoc(MAX_OK_NESTING, quote("abc")), String.class));
        assertEquals(ABC.B,
                MAPPER.readValue(_nestedDoc(MAX_OK_NESTING, quote("B")), ABC.class));
        assertEquals(new java.util.Date(123L),
                MAPPER.readValue(_nestedDoc(MAX_OK_NESTING, "123"), java.util.Date.class));
    }

    // Nesting limit must not leak between sibling values
    public void testSiblingValuesPass() throws Exception
    {
        final String nested = _nestedDoc(MAX_OK_NESTING, "7");
        int[] result = MAPPER.readValue("[" + nested + "," + nested + "," + nested + "]", int[].class);
        assertEquals(3, result.length);
        assertEquals(7, result[0]);
        assertEquals(7, result[1]);
        assertEquals(7, result[2]);

        Point p = MAPPER.readValue("{\"x\":" + nested + ",\"y\":" + nested + "}", Point.class);
        assertEquals(7, p.x);
        assertEquals(7, p.y);
    }

    /*
    /**********************************************************
    /* Helper methods
    /**********************************************************
     */

    private void _testTooDeep(String doc, Class<?> cls) throws Exception
    {
        try {
            MAPPER.readValue(doc, cls);
            fail("Should not pass for "+cls.getName());
        } catch (JsonMappingException e) {
            // 2.8 deserializers that never unwrap (some primitive array elements)
            // reject the wrapper Array outright, which is just as safe
            verifyException(e, "nested Arrays not allowed", "out of START_ARRAY token");
        }
    }

    private static String _inArray(String content) {
        return "[" + content + "]";
    }

    private static String _nestedDoc(int nesting, String content) {
        StringBuilder sb = new StringBuilder(nesting * 2 + content.length());
        for (int i = 0; i < nesting; ++i) {
            sb.append('[');
        }
        sb.append(content);
        for (int i = 0; i < nesting; ++i) {
            sb.append(']');
        }
        return sb.toString();
    }
}
