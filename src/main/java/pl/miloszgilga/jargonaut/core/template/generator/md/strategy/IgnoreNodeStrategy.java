package pl.miloszgilga.jargonaut.core.template.generator.md.strategy;

import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;

import pl.miloszgilga.jargonaut.core.template.generator.md.MarkdownConversionContext;

import java.util.Set;

public class IgnoreNodeStrategy implements HtmlNodeStrategy {
  private static final Set<String> IGNORED_TAGS = Set.of("script", "style", "noscript");

  @Override
  public boolean supports(Node node) {
    return node instanceof Element el && (el.hasClass("md-ignore") || IGNORED_TAGS.contains(el.normalName()));
  }

  @Override
  public void render(Node node, MarkdownConversionContext ctx) {
  }
}
