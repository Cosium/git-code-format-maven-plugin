package com.cosium.code.format;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Parameter;

/**
 * @author Réda Housni Alaoui
 */
public abstract class AbstractModuleMavenGitCodeFormatMojo extends AbstractMavenGitCodeFormatMojo {

  /** Skip execution of this goal */
  @Parameter(property = "gcf.skip", defaultValue = "false")
  private boolean skip;

  @Parameter(property = "gcf.includedModules")
  private List<String> includedModules;

  @Parameter(property = "gcf.excludedModules")
  private List<String> excludedModules;

  /**
   * Glob patterns of files to format in addition to the files of the compile and test source roots.
   * Each module resolves them against its own base directory: declared in the root pom, a pattern
   * relative to the project root, e.g. {@code backend/src/main/resources/i18n/*.json}, matches in
   * the root module, while in the other modules it usually names a directory that does not exist.
   */
  @Parameter(property = "gcf.additionallyFormattedFileGlobPatterns")
  private List<String> additionallyFormattedFileGlobPatterns;

  /**
   * @return True if the goal is enabled for the current module
   */
  private boolean isEnabled() {
    List<String> modulesToExclude =
        Optional.ofNullable(this.excludedModules).orElse(Collections.emptyList());
    if (modulesToExclude.contains(artifactId())) {
      getLog().info(artifactId() + " is part of the excluded modules. Goal disabled.");
      return false;
    }

    List<String> modulesToInclude =
        Optional.ofNullable(this.includedModules).orElse(Collections.emptyList());
    if (!modulesToInclude.isEmpty() && !modulesToInclude.contains(artifactId())) {
      getLog().info(artifactId() + " is not part of defined included modules. Goal disabled.");
      return false;
    }

    if ((!modulesToInclude.isEmpty() || !modulesToExclude.isEmpty()) && isExecutionRoot()) {
      getLog()
          .info(
              "Explicit included or excluded modules defined and the current module is the execution root. Goal disabled.");
      return false;
    }

    getLog().debug("Goal enabled");
    return true;
  }

  protected final FileGlobPatterns buildAdditionallyFormattedFileGlobPatterns() {
    if (additionallyFormattedFileGlobPatterns == null) {
      return new FileGlobPatterns(baseDir(), List.of());
    }
    return new FileGlobPatterns(baseDir(), additionallyFormattedFileGlobPatterns);
  }

  @Override
  public final void execute() throws MojoExecutionException, MojoFailureException {
    if (skip) {
      getLog().info("skipped");
      return;
    }
    if (!isEnabled()) {
      return;
    }
    doExecute();
  }

  protected abstract void doExecute() throws MojoExecutionException, MojoFailureException;
}
