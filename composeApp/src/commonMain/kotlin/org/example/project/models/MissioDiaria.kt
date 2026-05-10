package models

import java.time.LocalDate

/**
 * Representa una missió diària que es reinicia automàticament cada dia.
 * Porta un registre de les vegades que s'ha completat i la data de l'última completació.
 *
 * @param id identificador únic de la tasca
 * @param titol nom descriptiu de la tasca
 * @param dificultat nivell de dificultat de 1 a 10
 * @param estadisticaAfectada nom de l'estadística que augmenta en completar la tasca
 */
class MissioDiaria(
    id: String,
    titol: String,
    dificultat: Int,
    estadisticaAfectada: String
) : Tasca(id, titol, dificultat, estadisticaAfectada) {

    /** Nombre de vegades que s'ha completat la missió. */
    var repeticions: Int = 0

    /** Data de l'última completació. Null si mai s'ha completat. */
    var ultimaCompletacio: LocalDate? = null

    /**
     * Calcula l'XP guanyada en completar la missió diària.
     * Ofereix menys XP que una missió normal perquè es pot repetir cada dia.
     *
     * @return dificultat * 8
     */
    override fun calcularXP(): Int {
        return dificultat * 8
    }

    /**
     * Completa la missió diària, guarda la data actual i incrementa les repeticions.
     *
     * @return quantitat d'XP guanyada
     */
    override fun completar(): Int {
        ultimaCompletacio = LocalDate.now()
        repeticions++
        return super.completar()
    }

    /**
     * Reinicia la missió si ha passat un dia des de l'última completació.
     * S'executa cada vegada que l'usuari inicia sessió.
     */
    fun reset() {
        if (ultimaCompletacio != null && ultimaCompletacio != LocalDate.now()) {
            completada = false
        }
    }
}