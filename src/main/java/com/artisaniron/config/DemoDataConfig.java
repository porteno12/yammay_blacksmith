package com.artisaniron.config;

import com.artisaniron.model.ContactMessage;
import com.artisaniron.model.InquiryRequest;
import com.artisaniron.model.Product;
import com.artisaniron.repository.ContactMessageRepository;
import com.artisaniron.repository.InquiryRequestRepository;
import com.artisaniron.repository.ProductRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory repositories for the demo profile (firebase.enabled=false).
 * They never touch Firebase, and everything resets on restart.
 */
@Configuration
@ConditionalOnProperty(name = "firebase.enabled", havingValue = "false")
public class DemoDataConfig {

    @Bean
    public ProductRepository productRepository() {
        DemoProductRepository repository = new DemoProductRepository();
        getDemoProducts().forEach(repository::save);
        return repository;
    }

    @Bean
    public ContactMessageRepository contactMessageRepository() {
        return new DemoContactMessageRepository();
    }

    @Bean
    public InquiryRequestRepository inquiryRequestRepository() {
        return new DemoInquiryRequestRepository();
    }

    private static String idOrNew(String id) {
        return id == null || id.isEmpty() ? UUID.randomUUID().toString() : id;
    }

    static class DemoProductRepository extends ProductRepository {
        private final Map<String, Product> products = new ConcurrentHashMap<>();

        DemoProductRepository() {
            super(null);
        }

        @Override
        public List<Product> findAll() {
            List<Product> all = new ArrayList<>(products.values());
            all.sort(Comparator.comparing(Product::getSortOrder));
            return all;
        }

        @Override
        public Optional<Product> findById(String id) {
            return Optional.ofNullable(products.get(id));
        }

        @Override
        public Optional<Product> findBySlug(String slug) {
            return findAll().stream().filter(p -> slug.equals(p.getSlug())).findFirst();
        }

        @Override
        public List<Product> findByCategory(String categorySlug) {
            return findAll().stream().filter(p -> categorySlug.equals(p.getCategorySlug())).toList();
        }

        @Override
        public Product save(Product product) {
            product.setId(idOrNew(product.getId()));
            products.put(product.getId(), product);
            return product;
        }

        @Override
        public void delete(String id) {
            products.remove(id);
        }
    }

    static class DemoContactMessageRepository extends ContactMessageRepository {
        private final Map<String, ContactMessage> messages = new ConcurrentHashMap<>();

        DemoContactMessageRepository() {
            super(null);
        }

        @Override
        public List<ContactMessage> findAll() {
            List<ContactMessage> all = new ArrayList<>(messages.values());
            all.sort(Comparator.comparing(ContactMessage::getSubmittedAt));
            return all;
        }

        @Override
        public ContactMessage save(ContactMessage message) {
            message.setId(idOrNew(message.getId()));
            messages.put(message.getId(), message);
            return message;
        }

        @Override
        public void markAsRead(String id) {
            messages.computeIfPresent(id, (key, message) -> {
                message.setRead(true);
                return message;
            });
        }
    }

    static class DemoInquiryRequestRepository extends InquiryRequestRepository {
        private final Map<String, InquiryRequest> inquiries = new ConcurrentHashMap<>();

        DemoInquiryRequestRepository() {
            super(null);
        }

        @Override
        public List<InquiryRequest> findAll() {
            List<InquiryRequest> all = new ArrayList<>(inquiries.values());
            all.sort(Comparator.comparing(InquiryRequest::getSubmittedAt));
            return all;
        }

        @Override
        public InquiryRequest save(InquiryRequest inquiry) {
            inquiry.setId(idOrNew(inquiry.getId()));
            inquiries.put(inquiry.getId(), inquiry);
            return inquiry;
        }

        @Override
        public void markAsRead(String id) {
            inquiries.computeIfPresent(id, (key, inquiry) -> {
                inquiry.setRead(true);
                return inquiry;
            });
        }

        @Override
        public void updateStatus(String id, String status) {
            inquiries.computeIfPresent(id, (key, inquiry) -> {
                inquiry.setStatus(status);
                return inquiry;
            });
        }
    }

    private static List<Product> getDemoProducts() {
        List<Product> products = new ArrayList<>();

        products.add(createDemoProduct(
            "1", "ornate-gate-black", "שער כניסה מעוצב", "gates",
            "שער ברזל שחור מעוצב בדוגמות מסורתיות עם טיפולי זהב",
            "ברזל חור, זהב שחור", 4500.00
        ));

        products.add(createDemoProduct(
            "2", "spiral-railing-gold", "מעקה ספירלי זהב", "railings",
            "מעקה ברזל משולב בעיצוב ספירלי עם דגש זהוב",
            "ברזל טוי, זהב אמיתי", 3200.00
        ));

        products.add(createDemoProduct(
            "3", "garden-arch", "קשת גן עתיקה", "decor",
            "קשת ברזל לתחתוני גן בעיצוב אירופאי קלאסי",
            "ברזל מכופף, חציבה ידנית", 2800.00
        ));

        return products;
    }

    private static Product createDemoProduct(String id, String slug, String name, String category,
                                      String description, String materials, double price) {
        Product product = new Product();
        product.setId(id);
        product.setSlug(slug);
        product.setName(name);
        product.setDescription(description);
        product.setMaterials(materials);
        product.setPrice(price);
        product.setCategorySlug(category);
        product.setFeatured(true);
        product.setSortOrder(Integer.parseInt(id));
        product.setCreatedAt(System.currentTimeMillis());

        // Create a simple demo image (light gray placeholder)
        String demoImageBase64 = createPlaceholderImage();
        product.setImageBase64(demoImageBase64);

        return product;
    }

    private static String createPlaceholderImage() {
        // Light gray 100x100 PNG placeholder
        return "iVBORw0KGgoAAAANSUhEUgAAAGQAAABkCAIAAAD/gAIDAAAAnklEQVR42u3QMQEAAAwCIPunNIoV9u2BCKScRYEsWbJkyZKlQJYsWbJkyVIgS5YsWbJkKZAlS5YsWbIUyJIlS5YsWQpkyZIlS5YsBbJkyZIlS5YCWbJkyZIlS4EsWbJkyZKlQJYsWbJkyVIgS5YsWbJkKZAlS5YsWbIUyJIlS5YsWQpkyZIlS5YsBbJkyZIlS5YCWbJkyZIlS4EsWd8GpOaP+8yP+5YAAAAASUVORK5CYII=";
    }
}
