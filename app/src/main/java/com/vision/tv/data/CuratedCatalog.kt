package com.vision.tv.data

import com.vision.tv.data.model.Channel

data class YouTubeFeedSpec(
    val url: String,
    val name: String,
    val groupOverride: String? = null
)

object CuratedCatalog {
    private const val TV_LOGO_AR = "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/argentina"

    private val provincialKeywords = listOf(
        "chaco", "formosa", "la pampa", "pampa", "misiones", "posadas", "obera", "oberá",
        "salta", "jujuy", "tucuman", "tucumán", "neuquen", "neuquén", "rioja", "catamarca",
        "san luis", "san juan", "santiago del estero", "corrientes", "chubut", "madryn",
        "rawson", "trelew", "comodoro", "ushuaia", "fueguina", "tierra del fuego",
        "santa cruz", "rio gallegos", "río gallegos", "santa fe", "rosario", "parana", "paraná",
        "entre rios", "entre ríos", "cordoba", "córdoba", "rio cuarto", "río cuarto",
        "mendoza", "san rafael", "mar del plata", "mdq", "pinamar", "gesell", "miramar",
        "tandil", "bahia blanca", "bahía blanca", "bariloche", "viedma", "marcos paz",
        "resistencia", "unam ", "unlp", "universidad", "barricada", "comarca", "urbana teve",
        "canal 2 ", "canal 3 ", "canal 4 ", "canal 5 ", "canal 6 ", "canal 8 ", "canal 10 ",
        "canal 11 ", "canal 12 ", "canal 13 la", "canal 21", "canal 22", "canal 79", "canal 99",
        "5tv", "13 max", "aire de santa", "canal 9 litoral", "canal 9 resistencia",
        "canal 9 link", "telefe rosario", "telefe salta", "telefe cordoba", "telefe córdoba",
        "telefe santa fe", "telefe neuquen", "telefe tucuman", "c5n ", "rtn ", "el ocho",
        "televida", "multivision", "neox tv", "telpin", "somos "
    )

    fun isProvincialOrNoise(name: String): Boolean {
        val lower = name.lowercase().trim()
        if (lower.isBlank()) return true
        return provincialKeywords.any { lower.contains(it) }
    }

