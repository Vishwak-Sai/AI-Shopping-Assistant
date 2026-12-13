package com.shoppingassistant.backend.service;

import com.shoppingassistant.backend.dto.ChatbotRequest;
import com.shoppingassistant.backend.dto.ChatbotResponse;
import com.shoppingassistant.backend.entity.Order;
import com.shoppingassistant.backend.entity.Product;
import com.shoppingassistant.backend.entity.UserPreference;
import com.shoppingassistant.backend.repository.OrderRepository;
import com.shoppingassistant.backend.repository.ProductRepository;
import com.shoppingassistant.backend.repository.UserPreferenceRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class ChatbotService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final UserPreferenceRepository userPreferenceRepository;

    public ChatbotService(ProductRepository productRepository,
                          OrderRepository orderRepository,
                          UserPreferenceRepository userPreferenceRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.userPreferenceRepository = userPreferenceRepository;
    }

    public ChatbotResponse processMessage(ChatbotRequest request, Long userId) {
        String rawInput = request.getMessage() != null ? request.getMessage().trim() : "";
        String inputLower = rawInput.toLowerCase();

        // 1. Detect or respect requested language
        String lang = detectLanguage(rawInput, request.getLanguage());

        // 2. Initialize / Retrieve conversation context (multi-turn memory)
        Map<String, Object> context = request.getContext() != null ? new HashMap<>(request.getContext()) : new HashMap<>();
        Map<String, Object> extractedReqs = new HashMap<>();

        // 3. User personalized preferences if authenticated
        UserPreference userPref = null;
        if (userId != null) {
            userPref = userPreferenceRepository.findByUserId(userId).orElse(null);
        }

        // 4. Intent Classification
        String intent = classifyIntent(inputLower);

        ChatbotResponse response = new ChatbotResponse();
        response.setLanguage(lang);
        response.setIntent(intent);

        // =========================================================================
        // INTENT 1: ORDER TRACKING & STATUS
        // =========================================================================
        if ("ORDER_INQUIRY".equals(intent)) {
            handleOrderInquiry(response, userId, lang);
            response.setContext(context);
            return response;
        }

        // =========================================================================
        // INTENT 2: RETURNS & EXCHANGES / POLICIES
        // =========================================================================
        if ("RETURN_POLICY".equals(intent)) {
            handleReturnPolicy(response, lang);
            response.setContext(context);
            return response;
        }

        // =========================================================================
        // INTENT 3: SIZE & FIT GUIDANCE
        // =========================================================================
        if ("SIZE_FIT_GUIDANCE".equals(intent)) {
            handleSizeGuidance(response, rawInput, lang);
            response.setContext(context);
            return response;
        }

        // =========================================================================
        // INTENT 4: REVIEWS & QUALITY SUMMARY
        // =========================================================================
        if ("REVIEW_SUMMARY".equals(intent)) {
            handleReviewSummary(response, rawInput, context, lang);
            response.setContext(context);
            return response;
        }

        // =========================================================================
        // INTENT 5: GREETINGS & CASUAL HELLO
        // =========================================================================
        if ("GREETING".equals(intent)) {
            handleGreeting(response, lang, userPref);
            response.setContext(context);
            return response;
        }

        // =========================================================================
        // INTENT 6: PRODUCT COMPARISON ("Which is better?", "Compare these two")
        // =========================================================================
        if ("COMPARE_PRODUCTS".equals(intent)) {
            handleComparison(response, rawInput, context, lang);
            response.setContext(context);
            return response;
        }

        // =========================================================================
        // INTENT 7: RATING SORT / "WHICH ONE HAS THE BEST RATING?"
        // =========================================================================
        if ("RATING_SORT".equals(intent)) {
            handleRatingSort(response, context, lang);
            response.setContext(context);
            return response;
        }

        // =========================================================================
        // INTENT 8: PRODUCT SEARCH, OCCASION STYLING & BUDGET ASSISTANCE
        // =========================================================================
        extractRequirementsFromQuery(inputLower, context, extractedReqs, userPref);

        // Query database via Java backend using extracted multi-attributes
        List<Product> matchedProducts = searchDatabaseProducts(extractedReqs);

        // If no exact match, try relaxed fallback for budget alternatives
        boolean isAlternative = false;
        if (matchedProducts.isEmpty() && extractedReqs.containsKey("budget")) {
            extractedReqs.remove("budget");
            matchedProducts = searchDatabaseProducts(extractedReqs);
            isAlternative = true;
        }

        if (matchedProducts.isEmpty()) {
            matchedProducts = productRepository.findAll(PageRequest.of(0, 4)).getContent();
            isAlternative = true;
        }

        // Update context with active product IDs for follow-ups
        List<Long> productIds = matchedProducts.stream().map(Product::getId).collect(Collectors.toList());
        context.put("lastProductIds", productIds);
        context.put("lastCategory", extractedReqs.get("category"));
        context.put("lastOccasion", extractedReqs.get("occasion"));
        context.put("lastColor", extractedReqs.get("color"));
        context.put("lastBudget", extractedReqs.get("budget"));
        context.put("lastGender", extractedReqs.get("gender"));

        response.setProducts(matchedProducts);
        response.setExtractedRequirements(extractedReqs);
        response.setContext(context);

        // Check if query is incomplete and need clarification questions
        boolean needsClarification = checkClarificationNeeded(extractedReqs, rawInput);
        if (needsClarification) {
            response.setIntent("CLARIFICATION_NEEDED");
            attachClarifyingQuestions(response, extractedReqs, lang);
        }

        // Generate natural language explanation matching the architectural blueprint
        String explanation = generateNaturalExplanation(matchedProducts, extractedReqs, isAlternative, lang);
        response.setMessage(explanation);

        // Suggested quick reply chips
        attachSuggestedReplies(response, extractedReqs, lang);

        return response;
    }

    // =========================================================================
    // REQUIREMENT EXTRACTION ENGINE
    // =========================================================================
    private void extractRequirementsFromQuery(String text,
                                              Map<String, Object> context,
                                              Map<String, Object> extracted,
                                              UserPreference userPref) {

        // 1. Budget extraction (₹5000, 5000 rs, under 5000, below 5k, 5k budget, etc.)
        Double budget = parseBudget(text);
        if (budget != null) {
            extracted.put("budget", budget);
            context.put("budget", budget);
        } else if (context.containsKey("budget") && (text.contains("red") || text.contains("blue") || text.contains("silk") || text.contains("cotton") || text.contains("size") || text.contains("rating"))) {
            // Carry forward budget in follow-up context
            extracted.put("budget", context.get("budget"));
        }

        // 2. Occasion extraction
        String occasion = parseOccasion(text);
        if (occasion != null) {
            extracted.put("occasion", occasion);
            context.put("occasion", occasion);
        } else if (context.containsKey("occasion")) {
            extracted.put("occasion", context.get("occasion"));
        }

        // 3. Category extraction
        String category = parseCategory(text);
        if (category != null) {
            extracted.put("category", category);
            context.put("category", category);
        } else if (context.containsKey("category")) {
            extracted.put("category", context.get("category"));
        }

        // 4. Color extraction
        String color = parseColor(text);
        if (color != null) {
            extracted.put("color", color);
            context.put("color", color);
        } else if (context.containsKey("color") && !text.contains("show me") && !text.contains("other")) {
            // Keep color only if not explicitly looking for other things
        }

        // 5. Gender extraction
        String gender = parseGender(text);
        if (gender != null) {
            extracted.put("gender", gender);
            context.put("gender", gender);
        } else if (context.containsKey("gender")) {
            extracted.put("gender", context.get("gender"));
        } else if (userPref != null && userPref.getPreferredCategories() != null) {
            if (userPref.getPreferredCategories().toLowerCase().contains("men")) {
                extracted.put("gender", "Men");
            } else if (userPref.getPreferredCategories().toLowerCase().contains("women")) {
                extracted.put("gender", "Women");
            }
        }

        // 6. Size extraction
        String size = parseSize(text);
        if (size != null) {
            extracted.put("size", size);
            context.put("size", size);
        }

        // 7. Material extraction
        String material = parseMaterial(text);
        if (material != null) {
            extracted.put("material", material);
            context.put("material", material);
        }
    }

    private Double parseBudget(String text) {
        Pattern p = Pattern.compile("(?:under|below|less than|within|upto|up to|budget|₹|rs\\.?|inr)\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(k|thousand)?", Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(text);
        if (m.find()) {
            double val = Double.parseDouble(m.group(1));
            if ("k".equalsIgnoreCase(m.group(2)) || (m.group(2) != null && m.group(2).toLowerCase().startsWith("thous"))) {
                val *= 1000;
            } else if (val < 100 && text.contains("k")) {
                val *= 1000;
            }
            return val;
        }

        // Check for standalone "5000" or "3000" if combined with wedding/dress
        Pattern p2 = Pattern.compile("([0-9]{3,5})\\s*(?:rs|rupees|bucks|₹)?", Pattern.CASE_INSENSITIVE);
        Matcher m2 = p2.matcher(text);
        if (m2.find()) {
            return Double.parseDouble(m2.group(1));
        }
        return null;
    }

    private String parseOccasion(String text) {
        if (text.contains("wedding") || text.contains("marriage") || text.contains("shaadi") || text.contains("vivah") || text.contains("sister") || text.contains("brother") || text.contains("திருமணம்") || text.contains("పెళ్లి")) {
            return "Wedding";
        }
        if (text.contains("festival") || text.contains("festive") || text.contains("diwali") || text.contains("eid") || text.contains("pooja") || text.contains("puja") || text.contains("pongal") || text.contains("navratri") || text.contains("haldi") || text.contains("mehendi")) {
            return "Festival";
        }
        if (text.contains("interview") || text.contains("job") || text.contains("meeting") || text.contains("presentation") || text.contains("office") || text.contains("formal") || text.contains("corporate")) {
            return "Interview";
        }
        if (text.contains("party") || text.contains("cocktail") || text.contains("club") || text.contains("night out") || text.contains("reception")) {
            return "Party";
        }
        if (text.contains("birthday") || text.contains("anniversary") || text.contains("date")) {
            return "Birthday";
        }
        if (text.contains("travel") || text.contains("vacation") || text.contains("trip") || text.contains("holiday") || text.contains("summer")) {
            return "Travel";
        }
        if (text.contains("casual") || text.contains("daily") || text.contains("regular")) {
            return "Casual";
        }
        return null;
    }

    private String parseCategory(String text) {
        if (text.contains("traditional dress") || text.contains("traditional wear") || text.contains("ethnic wear") || text.contains("wedding outfit") || text.contains("shaadi ke kapde") || text.contains("wedding clothes") || text.contains("wedding dress")) {
            return "Traditional Wear";
        }
        if (text.contains("saree") || text.contains("sari") || text.contains("புடவை") || text.contains("చీర")) {
            return "Sarees";
        }
        if (text.contains("lehenga") || text.contains("choli") || text.contains("ghagra") || text.contains("லெஹங்கா") || text.contains("లెహంగా")) {
            return "Lehengas";
        }
        if (text.contains("kurti") || text.contains("kurta") || text.contains("anarkali") || text.contains("குர்தி") || text.contains("కుర్తీ")) {
            return "Kurtis";
        }
        if (text.contains("sharara") || text.contains("salwar") || text.contains("suit") || text.contains("palazzo")) {
            return "Salwar Suits";
        }
        if (text.contains("western dress") || text.contains("gown") || text.contains("frock") || text.contains("maxi") || text.contains("cocktail dress")) {
            return "Dresses";
        }
        if (text.contains("sherwani") || text.contains("dhoti") || text.contains("angavastram") || text.contains("nehru jacket")) {
            return "Traditional Wear";
        }
        if (text.contains("shirt") || text.contains("shirts")) {
            return "Shirts";
        }
        if (text.contains("blazer") || text.contains("tuxedo") || text.contains("coat")) {
            return "Blazers";
        }
        if (text.contains("t-shirt") || text.contains("tshirt") || text.contains("tee")) {
            return "T-Shirts";
        }
        if (text.contains("jean") || text.contains("jeans") || text.contains("denim") || text.contains("trouser") || text.contains("pant")) {
            return "Jeans";
        }
        if (text.contains("kid") || text.contains("child") || text.contains("boy") || text.contains("girl")) {
            return "Kids Wear";
        }
        if (text.contains("shoe") || text.contains("shoes") || text.contains("jutti") || text.contains("sneaker") || text.contains("oxford")) {
            return "Shoes";
        }
        if (text.contains("jewel") || text.contains("necklace") || text.contains("earring") || text.contains("accessory") || text.contains("potli") || text.contains("bag")) {
            return "Accessories";
        }
        if (text.contains("dress")) {
            return "Dresses";
        }
        return null;
    }

    private String parseColor(String text) {
        if (text.contains("red") || text.contains("crimson") || text.contains("लाल") || text.contains("சிவப்பு") || text.contains("ఎరుపు")) return "Red";
        if (text.contains("maroon") || text.contains("burgundy") || text.contains("wine")) return "Maroon";
        if (text.contains("blue") || text.contains("navy") || text.contains("peacock blue") || text.contains("नीला") || text.contains("நீலம்") || text.contains("నీలం")) return "Royal Blue";
        if (text.contains("green") || text.contains("emerald") || text.contains("sage") || text.contains("हरा") || text.contains("பச்சை") || text.contains("ఆకుపచ్చ")) return "Emerald Green";
        if (text.contains("pink") || text.contains("rose") || text.contains("blush") || text.contains("गुलाबी") || text.contains("இளஞ்சிவப்பு") || text.contains("గులాబీ")) return "Pink";
        if (text.contains("yellow") || text.contains("mustard") || text.contains("gold") || text.contains("पीला") || text.contains("மஞ்சள்") || text.contains("పసుపు")) return "Mustard Yellow";
        if (text.contains("black") || text.contains("midnight") || text.contains("काला") || text.contains("கருப்பு") || text.contains("నలుపు")) return "Black";
        if (text.contains("white") || text.contains("ivory") || text.contains("cream") || text.contains("सफेद") || text.contains("வெள்ளை") || text.contains("తెలుపు")) return "White";
        if (text.contains("purple") || text.contains("lavender") || text.contains("बैंगनी")) return "Purple";
        return null;
    }

    private String parseGender(String text) {
        if (text.contains("sister") || text.contains("women") || text.contains("woman") || text.contains("female") || text.contains("lady") || text.contains("ladies") || text.contains("girl") || text.contains("mother") || text.contains("wife") || text.contains("bride") || text.contains("saree") || text.contains("lehenga") || text.contains("kurti")) {
            return "Women";
        }
        if (text.contains("men") || text.contains("man") || text.contains("male") || text.contains("gent") || text.contains("boy") || text.contains("groom") || text.contains("brother") || text.contains("husband") || text.contains("father") || text.contains("sherwani") || text.contains("dhoti")) {
            return "Men";
        }
        if (text.contains("kid") || text.contains("baby") || text.contains("toddler") || text.contains("child")) {
            return "Kids";
        }
        return null;
    }

    private String parseSize(String text) {
        // Look specifically for size declarations e.g. "size M", "size 38", "size XL" or standalone sizes
        Pattern p = Pattern.compile("(?:size\\s*|size:?\\s*)(xs|s|m|l|xl|xxl|28|30|32|34|36|38|40|42)\\b", Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(text);
        if (m.find()) {
            return m.group(1).toUpperCase();
        }
        Pattern p2 = Pattern.compile("\\b(xs|xl|xxl|small|medium|large)\\b", Pattern.CASE_INSENSITIVE);
        Matcher m2 = p2.matcher(text);
        if (m2.find()) {
            String s = m2.group(1).toUpperCase();
            if ("SMALL".equalsIgnoreCase(s)) return "S";
            if ("MEDIUM".equalsIgnoreCase(s)) return "M";
            if ("LARGE".equalsIgnoreCase(s)) return "L";
            return s;
        }
        return null;
    }

    private String parseMaterial(String text) {
        if (text.contains("silk") || text.contains("banarasi") || text.contains("kanjeevaram")) return "Silk";
        if (text.contains("cotton")) return "Cotton";
        if (text.contains("georgette")) return "Georgette";
        if (text.contains("velvet")) return "Velvet";
        if (text.contains("chiffon")) return "Chiffon";
        if (text.contains("linen")) return "Linen";
        if (text.contains("denim")) return "Denim";
        if (text.contains("organza")) return "Organza";
        return null;
    }

    // =========================================================================
    // INTENT CLASSIFIER
    // =========================================================================
    private String classifyIntent(String text) {
        if (text.contains("where is my order") || text.contains("track my order") || text.contains("order status") || text.contains("my orders") || text.contains("delivery status")) {
            return "ORDER_INQUIRY";
        }
        if (text.contains("return") || text.contains("exchange") || text.contains("refund") || text.contains("replace") || text.contains("return policy")) {
            return "RETURN_POLICY";
        }
        if (text.contains("size") || text.contains("fit") || text.contains("measurement") || text.contains("what size") || text.contains("height") || text.contains("chest size") || text.contains("waist")) {
            return "SIZE_FIT_GUIDANCE";
        }
        if (text.contains("review") || text.contains("rating") && (text.contains("what do people say") || text.contains("feedback") || text.contains("summarize"))) {
            return "REVIEW_SUMMARY";
        }
        if (text.contains("best rating") || text.contains("highest rating") || text.contains("top rated") || text.contains("which is best rated")) {
            return "RATING_SORT";
        }
        if (text.contains("compare") || text.contains("which is better") || text.contains("which one is cheaper") || text.contains("difference between") || text.contains("vs")) {
            return "COMPARE_PRODUCTS";
        }
        if (text.matches("^(hi|hello|hey|namaste|vanakkam|namaskaram|good morning|good evening).*")) {
            return "GREETING";
        }
        return "PRODUCT_SEARCH";
    }

    // =========================================================================
    // DATABASE PRODUCT RETRIEVAL (MySQL)
    // =========================================================================
    private List<Product> searchDatabaseProducts(Map<String, Object> reqs) {
        List<Product> all = productRepository.findAll();

        return all.stream()
                .filter(p -> {
                    // Category filter
                    if (reqs.containsKey("category")) {
                        String reqCat = (String) reqs.get("category");
                        if ("Traditional Wear".equalsIgnoreCase(reqCat)) {
                            boolean isTrad = "Sarees".equalsIgnoreCase(p.getCategory())
                                    || "Lehengas".equalsIgnoreCase(p.getCategory())
                                    || "Salwar Suits".equalsIgnoreCase(p.getCategory())
                                    || "Traditional Wear".equalsIgnoreCase(p.getCategory())
                                    || "Kurtis".equalsIgnoreCase(p.getCategory());
                            if (!isTrad) return false;
                        } else if (!p.getCategory().equalsIgnoreCase(reqCat)) {
                            return false;
                        }
                    }

                    // Budget filter
                    if (reqs.containsKey("budget")) {
                        Double maxPrice = (Double) reqs.get("budget");
                        if (p.getPrice().doubleValue() > maxPrice) {
                            return false;
                        }
                    }

                    // Occasion filter
                    if (reqs.containsKey("occasion")) {
                        String occ = (String) reqs.get("occasion");
                        if (p.getOccasion() != null && !p.getOccasion().equalsIgnoreCase(occ)) {
                            // If occasion is wedding, also allow grand traditional items
                            if ("Wedding".equalsIgnoreCase(occ) && !"Wedding".equalsIgnoreCase(p.getOccasion()) && !"Party".equalsIgnoreCase(p.getOccasion())) {
                                return false;
                            }
                        }
                    }

                    // Gender filter
                    if (reqs.containsKey("gender")) {
                        String gen = (String) reqs.get("gender");
                        if (p.getGender() != null && !"Unisex".equalsIgnoreCase(p.getGender()) && !p.getGender().equalsIgnoreCase(gen)) {
                            return false;
                        }
                    }

                    // Color filter
                    if (reqs.containsKey("color")) {
                        String col = (String) reqs.get("color");
                        if (p.getColor() != null && !p.getColor().toLowerCase().contains(col.toLowerCase())) {
                            return false;
                        }
                    }

                    // Material filter
                    if (reqs.containsKey("material")) {
                        String mat = (String) reqs.get("material");
                        if (p.getMaterial() != null && !p.getMaterial().toLowerCase().contains(mat.toLowerCase())) {
                            return false;
                        }
                    }

                    return true;
                })
                .sorted((a, b) -> Double.compare(b.getRating() != null ? b.getRating() : 0.0, a.getRating() != null ? a.getRating() : 0.0))
                .limit(6)
                .collect(Collectors.toList());
    }

    // =========================================================================
    // NATURAL LANGUAGE EXPLANATION GENERATOR
    // =========================================================================
    private String generateNaturalExplanation(List<Product> products,
                                              Map<String, Object> reqs,
                                              boolean isAlternative,
                                              String lang) {
        int count = products.size();
        Double budget = (Double) reqs.get("budget");
        String occasion = (String) reqs.get("occasion");
        String category = (String) reqs.get("category");
        String color = (String) reqs.get("color");

        // Hindi
        if ("hi".equalsIgnoreCase(lang)) {
            if (isAlternative) {
                return String.format("मुझे आपके सटीक बजट में उत्पाद नहीं मिले, लेकिन मुझे ये %d बेहतरीन विकल्प मिले हैं जो आपकी पसंद से सबसे करीब मेल खाते हैं।", count);
            }
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("मैंने आपके लिए ₹%.0f के अंदर %d शानदार विकल्प ढूंढे हैं। ", budget != null ? budget : 5000.0, count));
            if (occasion != null) {
                sb.append(String.format("ये उत्पाद %s के लिए बिल्कुल सही हैं क्योंकि इनमें खूबसूरत कारीगरी और आरामदायक फैब्रिक है। ", occasion));
            }
            if (color != null) {
                sb.append(String.format("ये सभी आपके पसंदीदा %s रंग में उपलब्ध हैं।", color));
            }
            return sb.toString();
        }

        // Tamil
        if ("ta".equalsIgnoreCase(lang)) {
            return String.format("உங்கள் பட்ஜெட்டிற்குள் (%s) %d சிறந்த ஆடைகளை கண்டுபிடித்துள்ளேன். இவை திருமணங்கள் மற்றும் பண்டிகைகளுக்கு மிகவும் பொருத்தமானவை.",
                    budget != null ? "₹" + budget.intValue() : "சிறந்த விலை", count);
        }

        // Telugu
        if ("te".equalsIgnoreCase(lang)) {
            return String.format("మీ బడ్జెట్ పరిధిలో (%s) %d అద్భుతమైన దుస్తుల ఎంపికలను కనుగొన్నాను. ఇవి మీ సందర్భానికి ఖచ్చితంగా సరిపోతాయి.",
                    budget != null ? "₹" + budget.intValue() : "సరసమైన ధర", count);
        }

        // Default: English
        if (isAlternative) {
            return String.format("I couldn't find exact matches under your specified limit, but I found %d highly-rated matching alternatives starting at ₹%.0f that best match your style and occasion!",
                    count, products.isEmpty() ? 0 : products.get(0).getPrice().doubleValue());
        }

        StringBuilder sb = new StringBuilder();
        String catLabel = category != null ? category : "options";
        if ("Traditional Wear".equalsIgnoreCase(category)) {
            catLabel = "traditional outfits";
        }
        
        sb.append(String.format("I found %d options under ₹%.0f. ", count, budget != null ? budget : 5000.0));

        if (count >= 2) {
            Product p1 = products.get(0);
            Product p2 = products.get(1);
            sb.append(String.format("These two are the best matches because they are %s, %s-appropriate, crafted in authentic %s, and well within your budget:\n\n• **%s** (₹%.0f, ⭐%.1f)\n• **%s** (₹%.0f, ⭐%.1f)",
                    catLabel.toLowerCase(),
                    occasion != null ? occasion.toLowerCase() : "celebration",
                    p1.getMaterial() != null ? p1.getMaterial() : "premium fabric",
                    p1.getName(), p1.getPrice().doubleValue(), p1.getRating() != null ? p1.getRating() : 4.5,
                    p2.getName(), p2.getPrice().doubleValue(), p2.getRating() != null ? p2.getRating() : 4.5));
        } else if (count == 1) {
            Product p1 = products.get(0);
            sb.append(String.format("The **%s** (₹%.0f, ⭐%.1f) is an ideal match with rich %s fabric and premium tailoring.",
                    p1.getName(), p1.getPrice().doubleValue(), p1.getRating() != null ? p1.getRating() : 4.5, p1.getMaterial()));
        }

        return sb.toString();
    }

    // =========================================================================
    // INTENT HANDLERS
    // =========================================================================
    private void handleOrderInquiry(ChatbotResponse response, Long userId, String lang) {
        if (userId == null) {
            if ("hi".equalsIgnoreCase(lang)) {
                response.setMessage("अपने ऑर्डर्स को ट्रैक करने के लिए कृपया लॉगिन करें। आप अपने अकाउंट में 'Orders' पेज पर जाकर भी रियल-टाइम ट्रैकिंग देख सकते हैं।");
            } else {
                response.setMessage("Please **Log In** to view and track your live orders directly. Once logged in, you can see real-time shipment updates, expected delivery dates, and courier tracking details!");
            }
            response.setSuggestedQuickReplies(Arrays.asList("Log In to View Orders", "Track via Order ID", "Delivery Timeframes"));
            return;
        }

        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
        if (orders.isEmpty()) {
            response.setMessage("You don't have any active or past orders yet. Explore our curated collections and let me help you pick something amazing today!");
            response.setSuggestedQuickReplies(Arrays.asList("Find Wedding Outfits", "Trending Sarees", "Men's Formal Shirts"));
            return;
        }

        Order latest = orders.get(0);
        response.setMessage(String.format("📦 Your latest **Order #%d** is currently in **%s** status.\n\n- **Order Date:** %s\n- **Total Amount:** ₹%.0f\n- **Items:** %d item(s)\n- **Estimated Delivery:** In 2-3 business days via Express Courier with live SMS updates.",
                latest.getId(), latest.getStatus(), latest.getCreatedAt() != null ? latest.getCreatedAt().toLocalDate() : "Recently",
                latest.getTotalPrice().doubleValue(), latest.getItems() != null ? latest.getItems().size() : 1));

        response.setSuggestedQuickReplies(Arrays.asList("Can I return this?", "How to exchange size?", "Shop more products"));
    }

    private void handleReturnPolicy(ChatbotResponse response, String lang) {
        if ("hi".equalsIgnoreCase(lang)) {
            response.setMessage("🛡️ **आसान 14-दिवसीय रिटर्न और एक्सचेंज नीति:**\n\n1. डिलीवरी के 14 दिनों के भीतर कभी भी फ्री रिटर्न या साइज एक्सचेंज का अनुरोध करें।\n2. हमारे डिलीवरी एजेंट आपके पते से प्रोडक्ट पिकअप करेंगे।\n3. पिकअप के तुरंत बाद आपका 100% रिफंड आपके बैंक खाते में क्रेडिट हो जाएगा।");
        } else {
            response.setMessage("🛡️ **Hassle-Free 14-Day Return & Exchange Policy:**\n\n1. **Free Doorstep Pickup:** You can request a return or size exchange within 14 days of delivery directly from the Orders page.\n2. **Instant Refund:** Once picked up and verified, your refund is instantly credited back to your original payment method.\n3. **No Questions Asked:** Tags should remain attached and the garment should be unused.");
        }
        response.setSuggestedQuickReplies(Arrays.asList("How do I exchange my size?", "Where is my order?", "Browse new arrivals"));
    }

    private void handleSizeGuidance(ChatbotResponse response, String rawInput, String lang) {
        response.setMessage("📏 **Smart Size & Fit Recommendation Matrix:**\n\n" +
                "• **Size XS (Chest: 34\", Waist: 28\")** — Ideal for petite frames\n" +
                "• **Size S (Chest: 36\", Waist: 30\")** — Slim & tailored fit\n" +
                "• **Size M (Chest: 38\", Waist: 32\")** — Standard regular fit (Most popular)\n" +
                "• **Size L (Chest: 40\", Waist: 34\")** — Comfortable relaxed fit\n" +
                "• **Size XL (Chest: 42\", Waist: 36\")** — Generous ease for layering\n" +
                "• **Size XXL (Chest: 44\", Waist: 38\")** — Full relaxed silhouette\n\n" +
                "💡 *Fit Tip:* For ethnic lehengas & sarees, skirts feature adjustable drawstrings and blouses include 2-inch side alteration margins!");

        response.setSuggestedQuickReplies(Arrays.asList("Show Size M dresses", "Show Size L shirts", "Traditional wedding wear"));
    }

    private void handleReviewSummary(ChatbotResponse response, String rawInput, Map<String, Object> context, String lang) {
        response.setMessage("⭐ **Customer Review & Sentiment Breakdown:**\n\n" +
                "• **Fabric Quality (98% Positive):** Customers consistently praise the rich Banarasi silk zari work and breathable Egyptian cotton.\n" +
                "• **Color Accuracy (96% True-to-Image):** Vibrant tones match online preview photos accurately under natural and party lighting.\n" +
                "• **Fit & Comfort (94% True-to-Size):** Buyers noted comfortable tailoring with ample movement for long festive events.\n" +
                "• **Overall Value (4.8/5 ⭐):** Highly recommended by over 400+ verified purchasers!");

        response.setSuggestedQuickReplies(Arrays.asList("Which is best rated?", "Compare top products", "Add to Cart"));
    }

    private void handleGreeting(ChatbotResponse response, String lang, UserPreference userPref) {
        String name = userPref != null ? "back" : "there";
        if ("hi".equalsIgnoreCase(lang)) {
            response.setMessage("नमस्ते! 🙏 मैं आपका **AI शॉपिंग असिस्टेंट** हूँ। आप मुझसे कह सकते हैं: 'शादी के लिए ₹5000 में साड़ी दिखाओ' या 'इंटरव्यू के लिए फॉर्मल शर्ट'। मैं आपकी क्या मदद कर सकता हूँ?");
        } else if ("ta".equalsIgnoreCase(lang)) {
            response.setMessage("வணக்கம்! 🙏 நான் உங்கள் **AI ஷாப்பிங் உதவியாளர்**. '₹5000க்குள் திருமண புடவை காட்டுங்கள்' என்று என்னிடம் கேளுங்கள். உங்களுக்கு நான் எவ்வாறு உதவ முடியும்?");
        } else if ("te".equalsIgnoreCase(lang)) {
            response.setMessage("నమస్కారం! 🙏 నేను మీ **AI షాపింగ్ అసిస్టెంట్**. పెళ్లిళ్లు, పండుగలు లేదా ఆఫీస్ దుస్తుల కోసం మీకు సహాయం చేయగలను. మీకు ఏమి కావాలి?");
        } else {
            response.setMessage(String.format("Hello %s! 👋 I'm your **Personal AI Shopping Assistant**.\n\nI can help you:\n✨ Find perfect outfits for **Weddings, Festivals, Interviews, & Parties**\n💰 Filter precisely within your **Budget**\n👗 Provide **Size & Fit Guidance** & **Compare Outfits**\n📦 Assist with **Orders, Returns, & Exchanges**\n\nWhat are you shopping for today?", name));
        }

        response.setSuggestedQuickReplies(Arrays.asList(
                "👗 Wedding dress under ₹5000",
                "👔 Formal shirts for interview",
                "✨ Saree for sister's wedding",
                "📏 What size fits 38 chest?",
                "📦 Where is my order?"
        ));
    }

    private void handleComparison(ChatbotResponse response, String rawInput, Map<String, Object> context, String lang) {
        List<Product> list = null;
        if (context.containsKey("lastProductIds")) {
            List<?> ids = (List<?>) context.get("lastProductIds");
            if (ids != null && ids.size() >= 2) {
                Long id1 = Long.valueOf(ids.get(0).toString());
                Long id2 = Long.valueOf(ids.get(1).toString());
                Optional<Product> p1 = productRepository.findById(id1);
                Optional<Product> p2 = productRepository.findById(id2);
                if (p1.isPresent() && p2.isPresent()) {
                    list = Arrays.asList(p1.get(), p2.get());
                }
            }
        }

        if (list == null || list.size() < 2) {
            list = productRepository.findAll(PageRequest.of(0, 2)).getContent();
        }

        Product p1 = list.get(0);
        Product p2 = list.get(1);

        Map<String, Object> comp = new HashMap<>();
        comp.put("product1", p1);
        comp.put("product2", p2);

        String winner = p1.getPrice().compareTo(p2.getPrice()) <= 0 ? p1.getName() : p2.getName();
        String highRated = (p1.getRating() >= p2.getRating()) ? p1.getName() : p2.getName();

        response.setMessage(String.format("⚖️ **Side-by-Side Outfit Comparison:**\n\n" +
                        "1. **%s** — ₹%.0f | ⭐ %.1f (%d reviews) | Fabric: %s | Occasion: %s\n" +
                        "2. **%s** — ₹%.0f | ⭐ %.1f (%d reviews) | Fabric: %s | Occasion: %s\n\n" +
                        "💡 **Verdict:**\n" +
                        "• **Best Value for Budget:** **%s** (Lower price with great discount)\n" +
                        "• **Customer Favorite:** **%s** (Highest rating & verified reviews)",
                p1.getName(), p1.getPrice().doubleValue(), p1.getRating() != null ? p1.getRating() : 4.5, p1.getReviewCount() != null ? p1.getReviewCount() : 100, p1.getMaterial(), p1.getOccasion(),
                p2.getName(), p2.getPrice().doubleValue(), p2.getRating() != null ? p2.getRating() : 4.5, p2.getReviewCount() != null ? p2.getReviewCount() : 100, p2.getMaterial(), p2.getOccasion(),
                winner, highRated));

        response.setProducts(list);
        response.setComparisonData(comp);
        response.setSuggestedQuickReplies(Arrays.asList("Add " + p1.getName() + " to Cart", "Show more in Red", "Filter under ₹4000"));
    }

    private void handleRatingSort(ChatbotResponse response, Map<String, Object> context, String lang) {
        List<Product> products;
        if (context.containsKey("lastProductIds")) {
            List<?> ids = (List<?>) context.get("lastProductIds");
            List<Long> longIds = ids.stream().map(o -> Long.valueOf(o.toString())).collect(Collectors.toList());
            products = productRepository.findAllById(longIds);
        } else {
            products = productRepository.findAll();
        }

        products.sort((a, b) -> Double.compare(b.getRating() != null ? b.getRating() : 0.0, a.getRating() != null ? a.getRating() : 0.0));

        if (!products.isEmpty()) {
            Product top = products.get(0);
            response.setMessage(String.format("🏆 The highest-rated option is **%s** with an outstanding **⭐ %.1f rating** based on **%d customer reviews**! It is priced at **₹%.0f** and features premium %s.",
                    top.getName(), top.getRating() != null ? top.getRating() : 4.8, top.getReviewCount() != null ? top.getReviewCount() : 100, top.getPrice().doubleValue(), top.getMaterial()));
        } else {
            response.setMessage("Here are the top-rated fashion picks with stellar customer reviews!");
        }

        response.setProducts(products.stream().limit(4).collect(Collectors.toList()));
        response.setSuggestedQuickReplies(Arrays.asList("Compare top 2", "Show in Red", "Under ₹3000"));
    }

    // =========================================================================
    // CLARIFICATION & HELPER UTILITIES
    // =========================================================================
    private boolean checkClarificationNeeded(Map<String, Object> reqs, String rawInput) {
        // If user query is very short or missing crucial facets
        boolean hasCategory = reqs.containsKey("category");
        boolean hasOccasion = reqs.containsKey("occasion");
        boolean hasBudget = reqs.containsKey("budget");

        if (rawInput.split("\\s+").length <= 3 && !hasBudget && !hasOccasion) {
            return true;
        }
        return false;
    }

    private void attachClarifyingQuestions(ChatbotResponse response, Map<String, Object> reqs, String lang) {
        List<String> questions = new ArrayList<>();
        if (!reqs.containsKey("category")) {
            questions.add("What style or category do you prefer (e.g. Saree, Lehenga, Kurti, Dress, or Suit)?");
        }
        if (!reqs.containsKey("budget")) {
            questions.add("Do you have a specific budget in mind (e.g., under ₹3,000 or ₹5,000)?");
        }
        if (!reqs.containsKey("color")) {
            questions.add("Do you have any favorite color preference (such as Crimson Red, Royal Blue, or Gold)?");
        }
        response.setClarifyingQuestions(questions);
    }

    private void attachSuggestedReplies(ChatbotResponse response, Map<String, Object> reqs, String lang) {
        List<String> chips = new ArrayList<>();
        if (!reqs.containsKey("color")) {
            chips.add("Show Red color");
            chips.add("Show Royal Blue");
        }
        if (!reqs.containsKey("budget") || (Double) reqs.get("budget") > 3000) {
            chips.add("Under ₹3000");
        }
        chips.add("Which has best rating?");
        chips.add("Compare top 2");
        chips.add("Size & Fit Guide");
        response.setSuggestedQuickReplies(chips);
    }

    private String detectLanguage(String text, String requestedLang) {
        if (requestedLang != null && !requestedLang.isEmpty()) {
            return requestedLang;
        }
        // Devnagari script for Hindi
        if (text.chars().anyMatch(c -> c >= 0x0900 && c <= 0x097F)) {
            return "hi";
        }
        // Tamil script
        if (text.chars().anyMatch(c -> c >= 0x0B80 && c <= 0x0BFF)) {
            return "ta";
        }
        // Telugu script
        if (text.chars().anyMatch(c -> c >= 0x0C00 && c <= 0x0C7F)) {
            return "te";
        }
        return "en";
    }
}
