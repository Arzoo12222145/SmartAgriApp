package com.example.smartagri2

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "https://AIzaSyDlt4aZtC-gPc00ZqsjJCV9OO8G7p0NVMQ.com/"

    val instance: CropApi by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        retrofit.create(CropApi::class.java)
    }
}