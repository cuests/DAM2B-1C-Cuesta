package cat.institut.dam.contactes

import android.net.Uri

object ContactesRepository {

    private val contactes = mutableListOf<Contacte>()
    private val favorits = mutableSetOf<Int>()
    private val fotos = mutableMapOf<Int, Uri>()

    val llista: List<Contacte>
        get() = contactes

    fun actualitza(novs: List<Contacte>) {
        contactes.clear()
        contactes.addAll(novs)
    }

    fun contacte(id: Int): Contacte? {
        return contactes.firstOrNull { it.id == id }
    }

    fun esFavorit(id: Int): Boolean {
        return favorits.contains(id)
    }

    fun alternaFavorit(id: Int) {
        if (favorits.contains(id)) {
            favorits.remove(id)
        } else {
            favorits.add(id)
        }
    }

    // si el texto esta vacio se devuelven todos
    fun cerca(texte: String): List<Contacte> {
        if (texte.isEmpty()) return contactes
        return contactes.filter { contacte ->
            contacte.nom.contains(texte, ignoreCase = true) ||
                contacte.ciutat.contains(texte, ignoreCase = true) ||
                contacte.email.contains(texte, ignoreCase = true)
        }
    }

    fun desaFoto(id: Int, uri: Uri) {
        fotos[id] = uri
    }

    fun foto(id: Int): Uri? {
        return fotos[id]
    }
}
