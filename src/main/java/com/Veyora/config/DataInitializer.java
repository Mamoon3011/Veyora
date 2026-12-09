package com.Veyora.config;

import com.Veyora.entity.Category;
import com.Veyora.entity.Product;
import com.Veyora.repository.CategoryRepository;
import com.Veyora.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class DataInitializer {

    private record SeedProduct(String name, String description, String price, int stock,
                               String category, String imageUrl) {
    }

    @Bean
    CommandLineRunner seedDemoData(
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            @Value("${app.seed-demo-data:true}") boolean seedDemoData) {

        return args -> {
            if (!seedDemoData) {
                return;
            }

            List<String> categoryNames = List.of(
                    "Electronics",
                    "Home & Living",
                    "Fashion & Accessories",
                    "Personal Care",
                    "Lifestyle & Stationery"
            );

            Map<String, Category> categories = new LinkedHashMap<>();
            for (String categoryName : categoryNames) {
                Category category = categoryRepository.findByCategoryNameIgnoreCase(categoryName)
                        .orElseGet(() -> categoryRepository.save(new Category(categoryName)));
                categories.put(categoryName, category);
            }

            List<SeedProduct> products = List.of(
                    new SeedProduct("Wireless Earbuds", "Compact wireless earbuds with a charging case for everyday listening.", "1499.00", 50, "Electronics", "/images/products/wireless-earbuds.webp"),
                    new SeedProduct("Bluetooth Speaker", "Portable wireless speaker with clear sound for home and travel.", "1799.00", 40, "Electronics", "/images/products/bluetooth-speaker.webp"),
                    new SeedProduct("Smart Watch", "Minimal smart watch for notifications, activity and daily timekeeping.", "2999.00", 30, "Electronics", "/images/products/smart-watch.webp"),
                    new SeedProduct("20W Fast Charger", "Compact 20W wall charger with a USB-C charging cable.", "699.00", 60, "Electronics", "/images/products/fast-charger.webp"),
                    new SeedProduct("10,000mAh Power Bank", "Slim 10,000mAh portable power bank for charging on the move.", "1299.00", 45, "Electronics", "/images/products/power-bank.webp"),
                    new SeedProduct("Wireless Keyboard & Mouse", "Comfortable compact wireless keyboard and mouse set for your desk.", "1599.00", 35, "Electronics", "/images/products/wireless-keyboard-mouse.webp"),

                    new SeedProduct("Minimal Table Lamp", "Warm, understated table lamp for a desk, bedside or reading corner.", "1299.00", 25, "Home & Living", "/images/products/table-lamp.webp"),
                    new SeedProduct("Decorative Cushion Set", "Soft neutral cushion covers that add a calm accent to your living space.", "899.00", 40, "Home & Living", "/images/products/cushion-set.webp"),
                    new SeedProduct("Storage Organizer", "Fabric storage box for keeping shelves, wardrobes and desks tidy.", "599.00", 50, "Home & Living", "/images/products/storage-organizer.webp"),
                    new SeedProduct("Insulated Water Bottle", "Reusable insulated bottle for keeping drinks handy throughout the day.", "799.00", 45, "Home & Living", "/images/products/insulated-water-bottle.webp"),
                    new SeedProduct("Ceramic Coffee Mug Set", "A simple two-piece ceramic mug set for everyday tea and coffee.", "699.00", 60, "Home & Living", "/images/products/coffee-mug-set.webp"),
                    new SeedProduct("Kitchen Storage Containers", "Reusable containers for neatly storing pantry and kitchen essentials.", "999.00", 40, "Home & Living", "/images/products/kitchen-storage-containers.webp"),

                    new SeedProduct("Classic Cotton T-Shirt", "Everyday cotton T-shirt with a clean, versatile fit.", "799.00", 70, "Fashion & Accessories", "/images/products/cotton-tshirt.webp"),
                    new SeedProduct("Everyday Backpack", "Practical backpack with a clean profile for work, study and travel.", "1499.00", 40, "Fashion & Accessories", "/images/products/everyday-backpack.webp"),
                    new SeedProduct("Minimal Wallet", "Compact everyday wallet with a simple design and useful card slots.", "699.00", 60, "Fashion & Accessories", "/images/products/minimal-wallet.webp"),
                    new SeedProduct("Classic Sunglasses", "Lightweight classic sunglasses for daily outdoor use.", "999.00", 50, "Fashion & Accessories", "/images/products/sunglasses.webp"),
                    new SeedProduct("Casual Sneakers", "Versatile casual sneakers designed for everyday comfort.", "2199.00", 35, "Fashion & Accessories", "/images/products/casual-sneakers.webp"),
                    new SeedProduct("Analog Wristwatch", "Classic analog wristwatch with a clean dial and understated strap.", "1899.00", 45, "Fashion & Accessories", "/images/products/analog-watch.webp"),

                    new SeedProduct("Men's Grooming Kit", "A practical grooming kit with everyday personal-care tools.", "1499.00", 40, "Personal Care", "/images/products/grooming-kit.webp"),
                    new SeedProduct("Hair Dryer", "Compact hair dryer for convenient everyday styling.", "1199.00", 35, "Personal Care", "/images/products/hair-dryer.webp"),
                    new SeedProduct("Facial Cleanser", "Gentle daily facial cleanser for a simple skincare routine.", "399.00", 60, "Personal Care", "/images/products/facial-cleanser.webp"),
                    new SeedProduct("Moisturizing Cream", "Daily moisturizing cream for a simple skin-care routine.", "499.00", 50, "Personal Care", "/images/products/moisturizing-cream.webp"),
                    new SeedProduct("Electric Trimmer", "Rechargeable electric trimmer for everyday grooming.", "999.00", 45, "Personal Care", "/images/products/electric-trimmer.webp"),
                    new SeedProduct("Travel Toiletry Kit", "Compact zip pouch for keeping travel-size personal-care items together.", "599.00", 40, "Personal Care", "/images/products/toiletry-kit.webp"),

                    new SeedProduct("Premium Notebook", "Hard-cover notebook for notes, planning and everyday ideas.", "299.00", 80, "Lifestyle & Stationery", "/images/products/premium-notebook.webp"),
                    new SeedProduct("Executive Pen Set", "A neat pen set for writing at work, school or home.", "499.00", 70, "Lifestyle & Stationery", "/images/products/pen-set.webp"),
                    new SeedProduct("Desk Organizer", "Compact organizer to keep stationery and small desk items in place.", "699.00", 60, "Lifestyle & Stationery", "/images/products/desk-organizer.webp"),
                    new SeedProduct("Travel Toiletry Pouch", "Lightweight travel pouch for cables, toiletries or small essentials.", "599.00", 50, "Lifestyle & Stationery", "/images/products/travel-toiletry-pouch.webp"),
                    new SeedProduct("Reusable Travel Bottle", "Reusable bottle with a simple design for daily use and travel.", "649.00", 55, "Lifestyle & Stationery", "/images/products/reusable-bottle.webp"),
                    new SeedProduct("Laptop Sleeve", "Protective padded sleeve for carrying a laptop between places.", "899.00", 40, "Lifestyle & Stationery", "/images/products/laptop-sleeve.webp")
            );

            for (SeedProduct seed : products) {
                Product existing = productRepository.findFirstByNameIgnoreCase(seed.name()).orElse(null);
                if (existing != null) {
                    // Do not overwrite stock or price for products already in use; add only a missing image.
                    if (existing.getImageUrl() == null || existing.getImageUrl().isBlank()) {
                        existing.setImageUrl(seed.imageUrl());
                        productRepository.save(existing);
                    }
                    continue;
                }

                Product product = new Product(
                        seed.name(), seed.description(), new BigDecimal(seed.price()),
                        seed.stock(), categories.get(seed.category()));
                product.setImageUrl(seed.imageUrl());
                productRepository.save(product);
            }

            // Add photos to the original starter-catalogue rows without changing their details.
            Map<String, String> legacyImages = Map.of(
                    "Wireless Headphones", "/images/products/wireless-earbuds.webp",
                    "USB-C Charger", "/images/products/fast-charger.webp",
                    "Gaming Mouse", "/images/products/wireless-keyboard-mouse.webp",
                    "Gaming Mouse Pro", "/images/products/wireless-keyboard-mouse.webp",
                    "Veyora Smart Watch", "/images/products/smart-watch.webp"
            );
            for (Map.Entry<String, String> legacyImage : legacyImages.entrySet()) {
                productRepository.findFirstByNameIgnoreCase(legacyImage.getKey()).ifPresent(existing -> {
                    if (existing.getImageUrl() == null || existing.getImageUrl().isBlank()) {
                        existing.setImageUrl(legacyImage.getValue());
                        productRepository.save(existing);
                    }
                });
            }
        };
    }
}
