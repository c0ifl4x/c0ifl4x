package pl.miloszgilga.jargonaut.core.comment;

public class HeaderCommentTransformer {
  public static final HeaderCommentTransformer DEFAULT = new HeaderCommentTransformer();

  public final String applyHeaderComment(String comment, String rawContent) {
    final String safeContent = rawContent != null ? rawContent : "";
    if (comment == null || comment.isEmpty() || safeContent.isBlank()) {
      return safeContent;
    }
    return transform(comment, safeContent);
  }

  protected String transform(String comment, String content) {
    return comment + content;
  }
}
