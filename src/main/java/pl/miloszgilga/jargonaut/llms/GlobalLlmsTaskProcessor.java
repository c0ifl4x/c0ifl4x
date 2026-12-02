package pl.miloszgilga.jargonaut.llms;

import pl.miloszgilga.jargonaut.core.llms.LlmsHeader;
import pl.miloszgilga.jargonaut.core.llms.LlmsTaskProcessor;
import pl.miloszgilga.jargonaut.core.parser.GenericPage;
import pl.miloszgilga.jargonaut.core.parser.PageRepresentation;
import pl.miloszgilga.jargonaut.core.parser.ParsedDocument;
import pl.miloszgilga.jargonaut.core.processor.SiteBuildContext;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class GlobalLlmsTaskProcessor extends LlmsTaskProcessor {
  private final Class<? extends GenericPage> homeMetadataClass;

  public GlobalLlmsTaskProcessor(Class<? extends GenericPage> homeMetadataClass) {
    this.homeMetadataClass = homeMetadataClass;
  }

  @Override
  protected Optional<LlmsHeader> resolveHeader(Locale locale,
                                               List<PageRepresentation<? extends GenericPage>> allRepresentations,
                                               SiteBuildContext context) {
    final PageRepresentation<? extends GenericPage> homeRepresentation = context.getAllSinglePages()
      .get(homeMetadataClass);
    ParsedDocument<? extends GenericPage> homeDoc = null;
    if (homeRepresentation != null) {
      homeDoc = homeRepresentation.translations().get(locale);
    }
    final GenericPage homeMeta = homeDoc != null ? homeDoc.metadata() : null;
    if (homeMeta == null || !hasText(homeMeta.getPageTitle()) || !hasText(homeMeta.getPageDescription())) {
      return Optional.empty();
    }
    return Optional.of(new LlmsHeader(
      homeMeta.getPageTitle().trim(),
      homeMeta.getPageDescription().trim()
    ));
  }

  @Override
  protected String outputFileName() {
    return "llms";
  }

  @Override
  protected String outputFileExt() {
    return "txt";
  }
}
