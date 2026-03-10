package com.autowall.app.data

import com.google.gson.annotations.SerializedName

data class CloudinaryWallpaper(
    @SerializedName("public_id")
    val publicId: String,
    @SerializedName("secure_url")
    val secureUrl: String,
    @SerializedName("width")
    val width: Int,
    @SerializedName("height")
    val height: Int,
    @SerializedName("format")
    val format: String,
    @SerializedName("tags")
    val tags: List<String> = emptyList(),
    @SerializedName("created_at")
    val createdAt: String = "",
    @SerializedName("context")
    val context: Map<String, Any>? = null
) {
    fun getThumbnailUrl(): String {
        return "https://res.cloudinary.com/dpp76da1j/image/upload/c_fill,w_400,h_600,q_auto,f_auto/$publicId.$format"
    }
    
    fun getFullUrl(): String {
        return "https://res.cloudinary.com/dpp76da1j/image/upload/q_auto,f_auto/$publicId.$format"
    }
    
    fun getDownloadCount(): Int {
        return context?.get("downloads")?.toString()?.toIntOrNull() ?: 0
    }
}

data class CloudinaryResponse(
    @SerializedName("resources")
    val resources: List<CloudinaryWallpaper>,
    @SerializedName("next_cursor")
    val nextCursor: String? = null
)

enum class WallpaperCategory(
    val tag: String,
    val displayName: String,
    val emoji: String
) {
    NATURE("nature", "Nature & Landscapes", "🌿"),
    ABSTRACT("abstract", "Abstract Art", "🎨"),
    MINIMAL("minimal", "Minimalist Designs", "⚪"),
    ANIMALS("animals", "Animals & Wildlife", "🐾"),
    CITY("city", "Urban & Cityscapes", "🏙️"),
    SPACE("space", "Space & Astronomy", "🌌"),
    CARS("cars", "Vehicles & Cars", "🚗"),
    ANIME("anime", "Anime & Manga", "🎭"),
    ARCHITECTURE("architecture", "Buildings & Architecture", "🏛️"),
    TECHNOLOGY("technology", "Tech & Gadgets", "💻"),
    FOOD("food", "Food & Drinks", "🍔"),
    SPORTS("sports", "Sports & Fitness", "⚽"),
    ART("art", "Artwork & Paintings", "🖼️"),
    DARK("dark", "Dark Mode Wallpapers", "🌑"),
    OTHER("other", "Miscellaneous", "📷");
    
    companion object {
        fun fromTag(tag: String): WallpaperCategory? {
            return values().find { it.tag == tag }
        }
    }
}
