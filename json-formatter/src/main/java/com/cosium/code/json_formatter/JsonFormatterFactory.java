package com.cosium.code.json_formatter;

import com.cosium.code.format_spi.CodeFormatter;
import com.cosium.code.format_spi.CodeFormatterConfiguration;
import com.cosium.code.format_spi.CodeFormatterFactory;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * @author Réda Housni Alaoui
 */
@NullMarked
public class JsonFormatterFactory implements CodeFormatterFactory {
  @Override
  public String configurationId() {
    return "json";
  }

  @Override
  public CodeFormatter build(
      CodeFormatterConfiguration configuration, @Nullable String sourceEncoding) {

    return new JsonFormatter(new JsonFormatterOptions(configuration), sourceEncoding);
  }
}
