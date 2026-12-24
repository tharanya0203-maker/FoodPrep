package com.foodprep.readiness.domain.model

data class EmergencyFoodEntry(
    val id: String,
    val name: String,
    val prepCategory: PrepCategory,
    val pantryCategory: FoodCategory,
    val description: String,
    val storageInstructions: String,
    val shelfLifeConditions: String,
    val preparationSteps: String,
    val equipmentNeeded: String,
    val allergens: String,
    val dietaryTags: String,
    val noCookReady: Boolean,
    val sourceNote: String
)

/**
 * Resolves the best matching structured catalog entry for a personal Pantry FoodItem
 * so every stocked food card opens its exact corresponding detail page.
 */
fun List<EmergencyFoodEntry>.findBestMatchFor(item: FoodItem): EmergencyFoodEntry? {
    if (isEmpty()) return null
    val normalizedName = item.name.trim().lowercase()

    // 1. Exact or substring match
    firstOrNull { it.name.lowercase() == normalizedName }?.let { return it }
    firstOrNull { normalizedName.contains(it.name.lowercase().substringBefore(" (")) }?.let { return it }

    // 2. Keyword scoring (strongest domain token match)
    val stopWords = setOf("canned", "dried", "dry", "whole", "grain", "long", "in", "or", "and", "of", "the", "food", "mix", "packs")
    val itemTokens = normalizedName
        .split(Regex("[^a-z0-9]+"))
        .filter { it.length >= 3 && it !in stopWords }
        .toSet()

    val keywordWinner = this
        .map { entry ->
            val entryTokens = entry.name.lowercase()
                .split(Regex("[^a-z0-9]+"))
                .filter { it.length >= 3 && it !in stopWords }
                .toSet()
            val overlap = itemTokens.intersect(entryTokens).size
            entry to overlap
        }
        .filter { it.second > 0 }
        .maxByOrNull { it.second }
        ?.first
    if (keywordWinner != null) return keywordWinner

    // 3. Fallback to same pantry category
    return firstOrNull { it.pantryCategory == item.category }
}
