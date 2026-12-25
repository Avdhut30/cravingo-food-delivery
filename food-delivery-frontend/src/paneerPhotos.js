// Specific prepared dishes take precedence over ingredient articles.
export function paneerPhotoTitle(value) {
 const name = String(value || '').toLowerCase().replace(/[-_]/g, ' ').replace(/\s+/g, ' ').trim()
 if (!name.includes('paneer')) return undefined
 if (/pizza/.test(name)) return 'Pizza'
 if (/burger/.test(name)) return 'Veggie burger'
 if (/biryani|pulao/.test(name)) return 'Biryani'
 if (/bowl|salad/.test(name)) return 'Salad'
 if (/wrap|roll/.test(name)) return 'Wrap (food)'
 if (/tikka masala/.test(name)) return 'Paneer tikka masala'
 if (/butter masala|makhani|butter paneer/.test(name)) return 'Paneer makhani'
 if (/palak|saag/.test(name)) return 'Palak paneer'
 if (/shahi/.test(name)) return 'Shahi paneer'
 if (/matar|mutter|mattar/.test(name)) return 'Mattar paneer'
 if (/kadai|kadhai|karahi/.test(name)) return 'Kadai paneer'
 if (/chilli|chili/.test(name)) return 'Chilli paneer'
 if (/tikka/.test(name)) return 'Paneer tikka'
 if (/bhurji/.test(name)) return 'Paneer bhurji'
 if (/pasanda/.test(name)) return 'Paneer pasanda'
 // Generic demo sabzi uses a prepared curry, never a block of raw paneer.
 return 'Paneer makhani'
}
