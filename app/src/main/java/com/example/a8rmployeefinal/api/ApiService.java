package com.example.a8rmployeefinal.api;

import com.example.a8rmployeefinal.Model.Employee;
import com.example.a8rmployeefinal.Model.Remittance;
import com.example.a8rmployeefinal.ui.Modifications.ModificationsLog;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ApiService {

    // ... (Your other methods remain unchanged) ...

    @POST("api/add_remittances.php")
    Call<ApiResponse> addRemittances(@Body Map<String, Object> data);

    @GET("api/get_all_employees.php")
    Call<List<Employee>> getEmployees(
            @Query("search") String search,
            @Query("position") String position
    );

    @GET("api/get_archived_employees.php")
    Call<List<Employee>> getArchivedEmployees(@Query("search") String search);

    @FormUrlEncoded
    @POST("api/archive_employee.php")
    Call<ApiResponse> archiveEmployee(@Field("employee_id") int employeeId);

    @FormUrlEncoded
    @POST("api/retrieve_employee.php")
    Call<ApiResponse> retrieveEmployee(@Field("employee_id") int employeeId);

    @GET("api/get_remittances.php")
    Call<List<Remittance>> getRemittances(
            @Query("type") String remittanceType,
            @Query("search") String searchTerm,
            @Query("month") String month,
            @Query("year") String year
    );

    @FormUrlEncoded
    @POST("api/add_employee.php")
    Call<ApiResponse> addEmployee(
            @Field("employeeId") String employeeId,
            @Field("firstName") String firstName,
            @Field("lastName") String lastName,
            @Field("address") String address,
            @Field("email") String email,
            @Field("birthDate") String birthDate,
            @Field("contactNo") String contactNo,
            @Field("status") String status,
            @Field("position") String position,
            @Field("dateHired") String dateHired,
            @Field("dailyRate") String dailyRate,
            @Field("assignedProject") String assignedProject,
            @Field("sssNo") String sssNo,
            @Field("pagibigNo") String pagibigNo,
            @Field("philhealthNo") String philhealthNo,
            @Field("emergencyName") String emergencyName,
            @Field("emergencyContact") String emergencyContact,
            @Field("emergencyAddress") String emergencyAddress
    );

    @GET("api/get_employee.php")
    Call<ApiResponse> getEmployee(@Query("id") String employeeId);

    // *** THIS IS THE FINAL, CORRECTED METHOD TO MATCH YOUR PHP SCRIPT ***
    @FormUrlEncoded
    @POST("api/update_employee.php")
    Call<ApiResponse> updateEmployee(
            @Field("id") String id,
            @Field("address") String address,
            @Field("email") String email,
            @Field("contact_no") String contact_no,
            @Field("position") String position,
            @Field("assigned_project") String assigned_project,
            @Field("daily_rate") String daily_rate,
            @Field("sss_no") String sss_no,
            @Field("pagibig_no") String pagibig_no,
            @Field("philhealth_no") String philhealth_no,
            @Field("emergency_name") String emergency_name,
            @Field("emergency_contact") String emergency_contact,
            @Field("emergency_address") String emergency_address
    );


    @GET("api/get_logs.php")
    Call<List<ModificationsLog>> getLogs();

    @POST("api/send_remittance_email.php")
    Call<ApiResponse> sendRemittanceEmail(@Body Map<String, Object> emailData);

    @GET("api/dashboard_api.php")
    Call<DashboardApiResponse> getDashboardData();

}