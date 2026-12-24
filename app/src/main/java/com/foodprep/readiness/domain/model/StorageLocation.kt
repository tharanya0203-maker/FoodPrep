package com.foodprep.readiness.domain.model

enum class StorageLocation(val displayName: String) {
    PANTRY("Main Pantry"),
    BASEMENT("Cool Basement"),
    CLOSET("Hall Closet"),
    GARAGE("Garage Shelf"),
    GO_BAG("Evacuation Go-Bag"),
    FREEZER("Deep Freezer"),
    VEHICLE("Vehicle Kit");

    companion object {
        fun fromName(raw: String): StorageLocation =
            entries.firstOrNull { it.name == raw } ?: PANTRY
    }
}
