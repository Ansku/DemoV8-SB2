package com.demo.application.data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import com.demo.application.data.User.Role;

public class MockDataGenerator {
    private static final Random random = new Random(1);

    private static final String[] categoryNames = new String[] {
            "Children's books", "Best sellers", "Romance", "Mystery",
            "Thriller", "Sci-fi", "Non-fiction", "Cookbooks" };

    private static String[] word1 = new String[] { "The art of", "Mastering",
            "The secrets of", "Avoiding", "For fun and profit: ",
            "How to fail at", "10 important facts about",
            "The ultimate guide to", "Book of", "Surviving", "Encyclopedia of",
            "Very much", "Learning the basics of", "The cheap way to",
            "Being awesome at", "The life changer:", "The Vaadin way:",
            "Becoming one with", "Beginners guide to",
            "The complete visual guide to", "The mother of all references:" };

    private static String[] word2 = new String[] { "gardening",
            "living a healthy life", "designing tree houses", "home security",
            "intergalaxy travel", "meditation", "ice hockey",
            "children's education", "computer programming", "Vaadin TreeTable",
            "winter bathing", "playing the cello", "dummies", "rubber bands",
            "feeling down", "debugging", "running barefoot",
            "speaking to a big audience", "creating software", "giant needles",
            "elephants", "keeping your wife happy" };

    public static List<Category> createCategories() {
        List<Category> categories = new ArrayList<>();
        for (String name : categoryNames) {
            Category c = createCategory(name);
            categories.add(c);
        }
        return categories;
    }

    public static List<Product> createProducts(List<Category> categories) {
        List<Product> products = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            Product p = createProduct(categories);
            products.add(p);
        }

        return products;
    }

    public static String createMessage() {
        return "System update complete";
    }

    public static List<User> createUsers() {
        List<User> users = new ArrayList<>();
        Set<String> usernames = new HashSet<>();
        {
            // Guest user
            String username = "Guest";
            User user = new User();
            user.setUsername(username);
            user.setPasswd("guest");
            user.setRole(Role.GUEST);
            users.add(user);
            usernames.add(username);
        }
        for (Integer i = 0; i < 10; i++) {
            String username = "User" + i;
            if (usernames.contains(username)) {
                continue;
            }
            User user = new User();
            user.setUsername(username);
            user.setPasswd("user" + i);
            user.setRole(Role.USER);
            users.add(user);
            usernames.add(username);
        }
        String[] adminNames = { "Admin", "Super" };
        for (String adminName : adminNames) {
            if (!usernames.contains(adminName)) {
                User admin = new User();
                admin.setUsername(adminName);
                admin.setPasswd(adminName.toLowerCase());
                admin.setRole(Role.ADMIN);
                users.add(admin);
                usernames.add(adminName);
            }
        }
        return users;
    }

    private static Category createCategory(String name) {
        Category c = new Category();
        c.setName(name);
        return c;
    }

    private static Product createProduct(List<Category> categories) {
        Product p = new Product();
        p.setProductName(generateName());

        BigDecimal price = getPrice();
        p.setPrice(price);
        p.setAvailability(Availability.values()[random
                .nextInt(Availability.values().length)]);
        if (p.getAvailability() == Availability.AVAILABLE) {
            p.setStockCount(random.nextInt(523));
        }

        p.setCategories(getCategory(categories, 1, 2));
        return p;
    }

    private static BigDecimal getPrice() {
        return BigDecimal.valueOf((random.nextInt(250) + 50) / 10.0);
    }

    private static Set<Category> getCategory(List<Category> categories, int min,
            int max) {
        int nr = random.nextInt(max) + min;
        HashSet<Category> productCategories = new HashSet<>();
        for (int i = 0; i < nr; i++) {
            productCategories
                    .add(categories.get(random.nextInt(categories.size())));
        }

        return productCategories;
    }

    private static String generateName() {
        return word1[random.nextInt(word1.length)] + " "
                + word2[random.nextInt(word2.length)];
    }

}
