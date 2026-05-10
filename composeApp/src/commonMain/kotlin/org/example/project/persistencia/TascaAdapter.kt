package persistencia

import com.google.gson.*
import models.*
import java.lang.reflect.Type

/**
 * Adaptador personalitzat de Gson per gestionar la jerarquia d'herència de Tasca.
 * Gson no sap com serialitzar/deserialitzar classes abstractes per defecte.
 */
class TascaAdapter : JsonDeserializer<Tasca>, JsonSerializer<Tasca> {

    /**
     * Serialitza una Tasca a JSON afegint el camp "tipus" per identificar la subclasse.
     *
     * @param src tasca a serialitzar
     * @param typeOfSrc tipus de la tasca
     * @param context context de serialització de Gson
     * @return objecte JSON amb el camp "tipus" afegit
     */
    override fun serialize(src: Tasca, typeOfSrc: Type, context: JsonSerializationContext): JsonElement {
        val jsonObject = context.serialize(src).asJsonObject
        jsonObject.addProperty("tipus", src::class.simpleName)
        return jsonObject
    }

    /**
     * Deserialitza un objecte JSON a la subclasse correcta de Tasca.
     * Llegeix el camp "tipus" per saber quina subclasse crear.
     *
     * @param json element JSON a deserialitzar
     * @param typeOfT tipus esperat
     * @param context context de deserialització de Gson
     * @return instància de MissioNormal, MissioDiaria o MissioEspecial
     * @throws JsonParseException si el tipus no és reconegut
     */
    override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): Tasca {
        val jsonObject = json.asJsonObject
        val tipus = jsonObject.get("tipus").asString
        return when (tipus) {
            "MissioNormal" -> context.deserialize(json, MissioNormal::class.java)
            "MissioDiaria" -> context.deserialize(json, MissioDiaria::class.java)
            "MissioEspecial" -> context.deserialize(json, MissioEspecial::class.java)
            else -> throw JsonParseException("Tipus desconegut: $tipus")
        }
    }
}