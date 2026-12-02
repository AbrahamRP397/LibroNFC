package mx.edu.utez.bibliotecanfc.data

import mx.edu.utez.bibliotecanfc.data.models.*
import mx.edu.utez.bibliotecanfc.data.retrofit.ApiService
import mx.edu.utez.bibliotecanfc.data.retrofit.ApiAuthState as RetrofitAuthState
import mx.edu.utez.bibliotecanfc.data.retrofit.RetrofitClient

typealias LibraryApiService = ApiService

typealias LoginRequestDto = mx.edu.utez.bibliotecanfc.data.models.LoginRequestDto
typealias LoginResponseDto = mx.edu.utez.bibliotecanfc.data.models.LoginResponseDto
typealias BookDto = mx.edu.utez.bibliotecanfc.data.models.BookDto
typealias CopyDto = mx.edu.utez.bibliotecanfc.data.models.CopyDto
typealias BookInputDto = mx.edu.utez.bibliotecanfc.data.models.BookInputDto
typealias CategoryDto = mx.edu.utez.bibliotecanfc.data.models.CategoryDto
typealias TagInputDto = mx.edu.utez.bibliotecanfc.data.models.TagInputDto
typealias LoanDto = mx.edu.utez.bibliotecanfc.data.models.LoanDto
typealias BorrowRequestDto = mx.edu.utez.bibliotecanfc.data.models.BorrowRequestDto
typealias ReturnRequestDto = mx.edu.utez.bibliotecanfc.data.models.ReturnRequestDto
typealias StudentDto = mx.edu.utez.bibliotecanfc.data.models.StudentDto
typealias StudentInputDto = mx.edu.utez.bibliotecanfc.data.models.StudentInputDto
typealias StudentUpdateDto = mx.edu.utez.bibliotecanfc.data.models.StudentUpdateDto
typealias StaffDto = mx.edu.utez.bibliotecanfc.data.models.StaffDto
typealias StaffInputDto = mx.edu.utez.bibliotecanfc.data.models.StaffInputDto
typealias StaffUpdateDto = mx.edu.utez.bibliotecanfc.data.models.StaffUpdateDto

object ApiAuthState {
    fun setCredentials(username: String, password: String) = RetrofitAuthState.setCredentials(username, password)
    fun clear() = RetrofitAuthState.clear()
    fun currentAuthorizationHeader(): String? = RetrofitAuthState.currentAuthorizationHeader()
}

object LibraryApi {
    val service: LibraryApiService get() = RetrofitClient.apiService
}
