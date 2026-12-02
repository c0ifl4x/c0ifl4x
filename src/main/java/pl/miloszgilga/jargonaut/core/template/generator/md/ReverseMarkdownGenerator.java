package pl.miloszgilga.jargonaut.core.template.generator.md;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import pl.miloszgilga.jargonaut.core.template.generator.RenderedTextContent;
import pl.miloszgilga.jargonaut.core.template.generator.md.strategy.CodeBlockStrategy;
import pl.miloszgilga.jargonaut.core.template.generator.md.strategy.GitHubAlertStrategy;
import pl.miloszgilga.jargonaut.core.template.generator.md.strategy.HtmlNodeStrategy;
import pl.miloszgilga.jargonaut.core.template.generator.md.strategy.IgnoreNodeStrategy;
import pl.miloszgilga.jargonaut.core.template.generator.md.strategy.MathStrategy;
import pl.miloszgilga.jargonaut.core.template.generator.md.strategy.ObfuscatedEmailStrategy;
import pl.miloszgilga.jargonaut.core.template.generator.md.strategy.StandardElementStrategy;

import java.nio.file.Path;
import java.util.List;

public class ReverseMarkdownGenerator implements MachineMarkdownGenerator {
  private final List<HtmlNodeStrategy> strategies;
  private final String siteBaseUrl;

  public ReverseMarkdownGenerator(String siteBaseUrl) {
    this.siteBaseUrl = siteBaseUrl;
    strategies = List.of(
      new IgnoreNodeStrategy(),
      new GitHubAlertStrategy(),
      new CodeBlockStrategy(),
      new MathStrategy(),
      new ObfuscatedEmailStrategy(),
      new StandardElementStrategy()
    );
  }

  @Override
  public RenderedTextContent generate(String htmlContent, Path baseOutputPath, boolean includeHeader) {
    if (htmlContent == null || htmlContent.isBlank() || baseOutputPath == null) {
      return null;
    }
    final Document doc = Jsoup.parse(htmlContent, siteBaseUrl);
    resolveRelativeUrls(doc);

    final Element headerElement = includeHeader ? doc.selectFirst("header") : null;
    final Element mainElement = doc.selectFirst("main");

    if (headerElement == null && mainElement == null) {
      return null;
    }
    final MarkdownConversionContext ctx = new MarkdownConversionContext(strategies);
    if (headerElement != null && (mainElement == null || !mainElement.getAllElements().contains(headerElement))) {
      ctx.renderChildren(headerElement);
      ctx.blankLine();
    }
    if (mainElement != null) {
      ctx.renderChildren(mainElement);
    }
    return new RenderedTextContent(baseOutputPath, "md", ctx.build());
  }

  private void resolveRelativeUrls(Document doc) {
    for (final Element link : doc.select("a[href]")) {
      final String rawHref = link.attr("href").trim();
      if (rawHref.isEmpty() || rawHref.startsWith("#") || rawHref.startsWith("mailto:")) {
        continue;
      }
      final String absUrl = link.absUrl("href");
      if (!absUrl.isEmpty()) {
        link.attr("href", absUrl);
      }
    }
    for (final Element img : doc.select("img[src]")) {
      final String absSrc = img.absUrl("src");
      if (!absSrc.isEmpty()) {
        img.attr("src", absSrc);
      }
    }
  }
}
