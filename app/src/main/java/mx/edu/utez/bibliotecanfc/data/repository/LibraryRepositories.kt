package mx.edu.utez.bibliotecanfc.data.repository

import mx.edu.utez.bibliotecanfc.data.models.BookDto
import mx.edu.utez.bibliotecanfc.data.models.BookInputDto
import mx.edu.utez.bibliotecanfc.data.models.BorrowRequestDto
import mx.edu.utez.bibliotecanfc.data.models.CategoryDto
import mx.edu.utez.bibliotecanfc.data.models.CopyDto
import mx.edu.utez.bibliotecanfc.data.models.LoginRequestDto
import mx.edu.utez.bibliotecanfc.data.models.LoginResponseDto
import mx.edu.utez.bibliotecanfc.data.models.LoanDto
import mx.edu.utez.bibliotecanfc.data.models.ReturnRequestDto
import mx.edu.utez.bibliotecanfc.data.models.StaffDto
import mx.edu.utez.bibliotecanfc.data.models.StaffInputDto
import mx.edu.utez.bibliotecanfc.data.models.StaffUpdateDto
import mx.edu.utez.bibliotecanfc.data.models.StudentDto
import mx.edu.utez.bibliotecanfc.data.models.StudentInputDto
import mx.edu.utez.bibliotecanfc.data.models.StudentUpdateDto
import mx.edu.utez.bibliotecanfc.data.models.TagInputDto
import mx.edu.utez.bibliotecanfc.data.retrofit.ApiService
import retrofit2.Response

class AuthRepository(private val api: ApiService) {
    suspend fun login(request: LoginRequestDto): Response<LoginResponseDto> = api.login(request)
}

class CategoryRepository(private val api: ApiService) {
    suspend fun list(): Response<List<CategoryDto>> = api.listCategories()
}

class BookRepository(private val api: ApiService) {
    suspend fun list(): Response<List<BookDto>> = api.listBooks()
    suspend fun create(input: BookInputDto): Response<BookDto> = api.addBook(input)
    suspend fun update(id: Long, input: BookInputDto): Response<BookDto> = api.updateBook(id, input)
    suspend fun delete(id: Long): Response<Unit> = api.deleteBook(id)
    suspend fun uploadImage(id: Long, file: okhttp3.MultipartBody.Part): Response<BookDto> = api.uploadBookImage(id, file)
    suspend fun deleteImage(id: Long): Response<Unit> = api.deleteBookImage(id)
}

class CopyRepository(private val api: ApiService) {
    suspend fun listByBook(bookId: Long): Response<List<CopyDto>> = api.listCopies(bookId)
    suspend fun getByTag(tagPayload: String): Response<CopyDto> = api.getCopyByTag(tagPayload)
    suspend fun add(bookId: Long): Response<CopyDto> = api.addCopy(bookId)
    suspend fun bindTag(copyId: Long, request: TagInputDto): Response<CopyDto> = api.bindCopyTag(copyId, request)
}

class LoanRepository(private val api: ApiService) {
    suspend fun list(borrowerId: String? = null): Response<List<LoanDto>> = api.listLoans(borrowerId)
    suspend fun borrow(request: BorrowRequestDto): Response<LoanDto> = api.borrow(request)
    suspend fun returnCopy(request: ReturnRequestDto): Response<LoanDto> = api.returnCopy(request)
}

class StudentRepository(private val api: ApiService) {
    suspend fun list(query: String? = null): Response<List<StudentDto>> = api.listStudents(query)
    suspend fun create(input: StudentInputDto): Response<StudentDto> = api.addStudent(input)
    suspend fun update(matricula: String, input: StudentUpdateDto): Response<StudentDto> = api.updateStudent(matricula, input)
    suspend fun deactivate(matricula: String): Response<Unit> = api.deactivateStudent(matricula)
}

class StaffRepository(private val api: ApiService) {
    suspend fun list(): Response<List<StaffDto>> = api.listStaff()
    suspend fun create(input: StaffInputDto): Response<StaffDto> = api.addStaff(input)
    suspend fun update(username: String, input: StaffUpdateDto): Response<StaffDto> = api.updateStaff(username, input)
}
