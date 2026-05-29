package com.example.game.model

import androidx.compose.ui.graphics.Color

enum class ArenaType(
    val title: String,
    val subtitle: String,
    val primaryColorHex: String,
    val secondaryColorHex: String,
    val floorColorHex: String,
    val atmosphericDetail: String
) {
    ROOFTOP(
        title = "City Rooftop Night",
        subtitle = "Metropolitan heights, moonlight wind, neon skyscraper horizons",
        primaryColorHex = "#1D3557", // Nocturnal midnight navy
        secondaryColorHex = "#E63946", // Glowing red warning beacons
        floorColorHex = "#2B2D42", // Gray concrete tiles
        atmosphericDetail = "MOON_STARS_METROPOLIS"
    ),
    UNDERGROUND(
        title = "Underground Fight Club",
        subtitle = "Rusty heavy iron chains, neon tubes, sweaty steel cages",
        primaryColorHex = "#1F1A24", // Rusty brick black
        secondaryColorHex = "#FF007F", // Bright cyber magenta neon
        floorColorHex = "#241510", // Grunge wooden floor
        atmosphericDetail = "NEON_CAGE_CHAINS"
    ),
    STREET(
        title = "Street Fighting Arena",
        subtitle = "Broken asphalt, vibrant modern graffiti walls, warm streetlights",
        primaryColorHex = "#0E0E10", // Street asphalt shadow
        secondaryColorHex = "#F5A623", // Amber streetlight glow
        floorColorHex = "#1C1C1E", // Concrete gravel curb
        atmosphericDetail = "STREET_GRAFFITI_LIGHT"
    )
}
