package persistencia

import core.Usuari
import models.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.http.*
import kotlinx.serialization.json.*
import java.time.LocalDate

/**
 * Implementació del Repository que obté les dades des d'una API REST.
 * Substitueix JsonRepository en el commit 9.
 * La UI no coneix aquesta classe; només hi accedeix a través del ViewModel.
 *
 * @property baseUrl URL base del servidor Express
 */
class ApiRepository(
    private val baseUrl: String = "http://localhost:3000"
) : Repository<Usuari> {

    /**
     * Client HTTP de Ktor configurat amb serialització JSON.
     */
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    /**
     * Guarda un usuari enviant-lo a l'API via POST.
     *
     * @param item usuari a guardar
     */
    override fun save(item: Usuari) {
        kotlinx.coroutines.runBlocking {
            try {
                client.post("$baseUrl/usuaris") {
                    contentType(ContentType.Application.Json)
                    setBody(usuariToJson(item))
                }
            } catch (e: Exception) {
                println("Error al guardar usuari: ${e.message}")
            }
        }
    }

    /**
     * Recupera tots els usuaris des de l'API via GET.
     *
     * @return llista de tots els usuaris o llista buida si hi ha error
     */
    override fun findAll(): List<Usuari> {
        return kotlinx.coroutines.runBlocking {
            try {
                val jsonArray = client.get("$baseUrl/usuaris").body<JsonArray>()
                jsonArray.map { jsonToUsuari(it.jsonObject) }
            } catch (e: Exception) {
                println("Error al obtenir usuaris: ${e.message}")
                emptyList()
            }
        }
    }

    /**
     * Elimina un usuari de l'API via DELETE pel seu ID.
     *
     * @param id identificador de l'usuari a eliminar
     */
    override fun delete(id: String) {
        kotlinx.coroutines.runBlocking {
            try {
                client.delete("$baseUrl/usuaris/$id")
            } catch (e: Exception) {
                println("Error al eliminar usuari: ${e.message}")
            }
        }
    }

    // ── Conversions JSON ↔ Kotlin ─────────────────────────────────

    /**
     * Converteix un objecte Usuari a JsonObject per enviar a l'API.
     */
    private fun usuariToJson(u: Usuari): JsonObject = buildJsonObject {
        put("id", u.id)
        put("nom", u.nom)
        put("nivell", u.nivell)
        put("xp", u.xp)
        putJsonArray("tasques") { u.tasques.forEach { add(tascaToJson(it)) } }
        putJsonArray("estadistiques") {
            u.estadistiques.forEach { e ->
                add(buildJsonObject {
                    put("nom", e.nom)
                    put("valor", e.valor)
                })
            }
        }
    }

    /**
     * Converteix una Tasca a JsonObject, afegint el camp "tipus".
     */
    private fun tascaToJson(t: Tasca): JsonObject = buildJsonObject {
        put("id", t.id)
        put("titol", t.titol)
        put("dificultat", t.dificultat)
        put("estadisticaAfectada", t.estadisticaAfectada)
        put("completada", t.completada)
        put("tipus", t::class.simpleName)
        when (t) {
            is MissioDiaria -> {
                put("repeticions", t.repeticions)
                put("ultimaCompletacio", t.ultimaCompletacio?.toString())
            }
            is MissioEspecial -> put("recompensaXP", t.recompensaXP)
            else -> {}
        }
    }

    /**
     * Converteix un JsonObject rebut de l'API a un objecte Usuari.
     */
    private fun jsonToUsuari(json: JsonObject): Usuari {
        val usuari = Usuari(
            id  = json["id"]!!.jsonPrimitive.content,
            nom = json["nom"]!!.jsonPrimitive.content
        )
        usuari.nivell = json["nivell"]?.jsonPrimitive?.int ?: 1
        usuari.xp     = json["xp"]?.jsonPrimitive?.int ?: 0

        json["tasques"]?.jsonArray?.forEach { t ->
            val tasca = jsonToTasca(t.jsonObject)
            if (tasca != null) usuari.tasques.add(tasca)
        }
        json["estadistiques"]?.jsonArray?.forEach { e ->
            val obj   = e.jsonObject
            val nom   = obj["nom"]!!.jsonPrimitive.content
            val valor = obj["valor"]?.jsonPrimitive?.int ?: 0
            usuari.estadistiques.find { it.nom == nom }?.valor = valor
        }
        return usuari
    }

    /**
     * Converteix un JsonObject a la subclasse correcta de Tasca.
     */
    private fun jsonToTasca(json: JsonObject): Tasca? {
        val id       = json["id"]!!.jsonPrimitive.content
        val titol    = json["titol"]!!.jsonPrimitive.content
        val dif      = json["dificultat"]!!.jsonPrimitive.int
        val estat    = json["estadisticaAfectada"]!!.jsonPrimitive.content
        val completada = json["completada"]?.jsonPrimitive?.boolean ?: false
        val tipus    = json["tipus"]?.jsonPrimitive?.content

        val tasca: Tasca? = when (tipus) {
            "MissioNormal"  -> MissioNormal(id, titol, dif, estat)
            "MissioDiaria"  -> MissioDiaria(id, titol, dif, estat).also { m ->
                m.repeticions = json["repeticions"]?.jsonPrimitive?.int ?: 0
                val data = json["ultimaCompletacio"]?.jsonPrimitive?.contentOrNull
                m.ultimaCompletacio = if (data != null) LocalDate.parse(data) else null
            }
            "MissioEspecial" -> MissioEspecial(id, titol, dif, estat)
            else -> null
        }
        tasca?.completada = completada
        return tasca
    }
}