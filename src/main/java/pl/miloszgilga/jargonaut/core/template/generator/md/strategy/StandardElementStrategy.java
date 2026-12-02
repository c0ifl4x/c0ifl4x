package pl.miloszgilga.jargonaut.core.template.generator.md.strategy;

import com.vladsch.flexmark.html2md.converter.FlexmarkHtmlConverter;
import com.vladsch.flexmark.html2md.converter.HtmlNodeRendererHandler;
import com.vladsch.flexmark.util.data.MutableDataSet;

import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;

import pl.miloszgilga.jargonaut.core.template.generator.md.MarkdownConversionContext;

import java.util.Set;

public class StandardElementStrategy implements HtmlNodeStrategy {
  private static final Set<String> INLINE_TAGS = Set.of(
    "strong", "b", "em", "i", "del", "s", "code", "a", "img", "span", "small", "sub", "sup", "mark", "abbr"
  );

  private final ThreadLocal<FlexmarkHtmlConverter> converter = ThreadLocal.withInitial(() -> {
    final MutableDataSet options = new MutableDataSet();
    options.set(FlexmarkHtmlConverter.SETEXT_HEADINGS, false);
    options.set(FlexmarkHtmlConverter.OUTPUT_ATTRIBUTES_ID, false);
    options.set(FlexmarkHtmlConverter.LISTS_END_ON_DOUBLE_BLANK, true);
    options.set(FlexmarkHtmlConverter.UNORDERED_LIST_DELIMITER, '-');
    return FlexmarkHtmlConverter.builder(options)
      .htmlNodeRendererFactory(opts -> () -> Set.of(
        new HtmlNodeRendererHandler<>("abbr", Element.class, (el, context, out) -> out.append(el.text()))
      ))
      .build();
  });

  @Override
  public boolean supports(Node node) {
    return node instanceof Element || node instanceof TextNode;
  }

  @Override
  public void render(Node node, MarkdownConversionContext ctx) {
    if (node instanceof TextNode textNode) {
      final String text = textNode.text();
      if (!text.isBlank()) {
        ctx.append(text);
      } else if (text.contains(" ")) {
        ctx.append(" ");
      }
      return;
    }
    final Element el = (Element) node;
    if (ctx.hasCustomDescendant(el, this)) {
      if (isBlockElement(el)) {
        ctx.blankLine();
        ctx.renderChildren(el);
        ctx.blankLine();
      } else {
        ctx.renderChildren(el);
      }
      return;
    }
    final String converted = converter.get()
      .convert(el.outerHtml())
      .replaceAll("(\\n- .*|\\n\\d+\\. .*)\\n(?![-\\d\\s\\n])", "$1\n\n");
    if (isBlockElement(el)) {
      ctx.blankLine();
      ctx.append(converted.trim());
      ctx.blankLine();
    } else {
      ctx.append(converted.replaceAll("\\n+$", ""));
    }
  }

  private boolean isBlockElement(Element el) {
    return !INLINE_TAGS.contains(el.normalName());
  }
}
