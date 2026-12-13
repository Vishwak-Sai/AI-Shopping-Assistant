package com.shoppingassistant.backend.config;

import com.shoppingassistant.backend.entity.Product;
import com.shoppingassistant.backend.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;

    public DataInitializer(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Seed database if count is small or missing rich attributes
        if (productRepository.count() < 30) {
            productRepository.deleteAll();
            List<Product> products = createCuratedProducts();
            productRepository.saveAll(products);
            System.out.println("✓ Database seeded with " + products.size() + " curated clothing & fashion products.");
        }
    }

    private List<Product> createCuratedProducts() {
        List<Product> list = new ArrayList<>();

        // ==========================================
        // 1. SAREES (Traditional, Wedding, Festive, Casual)
        // ==========================================
        list.add(createItem("Banarasi Crimson Silk Saree with Golden Zari", "Sarees", 4499, 7999, 44,
                "Royal Heritage", "Exquisite crimson red Banarasi silk saree woven with intricate floral golden zari motifs. Ideal for sister's wedding, bridal receptions, and grand festivals.",
                "Women", "Wedding", "Red", "Free Size", "Banarasi Silk", 18,
                "https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=600&auto=format&fit=crop&q=80", 4.9, 320));

        list.add(createItem("Royal Peacock Blue Kanjeevaram Silk Saree", "Sarees", 4899, 8999, 46,
                "Kanchi Weaves", "Authentic Kanjeevaram pure silk saree in royal peacock blue with rich temple border and contrast gold pallu.",
                "Women", "Wedding", "Royal Blue", "Free Size", "Kanjeevaram Silk", 14,
                "https://images.unsplash.com/photo-1617627143750-d86bc21e42bb?w=600&auto=format&fit=crop&q=80", 4.8, 245));

        list.add(createItem("Emerald Green Embroidered Georgette Saree", "Sarees", 2799, 4599, 39,
                "Virasat Fashion", "Lightweight emerald green georgette saree featuring delicate sequin borders and floral threadwork for Mehendi and Sangeet celebrations.",
                "Women", "Festival", "Emerald Green", "Free Size", "Georgette", 22,
                "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?w=600&auto=format&fit=crop&q=80", 4.6, 180));

        list.add(createItem("Blush Pink Organza Floral Saree", "Sarees", 3299, 5499, 40,
                "Aura Ethnic", "Trendy pastel blush pink organza saree adorned with handcrafted floral embroidery and scalloped border.",
                "Women", "Party", "Pink", "Free Size", "Organza", 15,
                "https://images.unsplash.com/photo-1609357605129-26f69add5d6e?w=600&auto=format&fit=crop&q=80", 4.7, 142));

        list.add(createItem("Mustard Yellow Festive Chanderi Saree", "Sarees", 1899, 2999, 37,
                "Desi Kala", "Vibrant mustard yellow Chanderi cotton-silk saree with hand block print for Haldi ceremonies and festive rituals.",
                "Women", "Festival", "Mustard Yellow", "Free Size", "Chanderi Silk", 25,
                "https://images.unsplash.com/photo-1546146477-a8d81f4caf81?w=600&auto=format&fit=crop&q=80", 4.5, 98));

        list.add(createItem("Pure Indigo Handloom Cotton Saree", "Sarees", 1299, 1999, 35,
                "FabEarth", "Breathable soft indigo blue handloom cotton saree with subtle zari temple border. Perfect for office and daily casual elegance.",
                "Women", "Casual", "Navy Blue", "Free Size", "Pure Cotton", 30,
                "https://images.unsplash.com/photo-1588345921523-c2dcdb7f1dcd?w=600&auto=format&fit=crop&q=80", 4.4, 85));

        // ==========================================
        // 2. LEHENGAS (Bridal, Sangeet, Mehendi, Party)
        // ==========================================
        list.add(createItem("Maroon Velvet Bridal Embroidered Lehenga", "Lehengas", 4999, 11999, 58,
                "Sabyasachi Dreams", "Heavy bridal velvet lehenga choli in rich deep maroon with all-over zardozi, dori work and dual net dupattas. Grand choice for weddings.",
                "Women", "Wedding", "Maroon", "M", "Velvet", 8,
                "https://images.unsplash.com/photo-1544441893-6173a1a0b9d3?w=600&auto=format&fit=crop&q=80", 4.9, 410));

        list.add(createItem("Wine Red Sequinned Sangeet Lehenga Choli", "Lehengas", 3999, 7999, 50,
                "Glamour Threads", "Glamorous wine red semi-stitched lehenga with glistening mirror sequin work on georgette. Ideal for sister's wedding sangeet and cocktail nights.",
                "Women", "Wedding", "Red", "L", "Georgette", 12,
                "https://images.unsplash.com/photo-1518049362265-d5b2a6467637?w=600&auto=format&fit=crop&q=80", 4.8, 290));

        list.add(createItem("Sage Green Pastel Floral Net Lehenga", "Lehengas", 4299, 7499, 43,
                "Miraaya Couture", "Dreamy sage green pastel lehenga with 3D floral thread embroidery, satin inner flare and embellished blouse.",
                "Women", "Wedding", "Emerald Green", "S", "Net", 10,
                "https://images.unsplash.com/photo-1566181299748-675c18fdd292?w=600&auto=format&fit=crop&q=80", 4.7, 160));

        list.add(createItem("Golden Yellow Mirror-Work Mehendi Lehenga", "Lehengas", 3499, 5999, 42,
                "Rangriti", "Bright sunshine yellow silk blend lehenga highlighted with authentic Rajasthani mirror work and tasseled dori.",
                "Women", "Festival", "Gold", "M", "Silk Blend", 16,
                "https://images.unsplash.com/photo-1595777707802-51b751f89ec8?w=600&auto=format&fit=crop&q=80", 4.6, 175));

        list.add(createItem("Royal Blue & Gold Brocade Party Lehenga", "Lehengas", 4799, 8500, 44,
                "Shringar", "Regal royal blue jacquard brocade lehenga skirt paired with gold embroidered velvet blouse for grand celebrations.",
                "Women", "Party", "Royal Blue", "XL", "Brocade Silk", 9,
                "https://images.unsplash.com/photo-1577720643272-265f434d2e4d?w=600&auto=format&fit=crop&q=80", 4.8, 195));

        // ==========================================
        // 3. KURTIS & ANARKALIS (Traditional, Office, Casual)
        // ==========================================
        list.add(createItem("Lucknowi Chikankari Pastel Lavender Kurti", "Kurtis", 1499, 2499, 40,
                "Ada Chikan", "Authentic handcrafted Lucknowi Chikankari georgette kurti with intricate shadow work embroidery and matching inner slip.",
                "Women", "Casual", "Purple", "M", "Georgette", 28,
                "https://images.unsplash.com/photo-1604176354204-9268737828e4?w=600&auto=format&fit=crop&q=80", 4.7, 310));

        list.add(createItem("Anarkali Floor-Length Festive Kurta Set", "Kurtis", 2499, 4499, 44,
                "Biba Classic", "Regal floor-length magenta pink Anarkali kurta with gold foil print, churidar pants and gota patti dupatta.",
                "Women", "Festival", "Pink", "L", "Rayon Silk", 20,
                "https://images.unsplash.com/photo-1549998328-20e89abb5487?w=600&auto=format&fit=crop&q=80", 4.6, 215));

        list.add(createItem("Navy Blue Floral Pure Cotton Daily Kurti", "Kurtis", 899, 1499, 40,
                "Libas Studio", "Comfortable 100% pure cotton straight-fit kurti in navy blue floral print. Ideal for office, college and everyday wear.",
                "Women", "Office", "Navy Blue", "S", "Pure Cotton", 35,
                "https://images.unsplash.com/photo-1594633312681-425c7b97ccd1?w=600&auto=format&fit=crop&q=80", 4.4, 180));

        list.add(createItem("Emerald Green Straight Velvet Winter Kurti", "Kurtis", 1899, 2999, 37,
                "W for Woman", "Plush emerald green micro-velvet straight kurti with zari neckline detailing. Luxurious choice for winter gatherings.",
                "Women", "Party", "Emerald Green", "XL", "Velvet", 14,
                "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?w=600&auto=format&fit=crop&q=80", 4.5, 95));

        // ==========================================
        // 4. SALWAR SUITS & ETHNIC SETS
        // ==========================================
        list.add(createItem("Burgundy Zari Embroidered Sharara Suit Set", "Salwar Suits", 3299, 5999, 45,
                "Indya Couture", "Stunning 3-piece burgundy georgette sharara set with gold zari embroidery, tiered flared bottoms and scalloped dupatta.",
                "Women", "Wedding", "Maroon", "M", "Georgette", 15,
                "https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=600&auto=format&fit=crop&q=80", 4.8, 140));

        list.add(createItem("Ivory Gold Festive Silk Blend Palazzo Suit", "Salwar Suits", 2899, 4999, 42,
                "Aurelia", "Elegant ivory white and antique gold silk blend kurta with wide-leg embroidered palazzo pants for festive poojas.",
                "Women", "Festival", "White", "L", "Silk Blend", 18,
                "https://images.unsplash.com/photo-1552126613-5d7aa3d5d2be?w=600&auto=format&fit=crop&q=80", 4.7, 125));

        // ==========================================
        // 5. WESTERN DRESSES & GOWNS
        // ==========================================
        list.add(createItem("Midnight Black Satin Evening Cocktail Dress", "Dresses", 2499, 4299, 42,
                "Zara Look", "Sophisticated midnight black satin maxi gown with cowl neckline and side slit. Sleek and glamorous for cocktail parties.",
                "Women", "Party", "Black", "S", "Satin", 20,
                "https://images.unsplash.com/photo-1595777707802-51b751f89ec8?w=600&auto=format&fit=crop&q=80", 4.8, 380));

        list.add(createItem("Ruby Red Tiered Chiffon Party Dress", "Dresses", 1999, 3499, 43,
                "Forever New", "Flattering ruby red fit-and-flare tiered chiffon dress with smocked waist and ruffled sleeves for birthdays & date nights.",
                "Women", "Birthday", "Red", "M", "Chiffon", 22,
                "https://images.unsplash.com/photo-1539008835657-9e8e9680c956?w=600&auto=format&fit=crop&q=80", 4.6, 210));

        list.add(createItem("French Lavender Floral Summer Maxi Dress", "Dresses", 1699, 2799, 39,
                "H&M Trend", "Breezy bohemian floral printed maxi dress with sweetheart neck and tiered hem. Perfect for vacations and summer brunch.",
                "Women", "Travel", "Purple", "L", "Viscose Rayon", 25,
                "https://images.unsplash.com/photo-1572804013309-59a88b7e92f1?w=600&auto=format&fit=crop&q=80", 4.5, 165));

        // ==========================================
        // 6. MEN'S ETHNIC WEAR (Sherwanis, Kurtas, Nehru Jackets)
        // ==========================================
        list.add(createItem("Royal Ivory Embroidered Wedding Sherwani Set", "Traditional Wear", 4999, 11999, 58,
                "Manyavar Classic", "Majestic ivory and gold raw silk sherwani crafted with regal threadwork, mandarin collar, churidar, and brocade stole. Perfect for groom and groom's family.",
                "Men", "Wedding", "White", "L", "Raw Silk", 10,
                "https://images.unsplash.com/photo-1507679799987-c73779587ccf?w=600&auto=format&fit=crop&q=80", 4.9, 340));

        list.add(createItem("Midnight Blue Silk Kurta Pajama with Jacquard Nehru Jacket", "Traditional Wear", 3499, 5999, 42,
                "Tasva", "Modern 3-piece midnight blue art silk kurta pajama set paired with a contrast golden jacquard floral Nehru jacket for weddings & Sangeet.",
                "Men", "Wedding", "Navy Blue", "M", "Art Silk", 16,
                "https://images.unsplash.com/photo-1595428774223-ef52624120d2?w=600&auto=format&fit=crop&q=80", 4.8, 270));

        list.add(createItem("Mustard Yellow Festive Cotton Kurta", "Traditional Wear", 1299, 2199, 41,
                "Fabindia", "Pure breathable cotton mustard yellow long kurta with wooden buttons and side pockets. Vibrant for Haldi ceremonies and Diwali.",
                "Men", "Festival", "Mustard Yellow", "XL", "Pure Cotton", 26,
                "https://images.unsplash.com/photo-1549997519-ead01991ca38?w=600&auto=format&fit=crop&q=80", 4.6, 195));

        list.add(createItem("Traditional Cream Silk Dhoti & Kurta Set with Angavastram", "Traditional Wear", 2199, 3799, 42,
                "Ramraj Cotton", "Classic South Indian cream pure silk-cotton dhoti set with golden zari borders and matching angavastram for temple weddings and traditional poojas.",
                "Men", "Traditional", "Cream", "Free Size", "Silk Cotton", 20,
                "https://images.unsplash.com/photo-1549997519-ead01991ca38?w=600&auto=format&fit=crop&q=80", 4.7, 150));

        // ==========================================
        // 7. MEN'S FORMAL & CASUAL SHIRTS (Interviews, Office, Casual)
        // ==========================================
        list.add(createItem("Crisp White Premium Oxford Cotton Formal Shirt", "Shirts", 1299, 2499, 48,
                "Raymond", "Tailored slim-fit pure Egyptian cotton formal shirt in crisp white. Wrinkle-resistant, sharp collar design tailored for job interviews and corporate meetings.",
                "Men", "Interview", "White", "M", "Egyptian Cotton", 40,
                "https://images.unsplash.com/photo-1602810318383-e386cc2a3ccf?w=600&auto=format&fit=crop&q=80", 4.9, 450));

        list.add(createItem("Sky Blue Micro-Check Executive Business Shirt", "Shirts", 1399, 2399, 42,
                "Van Heusen", "Classy sky blue micro-check formal shirt made from breathable cotton blend. Keeps you sharp and confident during important interviews and office presentations.",
                "Men", "Interview", "Royal Blue", "L", "Cotton Blend", 35,
                "https://images.unsplash.com/photo-1596755094514-f87e34085b2c?w=600&auto=format&fit=crop&q=80", 4.7, 280));

        list.add(createItem("Olive Green Pure Linen Casual Shirt", "Shirts", 1799, 2999, 40,
                "Allen Solly", "Relaxed fit pure French linen casual shirt in earthy olive green with mandarin collar. Ideal for weekend outings and vacation travel.",
                "Men", "Casual", "Olive", "XL", "Pure Linen", 25,
                "https://images.unsplash.com/photo-1598033129183-c4f50c736f10?w=600&auto=format&fit=crop&q=80", 4.6, 210));

        list.add(createItem("Classic Buffalo Plaid Red Flannel Shirt", "Shirts", 1199, 1999, 40,
                "Levis", "Heavyweight brushed cotton flannel shirt in signature red and black buffalo check. Warm, durable and rugged casual staple.",
                "Men", "Casual", "Red", "M", "Brushed Cotton", 30,
                "https://images.unsplash.com/photo-1618354691373-d851c5c3a990?w=600&auto=format&fit=crop&q=80", 4.5, 175));

        // ==========================================
        // 8. SUITS & BLAZERS (Formal, Interview, Reception, Party)
        // ==========================================
        list.add(createItem("Charcoal Grey 2-Piece Slim-Fit Formal Suit", "Blazers", 4899, 9999, 51,
                "Louis Philippe", "Impeccably tailored 2-piece charcoal grey suit in poly-wool blend with notched lapel and matching flat-front trousers. The gold standard for boardroom meetings & interviews.",
                "Men", "Formal", "Charcoal", "L", "Poly-Wool", 12,
                "https://images.unsplash.com/photo-1594938298603-c8148c4dae35?w=600&auto=format&fit=crop&q=80", 4.8, 310));

        list.add(createItem("Navy Blue Textured Single-Breasted Blazer", "Blazers", 3299, 5999, 45,
                "Park Avenue", "Versatile navy blue smart casual blazer crafted in premium stretch fabric with elbow patches. Pairs effortlessly with chinos and dress shirts.",
                "Men", "Interview", "Navy Blue", "M", "Stretch Poly-Viscose", 18,
                "https://images.unsplash.com/photo-1507679799987-c73779587ccf?w=600&auto=format&fit=crop&q=80", 4.7, 240));

        list.add(createItem("Burgundy Velvet Party Tuxedo Blazer", "Blazers", 3999, 7499, 47,
                "Blackberrys", "Lustrous burgundy velvet dinner jacket featuring black satin shawl lapel. Stand out at cocktail parties and wedding receptions.",
                "Men", "Party", "Maroon", "XL", "Velvet", 10,
                "https://images.unsplash.com/photo-1592878904946-b3cd8ae243d0?w=600&auto=format&fit=crop&q=80", 4.8, 190));

        // ==========================================
        // 9. JEANS & BOTTOMS
        // ==========================================
        list.add(createItem("Vintage Indigo Slim Tapered Stretch Jeans", "Jeans", 1799, 3299, 45,
                "Levis 512", "Authentic indigo blue slim tapered denim jeans with comfortable elastane stretch. Signature 5-pocket styling for everyday wear.",
                "Men", "Casual", "Dark Blue", "32", "Stretch Denim", 35,
                "https://images.unsplash.com/photo-1542272604-787c62d465d1?w=600&auto=format&fit=crop&q=80", 4.8, 520));

        list.add(createItem("Jet Black Clean Look Slim Fit Denim", "Jeans", 1699, 2999, 43,
                "Wrangler", "Solid jet black fade-resistant premium cotton denim jeans. Versatile for both smart-casual office and nightlife.",
                "Men", "Casual", "Black", "34", "Cotton Denim", 30,
                "https://images.unsplash.com/photo-1541099649105-f69ad21f3246?w=600&auto=format&fit=crop&q=80", 4.7, 340));

        list.add(createItem("Khaki Tailored Slim-Fit Cotton Chinos", "Jeans", 1499, 2499, 40,
                "Dockers", "Classic khaki flat-front slim cotton chinos with stretch comfort waistband. Smart staple for business casual and weekend travel.",
                "Men", "Casual", "Beige", "32", "Cotton Twill", 28,
                "https://images.unsplash.com/photo-1624378439575-d8705ad7ae80?w=600&auto=format&fit=crop&q=80", 4.6, 260));

        // ==========================================
        // 10. T-SHIRTS & CASUALS
        // ==========================================
        list.add(createItem("Classic Navy Pique Cotton Polo T-Shirt", "T-Shirts", 799, 1499, 47,
                "U.S. Polo Assn", "Premium breathable combed cotton pique polo t-shirt with ribbed collar and signature embroidery.",
                "Men", "Casual", "Navy Blue", "L", "Combed Cotton", 45,
                "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=600&auto=format&fit=crop&q=80", 4.5, 390));

        list.add(createItem("Oversized Graphic Streetwear Cotton Tee", "T-Shirts", 699, 1299, 46,
                "Urban Monkey", "Trendy heavyweight 240 GSM pure cotton oversized graphic t-shirt in washed black with cyberpunk back print.",
                "Unisex", "Casual", "Black", "M", "Heavyweight Cotton", 50,
                "https://images.unsplash.com/photo-1583743814966-8936f5b7be1a?w=600&auto=format&fit=crop&q=80", 4.6, 420));

        // ==========================================
        // 11. KIDS WEAR (Festive, Traditional, Party)
        // ==========================================
        list.add(createItem("Boys Royal Blue Brocade Dhoti Kurta Set", "Kids Wear", 1399, 2499, 44,
                "Little Manyavar", "Adorable royal blue and gold brocade kurta with pre-stitched readymade dhoti for boys. Ideal for weddings & Diwali celebrations.",
                "Kids", "Festival", "Royal Blue", "6Y", "Silk Blend", 20,
                "https://images.unsplash.com/photo-1589713616487-9bb7a115e44a?w=600&auto=format&fit=crop&q=80", 4.7, 130));

        list.add(createItem("Girls Festive Pink Sequinned Lehenga Choli", "Kids Wear", 1699, 2999, 43,
                "Little Princess", "Charming bright pink lehenga choli with soft cotton lining, lightweight net flare and golden gota lace work for girls.",
                "Kids", "Wedding", "Pink", "8Y", "Net & Cotton", 18,
                "https://images.unsplash.com/photo-1503454537195-1dcabb73ffb9?w=600&auto=format&fit=crop&q=80", 4.8, 145));

        // ==========================================
        // 12. SHOES & ACCESSORIES
        // ==========================================
        list.add(createItem("Handcrafted Tan Leather Oxford Dress Shoes", "Shoes", 2799, 4999, 44,
                "Hush Puppies", "Handcrafted tan genuine leather Oxford dress shoes with cushioned footbed and anti-skid rubber sole. Essential for formal attire and interviews.",
                "Men", "Formal", "Tan", "9", "Genuine Leather", 22,
                "https://images.unsplash.com/photo-1614252235316-8c857d38b5f4?w=600&auto=format&fit=crop&q=80", 4.8, 290));

        list.add(createItem("Traditional Embroidered Velvet Bridal Juttis", "Shoes", 1299, 2199, 41,
                "Needledust", "Exquisitely hand-embroidered maroon velvet traditional Punjabi juttis with memory foam cushioning for wedding festivities.",
                "Women", "Wedding", "Maroon", "7", "Velvet & Leather", 25,
                "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600&auto=format&fit=crop&q=80", 4.7, 180));

        list.add(createItem("Royal Gold-Plated Kundan Bridal Choker Set", "Accessories", 1999, 3999, 50,
                "Zaveri Pearls", "Opulent handcrafted 22K gold-plated Kundan necklace set with green enamel beads, matching earrings, and maang tikka.",
                "Women", "Wedding", "Gold", "Free Size", "Brass & Kundan", 30,
                "https://images.unsplash.com/photo-1599643478518-a784e5dc4c8f?w=600&auto=format&fit=crop&q=80", 4.9, 350));

        list.add(createItem("Handcrafted Raw Silk Embroidered Potli Bag", "Handbags", 899, 1599, 44,
                "CraftBazaar", "Traditional golden embroidered raw silk potli bag with pearl handle and pom-pom drawstrings. Complements sarees and lehengas.",
                "Women", "Wedding", "Gold", "Free Size", "Raw Silk", 35,
                "https://images.unsplash.com/photo-1548036328-c9fa89d128fa?w=600&auto=format&fit=crop&q=80", 4.6, 120));

        return list;
    }

    private Product createItem(
            String name,
            String category,
            double price,
            double originalPrice,
            double discountPercentage,
            String brand,
            String description,
            String gender,
            String occasion,
            String color,
            String size,
            String material,
            Integer stock,
            String imageUrl,
            Double rating,
            Integer reviewCount) {

        Product p = new Product();
        p.setName(name);
        p.setCategory(category);
        p.setPrice(BigDecimal.valueOf(price));
        p.setOriginalPrice(BigDecimal.valueOf(originalPrice));
        p.setDiscountPercentage(BigDecimal.valueOf(discountPercentage));
        p.setBrand(brand);
        p.setDescription(description);
        p.setGender(gender);
        p.setOccasion(occasion);
        p.setColor(color);
        p.setSize(size);
        p.setMaterial(material);
        p.setStock(stock);
        p.setImageUrl(imageUrl);
        p.setRating(rating);
        p.setReviewCount(reviewCount);
        p.setAvailability(stock > 0 ? "IN_STOCK" : "OUT_OF_STOCK");
        p.setCreatedAt(LocalDateTime.now());
        p.setUpdatedAt(LocalDateTime.now());
        return p;
    }
}
