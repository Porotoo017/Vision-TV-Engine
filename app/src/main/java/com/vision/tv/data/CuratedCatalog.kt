package com.vision.tv.data

import com.vision.tv.data.model.Channel

object CuratedCatalog {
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
     * Canales principales de Argentina (Aire, Noticias 24hs, Deportes, Entretenimiento y Cine)
     * con enlaces directos verificados (HLS 200 OK y señales oficiales 24/7 en YouTube).
     */
    fun argentinaMainChannels(): List<Channel> = listOf(
        // === AIRE / NACIONALES ===
        Channel(
            id = "ar_telefe_hd",
            name = "Telefe",
            url = "https://g2.mc-hor.transport.edge-access.net/a05/ngrp:elochotv-100168_all/Playlist.m3u8?sense=true",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/c/cc/Telefe_%28nuevo_logo%29.png/512px-Telefe_%28nuevo_logo%29.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_telefe_intl",
            name = "Telefe Internacional",
            url = "http://200.115.120.1:8000/play/ca016/index.m3u8",
            logoUrl = "https://i.imgur.com/wrZfMXn.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_telefe_noticias_yt",
            name = "Telefe Noticias 24hs",
            url = "https://www.youtube.com/channel/UChxGASjdNEYHhVKpl667Huw/live",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/c/cc/Telefe_%28nuevo_logo%29.png/512px-Telefe_%28nuevo_logo%29.png",
            group = "Noticias"
        ),
        Channel(
            id = "ar_eltrece_hd",
            name = "El Trece",
            url = "https://livetrx01.vodgc.net/eltrecetv/index.m3u8",
            logoUrl = "https://i.imgur.com/TrgBAdA.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_eltrece_yt",
            name = "El Trece (YouTube en Vivo)",
            url = "https://www.youtube.com/channel/UC0DM_mHV2u6dj8ig51GkQwg/live",
            logoUrl = "https://i.imgur.com/ZK7AQFg.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_america_tv",
            name = "América TV",
            url = "https://prepublish.f.qaotic.net/a07/americahls-100056/playlist_720p.m3u8",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c8/Am%C3%A9rica_TV_%28Nuevo_logo_Junio_2020%29.png/500px-Am%C3%A9rica_TV_%28Nuevo_logo_Junio_2020%29.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_el_nueve",
            name = "El Nueve",
            url = "http://15.204.246.24:8080/elnueveHD/index.m3u8",
            logoUrl = "https://i.imgur.com/cJHP7bU.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_el_nueve_yt",
            name = "El Nueve (YouTube en Vivo)",
            url = "https://www.youtube.com/channel/UCUT4NmGqjrVpKf2JyiS_bbA/live",
            logoUrl = "https://i.imgur.com/EtcVSm4.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_tv_publica",
            name = "TV Pública",
            url = "https://g4.proy-hor.transport.edge-access.net:443/b16/ngrp:c7_vivo01_dai_source-20001_all/c7_vivo01_dai_source-20001_480p.m3u8",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/7/7c/Logo_TV_Publica.svg/240px-Logo_TV_Publica.svg.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_tv_publica_yt",
            name = "TV Pública (YouTube en Vivo)",
            url = "https://www.youtube.com/user/TVPublicaArgentina/live",
            logoUrl = "https://i.imgur.com/4hYYpiu.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_net_tv",
            name = "Net TV",
            url = "https://unlimited1-us.dps.live/nettv/nettv.smil/playlist.m3u8",
            logoUrl = "https://i.imgur.com/IhJ0BjF.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_ciudad_tv",
            name = "Canal de la Ciudad",
            url = "https://g3.proy-slo.transport.edge-access.net/a06/ngrp:gcba_video4-100042_all/Playlist.m3u8?sense=true",
            logoUrl = "https://telechancho.github.io/tvlogos/CanalCBA.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_volver",
            name = "Volver",
            url = "http://200.50.155.180:8010/play/a0h0l/index.m3u8",
            logoUrl = "https://i.imgur.com/PYvSZMb.png",
            group = "Argentina"
        ),
        Channel(
            id = "ar_telemax",
            name = "Telemax",
            url = "https://stream-gtlc.telecentro.net.ar/hls/telemaxhls/main.m3u8",
            logoUrl = "https://i.imgur.com/gfX0hdB.png",
            group = "Argentina"
        ),

        // === NOTICIAS 24HS ===
        Channel(
            id = "ar_tn_hls",
            name = "TN Todo Noticias",
            url = "https://live-01-01-tn.vodgc.net/TN_DAI_Beta/index_TN_DAI_Beta_1080.m3u8",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/4/4f/TN_todo_noticias_logo.svg/250px-TN_todo_noticias_logo.svg.png",
            group = "Noticias"
        ),
        Channel(
            id = "ar_c5n_yt",
            name = "C5N en Vivo",
            url = "https://www.youtube.com/channel/UCFgk2Q2mVO1BklRQhSv6p0w/live",
            logoUrl = "https://i.imgur.com/E3pamA5.png",
            group = "Noticias"
        ),
        Channel(
            id = "ar_ln_mas_yt",
            name = "LN+ La Nación+",
            url = "https://www.youtube.com/channel/UCba3hpU7EFBSk817y9qZkiA/live",
            logoUrl = "https://i.imgur.com/vJYzGt1.png",
            group = "Noticias"
        ),
        Channel(
            id = "ar_a24_hls",
            name = "A24",
            url = "https://g4.vxral-hor.transport.edge-access.net/a15/ngrp:a24-100056_all/a24-100056_360p.m3u8",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/4/4c/A24_%282025%29.svg/512px-A24_%282025%29.svg.png",
            group = "Noticias"
        ),
        Channel(
            id = "ar_a24_yt",
            name = "A24 (YouTube en Vivo)",
            url = "https://www.youtube.com/channel/UCR9120YBAqMfntqgRTKmkjQ/live",
            logoUrl = "https://i.imgur.com/OdhF7ym.png",
            group = "Noticias"
        ),
        Channel(
            id = "ar_cronica_yt",
            name = "Crónica TV",
            url = "https://www.youtube.com/channel/UCT7KFGv6s2a-rh2Jq8ZdM1g/live",
            logoUrl = "https://i.imgur.com/k2Ku8Ib.png",
            group = "Noticias"
        ),
        Channel(
            id = "ar_canal26",
            name = "Canal 26",
            url = "https://stream-gtlc.telecentro.net.ar/hls/canal26hls/main.m3u8",
            logoUrl = "https://i.imgur.com/5pAaVih.png",
            group = "Noticias"
        ),
        Channel(
            id = "ar_perfil_e",
            name = "Canal E / +Perfil",
            url = "https://unlimited1-us.dps.live/perfiltv/perfiltv.smil/playlist.m3u8",
            logoUrl = "https://telechancho.github.io/tvlogos/CanalE.png",
            group = "Noticias"
        ),
        Channel(
            id = "intl_dw_es",
            name = "DW en Español",
            url = "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8",
            logoUrl = "https://i.imgur.com/Poz3xfi.png",
            group = "Noticias"
        ),
        Channel(
            id = "intl_rtve_24h",
            name = "RTVE 24 Horas",
            url = "https://ztnr.rtve.es/ztnr/1694255.m3u8",
            logoUrl = "https://i.ibb.co/RpKLCMvp/tve.png",
            group = "Noticias"
        ),

        // === DEPORTES ===
        Channel(
            id = "ar_tyc_sports",
            name = "TyC Sports",
            url = "https://amg26268-amg26268c14-freelivesports-emea-10267.playouts.now.amagi.tv/ts-us-e2-n2/playlist/amg26268-sportsstudio-tycsports-freelivesportsemea/playlist.m3u8",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/5/54/TyC_Sports_logo.svg/512px-TyC_Sports_logo.svg.png",
            group = "Deportes"
        ),
        Channel(
            id = "ar_tyc_sports_yt",
            name = "TyC Sports (YouTube en Vivo)",
            url = "https://www.youtube.com/channel/UC72ZaBKI-Bo5fjmWEYonhJw/live",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/5/54/TyC_Sports_logo.svg/512px-TyC_Sports_logo.svg.png",
            group = "Deportes"
        ),
        Channel(
            id = "ar_fifa_plus",
            name = "FIFA+ Español",
            url = "https://6c849fb3.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/TEctbXhfRklGQVBsdXNTcGFuaXNoLTFfSExT/playlist.m3u8",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9c/FIFA%2B_(2025).svg/512px-FIFA%2B_(2025).svg.png",
            group = "Deportes"
        ),
        Channel(
            id = "ar_garage_tv",
            name = "El Garage TV",
            url = "https://stream1.sersat.com/hls/garagetv.m3u8",
            logoUrl = "https://telechancho.github.io/tvlogos/ElGarageTV.png",
            group = "Deportes"
        ),

        // === STREAMING, CULTURA Y MÚSICA ARGENTINA ===
        Channel(
            id = "ar_luzu_tv",
            name = "Luzu TV",
            url = "https://www.youtube.com/channel/UCTHaNTsP7hsVgBxARZTuajw/live",
            logoUrl = "https://yt3.googleusercontent.com/ytc/AIdro_kqtZB_6WG36RuIrX7Npa_XgoeV-KK74HcQ7m9xWQcKI7E=s240-c-k-c0x00ffffff-no-rj",
            group = "Entretenimiento"
        ),
        Channel(
            id = "ar_olga",
            name = "OLGA en Vivo",
            url = "https://www.youtube.com/channel/UCWXRkZWaGqz-LCIHfCFR40w/live",
            logoUrl = null,
            group = "Entretenimiento"
        ),
        Channel(
            id = "ar_vorterix",
            name = "Vorterix",
            url = "https://prepublish.f.qaotic.net:443/a08/ngrp:vorterix_video1-20057_all/vorterix_video1-20057_360p.m3u8",
            logoUrl = "https://telechancho.github.io/tvlogos/Vorterix.jpg",
            group = "Música"
        ),
        Channel(
            id = "ar_caras_tv",
            name = "Caras TV",
            url = "https://unlimited1-cl-isp.dps.live/carastv/carastv.smil/playlist.m3u8",
            logoUrl = null,
            group = "Entretenimiento"
        ),
        Channel(
            id = "ar_latina_tv",
            name = "Latina TV",
            url = "https://stream-gtlc.telecentro.net.ar/hls/latinatvhls/main.m3u8",
            logoUrl = null,
            group = "Música"
        ),
        Channel(
            id = "ar_musictop",
            name = "MusicTop",
            url = "https://stream-gtlc.telecentro.net.ar/hls/musictophls/main.m3u8",
            logoUrl = null,
            group = "Música"
        ),
        Channel(
            id = "ar_tierramia",
            name = "Tierramia TV",
            url = "https://stream-gtlc.telecentro.net.ar/hls/tierramiahls/main.m3u8",
            logoUrl = null,
            group = "Música"
        ),
        Channel(
            id = "ar_encuentro",
            name = "Canal Encuentro",
            url = "https://www.youtube.com/user/encuentro/live",
            logoUrl = "https://i.imgur.com/IyP2UIx.png",
            group = "Entretenimiento"
        ),
        Channel(
            id = "ar_pakapaka",
            name = "Pakapaka",
            url = "https://www.youtube.com/user/CanalPakapaka/live",
            logoUrl = "https://i.imgur.com/Q4zaCuM.png",
            group = "Infantil"
        ),

        // === CINE Y SERIES EN VIVO 24HS DIRECTOS ===
        Channel(
            id = "cine_xtrema_accion",
            name = "Xtrema Cine Acción",
            url = "https://stmv6.voxtvhd.com.br/cineaccion/cineaccion/playlist.m3u8",
            logoUrl = null,
            group = "Películas"
        ),
        Channel(
            id = "cine_xtrema_clasico",
            name = "Xtrema Cine Clásico",
            url = "https://stmv6.voxtvhd.com.br/cineclasico/cineclasico/playlist.m3u8",
            logoUrl = null,
            group = "Películas"
        ),
        Channel(
            id = "cine_xtrema_terror",
            name = "Xtrema Cine Terror",
            url = "https://stmv6.voxtvhd.com.br/cineterror/cineterror/playlist.m3u8",
            logoUrl = null,
            group = "Películas"
        ),
        Channel(
            id = "kids_xtrema_cartoons",
            name = "Xtrema Cartoons",
            url = "https://stmv6.voxtvhd.com.br/xtremacartoons/xtremacartoons/playlist.m3u8",
            logoUrl = null,
            group = "Infantil"
        )
    )

    val YOUTUBE_VOD_FEEDS = listOf(
        // Canales oficiales de YouTube con películas y series completas en español (RSS siempre actualizado)
        "https://www.youtube.com/feeds/videos.xml?channel_id=UCRAFplJ4UGiN86otx8BS7EA" to "Cinetel Cine en Español",
        "https://www.youtube.com/feeds/videos.xml?channel_id=UCQJZ7iNyu1wBhwmkfB9lS5g" to "Movie Central Español"
    )
}
