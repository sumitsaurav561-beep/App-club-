package com.example.model

object StyleCatalog {

    val stylePacks: List<IconPack> = listOf(
        IconPack.NEON,
        IconPack.GLASS,
        IconPack.MINIMAL,
        IconPack.GOLD,
        IconPack.RETRO
    )

    val templates: List<CuratedStyleTemplate> = listOf(
        // NEON PULSE (12 curated looks)
        CuratedStyleTemplate("neon_violet", "Cyber Violet", IconPack.NEON, IconShape.SQUIRCLE, IconFrame.NEON_GLOW, 0xFF140B3B, 0xFF6C3BFF, 0xFF3CE8FA, "bolt"),
        CuratedStyleTemplate("neon_laser", "Laser Pink", IconPack.NEON, IconShape.CIRCLE, IconFrame.NEON_GLOW, 0xFF21072A, 0xFFFF2E88, 0xFFFFFFFF, "heart"),
        CuratedStyleTemplate("neon_aqua", "Hyper Aqua", IconPack.NEON, IconShape.HEXAGON, IconFrame.NEON_GLOW, 0xFF041D32, 0xFF00D4FF, 0xFFE6FFFF, "music"),
        CuratedStyleTemplate("neon_lime", "Acid Matrix", IconPack.NEON, IconShape.ROUNDED, IconFrame.NEON_GLOW, 0xFF091D12, 0xFF00E676, 0xFFDCFFE8, "game"),
        CuratedStyleTemplate("neon_plasma", "Plasma Wave", IconPack.NEON, IconShape.SQUIRCLE, IconFrame.DOUBLE_RING, 0xFF280B57, 0xFFFF3E8A, 0xFFFFEB3B, "flame"),
        CuratedStyleTemplate("neon_indigo", "Ultra Pulse", IconPack.NEON, IconShape.DIAMOND, IconFrame.NEON_GLOW, 0xFF0E082C, 0xFF536DFE, 0xFF64FFDA, "spark"),
        CuratedStyleTemplate("neon_solar", "Solar Flare", IconPack.NEON, IconShape.CIRCLE, IconFrame.NEON_GLOW, 0xFF2C0B0E, 0xFFFF6D00, 0xFFFFF176, "sun"),
        CuratedStyleTemplate("neon_mint", "Electro Mint", IconPack.NEON, IconShape.TEARDROP, IconFrame.NEON_GLOW, 0xFF07252B, 0xFF1DE9B6, 0xFFFFFFFF, "chat"),
        CuratedStyleTemplate("neon_berry", "Berry Glow", IconPack.NEON, IconShape.SHIELD, IconFrame.NEON_GLOW, 0xFF22093A, 0xFFE040FB, 0xFFFFE5FF, "camera"),
        CuratedStyleTemplate("neon_volt", "Volt Gold", IconPack.NEON, IconShape.HEXAGON, IconFrame.DOUBLE_RING, 0xFF1A1604, 0xFFFFD600, 0xFFFFFFFF, "rocket"),
        CuratedStyleTemplate("neon_arctic", "Neon Frost", IconPack.NEON, IconShape.SQUIRCLE, IconFrame.NEON_GLOW, 0xFF0A1647, 0xFF00B0FF, 0xFF80D8FF, "globe"),
        CuratedStyleTemplate("neon_crimson", "Crimson Arc", IconPack.NEON, IconShape.ROUNDED, IconFrame.NEON_GLOW, 0xFF260512, 0xFFFF1744, 0xFFFFCDD2, "play"),

        // CRYSTAL GLASS (12 curated looks)
        CuratedStyleTemplate("glass_sky", "Sky Prism", IconPack.GLASS, IconShape.SQUIRCLE, IconFrame.GLASS_BEVEL, 0xFF4FC3F7, 0xFF7C4DFF, 0xFFFFFFFF, "cloud"),
        CuratedStyleTemplate("glass_rose", "Rose Quartz", IconPack.GLASS, IconShape.CIRCLE, IconFrame.GLASS_BEVEL, 0xFFFF80AB, 0xFFFFB74D, 0xFFFFFFFF, "heart"),
        CuratedStyleTemplate("glass_mint", "Mint Dew", IconPack.GLASS, IconShape.ROUNDED, IconFrame.GLASS_BEVEL, 0xFF26C6DA, 0xFF69F0AE, 0xFFFFFFFF, "leaf"),
        CuratedStyleTemplate("glass_iris", "Amethyst Mist", IconPack.GLASS, IconShape.SQUIRCLE, IconFrame.GLASS_BEVEL, 0xFFB388FF, 0xFF40C4FF, 0xFFFFFFFF, "diamond"),
        CuratedStyleTemplate("glass_peach", "Peach Aura", IconPack.GLASS, IconShape.TEARDROP, IconFrame.GLASS_BEVEL, 0xFFFF8A65, 0xFFF48FB1, 0xFFFFFFFF, "camera"),
        CuratedStyleTemplate("glass_ocean", "Ocean Frost", IconPack.GLASS, IconShape.HEXAGON, IconFrame.GLASS_BEVEL, 0xFF0288D1, 0xFF26A69A, 0xFFFFFFFF, "compass"),
        CuratedStyleTemplate("glass_pearl", "Pearl Glaze", IconPack.GLASS, IconShape.CIRCLE, IconFrame.DOUBLE_RING, 0xFFE8EAF6, 0xFFD1C4E9, 0xFF4527A0, "star"),
        CuratedStyleTemplate("glass_aurora", "Aurora Glass", IconPack.GLASS, IconShape.SQUIRCLE, IconFrame.GLASS_BEVEL, 0xFF00E5FF, 0xFFD500F9, 0xFFFFFFFF, "spark"),
        CuratedStyleTemplate("glass_sunlit", "Sunlit Glass", IconPack.GLASS, IconShape.ROUNDED, IconFrame.GLASS_BEVEL, 0xFFFFD54F, 0xFFFF7043, 0xFFFFFFFF, "sun"),
        CuratedStyleTemplate("glass_lavender", "Lilac Frost", IconPack.GLASS, IconShape.SHIELD, IconFrame.GLASS_BEVEL, 0xFF9575CD, 0xFFCE93D8, 0xFFFFFFFF, "lock"),
        CuratedStyleTemplate("glass_teal", "Lagoon Crystal", IconPack.GLASS, IconShape.DIAMOND, IconFrame.GLASS_BEVEL, 0xFF00ACC1, 0xFF5E35B1, 0xFFFFFFFF, "music"),
        CuratedStyleTemplate("glass_berry", "Berry Frosted", IconPack.GLASS, IconShape.SQUIRCLE, IconFrame.GLASS_BEVEL, 0xFFEC407A, 0xFF7E57C2, 0xFFFFFFFF, "chat"),

        // PURE MINIMAL (12 curated looks)
        CuratedStyleTemplate("min_porcelain", "Porcelain Ink", IconPack.MINIMAL, IconShape.SQUIRCLE, IconFrame.NONE, 0xFFF7F5FF, 0xFFEDE8FF, 0xFF1F1646, "mail"),
        CuratedStyleTemplate("min_obsidian", "Matte Obsidian", IconPack.MINIMAL, IconShape.SQUIRCLE, IconFrame.NONE, 0xFF1C1C26, 0xFF2C2C3A, 0xFFF5F5FA, "phone"),
        CuratedStyleTemplate("min_sage", "Sage Pebble", IconPack.MINIMAL, IconShape.CIRCLE, IconFrame.NONE, 0xFFDCECE2, 0xFFC5E1D0, 0xFF1A4331, "leaf"),
        CuratedStyleTemplate("min_terracotta", "Clay Studio", IconPack.MINIMAL, IconShape.ROUNDED, IconFrame.NONE, 0xFFFBE4DC, 0xFFF5CBBF, 0xFF7A2818, "coffee"),
        CuratedStyleTemplate("min_cobalt", "Swiss Cobalt", IconPack.MINIMAL, IconShape.SQUIRCLE, IconFrame.NONE, 0xFF2454FF, 0xFF1A3FD4, 0xFFFFFFFF, "compass"),
        CuratedStyleTemplate("min_blush", "Soft Blush", IconPack.MINIMAL, IconShape.CIRCLE, IconFrame.NONE, 0xFFFFE4EE, 0xFFFFCFE2, 0xFF88134A, "heart"),
        CuratedStyleTemplate("min_sand", "Warm Sand", IconPack.MINIMAL, IconShape.ROUNDED, IconFrame.DASHED, 0xFFF5ECD9, 0xFFEADBC0, 0xFF4D3B1F, "book"),
        CuratedStyleTemplate("min_slate", "Nordic Slate", IconPack.MINIMAL, IconShape.SQUIRCLE, IconFrame.NONE, 0xFF334155, 0xFF1E293B, 0xFFE2E8F0, "settings"),
        CuratedStyleTemplate("min_butter", "Butter Cream", IconPack.MINIMAL, IconShape.TEARDROP, IconFrame.NONE, 0xFFFFF5CC, 0xFFFFE999, 0xFF5C4400, "sun"),
        CuratedStyleTemplate("min_sky", "Cloud Mist", IconPack.MINIMAL, IconShape.CIRCLE, IconFrame.NONE, 0xFFE0F2FE, 0xFFBAE6FD, 0xFF0C4A6E, "cloud"),
        CuratedStyleTemplate("min_plum", "Velvet Plum", IconPack.MINIMAL, IconShape.SQUIRCLE, IconFrame.NONE, 0xFF4A1D66, 0xFF34114B, 0xFFF5E6FF, "headphones"),
        CuratedStyleTemplate("min_emerald", "Studio Jade", IconPack.MINIMAL, IconShape.HEXAGON, IconFrame.NONE, 0xFF0F766E, 0xFF115E59, 0xFFCCFBF1, "wallet"),

        // ROYAL GOLD (12 curated looks)
        CuratedStyleTemplate("gold_noir", "Obsidian Gold", IconPack.GOLD, IconShape.SQUIRCLE, IconFrame.GOLD_TRIM, 0xFF121014, 0xFF28221A, 0xFFFFD56B, "crown"),
        CuratedStyleTemplate("gold_bullion", "Solid Bullion", IconPack.GOLD, IconShape.SHIELD, IconFrame.GOLD_TRIM, 0xFFF6D365, 0xFFB8860B, 0xFF2A1C00, "trophy"),
        CuratedStyleTemplate("gold_emerald", "Emerald Crown", IconPack.GOLD, IconShape.HEXAGON, IconFrame.GOLD_TRIM, 0xFF062C22, 0xFF0F5C45, 0xFFFFD97D, "diamond"),
        CuratedStyleTemplate("gold_ruby", "Ruby Velvet", IconPack.GOLD, IconShape.CIRCLE, IconFrame.GOLD_TRIM, 0xFF3E0718, 0xFF7A102E, 0xFFFFDF8E, "heart"),
        CuratedStyleTemplate("gold_sapphire", "Royal Sapphire", IconPack.GOLD, IconShape.SQUIRCLE, IconFrame.GOLD_TRIM, 0xFF091B47, 0xFF173D8A, 0xFFFFD56B, "star"),
        CuratedStyleTemplate("gold_champagne", "Champagne Silk", IconPack.GOLD, IconShape.ROUNDED, IconFrame.GOLD_TRIM, 0xFFF8E7C8, 0xFFE3C086, 0xFF47300C, "spark"),
        CuratedStyleTemplate("gold_bronze", "Heritage Bronze", IconPack.GOLD, IconShape.SHIELD, IconFrame.DOUBLE_RING, 0xFF2D1910, 0xFF6B3E26, 0xFFFFD4A3, "shield"),
        CuratedStyleTemplate("gold_amethyst", "Imperial Violet", IconPack.GOLD, IconShape.DIAMOND, IconFrame.GOLD_TRIM, 0xFF220A3E, 0xFF4E1B7E, 0xFFFFDA75, "key"),
        CuratedStyleTemplate("gold_onyx", "Onyx Ribbon", IconPack.GOLD, IconShape.CIRCLE, IconFrame.DOUBLE_RING, 0xFF18181F, 0xFF0B0B0F, 0xFFF4C44E, "clock"),
        CuratedStyleTemplate("gold_rose", "Rose Gold Luxe", IconPack.GOLD, IconShape.SQUIRCLE, IconFrame.GOLD_TRIM, 0xFF3A1A22, 0xFFB76E79, 0xFFFFF0E5, "gift"),
        CuratedStyleTemplate("gold_ivory", "Ivory Gilded", IconPack.GOLD, IconShape.ROUNDED, IconFrame.GOLD_TRIM, 0xFFFFFBF2, 0xFFF3E5C8, 0xFF9A6B13, "wallet"),
        CuratedStyleTemplate("gold_midnight", "Midnight Brass", IconPack.GOLD, IconShape.HEXAGON, IconFrame.GOLD_TRIM, 0xFF0E172A, 0xFF1E293B, 0xFFEAB308, "compass"),

        // RETRO ARCADE (12 curated looks)
        CuratedStyleTemplate("retro_sunset", "Synth Sunset", IconPack.RETRO, IconShape.ROUNDED, IconFrame.RETRO_PIXEL, 0xFFFF512F, 0xFFDD2476, 0xFFFFF3B0, "sun"),
        CuratedStyleTemplate("retro_8bit", "8-Bit Turbo", IconPack.RETRO, IconShape.ROUNDED, IconFrame.RETRO_PIXEL, 0xFF1E3C72, 0xFF2A5298, 0xFFFFEB3B, "game"),
        CuratedStyleTemplate("retro_vapor", "Vapor Mint", IconPack.RETRO, IconShape.SQUIRCLE, IconFrame.RETRO_PIXEL, 0xFFFF75C3, 0xFF38EF7D, 0xFF1A103D, "music"),
        CuratedStyleTemplate("retro_crt", "CRT Amber", IconPack.RETRO, IconShape.ROUNDED, IconFrame.RETRO_PIXEL, 0xFF2B1B0E, 0xFF5A3310, 0xFFFFB300, "tv"),
        CuratedStyleTemplate("retro_cassette", "Cassette Cream", IconPack.RETRO, IconShape.SQUIRCLE, IconFrame.DOUBLE_RING, 0xFFF4E4C1, 0xFFE9C46A, 0xFF264653, "radio"),
        CuratedStyleTemplate("retro_pixel", "Pixel Berry", IconPack.RETRO, IconShape.HEXAGON, IconFrame.RETRO_PIXEL, 0xFF6A11CB, 0xFF2575FC, 0xFFFFD166, "rocket"),
        CuratedStyleTemplate("retro_coral", "Arcade Coral", IconPack.RETRO, IconShape.CIRCLE, IconFrame.RETRO_PIXEL, 0xFFFF6B6B, 0xFFFFD93D, 0xFF1E1B4B, "flame"),
        CuratedStyleTemplate("retro_teal", "Miami 1986", IconPack.RETRO, IconShape.SQUIRCLE, IconFrame.RETRO_PIXEL, 0xFF00C9FF, 0xFFFF4B8B, 0xFFFFFFFF, "headphones"),
        CuratedStyleTemplate("retro_forest", "Cartridge Green", IconPack.RETRO, IconShape.ROUNDED, IconFrame.RETRO_PIXEL, 0xFF1B4332, 0xFF40916C, 0xFFD8F3DC, "bolt"),
        CuratedStyleTemplate("retro_cherry", "Jukebox Red", IconPack.RETRO, IconShape.CIRCLE, IconFrame.DOUBLE_RING, 0xFFD90429, 0xFFEF233C, 0xFFFFF8E8, "play"),
        CuratedStyleTemplate("retro_indigo", "Laser Grid", IconPack.RETRO, IconShape.DIAMOND, IconFrame.RETRO_PIXEL, 0xFF240046, 0xFF7B2CBF, 0xFF00F5D4, "code"),
        CuratedStyleTemplate("retro_gold", "Coin Op Gold", IconPack.RETRO, IconShape.SHIELD, IconFrame.RETRO_PIXEL, 0xFFFF9F1C, 0xFFE71D36, 0xFFFFFBE6, "trophy")
    )

