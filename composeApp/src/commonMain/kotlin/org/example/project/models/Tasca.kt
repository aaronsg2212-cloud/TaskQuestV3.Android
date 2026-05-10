package models

import kotlinx.serialization.Serializable

/**
 * Classe base abstracta que representa una tasca o missió de l'aplicació.
 * Totes les tasques comparteixen propietats comunes com l'ID, títol, dificultat i estat.
 *
 * @property id identificador únic de la tasca
 * @property titol nom descriptiu de la tasca
 * @property dificultat nivell de dificultat de 1 a 10
 * @property estadisticaAfectada nom de l'estadística que augmenta en completar la tasca
 */
@Serializable
abstract class Tasca(
    val id: String,
    val titol: String,
    val dificultat: Int,
    val estadisticaAfectada: String
) {
    /** Indica si la tasca ha estat completada. */
    var completada: Boolean = false

    /**
     * Marca la tasca com a completada i calcula l'XP guanyada.
     * És open per permetre que les subclasses puguin sobreescriure-la.
     *
     * @return quantitat d'XP guanyada en completar la tasca
     */
    open fun completar(): Int {
        completada = true
        println("Tasca completada. Felicitats! Bon treball.")
        return calcularXP()
    }

    /**
     * Calcula l'experiència guanyada en completar la tasca.
     * Cada subclasse implementa el seu propi càlcul.
     *
     * @return quantitat d'XP calculada
     */
    abstract fun calcularXP(): Int

    companion object {
        /**
         * Crea una tasca del tipus especificat.
         *
         * @param tipus "1" per MissioNormal, "2" per MissioDiaria, "3" per MissioEspecial
         * @param id identificador únic
         * @param titol nom de la tasca
         * @param dificultat nivell de dificultat de 1 a 10
         * @param estadistica nom de l'estadística afectada
         * @return la tasca creada o null si el tipus no és vàlid
         */
        fun crear(tipus: String, id: String, titol: String, dificultat: Int, estadistica: String): Tasca? {
            return when (tipus) {
                "1" -> MissioNormal(id, titol, dificultat, estadistica)
                "2" -> MissioDiaria(id, titol, dificultat, estadistica)
                "3" -> MissioEspecial(id, titol, dificultat, estadistica)
                else -> null
            }
        }
    }
}