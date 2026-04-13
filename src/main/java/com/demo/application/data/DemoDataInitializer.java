package com.demo.application.data;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.demo.application.repository.CategoryRepository;
import com.demo.application.repository.MessageRepository;
import com.demo.application.repository.ProductRepository;
import com.demo.application.repository.UserRepository;
import com.demo.application.util.SanitizationUtil;

/**
 * Initializes demo data in the database if the database is empty.
 * <p>
 * Uses transactional methods for data insertion. Because of that, the methods
 * must be triggered from outside of this class.
 */
@Component
public class DemoDataInitializer {

    private static final Logger LOGGER = LoggerFactory
            .getLogger(DemoDataInitializer.class);

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final MessageRepository messageRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataInitializer(ProductRepository productRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository,
            MessageRepository messageRepository,
            PasswordEncoder passwordEncoder) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.messageRepository = messageRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Initializes products, categories, and messages if the respective tables
     * are empty.
     */
    @Transactional
    public void initProductsAndCategoriesTransactional() {
        if (productRepository.count() == 0 && categoryRepository.count() == 0) {
            LOGGER.info("demo_data_init_start");
            List<Category> categories = MockDataGenerator.createCategories();
            for (Category category : categories) {
                // Sanitize category name for user-facing HTML
                category.setName(
                        SanitizationUtil.sanitizeHtml(category.getName()));
            }
            categoryRepository.saveAll(categories);
            LOGGER.debug("demo_data_categories_saved count={}",
                    categories.size());

            List<Product> products = MockDataGenerator
                    .createProducts(categories);
            for (Product product : products) {
                // Sanitize product name for user-facing HTML
                product.setProductName(SanitizationUtil
                        .sanitizeHtml(product.getProductName()));
            }
            productRepository.saveAll(products);
            LOGGER.debug("demo_data_products_saved count={}", products.size());

            // Sanitize message content for user-facing HTML
            Message message = new Message(
                    SanitizationUtil
                            .sanitizeHtml(MockDataGenerator.createMessage()),
                    LocalDateTime.now());
            messageRepository.save(message);
            LOGGER.debug("demo_data_message_saved");
            LOGGER.info("demo_data_init_complete");
        }
    }

    /**
     * Initializes users if the user table is empty.
     * <p>
     * Checked independently from products/categories so the user table is
     * always populated even if other tables already contain data.
     */
    @Transactional
    public void initUsersTransactional() {
        long userCount = userRepository.count();
        if (userCount == 0) {
            LOGGER.info("demo_data_users_init_start");
            List<User> users = MockDataGenerator.createUsers();
            for (User user : users) {
                // Sanitize username for user-facing HTML
                user.setUsername(
                        SanitizationUtil.sanitizeHtml(user.getUsername()));
                // Hash the plaintext password with BCrypt before persisting
                user.setPasswd(passwordEncoder.encode(user.getPasswd()));
            }
            userRepository.saveAll(users);
            LOGGER.info("demo_data_users_saved count={}", users.size());
        } else {
            LOGGER.debug("demo_data_users_skipped count={}", userCount);
        }
    }
}
