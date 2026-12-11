package com.cosium.code.format;

import static java.util.Objects.requireNonNull;

import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import org.jspecify.annotations.NullMarked;

/**
 * A glob pattern matching files by their path relative to a base directory.
 *
 * @author Réda Housni Alaoui
 */
@NullMarked
final class FileGlobPattern {

  private final Path baseDir;
  private final String pattern;
  private final PathMatcher pathMatcher;

  FileGlobPattern(Path baseDir, String pattern) {
    this.baseDir = requireNonNull(baseDir);
    this.pattern = requireNonNull(pattern);
    this.pathMatcher = FileSystems.getDefault().getPathMatcher("glob:" + pattern);
  }

  boolean matches(Path file) {
    if (!file.startsWith(baseDir)) {
      return false;
    }
    return pathMatcher.matches(baseDir.relativize(file));
  }

  /**
   * For example, with the base directory {@code /project}:
   *
   * <ul>
   *   <li>{@code backend/src/main/{resources,assets}/i18n/fr-FR.json} gives {@code
   *       /project/backend/src/main}, as {@code {resources,assets}} is the first segment holding a
   *       glob special character
   *   <li>{@code backend/i18n/*.json} gives {@code /project/backend/i18n}, as only the file name
   *       holds one
   * </ul>
   *
   * @return The deepest directory holding every file this pattern can match: the base directory
   *     resolved with the leading directory segments of the pattern that hold no glob special
   *     character.
   */
  Path resolveSearchRoot() {
    String[] segments = pattern.split("/");
    Path searchRoot = baseDir;
    for (int index = 0; index < segments.length - 1; index++) {
      String segment = segments[index];
      if (segment.chars().anyMatch(character -> "*?[]{}\\".indexOf(character) >= 0)) {
        return searchRoot;
      }
      searchRoot = searchRoot.resolve(segment);
    }
    return searchRoot;
  }
}