    val glyphs: List<GlyphOption> = listOf(
        // Popular
        GlyphOption("spark", "Spark", "Popular"),
        GlyphOption("star", "Star", "Popular"),
        GlyphOption("heart", "Heart", "Popular"),
        GlyphOption("bolt", "Bolt", "Popular"),
        GlyphOption("crown", "Crown", "Popular"),
        GlyphOption("flame", "Flame", "Popular"),
        GlyphOption("diamond", "Diamond", "Popular"),
        GlyphOption("rocket", "Rocket", "Popular"),
        // Social
        GlyphOption("chat", "Chat", "Social"),
        GlyphOption("phone", "Phone", "Social"),
        GlyphOption("mail", "Mail", "Social"),
        GlyphOption("globe", "Globe", "Social"),
        GlyphOption("share", "Share", "Social"),
        GlyphOption("bell", "Bell", "Social"),
        GlyphOption("person", "Profile", "Social"),
        GlyphOption("group", "Squad", "Social"),
        // Media
        GlyphOption("camera", "Camera", "Media"),
        GlyphOption("music", "Music", "Media"),
        GlyphOption("play", "Play", "Media"),
        GlyphOption("headphones", "Audio", "Media"),
        GlyphOption("mic", "Mic", "Media"),
        GlyphOption("tv", "Cinema", "Media"),
        GlyphOption("radio", "Radio", "Media"),
        GlyphOption("palette", "Studio", "Media"),
        // Games & Fun
        GlyphOption("game", "Arcade", "Games"),
        GlyphOption("trophy", "Trophy", "Games"),
        GlyphOption("dice", "Dice", "Games"),
        GlyphOption("target", "Target", "Games"),
        GlyphOption("ghost", "Pixel", "Games"),
        GlyphOption("ticket", "Ticket", "Games"),
        GlyphOption("gift", "Gift", "Games"),
        GlyphOption("paw", "Pet", "Games"),
        // Finance & Shop
        GlyphOption("wallet", "Wallet", "Finance"),
        GlyphOption("bag", "Shop", "Finance"),
        GlyphOption("card", "Card", "Finance"),
        GlyphOption("chart", "Stocks", "Finance"),
        GlyphOption("coin", "Coin", "Finance"),
        GlyphOption("tag", "Deals", "Finance"),
        GlyphOption("bank", "Vault", "Finance"),
        GlyphOption("percent", "Offers", "Finance"),
        // Tools & Utility
        GlyphOption("settings", "Gear", "Tools"),
        GlyphOption("search", "Search", "Tools"),
        GlyphOption("clock", "Clock", "Tools"),
        GlyphOption("calendar", "Calendar", "Tools"),
        GlyphOption("folder", "Files", "Tools"),
        GlyphOption("lock", "Security", "Tools"),
        GlyphOption("shield", "Shield", "Tools"),
        GlyphOption("code", "Code", "Tools"),
        // Travel & Nature
        GlyphOption("compass", "Compass", "Lifestyle"),
        GlyphOption("pin", "Maps", "Lifestyle"),
        GlyphOption("plane", "Flight", "Lifestyle"),
        GlyphOption("car", "Drive", "Lifestyle"),
        GlyphOption("sun", "Sun", "Lifestyle"),
        GlyphOption("moon", "Moon", "Lifestyle"),
        GlyphOption("cloud", "Cloud", "Lifestyle"),
        GlyphOption("leaf", "Nature", "Lifestyle"),
        GlyphOption("coffee", "Cafe", "Lifestyle"),
        GlyphOption("book", "Read", "Lifestyle"),
        GlyphOption("key", "Key", "Lifestyle"),
        GlyphOption("infinity", "Loop", "Lifestyle")
    )

