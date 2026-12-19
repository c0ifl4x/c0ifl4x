package pl.miloszgilga.jargonaut.core.comment;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class XmlHeaderCommentTransformer extends HeaderCommentTransformer {
  private static final Pattern XML_PROLOG_PATTERN = Pattern.compile(
    "^\\uFEFF?\\s*(<\\?xml\\b[^>]*\\?>\\s*)",
    Pattern.DOTALL
  );

  @Override
  protected String transform(String comment, String content) {
    final Matcher matcher = XML_PROLOG_PATTERN.matcher(content);
    if (!matcher.find()) {
      return content;
    }
    final String prolog = matcher.group(1);
    final String rest = content.substring(matcher.end());
    final String normalizedProlog = prolog.endsWith("\n") ? prolog : prolog + "\n";
    return normalizedProlog + comment + rest;
  }
}
