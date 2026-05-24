package viewmodel

// import anterior amb json:import persistencia.JsonRepository
//import per a l'api rest
import persistencia.ApiRepository
import core.Usuari
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import models.MissioDiaria

/**
 * ViewModel que gestiona l'estat de l'aplicació i actua com a intermediari
 * entre la UI i el Repository. Segueix el patró MVVM.
 * La UI no accedeix mai directament al Repository.
 *
 * @property filePath ruta del fitxer JSON on es guarden les dades
 */
class UsuariViewModel(baseUrl: String = "http://localhost:3000") {

    //anterior amb json: private val repository = JsonRepository(filePath)
    private val repository = ApiRepository(baseUrl)
    /** Usuari que ha iniciat sessió. Null si no hi ha cap sessió activa. */
    var usuariActual by mutableStateOf<Usuari?>(null)

    /** Llista de tots els usuaris del sistema. */
    var usuaris by mutableStateOf<List<Usuari>>(emptyList())

    /**
     * Crea un nou usuari i el guarda al Repository.
     *
     * @param id identificador únic de l'usuari
     * @param nom nom de l'usuari
     * @return l'usuari creat o null si hi ha hagut un error
     */
    fun crearUsuari(id: String, nom: String): Usuari? {
        val usuari = Usuari(id, nom)
        repository.save(usuari)
        usuaris = repository.findAll()
        return usuari
    }

    /**
     * Recupera tots els usuaris del Repository.
     *
     * @return llista de tots els usuaris
     */
    fun obtenirUsuaris(): List<Usuari> {
        return repository.findAll()
    }

    /**
     * Elimina un usuari del Repository pel seu ID i tanca la sessió.
     *
     * @param id identificador de l'usuari a eliminar
     */
    fun eliminarUsuari(id: String) {
        repository.delete(id)
        usuaris = repository.findAll()
        usuariActual = null
    }

    /**
     * Actualitza les dades d'un usuari al Repository i refresca l'estat de la UI.
     *
     * @param usuari usuari amb les dades actualitzades
     */
    fun actualitzarUsuari(usuari: Usuari) {
        repository.delete(usuari.id)
        repository.save(usuari)
        usuaris = repository.findAll()
        usuariActual = repository.findAll().find { it.id == usuari.id }
    }

    /**
     * Inicia sessió amb les credencials proporcionades.
     * Executa el reset de les missions diàries si ha passat un dia.
     *
     * @param id identificador de l'usuari
     * @param nom nom de l'usuari
     * @return true si s'ha iniciat sessió correctament, false si no existeix l'usuari
     */
    fun iniciarSessio(id: String, nom: String): Boolean {
        val usuari = repository.findAll().find { it.id == id && it.nom == nom }
        return if (usuari != null) {
            usuari.tasques.filterIsInstance<MissioDiaria>().forEach { it.reset() }
            usuariActual = usuari
            actualitzarUsuari(usuari)
            true
        } else {
            false
        }
    }

    /**
     * Tanca la sessió de l'usuari actual.
     */
    fun tancarSessio() {
        usuariActual = null
    }
}