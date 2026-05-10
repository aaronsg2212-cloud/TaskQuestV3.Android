package core

import models.Tasca
import models.Estadistica
import models.IdDuplicatException
import models.EstadisticaNoExisteixException

/**
 * Representa un usuari de l'aplicació.
 * Gestiona les tasques, estadístiques, nivell i experiència del personatge.
 *
 * @property id identificador únic de l'usuari
 * @property nom nom de l'usuari
 */
class Usuari(val id: String, val nom: String) {

    /** Nivell actual del personatge. Comença a 1. */
    var nivell: Int = 1

    /** Experiència actual. S'acumula completant tasques. */
    var xp: Int = 0

    /** Llista mutable de tasques assignades a l'usuari. */
    val tasques = mutableListOf<Tasca>()

    /** Estadístiques predefinides del personatge. */
    val estadistiques: MutableList<Estadistica> = mutableListOf(
        Estadistica("força"),
        Estadistica("intel·ligencia"),
        Estadistica("creativitat"),
        Estadistica("disciplina"),
        Estadistica("salut")
    )

    /**
     * Afegeix una tasca a la llista de l'usuari.
     * Valida que l'ID no estigui duplicat i que l'estadística afectada existeixi.
     *
     * @param tasca tasca a afegir
     */
    fun afegirTasca(tasca: Tasca) {
        require(tasca.id.isNotEmpty()) { "L'ID no pot estar buit" }
        require(tasca.dificultat in 1..10) { "La dificultat ha de ser entre 1 i 10" }
        try {
            if (tasques.any { it.id == tasca.id }) {
                throw IdDuplicatException("Ja existeix una tasca amb aquest ID.")
            } else {
                tasques.add(tasca)
                assert(tasques.contains(tasca)) { "La tasca no s'ha afegit correctament" }
                println("Tasca afegida!")
            }
            if (estadistiques.none { it.nom.lowercase() == tasca.estadisticaAfectada.lowercase() }) {
                throw EstadisticaNoExisteixException("L'estadística no existeix.")
            }
        } catch (e: IdDuplicatException) {
            println(e.message)
        } catch (e: EstadisticaNoExisteixException) {
            println(e.message)
        }
    }

    /**
     * Completa una tasca pel seu ID.
     * Marca la tasca com a completada, suma XP a l'usuari i augmenta l'estadística afectada.
     *
     * @param idTasca identificador de la tasca a completar
     */
    fun completarTasca(idTasca: String) {
        val tasca = tasques.find { it.id == idTasca }
        if (tasca != null && !tasca.completada) {
            val xp = tasca.completar()
            guanyarXP(xp)
            val estadistica = estadistiques.find { it.nom == tasca.estadisticaAfectada }
            estadistica?.augmentarValor()
        } else {
            println("Tasca no trobada o ja completada.")
        }
    }

    /**
     * Elimina una tasca de la llista pel seu ID.
     *
     * @param idTasca identificador de la tasca a eliminar
     */
    fun eliminarTasca(idTasca: String) {
        val tasca = tasques.find { it.id == idTasca }
        if (tasca != null) {
            tasques.remove(tasca)
            println("Tasca eliminada.")
        } else {
            println("Tasca no trobada.")
        }
    }

    /**
     * Suma XP a l'usuari i puja de nivell si és necessari.
     * Cada nivell requereix nivell * 100 XP.
     *
     * @param quantitat quantitat d'XP a afegir
     */
    fun guanyarXP(quantitat: Int) {
        xp += quantitat
        while (xp >= nivell * 100) {
            xp -= nivell * 100
            nivell++
            println("Has pujat de nivell. Ara ets nivell $nivell!")
        }
        println("XP actual: $xp / ${nivell * 100}")
    }

    /**
     * Filtra les tasques per rang de dificultat.
     *
     * @param rang "1" per Fàcil (1-3), "2" per Mitjà (4-6), "3" per Difícil (7-10)
     */
    fun filtrarPerDificultat(rang: String) {
        val resultat = when (rang) {
            "1" -> tasques.filter { it.dificultat in 1..3 }
            "2" -> tasques.filter { it.dificultat in 4..6 }
            "3" -> tasques.filter { it.dificultat in 7..10 }
            else -> emptyList()
        }
        if (resultat.isEmpty()) {
            println("No hi ha tasques amb aquesta dificultat.")
        } else {
            resultat.forEach { println("${it.id} - ${it.titol} [Dificultat: ${it.dificultat}]") }
        }
    }
}