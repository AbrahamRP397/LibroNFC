package mx.edu.utez.bibliotecanfc.data.retrofit

import mx.edu.utez.bibliotecanfc.data.models.*
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("api/auth/login") suspend fun login(@Body request: LoginRequestDto): Response<LoginResponseDto>
    @GET("api/books") suspend fun listBooks(): Response<List<BookDto>>
    @GET("api/categories") suspend fun listCategories(): Response<List<CategoryDto>>
    @GET("api/books/{bookId}/copies") suspend fun listCopies(@Path("bookId") bookId: Long): Response<List<CopyDto>>
    @POST("api/books/{bookId}/copies") suspend fun addCopy(@Path("bookId") bookId: Long): Response<CopyDto>
    @GET("api/copies/{copyId}") suspend fun getCopy(@Path("copyId") copyId: Long): Response<CopyDto>
    @GET("api/copies/by-tag") suspend fun getCopyByTag(@Query("tagPayload") tagPayload: String): Response<CopyDto>
    @PUT("api/copies/{copyId}/tag") suspend fun bindCopyTag(@Path("copyId") copyId: Long, @Body request: TagInputDto): Response<CopyDto>

    @GET("api/books/{id}") suspend fun getBook(@Path("id") id: Long): Response<BookDto>
    @POST("api/books") suspend fun addBook(@Body request: BookInputDto): Response<BookDto>
    @PUT("api/books/{id}") suspend fun updateBook(@Path("id") id: Long, @Body request: BookInputDto): Response<BookDto>
    @GET("api/books/{id}/image") @Streaming suspend fun getBookImage(@Path("id") id: Long): Response<ResponseBody>
    @Multipart @PUT("api/books/{id}/image") suspend fun uploadBookImage(@Path("id") id: Long, @Part file: MultipartBody.Part): Response<BookDto>
    @DELETE("api/books/{id}/image") suspend fun deleteBookImage(@Path("id") id: Long): Response<Unit>
    @DELETE("api/books/{id}") suspend fun deleteBook(@Path("id") id: Long): Response<Unit>
    @GET("api/loans") suspend fun listLoans(@Query("borrowerId") borrowerId: String? = null): Response<List<LoanDto>>
    @GET("api/students") suspend fun listStudents(@Query("query") query: String? = null): Response<List<StudentDto>>
    @POST("api/students") suspend fun addStudent(@Body request: StudentInputDto): Response<StudentDto>
    @PUT("api/students/{matricula}") suspend fun updateStudent(@Path("matricula") matricula: String, @Body request: StudentUpdateDto): Response<StudentDto>
    @DELETE("api/students/{matricula}") suspend fun deactivateStudent(@Path("matricula") matricula: String): Response<Unit>
    @GET("api/staff") suspend fun listStaff(): Response<List<StaffDto>>
    @POST("api/staff") suspend fun addStaff(@Body request: StaffInputDto): Response<StaffDto>
    @PUT("api/staff/{username}") suspend fun updateStaff(@Path("username") username: String, @Body request: StaffUpdateDto): Response<StaffDto>
    @POST("api/loans") suspend fun borrow(@Body request: BorrowRequestDto): Response<LoanDto>
    @POST("api/loans/return") suspend fun returnCopy(@Body request: ReturnRequestDto): Response<LoanDto>
}
