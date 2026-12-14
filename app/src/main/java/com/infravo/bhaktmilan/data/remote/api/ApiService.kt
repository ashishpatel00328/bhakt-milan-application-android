package com.infravo.bhaktmilan.data.remote.api

import com.infravo.bhaktmilan.data.remote.response.Interest
import com.infravo.bhaktmilan.data.remote.request.CreateProfileRequest
import com.infravo.bhaktmilan.data.remote.request.SendOtpRequest
import com.infravo.bhaktmilan.data.remote.request.UpdateProfileRequest
import com.infravo.bhaktmilan.data.remote.request.VerifyOtpRequest
import com.infravo.bhaktmilan.data.remote.response.MasterItem
import com.infravo.bhaktmilan.data.remote.response.MastersResponse
import com.infravo.bhaktmilan.data.remote.response.ProfileDetailResponse
import com.infravo.bhaktmilan.data.remote.response.ProfileListResponse
import com.infravo.bhaktmilan.data.remote.response.SendOtpResponse
import com.infravo.bhaktmilan.data.remote.response.VerifyOtpResponse
import com.infravo.bhaktmilan.data.remote.response.MasterListResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import com.infravo.bhaktmilan.data.remote.request.SubscribePremiumRequest
import com.infravo.bhaktmilan.data.remote.response.PremiumPlansResponse
import com.infravo.bhaktmilan.data.remote.response.MySubscriptionResponse
import com.infravo.bhaktmilan.data.remote.response.SubscribePremiumResponse
import com.infravo.bhaktmilan.data.remote.request.InterestRequest
import com.infravo.bhaktmilan.data.remote.response.InterestListResponse
import com.infravo.bhaktmilan.data.remote.response.InterestResponse
import com.infravo.bhaktmilan.data.remote.request.ShortlistRequest
import com.infravo.bhaktmilan.data.remote.response.OnlineStatusResponse
import com.infravo.bhaktmilan.data.remote.response.ProfileContactResponse
import com.infravo.bhaktmilan.data.remote.response.ProfilePhotoUploadResponse
import com.infravo.bhaktmilan.data.remote.response.ShortlistResponse
import com.infravo.bhaktmilan.data.remote.response.ShortlistListResponse
import retrofit2.http.DELETE

import okhttp3.MultipartBody
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.Url


interface ApiService {

    // =========================
    // Authentication
    // =========================

    @POST("auth/send-otp/")
    suspend fun sendOtp(
        @Body request: SendOtpRequest
    ): Response<SendOtpResponse>

    @POST("auth/verify-otp/")
    suspend fun verifyOtp(
        @Body request: VerifyOtpRequest
    ): Response<VerifyOtpResponse>

    // =========================
    // Masters
    // =========================

    @GET("masters/")
    suspend fun getMasters(): Response<MastersResponse>

    // =========================
    // Profiles
    // =========================

    @POST("profile/")
    suspend fun createProfile(
        @Body request: CreateProfileRequest
    ): Response<ProfileDetailResponse>

    @PATCH("profile/")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequest
    ): Response<ProfileDetailResponse>

    @GET("profile/profiles/")
    suspend fun getProfiles(
        @Query("page_size") pageSize: Int = 20,
        @Query("gender") gender: String? = null,
        @Query("new") new: Boolean? = null,
        @Query("active_now") activeNow: Boolean? = null
    ): Response<ProfileListResponse>

    @GET
    suspend fun getNextProfiles(
        @Url nextUrl: String
    ): Response<ProfileListResponse>

    @GET("profile/profiles/{profileId}/")
    suspend fun getProfileDetail(
        @Path("profileId") profileId: String
    ): Response<ProfileDetailResponse>

    // =========================
    // My Profile
    // =========================



    @GET("profile/my-profile/")
    suspend fun getMyProfile(): Response<ProfileDetailResponse>

    // =========================
    // Location Masters
    // =========================

    @GET("masters/countries/")
    suspend fun getCountries(): Response<MasterListResponse>

    @GET("masters/states/")
    suspend fun getStates(
        @Query("country") countryId: Int
    ): Response<MasterListResponse>

    @GET("masters/cities/")
    suspend fun getCities(
        @Query("state") stateId: Int
    ): Response<MasterListResponse>
    // =========================
    // Premium
    // =========================

    @GET("premium/plans/")
    suspend fun getPremiumPlans():
            Response<PremiumPlansResponse>

    @GET("premium/my-subscription/")
    suspend fun getMySubscription():
            Response<MySubscriptionResponse>

    @POST("premium/subscribe/")
    suspend fun subscribePremium(
        @Body request: SubscribePremiumRequest
    ): Response<SubscribePremiumResponse>


// =========================
// Interactions - Interest
// =========================

    @POST("interactions/interests/")
    suspend fun sendInterest(
        @Body request: InterestRequest
    ): Response<InterestResponse>

    @POST("interactions/interests/{interestId}/accept/")
    suspend fun acceptInterest(
        @Path("interestId") interestId: Int
    ): Response<InterestResponse>

    @POST("interactions/interests/{interestId}/reject/")
    suspend fun rejectInterest(
        @Path("interestId") interestId: Int
    ): Response<InterestResponse>

    @POST("interactions/interests/{interestId}/cancel/")
    suspend fun cancelInterest(
        @Path("interestId") interestId: Int
    ): Response<InterestResponse>

    @GET("interactions/interests/sent/")
    suspend fun getSentInterests():
            Response<InterestListResponse>

    @GET("interactions/interests/received/")
    suspend fun getReceivedInterests():
            Response<InterestListResponse>



    @POST("interactions/shortlists/")
    suspend fun addToShortlist(
        @Body request: ShortlistRequest
    ): Response<ShortlistResponse>

    @DELETE("interactions/shortlists/{profileId}/")
    suspend fun removeFromShortlist(
        @Path("profileId") profileId: String
    ): Response<ShortlistResponse>

    @GET("interactions/shortlists/list/")
    suspend fun getShortlistedProfiles(): Response<ShortlistListResponse>


    @GET("profile/profiles/{profileId}/contact/")
    suspend fun getProfileContact(
        @Path("profileId") profileId: String
    ): Response<ProfileContactResponse>

    @Multipart
    @PATCH("profile/photo/")
    suspend fun uploadProfilePhoto(
        @Part profilePhoto: MultipartBody.Part
    ): Response<ProfilePhotoUploadResponse>

    @GET("auth/online-status/{userId}/")
    suspend fun getOnlineStatus(
        @Path("userId") userId: Int
    ): Response<OnlineStatusResponse>

    @DELETE("interactions/interests/{interest_id}/")
    suspend fun deleteInterest(
        @Path("interest_id") interestId: Int
    ): Response<InterestResponse>
// =========================
// Guru
// =========================

//    @GET("masters/gurus/")
//    suspend fun getGurus(): Response<MasterListResponse>
//
//    @GET("masters/sub-castes/")
//    suspend fun getSubCastes(
//        @Query("caste") casteId: Int
//    ): Response<MasterListResponse>
//
//    @GET("masters/gotras/")
//    suspend fun getGotras(): Response<MasterListResponse>
//
//    @GET("masters/nakshatras/")
//    suspend fun getNakshatras(): Response<MasterListResponse>
//
//    @GET("masters/zodiacs/")
//    suspend fun getZodiacs(): Response<MasterListResponse>
}