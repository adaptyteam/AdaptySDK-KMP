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
    private var responseMatchesContract = true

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
        responseJsonString?.takeIf { responseMatchesContract }
            ?.let { println("contract-response $method ${jsonInstance.parseToJsonElement(it)}") }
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

    /** Pass [matchesContract] = false for a response that breaks cross_platform.yaml on purpose. */
    fun simulateRawResponse(json: String, matchesContract: Boolean = true) {
        responseJsonString = json
        responseMatchesContract = matchesContract
    }
}