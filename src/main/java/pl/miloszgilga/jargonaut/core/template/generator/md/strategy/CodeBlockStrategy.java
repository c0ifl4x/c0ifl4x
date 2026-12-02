package pl.miloszgilga.jargonaut.core.template.generator.md.strategy;

import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;

import pl.miloszgilga.jargonaut.core.template.generator.md.MarkdownConversionContext;

public class CodeBlockStrategy implements HtmlNodeStrategy {
  @Override
  public boolean supports(Node node) {
    return node instanceof Element el && (el.hasClass("code-block") || "pre".equals(el.normalName()));
  }

  @Override
  public void render(Node node, MarkdownConversionContext ctx) {
    final Element element = (Element) node;
    final Element codeEl = "code".equals(element.normalName())
      ? element
      : element.selectFirst("pre > code, code");

    final String language = codeEl == null ? "" : codeEl.classNames().stream()
      .filter(cls -> cls.startsWith("language-"))
      .map(cls -> cls.substring("language-".length()))
      .findFirst()
      .orElse("");

    final String rawCode = (codeEl != null ? codeEl.wholeText() : element.wholeText()).stripTrailing();

    ctx.blankLine();
    ctx.append("```").append(language).line();
    ctx.append(rawCode).line();
    ctx.append("```");
    ctx.blankLine();
  }
}
