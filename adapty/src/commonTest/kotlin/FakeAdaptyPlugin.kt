import com.adapty.kmp.internal.plugin.AdaptyPlugin
import com.adapty.kmp.internal.plugin.constants.AdaptyPluginMethod
import com.adapty.kmp.internal.utils.jsonInstance
import com.adapty.kmp.models.AdaptyError
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject

internal class FakeAdaptyPlugin : AdaptyPlugin {

    var capturedRequestJsonString: String? = null
    var capturedRequestMethodName: String? = null
    private var responseJsonString: String? = null

    val capturedRequestJson: JsonObject
        get() = jsonInstance.parseToJsonElement(capturedRequestJsonString ?: "{}").jsonObject

    override fun initialize() {}

    override fun executePlatformSpecific(
        method: String,
        data: String,
        onResult: (String?) -> Unit
    ) {
        println("contract-request $method ${jsonInstance.parseToJsonElement(data)}")
        capturedRequestJsonString = data
        capturedRequestMethodName = method
        responseJsonString?.let {
            // Some tests answer with text that is not JSON.
            runCatching { println("contract-response $method ${jsonInstance.parseToJsonElement(it)}") }
        }
        onResult(responseJsonString)
    }

    fun simulateSuccessResponseForMethod(method: AdaptyPluginMethod, successData: Any) {
        responseJsonString =
            AdaptyPluginResponseTemplate.getJsonString(method = method, successData = successData)
    }

    fun simulateSuccessResponse() {
        responseJsonString = AdaptyPluginResponseTemplate.genericSuccessResponse()
    }

    fun simulateErrorResponse(error: AdaptyError) {
        responseJsonString = AdaptyPluginResponseTemplate.errorResponse(error)
    }

    fun simulateRawResponse(json: String) {
        responseJsonString = json
    }
}