    val glyphCategories: List<String> = listOf(
        "Popular", "Social", "Media", "Games", "Finance", "Tools", "Lifestyle"
    )

    val gradientSwatches: List<StudioGradientSwatch> = listOf(
        StudioGradientSwatch("Electric Violet", 0xFF6C3BFF, 0xFFFF3E8A, 0xFFFFFFFF),
        StudioGradientSwatch("Cyber Ocean", 0xFF00C2D1, 0xFF4F46E5, 0xFFFFFFFF),
        StudioGradientSwatch("Sunset Coral", 0xFFFF5F6D, 0xFFFFC371, 0xFFFFFFFF),
        StudioGradientSwatch("Neon Mint", 0xFF00F260, 0xFF0575E6, 0xFFFFFFFF),
        StudioGradientSwatch("Royal Gold", 0xFF141118, 0xFF332816, 0xFFFFD56B),
        StudioGradientSwatch("Liquid Gold", 0xFFF6D365, 0xFFB8860B, 0xFF261900),
        StudioGradientSwatch("Midnight Neon", 0xFF0F0C29, 0xFF302B63, 0xFF3CE8FA),
        StudioGradientSwatch("Rose Velvet", 0xFFDA22FF, 0xFF9733EE, 0xFFFFFFFF),
        StudioGradientSwatch("Frosted Sky", 0xFF56CCF2, 0xFF2F80ED, 0xFFFFFFFF),
        StudioGradientSwatch("Peach Sorbet", 0xFFFF9A9E, 0xFFFAD0C4, 0xFF4A152C),
        StudioGradientSwatch("Emerald Luxe", 0xFF0B3B2E, 0xFF11998E, 0xFFFFE082),
        StudioGradientSwatch("Ruby Glow", 0xFF8E0E00, 0xFF1F1C18, 0xFFFFD180),
        StudioGradientSwatch("Porcelain Clean", 0xFFF7F5FF, 0xFFE6E0FF, 0xFF201547),
        StudioGradientSwatch("Obsidian Matte", 0xFF1E1E2C, 0xFF111119, 0xFFFFFFFF),
        StudioGradientSwatch("Sage Studio", 0xFFD4EFE0, 0xFFAEE0C5, 0xFF133A27),
        StudioGradientSwatch("Retro Arcade", 0xFFFF512F, 0xFFDD2476, 0xFFFFF59D),
        StudioGradientSwatch("Vaporwave", 0xFFFF75C3, 0xFF38EF7D, 0xFF190E36),
        StudioGradientSwatch("Sunlit Amber", 0xFFFFB800, 0xFFFF6B00, 0xFFFFFFFF),
        StudioGradientSwatch("Swiss Cobalt", 0xFF2563EB, 0xFF1D4ED8, 0xFFFFFFFF),
        StudioGradientSwatch("Lavender Mist", 0xFFA18CD1, 0xFFFBC2EB, 0xFF2E1065)
    )

    val tintSwatches: List<Pair<String, Long>> = listOf(
        "Original" to 0x00000000L,
        "Pure White" to 0xFFFFFFFFL,
        "Deep Ink" to 0xFF16132BL,
        "Neon Cyan" to 0xFF3CE8FAL,
        "Neon Pink" to 0xFFFF4D9AL,
        "Royal Gold" to 0xFFFFD56BL,
        "Acid Lime" to 0xFF5CFF8AL,
        "Electric Violet" to 0xFF8C5EFFL,
        "Sunlit Yellow" to 0xFFFFE64DL,
        "Coral Red" to 0xFFFF5252L,
        "Sky Blue" to 0xFF64B5F6L,
        "Warm Ivory" to 0xFFFFF5E1L
    )
}
