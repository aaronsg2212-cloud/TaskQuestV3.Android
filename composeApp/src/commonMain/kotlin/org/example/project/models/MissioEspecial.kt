package models

/**
 * Representa una missió especial o repte de llarga durada.
 * Ofereix una recompensa d'XP superior a les missions normals.
 *
 * @param id identificador únic de la tasca
 * @param titol nom descriptiu de la tasca
 * @param dificultat nivell de dificultat de 1 a 10
 * @param estadisticaAfectada nom de l'estadística que augmenta en completar la tasca
 */
class MissioEspecial(
    id: String,
    titol: String,
    dificultat: Int,
    estadisticaAfectada: String
) : Tasca(id, titol, dificultat, estadisticaAfectada) {

    /**
     * Recompensa addicional d'XP calculada a partir de la dificultat.
     * El programa controla aquest valor per evitar que l'usuari el manipuli.
     */
    val recompensaXP: Int = dificultat * 50

    /**
     * Calcula l'XP guanyada en completar la missió especial.
     * Inclou un bonus addicional respecte a les missions normals.
     *
     * @return dificultat * 20 + recompensaXP
     */
    override fun calcularXP(): Int {
        return dificultat * 20 + recompensaXP
    }
}