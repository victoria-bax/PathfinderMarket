package victoria.bakhaeva.pathfindermarket.ui

import androidx.navigation.NavController
import androidx.navigation.NavOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer

inline fun <reified T> NavController.navigateForResult(
    route: Any,
    resultKey: String,
    externalScope: CoroutineScope,
    navOptions: NavOptions? = null,
    crossinline onResult: (T) -> Unit,
) {
    val callerEntry = currentBackStackEntry
    navigate(route = route, navOptions = navOptions)
    callerEntry?.let { entry ->
        entry.savedStateHandle[resultKey] = null
        externalScope.launch {
            entry.savedStateHandle
                .getStateFlow<String?>(resultKey, null)
                .drop(1) // skip the null we just set
                .first()
                ?.let { Json.decodeFromString<T>(it) }
                ?.let(onResult)
        }
    }
}

inline fun <reified T> NavController.navigateUp(
    result: T,
    key: String,
) {
    previousBackStackEntry?.savedStateHandle?.set(key, Json.encodeToString(serializer<T>(), result))
    navigateUp()
}
