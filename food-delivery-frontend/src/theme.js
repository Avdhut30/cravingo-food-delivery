export const THEME_KEY = 'food_delivery_theme'
export function readTheme() {
  try { return localStorage.getItem(THEME_KEY) === 'dark' ? 'dark' : 'light' } catch { return 'light' }
}
export function applyTheme(theme) {
  document.documentElement.dataset.theme = theme
  document.documentElement.style.colorScheme = theme
  try { localStorage.setItem(THEME_KEY, theme) } catch { /* Theme still works without storage. */ }
}
