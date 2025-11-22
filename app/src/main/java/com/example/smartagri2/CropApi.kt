package com.example.smartagri2

import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface CropApi {
    @Multipart
    @POST("predict")
    fun predictDisease(@Part image: MultipartBody.Part): Call<Suggestion>
}