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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Adds an extra curated catalogue without changing existing products, stock, orders or payments. */
@Configuration
public class AdditionalCatalogueInitializer {
    private record SeedProduct(String name, String description, String price, int stock, String category, String imageUrl) {}

    @Bean
    CommandLineRunner seedAdditionalCatalogue(CategoryRepository categoryRepository, ProductRepository productRepository,
                                               @Value("${app.seed-demo-data:true}") boolean seedDemoData) {
        return args -> {
            if (!seedDemoData) return;

            Map<String, Category> categories = new HashMap<>();
            Set<String> existingNames = new HashSet<>();
            for (Product product : productRepository.findAll()) {
                if (product.getName() != null) existingNames.add(normalize(product.getName()));
            }

            Category category_35 = categoryRepository.findByCategoryNameIgnoreCase("Sports & Fitness")
                    .orElseGet(() -> categoryRepository.save(new Category("Sports & Fitness")));
            categories.put("Sports & Fitness", category_35);

            Category category_39 = categoryRepository.findByCategoryNameIgnoreCase("Kids & Baby")
                    .orElseGet(() -> categoryRepository.save(new Category("Kids & Baby")));
            categories.put("Kids & Baby", category_39);

            Category category_43 = categoryRepository.findByCategoryNameIgnoreCase("Pet Supplies")
                    .orElseGet(() -> categoryRepository.save(new Category("Pet Supplies")));
            categories.put("Pet Supplies", category_43);

            Category category_47 = categoryRepository.findByCategoryNameIgnoreCase("Books & Learning")
                    .orElseGet(() -> categoryRepository.save(new Category("Books & Learning")));
            categories.put("Books & Learning", category_47);

            Category category_51 = categoryRepository.findByCategoryNameIgnoreCase("Travel & Luggage")
                    .orElseGet(() -> categoryRepository.save(new Category("Travel & Luggage")));
            categories.put("Travel & Luggage", category_51);

            Category category_55 = categoryRepository.findByCategoryNameIgnoreCase("Automotive Accessories")
                    .orElseGet(() -> categoryRepository.save(new Category("Automotive Accessories")));
            categories.put("Automotive Accessories", category_55);

            Category category_59 = categoryRepository.findByCategoryNameIgnoreCase("Kitchen & Dining")
                    .orElseGet(() -> categoryRepository.save(new Category("Kitchen & Dining")));
            categories.put("Kitchen & Dining", category_59);

            Category category_63 = categoryRepository.findByCategoryNameIgnoreCase("Garden & Outdoor Living")
                    .orElseGet(() -> categoryRepository.save(new Category("Garden & Outdoor Living")));
            categories.put("Garden & Outdoor Living", category_63);

            Category category_67 = categoryRepository.findByCategoryNameIgnoreCase("Gaming & Entertainment")
                    .orElseGet(() -> categoryRepository.save(new Category("Gaming & Entertainment")));
            categories.put("Gaming & Entertainment", category_67);

            Category category_71 = categoryRepository.findByCategoryNameIgnoreCase("Jewellery & Accessories")
                    .orElseGet(() -> categoryRepository.save(new Category("Jewellery & Accessories")));
            categories.put("Jewellery & Accessories", category_71);

            List<SeedProduct> products = List.of(
                    new SeedProduct("Yoga Mat", "Non-slip exercise mat with a comfortable cushioned surface.", "899.00", 45, "Sports & Fitness", "/images/products/expansion/yoga-mat.svg"),
                    new SeedProduct("Adjustable Dumbbell Set", "Space-saving adjustable dumbbells for strength training at home.", "3499.00", 18, "Sports & Fitness", "/images/products/expansion/adjustable-dumbbell-set.svg"),
                    new SeedProduct("Resistance Bands Set", "Multi-resistance exercise bands for stretching and strength workouts.", "599.00", 55, "Sports & Fitness", "/images/products/expansion/resistance-bands-set.svg"),
                    new SeedProduct("Skipping Rope", "Lightweight skipping rope with comfortable grip handles.", "299.00", 60, "Sports & Fitness", "/images/products/expansion/skipping-rope.svg"),
                    new SeedProduct("Gym Duffel Bag", "Durable gym duffel with a spacious main compartment and carry handles.", "1499.00", 25, "Sports & Fitness", "/images/products/expansion/gym-duffel-bag.svg"),
                    new SeedProduct("Stainless Steel Shaker", "Leak-resistant shaker bottle for workout drinks and daily hydration.", "499.00", 50, "Sports & Fitness", "/images/products/expansion/stainless-steel-shaker.svg"),
                    new SeedProduct("Foam Roller", "Textured foam roller for post-workout recovery and stretching.", "799.00", 35, "Sports & Fitness", "/images/products/expansion/foam-roller.svg"),
                    new SeedProduct("Cork Yoga Blocks", "Pair of supportive cork blocks for yoga and mobility practice.", "699.00", 30, "Sports & Fitness", "/images/products/expansion/cork-yoga-blocks.svg"),
                    new SeedProduct("Running Waist Belt", "Lightweight adjustable belt for carrying essentials while running.", "449.00", 40, "Sports & Fitness", "/images/products/expansion/running-waist-belt.svg"),
                    new SeedProduct("Hand Grip Strengthener", "Compact adjustable hand gripper for everyday grip exercises.", "349.00", 65, "Sports & Fitness", "/images/products/expansion/hand-grip-strengthener.svg"),
                    new SeedProduct("Baby Feeding Set", "BPA-free feeding set with a bowl, spoon and easy-grip cup.", "799.00", 25, "Kids & Baby", "/images/products/expansion/baby-feeding-set.svg"),
                    new SeedProduct("Silicone Bib Set", "Easy-clean soft silicone bibs with adjustable neck fasteners.", "499.00", 35, "Kids & Baby", "/images/products/expansion/silicone-bib-set.svg"),
                    new SeedProduct("Soft Baby Blanket", "Gentle lightweight blanket for a cot, stroller or travel.", "899.00", 20, "Kids & Baby", "/images/products/expansion/soft-baby-blanket.svg"),
                    new SeedProduct("Plush Teddy Bear", "Soft plush teddy bear made for cuddles and gifting.", "699.00", 30, "Kids & Baby", "/images/products/expansion/plush-teddy-bear.svg"),
                    new SeedProduct("Wooden Shape Sorter", "Colourful wooden shape sorter for early learning and play.", "599.00", 22, "Kids & Baby", "/images/products/expansion/wooden-shape-sorter.svg"),
                    new SeedProduct("Kids Water Bottle", "Lightweight leak-resistant bottle sized for school and outings.", "399.00", 45, "Kids & Baby", "/images/products/expansion/kids-water-bottle.svg"),
                    new SeedProduct("Building Blocks Set", "Creative building blocks set for hands-on play and imagination.", "999.00", 28, "Kids & Baby", "/images/products/expansion/building-blocks-set.svg"),
                    new SeedProduct("Kids School Backpack", "Comfortable compact backpack with practical everyday compartments.", "1199.00", 24, "Kids & Baby", "/images/products/expansion/kids-school-backpack.svg"),
                    new SeedProduct("Baby Hooded Bath Towel", "Soft absorbent hooded towel for a gentle bath-time routine.", "649.00", 26, "Kids & Baby", "/images/products/expansion/baby-hooded-bath-towel.svg"),
                    new SeedProduct("Kids Night Light", "Gentle warm-glow night light for a cosy bedtime space.", "749.00", 32, "Kids & Baby", "/images/products/expansion/kids-night-light.svg"),
                    new SeedProduct("Cushioned Pet Bed", "Soft supportive pet bed with a removable washable cover.", "1799.00", 18, "Pet Supplies", "/images/products/expansion/cushioned-pet-bed.svg"),
                    new SeedProduct("Stainless Pet Bowl Set", "Pair of easy-clean stainless steel bowls with a stable base.", "599.00", 35, "Pet Supplies", "/images/products/expansion/stainless-pet-bowl-set.svg"),
                    new SeedProduct("Cat Scratching Post", "Sturdy scratching post to support healthy everyday cat play.", "1299.00", 15, "Pet Supplies", "/images/products/expansion/cat-scratching-post.svg"),
                    new SeedProduct("Adjustable Dog Leash", "Comfortable adjustable leash for everyday walks.", "499.00", 40, "Pet Supplies", "/images/products/expansion/adjustable-dog-leash.svg"),
                    new SeedProduct("Pet Grooming Brush", "Gentle grooming brush for regular coat care.", "349.00", 45, "Pet Supplies", "/images/products/expansion/pet-grooming-brush.svg"),
                    new SeedProduct("Interactive Cat Toy", "Interactive play toy to keep indoor cats curious and active.", "699.00", 24, "Pet Supplies", "/images/products/expansion/interactive-cat-toy.svg"),
                    new SeedProduct("Dog Waste Bag Dispenser", "Compact clip-on dispenser with a starter roll of waste bags.", "199.00", 60, "Pet Supplies", "/images/products/expansion/dog-waste-bag-dispenser.svg"),
                    new SeedProduct("Pet Travel Carrier", "Ventilated soft-sided carrier for comfortable short trips.", "2199.00", 12, "Pet Supplies", "/images/products/expansion/pet-travel-carrier.svg"),
                    new SeedProduct("Chew Toy Set", "Durable pet chew toys for supervised playtime.", "449.00", 35, "Pet Supplies", "/images/products/expansion/chew-toy-set.svg"),
                    new SeedProduct("Pet Water Fountain", "Circulating water fountain with a removable easy-clean bowl.", "1999.00", 14, "Pet Supplies", "/images/products/expansion/pet-water-fountain.svg"),
                    new SeedProduct("Personal Finance Guide", "Beginner-friendly guide to budgeting, saving and money habits.", "399.00", 30, "Books & Learning", "/images/products/expansion/personal-finance-guide.svg"),
                    new SeedProduct("Productivity Journal", "Undated journal with planning pages and space for daily notes.", "349.00", 45, "Books & Learning", "/images/products/expansion/productivity-journal.svg"),
                    new SeedProduct("Hardcover Sketchbook", "Thick-paper sketchbook for drawing, ideas and practice.", "499.00", 32, "Books & Learning", "/images/products/expansion/hardcover-sketchbook.svg"),
                    new SeedProduct("Watercolour Paint Set", "Starter watercolour set with a compact selection of colours.", "599.00", 28, "Books & Learning", "/images/products/expansion/watercolour-paint-set.svg"),
                    new SeedProduct("Beginner Coding Handbook", "Introductory coding handbook with clear examples and exercises.", "549.00", 25, "Books & Learning", "/images/products/expansion/beginner-coding-handbook.svg"),
                    new SeedProduct("Language Flash Cards", "Study flash cards for vocabulary practice and quick revision.", "299.00", 50, "Books & Learning", "/images/products/expansion/language-flash-cards.svg"),
                    new SeedProduct("Science Experiment Kit", "Hands-on beginner science activity kit for guided learning.", "1199.00", 16, "Books & Learning", "/images/products/expansion/science-experiment-kit.svg"),
                    new SeedProduct("World Atlas", "Illustrated world atlas with maps and geographical references.", "699.00", 20, "Books & Learning", "/images/products/expansion/world-atlas.svg"),
                    new SeedProduct("Adjustable Book Stand", "Foldable stand for hands-free reading and study sessions.", "449.00", 35, "Books & Learning", "/images/products/expansion/adjustable-book-stand.svg"),
                    new SeedProduct("Study Desk Planner", "Weekly desk planner pad for tasks, priorities and reminders.", "249.00", 55, "Books & Learning", "/images/products/expansion/study-desk-planner.svg"),
                    new SeedProduct("Cabin Trolley Suitcase", "Compact cabin-size hard-shell trolley with smooth rolling wheels.", "3499.00", 12, "Travel & Luggage", "/images/products/expansion/cabin-trolley-suitcase.svg"),
                    new SeedProduct("Packing Cubes Set", "Set of lightweight packing cubes to organise luggage neatly.", "799.00", 30, "Travel & Luggage", "/images/products/expansion/packing-cubes-set.svg"),
                    new SeedProduct("Travel Neck Pillow", "Supportive travel pillow with a soft removable cover.", "599.00", 35, "Travel & Luggage", "/images/products/expansion/travel-neck-pillow.svg"),
                    new SeedProduct("Digital Luggage Scale", "Portable digital scale to check suitcase weight before travel.", "499.00", 28, "Travel & Luggage", "/images/products/expansion/digital-luggage-scale.svg"),
                    new SeedProduct("Passport Holder", "Slim passport cover with practical travel document slots.", "399.00", 40, "Travel & Luggage", "/images/products/expansion/passport-holder.svg"),
                    new SeedProduct("RFID Travel Wallet", "Travel wallet with organised pockets for cards and documents.", "699.00", 24, "Travel & Luggage", "/images/products/expansion/rfid-travel-wallet.svg"),
                    new SeedProduct("Foldable Daypack", "Lightweight foldable backpack for day trips and extra storage.", "899.00", 20, "Travel & Luggage", "/images/products/expansion/foldable-daypack.svg"),
                    new SeedProduct("Universal Travel Adapter", "Multi-region travel adapter for compatible everyday devices.", "999.00", 22, "Travel & Luggage", "/images/products/expansion/universal-travel-adapter.svg"),
                    new SeedProduct("Hanging Toiletry Organizer", "Hanging wash bag with compartments for travel essentials.", "749.00", 18, "Travel & Luggage", "/images/products/expansion/hanging-toiletry-organizer.svg"),
                    new SeedProduct("Luggage Tag Set", "Set of reusable luggage tags for easy bag identification.", "249.00", 50, "Travel & Luggage", "/images/products/expansion/luggage-tag-set.svg"),
                    new SeedProduct("Dashboard Phone Mount", "Adjustable dashboard mount to keep a phone in view while parked or navigating.", "599.00", 28, "Automotive Accessories", "/images/products/expansion/dashboard-phone-mount.svg"),
                    new SeedProduct("Dual USB-C Car Charger", "Compact dual-port car charger for compatible devices.", "799.00", 30, "Automotive Accessories", "/images/products/expansion/dual-usb-c-car-charger.svg"),
                    new SeedProduct("Car Seat Back Organizer", "Multi-pocket organiser for keeping car essentials tidy.", "899.00", 20, "Automotive Accessories", "/images/products/expansion/car-seat-back-organizer.svg"),
                    new SeedProduct("Microfiber Car Cleaning Kit", "Soft microfiber cloth set for routine vehicle cleaning.", "499.00", 35, "Automotive Accessories", "/images/products/expansion/microfiber-car-cleaning-kit.svg"),
                    new SeedProduct("Digital Tyre Pressure Gauge", "Compact digital gauge for checking tyre pressure.", "699.00", 18, "Automotive Accessories", "/images/products/expansion/digital-tyre-pressure-gauge.svg"),
                    new SeedProduct("Dashboard Anti-Slip Mat", "Flexible anti-slip dashboard mat for small accessories.", "249.00", 45, "Automotive Accessories", "/images/products/expansion/dashboard-anti-slip-mat.svg"),
                    new SeedProduct("Foldable Car Sunshade", "Foldable windshield sunshade for everyday parking.", "599.00", 25, "Automotive Accessories", "/images/products/expansion/foldable-car-sunshade.svg"),
                    new SeedProduct("Portable Tyre Inflator", "Compact electric tyre inflator for emergency top-ups.", "1999.00", 10, "Automotive Accessories", "/images/products/expansion/portable-tyre-inflator.svg"),
                    new SeedProduct("Roadside Emergency Tool Kit", "Practical vehicle emergency kit for basic roadside preparedness.", "1499.00", 12, "Automotive Accessories", "/images/products/expansion/roadside-emergency-tool-kit.svg"),
                    new SeedProduct("Compact Car Vacuum", "Portable compact vacuum for cleaning vehicle interiors.", "1799.00", 14, "Automotive Accessories", "/images/products/expansion/compact-car-vacuum.svg"),
                    new SeedProduct("Nonstick Frying Pan", "Everyday nonstick frying pan with a comfortable heat-resistant handle.", "1099.00", 22, "Kitchen & Dining", "/images/products/expansion/nonstick-frying-pan.svg"),
                    new SeedProduct("Chef Knife Set", "Kitchen knife set for everyday chopping and food preparation.", "1299.00", 18, "Kitchen & Dining", "/images/products/expansion/chef-knife-set.svg"),
                    new SeedProduct("Bamboo Cutting Board", "Durable bamboo cutting board for daily kitchen preparation.", "499.00", 30, "Kitchen & Dining", "/images/products/expansion/bamboo-cutting-board.svg"),
                    new SeedProduct("Glass Food Container Set", "Reusable glass containers with fitted lids for food storage.", "999.00", 24, "Kitchen & Dining", "/images/products/expansion/glass-food-container-set.svg"),
                    new SeedProduct("Stainless Steel Lunch Box", "Practical stainless steel lunch box for work and school meals.", "749.00", 26, "Kitchen & Dining", "/images/products/expansion/stainless-steel-lunch-box.svg"),
                    new SeedProduct("Electric Milk Frother", "Compact milk frother for coffee and hot drink preparation.", "899.00", 16, "Kitchen & Dining", "/images/products/expansion/electric-milk-frother.svg"),
                    new SeedProduct("French Press Coffee Maker", "Simple French press coffee maker with a clear glass beaker.", "1199.00", 15, "Kitchen & Dining", "/images/products/expansion/french-press-coffee-maker.svg"),
                    new SeedProduct("Spice Rack Organizer", "Countertop spice rack to keep everyday seasonings organised.", "849.00", 18, "Kitchen & Dining", "/images/products/expansion/spice-rack-organizer.svg"),
                    new SeedProduct("Digital Kitchen Scale", "Compact digital scale for accurate everyday kitchen measurements.", "599.00", 25, "Kitchen & Dining", "/images/products/expansion/digital-kitchen-scale.svg"),
                    new SeedProduct("Silicone Spatula Set", "Heat-resistant silicone spatulas for everyday cooking and baking.", "399.00", 32, "Kitchen & Dining", "/images/products/expansion/silicone-spatula-set.svg"),
                    new SeedProduct("Indoor Planter Set", "Set of minimalist planters for indoor plants and small spaces.", "899.00", 25, "Garden & Outdoor Living", "/images/products/expansion/indoor-planter-set.svg"),
                    new SeedProduct("Metal Watering Can", "Balanced watering can for caring for indoor and balcony plants.", "649.00", 20, "Garden & Outdoor Living", "/images/products/expansion/metal-watering-can.svg"),
                    new SeedProduct("Garden Hand Tool Kit", "Starter kit of hand tools for everyday plant care.", "999.00", 16, "Garden & Outdoor Living", "/images/products/expansion/garden-hand-tool-kit.svg"),
                    new SeedProduct("Bypass Pruning Shears", "Comfort-grip pruning shears for routine garden maintenance.", "549.00", 18, "Garden & Outdoor Living", "/images/products/expansion/bypass-pruning-shears.svg"),
                    new SeedProduct("Solar Garden Lights", "Set of solar-powered lights for pathways and outdoor corners.", "1199.00", 20, "Garden & Outdoor Living", "/images/products/expansion/solar-garden-lights.svg"),
                    new SeedProduct("Outdoor String Lights", "Warm-white string lights for balconies and outdoor gatherings.", "999.00", 22, "Garden & Outdoor Living", "/images/products/expansion/outdoor-string-lights.svg"),
                    new SeedProduct("Gardening Gloves Set", "Reusable gloves for comfortable routine gardening tasks.", "299.00", 35, "Garden & Outdoor Living", "/images/products/expansion/gardening-gloves-set.svg"),
                    new SeedProduct("Plant Mister Spray Bottle", "Fine-mist spray bottle for watering delicate indoor plants.", "249.00", 30, "Garden & Outdoor Living", "/images/products/expansion/plant-mister-spray-bottle.svg"),
                    new SeedProduct("Balcony Herb Planter", "Compact planter box for growing herbs in small outdoor spaces.", "799.00", 16, "Garden & Outdoor Living", "/images/products/expansion/balcony-herb-planter.svg"),
                    new SeedProduct("Decorative Bird Feeder", "Outdoor bird feeder designed for easy hanging and refilling.", "699.00", 14, "Garden & Outdoor Living", "/images/products/expansion/decorative-bird-feeder.svg"),
                    new SeedProduct("Wireless Gaming Controller", "Comfortable wireless controller for compatible gaming platforms.", "1999.00", 16, "Gaming & Entertainment", "/images/products/expansion/wireless-gaming-controller.svg"),
                    new SeedProduct("RGB Gaming Mouse Pad", "Smooth extended mouse pad with an illuminated RGB edge.", "899.00", 24, "Gaming & Entertainment", "/images/products/expansion/rgb-gaming-mouse-pad.svg"),
                    new SeedProduct("Over-Ear Gaming Headset", "Over-ear headset with a cushioned fit and boom microphone.", "2499.00", 14, "Gaming & Entertainment", "/images/products/expansion/over-ear-gaming-headset.svg"),
                    new SeedProduct("Mechanical Gaming Keyboard", "Mechanical-style keyboard with tactile keys for desktop gaming.", "2999.00", 12, "Gaming & Entertainment", "/images/products/expansion/mechanical-gaming-keyboard.svg"),
                    new SeedProduct("Full HD Webcam", "Full HD webcam for video calls, streaming and online classes.", "1799.00", 18, "Gaming & Entertainment", "/images/products/expansion/full-hd-webcam.svg"),
                    new SeedProduct("USB Streaming Microphone", "USB microphone for voice calls, recording and streaming setups.", "2199.00", 12, "Gaming & Entertainment", "/images/products/expansion/usb-streaming-microphone.svg"),
                    new SeedProduct("Laptop Cooling Pad", "Ventilated laptop stand with cooling fans for desk use.", "1199.00", 20, "Gaming & Entertainment", "/images/products/expansion/laptop-cooling-pad.svg"),
                    new SeedProduct("Portable Mini Projector", "Compact mini projector for compatible home entertainment setups.", "4999.00", 8, "Gaming & Entertainment", "/images/products/expansion/portable-mini-projector.svg"),
                    new SeedProduct("Family Board Game Set", "Easy-to-learn board game collection for family game nights.", "799.00", 20, "Gaming & Entertainment", "/images/products/expansion/family-board-game-set.svg"),
                    new SeedProduct("LED Desk Light", "Adjustable LED desk light for gaming and study spaces.", "999.00", 18, "Gaming & Entertainment", "/images/products/expansion/led-desk-light.svg"),
                    new SeedProduct("Minimal Pendant Necklace", "Delicate pendant necklace with a timeless everyday silhouette.", "899.00", 22, "Jewellery & Accessories", "/images/products/expansion/minimal-pendant-necklace.svg"),
                    new SeedProduct("Classic Hoop Earrings", "Lightweight classic hoop earrings for everyday styling.", "499.00", 30, "Jewellery & Accessories", "/images/products/expansion/classic-hoop-earrings.svg"),
                    new SeedProduct("Stainless Steel Bracelet", "Minimal stainless steel bracelet with a polished finish.", "699.00", 24, "Jewellery & Accessories", "/images/products/expansion/stainless-steel-bracelet.svg"),
                    new SeedProduct("Pearl Stud Earrings", "Simple pearl-look stud earrings for understated styling.", "549.00", 25, "Jewellery & Accessories", "/images/products/expansion/pearl-stud-earrings.svg"),
                    new SeedProduct("Leather Watch Strap", "Replacement leather-look watch strap with an adjustable fit.", "799.00", 16, "Jewellery & Accessories", "/images/products/expansion/leather-watch-strap.svg"),
                    new SeedProduct("Minimal Ring Set", "Set of simple stackable rings for versatile everyday wear.", "649.00", 20, "Jewellery & Accessories", "/images/products/expansion/minimal-ring-set.svg"),
                    new SeedProduct("Hair Clip Set", "Set of practical hair clips in neutral everyday colours.", "299.00", 40, "Jewellery & Accessories", "/images/products/expansion/hair-clip-set.svg"),
                    new SeedProduct("Soft Silk-Look Scarf", "Lightweight scarf with a smooth finish for everyday outfits.", "999.00", 18, "Jewellery & Accessories", "/images/products/expansion/soft-silk-look-scarf.svg"),
                    new SeedProduct("Slim Card Holder", "Compact card holder with multiple slots for daily essentials.", "449.00", 28, "Jewellery & Accessories", "/images/products/expansion/slim-card-holder.svg"),
                    new SeedProduct("Classic Everyday Belt", "Adjustable everyday belt with a clean understated buckle.", "699.00", 22, "Jewellery & Accessories", "/images/products/expansion/classic-everyday-belt.svg")
            );

            int inserted = 0;
            for (SeedProduct seed : products) {
                if (!existingNames.add(normalize(seed.name()))) continue;
                Product product = new Product(seed.name(), seed.description(), new BigDecimal(seed.price()),
                        seed.stock(), categories.get(seed.category()));
                product.setImageUrl(seed.imageUrl());
                productRepository.save(product);
                inserted++;
            }
            System.out.println("Veyora additional catalogue: " + inserted + " new products processed across " + categories.size() + " categories.");
        };
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
