package models

/**
 * Representa una tasca normal que es completa una sola vegada.
 * L'XP guanyada es calcula multiplicant la dificultat per 10.
 *
 * @param id identificador únic de la tasca
 * @param titol nom descriptiu de la tasca
 * @param dificultat nivell de dificultat de 1 a 10
 * @param estadisticaAfectada nom de l'estadística que augmenta en completar la tasca
 */
class MissioNormal(
    id: String,
    titol: String,
    dificultat: Int,
    estadisticaAfectada: String
) : Tasca(id, titol, dificultat, estadisticaAfectada) {

    /**
     * Calcula l'XP guanyada en completar la missió normal.
     *
     * @return dificultat * 10
     */
    override fun calcularXP(): Int {
        return dificultat * 10
    }
}