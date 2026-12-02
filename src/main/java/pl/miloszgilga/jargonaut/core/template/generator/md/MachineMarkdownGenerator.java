package pl.miloszgilga.jargonaut.core.template.generator.md;

import pl.miloszgilga.jargonaut.core.template.generator.RenderedTextContent;

import java.nio.file.Path;

public interface MachineMarkdownGenerator {
  RenderedTextContent generate(String htmlContent, Path baseOutputPath, boolean includeHeader);
}
