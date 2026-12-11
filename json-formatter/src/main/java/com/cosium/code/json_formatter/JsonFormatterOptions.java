package com.cosium.code.json_formatter;

import com.cosium.code.format_spi.CodeFormatterConfiguration;
import org.jspecify.annotations.NullMarked;

/**
 * @author Réda Housni Alaoui
 */
@NullMarked
record JsonFormatterOptions(int indentSize) {

  JsonFormatterOptions {
    if (indentSize < 0) {
      throw new IllegalArgumentException(
          "<indentSize> must not be negative, was <%s>".formatted(indentSize));
    }
  }

  JsonFormatterOptions(CodeFormatterConfiguration configuration) {
    this(parseIndentSize(configuration.getValue("indentSize").orElse("2")));
  }

  private static int parseIndentSize(String indentSize) {
    try {
      return Integer.parseInt(indentSize);
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException(
          "<indentSize> must be an integer, was <%s>".formatted(indentSize), e);
    }
  }
}
