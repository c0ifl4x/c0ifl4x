package pl.miloszgilga.jargonaut.core.template.generator.md.strategy;

import org.jsoup.nodes.Node;

import pl.miloszgilga.jargonaut.core.template.generator.md.MarkdownConversionContext;

public interface HtmlNodeStrategy {
  boolean supports(Node node);

  void render(Node node, MarkdownConversionContext ctx);
}
