const markdownCache = new Map();

async function fetchMarkdown(url) {
  if (markdownCache.has(url)) {
    return markdownCache.get(url);
  }

  const response = await fetch(url, {
    headers: {Accept: "text/markdown, text/plain;q=0.9, */*;q=0.8"}
  });

  if (!response.ok) {
    throw new Error(`HTTP ${response.status}`);
  }

  const text = await response.text();
  markdownCache.set(url, text);
  return text;
}

async function copyToClipboard(text) {
  if (navigator.clipboard && window.isSecureContext) {
    await navigator.clipboard.writeText(text);
    return;
  }

  const textarea = document.createElement("textarea");
  textarea.value = text;
  textarea.style.position = "fixed";
  textarea.style.opacity = "0";
  document.body.appendChild(textarea);
  textarea.select();

  try {
    const success = document.execCommand("copy");
    if (!success) {
      throw new Error("execCommand copy failed");
    }
  } finally {
    document.body.removeChild(textarea);
  }
}

async function onPageClick(event) {
  const button = event.target.closest(".md-split-btn__copy");
  if (!button || button.classList.contains("md-split-btn__copy--loading")) {
    return;
  }

  const container = button.closest(".md-split-btn");
  const textElement = button.querySelector(".md-split-btn__text");
  const mdUrl = container?.dataset.mdUrl;
  if (!mdUrl || !textElement) {
    return;
  }

  clearTimeout(button._resetTimer);
  button.disabled = true;
  button.classList.remove("md-split-btn__copy--copied", "md-split-btn__copy--error");
  button.classList.add("md-split-btn__copy--loading");

  try {
    const markdown = await fetchMarkdown(mdUrl);
    await copyToClipboard(markdown);

    button.classList.add("md-split-btn__copy--copied");
    textElement.textContent = button.dataset.labelCopied;
  } catch (err) {
    console.error("Failed to copy markdown:", err);
    button.classList.add("md-split-btn__copy--error");
    textElement.textContent = button.dataset.labelError;
  } finally {
    button.classList.remove("md-split-btn__copy--loading");
    button.disabled = false;

    button._resetTimer = setTimeout(() => {
      button.classList.remove("md-split-btn__copy--copied", "md-split-btn__copy--error");
      textElement.textContent = button.dataset.labelDefault;
    }, 1500);
  }
}

document.addEventListener("click", onPageClick);
