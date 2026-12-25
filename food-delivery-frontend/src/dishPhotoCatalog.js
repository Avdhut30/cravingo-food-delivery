// Prepared-dish references, ordered from specific dishes to broad categories.
const rules = [
 [/crispy chicken burger|chicken burger/i, 'Chicken sandwich'],
 [/paneer.*burger|corn burger|classic veg burger|veg burger|^burgers?$/i, 'Veggie burger'],
 [/chicken tikka pizza/i, 'Chicken tikka pizza'], [/farmhouse pizza/i, 'Vegetarian pizza'], [/margherita/i, 'Pizza Margherita'], [/chicken pizza/i, 'Chicken pizza'],
 [/chicken alfredo/i, 'Fettuccine Alfredo'], [/pesto pasta/i, 'Pasta al pesto'], [/arrabbiata/i, 'Arrabbiata sauce'], [/mushroom risotto/i, 'Mushroom risotto'], [/lasagna/i, 'Lasagne'],
 [/chicken fried rice/i, 'Chicken fried rice'], [/veg fried rice/i, 'Vegetable fried rice'], [/schezwan rice/i, 'Schezwan fried rice'], [/jeera rice/i, 'Jeera rice'], [/mexican rice/i, 'Mexican rice'],
 [/masala dosa/i, 'Masala dosa'], [/ghee podi dosa/i, 'Dosa (food)'], [/onion uttapam/i, 'Uttapam'],
 [/chicken chettinad/i, 'Chicken Chettinad'], [/chicken kolhapuri/i, 'Chicken curry'], [/chicken wings/i, 'Chicken wings'],
 [/chicken tikka$/i, 'Chicken tikka'], [/chicken biryani/i, 'Chicken biryani'], [/mutton biryani/i, 'Mutton biryani'], [/veg biryani/i, 'Vegetable biryani'],
 [/dal tadka/i, 'Dal tadka'], [/dal khichdi/i, 'Khichdi'], [/butter naan/i, 'Naan'], [/chole masala/i, 'Chana masala'],
 [/bean tacos|chicken tacos/i, 'Taco'], [/cheese quesadilla/i, 'Quesadilla'], [/loaded nachos/i, 'Nachos'], [/veg burrito|chicken burrito/i, 'Burrito'],
 [/quinoa salad/i, 'Quinoa salad'], [/sprouts salad/i, 'Sprout salad'], [/chickpea bowl/i, 'Chickpea salad'], [/corn salad/i, 'Corn salad'],
 [/chicken wrap|roasted veg wrap/i, 'Wrap (food)'], [/chicken roll|egg roll/i, 'Kati roll'],
 [/pithla bhakri/i, 'Pithla'], [/veg thali|mutton thali|family platter/i, 'Thali'], [/veg kebab/i, 'Vegetarian kebab'],
 [/south indian/i, 'Masala dosa'], [/healthy/i, 'Salad'], [/street food/i, 'Pav bhaji']
]
export const specificDishPhotoTitle = name => rules.find(([pattern]) => pattern.test(String(name || '')))?.[1]
