package com.example.readwise.data.repositories.model

// Modèles pour l'API Google Books
data class GoogleBooksResponse(
    val items: List<GoogleBookItem>? = null,
    val totalItems: Int = 0
)

data class GoogleBookItem(
    val id: String,
    val volumeInfo: VolumeInfo
)

data class VolumeInfo(
    val title: String? = null,
    val authors: List<String>? = null,
    val publisher: String? = null,
    val publishedDate: String? = null,
    val description: String? = null,
    val pageCount: Int? = null,
    val categories: List<String>? = null,
    val imageLinks: ImageLinks? = null,
    val industryIdentifiers: List<IndustryIdentifier>? = null
)

data class ImageLinks(
    val smallThumbnail: String? = null,
    val thumbnail: String? = null
)

data class IndustryIdentifier(
    val type: String,
    val identifier: String
)

// Fonction helper pour convertir GoogleBookItem en Book
fun GoogleBookItem.toBook(): Book {
    val isbn = volumeInfo.industryIdentifiers?.firstOrNull { 
        it.type == "ISBN_13" || it.type == "ISBN_10" 
    }?.identifier
    
    return Book(
        id = 0,
        google_id = id,
        title = volumeInfo.title ?: "Titre inconnu",
        author = volumeInfo.authors?.joinToString(", ") ?: "Auteur inconnu",
        cover_url = volumeInfo.imageLinks?.thumbnail?.replace("http:", "https:"),
        page_count = volumeInfo.pageCount,
        genre = volumeInfo.categories?.firstOrNull(),
        description = volumeInfo.description,
        isbn = isbn,
        status = "to_read"
    )
}
