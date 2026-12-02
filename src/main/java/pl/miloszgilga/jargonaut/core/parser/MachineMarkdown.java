package pl.miloszgilga.jargonaut.core.parser;

import pl.miloszgilga.jargonaut.core.DataUtils;
import pl.miloszgilga.jargonaut.core.processor.MergeableMetadata;

public class MachineMarkdown implements MergeableMetadata<MachineMarkdown> {
  private Boolean disabled;

  private Boolean noHeader;

  @Override
  public MachineMarkdown merge(MachineMarkdown override) {
    if (override == null) {
      return this;
    }
    final MachineMarkdown merged = new MachineMarkdown();
    merged.disabled = DataUtils.mergeValues(disabled, override.disabled);
    merged.noHeader = DataUtils.mergeValues(noHeader, override.noHeader);
    return merged;
  }

  public Boolean getDisabled() {
    return disabled;
  }

  public void setDisabled(Boolean disabled) {
    this.disabled = disabled;
  }

  public Boolean getNoHeader() {
    return noHeader;
  }

  public void setNoHeader(Boolean noHeader) {
    this.noHeader = noHeader;
  }
}
