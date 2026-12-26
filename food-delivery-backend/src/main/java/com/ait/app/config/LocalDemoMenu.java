package com.ait.app.config;

import com.ait.app.entity.*;
import com.ait.app.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Component
@Profile({"local", "cloud-demo"})
@Order(1)
@RequiredArgsConstructor
public class LocalDemoMenu implements CommandLineRunner {
    private final RestaurantRepository restaurants;
    private final RestaurantAddressRepository restaurantAddresses;
    private final FooditemRepo foods;
    private final UserRepository users;
    private final UserAddressRepository addresses;

    @Override
    @Transactional
    public void run(String... args) {
        // Fill missing sample entries on existing local databases without overwriting edits.
        seedRestaurant("Gourmet Kitchen", "demo@foodapp.local", "9000000001", "North Indian comfort food, slow-cooked curries and fragrant rice.", "FC Road", "Shivaji Nagar", 18.5308, 73.8475, new String[][] {
            {"Paneer Butter Masala", "VEG", "220", "North Indian", "Soft paneer in a creamy tomato gravy with butter and kasuri methi."},
            {"Veg Biryani", "VEG", "180", "Indian", "Basmati rice layered with seasonal vegetables and aromatic spices."},
            {"Chicken Biryani", "NON_VEG", "260", "Indian", "Spiced chicken and basmati rice, cooked together on dum."},
            {"Dal Tadka", "VEG", "160", "North Indian", "Yellow lentils finished with garlic, cumin and ghee."}
        });
        seedRestaurant("Deccan Dosa House", "deccan@foodapp.local", "9000000012", "Crisp dosas, fluffy idlis and freshly ground chutneys.", "JM Road", "Deccan Gymkhana", 18.517, 73.841, new String[][] {
            {"Masala Dosa", "VEG", "120", "South Indian", "Crisp rice crepe filled with potato masala, served with sambar and chutney."},
            {"Idli Sambar", "VEG", "90", "South Indian", "Three steamed rice cakes with lentil sambar and coconut chutney."},
            {"Medu Vada", "VEG", "100", "South Indian", "Golden lentil fritters with a soft centre, sambar and chutney."},
            {"Ghee Podi Dosa", "VEG", "150", "South Indian", "Roasted dosa brushed with ghee and a spicy lentil podi."}
        });
        seedRestaurant("Forno Pizza Co.", "forno@foodapp.local", "9000000013", "Hand-stretched pizzas and comforting Italian favourites.", "North Main Road", "Koregaon Park", 18.539, 73.894, new String[][] {
            {"Margherita Pizza", "VEG", "249", "Italian", "Tomato sauce, mozzarella and fresh basil on a 10-inch crust."},
            {"Farmhouse Pizza", "VEG", "329", "Italian", "A 10-inch pizza with capsicum, mushrooms, onions and olives."},
            {"Chicken Tikka Pizza", "NON_VEG", "379", "Italian", "A 10-inch pizza topped with chicken tikka, onions and mozzarella."},
            {"Penne Arrabbiata", "VEG", "229", "Italian", "Penne tossed in a spicy tomato sauce with garlic and herbs."}
        });
        seedRestaurant("Wok & Bowl", "wok@foodapp.local", "9000000014", "Hot wok-tossed noodles, rice bowls and Indo-Chinese classics.", "Baner Road", "Baner", 18.559, 73.786, new String[][] {
            {"Veg Hakka Noodles", "VEG", "179", "Chinese", "Wok-tossed noodles with crunchy vegetables, soy and spring onion."},
            {"Chicken Fried Rice", "NON_VEG", "229", "Chinese", "Rice stir-fried with chicken, egg and mixed vegetables."},
            {"Veg Manchurian", "VEG", "199", "Chinese", "Vegetable dumplings in a tangy garlic and soy gravy."},
            {"Chilli Chicken", "NON_VEG", "269", "Chinese", "Chicken tossed with peppers, onions and a spicy chilli sauce."}
        });
        seedRestaurant("Burger Yard", "burger@foodapp.local", "9000000015", "Toasted buns, hearty burgers and crisp sides.", "DP Road", "Aundh", 18.559, 73.808, new String[][] {
            {"Classic Veg Burger", "VEG", "149", "American", "A crisp vegetable patty with lettuce, tomato and house sauce."},
            {"Crispy Chicken Burger", "NON_VEG", "199", "American", "Crunchy chicken fillet with slaw and creamy pepper mayo."},
            {"Paneer Tikka Burger", "VEG", "189", "American", "Grilled paneer tikka with onions and mint mayo in a toasted bun."},
            {"Peri Peri Fries", "VEG", "109", "American", "Crisp potato fries tossed in a spicy peri peri seasoning."}
        });
        seedRestaurant("Pune Misal & More", "misal@foodapp.local", "9000000016", "Maharashtrian breakfast favourites and homestyle snacks.", "Karve Road", "Kothrud", 18.507, 73.814, new String[][] {
            {"Puneri Misal Pav", "VEG", "110", "Maharashtrian", "Sprouted bean curry, spicy tarri and farsan with two pav."},
            {"Vada Pav", "VEG", "45", "Maharashtrian", "Spiced potato fritter in a soft pav with garlic chutney."},
            {"Kanda Poha", "VEG", "70", "Maharashtrian", "Flattened rice with onions, peanuts, curry leaves and lemon."},
            {"Sabudana Khichdi", "VEG", "100", "Maharashtrian", "Tapioca pearls tossed with roasted peanuts, potato and cumin."}
        });
        // Fictional Cravingo demo partners: 100 restaurants and 800 linked dishes.
        seedRestaurant("Punjab Kitchen - Baner", "cravingo.partner.1@example.com", "9110000000", "Fictional demo restaurant. Pure vegetarian North Indian favourites in Baner.", "Baner Main Road", "Baner", 18.5, 73.78, new String[][] {
            {"Paneer Tikka", "VEG", "90", "North Indian", "Paneer Tikka, freshly prepared in our North Indian kitchen."},
            {"Dal Makhani", "VEG", "115", "North Indian", "Dal Makhani, freshly prepared in our North Indian kitchen."},
            {"Chole Masala", "VEG", "140", "North Indian", "Chole Masala, freshly prepared in our North Indian kitchen."},
            {"Jeera Rice", "VEG", "165", "North Indian", "Jeera Rice, freshly prepared in our North Indian kitchen."},
            {"Butter Naan", "VEG", "190", "North Indian", "Butter Naan, freshly prepared in our North Indian kitchen."},
            {"Veg Pulao", "VEG", "215", "North Indian", "Veg Pulao, freshly prepared in our North Indian kitchen."},
            {"Paneer Special", "VEG", "240", "North Indian", "Paneer Special, freshly prepared in our North Indian kitchen."},
            {"Veg Family Platter", "VEG", "265", "North Indian", "Veg Family Platter, freshly prepared in our North Indian kitchen."},
        });
        seedRestaurant("Dosa Garden - Baner", "cravingo.partner.2@example.com", "9110000001", "Fictional demo restaurant. Pure vegetarian South Indian favourites in Baner.", "Baner Main Road", "Baner", 18.5, 73.787, new String[][] {
            {"Masala Dosa", "VEG", "100", "South Indian", "Masala Dosa, freshly prepared in our South Indian kitchen."},
            {"Idli Sambar", "VEG", "125", "South Indian", "Idli Sambar, freshly prepared in our South Indian kitchen."},
            {"Medu Vada", "VEG", "150", "South Indian", "Medu Vada, freshly prepared in our South Indian kitchen."},
            {"Onion Uttapam", "VEG", "175", "South Indian", "Onion Uttapam, freshly prepared in our South Indian kitchen."},
            {"Lemon Rice", "VEG", "200", "South Indian", "Lemon Rice, freshly prepared in our South Indian kitchen."},
            {"Curd Rice", "VEG", "225", "South Indian", "Curd Rice, freshly prepared in our South Indian kitchen."},
            {"Paneer Special", "VEG", "250", "South Indian", "Paneer Special, freshly prepared in our South Indian kitchen."},
            {"Veg Family Platter", "VEG", "275", "South Indian", "Veg Family Platter, freshly prepared in our South Indian kitchen."},
        });
        seedRestaurant("Basil Oven - Baner", "cravingo.partner.3@example.com", "9110000002", "Fictional demo restaurant. Pure vegetarian Italian favourites in Baner.", "Baner Main Road", "Baner", 18.5, 73.794, new String[][] {
            {"Margherita Pizza", "VEG", "110", "Italian", "Margherita Pizza, freshly prepared in our Italian kitchen."},
            {"Pesto Pasta", "VEG", "135", "Italian", "Pesto Pasta, freshly prepared in our Italian kitchen."},
            {"Garlic Bread", "VEG", "160", "Italian", "Garlic Bread, freshly prepared in our Italian kitchen."},
            {"Mushroom Risotto", "VEG", "185", "Italian", "Mushroom Risotto, freshly prepared in our Italian kitchen."},
            {"Veg Lasagna", "VEG", "210", "Italian", "Veg Lasagna, freshly prepared in our Italian kitchen."},
            {"Arrabbiata Pasta", "VEG", "235", "Italian", "Arrabbiata Pasta, freshly prepared in our Italian kitchen."},
            {"Paneer Special", "VEG", "260", "Italian", "Paneer Special, freshly prepared in our Italian kitchen."},
            {"Veg Family Platter", "VEG", "285", "Italian", "Veg Family Platter, freshly prepared in our Italian kitchen."},
        });
        seedRestaurant("Wok House - Baner", "cravingo.partner.4@example.com", "9110000003", "Fictional demo restaurant. Pure vegetarian Chinese favourites in Baner.", "Baner Main Road", "Baner", 18.5, 73.801, new String[][] {
            {"Veg Noodles", "VEG", "120", "Chinese", "Veg Noodles, freshly prepared in our Chinese kitchen."},
            {"Veg Fried Rice", "VEG", "145", "Chinese", "Veg Fried Rice, freshly prepared in our Chinese kitchen."},
            {"Veg Manchurian", "VEG", "170", "Chinese", "Veg Manchurian, freshly prepared in our Chinese kitchen."},
            {"Spring Rolls", "VEG", "195", "Chinese", "Spring Rolls, freshly prepared in our Chinese kitchen."},
            {"Chilli Paneer", "VEG", "220", "Chinese", "Chilli Paneer, freshly prepared in our Chinese kitchen."},
            {"Schezwan Rice", "VEG", "245", "Chinese", "Schezwan Rice, freshly prepared in our Chinese kitchen."},
            {"Paneer Special", "VEG", "270", "Chinese", "Paneer Special, freshly prepared in our Chinese kitchen."},
            {"Veg Family Platter", "VEG", "295", "Chinese", "Veg Family Platter, freshly prepared in our Chinese kitchen."},
        });
        seedRestaurant("Marathi Rasoi - Baner", "cravingo.partner.5@example.com", "9110000004", "Fictional demo restaurant. Pure vegetarian Maharashtrian favourites in Baner.", "Baner Main Road", "Baner", 18.5, 73.808, new String[][] {
            {"Misal Pav", "VEG", "130", "Maharashtrian", "Misal Pav, freshly prepared in our Maharashtrian kitchen."},
            {"Vada Pav", "VEG", "155", "Maharashtrian", "Vada Pav, freshly prepared in our Maharashtrian kitchen."},
            {"Kanda Poha", "VEG", "180", "Maharashtrian", "Kanda Poha, freshly prepared in our Maharashtrian kitchen."},
            {"Sabudana Khichdi", "VEG", "205", "Maharashtrian", "Sabudana Khichdi, freshly prepared in our Maharashtrian kitchen."},
            {"Pithla Bhakri", "VEG", "230", "Maharashtrian", "Pithla Bhakri, freshly prepared in our Maharashtrian kitchen."},
            {"Veg Thali", "VEG", "255", "Maharashtrian", "Veg Thali, freshly prepared in our Maharashtrian kitchen."},
            {"Paneer Special", "VEG", "280", "Maharashtrian", "Paneer Special, freshly prepared in our Maharashtrian kitchen."},
            {"Veg Family Platter", "VEG", "305", "Maharashtrian", "Veg Family Platter, freshly prepared in our Maharashtrian kitchen."},
        });
        seedRestaurant("Burger Studio - Baner", "cravingo.partner.6@example.com", "9110000005", "Fictional demo restaurant. Pure vegetarian American favourites in Baner.", "Baner Main Road", "Baner", 18.5, 73.815, new String[][] {
            {"Veg Burger", "VEG", "140", "American", "Veg Burger, freshly prepared in our American kitchen."},
            {"Paneer Burger", "VEG", "165", "American", "Paneer Burger, freshly prepared in our American kitchen."},
            {"French Fries", "VEG", "190", "American", "French Fries, freshly prepared in our American kitchen."},
            {"Onion Rings", "VEG", "215", "American", "Onion Rings, freshly prepared in our American kitchen."},
            {"Mac and Cheese", "VEG", "240", "American", "Mac and Cheese, freshly prepared in our American kitchen."},
            {"Corn Burger", "VEG", "265", "American", "Corn Burger, freshly prepared in our American kitchen."},
            {"Paneer Special", "VEG", "290", "American", "Paneer Special, freshly prepared in our American kitchen."},
            {"Veg Family Platter", "VEG", "315", "American", "Veg Family Platter, freshly prepared in our American kitchen."},
        });
        seedRestaurant("Dum Kitchen - Baner", "cravingo.partner.7@example.com", "9110000006", "Fictional demo restaurant. Pure vegetarian Indian favourites in Baner.", "Baner Main Road", "Baner", 18.5, 73.822, new String[][] {
            {"Veg Biryani", "VEG", "150", "Indian", "Veg Biryani, freshly prepared in our Indian kitchen."},
            {"Paneer Biryani", "VEG", "175", "Indian", "Paneer Biryani, freshly prepared in our Indian kitchen."},
            {"Dal Khichdi", "VEG", "200", "Indian", "Dal Khichdi, freshly prepared in our Indian kitchen."},
            {"Veg Kebab", "VEG", "225", "Indian", "Veg Kebab, freshly prepared in our Indian kitchen."},
            {"Raita", "VEG", "250", "Indian", "Raita, freshly prepared in our Indian kitchen."},
            {"Jeera Aloo", "VEG", "275", "Indian", "Jeera Aloo, freshly prepared in our Indian kitchen."},
            {"Paneer Special", "VEG", "300", "Indian", "Paneer Special, freshly prepared in our Indian kitchen."},
            {"Veg Family Platter", "VEG", "325", "Indian", "Veg Family Platter, freshly prepared in our Indian kitchen."},
        });
        seedRestaurant("Taco Table - Baner", "cravingo.partner.8@example.com", "9110000007", "Fictional demo restaurant. Pure vegetarian Mexican favourites in Baner.", "Baner Main Road", "Baner", 18.5, 73.82900000000001, new String[][] {
            {"Bean Tacos", "VEG", "90", "Mexican", "Bean Tacos, freshly prepared in our Mexican kitchen."},
            {"Veg Burrito", "VEG", "115", "Mexican", "Veg Burrito, freshly prepared in our Mexican kitchen."},
            {"Cheese Quesadilla", "VEG", "140", "Mexican", "Cheese Quesadilla, freshly prepared in our Mexican kitchen."},
            {"Loaded Nachos", "VEG", "165", "Mexican", "Loaded Nachos, freshly prepared in our Mexican kitchen."},
            {"Mexican Rice", "VEG", "190", "Mexican", "Mexican Rice, freshly prepared in our Mexican kitchen."},
            {"Corn Salad", "VEG", "215", "Mexican", "Corn Salad, freshly prepared in our Mexican kitchen."},
            {"Paneer Special", "VEG", "240", "Mexican", "Paneer Special, freshly prepared in our Mexican kitchen."},
            {"Veg Family Platter", "VEG", "265", "Mexican", "Veg Family Platter, freshly prepared in our Mexican kitchen."},
        });
        seedRestaurant("Green Bowl - Baner", "cravingo.partner.9@example.com", "9110000008", "Fictional demo restaurant. Pure vegetarian Healthy favourites in Baner.", "Baner Main Road", "Baner", 18.5, 73.836, new String[][] {
            {"Quinoa Salad", "VEG", "100", "Healthy", "Quinoa Salad, freshly prepared in our Healthy kitchen."},
            {"Chickpea Bowl", "VEG", "125", "Healthy", "Chickpea Bowl, freshly prepared in our Healthy kitchen."},
            {"Paneer Protein Bowl", "VEG", "150", "Healthy", "Paneer Protein Bowl, freshly prepared in our Healthy kitchen."},
            {"Roasted Veg Wrap", "VEG", "175", "Healthy", "Roasted Veg Wrap, freshly prepared in our Healthy kitchen."},
            {"Sprouts Salad", "VEG", "200", "Healthy", "Sprouts Salad, freshly prepared in our Healthy kitchen."},
            {"Brown Rice Bowl", "VEG", "225", "Healthy", "Brown Rice Bowl, freshly prepared in our Healthy kitchen."},
            {"Paneer Special", "VEG", "250", "Healthy", "Paneer Special, freshly prepared in our Healthy kitchen."},
            {"Veg Family Platter", "VEG", "275", "Healthy", "Veg Family Platter, freshly prepared in our Healthy kitchen."},
        });
        seedRestaurant("Chaat Corner - Baner", "cravingo.partner.10@example.com", "9110000009", "Fictional demo restaurant. Pure vegetarian Street Food favourites in Baner.", "Baner Main Road", "Baner", 18.5, 73.843, new String[][] {
            {"Pani Puri", "VEG", "110", "Street Food", "Pani Puri, freshly prepared in our Street Food kitchen."},
            {"Sev Puri", "VEG", "135", "Street Food", "Sev Puri, freshly prepared in our Street Food kitchen."},
            {"Bhel Puri", "VEG", "160", "Street Food", "Bhel Puri, freshly prepared in our Street Food kitchen."},
            {"Pav Bhaji", "VEG", "185", "Street Food", "Pav Bhaji, freshly prepared in our Street Food kitchen."},
            {"Dahi Puri", "VEG", "210", "Street Food", "Dahi Puri, freshly prepared in our Street Food kitchen."},
            {"Aloo Tikki", "VEG", "235", "Street Food", "Aloo Tikki, freshly prepared in our Street Food kitchen."},
            {"Paneer Special", "VEG", "260", "Street Food", "Paneer Special, freshly prepared in our Street Food kitchen."},
            {"Veg Family Platter", "VEG", "285", "Street Food", "Veg Family Platter, freshly prepared in our Street Food kitchen."},
        });
        seedRestaurant("Punjab Kitchen - Aundh", "cravingo.partner.11@example.com", "9110000010", "Fictional demo restaurant. Vegetarian and non-vegetarian North Indian favourites in Aundh.", "Aundh Main Road", "Aundh", 18.505, 73.78, new String[][] {
            {"Paneer Tikka", "VEG", "120", "North Indian", "Paneer Tikka, freshly prepared in our North Indian kitchen."},
            {"Dal Makhani", "VEG", "145", "North Indian", "Dal Makhani, freshly prepared in our North Indian kitchen."},
            {"Chole Masala", "VEG", "170", "North Indian", "Chole Masala, freshly prepared in our North Indian kitchen."},
            {"Jeera Rice", "VEG", "195", "North Indian", "Jeera Rice, freshly prepared in our North Indian kitchen."},
            {"Butter Naan", "VEG", "220", "North Indian", "Butter Naan, freshly prepared in our North Indian kitchen."},
            {"Veg Pulao", "VEG", "245", "North Indian", "Veg Pulao, freshly prepared in our North Indian kitchen."},
            {"Chicken Curry", "NON_VEG", "270", "North Indian", "Chicken Curry, freshly prepared in our North Indian kitchen."},
            {"Chicken Tikka", "NON_VEG", "295", "North Indian", "Chicken Tikka, freshly prepared in our North Indian kitchen."},
        });
        seedRestaurant("Dosa Garden - Aundh", "cravingo.partner.12@example.com", "9110000011", "Fictional demo restaurant. Vegetarian and non-vegetarian South Indian favourites in Aundh.", "Aundh Main Road", "Aundh", 18.505, 73.787, new String[][] {
            {"Masala Dosa", "VEG", "130", "South Indian", "Masala Dosa, freshly prepared in our South Indian kitchen."},
            {"Idli Sambar", "VEG", "155", "South Indian", "Idli Sambar, freshly prepared in our South Indian kitchen."},
            {"Medu Vada", "VEG", "180", "South Indian", "Medu Vada, freshly prepared in our South Indian kitchen."},
            {"Onion Uttapam", "VEG", "205", "South Indian", "Onion Uttapam, freshly prepared in our South Indian kitchen."},
            {"Lemon Rice", "VEG", "230", "South Indian", "Lemon Rice, freshly prepared in our South Indian kitchen."},
            {"Curd Rice", "VEG", "255", "South Indian", "Curd Rice, freshly prepared in our South Indian kitchen."},
            {"Chicken Chettinad", "NON_VEG", "280", "South Indian", "Chicken Chettinad, freshly prepared in our South Indian kitchen."},
            {"Egg Dosa", "NON_VEG", "305", "South Indian", "Egg Dosa, freshly prepared in our South Indian kitchen."},
        });
        seedRestaurant("Basil Oven - Aundh", "cravingo.partner.13@example.com", "9110000012", "Fictional demo restaurant. Vegetarian and non-vegetarian Italian favourites in Aundh.", "Aundh Main Road", "Aundh", 18.505, 73.794, new String[][] {
            {"Margherita Pizza", "VEG", "140", "Italian", "Margherita Pizza, freshly prepared in our Italian kitchen."},
            {"Pesto Pasta", "VEG", "165", "Italian", "Pesto Pasta, freshly prepared in our Italian kitchen."},
            {"Garlic Bread", "VEG", "190", "Italian", "Garlic Bread, freshly prepared in our Italian kitchen."},
            {"Mushroom Risotto", "VEG", "215", "Italian", "Mushroom Risotto, freshly prepared in our Italian kitchen."},
            {"Veg Lasagna", "VEG", "240", "Italian", "Veg Lasagna, freshly prepared in our Italian kitchen."},
            {"Arrabbiata Pasta", "VEG", "265", "Italian", "Arrabbiata Pasta, freshly prepared in our Italian kitchen."},
            {"Chicken Pizza", "NON_VEG", "290", "Italian", "Chicken Pizza, freshly prepared in our Italian kitchen."},
            {"Chicken Alfredo", "NON_VEG", "315", "Italian", "Chicken Alfredo, freshly prepared in our Italian kitchen."},
        });
        seedRestaurant("Wok House - Aundh", "cravingo.partner.14@example.com", "9110000013", "Fictional demo restaurant. Vegetarian and non-vegetarian Chinese favourites in Aundh.", "Aundh Main Road", "Aundh", 18.505, 73.801, new String[][] {
            {"Veg Noodles", "VEG", "150", "Chinese", "Veg Noodles, freshly prepared in our Chinese kitchen."},
            {"Veg Fried Rice", "VEG", "175", "Chinese", "Veg Fried Rice, freshly prepared in our Chinese kitchen."},
            {"Veg Manchurian", "VEG", "200", "Chinese", "Veg Manchurian, freshly prepared in our Chinese kitchen."},
            {"Spring Rolls", "VEG", "225", "Chinese", "Spring Rolls, freshly prepared in our Chinese kitchen."},
            {"Chilli Paneer", "VEG", "250", "Chinese", "Chilli Paneer, freshly prepared in our Chinese kitchen."},
            {"Schezwan Rice", "VEG", "275", "Chinese", "Schezwan Rice, freshly prepared in our Chinese kitchen."},
            {"Chilli Chicken", "NON_VEG", "300", "Chinese", "Chilli Chicken, freshly prepared in our Chinese kitchen."},
            {"Chicken Noodles", "NON_VEG", "325", "Chinese", "Chicken Noodles, freshly prepared in our Chinese kitchen."},
        });
        seedRestaurant("Marathi Rasoi - Aundh", "cravingo.partner.15@example.com", "9110000014", "Fictional demo restaurant. Vegetarian and non-vegetarian Maharashtrian favourites in Aundh.", "Aundh Main Road", "Aundh", 18.505, 73.808, new String[][] {
            {"Misal Pav", "VEG", "90", "Maharashtrian", "Misal Pav, freshly prepared in our Maharashtrian kitchen."},
            {"Vada Pav", "VEG", "115", "Maharashtrian", "Vada Pav, freshly prepared in our Maharashtrian kitchen."},
            {"Kanda Poha", "VEG", "140", "Maharashtrian", "Kanda Poha, freshly prepared in our Maharashtrian kitchen."},
            {"Sabudana Khichdi", "VEG", "165", "Maharashtrian", "Sabudana Khichdi, freshly prepared in our Maharashtrian kitchen."},
            {"Pithla Bhakri", "VEG", "190", "Maharashtrian", "Pithla Bhakri, freshly prepared in our Maharashtrian kitchen."},
            {"Veg Thali", "VEG", "215", "Maharashtrian", "Veg Thali, freshly prepared in our Maharashtrian kitchen."},
            {"Chicken Kolhapuri", "NON_VEG", "240", "Maharashtrian", "Chicken Kolhapuri, freshly prepared in our Maharashtrian kitchen."},
            {"Mutton Thali", "NON_VEG", "265", "Maharashtrian", "Mutton Thali, freshly prepared in our Maharashtrian kitchen."},
        });
        seedRestaurant("Burger Studio - Aundh", "cravingo.partner.16@example.com", "9110000015", "Fictional demo restaurant. Vegetarian and non-vegetarian American favourites in Aundh.", "Aundh Main Road", "Aundh", 18.505, 73.815, new String[][] {
            {"Veg Burger", "VEG", "100", "American", "Veg Burger, freshly prepared in our American kitchen."},
            {"Paneer Burger", "VEG", "125", "American", "Paneer Burger, freshly prepared in our American kitchen."},
            {"French Fries", "VEG", "150", "American", "French Fries, freshly prepared in our American kitchen."},
            {"Onion Rings", "VEG", "175", "American", "Onion Rings, freshly prepared in our American kitchen."},
            {"Mac and Cheese", "VEG", "200", "American", "Mac and Cheese, freshly prepared in our American kitchen."},
            {"Corn Burger", "VEG", "225", "American", "Corn Burger, freshly prepared in our American kitchen."},
            {"Chicken Burger", "NON_VEG", "250", "American", "Chicken Burger, freshly prepared in our American kitchen."},
            {"Chicken Wings", "NON_VEG", "275", "American", "Chicken Wings, freshly prepared in our American kitchen."},
        });
        seedRestaurant("Dum Kitchen - Aundh", "cravingo.partner.17@example.com", "9110000016", "Fictional demo restaurant. Vegetarian and non-vegetarian Indian favourites in Aundh.", "Aundh Main Road", "Aundh", 18.505, 73.822, new String[][] {
            {"Veg Biryani", "VEG", "110", "Indian", "Veg Biryani, freshly prepared in our Indian kitchen."},
            {"Paneer Biryani", "VEG", "135", "Indian", "Paneer Biryani, freshly prepared in our Indian kitchen."},
            {"Dal Khichdi", "VEG", "160", "Indian", "Dal Khichdi, freshly prepared in our Indian kitchen."},
            {"Veg Kebab", "VEG", "185", "Indian", "Veg Kebab, freshly prepared in our Indian kitchen."},
            {"Raita", "VEG", "210", "Indian", "Raita, freshly prepared in our Indian kitchen."},
            {"Jeera Aloo", "VEG", "235", "Indian", "Jeera Aloo, freshly prepared in our Indian kitchen."},
            {"Chicken Biryani", "NON_VEG", "260", "Indian", "Chicken Biryani, freshly prepared in our Indian kitchen."},
            {"Mutton Biryani", "NON_VEG", "285", "Indian", "Mutton Biryani, freshly prepared in our Indian kitchen."},
        });
        seedRestaurant("Taco Table - Aundh", "cravingo.partner.18@example.com", "9110000017", "Fictional demo restaurant. Vegetarian and non-vegetarian Mexican favourites in Aundh.", "Aundh Main Road", "Aundh", 18.505, 73.82900000000001, new String[][] {
            {"Bean Tacos", "VEG", "120", "Mexican", "Bean Tacos, freshly prepared in our Mexican kitchen."},
            {"Veg Burrito", "VEG", "145", "Mexican", "Veg Burrito, freshly prepared in our Mexican kitchen."},
            {"Cheese Quesadilla", "VEG", "170", "Mexican", "Cheese Quesadilla, freshly prepared in our Mexican kitchen."},
            {"Loaded Nachos", "VEG", "195", "Mexican", "Loaded Nachos, freshly prepared in our Mexican kitchen."},
            {"Mexican Rice", "VEG", "220", "Mexican", "Mexican Rice, freshly prepared in our Mexican kitchen."},
            {"Corn Salad", "VEG", "245", "Mexican", "Corn Salad, freshly prepared in our Mexican kitchen."},
            {"Chicken Tacos", "NON_VEG", "270", "Mexican", "Chicken Tacos, freshly prepared in our Mexican kitchen."},
            {"Chicken Burrito", "NON_VEG", "295", "Mexican", "Chicken Burrito, freshly prepared in our Mexican kitchen."},
        });
        seedRestaurant("Green Bowl - Aundh", "cravingo.partner.19@example.com", "9110000018", "Fictional demo restaurant. Vegetarian and non-vegetarian Healthy favourites in Aundh.", "Aundh Main Road", "Aundh", 18.505, 73.836, new String[][] {
            {"Quinoa Salad", "VEG", "130", "Healthy", "Quinoa Salad, freshly prepared in our Healthy kitchen."},
            {"Chickpea Bowl", "VEG", "155", "Healthy", "Chickpea Bowl, freshly prepared in our Healthy kitchen."},
            {"Paneer Protein Bowl", "VEG", "180", "Healthy", "Paneer Protein Bowl, freshly prepared in our Healthy kitchen."},
            {"Roasted Veg Wrap", "VEG", "205", "Healthy", "Roasted Veg Wrap, freshly prepared in our Healthy kitchen."},
            {"Sprouts Salad", "VEG", "230", "Healthy", "Sprouts Salad, freshly prepared in our Healthy kitchen."},
            {"Brown Rice Bowl", "VEG", "255", "Healthy", "Brown Rice Bowl, freshly prepared in our Healthy kitchen."},
            {"Grilled Chicken Bowl", "NON_VEG", "280", "Healthy", "Grilled Chicken Bowl, freshly prepared in our Healthy kitchen."},
            {"Chicken Wrap", "NON_VEG", "305", "Healthy", "Chicken Wrap, freshly prepared in our Healthy kitchen."},
        });
        seedRestaurant("Chaat Corner - Aundh", "cravingo.partner.20@example.com", "9110000019", "Fictional demo restaurant. Vegetarian and non-vegetarian Street Food favourites in Aundh.", "Aundh Main Road", "Aundh", 18.505, 73.843, new String[][] {
            {"Pani Puri", "VEG", "140", "Street Food", "Pani Puri, freshly prepared in our Street Food kitchen."},
            {"Sev Puri", "VEG", "165", "Street Food", "Sev Puri, freshly prepared in our Street Food kitchen."},
            {"Bhel Puri", "VEG", "190", "Street Food", "Bhel Puri, freshly prepared in our Street Food kitchen."},
            {"Pav Bhaji", "VEG", "215", "Street Food", "Pav Bhaji, freshly prepared in our Street Food kitchen."},
            {"Dahi Puri", "VEG", "240", "Street Food", "Dahi Puri, freshly prepared in our Street Food kitchen."},
            {"Aloo Tikki", "VEG", "265", "Street Food", "Aloo Tikki, freshly prepared in our Street Food kitchen."},
            {"Egg Roll", "NON_VEG", "290", "Street Food", "Egg Roll, freshly prepared in our Street Food kitchen."},
            {"Chicken Roll", "NON_VEG", "315", "Street Food", "Chicken Roll, freshly prepared in our Street Food kitchen."},
        });
        seedRestaurant("Punjab Kitchen - Kothrud", "cravingo.partner.21@example.com", "9110000020", "Fictional demo restaurant. Pure vegetarian North Indian favourites in Kothrud.", "Kothrud Main Road", "Kothrud", 18.51, 73.78, new String[][] {
            {"Paneer Tikka", "VEG", "150", "North Indian", "Paneer Tikka, freshly prepared in our North Indian kitchen."},
            {"Dal Makhani", "VEG", "175", "North Indian", "Dal Makhani, freshly prepared in our North Indian kitchen."},
            {"Chole Masala", "VEG", "200", "North Indian", "Chole Masala, freshly prepared in our North Indian kitchen."},
            {"Jeera Rice", "VEG", "225", "North Indian", "Jeera Rice, freshly prepared in our North Indian kitchen."},
            {"Butter Naan", "VEG", "250", "North Indian", "Butter Naan, freshly prepared in our North Indian kitchen."},
            {"Veg Pulao", "VEG", "275", "North Indian", "Veg Pulao, freshly prepared in our North Indian kitchen."},
            {"Paneer Special", "VEG", "300", "North Indian", "Paneer Special, freshly prepared in our North Indian kitchen."},
            {"Veg Family Platter", "VEG", "325", "North Indian", "Veg Family Platter, freshly prepared in our North Indian kitchen."},
        });
        seedRestaurant("Dosa Garden - Kothrud", "cravingo.partner.22@example.com", "9110000021", "Fictional demo restaurant. Pure vegetarian South Indian favourites in Kothrud.", "Kothrud Main Road", "Kothrud", 18.51, 73.787, new String[][] {
            {"Masala Dosa", "VEG", "90", "South Indian", "Masala Dosa, freshly prepared in our South Indian kitchen."},
            {"Idli Sambar", "VEG", "115", "South Indian", "Idli Sambar, freshly prepared in our South Indian kitchen."},
            {"Medu Vada", "VEG", "140", "South Indian", "Medu Vada, freshly prepared in our South Indian kitchen."},
            {"Onion Uttapam", "VEG", "165", "South Indian", "Onion Uttapam, freshly prepared in our South Indian kitchen."},
            {"Lemon Rice", "VEG", "190", "South Indian", "Lemon Rice, freshly prepared in our South Indian kitchen."},
            {"Curd Rice", "VEG", "215", "South Indian", "Curd Rice, freshly prepared in our South Indian kitchen."},
            {"Paneer Special", "VEG", "240", "South Indian", "Paneer Special, freshly prepared in our South Indian kitchen."},
            {"Veg Family Platter", "VEG", "265", "South Indian", "Veg Family Platter, freshly prepared in our South Indian kitchen."},
        });
        seedRestaurant("Basil Oven - Kothrud", "cravingo.partner.23@example.com", "9110000022", "Fictional demo restaurant. Pure vegetarian Italian favourites in Kothrud.", "Kothrud Main Road", "Kothrud", 18.51, 73.794, new String[][] {
            {"Margherita Pizza", "VEG", "100", "Italian", "Margherita Pizza, freshly prepared in our Italian kitchen."},
            {"Pesto Pasta", "VEG", "125", "Italian", "Pesto Pasta, freshly prepared in our Italian kitchen."},
            {"Garlic Bread", "VEG", "150", "Italian", "Garlic Bread, freshly prepared in our Italian kitchen."},
            {"Mushroom Risotto", "VEG", "175", "Italian", "Mushroom Risotto, freshly prepared in our Italian kitchen."},
            {"Veg Lasagna", "VEG", "200", "Italian", "Veg Lasagna, freshly prepared in our Italian kitchen."},
            {"Arrabbiata Pasta", "VEG", "225", "Italian", "Arrabbiata Pasta, freshly prepared in our Italian kitchen."},
            {"Paneer Special", "VEG", "250", "Italian", "Paneer Special, freshly prepared in our Italian kitchen."},
            {"Veg Family Platter", "VEG", "275", "Italian", "Veg Family Platter, freshly prepared in our Italian kitchen."},
        });
        seedRestaurant("Wok House - Kothrud", "cravingo.partner.24@example.com", "9110000023", "Fictional demo restaurant. Pure vegetarian Chinese favourites in Kothrud.", "Kothrud Main Road", "Kothrud", 18.51, 73.801, new String[][] {
            {"Veg Noodles", "VEG", "110", "Chinese", "Veg Noodles, freshly prepared in our Chinese kitchen."},
            {"Veg Fried Rice", "VEG", "135", "Chinese", "Veg Fried Rice, freshly prepared in our Chinese kitchen."},
            {"Veg Manchurian", "VEG", "160", "Chinese", "Veg Manchurian, freshly prepared in our Chinese kitchen."},
            {"Spring Rolls", "VEG", "185", "Chinese", "Spring Rolls, freshly prepared in our Chinese kitchen."},
            {"Chilli Paneer", "VEG", "210", "Chinese", "Chilli Paneer, freshly prepared in our Chinese kitchen."},
            {"Schezwan Rice", "VEG", "235", "Chinese", "Schezwan Rice, freshly prepared in our Chinese kitchen."},
            {"Paneer Special", "VEG", "260", "Chinese", "Paneer Special, freshly prepared in our Chinese kitchen."},
            {"Veg Family Platter", "VEG", "285", "Chinese", "Veg Family Platter, freshly prepared in our Chinese kitchen."},
        });
        seedRestaurant("Marathi Rasoi - Kothrud", "cravingo.partner.25@example.com", "9110000024", "Fictional demo restaurant. Pure vegetarian Maharashtrian favourites in Kothrud.", "Kothrud Main Road", "Kothrud", 18.51, 73.808, new String[][] {
            {"Misal Pav", "VEG", "120", "Maharashtrian", "Misal Pav, freshly prepared in our Maharashtrian kitchen."},
            {"Vada Pav", "VEG", "145", "Maharashtrian", "Vada Pav, freshly prepared in our Maharashtrian kitchen."},
            {"Kanda Poha", "VEG", "170", "Maharashtrian", "Kanda Poha, freshly prepared in our Maharashtrian kitchen."},
            {"Sabudana Khichdi", "VEG", "195", "Maharashtrian", "Sabudana Khichdi, freshly prepared in our Maharashtrian kitchen."},
            {"Pithla Bhakri", "VEG", "220", "Maharashtrian", "Pithla Bhakri, freshly prepared in our Maharashtrian kitchen."},
            {"Veg Thali", "VEG", "245", "Maharashtrian", "Veg Thali, freshly prepared in our Maharashtrian kitchen."},
            {"Paneer Special", "VEG", "270", "Maharashtrian", "Paneer Special, freshly prepared in our Maharashtrian kitchen."},
            {"Veg Family Platter", "VEG", "295", "Maharashtrian", "Veg Family Platter, freshly prepared in our Maharashtrian kitchen."},
        });
        seedRestaurant("Burger Studio - Kothrud", "cravingo.partner.26@example.com", "9110000025", "Fictional demo restaurant. Pure vegetarian American favourites in Kothrud.", "Kothrud Main Road", "Kothrud", 18.51, 73.815, new String[][] {
            {"Veg Burger", "VEG", "130", "American", "Veg Burger, freshly prepared in our American kitchen."},
            {"Paneer Burger", "VEG", "155", "American", "Paneer Burger, freshly prepared in our American kitchen."},
            {"French Fries", "VEG", "180", "American", "French Fries, freshly prepared in our American kitchen."},
            {"Onion Rings", "VEG", "205", "American", "Onion Rings, freshly prepared in our American kitchen."},
            {"Mac and Cheese", "VEG", "230", "American", "Mac and Cheese, freshly prepared in our American kitchen."},
            {"Corn Burger", "VEG", "255", "American", "Corn Burger, freshly prepared in our American kitchen."},
            {"Paneer Special", "VEG", "280", "American", "Paneer Special, freshly prepared in our American kitchen."},
            {"Veg Family Platter", "VEG", "305", "American", "Veg Family Platter, freshly prepared in our American kitchen."},
        });
        seedRestaurant("Dum Kitchen - Kothrud", "cravingo.partner.27@example.com", "9110000026", "Fictional demo restaurant. Pure vegetarian Indian favourites in Kothrud.", "Kothrud Main Road", "Kothrud", 18.51, 73.822, new String[][] {
            {"Veg Biryani", "VEG", "140", "Indian", "Veg Biryani, freshly prepared in our Indian kitchen."},
            {"Paneer Biryani", "VEG", "165", "Indian", "Paneer Biryani, freshly prepared in our Indian kitchen."},
            {"Dal Khichdi", "VEG", "190", "Indian", "Dal Khichdi, freshly prepared in our Indian kitchen."},
            {"Veg Kebab", "VEG", "215", "Indian", "Veg Kebab, freshly prepared in our Indian kitchen."},
            {"Raita", "VEG", "240", "Indian", "Raita, freshly prepared in our Indian kitchen."},
            {"Jeera Aloo", "VEG", "265", "Indian", "Jeera Aloo, freshly prepared in our Indian kitchen."},
            {"Paneer Special", "VEG", "290", "Indian", "Paneer Special, freshly prepared in our Indian kitchen."},
            {"Veg Family Platter", "VEG", "315", "Indian", "Veg Family Platter, freshly prepared in our Indian kitchen."},
        });
        seedRestaurant("Taco Table - Kothrud", "cravingo.partner.28@example.com", "9110000027", "Fictional demo restaurant. Pure vegetarian Mexican favourites in Kothrud.", "Kothrud Main Road", "Kothrud", 18.51, 73.82900000000001, new String[][] {
            {"Bean Tacos", "VEG", "150", "Mexican", "Bean Tacos, freshly prepared in our Mexican kitchen."},
            {"Veg Burrito", "VEG", "175", "Mexican", "Veg Burrito, freshly prepared in our Mexican kitchen."},
            {"Cheese Quesadilla", "VEG", "200", "Mexican", "Cheese Quesadilla, freshly prepared in our Mexican kitchen."},
            {"Loaded Nachos", "VEG", "225", "Mexican", "Loaded Nachos, freshly prepared in our Mexican kitchen."},
            {"Mexican Rice", "VEG", "250", "Mexican", "Mexican Rice, freshly prepared in our Mexican kitchen."},
            {"Corn Salad", "VEG", "275", "Mexican", "Corn Salad, freshly prepared in our Mexican kitchen."},
            {"Paneer Special", "VEG", "300", "Mexican", "Paneer Special, freshly prepared in our Mexican kitchen."},
            {"Veg Family Platter", "VEG", "325", "Mexican", "Veg Family Platter, freshly prepared in our Mexican kitchen."},
        });
        seedRestaurant("Green Bowl - Kothrud", "cravingo.partner.29@example.com", "9110000028", "Fictional demo restaurant. Pure vegetarian Healthy favourites in Kothrud.", "Kothrud Main Road", "Kothrud", 18.51, 73.836, new String[][] {
            {"Quinoa Salad", "VEG", "90", "Healthy", "Quinoa Salad, freshly prepared in our Healthy kitchen."},
            {"Chickpea Bowl", "VEG", "115", "Healthy", "Chickpea Bowl, freshly prepared in our Healthy kitchen."},
            {"Paneer Protein Bowl", "VEG", "140", "Healthy", "Paneer Protein Bowl, freshly prepared in our Healthy kitchen."},
            {"Roasted Veg Wrap", "VEG", "165", "Healthy", "Roasted Veg Wrap, freshly prepared in our Healthy kitchen."},
            {"Sprouts Salad", "VEG", "190", "Healthy", "Sprouts Salad, freshly prepared in our Healthy kitchen."},
            {"Brown Rice Bowl", "VEG", "215", "Healthy", "Brown Rice Bowl, freshly prepared in our Healthy kitchen."},
            {"Paneer Special", "VEG", "240", "Healthy", "Paneer Special, freshly prepared in our Healthy kitchen."},
            {"Veg Family Platter", "VEG", "265", "Healthy", "Veg Family Platter, freshly prepared in our Healthy kitchen."},
        });
        seedRestaurant("Chaat Corner - Kothrud", "cravingo.partner.30@example.com", "9110000029", "Fictional demo restaurant. Pure vegetarian Street Food favourites in Kothrud.", "Kothrud Main Road", "Kothrud", 18.51, 73.843, new String[][] {
            {"Pani Puri", "VEG", "100", "Street Food", "Pani Puri, freshly prepared in our Street Food kitchen."},
            {"Sev Puri", "VEG", "125", "Street Food", "Sev Puri, freshly prepared in our Street Food kitchen."},
            {"Bhel Puri", "VEG", "150", "Street Food", "Bhel Puri, freshly prepared in our Street Food kitchen."},
            {"Pav Bhaji", "VEG", "175", "Street Food", "Pav Bhaji, freshly prepared in our Street Food kitchen."},
            {"Dahi Puri", "VEG", "200", "Street Food", "Dahi Puri, freshly prepared in our Street Food kitchen."},
            {"Aloo Tikki", "VEG", "225", "Street Food", "Aloo Tikki, freshly prepared in our Street Food kitchen."},
            {"Paneer Special", "VEG", "250", "Street Food", "Paneer Special, freshly prepared in our Street Food kitchen."},
            {"Veg Family Platter", "VEG", "275", "Street Food", "Veg Family Platter, freshly prepared in our Street Food kitchen."},
        });
        seedRestaurant("Punjab Kitchen - Viman Nagar", "cravingo.partner.31@example.com", "9110000030", "Fictional demo restaurant. Vegetarian and non-vegetarian North Indian favourites in Viman Nagar.", "Viman Nagar Main Road", "Viman Nagar", 18.515, 73.78, new String[][] {
            {"Paneer Tikka", "VEG", "110", "North Indian", "Paneer Tikka, freshly prepared in our North Indian kitchen."},
            {"Dal Makhani", "VEG", "135", "North Indian", "Dal Makhani, freshly prepared in our North Indian kitchen."},
            {"Chole Masala", "VEG", "160", "North Indian", "Chole Masala, freshly prepared in our North Indian kitchen."},
            {"Jeera Rice", "VEG", "185", "North Indian", "Jeera Rice, freshly prepared in our North Indian kitchen."},
            {"Butter Naan", "VEG", "210", "North Indian", "Butter Naan, freshly prepared in our North Indian kitchen."},
            {"Veg Pulao", "VEG", "235", "North Indian", "Veg Pulao, freshly prepared in our North Indian kitchen."},
            {"Chicken Curry", "NON_VEG", "260", "North Indian", "Chicken Curry, freshly prepared in our North Indian kitchen."},
            {"Chicken Tikka", "NON_VEG", "285", "North Indian", "Chicken Tikka, freshly prepared in our North Indian kitchen."},
        });
        seedRestaurant("Dosa Garden - Viman Nagar", "cravingo.partner.32@example.com", "9110000031", "Fictional demo restaurant. Vegetarian and non-vegetarian South Indian favourites in Viman Nagar.", "Viman Nagar Main Road", "Viman Nagar", 18.515, 73.787, new String[][] {
            {"Masala Dosa", "VEG", "120", "South Indian", "Masala Dosa, freshly prepared in our South Indian kitchen."},
            {"Idli Sambar", "VEG", "145", "South Indian", "Idli Sambar, freshly prepared in our South Indian kitchen."},
            {"Medu Vada", "VEG", "170", "South Indian", "Medu Vada, freshly prepared in our South Indian kitchen."},
            {"Onion Uttapam", "VEG", "195", "South Indian", "Onion Uttapam, freshly prepared in our South Indian kitchen."},
            {"Lemon Rice", "VEG", "220", "South Indian", "Lemon Rice, freshly prepared in our South Indian kitchen."},
            {"Curd Rice", "VEG", "245", "South Indian", "Curd Rice, freshly prepared in our South Indian kitchen."},
            {"Chicken Chettinad", "NON_VEG", "270", "South Indian", "Chicken Chettinad, freshly prepared in our South Indian kitchen."},
            {"Egg Dosa", "NON_VEG", "295", "South Indian", "Egg Dosa, freshly prepared in our South Indian kitchen."},
        });
        seedRestaurant("Basil Oven - Viman Nagar", "cravingo.partner.33@example.com", "9110000032", "Fictional demo restaurant. Vegetarian and non-vegetarian Italian favourites in Viman Nagar.", "Viman Nagar Main Road", "Viman Nagar", 18.515, 73.794, new String[][] {
            {"Margherita Pizza", "VEG", "130", "Italian", "Margherita Pizza, freshly prepared in our Italian kitchen."},
            {"Pesto Pasta", "VEG", "155", "Italian", "Pesto Pasta, freshly prepared in our Italian kitchen."},
            {"Garlic Bread", "VEG", "180", "Italian", "Garlic Bread, freshly prepared in our Italian kitchen."},
            {"Mushroom Risotto", "VEG", "205", "Italian", "Mushroom Risotto, freshly prepared in our Italian kitchen."},
            {"Veg Lasagna", "VEG", "230", "Italian", "Veg Lasagna, freshly prepared in our Italian kitchen."},
            {"Arrabbiata Pasta", "VEG", "255", "Italian", "Arrabbiata Pasta, freshly prepared in our Italian kitchen."},
            {"Chicken Pizza", "NON_VEG", "280", "Italian", "Chicken Pizza, freshly prepared in our Italian kitchen."},
            {"Chicken Alfredo", "NON_VEG", "305", "Italian", "Chicken Alfredo, freshly prepared in our Italian kitchen."},
        });
        seedRestaurant("Wok House - Viman Nagar", "cravingo.partner.34@example.com", "9110000033", "Fictional demo restaurant. Vegetarian and non-vegetarian Chinese favourites in Viman Nagar.", "Viman Nagar Main Road", "Viman Nagar", 18.515, 73.801, new String[][] {
            {"Veg Noodles", "VEG", "140", "Chinese", "Veg Noodles, freshly prepared in our Chinese kitchen."},
            {"Veg Fried Rice", "VEG", "165", "Chinese", "Veg Fried Rice, freshly prepared in our Chinese kitchen."},
            {"Veg Manchurian", "VEG", "190", "Chinese", "Veg Manchurian, freshly prepared in our Chinese kitchen."},
            {"Spring Rolls", "VEG", "215", "Chinese", "Spring Rolls, freshly prepared in our Chinese kitchen."},
            {"Chilli Paneer", "VEG", "240", "Chinese", "Chilli Paneer, freshly prepared in our Chinese kitchen."},
            {"Schezwan Rice", "VEG", "265", "Chinese", "Schezwan Rice, freshly prepared in our Chinese kitchen."},
            {"Chilli Chicken", "NON_VEG", "290", "Chinese", "Chilli Chicken, freshly prepared in our Chinese kitchen."},
            {"Chicken Noodles", "NON_VEG", "315", "Chinese", "Chicken Noodles, freshly prepared in our Chinese kitchen."},
        });
        seedRestaurant("Marathi Rasoi - Viman Nagar", "cravingo.partner.35@example.com", "9110000034", "Fictional demo restaurant. Vegetarian and non-vegetarian Maharashtrian favourites in Viman Nagar.", "Viman Nagar Main Road", "Viman Nagar", 18.515, 73.808, new String[][] {
            {"Misal Pav", "VEG", "150", "Maharashtrian", "Misal Pav, freshly prepared in our Maharashtrian kitchen."},
            {"Vada Pav", "VEG", "175", "Maharashtrian", "Vada Pav, freshly prepared in our Maharashtrian kitchen."},
            {"Kanda Poha", "VEG", "200", "Maharashtrian", "Kanda Poha, freshly prepared in our Maharashtrian kitchen."},
            {"Sabudana Khichdi", "VEG", "225", "Maharashtrian", "Sabudana Khichdi, freshly prepared in our Maharashtrian kitchen."},
            {"Pithla Bhakri", "VEG", "250", "Maharashtrian", "Pithla Bhakri, freshly prepared in our Maharashtrian kitchen."},
            {"Veg Thali", "VEG", "275", "Maharashtrian", "Veg Thali, freshly prepared in our Maharashtrian kitchen."},
            {"Chicken Kolhapuri", "NON_VEG", "300", "Maharashtrian", "Chicken Kolhapuri, freshly prepared in our Maharashtrian kitchen."},
            {"Mutton Thali", "NON_VEG", "325", "Maharashtrian", "Mutton Thali, freshly prepared in our Maharashtrian kitchen."},
        });
        seedRestaurant("Burger Studio - Viman Nagar", "cravingo.partner.36@example.com", "9110000035", "Fictional demo restaurant. Vegetarian and non-vegetarian American favourites in Viman Nagar.", "Viman Nagar Main Road", "Viman Nagar", 18.515, 73.815, new String[][] {
            {"Veg Burger", "VEG", "90", "American", "Veg Burger, freshly prepared in our American kitchen."},
            {"Paneer Burger", "VEG", "115", "American", "Paneer Burger, freshly prepared in our American kitchen."},
            {"French Fries", "VEG", "140", "American", "French Fries, freshly prepared in our American kitchen."},
            {"Onion Rings", "VEG", "165", "American", "Onion Rings, freshly prepared in our American kitchen."},
            {"Mac and Cheese", "VEG", "190", "American", "Mac and Cheese, freshly prepared in our American kitchen."},
            {"Corn Burger", "VEG", "215", "American", "Corn Burger, freshly prepared in our American kitchen."},
            {"Chicken Burger", "NON_VEG", "240", "American", "Chicken Burger, freshly prepared in our American kitchen."},
            {"Chicken Wings", "NON_VEG", "265", "American", "Chicken Wings, freshly prepared in our American kitchen."},
        });
        seedRestaurant("Dum Kitchen - Viman Nagar", "cravingo.partner.37@example.com", "9110000036", "Fictional demo restaurant. Vegetarian and non-vegetarian Indian favourites in Viman Nagar.", "Viman Nagar Main Road", "Viman Nagar", 18.515, 73.822, new String[][] {
            {"Veg Biryani", "VEG", "100", "Indian", "Veg Biryani, freshly prepared in our Indian kitchen."},
            {"Paneer Biryani", "VEG", "125", "Indian", "Paneer Biryani, freshly prepared in our Indian kitchen."},
            {"Dal Khichdi", "VEG", "150", "Indian", "Dal Khichdi, freshly prepared in our Indian kitchen."},
            {"Veg Kebab", "VEG", "175", "Indian", "Veg Kebab, freshly prepared in our Indian kitchen."},
            {"Raita", "VEG", "200", "Indian", "Raita, freshly prepared in our Indian kitchen."},
            {"Jeera Aloo", "VEG", "225", "Indian", "Jeera Aloo, freshly prepared in our Indian kitchen."},
            {"Chicken Biryani", "NON_VEG", "250", "Indian", "Chicken Biryani, freshly prepared in our Indian kitchen."},
            {"Mutton Biryani", "NON_VEG", "275", "Indian", "Mutton Biryani, freshly prepared in our Indian kitchen."},
        });
        seedRestaurant("Taco Table - Viman Nagar", "cravingo.partner.38@example.com", "9110000037", "Fictional demo restaurant. Vegetarian and non-vegetarian Mexican favourites in Viman Nagar.", "Viman Nagar Main Road", "Viman Nagar", 18.515, 73.82900000000001, new String[][] {
            {"Bean Tacos", "VEG", "110", "Mexican", "Bean Tacos, freshly prepared in our Mexican kitchen."},
            {"Veg Burrito", "VEG", "135", "Mexican", "Veg Burrito, freshly prepared in our Mexican kitchen."},
            {"Cheese Quesadilla", "VEG", "160", "Mexican", "Cheese Quesadilla, freshly prepared in our Mexican kitchen."},
            {"Loaded Nachos", "VEG", "185", "Mexican", "Loaded Nachos, freshly prepared in our Mexican kitchen."},
            {"Mexican Rice", "VEG", "210", "Mexican", "Mexican Rice, freshly prepared in our Mexican kitchen."},
            {"Corn Salad", "VEG", "235", "Mexican", "Corn Salad, freshly prepared in our Mexican kitchen."},
            {"Chicken Tacos", "NON_VEG", "260", "Mexican", "Chicken Tacos, freshly prepared in our Mexican kitchen."},
            {"Chicken Burrito", "NON_VEG", "285", "Mexican", "Chicken Burrito, freshly prepared in our Mexican kitchen."},
        });
        seedRestaurant("Green Bowl - Viman Nagar", "cravingo.partner.39@example.com", "9110000038", "Fictional demo restaurant. Vegetarian and non-vegetarian Healthy favourites in Viman Nagar.", "Viman Nagar Main Road", "Viman Nagar", 18.515, 73.836, new String[][] {
            {"Quinoa Salad", "VEG", "120", "Healthy", "Quinoa Salad, freshly prepared in our Healthy kitchen."},
            {"Chickpea Bowl", "VEG", "145", "Healthy", "Chickpea Bowl, freshly prepared in our Healthy kitchen."},
            {"Paneer Protein Bowl", "VEG", "170", "Healthy", "Paneer Protein Bowl, freshly prepared in our Healthy kitchen."},
            {"Roasted Veg Wrap", "VEG", "195", "Healthy", "Roasted Veg Wrap, freshly prepared in our Healthy kitchen."},
            {"Sprouts Salad", "VEG", "220", "Healthy", "Sprouts Salad, freshly prepared in our Healthy kitchen."},
            {"Brown Rice Bowl", "VEG", "245", "Healthy", "Brown Rice Bowl, freshly prepared in our Healthy kitchen."},
            {"Grilled Chicken Bowl", "NON_VEG", "270", "Healthy", "Grilled Chicken Bowl, freshly prepared in our Healthy kitchen."},
            {"Chicken Wrap", "NON_VEG", "295", "Healthy", "Chicken Wrap, freshly prepared in our Healthy kitchen."},
        });
        seedRestaurant("Chaat Corner - Viman Nagar", "cravingo.partner.40@example.com", "9110000039", "Fictional demo restaurant. Vegetarian and non-vegetarian Street Food favourites in Viman Nagar.", "Viman Nagar Main Road", "Viman Nagar", 18.515, 73.843, new String[][] {
            {"Pani Puri", "VEG", "130", "Street Food", "Pani Puri, freshly prepared in our Street Food kitchen."},
            {"Sev Puri", "VEG", "155", "Street Food", "Sev Puri, freshly prepared in our Street Food kitchen."},
            {"Bhel Puri", "VEG", "180", "Street Food", "Bhel Puri, freshly prepared in our Street Food kitchen."},
            {"Pav Bhaji", "VEG", "205", "Street Food", "Pav Bhaji, freshly prepared in our Street Food kitchen."},
            {"Dahi Puri", "VEG", "230", "Street Food", "Dahi Puri, freshly prepared in our Street Food kitchen."},
            {"Aloo Tikki", "VEG", "255", "Street Food", "Aloo Tikki, freshly prepared in our Street Food kitchen."},
            {"Egg Roll", "NON_VEG", "280", "Street Food", "Egg Roll, freshly prepared in our Street Food kitchen."},
            {"Chicken Roll", "NON_VEG", "305", "Street Food", "Chicken Roll, freshly prepared in our Street Food kitchen."},
        });
        seedRestaurant("Punjab Kitchen - Wakad", "cravingo.partner.41@example.com", "9110000040", "Fictional demo restaurant. Pure vegetarian North Indian favourites in Wakad.", "Wakad Main Road", "Wakad", 18.52, 73.78, new String[][] {
            {"Paneer Tikka", "VEG", "140", "North Indian", "Paneer Tikka, freshly prepared in our North Indian kitchen."},
            {"Dal Makhani", "VEG", "165", "North Indian", "Dal Makhani, freshly prepared in our North Indian kitchen."},
            {"Chole Masala", "VEG", "190", "North Indian", "Chole Masala, freshly prepared in our North Indian kitchen."},
            {"Jeera Rice", "VEG", "215", "North Indian", "Jeera Rice, freshly prepared in our North Indian kitchen."},
            {"Butter Naan", "VEG", "240", "North Indian", "Butter Naan, freshly prepared in our North Indian kitchen."},
            {"Veg Pulao", "VEG", "265", "North Indian", "Veg Pulao, freshly prepared in our North Indian kitchen."},
            {"Paneer Special", "VEG", "290", "North Indian", "Paneer Special, freshly prepared in our North Indian kitchen."},
            {"Veg Family Platter", "VEG", "315", "North Indian", "Veg Family Platter, freshly prepared in our North Indian kitchen."},
        });
        seedRestaurant("Dosa Garden - Wakad", "cravingo.partner.42@example.com", "9110000041", "Fictional demo restaurant. Pure vegetarian South Indian favourites in Wakad.", "Wakad Main Road", "Wakad", 18.52, 73.787, new String[][] {
            {"Masala Dosa", "VEG", "150", "South Indian", "Masala Dosa, freshly prepared in our South Indian kitchen."},
            {"Idli Sambar", "VEG", "175", "South Indian", "Idli Sambar, freshly prepared in our South Indian kitchen."},
            {"Medu Vada", "VEG", "200", "South Indian", "Medu Vada, freshly prepared in our South Indian kitchen."},
            {"Onion Uttapam", "VEG", "225", "South Indian", "Onion Uttapam, freshly prepared in our South Indian kitchen."},
            {"Lemon Rice", "VEG", "250", "South Indian", "Lemon Rice, freshly prepared in our South Indian kitchen."},
            {"Curd Rice", "VEG", "275", "South Indian", "Curd Rice, freshly prepared in our South Indian kitchen."},
            {"Paneer Special", "VEG", "300", "South Indian", "Paneer Special, freshly prepared in our South Indian kitchen."},
            {"Veg Family Platter", "VEG", "325", "South Indian", "Veg Family Platter, freshly prepared in our South Indian kitchen."},
        });
        seedRestaurant("Basil Oven - Wakad", "cravingo.partner.43@example.com", "9110000042", "Fictional demo restaurant. Pure vegetarian Italian favourites in Wakad.", "Wakad Main Road", "Wakad", 18.52, 73.794, new String[][] {
            {"Margherita Pizza", "VEG", "90", "Italian", "Margherita Pizza, freshly prepared in our Italian kitchen."},
            {"Pesto Pasta", "VEG", "115", "Italian", "Pesto Pasta, freshly prepared in our Italian kitchen."},
            {"Garlic Bread", "VEG", "140", "Italian", "Garlic Bread, freshly prepared in our Italian kitchen."},
            {"Mushroom Risotto", "VEG", "165", "Italian", "Mushroom Risotto, freshly prepared in our Italian kitchen."},
            {"Veg Lasagna", "VEG", "190", "Italian", "Veg Lasagna, freshly prepared in our Italian kitchen."},
            {"Arrabbiata Pasta", "VEG", "215", "Italian", "Arrabbiata Pasta, freshly prepared in our Italian kitchen."},
            {"Paneer Special", "VEG", "240", "Italian", "Paneer Special, freshly prepared in our Italian kitchen."},
            {"Veg Family Platter", "VEG", "265", "Italian", "Veg Family Platter, freshly prepared in our Italian kitchen."},
        });
        seedRestaurant("Wok House - Wakad", "cravingo.partner.44@example.com", "9110000043", "Fictional demo restaurant. Pure vegetarian Chinese favourites in Wakad.", "Wakad Main Road", "Wakad", 18.52, 73.801, new String[][] {
            {"Veg Noodles", "VEG", "100", "Chinese", "Veg Noodles, freshly prepared in our Chinese kitchen."},
            {"Veg Fried Rice", "VEG", "125", "Chinese", "Veg Fried Rice, freshly prepared in our Chinese kitchen."},
            {"Veg Manchurian", "VEG", "150", "Chinese", "Veg Manchurian, freshly prepared in our Chinese kitchen."},
            {"Spring Rolls", "VEG", "175", "Chinese", "Spring Rolls, freshly prepared in our Chinese kitchen."},
            {"Chilli Paneer", "VEG", "200", "Chinese", "Chilli Paneer, freshly prepared in our Chinese kitchen."},
            {"Schezwan Rice", "VEG", "225", "Chinese", "Schezwan Rice, freshly prepared in our Chinese kitchen."},
            {"Paneer Special", "VEG", "250", "Chinese", "Paneer Special, freshly prepared in our Chinese kitchen."},
            {"Veg Family Platter", "VEG", "275", "Chinese", "Veg Family Platter, freshly prepared in our Chinese kitchen."},
        });
        seedRestaurant("Marathi Rasoi - Wakad", "cravingo.partner.45@example.com", "9110000044", "Fictional demo restaurant. Pure vegetarian Maharashtrian favourites in Wakad.", "Wakad Main Road", "Wakad", 18.52, 73.808, new String[][] {
            {"Misal Pav", "VEG", "110", "Maharashtrian", "Misal Pav, freshly prepared in our Maharashtrian kitchen."},
            {"Vada Pav", "VEG", "135", "Maharashtrian", "Vada Pav, freshly prepared in our Maharashtrian kitchen."},
            {"Kanda Poha", "VEG", "160", "Maharashtrian", "Kanda Poha, freshly prepared in our Maharashtrian kitchen."},
            {"Sabudana Khichdi", "VEG", "185", "Maharashtrian", "Sabudana Khichdi, freshly prepared in our Maharashtrian kitchen."},
            {"Pithla Bhakri", "VEG", "210", "Maharashtrian", "Pithla Bhakri, freshly prepared in our Maharashtrian kitchen."},
            {"Veg Thali", "VEG", "235", "Maharashtrian", "Veg Thali, freshly prepared in our Maharashtrian kitchen."},
            {"Paneer Special", "VEG", "260", "Maharashtrian", "Paneer Special, freshly prepared in our Maharashtrian kitchen."},
            {"Veg Family Platter", "VEG", "285", "Maharashtrian", "Veg Family Platter, freshly prepared in our Maharashtrian kitchen."},
        });
        seedRestaurant("Burger Studio - Wakad", "cravingo.partner.46@example.com", "9110000045", "Fictional demo restaurant. Pure vegetarian American favourites in Wakad.", "Wakad Main Road", "Wakad", 18.52, 73.815, new String[][] {
            {"Veg Burger", "VEG", "120", "American", "Veg Burger, freshly prepared in our American kitchen."},
            {"Paneer Burger", "VEG", "145", "American", "Paneer Burger, freshly prepared in our American kitchen."},
            {"French Fries", "VEG", "170", "American", "French Fries, freshly prepared in our American kitchen."},
            {"Onion Rings", "VEG", "195", "American", "Onion Rings, freshly prepared in our American kitchen."},
            {"Mac and Cheese", "VEG", "220", "American", "Mac and Cheese, freshly prepared in our American kitchen."},
            {"Corn Burger", "VEG", "245", "American", "Corn Burger, freshly prepared in our American kitchen."},
            {"Paneer Special", "VEG", "270", "American", "Paneer Special, freshly prepared in our American kitchen."},
            {"Veg Family Platter", "VEG", "295", "American", "Veg Family Platter, freshly prepared in our American kitchen."},
        });
        seedRestaurant("Dum Kitchen - Wakad", "cravingo.partner.47@example.com", "9110000046", "Fictional demo restaurant. Pure vegetarian Indian favourites in Wakad.", "Wakad Main Road", "Wakad", 18.52, 73.822, new String[][] {
            {"Veg Biryani", "VEG", "130", "Indian", "Veg Biryani, freshly prepared in our Indian kitchen."},
            {"Paneer Biryani", "VEG", "155", "Indian", "Paneer Biryani, freshly prepared in our Indian kitchen."},
            {"Dal Khichdi", "VEG", "180", "Indian", "Dal Khichdi, freshly prepared in our Indian kitchen."},
            {"Veg Kebab", "VEG", "205", "Indian", "Veg Kebab, freshly prepared in our Indian kitchen."},
            {"Raita", "VEG", "230", "Indian", "Raita, freshly prepared in our Indian kitchen."},
            {"Jeera Aloo", "VEG", "255", "Indian", "Jeera Aloo, freshly prepared in our Indian kitchen."},
            {"Paneer Special", "VEG", "280", "Indian", "Paneer Special, freshly prepared in our Indian kitchen."},
            {"Veg Family Platter", "VEG", "305", "Indian", "Veg Family Platter, freshly prepared in our Indian kitchen."},
        });
        seedRestaurant("Taco Table - Wakad", "cravingo.partner.48@example.com", "9110000047", "Fictional demo restaurant. Pure vegetarian Mexican favourites in Wakad.", "Wakad Main Road", "Wakad", 18.52, 73.82900000000001, new String[][] {
            {"Bean Tacos", "VEG", "140", "Mexican", "Bean Tacos, freshly prepared in our Mexican kitchen."},
            {"Veg Burrito", "VEG", "165", "Mexican", "Veg Burrito, freshly prepared in our Mexican kitchen."},
            {"Cheese Quesadilla", "VEG", "190", "Mexican", "Cheese Quesadilla, freshly prepared in our Mexican kitchen."},
            {"Loaded Nachos", "VEG", "215", "Mexican", "Loaded Nachos, freshly prepared in our Mexican kitchen."},
            {"Mexican Rice", "VEG", "240", "Mexican", "Mexican Rice, freshly prepared in our Mexican kitchen."},
            {"Corn Salad", "VEG", "265", "Mexican", "Corn Salad, freshly prepared in our Mexican kitchen."},
            {"Paneer Special", "VEG", "290", "Mexican", "Paneer Special, freshly prepared in our Mexican kitchen."},
            {"Veg Family Platter", "VEG", "315", "Mexican", "Veg Family Platter, freshly prepared in our Mexican kitchen."},
        });
        seedRestaurant("Green Bowl - Wakad", "cravingo.partner.49@example.com", "9110000048", "Fictional demo restaurant. Pure vegetarian Healthy favourites in Wakad.", "Wakad Main Road", "Wakad", 18.52, 73.836, new String[][] {
            {"Quinoa Salad", "VEG", "150", "Healthy", "Quinoa Salad, freshly prepared in our Healthy kitchen."},
            {"Chickpea Bowl", "VEG", "175", "Healthy", "Chickpea Bowl, freshly prepared in our Healthy kitchen."},
            {"Paneer Protein Bowl", "VEG", "200", "Healthy", "Paneer Protein Bowl, freshly prepared in our Healthy kitchen."},
            {"Roasted Veg Wrap", "VEG", "225", "Healthy", "Roasted Veg Wrap, freshly prepared in our Healthy kitchen."},
            {"Sprouts Salad", "VEG", "250", "Healthy", "Sprouts Salad, freshly prepared in our Healthy kitchen."},
            {"Brown Rice Bowl", "VEG", "275", "Healthy", "Brown Rice Bowl, freshly prepared in our Healthy kitchen."},
            {"Paneer Special", "VEG", "300", "Healthy", "Paneer Special, freshly prepared in our Healthy kitchen."},
            {"Veg Family Platter", "VEG", "325", "Healthy", "Veg Family Platter, freshly prepared in our Healthy kitchen."},
        });
        seedRestaurant("Chaat Corner - Wakad", "cravingo.partner.50@example.com", "9110000049", "Fictional demo restaurant. Pure vegetarian Street Food favourites in Wakad.", "Wakad Main Road", "Wakad", 18.52, 73.843, new String[][] {
            {"Pani Puri", "VEG", "90", "Street Food", "Pani Puri, freshly prepared in our Street Food kitchen."},
            {"Sev Puri", "VEG", "115", "Street Food", "Sev Puri, freshly prepared in our Street Food kitchen."},
            {"Bhel Puri", "VEG", "140", "Street Food", "Bhel Puri, freshly prepared in our Street Food kitchen."},
            {"Pav Bhaji", "VEG", "165", "Street Food", "Pav Bhaji, freshly prepared in our Street Food kitchen."},
            {"Dahi Puri", "VEG", "190", "Street Food", "Dahi Puri, freshly prepared in our Street Food kitchen."},
            {"Aloo Tikki", "VEG", "215", "Street Food", "Aloo Tikki, freshly prepared in our Street Food kitchen."},
            {"Paneer Special", "VEG", "240", "Street Food", "Paneer Special, freshly prepared in our Street Food kitchen."},
            {"Veg Family Platter", "VEG", "265", "Street Food", "Veg Family Platter, freshly prepared in our Street Food kitchen."},
        });
        seedRestaurant("Punjab Kitchen - Hadapsar", "cravingo.partner.51@example.com", "9110000050", "Fictional demo restaurant. Vegetarian and non-vegetarian North Indian favourites in Hadapsar.", "Hadapsar Main Road", "Hadapsar", 18.525, 73.78, new String[][] {
            {"Paneer Tikka", "VEG", "100", "North Indian", "Paneer Tikka, freshly prepared in our North Indian kitchen."},
            {"Dal Makhani", "VEG", "125", "North Indian", "Dal Makhani, freshly prepared in our North Indian kitchen."},
            {"Chole Masala", "VEG", "150", "North Indian", "Chole Masala, freshly prepared in our North Indian kitchen."},
            {"Jeera Rice", "VEG", "175", "North Indian", "Jeera Rice, freshly prepared in our North Indian kitchen."},
            {"Butter Naan", "VEG", "200", "North Indian", "Butter Naan, freshly prepared in our North Indian kitchen."},
            {"Veg Pulao", "VEG", "225", "North Indian", "Veg Pulao, freshly prepared in our North Indian kitchen."},
            {"Chicken Curry", "NON_VEG", "250", "North Indian", "Chicken Curry, freshly prepared in our North Indian kitchen."},
            {"Chicken Tikka", "NON_VEG", "275", "North Indian", "Chicken Tikka, freshly prepared in our North Indian kitchen."},
        });
        seedRestaurant("Dosa Garden - Hadapsar", "cravingo.partner.52@example.com", "9110000051", "Fictional demo restaurant. Vegetarian and non-vegetarian South Indian favourites in Hadapsar.", "Hadapsar Main Road", "Hadapsar", 18.525, 73.787, new String[][] {
            {"Masala Dosa", "VEG", "110", "South Indian", "Masala Dosa, freshly prepared in our South Indian kitchen."},
            {"Idli Sambar", "VEG", "135", "South Indian", "Idli Sambar, freshly prepared in our South Indian kitchen."},
            {"Medu Vada", "VEG", "160", "South Indian", "Medu Vada, freshly prepared in our South Indian kitchen."},
            {"Onion Uttapam", "VEG", "185", "South Indian", "Onion Uttapam, freshly prepared in our South Indian kitchen."},
            {"Lemon Rice", "VEG", "210", "South Indian", "Lemon Rice, freshly prepared in our South Indian kitchen."},
            {"Curd Rice", "VEG", "235", "South Indian", "Curd Rice, freshly prepared in our South Indian kitchen."},
            {"Chicken Chettinad", "NON_VEG", "260", "South Indian", "Chicken Chettinad, freshly prepared in our South Indian kitchen."},
            {"Egg Dosa", "NON_VEG", "285", "South Indian", "Egg Dosa, freshly prepared in our South Indian kitchen."},
        });
        seedRestaurant("Basil Oven - Hadapsar", "cravingo.partner.53@example.com", "9110000052", "Fictional demo restaurant. Vegetarian and non-vegetarian Italian favourites in Hadapsar.", "Hadapsar Main Road", "Hadapsar", 18.525, 73.794, new String[][] {
            {"Margherita Pizza", "VEG", "120", "Italian", "Margherita Pizza, freshly prepared in our Italian kitchen."},
            {"Pesto Pasta", "VEG", "145", "Italian", "Pesto Pasta, freshly prepared in our Italian kitchen."},
            {"Garlic Bread", "VEG", "170", "Italian", "Garlic Bread, freshly prepared in our Italian kitchen."},
            {"Mushroom Risotto", "VEG", "195", "Italian", "Mushroom Risotto, freshly prepared in our Italian kitchen."},
            {"Veg Lasagna", "VEG", "220", "Italian", "Veg Lasagna, freshly prepared in our Italian kitchen."},
            {"Arrabbiata Pasta", "VEG", "245", "Italian", "Arrabbiata Pasta, freshly prepared in our Italian kitchen."},
            {"Chicken Pizza", "NON_VEG", "270", "Italian", "Chicken Pizza, freshly prepared in our Italian kitchen."},
            {"Chicken Alfredo", "NON_VEG", "295", "Italian", "Chicken Alfredo, freshly prepared in our Italian kitchen."},
        });
        seedRestaurant("Wok House - Hadapsar", "cravingo.partner.54@example.com", "9110000053", "Fictional demo restaurant. Vegetarian and non-vegetarian Chinese favourites in Hadapsar.", "Hadapsar Main Road", "Hadapsar", 18.525, 73.801, new String[][] {
            {"Veg Noodles", "VEG", "130", "Chinese", "Veg Noodles, freshly prepared in our Chinese kitchen."},
            {"Veg Fried Rice", "VEG", "155", "Chinese", "Veg Fried Rice, freshly prepared in our Chinese kitchen."},
            {"Veg Manchurian", "VEG", "180", "Chinese", "Veg Manchurian, freshly prepared in our Chinese kitchen."},
            {"Spring Rolls", "VEG", "205", "Chinese", "Spring Rolls, freshly prepared in our Chinese kitchen."},
            {"Chilli Paneer", "VEG", "230", "Chinese", "Chilli Paneer, freshly prepared in our Chinese kitchen."},
            {"Schezwan Rice", "VEG", "255", "Chinese", "Schezwan Rice, freshly prepared in our Chinese kitchen."},
            {"Chilli Chicken", "NON_VEG", "280", "Chinese", "Chilli Chicken, freshly prepared in our Chinese kitchen."},
            {"Chicken Noodles", "NON_VEG", "305", "Chinese", "Chicken Noodles, freshly prepared in our Chinese kitchen."},
        });
        seedRestaurant("Marathi Rasoi - Hadapsar", "cravingo.partner.55@example.com", "9110000054", "Fictional demo restaurant. Vegetarian and non-vegetarian Maharashtrian favourites in Hadapsar.", "Hadapsar Main Road", "Hadapsar", 18.525, 73.808, new String[][] {
            {"Misal Pav", "VEG", "140", "Maharashtrian", "Misal Pav, freshly prepared in our Maharashtrian kitchen."},
            {"Vada Pav", "VEG", "165", "Maharashtrian", "Vada Pav, freshly prepared in our Maharashtrian kitchen."},
            {"Kanda Poha", "VEG", "190", "Maharashtrian", "Kanda Poha, freshly prepared in our Maharashtrian kitchen."},
            {"Sabudana Khichdi", "VEG", "215", "Maharashtrian", "Sabudana Khichdi, freshly prepared in our Maharashtrian kitchen."},
            {"Pithla Bhakri", "VEG", "240", "Maharashtrian", "Pithla Bhakri, freshly prepared in our Maharashtrian kitchen."},
            {"Veg Thali", "VEG", "265", "Maharashtrian", "Veg Thali, freshly prepared in our Maharashtrian kitchen."},
            {"Chicken Kolhapuri", "NON_VEG", "290", "Maharashtrian", "Chicken Kolhapuri, freshly prepared in our Maharashtrian kitchen."},
            {"Mutton Thali", "NON_VEG", "315", "Maharashtrian", "Mutton Thali, freshly prepared in our Maharashtrian kitchen."},
        });
        seedRestaurant("Burger Studio - Hadapsar", "cravingo.partner.56@example.com", "9110000055", "Fictional demo restaurant. Vegetarian and non-vegetarian American favourites in Hadapsar.", "Hadapsar Main Road", "Hadapsar", 18.525, 73.815, new String[][] {
            {"Veg Burger", "VEG", "150", "American", "Veg Burger, freshly prepared in our American kitchen."},
            {"Paneer Burger", "VEG", "175", "American", "Paneer Burger, freshly prepared in our American kitchen."},
            {"French Fries", "VEG", "200", "American", "French Fries, freshly prepared in our American kitchen."},
            {"Onion Rings", "VEG", "225", "American", "Onion Rings, freshly prepared in our American kitchen."},
            {"Mac and Cheese", "VEG", "250", "American", "Mac and Cheese, freshly prepared in our American kitchen."},
            {"Corn Burger", "VEG", "275", "American", "Corn Burger, freshly prepared in our American kitchen."},
            {"Chicken Burger", "NON_VEG", "300", "American", "Chicken Burger, freshly prepared in our American kitchen."},
            {"Chicken Wings", "NON_VEG", "325", "American", "Chicken Wings, freshly prepared in our American kitchen."},
        });
        seedRestaurant("Dum Kitchen - Hadapsar", "cravingo.partner.57@example.com", "9110000056", "Fictional demo restaurant. Vegetarian and non-vegetarian Indian favourites in Hadapsar.", "Hadapsar Main Road", "Hadapsar", 18.525, 73.822, new String[][] {
            {"Veg Biryani", "VEG", "90", "Indian", "Veg Biryani, freshly prepared in our Indian kitchen."},
            {"Paneer Biryani", "VEG", "115", "Indian", "Paneer Biryani, freshly prepared in our Indian kitchen."},
            {"Dal Khichdi", "VEG", "140", "Indian", "Dal Khichdi, freshly prepared in our Indian kitchen."},
            {"Veg Kebab", "VEG", "165", "Indian", "Veg Kebab, freshly prepared in our Indian kitchen."},
            {"Raita", "VEG", "190", "Indian", "Raita, freshly prepared in our Indian kitchen."},
            {"Jeera Aloo", "VEG", "215", "Indian", "Jeera Aloo, freshly prepared in our Indian kitchen."},
            {"Chicken Biryani", "NON_VEG", "240", "Indian", "Chicken Biryani, freshly prepared in our Indian kitchen."},
            {"Mutton Biryani", "NON_VEG", "265", "Indian", "Mutton Biryani, freshly prepared in our Indian kitchen."},
        });
        seedRestaurant("Taco Table - Hadapsar", "cravingo.partner.58@example.com", "9110000057", "Fictional demo restaurant. Vegetarian and non-vegetarian Mexican favourites in Hadapsar.", "Hadapsar Main Road", "Hadapsar", 18.525, 73.82900000000001, new String[][] {
            {"Bean Tacos", "VEG", "100", "Mexican", "Bean Tacos, freshly prepared in our Mexican kitchen."},
            {"Veg Burrito", "VEG", "125", "Mexican", "Veg Burrito, freshly prepared in our Mexican kitchen."},
            {"Cheese Quesadilla", "VEG", "150", "Mexican", "Cheese Quesadilla, freshly prepared in our Mexican kitchen."},
            {"Loaded Nachos", "VEG", "175", "Mexican", "Loaded Nachos, freshly prepared in our Mexican kitchen."},
            {"Mexican Rice", "VEG", "200", "Mexican", "Mexican Rice, freshly prepared in our Mexican kitchen."},
            {"Corn Salad", "VEG", "225", "Mexican", "Corn Salad, freshly prepared in our Mexican kitchen."},
            {"Chicken Tacos", "NON_VEG", "250", "Mexican", "Chicken Tacos, freshly prepared in our Mexican kitchen."},
            {"Chicken Burrito", "NON_VEG", "275", "Mexican", "Chicken Burrito, freshly prepared in our Mexican kitchen."},
        });
        seedRestaurant("Green Bowl - Hadapsar", "cravingo.partner.59@example.com", "9110000058", "Fictional demo restaurant. Vegetarian and non-vegetarian Healthy favourites in Hadapsar.", "Hadapsar Main Road", "Hadapsar", 18.525, 73.836, new String[][] {
            {"Quinoa Salad", "VEG", "110", "Healthy", "Quinoa Salad, freshly prepared in our Healthy kitchen."},
            {"Chickpea Bowl", "VEG", "135", "Healthy", "Chickpea Bowl, freshly prepared in our Healthy kitchen."},
            {"Paneer Protein Bowl", "VEG", "160", "Healthy", "Paneer Protein Bowl, freshly prepared in our Healthy kitchen."},
            {"Roasted Veg Wrap", "VEG", "185", "Healthy", "Roasted Veg Wrap, freshly prepared in our Healthy kitchen."},
            {"Sprouts Salad", "VEG", "210", "Healthy", "Sprouts Salad, freshly prepared in our Healthy kitchen."},
            {"Brown Rice Bowl", "VEG", "235", "Healthy", "Brown Rice Bowl, freshly prepared in our Healthy kitchen."},
            {"Grilled Chicken Bowl", "NON_VEG", "260", "Healthy", "Grilled Chicken Bowl, freshly prepared in our Healthy kitchen."},
            {"Chicken Wrap", "NON_VEG", "285", "Healthy", "Chicken Wrap, freshly prepared in our Healthy kitchen."},
        });
        seedRestaurant("Chaat Corner - Hadapsar", "cravingo.partner.60@example.com", "9110000059", "Fictional demo restaurant. Vegetarian and non-vegetarian Street Food favourites in Hadapsar.", "Hadapsar Main Road", "Hadapsar", 18.525, 73.843, new String[][] {
            {"Pani Puri", "VEG", "120", "Street Food", "Pani Puri, freshly prepared in our Street Food kitchen."},
            {"Sev Puri", "VEG", "145", "Street Food", "Sev Puri, freshly prepared in our Street Food kitchen."},
            {"Bhel Puri", "VEG", "170", "Street Food", "Bhel Puri, freshly prepared in our Street Food kitchen."},
            {"Pav Bhaji", "VEG", "195", "Street Food", "Pav Bhaji, freshly prepared in our Street Food kitchen."},
            {"Dahi Puri", "VEG", "220", "Street Food", "Dahi Puri, freshly prepared in our Street Food kitchen."},
            {"Aloo Tikki", "VEG", "245", "Street Food", "Aloo Tikki, freshly prepared in our Street Food kitchen."},
            {"Egg Roll", "NON_VEG", "270", "Street Food", "Egg Roll, freshly prepared in our Street Food kitchen."},
            {"Chicken Roll", "NON_VEG", "295", "Street Food", "Chicken Roll, freshly prepared in our Street Food kitchen."},
        });
        seedRestaurant("Punjab Kitchen - Koregaon Park", "cravingo.partner.61@example.com", "9110000060", "Fictional demo restaurant. Pure vegetarian North Indian favourites in Koregaon Park.", "Koregaon Park Main Road", "Koregaon Park", 18.53, 73.78, new String[][] {
            {"Paneer Tikka", "VEG", "130", "North Indian", "Paneer Tikka, freshly prepared in our North Indian kitchen."},
            {"Dal Makhani", "VEG", "155", "North Indian", "Dal Makhani, freshly prepared in our North Indian kitchen."},
            {"Chole Masala", "VEG", "180", "North Indian", "Chole Masala, freshly prepared in our North Indian kitchen."},
            {"Jeera Rice", "VEG", "205", "North Indian", "Jeera Rice, freshly prepared in our North Indian kitchen."},
            {"Butter Naan", "VEG", "230", "North Indian", "Butter Naan, freshly prepared in our North Indian kitchen."},
            {"Veg Pulao", "VEG", "255", "North Indian", "Veg Pulao, freshly prepared in our North Indian kitchen."},
            {"Paneer Special", "VEG", "280", "North Indian", "Paneer Special, freshly prepared in our North Indian kitchen."},
            {"Veg Family Platter", "VEG", "305", "North Indian", "Veg Family Platter, freshly prepared in our North Indian kitchen."},
        });
        seedRestaurant("Dosa Garden - Koregaon Park", "cravingo.partner.62@example.com", "9110000061", "Fictional demo restaurant. Pure vegetarian South Indian favourites in Koregaon Park.", "Koregaon Park Main Road", "Koregaon Park", 18.53, 73.787, new String[][] {
            {"Masala Dosa", "VEG", "140", "South Indian", "Masala Dosa, freshly prepared in our South Indian kitchen."},
            {"Idli Sambar", "VEG", "165", "South Indian", "Idli Sambar, freshly prepared in our South Indian kitchen."},
            {"Medu Vada", "VEG", "190", "South Indian", "Medu Vada, freshly prepared in our South Indian kitchen."},
            {"Onion Uttapam", "VEG", "215", "South Indian", "Onion Uttapam, freshly prepared in our South Indian kitchen."},
            {"Lemon Rice", "VEG", "240", "South Indian", "Lemon Rice, freshly prepared in our South Indian kitchen."},
            {"Curd Rice", "VEG", "265", "South Indian", "Curd Rice, freshly prepared in our South Indian kitchen."},
            {"Paneer Special", "VEG", "290", "South Indian", "Paneer Special, freshly prepared in our South Indian kitchen."},
            {"Veg Family Platter", "VEG", "315", "South Indian", "Veg Family Platter, freshly prepared in our South Indian kitchen."},
        });
        seedRestaurant("Basil Oven - Koregaon Park", "cravingo.partner.63@example.com", "9110000062", "Fictional demo restaurant. Pure vegetarian Italian favourites in Koregaon Park.", "Koregaon Park Main Road", "Koregaon Park", 18.53, 73.794, new String[][] {
            {"Margherita Pizza", "VEG", "150", "Italian", "Margherita Pizza, freshly prepared in our Italian kitchen."},
            {"Pesto Pasta", "VEG", "175", "Italian", "Pesto Pasta, freshly prepared in our Italian kitchen."},
            {"Garlic Bread", "VEG", "200", "Italian", "Garlic Bread, freshly prepared in our Italian kitchen."},
            {"Mushroom Risotto", "VEG", "225", "Italian", "Mushroom Risotto, freshly prepared in our Italian kitchen."},
            {"Veg Lasagna", "VEG", "250", "Italian", "Veg Lasagna, freshly prepared in our Italian kitchen."},
            {"Arrabbiata Pasta", "VEG", "275", "Italian", "Arrabbiata Pasta, freshly prepared in our Italian kitchen."},
            {"Paneer Special", "VEG", "300", "Italian", "Paneer Special, freshly prepared in our Italian kitchen."},
            {"Veg Family Platter", "VEG", "325", "Italian", "Veg Family Platter, freshly prepared in our Italian kitchen."},
        });
        seedRestaurant("Wok House - Koregaon Park", "cravingo.partner.64@example.com", "9110000063", "Fictional demo restaurant. Pure vegetarian Chinese favourites in Koregaon Park.", "Koregaon Park Main Road", "Koregaon Park", 18.53, 73.801, new String[][] {
            {"Veg Noodles", "VEG", "90", "Chinese", "Veg Noodles, freshly prepared in our Chinese kitchen."},
            {"Veg Fried Rice", "VEG", "115", "Chinese", "Veg Fried Rice, freshly prepared in our Chinese kitchen."},
            {"Veg Manchurian", "VEG", "140", "Chinese", "Veg Manchurian, freshly prepared in our Chinese kitchen."},
            {"Spring Rolls", "VEG", "165", "Chinese", "Spring Rolls, freshly prepared in our Chinese kitchen."},
            {"Chilli Paneer", "VEG", "190", "Chinese", "Chilli Paneer, freshly prepared in our Chinese kitchen."},
            {"Schezwan Rice", "VEG", "215", "Chinese", "Schezwan Rice, freshly prepared in our Chinese kitchen."},
            {"Paneer Special", "VEG", "240", "Chinese", "Paneer Special, freshly prepared in our Chinese kitchen."},
            {"Veg Family Platter", "VEG", "265", "Chinese", "Veg Family Platter, freshly prepared in our Chinese kitchen."},
        });
        seedRestaurant("Marathi Rasoi - Koregaon Park", "cravingo.partner.65@example.com", "9110000064", "Fictional demo restaurant. Pure vegetarian Maharashtrian favourites in Koregaon Park.", "Koregaon Park Main Road", "Koregaon Park", 18.53, 73.808, new String[][] {
            {"Misal Pav", "VEG", "100", "Maharashtrian", "Misal Pav, freshly prepared in our Maharashtrian kitchen."},
            {"Vada Pav", "VEG", "125", "Maharashtrian", "Vada Pav, freshly prepared in our Maharashtrian kitchen."},
            {"Kanda Poha", "VEG", "150", "Maharashtrian", "Kanda Poha, freshly prepared in our Maharashtrian kitchen."},
            {"Sabudana Khichdi", "VEG", "175", "Maharashtrian", "Sabudana Khichdi, freshly prepared in our Maharashtrian kitchen."},
            {"Pithla Bhakri", "VEG", "200", "Maharashtrian", "Pithla Bhakri, freshly prepared in our Maharashtrian kitchen."},
            {"Veg Thali", "VEG", "225", "Maharashtrian", "Veg Thali, freshly prepared in our Maharashtrian kitchen."},
            {"Paneer Special", "VEG", "250", "Maharashtrian", "Paneer Special, freshly prepared in our Maharashtrian kitchen."},
            {"Veg Family Platter", "VEG", "275", "Maharashtrian", "Veg Family Platter, freshly prepared in our Maharashtrian kitchen."},
        });
        seedRestaurant("Burger Studio - Koregaon Park", "cravingo.partner.66@example.com", "9110000065", "Fictional demo restaurant. Pure vegetarian American favourites in Koregaon Park.", "Koregaon Park Main Road", "Koregaon Park", 18.53, 73.815, new String[][] {
            {"Veg Burger", "VEG", "110", "American", "Veg Burger, freshly prepared in our American kitchen."},
            {"Paneer Burger", "VEG", "135", "American", "Paneer Burger, freshly prepared in our American kitchen."},
            {"French Fries", "VEG", "160", "American", "French Fries, freshly prepared in our American kitchen."},
            {"Onion Rings", "VEG", "185", "American", "Onion Rings, freshly prepared in our American kitchen."},
            {"Mac and Cheese", "VEG", "210", "American", "Mac and Cheese, freshly prepared in our American kitchen."},
            {"Corn Burger", "VEG", "235", "American", "Corn Burger, freshly prepared in our American kitchen."},
            {"Paneer Special", "VEG", "260", "American", "Paneer Special, freshly prepared in our American kitchen."},
            {"Veg Family Platter", "VEG", "285", "American", "Veg Family Platter, freshly prepared in our American kitchen."},
        });
        seedRestaurant("Dum Kitchen - Koregaon Park", "cravingo.partner.67@example.com", "9110000066", "Fictional demo restaurant. Pure vegetarian Indian favourites in Koregaon Park.", "Koregaon Park Main Road", "Koregaon Park", 18.53, 73.822, new String[][] {
            {"Veg Biryani", "VEG", "120", "Indian", "Veg Biryani, freshly prepared in our Indian kitchen."},
            {"Paneer Biryani", "VEG", "145", "Indian", "Paneer Biryani, freshly prepared in our Indian kitchen."},
            {"Dal Khichdi", "VEG", "170", "Indian", "Dal Khichdi, freshly prepared in our Indian kitchen."},
            {"Veg Kebab", "VEG", "195", "Indian", "Veg Kebab, freshly prepared in our Indian kitchen."},
            {"Raita", "VEG", "220", "Indian", "Raita, freshly prepared in our Indian kitchen."},
            {"Jeera Aloo", "VEG", "245", "Indian", "Jeera Aloo, freshly prepared in our Indian kitchen."},
            {"Paneer Special", "VEG", "270", "Indian", "Paneer Special, freshly prepared in our Indian kitchen."},
            {"Veg Family Platter", "VEG", "295", "Indian", "Veg Family Platter, freshly prepared in our Indian kitchen."},
        });
        seedRestaurant("Taco Table - Koregaon Park", "cravingo.partner.68@example.com", "9110000067", "Fictional demo restaurant. Pure vegetarian Mexican favourites in Koregaon Park.", "Koregaon Park Main Road", "Koregaon Park", 18.53, 73.82900000000001, new String[][] {
            {"Bean Tacos", "VEG", "130", "Mexican", "Bean Tacos, freshly prepared in our Mexican kitchen."},
            {"Veg Burrito", "VEG", "155", "Mexican", "Veg Burrito, freshly prepared in our Mexican kitchen."},
            {"Cheese Quesadilla", "VEG", "180", "Mexican", "Cheese Quesadilla, freshly prepared in our Mexican kitchen."},
            {"Loaded Nachos", "VEG", "205", "Mexican", "Loaded Nachos, freshly prepared in our Mexican kitchen."},
            {"Mexican Rice", "VEG", "230", "Mexican", "Mexican Rice, freshly prepared in our Mexican kitchen."},
            {"Corn Salad", "VEG", "255", "Mexican", "Corn Salad, freshly prepared in our Mexican kitchen."},
            {"Paneer Special", "VEG", "280", "Mexican", "Paneer Special, freshly prepared in our Mexican kitchen."},
            {"Veg Family Platter", "VEG", "305", "Mexican", "Veg Family Platter, freshly prepared in our Mexican kitchen."},
        });
        seedRestaurant("Green Bowl - Koregaon Park", "cravingo.partner.69@example.com", "9110000068", "Fictional demo restaurant. Pure vegetarian Healthy favourites in Koregaon Park.", "Koregaon Park Main Road", "Koregaon Park", 18.53, 73.836, new String[][] {
            {"Quinoa Salad", "VEG", "140", "Healthy", "Quinoa Salad, freshly prepared in our Healthy kitchen."},
            {"Chickpea Bowl", "VEG", "165", "Healthy", "Chickpea Bowl, freshly prepared in our Healthy kitchen."},
            {"Paneer Protein Bowl", "VEG", "190", "Healthy", "Paneer Protein Bowl, freshly prepared in our Healthy kitchen."},
            {"Roasted Veg Wrap", "VEG", "215", "Healthy", "Roasted Veg Wrap, freshly prepared in our Healthy kitchen."},
            {"Sprouts Salad", "VEG", "240", "Healthy", "Sprouts Salad, freshly prepared in our Healthy kitchen."},
            {"Brown Rice Bowl", "VEG", "265", "Healthy", "Brown Rice Bowl, freshly prepared in our Healthy kitchen."},
            {"Paneer Special", "VEG", "290", "Healthy", "Paneer Special, freshly prepared in our Healthy kitchen."},
            {"Veg Family Platter", "VEG", "315", "Healthy", "Veg Family Platter, freshly prepared in our Healthy kitchen."},
        });
        seedRestaurant("Chaat Corner - Koregaon Park", "cravingo.partner.70@example.com", "9110000069", "Fictional demo restaurant. Pure vegetarian Street Food favourites in Koregaon Park.", "Koregaon Park Main Road", "Koregaon Park", 18.53, 73.843, new String[][] {
            {"Pani Puri", "VEG", "150", "Street Food", "Pani Puri, freshly prepared in our Street Food kitchen."},
            {"Sev Puri", "VEG", "175", "Street Food", "Sev Puri, freshly prepared in our Street Food kitchen."},
            {"Bhel Puri", "VEG", "200", "Street Food", "Bhel Puri, freshly prepared in our Street Food kitchen."},
            {"Pav Bhaji", "VEG", "225", "Street Food", "Pav Bhaji, freshly prepared in our Street Food kitchen."},
            {"Dahi Puri", "VEG", "250", "Street Food", "Dahi Puri, freshly prepared in our Street Food kitchen."},
            {"Aloo Tikki", "VEG", "275", "Street Food", "Aloo Tikki, freshly prepared in our Street Food kitchen."},
            {"Paneer Special", "VEG", "300", "Street Food", "Paneer Special, freshly prepared in our Street Food kitchen."},
            {"Veg Family Platter", "VEG", "325", "Street Food", "Veg Family Platter, freshly prepared in our Street Food kitchen."},
        });
        seedRestaurant("Punjab Kitchen - Hinjewadi", "cravingo.partner.71@example.com", "9110000070", "Fictional demo restaurant. Vegetarian and non-vegetarian North Indian favourites in Hinjewadi.", "Hinjewadi Main Road", "Hinjewadi", 18.535, 73.78, new String[][] {
            {"Paneer Tikka", "VEG", "90", "North Indian", "Paneer Tikka, freshly prepared in our North Indian kitchen."},
            {"Dal Makhani", "VEG", "115", "North Indian", "Dal Makhani, freshly prepared in our North Indian kitchen."},
            {"Chole Masala", "VEG", "140", "North Indian", "Chole Masala, freshly prepared in our North Indian kitchen."},
            {"Jeera Rice", "VEG", "165", "North Indian", "Jeera Rice, freshly prepared in our North Indian kitchen."},
            {"Butter Naan", "VEG", "190", "North Indian", "Butter Naan, freshly prepared in our North Indian kitchen."},
            {"Veg Pulao", "VEG", "215", "North Indian", "Veg Pulao, freshly prepared in our North Indian kitchen."},
            {"Chicken Curry", "NON_VEG", "240", "North Indian", "Chicken Curry, freshly prepared in our North Indian kitchen."},
            {"Chicken Tikka", "NON_VEG", "265", "North Indian", "Chicken Tikka, freshly prepared in our North Indian kitchen."},
        });
        seedRestaurant("Dosa Garden - Hinjewadi", "cravingo.partner.72@example.com", "9110000071", "Fictional demo restaurant. Vegetarian and non-vegetarian South Indian favourites in Hinjewadi.", "Hinjewadi Main Road", "Hinjewadi", 18.535, 73.787, new String[][] {
            {"Masala Dosa", "VEG", "100", "South Indian", "Masala Dosa, freshly prepared in our South Indian kitchen."},
            {"Idli Sambar", "VEG", "125", "South Indian", "Idli Sambar, freshly prepared in our South Indian kitchen."},
            {"Medu Vada", "VEG", "150", "South Indian", "Medu Vada, freshly prepared in our South Indian kitchen."},
            {"Onion Uttapam", "VEG", "175", "South Indian", "Onion Uttapam, freshly prepared in our South Indian kitchen."},
            {"Lemon Rice", "VEG", "200", "South Indian", "Lemon Rice, freshly prepared in our South Indian kitchen."},
            {"Curd Rice", "VEG", "225", "South Indian", "Curd Rice, freshly prepared in our South Indian kitchen."},
            {"Chicken Chettinad", "NON_VEG", "250", "South Indian", "Chicken Chettinad, freshly prepared in our South Indian kitchen."},
            {"Egg Dosa", "NON_VEG", "275", "South Indian", "Egg Dosa, freshly prepared in our South Indian kitchen."},
        });
        seedRestaurant("Basil Oven - Hinjewadi", "cravingo.partner.73@example.com", "9110000072", "Fictional demo restaurant. Vegetarian and non-vegetarian Italian favourites in Hinjewadi.", "Hinjewadi Main Road", "Hinjewadi", 18.535, 73.794, new String[][] {
            {"Margherita Pizza", "VEG", "110", "Italian", "Margherita Pizza, freshly prepared in our Italian kitchen."},
            {"Pesto Pasta", "VEG", "135", "Italian", "Pesto Pasta, freshly prepared in our Italian kitchen."},
            {"Garlic Bread", "VEG", "160", "Italian", "Garlic Bread, freshly prepared in our Italian kitchen."},
            {"Mushroom Risotto", "VEG", "185", "Italian", "Mushroom Risotto, freshly prepared in our Italian kitchen."},
            {"Veg Lasagna", "VEG", "210", "Italian", "Veg Lasagna, freshly prepared in our Italian kitchen."},
            {"Arrabbiata Pasta", "VEG", "235", "Italian", "Arrabbiata Pasta, freshly prepared in our Italian kitchen."},
            {"Chicken Pizza", "NON_VEG", "260", "Italian", "Chicken Pizza, freshly prepared in our Italian kitchen."},
            {"Chicken Alfredo", "NON_VEG", "285", "Italian", "Chicken Alfredo, freshly prepared in our Italian kitchen."},
        });
        seedRestaurant("Wok House - Hinjewadi", "cravingo.partner.74@example.com", "9110000073", "Fictional demo restaurant. Vegetarian and non-vegetarian Chinese favourites in Hinjewadi.", "Hinjewadi Main Road", "Hinjewadi", 18.535, 73.801, new String[][] {
            {"Veg Noodles", "VEG", "120", "Chinese", "Veg Noodles, freshly prepared in our Chinese kitchen."},
            {"Veg Fried Rice", "VEG", "145", "Chinese", "Veg Fried Rice, freshly prepared in our Chinese kitchen."},
            {"Veg Manchurian", "VEG", "170", "Chinese", "Veg Manchurian, freshly prepared in our Chinese kitchen."},
            {"Spring Rolls", "VEG", "195", "Chinese", "Spring Rolls, freshly prepared in our Chinese kitchen."},
            {"Chilli Paneer", "VEG", "220", "Chinese", "Chilli Paneer, freshly prepared in our Chinese kitchen."},
            {"Schezwan Rice", "VEG", "245", "Chinese", "Schezwan Rice, freshly prepared in our Chinese kitchen."},
            {"Chilli Chicken", "NON_VEG", "270", "Chinese", "Chilli Chicken, freshly prepared in our Chinese kitchen."},
            {"Chicken Noodles", "NON_VEG", "295", "Chinese", "Chicken Noodles, freshly prepared in our Chinese kitchen."},
        });
        seedRestaurant("Marathi Rasoi - Hinjewadi", "cravingo.partner.75@example.com", "9110000074", "Fictional demo restaurant. Vegetarian and non-vegetarian Maharashtrian favourites in Hinjewadi.", "Hinjewadi Main Road", "Hinjewadi", 18.535, 73.808, new String[][] {
            {"Misal Pav", "VEG", "130", "Maharashtrian", "Misal Pav, freshly prepared in our Maharashtrian kitchen."},
            {"Vada Pav", "VEG", "155", "Maharashtrian", "Vada Pav, freshly prepared in our Maharashtrian kitchen."},
            {"Kanda Poha", "VEG", "180", "Maharashtrian", "Kanda Poha, freshly prepared in our Maharashtrian kitchen."},
            {"Sabudana Khichdi", "VEG", "205", "Maharashtrian", "Sabudana Khichdi, freshly prepared in our Maharashtrian kitchen."},
            {"Pithla Bhakri", "VEG", "230", "Maharashtrian", "Pithla Bhakri, freshly prepared in our Maharashtrian kitchen."},
            {"Veg Thali", "VEG", "255", "Maharashtrian", "Veg Thali, freshly prepared in our Maharashtrian kitchen."},
            {"Chicken Kolhapuri", "NON_VEG", "280", "Maharashtrian", "Chicken Kolhapuri, freshly prepared in our Maharashtrian kitchen."},
            {"Mutton Thali", "NON_VEG", "305", "Maharashtrian", "Mutton Thali, freshly prepared in our Maharashtrian kitchen."},
        });
        seedRestaurant("Burger Studio - Hinjewadi", "cravingo.partner.76@example.com", "9110000075", "Fictional demo restaurant. Vegetarian and non-vegetarian American favourites in Hinjewadi.", "Hinjewadi Main Road", "Hinjewadi", 18.535, 73.815, new String[][] {
            {"Veg Burger", "VEG", "140", "American", "Veg Burger, freshly prepared in our American kitchen."},
            {"Paneer Burger", "VEG", "165", "American", "Paneer Burger, freshly prepared in our American kitchen."},
            {"French Fries", "VEG", "190", "American", "French Fries, freshly prepared in our American kitchen."},
            {"Onion Rings", "VEG", "215", "American", "Onion Rings, freshly prepared in our American kitchen."},
            {"Mac and Cheese", "VEG", "240", "American", "Mac and Cheese, freshly prepared in our American kitchen."},
            {"Corn Burger", "VEG", "265", "American", "Corn Burger, freshly prepared in our American kitchen."},
            {"Chicken Burger", "NON_VEG", "290", "American", "Chicken Burger, freshly prepared in our American kitchen."},
            {"Chicken Wings", "NON_VEG", "315", "American", "Chicken Wings, freshly prepared in our American kitchen."},
        });
        seedRestaurant("Dum Kitchen - Hinjewadi", "cravingo.partner.77@example.com", "9110000076", "Fictional demo restaurant. Vegetarian and non-vegetarian Indian favourites in Hinjewadi.", "Hinjewadi Main Road", "Hinjewadi", 18.535, 73.822, new String[][] {
            {"Veg Biryani", "VEG", "150", "Indian", "Veg Biryani, freshly prepared in our Indian kitchen."},
            {"Paneer Biryani", "VEG", "175", "Indian", "Paneer Biryani, freshly prepared in our Indian kitchen."},
            {"Dal Khichdi", "VEG", "200", "Indian", "Dal Khichdi, freshly prepared in our Indian kitchen."},
            {"Veg Kebab", "VEG", "225", "Indian", "Veg Kebab, freshly prepared in our Indian kitchen."},
            {"Raita", "VEG", "250", "Indian", "Raita, freshly prepared in our Indian kitchen."},
            {"Jeera Aloo", "VEG", "275", "Indian", "Jeera Aloo, freshly prepared in our Indian kitchen."},
            {"Chicken Biryani", "NON_VEG", "300", "Indian", "Chicken Biryani, freshly prepared in our Indian kitchen."},
            {"Mutton Biryani", "NON_VEG", "325", "Indian", "Mutton Biryani, freshly prepared in our Indian kitchen."},
        });
        seedRestaurant("Taco Table - Hinjewadi", "cravingo.partner.78@example.com", "9110000077", "Fictional demo restaurant. Vegetarian and non-vegetarian Mexican favourites in Hinjewadi.", "Hinjewadi Main Road", "Hinjewadi", 18.535, 73.82900000000001, new String[][] {
            {"Bean Tacos", "VEG", "90", "Mexican", "Bean Tacos, freshly prepared in our Mexican kitchen."},
            {"Veg Burrito", "VEG", "115", "Mexican", "Veg Burrito, freshly prepared in our Mexican kitchen."},
            {"Cheese Quesadilla", "VEG", "140", "Mexican", "Cheese Quesadilla, freshly prepared in our Mexican kitchen."},
            {"Loaded Nachos", "VEG", "165", "Mexican", "Loaded Nachos, freshly prepared in our Mexican kitchen."},
            {"Mexican Rice", "VEG", "190", "Mexican", "Mexican Rice, freshly prepared in our Mexican kitchen."},
            {"Corn Salad", "VEG", "215", "Mexican", "Corn Salad, freshly prepared in our Mexican kitchen."},
            {"Chicken Tacos", "NON_VEG", "240", "Mexican", "Chicken Tacos, freshly prepared in our Mexican kitchen."},
            {"Chicken Burrito", "NON_VEG", "265", "Mexican", "Chicken Burrito, freshly prepared in our Mexican kitchen."},
        });
        seedRestaurant("Green Bowl - Hinjewadi", "cravingo.partner.79@example.com", "9110000078", "Fictional demo restaurant. Vegetarian and non-vegetarian Healthy favourites in Hinjewadi.", "Hinjewadi Main Road", "Hinjewadi", 18.535, 73.836, new String[][] {
            {"Quinoa Salad", "VEG", "100", "Healthy", "Quinoa Salad, freshly prepared in our Healthy kitchen."},
            {"Chickpea Bowl", "VEG", "125", "Healthy", "Chickpea Bowl, freshly prepared in our Healthy kitchen."},
            {"Paneer Protein Bowl", "VEG", "150", "Healthy", "Paneer Protein Bowl, freshly prepared in our Healthy kitchen."},
            {"Roasted Veg Wrap", "VEG", "175", "Healthy", "Roasted Veg Wrap, freshly prepared in our Healthy kitchen."},
            {"Sprouts Salad", "VEG", "200", "Healthy", "Sprouts Salad, freshly prepared in our Healthy kitchen."},
            {"Brown Rice Bowl", "VEG", "225", "Healthy", "Brown Rice Bowl, freshly prepared in our Healthy kitchen."},
            {"Grilled Chicken Bowl", "NON_VEG", "250", "Healthy", "Grilled Chicken Bowl, freshly prepared in our Healthy kitchen."},
            {"Chicken Wrap", "NON_VEG", "275", "Healthy", "Chicken Wrap, freshly prepared in our Healthy kitchen."},
        });
        seedRestaurant("Chaat Corner - Hinjewadi", "cravingo.partner.80@example.com", "9110000079", "Fictional demo restaurant. Vegetarian and non-vegetarian Street Food favourites in Hinjewadi.", "Hinjewadi Main Road", "Hinjewadi", 18.535, 73.843, new String[][] {
            {"Pani Puri", "VEG", "110", "Street Food", "Pani Puri, freshly prepared in our Street Food kitchen."},
            {"Sev Puri", "VEG", "135", "Street Food", "Sev Puri, freshly prepared in our Street Food kitchen."},
            {"Bhel Puri", "VEG", "160", "Street Food", "Bhel Puri, freshly prepared in our Street Food kitchen."},
            {"Pav Bhaji", "VEG", "185", "Street Food", "Pav Bhaji, freshly prepared in our Street Food kitchen."},
            {"Dahi Puri", "VEG", "210", "Street Food", "Dahi Puri, freshly prepared in our Street Food kitchen."},
            {"Aloo Tikki", "VEG", "235", "Street Food", "Aloo Tikki, freshly prepared in our Street Food kitchen."},
            {"Egg Roll", "NON_VEG", "260", "Street Food", "Egg Roll, freshly prepared in our Street Food kitchen."},
            {"Chicken Roll", "NON_VEG", "285", "Street Food", "Chicken Roll, freshly prepared in our Street Food kitchen."},
        });
        seedRestaurant("Punjab Kitchen - Shivaji Nagar", "cravingo.partner.81@example.com", "9110000080", "Fictional demo restaurant. Pure vegetarian North Indian favourites in Shivaji Nagar.", "Shivaji Nagar Main Road", "Shivaji Nagar", 18.54, 73.78, new String[][] {
            {"Paneer Tikka", "VEG", "120", "North Indian", "Paneer Tikka, freshly prepared in our North Indian kitchen."},
            {"Dal Makhani", "VEG", "145", "North Indian", "Dal Makhani, freshly prepared in our North Indian kitchen."},
            {"Chole Masala", "VEG", "170", "North Indian", "Chole Masala, freshly prepared in our North Indian kitchen."},
            {"Jeera Rice", "VEG", "195", "North Indian", "Jeera Rice, freshly prepared in our North Indian kitchen."},
            {"Butter Naan", "VEG", "220", "North Indian", "Butter Naan, freshly prepared in our North Indian kitchen."},
            {"Veg Pulao", "VEG", "245", "North Indian", "Veg Pulao, freshly prepared in our North Indian kitchen."},
            {"Paneer Special", "VEG", "270", "North Indian", "Paneer Special, freshly prepared in our North Indian kitchen."},
            {"Veg Family Platter", "VEG", "295", "North Indian", "Veg Family Platter, freshly prepared in our North Indian kitchen."},
        });
        seedRestaurant("Dosa Garden - Shivaji Nagar", "cravingo.partner.82@example.com", "9110000081", "Fictional demo restaurant. Pure vegetarian South Indian favourites in Shivaji Nagar.", "Shivaji Nagar Main Road", "Shivaji Nagar", 18.54, 73.787, new String[][] {
            {"Masala Dosa", "VEG", "130", "South Indian", "Masala Dosa, freshly prepared in our South Indian kitchen."},
            {"Idli Sambar", "VEG", "155", "South Indian", "Idli Sambar, freshly prepared in our South Indian kitchen."},
            {"Medu Vada", "VEG", "180", "South Indian", "Medu Vada, freshly prepared in our South Indian kitchen."},
            {"Onion Uttapam", "VEG", "205", "South Indian", "Onion Uttapam, freshly prepared in our South Indian kitchen."},
            {"Lemon Rice", "VEG", "230", "South Indian", "Lemon Rice, freshly prepared in our South Indian kitchen."},
            {"Curd Rice", "VEG", "255", "South Indian", "Curd Rice, freshly prepared in our South Indian kitchen."},
            {"Paneer Special", "VEG", "280", "South Indian", "Paneer Special, freshly prepared in our South Indian kitchen."},
            {"Veg Family Platter", "VEG", "305", "South Indian", "Veg Family Platter, freshly prepared in our South Indian kitchen."},
        });
        seedRestaurant("Basil Oven - Shivaji Nagar", "cravingo.partner.83@example.com", "9110000082", "Fictional demo restaurant. Pure vegetarian Italian favourites in Shivaji Nagar.", "Shivaji Nagar Main Road", "Shivaji Nagar", 18.54, 73.794, new String[][] {
            {"Margherita Pizza", "VEG", "140", "Italian", "Margherita Pizza, freshly prepared in our Italian kitchen."},
            {"Pesto Pasta", "VEG", "165", "Italian", "Pesto Pasta, freshly prepared in our Italian kitchen."},
            {"Garlic Bread", "VEG", "190", "Italian", "Garlic Bread, freshly prepared in our Italian kitchen."},
            {"Mushroom Risotto", "VEG", "215", "Italian", "Mushroom Risotto, freshly prepared in our Italian kitchen."},
            {"Veg Lasagna", "VEG", "240", "Italian", "Veg Lasagna, freshly prepared in our Italian kitchen."},
            {"Arrabbiata Pasta", "VEG", "265", "Italian", "Arrabbiata Pasta, freshly prepared in our Italian kitchen."},
            {"Paneer Special", "VEG", "290", "Italian", "Paneer Special, freshly prepared in our Italian kitchen."},
            {"Veg Family Platter", "VEG", "315", "Italian", "Veg Family Platter, freshly prepared in our Italian kitchen."},
        });
        seedRestaurant("Wok House - Shivaji Nagar", "cravingo.partner.84@example.com", "9110000083", "Fictional demo restaurant. Pure vegetarian Chinese favourites in Shivaji Nagar.", "Shivaji Nagar Main Road", "Shivaji Nagar", 18.54, 73.801, new String[][] {
            {"Veg Noodles", "VEG", "150", "Chinese", "Veg Noodles, freshly prepared in our Chinese kitchen."},
            {"Veg Fried Rice", "VEG", "175", "Chinese", "Veg Fried Rice, freshly prepared in our Chinese kitchen."},
            {"Veg Manchurian", "VEG", "200", "Chinese", "Veg Manchurian, freshly prepared in our Chinese kitchen."},
            {"Spring Rolls", "VEG", "225", "Chinese", "Spring Rolls, freshly prepared in our Chinese kitchen."},
            {"Chilli Paneer", "VEG", "250", "Chinese", "Chilli Paneer, freshly prepared in our Chinese kitchen."},
            {"Schezwan Rice", "VEG", "275", "Chinese", "Schezwan Rice, freshly prepared in our Chinese kitchen."},
            {"Paneer Special", "VEG", "300", "Chinese", "Paneer Special, freshly prepared in our Chinese kitchen."},
            {"Veg Family Platter", "VEG", "325", "Chinese", "Veg Family Platter, freshly prepared in our Chinese kitchen."},
        });
        seedRestaurant("Marathi Rasoi - Shivaji Nagar", "cravingo.partner.85@example.com", "9110000084", "Fictional demo restaurant. Pure vegetarian Maharashtrian favourites in Shivaji Nagar.", "Shivaji Nagar Main Road", "Shivaji Nagar", 18.54, 73.808, new String[][] {
            {"Misal Pav", "VEG", "90", "Maharashtrian", "Misal Pav, freshly prepared in our Maharashtrian kitchen."},
            {"Vada Pav", "VEG", "115", "Maharashtrian", "Vada Pav, freshly prepared in our Maharashtrian kitchen."},
            {"Kanda Poha", "VEG", "140", "Maharashtrian", "Kanda Poha, freshly prepared in our Maharashtrian kitchen."},
            {"Sabudana Khichdi", "VEG", "165", "Maharashtrian", "Sabudana Khichdi, freshly prepared in our Maharashtrian kitchen."},
            {"Pithla Bhakri", "VEG", "190", "Maharashtrian", "Pithla Bhakri, freshly prepared in our Maharashtrian kitchen."},
            {"Veg Thali", "VEG", "215", "Maharashtrian", "Veg Thali, freshly prepared in our Maharashtrian kitchen."},
            {"Paneer Special", "VEG", "240", "Maharashtrian", "Paneer Special, freshly prepared in our Maharashtrian kitchen."},
            {"Veg Family Platter", "VEG", "265", "Maharashtrian", "Veg Family Platter, freshly prepared in our Maharashtrian kitchen."},
        });
        seedRestaurant("Burger Studio - Shivaji Nagar", "cravingo.partner.86@example.com", "9110000085", "Fictional demo restaurant. Pure vegetarian American favourites in Shivaji Nagar.", "Shivaji Nagar Main Road", "Shivaji Nagar", 18.54, 73.815, new String[][] {
            {"Veg Burger", "VEG", "100", "American", "Veg Burger, freshly prepared in our American kitchen."},
            {"Paneer Burger", "VEG", "125", "American", "Paneer Burger, freshly prepared in our American kitchen."},
            {"French Fries", "VEG", "150", "American", "French Fries, freshly prepared in our American kitchen."},
            {"Onion Rings", "VEG", "175", "American", "Onion Rings, freshly prepared in our American kitchen."},
            {"Mac and Cheese", "VEG", "200", "American", "Mac and Cheese, freshly prepared in our American kitchen."},
            {"Corn Burger", "VEG", "225", "American", "Corn Burger, freshly prepared in our American kitchen."},
            {"Paneer Special", "VEG", "250", "American", "Paneer Special, freshly prepared in our American kitchen."},
            {"Veg Family Platter", "VEG", "275", "American", "Veg Family Platter, freshly prepared in our American kitchen."},
        });
        seedRestaurant("Dum Kitchen - Shivaji Nagar", "cravingo.partner.87@example.com", "9110000086", "Fictional demo restaurant. Pure vegetarian Indian favourites in Shivaji Nagar.", "Shivaji Nagar Main Road", "Shivaji Nagar", 18.54, 73.822, new String[][] {
            {"Veg Biryani", "VEG", "110", "Indian", "Veg Biryani, freshly prepared in our Indian kitchen."},
            {"Paneer Biryani", "VEG", "135", "Indian", "Paneer Biryani, freshly prepared in our Indian kitchen."},
            {"Dal Khichdi", "VEG", "160", "Indian", "Dal Khichdi, freshly prepared in our Indian kitchen."},
            {"Veg Kebab", "VEG", "185", "Indian", "Veg Kebab, freshly prepared in our Indian kitchen."},
            {"Raita", "VEG", "210", "Indian", "Raita, freshly prepared in our Indian kitchen."},
            {"Jeera Aloo", "VEG", "235", "Indian", "Jeera Aloo, freshly prepared in our Indian kitchen."},
            {"Paneer Special", "VEG", "260", "Indian", "Paneer Special, freshly prepared in our Indian kitchen."},
            {"Veg Family Platter", "VEG", "285", "Indian", "Veg Family Platter, freshly prepared in our Indian kitchen."},
        });
        seedRestaurant("Taco Table - Shivaji Nagar", "cravingo.partner.88@example.com", "9110000087", "Fictional demo restaurant. Pure vegetarian Mexican favourites in Shivaji Nagar.", "Shivaji Nagar Main Road", "Shivaji Nagar", 18.54, 73.82900000000001, new String[][] {
            {"Bean Tacos", "VEG", "120", "Mexican", "Bean Tacos, freshly prepared in our Mexican kitchen."},
            {"Veg Burrito", "VEG", "145", "Mexican", "Veg Burrito, freshly prepared in our Mexican kitchen."},
            {"Cheese Quesadilla", "VEG", "170", "Mexican", "Cheese Quesadilla, freshly prepared in our Mexican kitchen."},
            {"Loaded Nachos", "VEG", "195", "Mexican", "Loaded Nachos, freshly prepared in our Mexican kitchen."},
            {"Mexican Rice", "VEG", "220", "Mexican", "Mexican Rice, freshly prepared in our Mexican kitchen."},
            {"Corn Salad", "VEG", "245", "Mexican", "Corn Salad, freshly prepared in our Mexican kitchen."},
            {"Paneer Special", "VEG", "270", "Mexican", "Paneer Special, freshly prepared in our Mexican kitchen."},
            {"Veg Family Platter", "VEG", "295", "Mexican", "Veg Family Platter, freshly prepared in our Mexican kitchen."},
        });
        seedRestaurant("Green Bowl - Shivaji Nagar", "cravingo.partner.89@example.com", "9110000088", "Fictional demo restaurant. Pure vegetarian Healthy favourites in Shivaji Nagar.", "Shivaji Nagar Main Road", "Shivaji Nagar", 18.54, 73.836, new String[][] {
            {"Quinoa Salad", "VEG", "130", "Healthy", "Quinoa Salad, freshly prepared in our Healthy kitchen."},
            {"Chickpea Bowl", "VEG", "155", "Healthy", "Chickpea Bowl, freshly prepared in our Healthy kitchen."},
            {"Paneer Protein Bowl", "VEG", "180", "Healthy", "Paneer Protein Bowl, freshly prepared in our Healthy kitchen."},
            {"Roasted Veg Wrap", "VEG", "205", "Healthy", "Roasted Veg Wrap, freshly prepared in our Healthy kitchen."},
            {"Sprouts Salad", "VEG", "230", "Healthy", "Sprouts Salad, freshly prepared in our Healthy kitchen."},
            {"Brown Rice Bowl", "VEG", "255", "Healthy", "Brown Rice Bowl, freshly prepared in our Healthy kitchen."},
            {"Paneer Special", "VEG", "280", "Healthy", "Paneer Special, freshly prepared in our Healthy kitchen."},
            {"Veg Family Platter", "VEG", "305", "Healthy", "Veg Family Platter, freshly prepared in our Healthy kitchen."},
        });
        seedRestaurant("Chaat Corner - Shivaji Nagar", "cravingo.partner.90@example.com", "9110000089", "Fictional demo restaurant. Pure vegetarian Street Food favourites in Shivaji Nagar.", "Shivaji Nagar Main Road", "Shivaji Nagar", 18.54, 73.843, new String[][] {
            {"Pani Puri", "VEG", "140", "Street Food", "Pani Puri, freshly prepared in our Street Food kitchen."},
            {"Sev Puri", "VEG", "165", "Street Food", "Sev Puri, freshly prepared in our Street Food kitchen."},
            {"Bhel Puri", "VEG", "190", "Street Food", "Bhel Puri, freshly prepared in our Street Food kitchen."},
            {"Pav Bhaji", "VEG", "215", "Street Food", "Pav Bhaji, freshly prepared in our Street Food kitchen."},
            {"Dahi Puri", "VEG", "240", "Street Food", "Dahi Puri, freshly prepared in our Street Food kitchen."},
            {"Aloo Tikki", "VEG", "265", "Street Food", "Aloo Tikki, freshly prepared in our Street Food kitchen."},
            {"Paneer Special", "VEG", "290", "Street Food", "Paneer Special, freshly prepared in our Street Food kitchen."},
            {"Veg Family Platter", "VEG", "315", "Street Food", "Veg Family Platter, freshly prepared in our Street Food kitchen."},
        });
        seedRestaurant("Punjab Kitchen - Deccan", "cravingo.partner.91@example.com", "9110000090", "Fictional demo restaurant. Vegetarian and non-vegetarian North Indian favourites in Deccan.", "Deccan Main Road", "Deccan", 18.545, 73.78, new String[][] {
            {"Paneer Tikka", "VEG", "150", "North Indian", "Paneer Tikka, freshly prepared in our North Indian kitchen."},
            {"Dal Makhani", "VEG", "175", "North Indian", "Dal Makhani, freshly prepared in our North Indian kitchen."},
            {"Chole Masala", "VEG", "200", "North Indian", "Chole Masala, freshly prepared in our North Indian kitchen."},
            {"Jeera Rice", "VEG", "225", "North Indian", "Jeera Rice, freshly prepared in our North Indian kitchen."},
            {"Butter Naan", "VEG", "250", "North Indian", "Butter Naan, freshly prepared in our North Indian kitchen."},
            {"Veg Pulao", "VEG", "275", "North Indian", "Veg Pulao, freshly prepared in our North Indian kitchen."},
            {"Chicken Curry", "NON_VEG", "300", "North Indian", "Chicken Curry, freshly prepared in our North Indian kitchen."},
            {"Chicken Tikka", "NON_VEG", "325", "North Indian", "Chicken Tikka, freshly prepared in our North Indian kitchen."},
        });
        seedRestaurant("Dosa Garden - Deccan", "cravingo.partner.92@example.com", "9110000091", "Fictional demo restaurant. Vegetarian and non-vegetarian South Indian favourites in Deccan.", "Deccan Main Road", "Deccan", 18.545, 73.787, new String[][] {
            {"Masala Dosa", "VEG", "90", "South Indian", "Masala Dosa, freshly prepared in our South Indian kitchen."},
            {"Idli Sambar", "VEG", "115", "South Indian", "Idli Sambar, freshly prepared in our South Indian kitchen."},
            {"Medu Vada", "VEG", "140", "South Indian", "Medu Vada, freshly prepared in our South Indian kitchen."},
            {"Onion Uttapam", "VEG", "165", "South Indian", "Onion Uttapam, freshly prepared in our South Indian kitchen."},
            {"Lemon Rice", "VEG", "190", "South Indian", "Lemon Rice, freshly prepared in our South Indian kitchen."},
            {"Curd Rice", "VEG", "215", "South Indian", "Curd Rice, freshly prepared in our South Indian kitchen."},
            {"Chicken Chettinad", "NON_VEG", "240", "South Indian", "Chicken Chettinad, freshly prepared in our South Indian kitchen."},
            {"Egg Dosa", "NON_VEG", "265", "South Indian", "Egg Dosa, freshly prepared in our South Indian kitchen."},
        });
        seedRestaurant("Basil Oven - Deccan", "cravingo.partner.93@example.com", "9110000092", "Fictional demo restaurant. Vegetarian and non-vegetarian Italian favourites in Deccan.", "Deccan Main Road", "Deccan", 18.545, 73.794, new String[][] {
            {"Margherita Pizza", "VEG", "100", "Italian", "Margherita Pizza, freshly prepared in our Italian kitchen."},
            {"Pesto Pasta", "VEG", "125", "Italian", "Pesto Pasta, freshly prepared in our Italian kitchen."},
            {"Garlic Bread", "VEG", "150", "Italian", "Garlic Bread, freshly prepared in our Italian kitchen."},
            {"Mushroom Risotto", "VEG", "175", "Italian", "Mushroom Risotto, freshly prepared in our Italian kitchen."},
            {"Veg Lasagna", "VEG", "200", "Italian", "Veg Lasagna, freshly prepared in our Italian kitchen."},
            {"Arrabbiata Pasta", "VEG", "225", "Italian", "Arrabbiata Pasta, freshly prepared in our Italian kitchen."},
            {"Chicken Pizza", "NON_VEG", "250", "Italian", "Chicken Pizza, freshly prepared in our Italian kitchen."},
            {"Chicken Alfredo", "NON_VEG", "275", "Italian", "Chicken Alfredo, freshly prepared in our Italian kitchen."},
        });
        seedRestaurant("Wok House - Deccan", "cravingo.partner.94@example.com", "9110000093", "Fictional demo restaurant. Vegetarian and non-vegetarian Chinese favourites in Deccan.", "Deccan Main Road", "Deccan", 18.545, 73.801, new String[][] {
            {"Veg Noodles", "VEG", "110", "Chinese", "Veg Noodles, freshly prepared in our Chinese kitchen."},
            {"Veg Fried Rice", "VEG", "135", "Chinese", "Veg Fried Rice, freshly prepared in our Chinese kitchen."},
            {"Veg Manchurian", "VEG", "160", "Chinese", "Veg Manchurian, freshly prepared in our Chinese kitchen."},
            {"Spring Rolls", "VEG", "185", "Chinese", "Spring Rolls, freshly prepared in our Chinese kitchen."},
            {"Chilli Paneer", "VEG", "210", "Chinese", "Chilli Paneer, freshly prepared in our Chinese kitchen."},
            {"Schezwan Rice", "VEG", "235", "Chinese", "Schezwan Rice, freshly prepared in our Chinese kitchen."},
            {"Chilli Chicken", "NON_VEG", "260", "Chinese", "Chilli Chicken, freshly prepared in our Chinese kitchen."},
            {"Chicken Noodles", "NON_VEG", "285", "Chinese", "Chicken Noodles, freshly prepared in our Chinese kitchen."},
        });
        seedRestaurant("Marathi Rasoi - Deccan", "cravingo.partner.95@example.com", "9110000094", "Fictional demo restaurant. Vegetarian and non-vegetarian Maharashtrian favourites in Deccan.", "Deccan Main Road", "Deccan", 18.545, 73.808, new String[][] {
            {"Misal Pav", "VEG", "120", "Maharashtrian", "Misal Pav, freshly prepared in our Maharashtrian kitchen."},
            {"Vada Pav", "VEG", "145", "Maharashtrian", "Vada Pav, freshly prepared in our Maharashtrian kitchen."},
            {"Kanda Poha", "VEG", "170", "Maharashtrian", "Kanda Poha, freshly prepared in our Maharashtrian kitchen."},
            {"Sabudana Khichdi", "VEG", "195", "Maharashtrian", "Sabudana Khichdi, freshly prepared in our Maharashtrian kitchen."},
            {"Pithla Bhakri", "VEG", "220", "Maharashtrian", "Pithla Bhakri, freshly prepared in our Maharashtrian kitchen."},
            {"Veg Thali", "VEG", "245", "Maharashtrian", "Veg Thali, freshly prepared in our Maharashtrian kitchen."},
            {"Chicken Kolhapuri", "NON_VEG", "270", "Maharashtrian", "Chicken Kolhapuri, freshly prepared in our Maharashtrian kitchen."},
            {"Mutton Thali", "NON_VEG", "295", "Maharashtrian", "Mutton Thali, freshly prepared in our Maharashtrian kitchen."},
        });
        seedRestaurant("Burger Studio - Deccan", "cravingo.partner.96@example.com", "9110000095", "Fictional demo restaurant. Vegetarian and non-vegetarian American favourites in Deccan.", "Deccan Main Road", "Deccan", 18.545, 73.815, new String[][] {
            {"Veg Burger", "VEG", "130", "American", "Veg Burger, freshly prepared in our American kitchen."},
            {"Paneer Burger", "VEG", "155", "American", "Paneer Burger, freshly prepared in our American kitchen."},
            {"French Fries", "VEG", "180", "American", "French Fries, freshly prepared in our American kitchen."},
            {"Onion Rings", "VEG", "205", "American", "Onion Rings, freshly prepared in our American kitchen."},
            {"Mac and Cheese", "VEG", "230", "American", "Mac and Cheese, freshly prepared in our American kitchen."},
            {"Corn Burger", "VEG", "255", "American", "Corn Burger, freshly prepared in our American kitchen."},
            {"Chicken Burger", "NON_VEG", "280", "American", "Chicken Burger, freshly prepared in our American kitchen."},
            {"Chicken Wings", "NON_VEG", "305", "American", "Chicken Wings, freshly prepared in our American kitchen."},
        });
        seedRestaurant("Dum Kitchen - Deccan", "cravingo.partner.97@example.com", "9110000096", "Fictional demo restaurant. Vegetarian and non-vegetarian Indian favourites in Deccan.", "Deccan Main Road", "Deccan", 18.545, 73.822, new String[][] {
            {"Veg Biryani", "VEG", "140", "Indian", "Veg Biryani, freshly prepared in our Indian kitchen."},
            {"Paneer Biryani", "VEG", "165", "Indian", "Paneer Biryani, freshly prepared in our Indian kitchen."},
            {"Dal Khichdi", "VEG", "190", "Indian", "Dal Khichdi, freshly prepared in our Indian kitchen."},
            {"Veg Kebab", "VEG", "215", "Indian", "Veg Kebab, freshly prepared in our Indian kitchen."},
            {"Raita", "VEG", "240", "Indian", "Raita, freshly prepared in our Indian kitchen."},
            {"Jeera Aloo", "VEG", "265", "Indian", "Jeera Aloo, freshly prepared in our Indian kitchen."},
            {"Chicken Biryani", "NON_VEG", "290", "Indian", "Chicken Biryani, freshly prepared in our Indian kitchen."},
            {"Mutton Biryani", "NON_VEG", "315", "Indian", "Mutton Biryani, freshly prepared in our Indian kitchen."},
        });
        seedRestaurant("Taco Table - Deccan", "cravingo.partner.98@example.com", "9110000097", "Fictional demo restaurant. Vegetarian and non-vegetarian Mexican favourites in Deccan.", "Deccan Main Road", "Deccan", 18.545, 73.82900000000001, new String[][] {
            {"Bean Tacos", "VEG", "150", "Mexican", "Bean Tacos, freshly prepared in our Mexican kitchen."},
            {"Veg Burrito", "VEG", "175", "Mexican", "Veg Burrito, freshly prepared in our Mexican kitchen."},
            {"Cheese Quesadilla", "VEG", "200", "Mexican", "Cheese Quesadilla, freshly prepared in our Mexican kitchen."},
            {"Loaded Nachos", "VEG", "225", "Mexican", "Loaded Nachos, freshly prepared in our Mexican kitchen."},
            {"Mexican Rice", "VEG", "250", "Mexican", "Mexican Rice, freshly prepared in our Mexican kitchen."},
            {"Corn Salad", "VEG", "275", "Mexican", "Corn Salad, freshly prepared in our Mexican kitchen."},
            {"Chicken Tacos", "NON_VEG", "300", "Mexican", "Chicken Tacos, freshly prepared in our Mexican kitchen."},
            {"Chicken Burrito", "NON_VEG", "325", "Mexican", "Chicken Burrito, freshly prepared in our Mexican kitchen."},
        });
        seedRestaurant("Green Bowl - Deccan", "cravingo.partner.99@example.com", "9110000098", "Fictional demo restaurant. Vegetarian and non-vegetarian Healthy favourites in Deccan.", "Deccan Main Road", "Deccan", 18.545, 73.836, new String[][] {
            {"Quinoa Salad", "VEG", "90", "Healthy", "Quinoa Salad, freshly prepared in our Healthy kitchen."},
            {"Chickpea Bowl", "VEG", "115", "Healthy", "Chickpea Bowl, freshly prepared in our Healthy kitchen."},
            {"Paneer Protein Bowl", "VEG", "140", "Healthy", "Paneer Protein Bowl, freshly prepared in our Healthy kitchen."},
            {"Roasted Veg Wrap", "VEG", "165", "Healthy", "Roasted Veg Wrap, freshly prepared in our Healthy kitchen."},
            {"Sprouts Salad", "VEG", "190", "Healthy", "Sprouts Salad, freshly prepared in our Healthy kitchen."},
            {"Brown Rice Bowl", "VEG", "215", "Healthy", "Brown Rice Bowl, freshly prepared in our Healthy kitchen."},
            {"Grilled Chicken Bowl", "NON_VEG", "240", "Healthy", "Grilled Chicken Bowl, freshly prepared in our Healthy kitchen."},
            {"Chicken Wrap", "NON_VEG", "265", "Healthy", "Chicken Wrap, freshly prepared in our Healthy kitchen."},
        });
        seedRestaurant("Chaat Corner - Deccan", "cravingo.partner.100@example.com", "9110000099", "Fictional demo restaurant. Vegetarian and non-vegetarian Street Food favourites in Deccan.", "Deccan Main Road", "Deccan", 18.545, 73.843, new String[][] {
            {"Pani Puri", "VEG", "100", "Street Food", "Pani Puri, freshly prepared in our Street Food kitchen."},
            {"Sev Puri", "VEG", "125", "Street Food", "Sev Puri, freshly prepared in our Street Food kitchen."},
            {"Bhel Puri", "VEG", "150", "Street Food", "Bhel Puri, freshly prepared in our Street Food kitchen."},
            {"Pav Bhaji", "VEG", "175", "Street Food", "Pav Bhaji, freshly prepared in our Street Food kitchen."},
            {"Dahi Puri", "VEG", "200", "Street Food", "Dahi Puri, freshly prepared in our Street Food kitchen."},
            {"Aloo Tikki", "VEG", "225", "Street Food", "Aloo Tikki, freshly prepared in our Street Food kitchen."},
            {"Egg Roll", "NON_VEG", "250", "Street Food", "Egg Roll, freshly prepared in our Street Food kitchen."},
            {"Chicken Roll", "NON_VEG", "275", "Street Food", "Chicken Roll, freshly prepared in our Street Food kitchen."},
        });
        User admin = users.findAll().stream().filter(u -> "ADMIN".equals(u.getRole().getRoleName())).findFirst().orElseThrow();
        if (!addresses.findAll().isEmpty()) return;
        UserAddress address = new UserAddress();
        address.setUser(admin);
        address.setHouseNo("101");
        address.setBuildingName("Demo Apartments");
        address.setStreet("JM Road");
        address.setArea("Shivaji Nagar");
        address.setCity("Pune");
        address.setState("Maharashtra");
        address.setPincode(411005L);
        address.setAddressType("HOME");
        address.setLatitude(18.525);
        address.setLongitude(73.849);
        addresses.save(address);
    }
    private void seedRestaurant(String name, String email, String phone, String description,
            String street, String area, double latitude, double longitude, String[][] menu) {
        Restaurant restaurant = restaurants.findAll().stream()
                .filter(r -> email.equals(r.getEmail())).findFirst().orElse(null);
        if (restaurant == null) {
            restaurant = new Restaurant();
            restaurant.setName(name);
            restaurant.setEmail(email);
            restaurant.setPhone(phone);
            restaurant.setDescription(description);
            restaurant.setOpen(true);
            restaurants.save(restaurant);
        }
        final Restaurant owner = restaurant;
        if (restaurantAddresses.findAll().stream().noneMatch(a -> a.getRestaurant().getId().equals(owner.getId()))) {
            RestaurantAddress dispatch = new RestaurantAddress();
            dispatch.setRestaurant(owner);
            dispatch.setShopNo(1);
            dispatch.setStreet(street);
            dispatch.setArea(area);
            dispatch.setCity("Pune");
            dispatch.setState("Maharashtra");
            dispatch.setPincode("411005");
            dispatch.setLatitude(latitude);
            dispatch.setLongitude(longitude);
            restaurantAddresses.save(dispatch);
        }
        var existing = foods.findAll();
        for (String[] dish : menu) {
            if (existing.stream().anyMatch(f -> f.getRestaurant().getId().equals(owner.getId())
                    && dish[0].equalsIgnoreCase(f.getFoodname()))) continue;
            FoodItem food = new FoodItem();
            food.setFoodname(dish[0]);
            food.setFoodtype(dish[1]);
            food.setPrice(Double.parseDouble(dish[2]));
            food.setCuisine(dish[3]);
            food.setDescription(dish[4]);
            food.setAvailable(true);
            food.setRestaurant(owner);
            foods.save(food);
        }
    }

}
