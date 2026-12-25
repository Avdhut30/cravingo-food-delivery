// Representative food photography; restaurant dishes may differ in presentation.
const photo = id => `https://images.unsplash.com/${id}?auto=format&fit=crop&w=640&q=80`
const images = {
  pizza: photo('photo-1513104890138-7c749659a591'),
  burger: photo('photo-1568901346375-23c9450c58cd'),
  rice: photo('photo-1563379091339-03246963d96c'),
  dosa: photo('photo-1630383249896-424e482df921'),
  noodles: photo('photo-1569718212165-3a8278d5f624'),
  salad: photo('photo-1512621776951-a57141f2eefd'),
  curry: photo('photo-1631452180519-c014fe946bc7'),
  fries: photo('photo-1573080496219-bb080dd4f877'),
  pasta: photo('photo-1473093295043-cdd812d0e601'),
  sandwich: photo('photo-1528735602780-2552fd46c7af')
}
export function foodImage(food) {
  const name = String(food?.foodname || food || '').toLowerCase()
  if (/pizza/.test(name)) return images.pizza
  if (/burger/.test(name)) return images.burger
  if (/biryani|rice|pulao|khichdi/.test(name)) return images.rice
  if (/dosa|idli|vada|uttapam/.test(name)) return images.dosa
  if (/noodle|chinese|manchurian/.test(name)) return images.noodles
  if (/salad|bowl|sprout/.test(name)) return images.salad
  if (/fries|rings/.test(name)) return images.fries
  if (/pasta|penne|alfredo|lasagna|risotto/.test(name)) return images.pasta
  if (/pav|roll|wrap|taco|burrito/.test(name)) return images.sandwich
  return images.curry
}
export function imageFallback(event) {
  event.currentTarget.onerror = null
  event.currentTarget.src = '/images/food-editorial.png'
}
