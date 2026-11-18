/**
 * Returns `url` if it is a path inside this application, otherwise `fallback`.
 * Rejects absolute URLs ("https://..."), protocol-relative ones ("//host", "/\\host")
 * and anything that does not start with a single "/".
 */
export function safeReturnUrl(url: string | null | undefined, fallback = '/'): string {
  if (!url || !url.startsWith('/') || url.startsWith('//') || url.startsWith('/\\')) {
    return fallback;
  }
  return url;
}