    /**
     * Catálogo premium completo de Aura TV: Canales nacionales en vivo, deportes premium (ESPN, TyC, TNT Sports),
     * películas, series, documentales, infantiles y animé.
     */
    fun argentinaMainChannels(): List<Channel> = listOf(
        // === TV ARGENTINA (PRINCIPALES NACIONALES) ===
        Channel(
            id: "ar_telefe_intl",
            name: "Telefe Internacional",
            url: "http://200.115.120.1:8000/play/ca016/index.m3u8",
            logoUrl: "$TV_LOGO_AR/telefe-ar.png",
            group: "Argentina"
        ),
        Channel(
            id: "ar_telefe_hd",
            name: "Telefe",
            url: "http://181.224.255.210:8001/play/a0q5",
            logoUrl: "$TV_LOGO_AR/telefe-ar.png",
            group: "Argentina"
        ),
        Channel(
            id: "ar_eltrece_hd",
            name: "El Trece",
            url: "https://livetrx01.vodgc.net/eltrecetv/index.m3u8",
            logoUrl: "$TV_LOGO_AR/eltrece-ar.png",
            group: "Argentina"
        ),
        Channel(
            id: "ar_america_tv",
            name: "América TV",
            url: "https://prepublish.f.qaotic.net/a07/americahls-100056/playlist_720p.m3u8",
            logoUrl: "$TV_LOGO_AR/america-ar.png",
            group: "Argentina"
        ),
        Channel(
            id: "ar_el_nueve",
            name: "El Nueve",
            url: "http://15.204.246.24:8080/elnueveHD/index.m3u8",
            logoUrl: "$TV_LOGO_AR/elnueve-ar.png",
            group: "Argentina"
        ),
        Channel(
            id: "ar_tv_publica_yt",
            name: "TV Pública",
            url: "https://www.youtube.com/user/TVPublicaArgentina/live",
            logoUrl: "$TV_LOGO_AR/television-publica-ar.png",
            group: "Argentina"
        ),
        Channel(
            id: "ar_net_tv",
            name: "Net TV",
            url: "https://unlimited1-us.dps.live/nettv/nettv.smil/playlist.m3u8",
            logoUrl: "$TV_LOGO_AR/net-tv-ar.png",
            group: "Argentina"
        ),
        Channel(
            id: "ar_volver",
            name: "Volver",
            url: "http://200.50.155.180:8010/play/a0h0l/index.m3u8",
            logoUrl: "$TV_LOGO_AR/volver-ar.png",
            group: "Argentina"
        ),
        Channel(
            id: "ar_luzu_tv",
            name: "Luzu TV",
            url: "https://www.youtube.com/channel/UCTHaNTsP7hsVgBxARZTuajw/live",
            logoUrl: "https://yt3.googleusercontent.com/ytc/AIdro_kqtZB_6WG36RuIrX7Npa_XgoeV-KK74HcQ7m9xWQcKI7E=s240-c-k-c0x00ffffff-no-rj",
            group: "Argentina"
        ),
        Channel(
            id: "ar_olga",
            name: "OLGA en Vivo",
            url: "https://www.youtube.com/channel/UCWXRkZWaGqz-LCIHfCFR40w/live",
            logoUrl: "$TV_LOGO_AR/kzo-ar.png",
            group: "Argentina"
        ),

        // === DEPORTES PREMIUM (APK47 STYLE) ===
        Channel(
            id: "dep_tnt_sports_premium",
            name: "TNT Sports Premium HD",
            url: "https://play-fulltv.com.ar/playtvpre/tntsportschile.m3u8",
            logoUrl: "$TV_LOGO_AR/tnt-sports-ar.png",
            group: "Deportes"
        ),
        Channel(
            id: "dep_espn_premium_hd",
            name: "ESPN Premium HD",
            url: "http://45.184.109.10/live/69393EAE6ADBC65A68F942022362A202/116.m3u8",
            logoUrl: "$TV_LOGO_AR/espn-premium-ar.png",
            group: "Deportes"
        ),
        Channel(
            id: "dep_tyc_sports",
            name: "TyC Sports",
            url: "https://amg26268-amg26268c14-freelivesports-emea-10267.playouts.now.amagi.tv/ts-us-e2-n2/playlist/amg26268-sportsstudio-tycsports-freelivesportsemea/playlist.m3u8",
            logoUrl: "$TV_LOGO_AR/tyc-sports-ar.png",
            group: "Deportes"
        ),
        Channel(
            id: "dep_espn_hd",
            name: "ESPN",
            url: "http://181.78.211.244:8005/play/a08q/index.m3u8",
            logoUrl: "$TV_LOGO_AR/espn-ar.png",
            group: "Deportes"
        ),
        Channel(
            id: "dep_espn2_hd",
            name: "ESPN 2",
            url: "http://38.211.118.56:50002/play/a0fa/index.m3u8",
            logoUrl: "$TV_LOGO_AR/espn-2-ar.png",
            group: "Deportes"
        ),
        Channel(
            id: "dep_espn6_hd",
            name: "ESPN 6",
            url: "http://38.250.174.39:8199/play/a01a/index.m3u8",
            logoUrl: "$TV_LOGO_AR/espn-3-ar.png",
            group: "Deportes"
        ),
        Channel(
            id: "dep_dsports_uy",
            name: "DSports Premium",
            url: "http://186.33.57.100:8000/play/a2o3/index.m3u8",
            logoUrl: "https://i.imgur.com/d2ZVpVo.png",
            group: "Deportes"
        ),
        Channel(
            id: "dep_claro_sports",
            name: "Claro Sports",
            url: "http://45.171.64.30:6060/play/a00w/index.m3u8",
            logoUrl: "https://i.imgur.com/n0kd17r.png",
            group: "Deportes"
        ),

        // === NOTICIAS 24HS ===
        Channel(
            id: "ar_tn_hls",
            name: "TN Todo Noticias",
            url: "https://live-01-01-tn.vodgc.net/TN_DAI_Beta/index_TN_DAI_Beta_1080.m3u8",
            logoUrl: "$TV_LOGO_AR/tn-todo-noticias-ar.png",
            group: "Noticias"
        ),
        Channel(
            id: "ar_c5n_yt",
            name: "C5N en Vivo",
            url: "https://www.youtube.com/channel/UCFgk2Q2mVO1BklRQhSv6p0w/live",
            logoUrl: "$TV_LOGO_AR/c5n-ar.png",
            group: "Noticias"
        ),
        Channel(
            id: "ar_ln_mas_yt",
            name: "LN+ La Nación+",
            url: "https://www.youtube.com/channel/UCba3hpU7EFBSk817y9qZkiA/live",
            logoUrl: "$TV_LOGO_AR/la-nacion-mas-ar.png",
            group: "Noticias"
        ),
        Channel(
            id: "ar_a24_yt",
            name: "A24 en Vivo",
            url: "https://www.youtube.com/channel/UCR9120YBAqMfntqgRTKmkjQ/live",
            logoUrl: "$TV_LOGO_AR/a24-ar.png",
            group: "Noticias"
        ),

        // === PELÍCULAS PREMIUM (NETFLIX, MAX, DISNEY, PRIME) ===
        Channel(
            id: "mov_netflix_hub_1",
            name: "Netflix Tendencias HD",
            url: "https://www.youtube.com/embed/live_stream?channel=UCRAFplJ4UGiN86otx8BS7EA",
            logoUrl: "https://images.ctfassets.net/4cd45et68cgf/7LrExJ6PAj6MSIPkDyCO86/542b1dfabbf3959908f69be546879952/Netflix-Brand-Logo.jpg",
            group: "Películas VOD"
        ),
        Channel(
            id: "mov_max_hub_1",
            name: "Max HBO Películas & Estrenos",
            url: "https://www.youtube.com/embed/live_stream?channel=UCQJZ7iNyu1wBhwmkfB9lS5g",
            logoUrl: "https://upload.wikimedia.org/wikipedia/commons/c/ce/Max_logo_%282023%29.svg",
            group: "Películas VOD"
        ),
        Channel(
            id: "mov_disney_hub_1",
            name: "Disney+ & Pixar Blockbusters",
            url: "https://www.youtube.com/embed/live_stream?channel=UCRmOQVwhKusBws7bq-X3mvg",
            logoUrl: "https://upload.wikimedia.org/wikipedia/commons/3/3e/Disney%2B_logo.svg",
            group: "Películas VOD"
        ),
        Channel(
            id: "mov_prime_hub_1",
            name: "Amazon Prime Video Hits",
            url: "https://www.youtube.com/embed/live_stream?channel=UC4AkHVCqx5f_N4AABvPxRiQ",
            logoUrl: "https://upload.wikimedia.org/wikipedia/commons/f/f1/Prime_Video.svg",
            group: "Películas VOD"
        ),
        Channel(
            id: "mov_cinecanal",
            name: "Cinecanal",
            url: "http://15.204.246.24:8080/CinecanalHD/index.m3u8",
            logoUrl: "$TV_LOGO_AR/cine-canal-ar.png",
            group: "Películas"
        ),
        Channel(
            id: "mov_cinemax",
            name: "Cinemax",
            url: "https://cdnbarinas.tvzamora.com/cinemax/index.m3u8",
            logoUrl: "$TV_LOGO_AR/cinemax-ar.png",
            group: "Películas"
        ),
        Channel(
            id: "mov_star_channel",
            name: "Star Channel",
            url: "http://15.204.246.24:8080/STARCHANNELHD/index.m3u8",
            logoUrl: "$TV_LOGO_AR/star-channel-ar.png",
            group: "Películas"
        ),
        Channel(
            id: "mov_warner_channel",
            name: "Warner Channel",
            url: "https://cdnbarinas.tvzamora.com/warner/index.m3u8",
            logoUrl: "$TV_LOGO_AR/warner-channel-ar.png",
            group: "Películas"
        ),
        Channel(
            id: "mov_space",
            name: "Space",
            url: "http://45.171.64.30:6060/play/a04n/index.m3u8",
            logoUrl: "$TV_LOGO_AR/space-ar.png",
            group: "Películas"
        ),
        Channel(
            id: "mov_universal_tv",
            name: "Universal TV",
            url: "http://138.121.15.230:9002/UNIVERSAL-CHANNEL/index.m3u8",
            logoUrl: "$TV_LOGO_AR/universal-tv-ar.png",
            group: "Películas"
        ),

        // === SERIES PREMIUM (NETFLIX, MAX, PRIME, PARAMOUNT) ===
        Channel(
            id: "ser_netflix_hub_1",
            name: "Netflix Series Originales",
            url: "https://www.youtube.com/embed/live_stream?channel=UC4AkHVCqx5f_N4AABvPxRiQ",
            logoUrl: "https://images.ctfassets.net/4cd45et68cgf/7LrExJ6PAj6MSIPkDyCO86/542b1dfabbf3959908f69be546879952/Netflix-Brand-Logo.jpg",
            group: "Series VOD"
        ),
        Channel(
            id: "ser_max_hub_1",
            name: "HBO & Max Series Masterpieces",
            url: "https://www.youtube.com/embed/live_stream?channel=UCQJZ7iNyu1wBhwmkfB9lS5g",
            logoUrl: "https://upload.wikimedia.org/wikipedia/commons/c/ce/Max_logo_%282023%29.svg",
            group: "Series VOD"
        ),
        Channel(
            id: "ser_prime_hub_1",
            name: "Amazon Prime Originals",
            url: "https://www.youtube.com/embed/live_stream?channel=UCRAFplJ4UGiN86otx8BS7EA",
            logoUrl: "https://upload.wikimedia.org/wikipedia/commons/f/f1/Prime_Video.svg",
            group: "Series VOD"
        ),
        Channel(
            id: "ser_paramount_hub_1",
            name: "Paramount+ Hits & Yellowstone",
            url: "https://www.youtube.com/embed/live_stream?channel=UCRmOQVwhKusBws7bq-X3mvg",
            logoUrl: "https://upload.wikimedia.org/wikipedia/commons/d/d4/Paramount_Plus_logo.svg",
            group: "Series VOD"
        ),
        Channel(
            id: "ser_amc_series",
            name: "AMC Series",
            url: "http://45.171.64.30:6060/play/a005/index.m3u8",
            logoUrl: "https://amc-series.s3.amazonaws.com/menu/hbfen1Gom0_k1cyqi7rw4-amc-series-train-w.png",
            group: "Series"
        ),
        Channel(
            id: "ser_ae",
            name: "A&E",
            url: "http://138.121.15.230:9002/A&E/index.m3u8",
            logoUrl: "$TV_LOGO_AR/a-and-e-ar.png",
            group: "Series"
        ),
        Channel(
            id: "ser_comedy_central",
            name: "Comedy Central",
            url: "http://190.93.224.42/COMEDY-CENTRAL/index.m3u8",
            logoUrl: "$TV_LOGO_AR/comedy-central-ar.png",
            group: "Series"
        ),

        // === INFANTIL Y ANIMÉ ===
        Channel(
            id: "kids_cartoon_network",
            name: "Cartoon Network",
            url: "https://cdnbarinas.tvzamora.com/cartoon_network/index.m3u8",
            logoUrl: "$TV_LOGO_AR/cartoon-network-ar.png",
            group: "Dibujos Animados"
        ),
        Channel(
            id: "anime_max_anime",
            name: "MAX Anime HD",
            url: "https://cdnlive.klicgo.net/maxanime/live/playlist.m3u8",
            logoUrl: "https://i.imgur.com/Oj3hEBh.jpg",
            group: "Animé"
        )
    )

    val YOUTUBE_VOD_FEEDS = listOf(
        YouTubeFeedSpec(
            url: "https://www.youtube.com/feeds/videos.xml?channel_id=UCRAFplJ4UGiN86otx8BS7EA",
            name: "Cinetel Cine en Español"
        ),
        YouTubeFeedSpec(
            url: "https://www.youtube.com/feeds/videos.xml?channel_id=UCQJZ7iNyu1wBhwmkfB9lS5g",
            name: "Movie Central Español"
        )
    )
}
