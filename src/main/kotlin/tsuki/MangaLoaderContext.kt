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
import tsuki.webview.WebViewSession
import tsuki.webview.WebViewSessionConfig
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
	 * Run [block] with a WebView of its own, which is closed when [block] ends, fails or is cancelled.
	 *
	 * Example:
	 * ```kotlin
	 * val token = context.withWebView {
	 *     loadHtml("https://example.com/")
	 *     evaluateJs("fetch('/token').then(r => r.text()).then(t => { window.token = t })")
	 *     awaitJs("window.token")
	 * }
	 * ```
	 * @throws java.net.SocketTimeoutException if [block] takes longer than [WebViewSessionConfig.timeout]
	 * @throws UnsupportedOperationException if the app has no support for it
	 */
	public open suspend fun <T> withWebView(
		config: WebViewSessionConfig = WebViewSessionConfig(),
		block: suspend WebViewSession.() -> T,
	): T = throw UnsupportedOperationException("WebView sessions are not supported")
}
