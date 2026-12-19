package pl.miloszgilga.jargonaut.core;

import pl.miloszgilga.jargonaut.core.comment.HeaderCommentTransformer;
import pl.miloszgilga.jargonaut.core.comment.XmlHeaderCommentTransformer;

public enum TextContentType {
  HTML("<!-- %s -->\n"),
  CSS("/* %s */\n"),
  JS("/* %s */\n"),
  XML("<!-- %s -->\n", new XmlHeaderCommentTransformer()),
  MD("[//]: # (%s)\n\n"),
  TEXT("# %s\n"),
  ;

  private final String commentTemplate;
  private final HeaderCommentTransformer transformer;

  TextContentType(String commentTemplate) {
    this(commentTemplate, HeaderCommentTransformer.DEFAULT);
  }

  TextContentType(String commentTemplate, HeaderCommentTransformer transformer) {
    this.commentTemplate = commentTemplate;
    this.transformer = transformer;
  }

  public String getCommentTemplate() {
    return commentTemplate;
  }

  public String applyHeaderComment(String comment, String rawContent) {
    return transformer.applyHeaderComment(comment, rawContent);
  }
}
