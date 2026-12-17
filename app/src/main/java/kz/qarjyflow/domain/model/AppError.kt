package kz.qarjyflow.domain.model

/**
 * Қате түрлері. ViewModel мәтінді емес, осы түрді береді,
 * ал экран оны strings.xml-дегі қазақша хабарламаға айналдырады.
 */
enum class AppError {
    NO_INTERNET,     // IOException: желі жоқ
    TIMEOUT,         // OkHttp не withTimeout уақыты бітті
    SERVER,          // HttpException: 4xx/5xx коды
    EMPTY_RESPONSE,  // жауап келді, бірақ бағам жоқ
    UNKNOWN
}
