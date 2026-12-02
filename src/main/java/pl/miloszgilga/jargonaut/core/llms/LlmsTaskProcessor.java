package pl.miloszgilga.jargonaut.core.llms;

import pl.miloszgilga.jargonaut.config.model.Config;
import pl.miloszgilga.jargonaut.core.TextContentType;
import pl.miloszgilga.jargonaut.core.parser.GenericPage;
import pl.miloszgilga.jargonaut.core.parser.PageRepresentation;
import pl.miloszgilga.jargonaut.core.parser.ParsedDocument;
import pl.miloszgilga.jargonaut.core.processor.SiteBuildContext;
import pl.miloszgilga.jargonaut.core.processor.TaskProcessor;
import pl.miloszgilga.jargonaut.core.template.generator.RenderedTextContent;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public abstract class LlmsTaskProcessor implements TaskProcessor {
  private final Set<Locale> generatedLocales = new HashSet<>();

  @Override
  public final void process(SiteBuildContext context) {
    final Config config = context.getConfig();
    final Locale defaultLocale = config.getDefaultLocale();
    final String baseUrl = config.getSeo().getDomain();

    final List<PageRepresentation<? extends GenericPage>> allRepresentations = Stream.concat(
      context.getAllSinglePages().values().stream(),
      context.getAllCollectionPages().values().stream().flatMap(List::stream)
    ).toList();

    for (final Locale locale : context.getActiveLocales()) {
      generateForLocale(locale, defaultLocale, baseUrl, allRepresentations, context);
    }
  }

  public String resolveLlmsUrl(Locale locale) {
    return generatedLocales.contains(locale) ? outputFileName() + "." + outputFileExt() : null;
  }

  protected abstract Optional<LlmsHeader> resolveHeader(
    Locale locale,
    List<PageRepresentation<? extends GenericPage>> allRepresentations,
    SiteBuildContext context);

  protected abstract String outputFileName();

  protected abstract String outputFileExt();

  private void generateForLocale(Locale locale,
                                 Locale defaultLocale,
                                 String baseUrl,
                                 List<PageRepresentation<? extends GenericPage>> allRepresentations,
                                 SiteBuildContext context) {
    final Optional<LlmsHeader> headerOpt = resolveHeader(locale, allRepresentations, context);
    if (headerOpt.isEmpty()) {
      return;
    }
    final Map<String, List<LlmsEntry>> groupedEntries = allRepresentations.stream()
      .map(representation -> resolveEntryForLocale(representation, locale, defaultLocale, baseUrl))
      .filter(Objects::nonNull)
      .sorted(Comparator.comparing(LlmsEntry::title, String.CASE_INSENSITIVE_ORDER))
      .collect(Collectors.groupingBy(
        LlmsEntry::section,
        LinkedHashMap::new,
        Collectors.toList()
      ));

    if (groupedEntries.isEmpty()) {
      return;
    }
    final LlmsHeader header = headerOpt.get();
    final String content = buildMarkdown(header.title(), header.description(), groupedEntries);
    final Path outputPath = resolveOutputPath(locale, defaultLocale);

    context.getRenderedTextContents()
      .computeIfAbsent(TextContentType.TEXT, k -> new ArrayList<>())
      .add(new RenderedTextContent(outputPath, outputFileExt(), content));

    generatedLocales.add(locale);
  }

  private <T extends GenericPage> LlmsEntry resolveEntryForLocale(PageRepresentation<T> representation,
                                                                  Locale locale,
                                                                  Locale defaultLocale,
                                                                  String baseUrl) {
    final ParsedDocument<T> doc = representation.translations().get(locale);
    if (doc == null) {
      return null;
    }
    final T metadata = doc.metadata();
    final var machineMd = metadata.getMachineMarkdown();
    if (machineMd != null && Boolean.TRUE.equals(machineMd.getDisabled())) {
      return null;
    }
    if (Boolean.FALSE.equals(metadata.getListable())) {
      return null;
    }
    final String markdownPath = resolveMarkdownPath(representation, doc, defaultLocale);
    return new LlmsEntry(
      metadata.getPageName(),
      metadata.getPageTitle(),
      resolveFullUrl(baseUrl, markdownPath),
      metadata.getPageDescription()
    );
  }

  private <T extends GenericPage> String resolveMarkdownPath(PageRepresentation<T> representation,
                                                             ParsedDocument<T> doc,
                                                             Locale defaultLocale) {
    final T metadata = doc.metadata();
    final String localePrefix = doc.locale().equals(defaultLocale)
      ? ""
      : "/" + doc.locale().getLanguage().toLowerCase();

    final String rawId = representation.id();
    final String pageWebPath = rawId == null ? "" : rawId.replaceAll("^/+|/+$", "");

    if (pageWebPath.isEmpty()) {
      return localePrefix + "/index.md";
    }
    String mdPath = localePrefix + "/" + pageWebPath;
    if (Boolean.TRUE.equals(metadata.getDirectOutput())) {
      return mdPath + ".md";
    }
    return mdPath + "/index.md";
  }

  private Path resolveOutputPath(Locale locale, Locale defaultLocale) {
    final String fileName = outputFileName();
    if (locale.equals(defaultLocale)) {
      return Path.of(fileName);
    }
    return Path.of(locale.getLanguage(), fileName);
  }

  private String buildMarkdown(String siteTitle,
                               String siteSummary,
                               Map<String, List<LlmsEntry>> groupedEntries
  ) {
    final StringBuilder sb = new StringBuilder();
    sb.append("# ").append(siteTitle).append("\n\n");

    if (hasText(siteSummary)) {
      sb.append("> ").append(normalizeSingleLine(siteSummary)).append("\n\n");
    }

    groupedEntries.forEach((section, entries) -> {
      sb.append("## ").append(section).append("\n\n");

      for (LlmsEntry entry : entries) {
        sb.append("- [").append(escapeMarkdown(entry.title())).append("](").append(entry.fullUrl()).append(")");
        if (hasText(entry.description())) {
          sb.append(": ").append(normalizeSingleLine(entry.description()));
        }
        sb.append("\n");
      }
      sb.append("\n");
    });

    return sb.toString().stripTrailing() + "\n";
  }

  private String resolveFullUrl(String baseUrl, String path) {
    if (path.startsWith("http://") || path.startsWith("https://")) {
      return path;
    }
    String cleanBase = baseUrl;
    if (baseUrl.endsWith("/")) {
      cleanBase = baseUrl.substring(0, baseUrl.length() - 1);
    }
    final String cleanPath = path.startsWith("/") ? path : "/" + path;
    return cleanBase + cleanPath;
  }

  protected String escapeMarkdown(String text) {
    return text.replace("[", "\\[").replace("]", "\\]");
  }

  protected String normalizeSingleLine(String text) {
    return text.replaceAll("\\s+", " ").trim();
  }

  protected boolean hasText(String value) {
    return value != null && !value.isBlank();
  }
}
