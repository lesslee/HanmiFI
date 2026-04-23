package com.hanmi.common.net

import com.hanmi.fis.index.entity.FisMeetingDetailInfo
import com.hanmi.fis.index.entity.FisMeetingInfo
import com.hanmi.fis.index.entity.InspectInfo
import com.hanmi.fis.index.entity.LectureInfo
import com.hanmi.fis.index.record.entity.MeetingLocationInfo
import com.hanmi.fis.index.record.entity.MeetingRecordInfo
import com.hanmi.fis.index.record.entity.SignInEntity
import com.hanmi.fis.index.record.entity.SignInInfo
import com.hanmi.fis.index.record.entity.VodAuthInfo
import com.hanmi.jointcall.entity.JointCallInfo
import com.hanmi.login.entity.AppVersionInfo
import com.hanmi.login.entity.UserInfo
import com.hanmi.mos.index.entity.AnnouncementInfo
import com.hanmi.mos.index.entity.ExpenseDetailInfo
import com.hanmi.mos.index.entity.ExpensesInfo
import com.hanmi.mos.index.entity.MeetingInfo
import com.hanmi.mos.index.entity.PaymentReminderInfo
import com.hanmi.mos.index.entity.ReceiptStatus
import com.hanmi.mos.index.entity.RepaymentStatus
import com.hanmi.mos.index.entity.SliderMenuInfo
import retrofit2.Call
import retrofit2.http.DELETE
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query


interface ApiService {


    @FormUrlEncoded
    @POST("api/login")
    suspend fun login(
        @Field("userName") userName: String?,
        @Field("password") password: String?,
        @Field("code") wechatCode: String?,
        @Field("platform") platform: String?

    ): ResponseResult<UserInfo>

    @FormUrlEncoded
    @POST("api/deletedUser")
    suspend fun logoff(): ResponseResult<Any>


    @GET("api/getProjectList")
    suspend fun getSliderMenuList():ResponseResult<List<SliderMenuInfo>>

    @Headers("Cache-Control:public,max-age=120")
    @FormUrlEncoded
    @POST("api/updateProjectSeleced")
    suspend fun selectedSliderMenu(
        @Field("projectId") menuId: String
        ): ResponseResult<Any>


    @FormUrlEncoded
    @POST("api/getApplyList")
    suspend fun getMeetingList(
        @Field("pageNo") page: Int,
        @Field("status") status:String,
        @Field("pageSize") pageSize: Int=30
    ): ResponseResult<List<MeetingInfo>>



    @FormUrlEncoded
    @POST("api/getLoginFreeUrl")
    suspend fun getMeituanUrl(
        @Field("productType") productType: String,
        @Field("applyCode") applyCode: String?=null
    ): ResponseResult<String>



    @GET("api/applyOrderInfo")
    suspend fun getExpensesInfo(@Query("applyId") applyId:String):ResponseResult<ExpensesInfo>

    @GET("api/getOrderInfo")
    suspend fun getExpensesOrderDetailInfo(@Query("orderId") orderId:String):ResponseResult<ExpenseDetailInfo>

    @GET("api/get_first_news")
    suspend fun getAnnouncementInfo() :ResponseResult<AnnouncementInfo>


    @GET("api/get_android_version")
    suspend fun getAppVersion(): ResponseResult<AppVersionInfo>




    @FormUrlEncoded
    @POST("api/saveAndroidErr")
    suspend fun caughtExceptionLog(
        @Field("exception_category_name") exceptName: String,
        @Field("log_detail") exceptDetail: String,
        @Field("log_time") logTime: String?=null,
        @Field("user_id") userId: String?=null,
        @Field("android_os") androidVersion: String?=null,
        @Field("sdk_int") sdkInt: String?=null,
        @Field("app_version") appVersion: String?=null,
        @Field("mobile_model") mobileModel: String?=null,
        @Field("mobile_brand") mobileBrand: String?=null,
        @Field("operate_entry") operateEntry: String?=null
    ): ResponseResult<Any>

    @FormUrlEncoded
    @POST("api/post_android_log")
     fun uploadLog(
        @Field("userId") userId: String,
        @Field("value1") value1: String,
        @Field("value2") value2: String?=null,
        @Field("value3") value3: String?=null,
        @Field("value4") value4: String?=null,
        @Field("value5") value5: String?=null,
    ): Call<Any>



