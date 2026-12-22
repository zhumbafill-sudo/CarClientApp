package com.example.myapplication

import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @GET("api/customers")
    suspend fun getCustomers(): List<Customer>

    @GET("api/customers/{id}")
    suspend fun getCustomer(@Path("id") id: Int): Customer

    @POST("api/customers")
    suspend fun createCustomer(@Body customer: Customer): Customer

    @PUT("api/customers/{id}")
    suspend fun updateCustomer(@Path("id") id: Int, @Body customer: Customer)

    @DELETE("api/customers/{id}")
    suspend fun deleteCustomer(@Path("id") id: Int)

    @GET("api/cars")
    suspend fun getCars(): List<Car>

    @GET("api/intent")
    suspend fun getIntents(): List<IntentItem>

    @POST("api/intent")
    suspend fun createIntent(@Body req: IntentRequest): Response<Unit>

    @DELETE("api/intent/{id}")
    suspend fun deleteIntent(@Path("id") id: Int)

    @POST("api/auth/login")
    suspend fun login(@Body req: LoginRequest): User

    @GET("api/intent/customer/{customerId}")
    suspend fun getIntentsByCustomer(@Path("customerId") customerId: Int): List<IntentItem>

    @POST("api/auth/register")
    suspend fun register(@Body req: RegisterRequest): User

    @POST("api/cars")
    suspend fun createCar(@Body car: Car): Response<Unit>

    @PUT("api/cars/{id}")
    suspend fun updateCar(@Path("id") id: Int, @Body car: Car): Response<Unit>

    @DELETE("api/cars/{id}")
    suspend fun deleteCar(@Path("id") id: Int): Response<Unit>

    @PUT("api/intent/{id}/status")
    suspend fun updateIntentStatus(@Path("id") id: Int, @Body body: Map<String, String>): Response<Unit>

    @GET("api/cars")
    suspend fun getCarsByBrand(@Query("brand") brand: String): List<Car>

    data class LoginResponse(val user: User, val token: String)
    @GET("api/customers")
    suspend fun searchCustomers(@Query("search") search: String): List<Customer>

    @GET("api/stats")
    suspend fun getStats(): Stats

    @GET("api/intent")
    suspend fun getIntentsByStatus(@Query("status") status: String): List<IntentItem>

    @PUT("api/intent/{id}/cancel")
    suspend fun cancelIntent(@Path("id") id: Int): Response<Unit>
}