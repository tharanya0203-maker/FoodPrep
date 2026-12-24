package com.foodprep.readiness.domain.model

enum class SafetyGuideSection(val label: String) {
    FOOD_SAFETY("Food Safety"),
    MEAL_PREP("Meal Prep"),
    FOOD_STORAGE("Food Storage")
}

data class SafetyGuideArticle(
    val id: String,
    val section: SafetyGuideSection,
    val topic: String,
    val title: String,
    val keyRule: String,
    val bulletPoints: List<String>,
    val source: String = "USDA FSIS / CDC / FDA / Ready.gov"
)

object FoodSafetyGuides {

    val articles: List<SafetyGuideArticle> = listOf(
        // --- FOOD SAFETY (4 required pillars) ---
        SafetyGuideArticle(
            id = "safety_hygiene",
            section = SafetyGuideSection.FOOD_SAFETY,
            topic = "Hygiene",
            title = "Handwashing & Clean Prep Hygiene",
            keyRule = "Clean hands, lids, and utensils before touching ready-to-eat food.",
            bulletPoints = listOf(
                "Wash hands with soap and safe potable water for at least 20 seconds before preparing or eating food.",
                "When running water is unavailable, use alcohol-based hand sanitizer containing at least 60% alcohol (note: sanitizer does not remove heavy dirt or grease).",
                "Wipe the tops of cans and jars with a clean cloth before opening so dust, insects, or residue do not drop into food.",
                "Use disposable plates, cups, and utensils during outages to save drinking water for hydration and cooking."
            )
        ),
        SafetyGuideArticle(
            id = "safety_contamination",
            section = SafetyGuideSection.FOOD_SAFETY,
            topic = "Contamination",
            title = "Preventing Contamination & Spoilage",
            keyRule = "When in doubt, throw it out — never taste suspicious food to test safety.",
            bulletPoints = listOf(
                "Keep perishable food out of the temperature danger zone (4°C–60°C / 40°F–140°F). Discard perishables left unrefrigerated over 2 hours (1 hour above 32°C / 90°F).",
                "Discard any can that is bulging, leaking, deeply dented along the rim or seam, heavily rusted, or spurts liquid when opened.",
                "Keep ready-to-eat foods strictly separated from raw foods, cleaning chemicals, fuel canisters, and floodwater.",
                "Throw away any food (including cardboard, screw-top jars, and pull-tab cans) that contacted floodwater; only undamaged, sealed metal cans thoroughly washed and sanitized per CDC guidance may be salvaged."
            )
        ),
        SafetyGuideArticle(
            id = "safety_allergens",
            section = SafetyGuideSection.FOOD_SAFETY,
            topic = "Allergens",
            title = "Allergen Safety & Vulnerable Groups",
            keyRule = "Separate allergy-safe foods and honor strict infant/medical label rules.",
            bulletPoints = listOf(
                "Check labels for the top-9 major allergens: Milk, Eggs, Fish, Crustacean Shellfish, Tree Nuts, Peanuts, Wheat, Soybeans, and Sesame.",
                "Store gluten-free and allergen-free reserves in clearly labeled, sealed separate bins with dedicated clean utensils to prevent cross-contact.",
                "Never feed honey to infants under 12 months of age due to infant botulism risk (CDC/FDA).",
                "Strictly obey the printed 'Use By' date on commercial infant formula — never dilute formula beyond directions during shortages, and prefer ready-to-feed liquid when water safety is uncertain."
            )
        ),
        SafetyGuideArticle(
            id = "safety_power_outages",
            section = SafetyGuideSection.FOOD_SAFETY,
            topic = "Power Outages",
            title = "Power-Outage Fridge & Freezer Timelines",
            keyRule = "Keep doors closed: fridge ~4 hrs · full freezer ~48 hrs · half freezer ~24 hrs.",
            bulletPoints = listOf(
                "Check appliance thermometers when power returns: refrigerated food stays safe at or below 4°C (40°F); freezer food containing ice crystals or ≤4°C can be safely refrozen or cooked.",
                "Discard perishable meat, poultry, fish, eggs, milk, and leftovers held above 4°C (40°F) for more than 2 hours.",
                "Never operate charcoal grills, camp stoves, or generators indoors, inside garages, or near windows — carbon monoxide (CO) is lethal and odorless.",
                "Consume perishable fridge items first, freezer items second, and save shelf-stable pantry goods for extended outages."
            )
        ),

        // --- PRACTICAL EMERGENCY MEAL PREPARATION GUIDES ---
        SafetyGuideArticle(
            id = "prep_no_cook",
            section = SafetyGuideSection.MEAL_PREP,
            topic = "No-Cook Meals",
            title = "72-Hour Zero-Power Meal Ideas",
            keyRule = "Combine 1 protein + 1 slow carb + 1 produce/hydration source per meal.",
            bulletPoints = listOf(
                "Breakfast: Overnight rolled oats soaked in shelf-stable milk/water + dried fruit + nut or seed butter.",
                "Lunch: Canned tuna, salmon, or chickpeas layered onto whole-grain foil-wrapped crackers.",
                "Dinner: Ready-to-eat black beans paired with canned corn, diced tomatoes, olive oil, and mild spices.",
                "Snacks: Trail mix, meal bars, single-serve nut butter packets, and canned fruit in juice."
            )
        ),
        SafetyGuideArticle(
            id = "prep_one_pot",
            section = SafetyGuideSection.MEAL_PREP,
            topic = "Minimal Fuel",
            title = "One-Pot & Water-Saving Prep Tips",
            keyRule = "Use red lentils, white rice, and canned liquids to slash stove fuel and water use.",
            bulletPoints = listOf(
                "Reserve the liquid from canned beans, vegetables, and tomatoes to cook grains or thin soups instead of wasting drinking water.",
                "Pre-soak rolled oats, dried fruit, and dry beans before lighting a camp stove to cut simmering fuel time significantly.",
                "For dried red kidney beans specifically: always boil vigorously for at least 10 minutes after soaking to destroy natural lectins (FDA Bad Bug Book).",
                "Season simple rice-and-bean pots with broth, herbs, or garlic powder to maintain appetite and morale."
            )
        ),

        // --- PRACTICAL FOOD STORAGE GUIDES ---
        SafetyGuideArticle(
            id = "storage_environment",
            section = SafetyGuideSection.FOOD_STORAGE,
            topic = "Climate",
            title = "Ideal Storage Conditions & Pest Defense",
            keyRule = "Cool, dark, dry, and elevated off bare floors (10°C–21°C / 50°F–70°F).",
            bulletPoints = listOf(
                "Avoid hot garages, attics, or cabinets directly beside ovens and water heaters — every significant rise in heat accelerates rancidity and nutrient loss.",
                "Elevate cans, jars, and water jugs on wooden slats or shelving away from damp basement concrete to prevent rust and condensation.",
                "Transfer paper/cardboard staples (rice, oats, pasta) into rigid airtight jars or lidded food-grade buckets to block rodents and pantry insects.",
                "For long-term dry grains, use Mylar pouches paired with appropriately sized oxygen absorbers inside sealed outer buckets."
            )
        ),
        SafetyGuideArticle(
            id = "storage_fifo",
            section = SafetyGuideSection.FOOD_STORAGE,
            topic = "FIFO Rotation",
            title = "FIFO Rotation & Packaging Inspection",
            keyRule = "First-In, First-Out: newest purchases go to the back of every shelf.",
            bulletPoints = listOf(
                "Write purchase month/year boldly on lids with a permanent marker so you never squint at faded factory printing.",
                "Rotate stock into everyday cooking every 90 days instead of hoarding forgotten cans until they degrade.",
                "Inspect shelves quarterly for swelling lids, rust spots, weeping seams, softened cardboard, or pinhole leaks.",
                "Keep a printed or exported FoodPrep readiness report inside your emergency binder alongside allergy and dietary sheets."
            )
        )
    )
}
