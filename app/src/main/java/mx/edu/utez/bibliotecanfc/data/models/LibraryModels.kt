package mx.edu.utez.bibliotecanfc.data.models

import mx.edu.utez.bibliotecanfc.data.BookEntity
import mx.edu.utez.bibliotecanfc.data.CopyEntity
import mx.edu.utez.bibliotecanfc.data.LoanSummary

data class LoginRequestDto(val identifier: String)
data class LoginResponseDto(val userId: String, val role: String, val authenticated: Boolean)
data class BookDto(
    val id: Long,
    val isbn: String,
    val title: String,
    val author: String,
    val category: String,
    val totalCopies: Int,
    val availableCopies: Int
) {
    fun toEntity() = BookEntity(
        id = id, isbn = isbn, title = title, author = author, category = category,
        totalCopies = totalCopies, availableCopies = availableCopies
    )
}
data class CopyDto(
    @com.google.gson.annotations.SerializedName("copyId") val id: Long,
    val bookId: Long,
    val tagPayload: String?,
    val available: Boolean,
    val borrowerId: String?,
    val dueAtMillis: Long?
) {
    fun toEntity() = CopyEntity(id, bookId, tagPayload, available, borrowerId, dueAtMillis)
}
data class BookInputDto(val isbn: String, val title: String, val author: String, val category: String)
data class CategoryDto(val id: Long, val name: String)
data class TagInputDto(val tagPayload: String)
data class LoanDto(
    val id: Long = 0,
    val copyId: Long,
    val bookId: Long,
    val bookTitle: String,
    val author: String,
    val borrowerId: String,
    val borrowedAtMillis: Long,
    val dueAtMillis: Long,
    val returnedAtMillis: Long?,
    val returnedBy: String? = null,
    val borrowerName: String? = null,
    val conditionStatus: String? = null,
    val observations: String? = null
) {
    fun toSummary() = LoanSummary(
        id,
        copyId,
        bookId,
        bookTitle,
        author,
        borrowerId,
        borrowedAtMillis,
        dueAtMillis,
        returnedAtMillis,
        returnedBy,
        conditionStatus,
        observations
    )
}
data class BorrowRequestDto(val copyId: Long, val borrowerId: String)
data class ReturnRequestDto(val copyId: Long, val conditionStatus: String, val observations: String)
data class StudentDto(
    val id: Long,
    val matricula: String,
    val fullName: String,
    val active: Boolean,
    val activeLoanCount: Int,
    val createdAtMillis: Long
)
data class StudentInputDto(val matricula: String, val fullName: String, val password: String)
data class StudentUpdateDto(val fullName: String, val active: Boolean, val newPassword: String? = null)
data class StaffDto(
    val id: Long,
    val username: String,
    val fullName: String,
    val role: String,
    val active: Boolean,
    val createdAtMillis: Long
)
data class StaffInputDto(val username: String, val fullName: String, val role: String, val password: String)
data class StaffUpdateDto(val fullName: String, val active: Boolean, val newPassword: String? = null)
