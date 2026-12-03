package pl.miloszgilga.jargonaut;

import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;

public class TestServer {
  public static void main(String[] args) {
    final int port = Integer.parseInt(System.getProperty("server.port", "8081"));
    Javalin
      .create(config -> {
        config.staticFiles.add(staticFiles -> {
          staticFiles.directory = "output";
          staticFiles.location = Location.EXTERNAL;
          staticFiles.mimeTypes.add("text/markdown; charset=UTF-8", "md");
        });
        config.routes.after(ctx -> {
          final String contentType = ctx.contentType();
          if (contentType != null && !contentType.toLowerCase().contains("charset=")) {
            if (contentType.startsWith("text/") || contentType.equals("application/javascript")) {
              ctx.contentType(contentType + "; charset=UTF-8");
            }
          }
        });
      })
      .start(port);
  }
}
