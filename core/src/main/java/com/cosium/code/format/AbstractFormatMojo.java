package com.cosium.code.format;

import com.cosium.code.format.formatter.CodeFormatters;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Parameter;

/**
 * @author Réda Housni Alaoui
 */
public abstract class AbstractFormatMojo extends AbstractModuleMavenGitCodeFormatMojo {

  @Parameter(property = "gcf.globPattern", required = true, defaultValue = "**/*")
  private String globPattern;

  @Override
  protected final void doExecute() throws MojoExecutionException, MojoFailureException {
    String pattern = "glob:" + globPattern;
    getLog().debug("Using pattern '" + pattern + "'");
    PathMatcher pathMatcher = FileSystems.getDefault().getPathMatcher("glob:" + globPattern);

    Set<Path> files = new LinkedHashSet<>();
    for (Path sourceDir : sourceDirs()) {
      listFiles(sourceDir).stream().filter(pathMatcher::matches).forEach(files::add);
    }
    for (FileGlobPattern fileGlobPattern : buildAdditionallyFormattedFileGlobPatterns()) {
      listFiles(fileGlobPattern.resolveSearchRoot()).stream()
          .filter(fileGlobPattern::matches)
          .filter(pathMatcher::matches)
          .forEach(files::add);
    }

    CodeFormatters codeFormatters = collectCodeFormatters();
    for (Path file : files) {
      process(codeFormatters, file);
    }
  }

  /**
   * @return The files under the provided directory, except those of the build directory
   */
  private List<Path> listFiles(Path directory) throws MojoExecutionException {
    Path targetDir = targetDir();
    List<Path> files = new ArrayList<>();
    try {
      Files.walkFileTree(
          directory,
          new SimpleFileVisitor<Path>() {

            @Override
            public FileVisitResult preVisitDirectory(
                Path visitedDirectory, BasicFileAttributes attrs) {
              if (visitedDirectory.startsWith(targetDir)) {
                return FileVisitResult.SKIP_SUBTREE;
              }
              return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path path, BasicFileAttributes attrs) {
              files.add(path);
              return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) {
              return FileVisitResult.CONTINUE;
            }
          });
    } catch (IOException e) {
      throw new MojoExecutionException(e.getMessage(), e);
    }
    return files;
  }

  protected abstract void process(CodeFormatters codeFormatters, Path path) throws MojoExecutionException, MojoFailureException;
}
