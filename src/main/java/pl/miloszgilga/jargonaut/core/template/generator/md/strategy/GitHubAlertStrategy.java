package pl.miloszgilga.jargonaut.core.template.generator.md.strategy;

import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;

import pl.miloszgilga.jargonaut.core.template.generator.md.MarkdownConversionContext;

import java.util.List;
import java.util.Locale;

public class GitHubAlertStrategy implements HtmlNodeStrategy {
  @Override
  public boolean supports(Node node) {
    return node instanceof Element el && el.hasClass("markdown-alert");
  }

  @Override
  public void render(Node node, MarkdownConversionContext ctx) {
    final Element element = (Element) node;
    final String alertType = element.classNames().stream()
      .filter(cls -> cls.startsWith("markdown-alert--"))
      .map(cls -> cls.substring("markdown-alert--".length()).toUpperCase(Locale.ROOT))
      .findFirst()
      .orElse("NOTE");

    final List<Node> contentNodes = element.childNodes().stream()
      .filter(n -> !(n instanceof TextNode tn && tn.isBlank()))
      .filter(n -> !(n instanceof Element el && el.hasClass("markdown-alert__title")))
      .toList();

    ctx.blankLine();
    ctx.append("> [!").append(alertType).append("]").line();
    ctx.pushPrefix("> ");

    for (int i = 0; i < contentNodes.size(); i++) {
      final Node child = contentNodes.get(i);
      if (i == 0 && child instanceof Element firstP && "p".equals(firstP.normalName())) {
        ctx.renderChildren(firstP);
        if (contentNodes.size() > 1) {
          ctx.line();
        }
      } else {
        ctx.render(child);
      }
    }
    ctx.popPrefix(2);
    ctx.blankLine();
  }
}
