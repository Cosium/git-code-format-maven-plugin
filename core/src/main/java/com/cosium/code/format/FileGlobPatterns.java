package com.cosium.code.format;

import static java.util.function.Predicate.not;

import java.nio.file.Path;
import java.util.List;
import org.jspecify.annotations.NullMarked;

/**
 * Glob patterns matching files by their path relative to a base directory.
 *
 * @author Réda Housni Alaoui
 */
@NullMarked
final class FileGlobPatterns {

  private final List<FileGlobPattern> patterns;

  FileGlobPatterns(Path baseDir, List<String> patterns) {
    this.patterns =
        patterns.stream().map(pattern -> new FileGlobPattern(baseDir, pattern)).toList();
  }

  /**
   * @return True if any of the patterns matches the file
   */
  boolean matches(Path file) {
    return patterns.stream().anyMatch(pattern -> pattern.matches(file));
  }

  /**
   * @return The directories holding every file the patterns can match, none of them nested in
   *     another, so that walking each of them reaches every such file once
   */
  List<Path> resolveSearchRoots() {
    List<Path> searchRoots =
        patterns.stream().map(FileGlobPattern::resolveSearchRoot).distinct().toList();
    return searchRoots.stream()
        .filter(searchRoot ->
            searchRoots.stream().filter(not(searchRoot::equals)).noneMatch(searchRoot::startsWith))
        .toList();
  }
}
