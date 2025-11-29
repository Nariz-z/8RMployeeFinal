package com.example.a8rmployeefinal.api;

// 1. IMPORT the required Gson classes
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    // ================================================================= //
    // IMPORTANT: REPLACE "your-domain.com" WITH YOUR ACTUAL WEBSITE DOMAIN
    // ================================================================= //
    private static final String BASE_URL = "https://8rmployee.swuitapp.com/";

    private static Retrofit retrofit = null;

    // This is the method your fragment calls.
    // It builds the Retrofit instance and creates an implementation of your ApiService interface.
    public static ApiService getApiService() {
        if (retrofit == null) {

            // 2. Create a Gson object that is configured to be "lenient"
            Gson gson = new GsonBuilder()
                    .setLenient()
                    .create();

            // 3. Build Retrofit, passing the new lenient Gson object to the converter factory
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create(gson)) // Use the custom gson object
                    .build();
        }
        return retrofit.create(ApiService.class);
    }
}