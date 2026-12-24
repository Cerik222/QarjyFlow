package kz.qarjyflow.domain

import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.Transaction

/**
 * Операцияларды ескертпе не санат атауы бойынша іздеу (бас/кіші әріп маңызды емес).
 * Санаттың экрандағы атауын [labelOf] береді, сондықтан бұл функция Android ресурстарына тәуелді емес.
 * Бос сұраныс барлық операцияны қайтарады.
 */
fun List<Transaction>.search(query: String, labelOf: (Category) -> String): List<Transaction> {
    val text = query.trim()
    if (text.isEmpty()) return this
    return filter {
        it.note.contains(text, ignoreCase = true) || labelOf(it.category).contains(text, ignoreCase = true)
    }
}
