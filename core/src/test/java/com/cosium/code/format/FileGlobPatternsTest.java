package com.cosium.code.format;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.List;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * @author Réda Housni Alaoui
 */
@NullMarked
class FileGlobPatternsTest {

  @Test
  @DisplayName("Matches a file matched by any of the patterns")
  void test1() {
    FileGlobPatterns fileGlobPatterns =
        new FileGlobPatterns(
            Path.of("/project"), List.of("backend/i18n/*.json", "frontend/i18n/*.json"));

    assertThat(fileGlobPatterns.matches(Path.of("/project/frontend/i18n/fr-FR.json"))).isTrue();
  }

  @Test
  @DisplayName("Does not match a file matched by none of the patterns")
  void test2() {
    FileGlobPatterns fileGlobPatterns =
        new FileGlobPatterns(
            Path.of("/project"), List.of("backend/i18n/*.json", "frontend/i18n/*.json"));

    assertThat(fileGlobPatterns.matches(Path.of("/project/frontend/package.json"))).isFalse();
  }

  @Test
  @DisplayName("Searches each distinct directory once, leaving out those nested in another")
  void test3() {
    FileGlobPatterns fileGlobPatterns =
        new FileGlobPatterns(
            Path.of("/project"),
            List.of(
                "backend/i18n/*.json",
                "backend/i18n/*.properties",
                "backend/**/messages.json",
                "frontend/i18n/*.json"));

    assertThat(fileGlobPatterns.resolveSearchRoots())
        .containsExactly(Path.of("/project/backend"), Path.of("/project/frontend/i18n"));
  }
}
