package victoria.bakhaeva.pathfindermarket.data.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.JsonTransformingSerializer
import kotlinx.serialization.json.intOrNull
import victoria.bakhaeva.pathfindermarket.domain.model.EncumbranceAlias
import victoria.bakhaeva.pathfindermarket.domain.model.ProficientAlias
import victoria.bakhaeva.pathfindermarket.domain.model.RangeAlias

internal abstract class AliasSerializer<T : Any>(serializer: KSerializer<T>) :
    JsonTransformingSerializer<T>(serializer) {
    override fun transformDeserialize(element: JsonElement): JsonElement =
        (element as? JsonObject)?.get("alias") ?: element
}

internal object EncumbranceAliasSerializer : AliasSerializer<EncumbranceAlias>(EncumbranceAlias.serializer())
internal object ProficientAliasSerializer : AliasSerializer<ProficientAlias>(ProficientAlias.serializer())
internal object RangeAliasSerializer : AliasSerializer<RangeAlias>(RangeAlias.serializer())

internal object CapacitySerializer : JsonTransformingSerializer<String>(String.serializer()) {
    override fun transformDeserialize(element: JsonElement): JsonElement =
        if (element is JsonPrimitive && element.intOrNull != null) JsonPrimitive(element.content) else element
}
