<#-- @ftlvariable name="mdUrl" type="java.lang.String" -->
<#-- @ftlvariable name="align" type="java.lang.String" -->
<#-- @ftlvariable name="nestedAlign" type="java.lang.String" -->
<#-- @ftlvariable name="seo" type="pl.miloszgilga.jargonaut.core.template.generator.dto.PageSeo" -->
<#-- @ftlvariable name="i18n" type="java.util.Map" -->

<#macro render align="left" nestedAlign="right" hasNested=false mdUrl=(seo.markdownAlternateUrl)!>
  <#if mdUrl?has_content || hasNested>
    <div class="pillar-meta-bar md-ignore">
      <#if mdUrl?has_content>
        <div class="pillar-meta-bar__${align}">
          <div class="md-split-btn" data-md-url="${mdUrl}">
            <button type="button"
                    class="md-split-btn__action md-split-btn__copy"
                    data-label-default="${i18n.llms.copy}"
                    data-label-copied="${i18n.llms.copied}"
                    data-label-error="${i18n.llms.copyError}">
              <span class="md-split-btn__icon md-split-btn__icon--copy"></span>
              <span class="md-split-btn__text">${i18n.llms.copy}</span>
            </button>
            <a href="${mdUrl}"
               target="_blank"
               rel="noopener noreferrer"
               class="md-split-btn__action md-split-btn__open"
               title="${i18n.llms.openRaw}"
               aria-label="${i18n.llms.openRaw}">
              <span>${i18n.llms.forAgents}</span>
              <span class="md-split-btn__icon md-split-btn__icon--external"></span>
            </a>
          </div>
        </div>
      </#if>
      <#if hasNested>
        <div class="pillar-meta-bar__${nestedAlign}">
          <#nested />
        </div>
      </#if>
    </div>
  </#if>
</#macro>
