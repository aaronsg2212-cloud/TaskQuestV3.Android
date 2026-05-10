package persistencia

import com.google.gson.*
import com.google.gson.reflect.TypeToken
import com.google.gson.GsonBuilder
import java.io.File
import java.lang.reflect.Type
import java.time.LocalDate
import core.Usuari
import models.Tasca

/**
 * Implementació del Repository que utilitza fitxers JSON per persistir les dades.
 * S'ha optat per una implementació específica per a Usuari en lloc de genèrica
 * per poder accedir directament a usuari.id en el mètode delete().
 * La genericitat de Repository<T> es manté a nivell d'interfície.
 *
 * @property fileName nom del fitxer JSON on es guarden les dades
 */
class JsonRepository(
    private val fileName: String
) : Repository<Usuari> {

    /**
     * Instància de Gson configurada amb:
     * - Format llegible (pretty printing)
     * - TascaAdapter per gestionar la jerarquia d'herència de Tasca
     * - Adaptador per serialitzar/deserialitzar LocalDate
     */
    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .registerTypeAdapter(Tasca::class.java, TascaAdapter())
        .registerTypeAdapter(LocalDate::class.java, object : JsonSerializer<LocalDate>, JsonDeserializer<LocalDate> {
            override fun serialize(src: LocalDate, typeOfSrc: Type, context: JsonSerializationContext): JsonElement {
                return JsonPrimitive(src.toString())
            }
            override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): LocalDate {
                return LocalDate.parse(json.asString)
            }
        })
        .create()

    private val file = File(fileName)

    /**
     * Guarda un usuari al fitxer JSON.
     * Llegeix la llista actual, afegeix el nou usuari i escriu tot al fitxer.
     *
     * @param item usuari a guardar
     */
    override fun save(item: Usuari) {
        try {
            val llista = findAll().toMutableList()
            llista.add(item)
            val json = gson.toJson(llista)
            file.writeText(json)
        } catch (e: Exception) {
            println("Error al guardar el fitxer: ${e.message}")
        }
    }

    /**
     * Recupera tots els usuaris del fitxer JSON.
     * TypeToken indica a Gson quin tipus de llista ha d'esperar.
     *
     * @return llista de tots els usuaris o llista buida si hi ha un error
     */
    override fun findAll(): List<Usuari> {
        return try {
            if (!file.exists()) return emptyList()
            val json = file.readText()
            val type = object : TypeToken<List<Usuari>>() {}.type
            gson.fromJson(json, type)
        } catch (e: Exception) {
            println("Error al llegir el fitxer: ${e.message}")
            emptyList()
        }
    }

    /**
     * Elimina un usuari del fitxer JSON pel seu ID.
     *
     * @param id identificador de l'usuari a eliminar
     */
    override fun delete(id: String) {
        try {
            val llista = findAll().toMutableList()
            llista.removeIf { it.id == id }
            val json = gson.toJson(llista)
            file.writeText(json)
        } catch (e: Exception) {
            println("Error al eliminar l'usuari: ${e.message}")
        }
    }
}