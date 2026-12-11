package com.cosium.code.format;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * @author Réda Housni Alaoui
 */
@NullMarked
class FileGlobPatternTest {

  @Test
  @DisplayName("Matches a file of the base directory by its relative path")
  void test1() {
    FileGlobPattern fileGlobPattern =
        new FileGlobPattern(Path.of("/project/module"), "src/main/resources/i18n/*.json");

    assertThat(
            fileGlobPattern.matches(Path.of("/project/module/src/main/resources/i18n/fr-FR.json")))
        .isTrue();
  }

  @Test
  @DisplayName("Does not match a file outside the base directory")
  void test2() {
    FileGlobPattern fileGlobPattern = new FileGlobPattern(Path.of("/project/module"), "**.json");

    assertThat(fileGlobPattern.matches(Path.of("/project/other-module/fr-FR.json"))).isFalse();
  }

  @Test
  @DisplayName("Searches from the deepest directory named by the pattern")
  void test3() {
    FileGlobPattern fileGlobPattern =
        new FileGlobPattern(Path.of("/project/module"), "src/main/resources/i18n/*.json");

    assertThat(fileGlobPattern.resolveSearchRoot())
        .isEqualTo(Path.of("/project/module/src/main/resources/i18n"));
  }

  @Test
  @DisplayName("Searches from the directory preceding the first glob segment")
  void test4() {
    FileGlobPattern fileGlobPattern =
        new FileGlobPattern(Path.of("/project/module"), "src/main/**/i18n/fr-FR.json");

    assertThat(fileGlobPattern.resolveSearchRoot()).isEqualTo(Path.of("/project/module/src/main"));
  }
}
