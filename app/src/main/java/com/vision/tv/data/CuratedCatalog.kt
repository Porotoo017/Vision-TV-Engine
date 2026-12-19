package com.vision.tv.data

import com.vision.tv.data.model.Channel

data class YouTubeFeedSpec(
    val url: String,
    val name: String,
    val groupOverride: String? = null
)

object CuratedCatalog {
    private const val TV_LOGO_AR = "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/argentina"
    private const val TV_LOGO_ES = "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/spain"
    private const val TV_LOGO_INT = "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/international"

    // Palabras clave para filtrar canales regionales/provinciales cuando se importan listas generales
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
     * Catálogo verificado con señales HTTP 200 OK y logos oficiales PNG:
     * Argentina principales, Noticias, Deportes, Documentales, Películas, Series, Dibujos Animados y Animé.
     */
    fun argentinaMainChannels(): List<Channel> = listOf(
        // === TV ARGENTINA (PRINCIPALES NACIONALES) ===
        Channel(
            id = "ar_telefe_intl",
            name = "Telefe Internacional",
            url = "http://200.115.120.1:8000/play/ca016/index.m3u8",
            logoUrl = "$TV_LOGO_AR/telefe-ar.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_telefe_hd",
            name = "Telefe",
            url = "http://181.224.255.210:8001/play/a0q5",
            logoUrl = "$TV_LOGO_AR/telefe-ar.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_eltrece_hd",
            name = "El Trece",
            url = "https://livetrx01.vodgc.net/eltrecetv/index.m3u8",
            logoUrl = "$TV_LOGO_AR/eltrece-ar.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_eltrece_yt",
            name = "El Trece (YouTube en Vivo)",
            url = "https://www.youtube.com/channel/UC0DM_mHV2u6dj8ig51GkQwg/live",
            logoUrl = "$TV_LOGO_AR/eltrece-ar.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_america_tv",
            name = "América TV",
            url = "https://prepublish.f.qaotic.net/a07/americahls-100056/playlist_720p.m3u8",
            logoUrl = "$TV_LOGO_AR/america-ar.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_el_nueve",
            name = "El Nueve",
            url = "http://15.204.246.24:8080/elnueveHD/index.m3u8",
            logoUrl = "$TV_LOGO_AR/elnueve-ar.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_el_nueve_yt",
            name = "El Nueve (YouTube en Vivo)",
            url = "https://www.youtube.com/channel/UCUT4NmGqjrVpKf2JyiS_bbA/live",
            logoUrl = "$TV_LOGO_AR/elnueve-ar.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_tv_publica_yt",
            name = "TV Pública",
            url = "https://www.youtube.com/user/TVPublicaArgentina/live",
            logoUrl = "$TV_LOGO_AR/television-publica-ar.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_net_tv",
            name = "Net TV",
            url = "https://unlimited1-us.dps.live/nettv/nettv.smil/playlist.m3u8",
            logoUrl = "$TV_LOGO_AR/net-tv-ar.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_volver",
            name = "Volver",
            url = "http://200.50.155.180:8010/play/a0h0l/index.m3u8",
            logoUrl = "$TV_LOGO_AR/volver-ar.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_telemax",
            name = "Telemax",
            url = "https://stream-gtlc.telecentro.net.ar/hls/telemaxhls/main.m3u8",
            logoUrl = "$TV_LOGO_AR/telemax-ar.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_luzu_tv",
            name = "Luzu TV",
            url = "https://www.youtube.com/channel/UCTHaNTsP7hsVgBxARZTuajw/live",
            logoUrl = "https://yt3.googleusercontent.com/ytc/AIdro_kqtZB_6WG36RuIrX7Npa_XgoeV-KK74HcQ7m9xWQcKI7E=s240-c-k-c0x00ffffff-no-rj",
            group = "Argentina"
        ),
        Channel(
            id = "ar_olga",
            name = "OLGA en Vivo",
            url = "https://www.youtube.com/channel/UCWXRkZWaGqz-LCIHfCFR40w/live",
            logoUrl = "$TV_LOGO_AR/kzo-ar.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_vorterix",
            name = "Vorterix",
            url = "https://prepublish.f.qaotic.net:443/a08/ngrp:vorterix_video1-20057_all/vorterix_video1-20057_360p.m3u8",
            logoUrl = "$TV_LOGO_AR/cm-el-canal-de-la-musica-ar.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_caras_tv",
            name = "Caras TV",
            url = "https://unlimited1-cl-isp.dps.live/carastv/carastv.smil/playlist.m3u8",
            logoUrl = "$TV_LOGO_AR/hola-tv-ar.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_latina_tv",
            name = "Latina TV",
            url = "https://stream-gtlc.telecentro.net.ar/hls/latinatvhls/main.m3u8",
            logoUrl = "$TV_LOGO_AR/much-ar.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_musictop",
            name = "MusicTop",
            url = "https://stream-gtlc.telecentro.net.ar/hls/musictophls/main.m3u8",
            logoUrl = "$TV_LOGO_AR/htv-ar.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_tierramia",
            name = "Tierramia TV",
            url = "https://stream-gtlc.telecentro.net.ar/hls/tierramiahls/main.m3u8",
            logoUrl = "$TV_LOGO_AR/argentinisima-satelital-ar.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_encuentro",
            name = "Canal Encuentro",
            url = "https://www.youtube.com/user/encuentro/live",
            logoUrl = "$TV_LOGO_AR/encuentro-ar.png",
            group = "Argentina"
        ),

        // === NOTICIAS 24 HORAS ===
        Channel(
            id = "ar_tn_hls",
            name = "TN Todo Noticias",
            url = "https://live-01-01-tn.vodgc.net/TN_DAI_Beta/index_TN_DAI_Beta_1080.m3u8",
            logoUrl = "$TV_LOGO_AR/tn-todo-noticias-ar.png",
            group = "Noticias"
        ),
        Channel(
            id = "ar_c5n_yt",
            name = "C5N en Vivo",
            url = "https://www.youtube.com/channel/UCFgk2Q2mVO1BklRQhSv6p0w/live",
            logoUrl = "$TV_LOGO_AR/c5n-ar.png",
            group = "Noticias"
        ),
        Channel(
            id = "ar_ln_mas_yt",
            name = "LN+ La Nación+",
            url = "https://www.youtube.com/channel/UCba3hpU7EFBSk817y9qZkiA/live",
            logoUrl = "$TV_LOGO_AR/la-nacion-mas-ar.png",
            group = "Noticias"
        ),
        Channel(
            id = "ar_a24_yt",
            name = "A24 en Vivo",
            url = "https://www.youtube.com/channel/UCR9120YBAqMfntqgRTKmkjQ/live",
            logoUrl = "$TV_LOGO_AR/a24-ar.png",
            group = "Noticias"
        ),
        Channel(
            id = "ar_cronica_yt",
            name = "Crónica TV",
            url = "https://www.youtube.com/channel/UCT7KFGv6s2a-rh2Jq8ZdM1g/live",
            logoUrl = "$TV_LOGO_AR/cronica-hd-ar.png",
            group = "Noticias"
        ),
        Channel(
            id = "ar_canal26",
            name = "Canal 26",
            url = "https://stream-gtlc.telecentro.net.ar/hls/canal26hls/main.m3u8",
            logoUrl = "$TV_LOGO_AR/canal-26-ar.png",
            group = "Noticias"
        ),
        Channel(
            id = "ar_telefe_noticias_yt",
            name = "Telefe Noticias 24hs",
            url = "https://www.youtube.com/channel/UChxGASjdNEYHhVKpl667Huw/live",
            logoUrl = "$TV_LOGO_AR/telefe-ar.png",
            group = "Noticias"
        ),
        Channel(
            id = "ar_perfil_e",
            name = "Canal E / +Perfil",
            url = "https://unlimited1-us.dps.live/perfiltv/perfiltv.smil/playlist.m3u8",
            logoUrl = "$TV_LOGO_AR/ip-noticias-ar.png",
            group = "Noticias"
        ),
        Channel(
            id = "intl_cnn_es",
            name = "CNN en Español",
            url = "https://amg00803-cnnfast-amg00803c3-lg-es-5477.playouts.now.amagi.tv/playlist.m3u8",
            logoUrl = "$TV_LOGO_AR/cnn-en-espanol-ar.png",
            group = "Noticias"
        ),
        Channel(
            id = "intl_dw_es",
            name = "DW en Español",
            url = "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/master.m3u8",
            logoUrl = "https://i.imgur.com/Poz3xfi.png",
            group = "Noticias"
        ),
        Channel(
            id = "intl_rtve_24h",
            name = "RTVE 24 Horas",
            url = "https://rtvelivestream.rtve.es/rtvesec/24h/24h_main_dvr.m3u8",
            logoUrl = "$TV_LOGO_ES/24h-es.png",
            group = "Noticias"
        ),
        Channel(
            id = "intl_france24_es",
            name = "France 24 Español",
            url = "https://live.france24.com/hls/live/2037220-b/F24_ES_HI_HLS/master_5000.m3u8",
            logoUrl = "https://xstreamcp-assets-msp.streamready.in/assets/LIVETV/LIVECHANNEL/LIVETV_LIVETVCHANNEL_FRANCE_24/images/LOGO_HD/image.png",
            group = "Noticias"
        ),

        // === DEPORTES ===
        Channel(
            id = "dep_tyc_sports",
            name = "TyC Sports",
            url = "https://amg26268-amg26268c14-freelivesports-emea-10267.playouts.now.amagi.tv/ts-us-e2-n2/playlist/amg26268-sportsstudio-tycsports-freelivesportsemea/playlist.m3u8",
            logoUrl = "$TV_LOGO_AR/tyc-sports-ar.png",
            group = "Deportes"
        ),
        Channel(
            id = "dep_tyc_sports_yt",
            name = "TyC Sports (YouTube en Vivo)",
            url = "https://www.youtube.com/channel/UC72ZaBKI-Bo5fjmWEYonhJw/live",
            logoUrl = "$TV_LOGO_AR/tyc-sports-ar.png",
            group = "Deportes"
        ),
        Channel(
            id = "dep_tnt_sports_hd_fast",
            name = "TNT Sports Premium HD",
            url = "https://play-fulltv.com.ar/playtvpre/tntsportschile.m3u8",
            logoUrl = "$TV_LOGO_AR/tnt-sports-ar.png",
            group = "Deportes"
        ),
        Channel(
            id = "dep_espn_premium_hd",
            name = "ESPN Premium HD",
            url = "http://45.184.109.10/live/69393EAE6ADBC65A68F942022362A202/116.m3u8",
            logoUrl = "$TV_LOGO_AR/espn-premium-ar.png",
            group = "Deportes"
        ),
        Channel(
            id = "dep_tnt_sports_ar",
            name = "TNT Sports Premium",
            url = "http://181.78.79.131:8000/play/a0q9",
            logoUrl = "$TV_LOGO_AR/tnt-sports-ar.png",
            group = "Deportes"
        ),
        Channel(
            id = "dep_espn_hd",
            name = "ESPN",
            url = "http://181.78.211.244:8005/play/a08q/index.m3u8",
            logoUrl = "$TV_LOGO_AR/espn-ar.png",
            group = "Deportes"
        ),
        Channel(
            id = "dep_espn2_hd",
            name = "ESPN 2",
            url = "http://38.211.118.56:50002/play/a0fa/index.m3u8",
            logoUrl = "$TV_LOGO_AR/espn-2-ar.png",
            group = "Deportes"
        ),
        Channel(
            id = "dep_espn6_hd",
            name = "ESPN 6",
            url = "http://38.250.174.39:8199/play/a01a/index.m3u8",
            logoUrl = "$TV_LOGO_AR/espn-3-ar.png",
            group = "Deportes"
        ),
        Channel(
            id = "dep_dsports_uy",
            name = "DSports Premium",
            url = "http://186.33.57.100:8000/play/a2o3/index.m3u8",
            logoUrl = "https://i.imgur.com/d2ZVpVo.png",
            group = "Deportes"
        ),
        Channel(
            id = "dep_claro_sports",
            name = "Claro Sports",
            url = "http://45.171.64.30:6060/play/a00w/index.m3u8",
            logoUrl = "https://i.imgur.com/n0kd17r.png",
            group = "Deportes"
        ),
        Channel(
            id = "dep_win_sports",
            name = "Win Sports",
            url = "http://138.121.15.230:9002/WIN-SPORT/index.m3u8",
            logoUrl = "https://i.imgur.com/DuSSrHV.png",
            group = "Deportes"
        ),
        Channel(
            id = "dep_fifa_plus",
            name = "FIFA+ Español",
            url = "https://6c849fb3.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/TEctbXhfRklGQVBsdXNTcGFuaXNoLTFfSExT/playlist.m3u8",
            logoUrl = "$TV_LOGO_AR/deportv-ar.png",
            group = "Deportes"
        ),
        Channel(
            id = "dep_real_madrid",
            name = "Real Madrid TV",
            url = "http://90.163.85.113:8093/stream/26/index.m3u8",
            logoUrl = "$TV_LOGO_ES/real-madrid-tv-es.png",
            group = "Deportes"
        ),
        Channel(
            id = "dep_redbull_es",
            name = "Red Bull TV Español",
            url = "https://886bd3fbc782459f8de7555d32d7e9ce.mediatailor.us-west-2.amazonaws.com/v1/master/ba62fe743df0fe93366eba3a257d792884136c7f/LINEAR-957-WORBLATAMESFAST-WHALETVPLUS/957/whaletvplus/hls/master/playlist.m3u8",
            logoUrl = "$TV_LOGO_INT/red-bull-tv-int.png",
            group = "Deportes"
        ),
        Channel(
            id = "dep_entel_gol",
            name = "Entel Gol+",
            url = "http://186.33.57.100:8000/play/a2il/index.m3u8",
            logoUrl = "$TV_LOGO_AR/fox-sports-ar.png",
            group = "Deportes"
        ),
        Channel(
            id = "dep_garage_tv",
            name = "El Garage TV",
            url = "https://stream1.sersat.com/hls/garagetv.m3u8",
            logoUrl = "$TV_LOGO_AR/el-garage-tv-ar.png",
            group = "Deportes"
        ),

        // === DOCUMENTALES ===
        Channel(
            id = "doc_discovery",
            name = "Discovery Channel",
            url = "http://45.171.64.30:6060/play/a032/index.m3u8",
            logoUrl = "$TV_LOGO_AR/discovery-channel-ar.png",
            group = "Documentales"
        ),
        Channel(
            id = "doc_natgeo",
            name = "National Geographic",
            url = "http://15.204.246.24:8080/NatGeoHD/index.m3u8",
            logoUrl = "$TV_LOGO_AR/national-geographic-ar.png",
            group = "Documentales"
        ),
        Channel(
            id = "doc_history",
            name = "History",
            url = "http://15.204.246.24:8080/HistoryHD/index.m3u8",
            logoUrl = "$TV_LOGO_AR/history-channel-ar.png",
            group = "Documentales"
        ),
        Channel(
            id = "doc_history2",
            name = "History 2",
            url = "http://138.121.15.230:9002/HISTORY-2/index.m3u8",
            logoUrl = "$TV_LOGO_AR/history-channel-2-ar.png",
            group = "Documentales"
        ),
        Channel(
            id = "doc_animal_planet",
            name = "Animal Planet",
            url = "https://cdnbarinas.tvzamora.com/animal_planet/index.m3u8",
            logoUrl = "$TV_LOGO_AR/animal-planet-ar.png",
            group = "Documentales"
        ),
        Channel(
            id = "doc_discovery_science",
            name = "Discovery Science",
            url = "https://cdnbarinas.tvzamora.com/dscience/index.m3u8",
            logoUrl = "$TV_LOGO_AR/discovery-science-ar.png",
            group = "Documentales"
        ),
        Channel(
            id = "doc_discovery_theater",
            name = "Discovery Theater",
            url = "http://181.224.200.5:2277/play/a0bj/index.m3u8",
            logoUrl = "$TV_LOGO_AR/discovery-theater-hd-ar.png",
            group = "Documentales"
        ),
        Channel(
            id = "doc_discovery_turbo",
            name = "Discovery Turbo",
            url = "http://38.134.250.110:8000/play/a01y/index.m3u8",
            logoUrl = "$TV_LOGO_AR/discovery-turbo-ar.png",
            group = "Documentales"
        ),
        Channel(
            id = "doc_discovery_world",
            name = "Discovery World",
            url = "http://168.196.127.137:6001/play/a097/index.m3u8",
            logoUrl = "$TV_LOGO_AR/discovery-world-hd-ar.png",
            group = "Documentales"
        ),
        Channel(
            id = "doc_discovery_hh",
            name = "Discovery Home & Health",
            url = "https://cdnbarinas.tvzamora.com/homehealth/index.m3u8",
            logoUrl = "$TV_LOGO_AR/discovery-home-and-health-ar.png",
            group = "Documentales"
        ),
        Channel(
            id = "doc_investigation",
            name = "Investigation Discovery",
            url = "http://38.250.174.39:8199/play/a03f/index.m3u8",
            logoUrl = "$TV_LOGO_AR/id-investigation-discovery-ar.png",
            group = "Documentales"
        ),

        // === PELÍCULAS PREMIUM 24HS ===
        Channel(
            id = "mov_cinecanal",
            name = "Cinecanal",
            url = "http://15.204.246.24:8080/CinecanalHD/index.m3u8",
            logoUrl = "$TV_LOGO_AR/cine-canal-ar.png",
            group = "Películas"
        ),
        Channel(
            id = "mov_cinemax",
            name = "Cinemax",
            url = "https://cdnbarinas.tvzamora.com/cinemax/index.m3u8",
            logoUrl = "$TV_LOGO_AR/cinemax-ar.png",
            group = "Películas"
        ),
        Channel(
            id = "mov_star_channel",
            name = "Star Channel",
            url = "http://15.204.246.24:8080/STARCHANNELHD/index.m3u8",
            logoUrl = "$TV_LOGO_AR/star-channel-ar.png",
            group = "Películas"
        ),
        Channel(
            id = "mov_sony_channel",
            name = "Sony Channel",
            url = "https://cdnbarinas.tvzamora.com/sony/index.m3u8",
            logoUrl = "$TV_LOGO_AR/sony-channel-ar.png",
            group = "Películas"
        ),
        Channel(
            id = "mov_sony_movies",
            name = "Sony Movies",
            url = "https://cdnbarinas.tvzamora.com/sonymovies/index.m3u8",
            logoUrl = "$TV_LOGO_AR/sony-channel-ar.png",
            group = "Películas"
        ),
        Channel(
            id = "mov_warner_channel",
            name = "Warner Channel",
            url = "https://cdnbarinas.tvzamora.com/warner/index.m3u8",
            logoUrl = "$TV_LOGO_AR/warner-channel-ar.png",
            group = "Películas"
        ),
        Channel(
            id = "mov_axn",
            name = "AXN",
            url = "http://138.121.15.230:9002/AXN/index.m3u8",
            logoUrl = "$TV_LOGO_AR/axn-ar.png",
            group = "Películas"
        ),
        Channel(
            id = "mov_space",
            name = "Space",
            url = "http://45.171.64.30:6060/play/a04n/index.m3u8",
            logoUrl = "$TV_LOGO_AR/space-ar.png",
            group = "Películas"
        ),
        Channel(
            id = "mov_studio_universal",
            name = "Studio Universal",
            url = "http://138.121.15.230:9002/STUDIO-UNIVERSAL/index.m3u8",
            logoUrl = "$TV_LOGO_AR/studio-universal-ar.png",
            group = "Películas"
        ),
        Channel(
            id = "mov_universal_tv",
            name = "Universal TV",
            url = "http://138.121.15.230:9002/UNIVERSAL-CHANNEL/index.m3u8",
            logoUrl = "$TV_LOGO_AR/universal-tv-ar.png",
            group = "Películas"
        ),
        Channel(
            id = "mov_tcm",
            name = "TCM Clásicos",
            url = "http://45.171.64.30:6060/play/a014/index.m3u8",
            logoUrl = "$TV_LOGO_AR/tcm-ar.png",
            group = "Películas"
        ),
        Channel(
            id = "mov_amc",
            name = "AMC en Español",
            url = "https://amc-amcespanol-1-us.vizio.wurl.tv/playlist.m3u8",
            logoUrl = "$TV_LOGO_AR/amc-ar.png",
            group = "Películas"
        ),
        Channel(
            id = "mov_fx",
            name = "FX",
            url = "http://15.204.246.24:8080/FXHD/index.m3u8",
            logoUrl = "$TV_LOGO_AR/fx-ar.png",
            group = "Películas"
        ),
        Channel(
            id = "mov_tnt",
            name = "TNT",
            url = "https://cdnbarinas.tvzamora.com/tnthd/index.m3u8",
            logoUrl = "$TV_LOGO_AR/tnt-ar.png",
            group = "Películas"
        ),
        Channel(
            id = "cine_xtrema_accion",
            name = "Xtrema Cine Acción",
            url = "https://stmv6.voxtvhd.com.br/cineaccion/cineaccion/playlist.m3u8",
            logoUrl = "https://i.imgur.com/z5NwizH.png",
            group = "Películas"
        ),
        Channel(
            id = "cine_xtrema_clasico",
            name = "Xtrema Cine Clásico",
            url = "https://stmv6.voxtvhd.com.br/cineclasico/cineclasico/playlist.m3u8",
            logoUrl = "https://i.imgur.com/j91M4Yf.png",
            group = "Películas"
        ),
        Channel(
            id = "cine_xtrema_terror",
            name = "Xtrema Cine Terror",
            url = "https://stmv6.voxtvhd.com.br/cineterror/cineterror/playlist.m3u8",
            logoUrl = "https://i.imgur.com/FcaTUym.png",
            group = "Películas"
        ),

        // === SERIES PREMIUM 24HS ===
        Channel(
            id = "ser_amc_series",
            name = "AMC Series",
            url = "http://45.171.64.30:6060/play/a005/index.m3u8",
            logoUrl = "https://amc-series.s3.amazonaws.com/menu/hbfen1Gom0_k1cyqi7rw4-amc-series-train-w.png",
            group = "Series"
        ),
        Channel(
            id = "ser_ae",
            name = "A&E",
            url = "http://138.121.15.230:9002/A&E/index.m3u8",
            logoUrl = "$TV_LOGO_AR/a-and-e-ar.png",
            group = "Series"
        ),
        Channel(
            id = "ser_lifetime",
            name = "Lifetime",
            url = "http://138.121.15.230:9002/LIFETIME/index.m3u8",
            logoUrl = "$TV_LOGO_AR/lifetime-ar.png",
            group = "Series"
        ),
        Channel(
            id = "ser_comedy_central",
            name = "Comedy Central",
            url = "http://190.93.224.42/COMEDY-CENTRAL/index.m3u8",
            logoUrl = "$TV_LOGO_AR/comedy-central-ar.png",
            group = "Series"
        ),
        Channel(
            id = "ser_south_park",
            name = "Comedy Central South Park",
            url = "https://jmp2.uk/plu-609ae5cd48d3200007b0a98e.m3u8",
            logoUrl = "https://images.pluto.tv/channels/609ae66b359b270007869ff1/colorLogoPNG_1733160636316.png",
            group = "Series"
        ),
        Channel(
            id = "ser_mtv",
            name = "MTV Latinoamérica",
            url = "http://15.204.246.24:8080/MTVHD/index.m3u8",
            logoUrl = "$TV_LOGO_AR/mtv-ar.png",
            group = "Series"
        ),

        // === DIBUJOS ANIMADOS / INFANTIL ===
        Channel(
            id = "kids_disney_channel",
            name = "Disney Channel",
            url = "http://181.78.8.199:8000/play/a0dn/index.m3u8",
            logoUrl = "$TV_LOGO_AR/disney-channel-ar.png",
            group = "Dibujos Animados"
        ),
        Channel(
            id = "kids_disney_jr",
            name = "Disney Jr.",
            url = "http://45.185.163.75:8000/play/a016/index.m3u8",
            logoUrl = "$TV_LOGO_AR/disney-jr-ar.png",
            group = "Dibujos Animados"
        ),
        Channel(
            id = "kids_cartoon_network",
            name = "Cartoon Network",
            url = "https://cdnbarinas.tvzamora.com/cartoon_network/index.m3u8",
            logoUrl = "$TV_LOGO_AR/cartoon-network-ar.png",
            group = "Dibujos Animados"
        ),
        Channel(
            id = "kids_discovery_kids",
            name = "Discovery Kids",
            url = "http://181.224.200.5:2277/play/a00o/index.m3u8",
            logoUrl = "$TV_LOGO_AR/discovery-kids-ar.png",
            group = "Dibujos Animados"
        ),
        Channel(
            id = "kids_nickelodeon_es",
            name = "Nickelodeon en Español",
            url = "https://jmp2.uk/plu-5d8d08395f39465da6fb3ec4.m3u8",
            logoUrl = "$TV_LOGO_AR/nickelodeon-ar.png",
            group = "Dibujos Animados"
        ),
        Channel(
            id = "kids_nick_jr",
            name = "Nick Jr.",
            url = "https://streaming.onnethn.com/NICK_JR/playlist.m3u8",
            logoUrl = "$TV_LOGO_AR/nick-jr-ar.png",
            group = "Dibujos Animados"
        ),
        Channel(
            id = "kids_nick_clasico",
            name = "Nickelodeon Clásico",
            url = "https://jmp2.uk/plu-6824cda00101510f9eeaa011.m3u8",
            logoUrl = "https://images.pluto.tv/channels/5ddd7c348520b40009c347e2/colorLogoPNG_1750157294622.png",
            group = "Dibujos Animados"
        ),
        Channel(
            id = "kids_nick_teen",
            name = "Nickelodeon Teen",
            url = "https://jmp2.uk/plu-5fab09a8749b1a00077d35d2.m3u8",
            logoUrl = "https://images.pluto.tv/channels/60f5fabf0721880007cd50e3/colorLogoPNG_1767888207915.png",
            group = "Dibujos Animados"
        ),
        Channel(
            id = "kids_nick_toons",
            name = "Nickelodeon Toons",
            url = "https://jmp2.uk/plu-645952687cb4b100084ed52e.m3u8",
            logoUrl = "https://images.pluto.tv/channels/645951c0e94c38000802d2cb/colorLogoPNG_1767888119852.png",
            group = "Dibujos Animados"
        ),
        Channel(
            id = "kids_tooncast",
            name = "Tooncast",
            url = "http://45.184.109.10/live/69393EAE6ADBC65A68F942022362A202/69.m3u8",
            logoUrl = "$TV_LOGO_AR/tooncast-ar.png",
            group = "Dibujos Animados"
        ),
        Channel(
            id = "kids_pakapaka_yt",
            name = "Pakapaka (En Vivo)",
            url = "https://www.youtube.com/user/CanalPakapaka/live",
            logoUrl = "$TV_LOGO_AR/pakapaka-ar.png",
            group = "Dibujos Animados"
        ),
        Channel(
            id = "kids_xtrema_cartoons",
            name = "Xtrema Cartoons",
            url = "https://stmv6.voxtvhd.com.br/xtremacartoons/xtremacartoons/playlist.m3u8",
            logoUrl = "https://i.imgur.com/X2d8y4e.png",
            group = "Dibujos Animados"
        ),

        // === ANIMÉ ===
        Channel(
            id = "anime_pluto_latam",
            name = "Pluto TV Animé LatAm",
            url = "https://jmp2.uk/plu-5dcde17bf6591d0009839e02.m3u8",
            logoUrl = "https://images.pluto.tv/channels/5f12136385bccc00070142ed/colorLogoPNG_1777595293242.png",
            group = "Animé"
        ),
        Channel(
            id = "anime_max_anime",
            name = "MAX Anime HD",
            url = "https://cdnlive.klicgo.net/maxanime/live/playlist.m3u8",
            logoUrl = "https://i.imgur.com/Oj3hEBh.jpg",
            group = "Animé"
        ),
        Channel(
            id = "anime_yugioh",
            name = "Yu-Gi-Oh! en Español",
            url = "https://amg01796-amg01796c18-rakuten-es-7491.playouts.now.amagi.tv/playlist/amg01796-fastmediafast-yugiohees-rakutenes/playlist.m3u8",
            logoUrl = "https://i.imgur.com/VH8RiHg.png",
            group = "Animé"
        ),
        Channel(
            id = "anime_one_piece_latam",
            name = "One Piece LatAm",
            url = "https://jmp2.uk/plu-5ff4b9ccf938f8000779eb99.m3u8",
            logoUrl = "https://i.imgur.com/XsvbAWR.png",
            group = "Animé"
        ),
        Channel(
            id = "anime_one_piece_es",
            name = "One Piece España",
            url = "https://jmp2.uk/plu-680ba8992472a7200a183eb5.m3u8",
            logoUrl = "https://i.imgur.com/XsvbAWR.png",
            group = "Animé"
        )
    )

