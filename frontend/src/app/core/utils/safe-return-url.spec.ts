import { safeReturnUrl } from './safe-return-url';

describe('safeReturnUrl', () => {
  it('keeps internal paths, including query strings', () => {
    expect(safeReturnUrl('/projects/3')).toBe('/projects/3');
    expect(safeReturnUrl('/projects?page=2')).toBe('/projects?page=2');
  });

  it('falls back for missing, absolute or protocol-relative URLs', () => {
    expect(safeReturnUrl(null)).toBe('/');
    expect(safeReturnUrl('')).toBe('/');
    expect(safeReturnUrl('https://evil.example')).toBe('/');
    expect(safeReturnUrl('//evil.example')).toBe('/');
    expect(safeReturnUrl('/\\evil.example')).toBe('/');
    expect(safeReturnUrl('projects')).toBe('/');
  });
});
