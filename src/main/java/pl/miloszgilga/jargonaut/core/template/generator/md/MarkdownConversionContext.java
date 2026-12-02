package pl.miloszgilga.jargonaut.core.template.generator.md;

import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;

import pl.miloszgilga.jargonaut.core.template.generator.md.strategy.HtmlNodeStrategy;

import java.util.List;

public class MarkdownConversionContext {
  private final List<HtmlNodeStrategy> strategies;
  private final StringBuilder out = new StringBuilder();
  private String linePrefix = "";
  private boolean atLineStart = true;

  public MarkdownConversionContext(List<HtmlNodeStrategy> strategies) {
    this.strategies = strategies;
  }

  public void render(Node node) {
    for (final HtmlNodeStrategy strategy : strategies) {
      if (strategy.supports(node)) {
        strategy.render(node, this);
        return;
      }
    }
  }

  public void renderChildren(Element parent) {
    for (final Node child : parent.childNodes()) {
      render(child);
    }
  }

  public boolean hasCustomDescendant(Element parent, HtmlNodeStrategy fallbackStrategy) {
    return parent.getAllElements().stream()
      .skip(1)
      .anyMatch(descendant -> strategies.stream()
        .filter(s -> s != fallbackStrategy)
        .anyMatch(s -> s.supports(descendant)));
  }

  public MarkdownConversionContext append(String text) {
    if (text == null || text.isEmpty()) {
      return this;
    }
    final String[] lines = text.split("\n", -1);
    for (int i = 0; i < lines.length; i++) {
      if (i > 0) {
        out.append('\n');
        atLineStart = true;
      }
      if (!lines[i].isEmpty()) {
        if (atLineStart && !linePrefix.isEmpty()) {
          out.append(linePrefix);
        }
        out.append(lines[i]);
        atLineStart = false;
      }
    }
    return this;
  }

  public MarkdownConversionContext line() {
    out.append('\n');
    atLineStart = true;
    return this;
  }

  public MarkdownConversionContext blankLine() {
    ensureBlankLines(2);
    return this;
  }

  public void pushPrefix(String prefix) {
    linePrefix += prefix;
  }

  public void popPrefix(int length) {
    linePrefix = linePrefix.substring(0, Math.max(0, linePrefix.length() - length));
  }

  public String build() {
    return out.toString()
      .replaceAll("[ \\t]+\\n", "\n")
      .replaceAll("\\n{3,}", "\n\n")
      .trim() + "\n";
  }

  private void ensureBlankLines(int count) {
    if (out.isEmpty()) {
      return;
    }
    int trailingNewlines = 0;
    for (int i = out.length() - 1; i >= 0 && out.charAt(i) == '\n'; i--) {
      trailingNewlines++;
    }
    while (trailingNewlines < count) {
      out.append('\n');
      trailingNewlines++;
    }
    atLineStart = true;
  }
}
