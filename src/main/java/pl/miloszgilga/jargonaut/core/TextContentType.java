package pl.miloszgilga.jargonaut.core;

public enum TextContentType {
  HTML("<!-- %s -->\n"),
  CSS("/* %s */\n"),
  JS("/* %s */\n"),
  XML("<!-- %s -->\n"),
  MD("[//]: # (%s)\n\n"),
  TEXT("# %s\n"),
  ;

  private final String commentTemplate;

  TextContentType(String commentTemplate) {
    this.commentTemplate = commentTemplate;
  }

  public String getCommentTemplate() {
    return commentTemplate;
  }
}
