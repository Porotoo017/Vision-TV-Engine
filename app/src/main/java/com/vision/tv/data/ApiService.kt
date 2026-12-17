package com.vision.tv.data

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Url

interface ApiService {
    @GET
    suspend fun getPlaylist(@Url url: String): ResponseBody
}
