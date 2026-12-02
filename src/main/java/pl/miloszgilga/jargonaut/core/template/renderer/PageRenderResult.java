package pl.miloszgilga.jargonaut.core.template.renderer;

import pl.miloszgilga.jargonaut.core.template.generator.RenderedTextContent;

import java.util.List;

public record PageRenderResult(List<RenderedTextContent> htmlContents, List<RenderedTextContent> markdownContents) {
}
