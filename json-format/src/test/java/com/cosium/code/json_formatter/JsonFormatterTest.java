package com.cosium.code.json_formatter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.cosium.code.format_spi.CodeFormatter;
import com.cosium.code.format_spi.CodeFormatterConfiguration;
import com.cosium.code.format_spi.LineRanges;
import com.google.common.collect.Range;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * @author Réda Housni Alaoui
 */
@NullMarked
class JsonFormatterTest {

  @Test
  @DisplayName("Formats objects and arrays with a 2 spaces indentation by default")
  void test1() {
    String formattedJson =
        formatJson(
            """
            {"name":"foo","tags":["a","b"],"nested":{"enabled":true,"value":null}}\
            """,
            Map.of());

    assertThat(formattedJson)
        .isEqualTo(
            """
            {
              "name": "foo",
              "tags": [
                "a",
                "b"
              ],
              "nested": {
                "enabled": true,
                "value": null
              }
            }
            """);
  }

  @Test
  @DisplayName("Uses the configured indent size")
  void test2() {
    String formattedJson = formatJson("{\"items\":[1]}", Map.of("indentSize", "4"));

    assertThat(formattedJson)
        .isEqualTo(
            """
            {
                "items": [
                    1
                ]
            }
            """);
  }

  @Test
  @DisplayName("Keeps entry order, duplicate names and number literals as written")
  void test3() {
    String formattedJson =
        formatJson(
            "{\"z\":-0,\"a\":1.50,\"z\":1E+2,\"big\":123456789012345678901234567890}", Map.of());

    assertThat(formattedJson)
        .isEqualTo(
            """
            {
              "z": -0,
              "a": 1.50,
              "z": 1E+2,
              "big": 123456789012345678901234567890
            }
            """);
  }

  @Test
  @DisplayName("Writes empty objects and arrays without inner whitespace")
  void test4() {
    String formattedJson = formatJson("{ \"object\" : { }, \"array\" : [ ] }", Map.of());

    assertThat(formattedJson)
        .isEqualTo(
            """
            {
              "object": {},
              "array": []
            }
            """);
  }

  @Test
  @DisplayName("Formats the whole document even when only some lines are requested")
  void test5() {
    CodeFormatter formatter = buildFormatter(Map.of());
    ByteArrayOutputStream formattedContent = new ByteArrayOutputStream();

    formatter.format(
        new ByteArrayInputStream("{\n\"a\":1,\n\"b\":2}".getBytes(StandardCharsets.UTF_8)),
        LineRanges.singleton(Range.closed(1, 1)),
        formattedContent);

    assertThat(formattedContent.toString(StandardCharsets.UTF_8))
        .isEqualTo(
            """
            {
              "a": 1,
              "b": 2
            }
            """);
  }

  @Test
  @DisplayName("Leaves a blank document untouched")
  void test6() {
    assertThat(formatJson(" \n", Map.of())).isEqualTo(" \n");
  }

  @Test
  @DisplayName("Validates a formatted document")
  void test7() {
    CodeFormatter formatter = buildFormatter(Map.of());

    boolean valid =
        formatter.validate(
            new ByteArrayInputStream(
                "{\n  \"a\": [\n    1\n  ]\n}\n".getBytes(StandardCharsets.UTF_8)));

    assertThat(valid).isTrue();
  }

  @Test
  @DisplayName("Invalidates a badly formatted document")
  void test8() {
    CodeFormatter formatter = buildFormatter(Map.of());

    boolean valid =
        formatter.validate(new ByteArrayInputStream("{\"a\":1}".getBytes(StandardCharsets.UTF_8)));

    assertThat(valid).isFalse();
  }

  @Test
  @DisplayName("Fails on a malformed document")
  void test9() {
    CodeFormatter formatter = buildFormatter(Map.of());
    ByteArrayInputStream content =
        new ByteArrayInputStream("{\"a\":}".getBytes(StandardCharsets.UTF_8));
    ByteArrayOutputStream formattedContent = new ByteArrayOutputStream();
    LineRanges lineRanges = LineRanges.all();

    assertThatThrownBy(() -> formatter.format(content, lineRanges, formattedContent))
        .extracting(Throwable::getMessage)
        .isEqualTo(
            """
            Unexpected character ('}' (code 125)): expected a value
             at [Source: (String)"{"a":}"; line: 1, column: 6]\
            """);
  }

  @Test
  @DisplayName("Refuses a negative indent size")
  void test10() {
    CodeFormatterConfiguration configuration = buildConfiguration(Map.of("indentSize", "-1"));
    JsonFormatterFactory factory = new JsonFormatterFactory();

    assertThatThrownBy(() -> factory.build(configuration, "UTF-8"))
        .extracting(Throwable::getMessage)
        .isEqualTo("<indentSize> must not be negative, was <-1>");
  }

  @Test
  @DisplayName("Refuses an indent size that is not an integer")
  void test13() {
    CodeFormatterConfiguration configuration = buildConfiguration(Map.of("indentSize", "two"));
    JsonFormatterFactory factory = new JsonFormatterFactory();

    assertThatThrownBy(() -> factory.build(configuration, "UTF-8"))
        .extracting(Throwable::getMessage)
        .isEqualTo("<indentSize> must be an integer, was <two>");
  }

  @Test
  @DisplayName("Rewrites string escapes to the minimal JSON escaping")
  void test11() {
    String formattedJson =
        formatJson(
            """
            ["\\u00e9\\/\\t"]\
            """,
            Map.of());

    assertThat(formattedJson)
        .isEqualTo(
            """
            [
              "é/\\t"
            ]
            """);
  }

  @Test
  @DisplayName("Reads and writes with the platform charset when no source encoding is set")
  void test12() {
    CodeFormatter formatter = new JsonFormatterFactory().build(buildConfiguration(Map.of()), null);
    ByteArrayOutputStream formattedContent = new ByteArrayOutputStream();

    formatter.format(
        new ByteArrayInputStream("[\"é\"]".getBytes(Charset.defaultCharset())),
        LineRanges.all(),
        formattedContent);

    assertThat(formattedContent.toString(Charset.defaultCharset()))
        .isEqualTo(
            """
            [
              "é"
            ]
            """);
  }

  private String formatJson(String json, Map<String, String> configurationValues) {
    ByteArrayOutputStream formattedContent = new ByteArrayOutputStream();
    buildFormatter(configurationValues)
        .format(
            new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)),
            LineRanges.all(),
            formattedContent);
    return formattedContent.toString(StandardCharsets.UTF_8);
  }

  private CodeFormatter buildFormatter(Map<String, String> configurationValues) {
    return new JsonFormatterFactory().build(buildConfiguration(configurationValues), "UTF-8");
  }

  private CodeFormatterConfiguration buildConfiguration(Map<String, String> configurationValues) {
    return key -> Optional.ofNullable(configurationValues.get(key));
  }
}
