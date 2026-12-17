package kz.qarjyflow.domain.model

/** Желіден жаңарту нәтижесі. sealed болғандықтан when-де else керек емес. */
sealed class RefreshResult {
    data class Success(val count: Int) : RefreshResult()
    data class Failure(val error: AppError) : RefreshResult()
}
