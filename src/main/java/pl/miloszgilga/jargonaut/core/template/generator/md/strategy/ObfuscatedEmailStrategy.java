package pl.miloszgilga.jargonaut.core.template.generator.md.strategy;

import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;

import pl.miloszgilga.jargonaut.core.template.generator.md.MarkdownConversionContext;

public class ObfuscatedEmailStrategy implements HtmlNodeStrategy {
  @Override
  public boolean supports(Node node) {
    return node instanceof Element el
      && "a".equals(el.normalName())
      && (el.hasAttr("data-obfuscated-email") || el.attr("href").startsWith("mailto:"));
  }

  @Override
  public void render(Node node, MarkdownConversionContext ctx) {
    ctx.append("`[email protected]`");
  }
}