    @POST("api/spot/stsLogin")
    suspend fun getAliYunAuthInfo(): ResponseResult<VodAuthInfo>

    @POST("api/spot/uploadApplyAddres")
    suspend fun uploadMeetingLocationImages():ResponseResult<Any>
    @GET("api/spot/getApplyAddres")
    suspend fun getMeetingLocationInfo(@Query("applyId") applyId: String):ResponseResult<MeetingLocationInfo>


    @GET("api/verifyRepayment")
    suspend fun getRepaymentStatus():ResponseResult<RepaymentStatus>

    @GET("api/getSystemNotice")
    suspend fun getPaymentReminderStatus(@Query("projectId")id:String):ResponseResult<PaymentReminderInfo>

    @GET("api/verifyTicketPicUrlsPopUp")
    suspend fun getReceiptStatus():ResponseResult<ReceiptStatus>


    @GET("api/spot/applyList")
    suspend fun getFisMeetingList(
        @Query("completed") status:String,
        @Query("applyId") applyId: String?=null,
        @Query("pageNo") page: Int,
        @Query("pageSize") pageSize: Int=30
    ):ResponseResult<List<FisMeetingInfo>>

    @GET("api/spot/getApplyCheckDetail")
    suspend fun getInspectDetail(
        @Query("applyId") applyId:String,
    ):ResponseResult<InspectInfo>


    @GET("api/spot/getApplyDetail")
    suspend fun getMeetingDetail(
        @Query("applyId") applyId:String,
    ):ResponseResult<FisMeetingDetailInfo>


    @GET("api/spot/getLecturerList")
    suspend fun getLectureList(
        @Query("applyId") applyId:String,
    ):ResponseResult<List<LectureInfo>>



    @GET("api/spot/getUploadFiles")
    suspend fun getMeetingRecordInfo(
        @Query("applyId") applyId:String,
        @Query("typeId") typeId:String,
        @Query("lecturerId") lecturerId:String="",
        @Query("longitude") longitude:Double?=null,
        @Query("latitude") latitude:Double?=null
    ):ResponseResult<MeetingRecordInfo>




    @FormUrlEncoded
    @POST("api/spot/uploadApplyFile")
    suspend fun uploadMediaInfo(
        @Field("applyId") applyId: String,
        @Field("typeId") typeId: String,
        @Field("fileUrl") mediaUrl: String,
        @Field("fileId") mediaId: String?=null,
        @Field("inDate") mediaCreatedTime: String?=null,
        @Field("latitude") latitude: String?=null,
        @Field("longitude") longitude: String?=null,
        @Field("address") address: String?=null,
        @Field("lecturerId") lecturerId: String?=null,
    ): ResponseResult<MeetingRecordInfo>




    @DELETE("api/spot/deleteImage")
    suspend fun deleteImage(
        @Query("applyId") applyId:String,
        @Query("imageUrls") imageUrl:String
    ):ResponseResult<MeetingRecordInfo>


    @DELETE("api/spot/deleteVideo")
    suspend fun deleteVideo(@Query("applyId") applyId:String,@Query("videoId") videoId:String):ResponseResult<MeetingRecordInfo>


    @GET("api/spot/getApplyQrCode")
    suspend fun getSignInInfo(
        @Query("applyId") applyId:String
    ):ResponseResult<SignInInfo>

    @POST("api/spot/applyQrCode")
    suspend fun applySignInInfo(
        @Query("applyId") applyId:String
    ):ResponseResult<SignInInfo>

    @GET("api/spot/getApplySiginList")
    suspend fun getApplySignInList(
        @Query("applyId") applyId:String,
        @Query("signType") type:String=""
    ):ResponseResult<SignInEntity>

    @PUT("api/spot/saveCompleted")
    suspend fun endMeeting(
        @Query("applyId") applyId:String
    ):ResponseResult<FisMeetingInfo>


    @PUT("api/spot/restart")
    suspend fun restartMeeting(
        @Query("applyId") applyId:String
    ):ResponseResult<Any>




    @GET("api/spot/applyCostsList")
    suspend fun getJointCallList(
        @Query("tabId") status:String,
        @Query("keywords") keyword:String,
        @Query("pageNo") page: Int,
        @Query("pageSize") pageSize: Int=30
    ):ResponseResult<List<JointCallInfo>>


}