    val YOUTUBE_VOD_FEEDS = listOf(
        // Películas y Series completas en Español (con portada HD)
        YouTubeFeedSpec(
            url = "https://www.youtube.com/feeds/videos.xml?channel_id=UCRAFplJ4UGiN86otx8BS7EA",
            name = "Cinetel Cine en Español"
        ),
        YouTubeFeedSpec(
            url = "https://www.youtube.com/feeds/videos.xml?channel_id=UCQJZ7iNyu1wBhwmkfB9lS5g",
            name = "Movie Central Español"
        ),
        YouTubeFeedSpec(
            url = "https://www.youtube.com/feeds/videos.xml?channel_id=UCRmOQVwhKusBws7bq-X3mvg",
            name = "V Íconos del Cine",
            groupOverride = "Películas VOD"
        ),
        YouTubeFeedSpec(
            url = "https://www.youtube.com/feeds/videos.xml?channel_id=UCfIpfxIk4HbQ-opiDCLapWg",
            name = "V Superstars Acción",
            groupOverride = "Películas VOD"
        ),
        YouTubeFeedSpec(
            url = "https://www.youtube.com/feeds/videos.xml?channel_id=UCs2ZtJhw6BZv6fhlWDYq15Q",
            name = "Frikis Pélis Latino",
            groupOverride = "Películas VOD"
        ),
        YouTubeFeedSpec(
            url = "https://www.youtube.com/feeds/videos.xml?channel_id=UC_Mju3Zurggt849hYA_y2yQ",
            name = "PeliCine Español",
            groupOverride = "Películas VOD"
        ),
        YouTubeFeedSpec(
            url = "https://www.youtube.com/feeds/videos.xml?channel_id=UCAuabZuJSlRsvZl6Sq_FueA",
            name = "Mundo Película",
            groupOverride = "Películas VOD"
        ),
        YouTubeFeedSpec(
            url = "https://www.youtube.com/feeds/videos.xml?channel_id=UCu9TRDz6JHIYi-or2QS3Kcw",
            name = "Montañas de Película",
            groupOverride = "Películas VOD"
        ),
        YouTubeFeedSpec(
            url = "https://www.youtube.com/feeds/videos.xml?channel_id=UCM8xyRG4dmMoAwm1Sj903zg",
            name = "BLAZECORE Acción & Sci-Fi",
            groupOverride = "Películas VOD"
        ),
        YouTubeFeedSpec(
            url = "https://www.youtube.com/feeds/videos.xml?channel_id=UCywr1accxt4U4fJITgEAdCg",
            name = "Peliquería Latino",
            groupOverride = "Películas VOD"
        ),
        YouTubeFeedSpec(
            url = "https://www.youtube.com/feeds/videos.xml?channel_id=UC4AkHVCqx5f_N4AABvPxRiQ",
            name = "Sueños y Pasiones (Drama & Series)",
            groupOverride = "Series VOD"
        ),
        // Documentales completos en Español (con portada HD)
        YouTubeFeedSpec(
            url = "https://www.youtube.com/feeds/videos.xml?playlist_id=PLuVQHfAY44hY9N_dLO4Yl3JmSGHyqrhxD",
            name = "DW Documental en Español",
            groupOverride = "Documentales VOD"
        ),
        YouTubeFeedSpec(
            url = "https://www.youtube.com/feeds/videos.xml?playlist_id=PLZ6TIj4tHEIuRptThLWBRv97xry6gt2We",
            name = "Canal Encuentro Documentales",
            groupOverride = "Documentales VOD"
        ),
        // Dibujos Animados y Series Infantiles en Español (con portada HD)
        YouTubeFeedSpec(
            url = "https://www.youtube.com/feeds/videos.xml?playlist_id=PLeb5KurR3ZBC_JkBC821g_hc5WJV0qrrv",
            name = "Pakapaka Dibujos y Series",
            groupOverride = "Dibujos VOD"
        ),
        // Animé completo en Español Latino / Subtitulado (con portada HD)
        YouTubeFeedSpec(
            url = "https://www.youtube.com/feeds/videos.xml?playlist_id=PLhLIuhReJ4cdIcf5nP50LRagF8tO1dX8P",
            name = "TMS Anime Latino (Doblado)",
            groupOverride = "Animé VOD"
        ),
        YouTubeFeedSpec(
            url = "https://www.youtube.com/feeds/videos.xml?playlist_id=PLhLIuhReJ4cdrN41fjep6GoZHf_RUT6V5",
            name = "TMS Anime Latino (Clásicos)",
            groupOverride = "Animé VOD"
        )
    )
}
