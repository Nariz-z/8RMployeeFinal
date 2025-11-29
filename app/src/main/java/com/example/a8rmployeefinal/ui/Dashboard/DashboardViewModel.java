package com.example.a8rmployeefinal.ui.Dashboard;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.a8rmployeefinal.api.DashboardApiResponse;
import com.example.a8rmployeefinal.api.RetrofitClient;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardViewModel extends ViewModel {

    private final MutableLiveData<DashboardData> dashboardData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public LiveData<DashboardData> getDashboardData() {
        return dashboardData;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getError() {
        return error;
    }

    public void loadDashboardData() {
        isLoading.setValue(true);
        error.setValue(null);

        RetrofitClient.getApiService().getDashboardData().enqueue(new Callback<DashboardApiResponse>() {
            @Override
            public void onResponse(Call<DashboardApiResponse> call, Response<DashboardApiResponse> response) {
                isLoading.setValue(false);

                if (response.isSuccessful() && response.body() != null) {
                    DashboardApiResponse apiResponse = response.body();

                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        dashboardData.setValue(apiResponse.getData());
                    } else {
                        String errorMsg = apiResponse.getError() != null ?
                                apiResponse.getError() : "Failed to load data";
                        error.setValue(errorMsg);
                        dashboardData.setValue(new DashboardData(0, 0, 0, 0, new ArrayList<>()));
                    }
                } else {
                    error.setValue("Server error: " + response.code());
                    dashboardData.setValue(new DashboardData(0, 0, 0, 0, new ArrayList<>()));
                }
            }

            @Override
            public void onFailure(Call<DashboardApiResponse> call, Throwable t) {
                isLoading.setValue(false);
                error.setValue("Network error: " + t.getMessage());
                dashboardData.setValue(new DashboardData(0, 0, 0, 0, new ArrayList<>()));
            }
        });
    }

    public void refreshData() {
        loadDashboardData();
    }
}