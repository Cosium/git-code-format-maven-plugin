package com.cosium.code.json_formatter;

import static java.util.Objects.requireNonNull;

import com.cosium.code.format_spi.CodeFormatter;
import com.cosium.code.format_spi.FileExtension;
import com.cosium.code.format_spi.LineRanges;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import org.apache.commons.io.Charsets;
import org.apache.commons.io.IOUtils;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonParser;
import tools.jackson.core.ObjectReadContext;
import tools.jackson.core.ObjectWriteContext;
import tools.jackson.core.PrettyPrinter;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.core.json.JsonFactory;
import tools.jackson.core.util.DefaultIndenter;
import tools.jackson.core.util.DefaultPrettyPrinter;
import tools.jackson.core.util.Separators;

/**
 * Puts each object entry and array element on its own line, indented by {@link
 * JsonFormatterOptions#indentSize()} spaces per nesting level, with a single space after each name
 * separator, and ends the document with a line feed.
 *
 * <p>Everything else remains: entry order, duplicate names, number literals as written, and string
 * values, whose escapes are rewritten to the minimal JSON escaping.
 *
 * <p>The whole document is formatted whatever the line ranges, since reindenting a single line of a
 * JSON structure leaves the rest of it inconsistent.
 *
 * @author Réda Housni Alaoui
 */
@NullMarked
class JsonFormatter implements CodeFormatter {

  private final JsonFactory jsonFactory =
      JsonFactory.builder().enable(StreamReadFeature.INCLUDE_SOURCE_IN_LOCATION).build();
  private final JsonFormatterOptions options;
  private final Charset sourceCharset;

  /**
   * @param sourceEncoding The files encoding, the platform one when null
   */
  JsonFormatter(JsonFormatterOptions options, @Nullable String sourceEncoding) {
    this.options = requireNonNull(options);
    this.sourceCharset = Charsets.toCharset(sourceEncoding);
  }

  @Override
  public FileExtension fileExtension() {
    return FileExtension.of("json");
  }

  @Override
  public void format(InputStream content, LineRanges lineRanges, OutputStream formattedContent) {
    String formattedJson = formatJson(readContent(content));
    try {
      IOUtils.write(formattedJson, formattedContent, sourceCharset);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  @Override
  public boolean validate(InputStream content) {
    String unformattedJson = readContent(content);
    return unformattedJson.equals(formatJson(unformattedJson));
  }

  private String readContent(InputStream content) {
    try {
      return IOUtils.toString(content, sourceCharset);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private String formatJson(String unformattedJson) {
    if (unformattedJson.isBlank()) {
      return unformattedJson;
    }

    StringWriter formattedJson = new StringWriter();
    try (JsonParser parser = jsonFactory.createParser(ObjectReadContext.empty(), unformattedJson);
        JsonGenerator generator =
            jsonFactory.createGenerator(new PrettyPrintingWriteContext(), formattedJson)) {
      while (parser.nextToken() != null) {
        copyCurrentToken(parser, generator);
      }
    }
    return formattedJson.append('\n').toString();
  }

  private void copyCurrentToken(JsonParser parser, JsonGenerator generator) {
    switch (parser.currentToken()) {
      case VALUE_NUMBER_INT, VALUE_NUMBER_FLOAT -> generator.writeNumber(parser.getString());
      default -> generator.copyCurrentEvent(parser);
    }
  }

  private class PrettyPrintingWriteContext extends ObjectWriteContext.Base {

    @Override
    public PrettyPrinter getPrettyPrinter() {
      DefaultIndenter indenter = new DefaultIndenter(" ".repeat(options.indentSize()), "\n");
      Separators separators =
          Separators.createDefaultInstance()
              .withRootSeparator("\n")
              .withObjectNameValueSpacing(Separators.Spacing.AFTER)
              .withObjectEmptySeparator("")
              .withArrayEmptySeparator("");
      return new DefaultPrettyPrinter(separators)
          .withObjectIndenter(indenter)
          .withArrayIndenter(indenter);
    }
  }
}
