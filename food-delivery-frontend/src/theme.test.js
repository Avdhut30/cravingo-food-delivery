import { test } from 'node:test'
import assert from 'node:assert/strict'
import { readTheme, applyTheme, THEME_KEY } from './theme.js'

test('theme preference persists and safely falls back when storage is blocked', () => {
  const previousDocument = globalThis.document
  const previousStorage = globalThis.localStorage
  try {
    const values = new Map()
    globalThis.localStorage = { getItem: key => values.get(key), setItem: (key, value) => values.set(key, value) }
    globalThis.document = { documentElement: { dataset: {}, style: {} } }
    assert.equal(readTheme(), 'light')
    applyTheme('dark')
    assert.equal(readTheme(), 'dark')
    assert.equal(values.get(THEME_KEY), 'dark')
    assert.equal(document.documentElement.dataset.theme, 'dark')
    assert.equal(document.documentElement.style.colorScheme, 'dark')
    applyTheme('light')
    assert.equal(readTheme(), 'light')
    globalThis.localStorage = { getItem() { throw new Error('blocked') }, setItem() { throw new Error('blocked') } }
    assert.equal(readTheme(), 'light')
    assert.doesNotThrow(() => applyTheme('dark'))
  } finally { globalThis.document = previousDocument; globalThis.localStorage = previousStorage }
})
