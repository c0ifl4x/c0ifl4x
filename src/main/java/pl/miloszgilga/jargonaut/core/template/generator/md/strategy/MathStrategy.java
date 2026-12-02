package pl.miloszgilga.jargonaut.core.template.generator.md.strategy;

import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;

import pl.miloszgilga.jargonaut.core.template.generator.md.MarkdownConversionContext;

public class MathStrategy implements HtmlNodeStrategy {
  @Override
  public boolean supports(Node node) {
    return node instanceof Element el && (el.hasClass("katex-display") || el.hasClass("katex"));
  }

  @Override
  public void render(Node node, MarkdownConversionContext ctx) {
    final Element element = (Element) node;
    final boolean isBlock = element.hasClass("katex-display");
    final Element annotation = element.selectFirst("annotation[encoding=application/x-tex]");
    if (annotation == null) {
      ctx.renderChildren(element);
      return;
    }
    final String tex = annotation.wholeText().trim();
    if (isBlock) {
      ctx.blankLine();
      ctx.append("$$").line();
      ctx.append(tex).line();
      ctx.append("$$");
      ctx.blankLine();
    } else {
      ctx.append("$").append(tex).append("$");
    }
  }
}
