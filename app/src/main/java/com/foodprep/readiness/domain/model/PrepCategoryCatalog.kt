package com.foodprep.readiness.domain.model

data class CategoryGuideEntry(
    val title: String,
    val subtitle: String,
    val meta: String,
    val tip: String
)

object PrepCategoryCatalog {

    fun entriesFor(category: PrepCategory): List<CategoryGuideEntry> = when (category) {
        PrepCategory.READY_TO_EAT -> listOf(
            CategoryGuideEntry(
                title = "High-Energy Nut Butter Packets",
                subtitle = "Peanut, almond, or sunflower butter squeeze packs",
                meta = "190–210 kcal / pack · 12–24 mo",
                tip = "High fat and protein density with zero preparation required."
            ),
            CategoryGuideEntry(
                title = "Freeze-Dried Entree Pouches",
                subtitle = "Balanced hiking and emergency meal rations",
                meta = "500–700 kcal / pouch · 15–25 yrs",
                tip = "Keep at least 3 days' worth inside your evacuation go-bag."
            ),
            CategoryGuideEntry(
                title = "Trail Mix & Meal Bars",
                subtitle = "Mixed nuts, seeds, dried berries, and compressed bars",
                meta = "250–400 kcal / bar · 6–18 mo",
                tip = "Avoid chocolate coatings in hot car kits where melting occurs."
            )
        )

        PrepCategory.SHELF_STABLE -> listOf(
            CategoryGuideEntry(
                title = "Long-Grain White Rice",
                subtitle = "Core carbohydrate staple for multi-week resilience",
                meta = "3,650 kcal / kg · 20+ yrs sealed",
                tip = "White rice outlasts brown rice dramatically because bran oils go rancid."
            ),
            CategoryGuideEntry(
                title = "Rolled Oats",
                subtitle = "Hot porridge or cold overnight soak with zero fuel",
                meta = "3,790 kcal / kg · 2–10 yrs",
                tip = "Pair with powdered milk and dried fruit for instant breakfasts."
            ),
            CategoryGuideEntry(
                title = "Powdered Whole Milk & Electrolytes",
                subtitle = "Calcium, fats, and hydration salts for stress or illness",
                meta = "12–36 mo sealed",
                tip = "Store tightly capped away from humidity and rotate yearly."
            )
        )

        PrepCategory.CANNED_FOODS -> listOf(
            CategoryGuideEntry(
                title = "Canned Black, Kidney & Pinto Beans",
                subtitle = "Ready-to-eat fiber and plant protein",
                meta = "350–450 kcal / can · 2–5 yrs",
                tip = "Low-sodium options reduce thirst during water-restricted outages."
            ),
            CategoryGuideEntry(
                title = "Canned Tuna, Salmon & Chicken",
                subtitle = "High-protein shelf-stable main ingredients",
                meta = "250–400 kcal / can · 3–5 yrs",
                tip = "Fish packed in olive oil supplies extra emergency calories."
            ),
            CategoryGuideEntry(
                title = "Canned Vegetables, Tomatoes & Fruit",
                subtitle = "Vitamins, micronutrients, and spare cooking liquid",
                meta = "150–300 kcal / can · 2–4 yrs",
                tip = "Save liquid inside cans to hydrate rice or oats when water is scarce."
            )
        )

        PrepCategory.DRINKING_WATER -> listOf(
            CategoryGuideEntry(
                title = "FEMA Daily Baseline",
                subtitle = "1 gallon (3.8 L) per person per day minimum",
                meta = "Drinking + sanitation",
                tip = "Double the baseline for hot climates, pregnancy, illness, or pets."
            ),
            CategoryGuideEntry(
                title = "Boiling Disinfection Method",
                subtitle = "Safest emergency water treatment method",
                meta = "1 min boil (3 min > 2,000 m)",
                tip = "Cool completely and pour back and forth between clean jugs to improve taste."
            ),
            CategoryGuideEntry(
                title = "Unscented Bleach Treatment",
                subtitle = "6%–8.25% sodium hypochlorite emergency drops",
                meta = "8 drops / gal · wait 30 min",
                tip = "Never use scented, splash-less, or color-safe bleach formulas."
            )
        )

        PrepCategory.BASIC_SUPPLIES -> listOf(
            CategoryGuideEntry(
                title = "Heavy-Duty Manual Can Opener",
                subtitle = "Essential when electric openers stop during outages",
                meta = "Keep 1 primary + 1 spare",
                tip = "Store directly beside your canned goods shelf."
            ),
            CategoryGuideEntry(
                title = "Outdoor Camp Stove & Sealed Fuel",
                subtitle = "Boil water and heat meals safely outdoors",
                meta = "Never operate indoors",
                tip = "Always vent outdoor spaces to avoid carbon monoxide danger."
            ),
            CategoryGuideEntry(
                title = "Headlamps, Lanterns & Tableware",
                subtitle = "Hands-free prep lighting and water-saving disposable plates",
                meta = "Include spare batteries",
                tip = "Disposable bowls save liters of precious drinking water during emergencies."
            )
        )

        PrepCategory.SPECIAL_DIETARY -> listOf(
            CategoryGuideEntry(
                title = "Infant Formula & Ready-to-Feed Bottles",
                subtitle = "Dedicated nutrition buffer for babies and toddlers",
                meta = "Check exact expiry monthly",
                tip = "Never dilute formula beyond label directions during shortages."
            ),
            CategoryGuideEntry(
                title = "Allergy-Safe & Gluten-Free Reserves",
                subtitle = "Rice cakes, sunflower butter, certified GF oats, safe proteins",
                meta = "Clearly label per person",
                tip = "Separate allergy-safe bins to prevent accidental cross-contamination."
            ),
            CategoryGuideEntry(
                title = "Low-Sodium & Diabetic Care Snacks",
                subtitle = "Fast-acting glucose tablets plus balanced protein pairings",
                meta = "Keep in both home & go-bag",
                tip = "Keep a laminated card listing every household member's dietary restrictions."
            )
        )

        PrepCategory.FOOD_STORAGE -> listOf(
            CategoryGuideEntry(
                title = "Ideal Climate Conditions",
                subtitle = "Keep reserves cool, dark, and dry",
                meta = "10°C–21°C (50°F–70°F)",
                tip = "Avoid garages with extreme summer heat swings or damp floors."
            ),
            CategoryGuideEntry(
                title = "Mylar Bags & Oxygen Absorbers",
                subtitle = "Dramatically extend dry grain and legume life",
                meta = "300–500 cc O2 absorber / gal",
                tip = "Place sealed Mylar pouches inside food-grade lidded buckets against pests."
            ),
            CategoryGuideEntry(
                title = "FIFO Rotation & Inspection",
                subtitle = "First-In, First-Out shelf discipline",
                meta = "Audit every 90 days",
                tip = "Discard swollen, deeply dented, leaking, or heavily rusted cans immediately."
            )
        )

        PrepCategory.MEAL_PLANNING -> listOf(
            CategoryGuideEntry(
                title = "Day 1–3: Outage Priority Menu",
                subtitle = "Use fridge items first, then zero-cook pantry staples",
                meta = "2,000 kcal adult baseline",
                tip = "Example: oats + nut butter, bean & tuna salad, crackers + fruit."
            ),
            CategoryGuideEntry(
                title = "Day 4–14: Pantry Rotation Menu",
                subtitle = "Simple one-pot rice, beans, canned veg, and spice blends",
                meta = "Minimal water & fuel",
                tip = "Seasonings and broth cubes prevent appetite fatigue during stress."
            ),
            CategoryGuideEntry(
                title = "Comfort & Morale Foods",
                subtitle = "Coffee, tea, honey, cocoa, and favorite family treats",
                meta = "High psychological value",
                tip = "Familiar foods matter enormously for children during emergencies."
            )
        )
    }
}
