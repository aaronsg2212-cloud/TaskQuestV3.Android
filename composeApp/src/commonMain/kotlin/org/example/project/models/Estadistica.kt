package models

/**
 * Representa una estadística del progrés del personatge de l'usuari.
 * Augmenta el seu valor cada vegada que es completa una tasca que l'afecta.
 *
 * @property nom nom de l'estadística (ex: Força, Intel·ligència)
 * @property valor valor actual de l'estadística
 */
class Estadistica(val nom: String) {

    var valor: Int = 0

    /**
     * Augmenta el valor de l'estadística en 1.
     * Millora futura: augmentar el nivell cada X tasques completades.
     */
    fun augmentarValor() {
        valor++
    }
}