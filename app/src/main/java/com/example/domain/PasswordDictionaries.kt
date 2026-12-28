package com.example.domain

/**
 * Curated offline dataset of frequent breached passwords, common dictionary roots,
 * keyboard sequences, and clean diceware words for memorable passphrase generation.
 */
object PasswordDictionaries {

    val COMMON_PASSWORDS: Set<String> = setOf(
        "123456", "password", "12345678", "qwerty", "123456789", "12345", "1234",
        "111111", "1234567", "dragon", "123123", "baseball", "abc123", "football",
        "monkey", "letmein", "shadow", "master", "666666", "qwertyuiop", "123321",
        "mustang", "1234567890", "michael", "654321", "superman", "1qaz2wsx", "7777777",
        "121212", "000000", "qazwsx", "123qwe", "killer", "trustno1", "jordan",
        "jennifer", "zxcvbnm", "asdfgh", "hunter", "buster", "soccer", "harley",
        "batman", "andrew", "tigger", "sunshine", "iloveyou", "2000", "charlie",
        "robert", "thomas", "hockey", "ranger", "daniel", "starwars", "klaster",
        "112233", "george", "computer", "michelle", "jessica", "pepper", "1111",
        "zxcvbn", "555555", "11111111", "131313", "freedom", "777777", "pass",
        "maggie", "159753", "aaaaaa", "ginger", "princess", "joshua", "cheese",
        "amanda", "summer", "love", "ashley", "nicole", "chelsea", "biteme",
        "matthew", "access", "yankees", "987654321", "dallas", "austin", "thunder",
        "taylor", "matrix", "mobilemail", "mom", "monitor", "monitoring", "montana",
        "moon", "moscow", "password1", "password123", "passw0rd", "p@ssword",
        "p@ssw0rd", "admin", "admin123", "administrator", "root", "toor", "welcome",
        "welcome1", "welcome123", "login", "guest", "changeme", "default", "secret",
        "testing", "test123", "qwerty123", "qwerty1", "abc12345", "letmein1",
        "football1", "monkey123", "ninja", "flower", "butter", "cookie", "coffee",
        "apple", "orange", "banana", "purple", "yellow", "silver", "golden",
        "winter", "spring", "autumn", "january", "february", "december", "hello",
        "hello123", "world", "india", "london", "paris", "tokyo", "canada",
        "america", "freedom1", "security", "cyber", "hacker", "matrix123", "iphone",
        "android", "google", "facebook", "instagram", "twitter", "netflix", "amazon",
        "spotify", "microsoft", "samsung", "xbox", "playstation", "pokemon", "naruto",
        "avengers", "ironman", "spiderman", "joker", "snoopy", "scooter", "merlin",
        "wizard", "angel", "forever", "lovely", "sweetheart", "diamond", "emerald",
        "thunder1", "storm", "falcon", "phoenix", "tiger", "panther", "eagle",
        "wolf", "shark", "dolphin", "killer1", "master1", "shadow1", "starlight"
    )

    val COMMON_WORDS: List<String> = listOf(
        "password", "welcome", "admin", "secret", "login", "master", "dragon",
        "monkey", "shadow", "summer", "winter", "spring", "autumn", "flower",
        "love", "family", "friend", "happy", "lucky", "sunshine", "rainbow",
        "coffee", "cookie", "pizza", "chocolate", "apple", "banana", "orange",
        "football", "baseball", "soccer", "hockey", "tennis", "batman", "superman",
        "ninja", "matrix", "security", "access", "system", "mobile", "phone",
        "computer", "internet", "online", "digital", "google", "amazon", "apple",
        "silver", "golden", "purple", "yellow", "green", "black", "white",
        "freedom", "forever", "angel", "queen", "king", "prince", "star",
        "moon", "tiger", "eagle", "falcon", "wolf", "bear", "lion",
        "home", "work", "office", "school", "college", "music", "guitar",
        "hello", "world", "india", "america", "london", "paris", "tokyo"
    )

    val KEYBOARD_ROWS: List<String> = listOf(
        "qwertyuiop",
        "asdfghjkl",
        "zxcvbnm",
        "1234567890",
        "!@#$%^&*()",
        "1qaz2wsx3edc4rfv5tgb6yhn7ujm8ik9ol0p",
        "qazwsxedcrfvtgbyhnujmikolp"
    )

    val PASSPHRASE_WORDS: List<String> = listOf(
        "anchor", "alpine", "amber", "atlas", "aurora", "badge", "breeze", "beacon",
        "birch", "boulder", "brisk", "canyon", "carbon", "cedar", "cipher", "citrus",
        "clover", "cobalt", "comet", "compass", "copper", "coral", "cosmic", "crane",
        "crest", "crimson", "crystal", "delta", "drift", "dune", "echo", "ember",
        "emerald", "epoch", "falcon", "fable", "fern", "flint", "flora", "forge",
        "frost", "galaxy", "garnet", "glacier", "glide", "granite", "grove", "harbor",
        "haven", "hazel", "helix", "horizon", "indigo", "iris", "island", "ivory",
        "jasper", "jigsaw", "juniper", "kepler", "kernel", "kinetic", "kodiak", "lagoon",
        "lantern", "larch", "laser", "laurel", "ledger", "linen", "lotus", "lunar",
        "lynx", "magnet", "maple", "marble", "meadow", "merit", "mesa", "meteor",
        "mint", "mirage", "monarch", "mosaic", "nebula", "nectar", "nimbus", "nomad",
        "nova", "oak", "oasis", "obsidian", "onyx", "opal", "orbit", "orchid",
        "osprey", "otter", "oxygen", "pacific", "palette", "panther", "pebble", "pelican",
        "pepper", "petal", "photon", "pilot", "pine", "pixel", "planet", "plasma",
        "plaza", "plume", "polar", "portal", "prism", "pulse", "quartz", "quest",
        "quiver", "radar", "rapids", "raven", "reef", "relic", "ridge", "ripple",
        "river", "robin", "rocket", "rowan", "ruby", "saddle", "saffron", "sailor",
        "salmon", "saturn", "scout", "sequoia", "shadow", "shield", "sierra", "signal",
        "silver", "slate", "solar", "solstice", "sonar", "spark", "spruce", "squid",
        "star", "static", "steam", "stellar", "stone", "stream", "stride", "summit",
        "sunset", "swift", "symbol", "tango", "tempo", "terra", "thistle", "thrive",
        "timber", "titan", "topaz", "torch", "trail", "tundra", "turbine", "umber",
        "union", "uplift", "valley", "vapor", "vector", "velvet", "venture", "verge",
        "vessel", "veto", "vibrant", "victor", "violet", "vista", "vivid", "vortex",
        "voyage", "walnut", "warden", "wave", "willow", "window", "winter", "wren",
        "xenon", "yarrow", "zenith", "zephyr", "zinc"
    )
}
