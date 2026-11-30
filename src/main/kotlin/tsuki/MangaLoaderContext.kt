package tsuki

import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Response
import tsuki.bitmap.Bitmap
import tsuki.config.MangaSourceConfig
import tsuki.model.MangaSource
import tsuki.util.LinkResolver
import tsuki.webview.InterceptedRequest
import tsuki.webview.InterceptionConfig
import java.util.*

public abstract class MangaLoaderContext {

	public abstract val httpClient: OkHttpClient

	public abstract val cookieJar: CookieJar

	public abstract fun newParserInstance(source: MangaSource): MangaParser

	public abstract fun getParserSources(): List<MangaSource>

	public fun newLinkResolver(link: HttpUrl): LinkResolver = LinkResolver(link, context = this)

	public fun newLinkResolver(link: String): LinkResolver = newLinkResolver(link.toHttpUrl())

	public open fun encodeBase64(data: ByteArray): String = Base64.getEncoder().encodeToString(data)

	public open fun decodeBase64(data: String): ByteArray = Base64.getDecoder().decode(data)

	public open fun getPreferredLocales(): List<Locale> = listOf(Locale.getDefault())

	/**
	 * Execute JavaScript code and return result
	 * @param script JavaScript source code
	 * @return execution result as string, may be null
	 */
	@Deprecated("Provide a base url")
	public abstract suspend fun evaluateJs(script: String): String?

	/**
	 * Execute JavaScript code and return result
	 * @param script JavaScript source code
	 * @param baseUrl url of page script will be executed in context of
	 * @return execution result as string, may be null
	 */
	public abstract suspend fun evaluateJs(baseUrl: String, script: String): String?

	/**
	 * Open [url] in browser for some external action (e.g. captcha solving or non cookie-based authorization)
	 */
	public open fun requestBrowserAction(parser: MangaParser, url: String): Nothing {
		throw UnsupportedOperationException("Browser is not available")
	}

	public abstract fun getConfig(source: MangaSource): MangaSourceConfig

	public abstract fun getDefaultUserAgent(): String

	/**
	 * Helper function to be used in an interceptor
	 * to descramble images
	 * @param response Image response
	 * @param redraw lambda function to implement descrambling logic
	 */
	public abstract fun redrawImageResponse(
		response: Response,
		redraw: (image: Bitmap) -> Bitmap,
	): Response

	/**
	 * create a new empty Bitmap with given dimensions
	 */
	public abstract fun createBitmap(
		width: Int,
		height: Int,
	): Bitmap

	/**
	 * Load [url] in a WebView and collect requests matching [config]
	 *
	 * @param url page url to load
	 * @param config interception options (timeout, request limit, url filter, optional script)
	 * @return captured requests in order
	 *
	 * ### Example Usage:
	 * ```kotlin
	 * val requests = context.interceptWebViewRequests(
	 *     url = "https://example.com/chapter-1",
	 *     config = InterceptionConfig(
	 *         urlPattern = Regex("""https://api\.example\.com/chapters/\d+/pages"""),
	 *         timeoutMs = 15_000L,
	 *         maxRequests = 1,
	 *         blockImages = true,
	 *     ),
	 * )
	 * val apiRequest = requests.firstOrNull()
	 * ```
	 *
	 * With [InterceptionConfig.pageScript] to pass data back via a matched URL:
	 * ```kotlin
	 * val requests = context.interceptWebViewRequests(
	 *     url = "https://example.com/chapter-1",
	 *     config = InterceptionConfig(
	 *         urlPattern = Regex("""^https://intercept\.local/result#data="""),
	 *         pageScript = """
	 *             const origParse = JSON.parse;
	 *             JSON.parse = function(text) {
	 *                 const data = origParse.apply(this, arguments);
	 *                 if (data && data.pages) {
	 *                     window.location.href = 'https://intercept.local/result#data=' + encodeURIComponent(text);
	 *                 }
	 *                 return data;
	 *             };
	 *         """.trimIndent(),
	 *         maxRequests = 1,
	 *         blockImages = true,
	 *         injectOnStart = true,
	 *     ),
	 * )
	 * val encoded = requests.firstOrNull()?.url?.substringAfter("#data=", "")
	 * ```
	 */
	public open suspend fun interceptWebViewRequests(
		url: String,
		config: InterceptionConfig = InterceptionConfig(),
	): List<InterceptedRequest> = emptyList()
}
