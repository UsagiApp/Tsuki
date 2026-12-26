package tsuki.webview

import kotlinx.coroutines.delay
import okhttp3.Headers

/**
 * A WebView that belongs to one [tsuki.MangaLoaderContext.withWebView] call.
 *
 * The page stays open between calls, so a script can start something and a later call can read its result.
 * The session is closed when the block ends, and can't be used after that.
 */
public abstract class WebViewSession {

	/**
	 * Requests the WebView has made so far, oldest first. Only the most recent ones are kept.
	 */
	public abstract val requests: List<WebViewRequest>

	/**
	 * Open [url] and wait until it has loaded. Only http and https are supported.
	 * @param headers extra headers for the page itself, not for what it loads
	 * @throws java.io.IOException if the page can't be loaded. An error page (4xx, 5xx) counts as loaded
	 */
	public abstract suspend fun loadUrl(url: String, headers: Headers? = null)

	/**
	 * Open [html] as if it came from [baseUrl], without requesting [baseUrl] itself.
	 * With the default empty page, scripts run on the site's origin but none of the site's own code does
	 */
	public abstract suspend fun loadHtml(baseUrl: String, html: String = " ")

	/**
	 * Run [script] in the current page.
	 * @return a string as is, any other value as JSON, or `null` for `null` and `undefined`.
	 * Promises are not awaited, use [awaitJs] for asynchronous code
	 */
	public abstract suspend fun evaluateJs(script: String): String?

	/**
	 * Wait for a request with a url that contains a match of [urlPattern].
	 * Returns at once if there is one in [requests] already
	 */
	public abstract suspend fun awaitRequest(urlPattern: Regex): WebViewRequest

	/**
	 * Run [script] every [interval] milliseconds until it returns something other than `null` or an empty string
	 */
	public suspend fun awaitJs(script: String, interval: Long = 100L): String {
		require(interval > 0L) { "interval must be positive" }
		while (true) {
			evaluateJs(script)?.takeIf { it.isNotEmpty() }?.let { return it }
			delay(interval)
		}
	}
}

/**
 * Request made by the WebView of a [WebViewSession].
 *
 * @property url full request url
 * @property method HTTP method (e.g. `"GET"`, `"POST"`)
 * @property headers request headers known to the WebView, cookies are not among them
 */
public data class WebViewRequest(
	public val url: String,
	public val method: String,
	public val headers: Headers,
)

/**
 * Configuration for [tsuki.MangaLoaderContext.withWebView].
 *
 * @property timeout max time in milliseconds for the whole session. The app may use a lower limit
 * @property userAgent User-Agent for the WebView, or `null` for its default one
 * @property blockImages don't load images
 * @property startScript JavaScript to run in every page before the page's own scripts
 */
public data class WebViewSessionConfig(
	public val timeout: Long = 30_000L,
	public val userAgent: String? = null,
	public val blockImages: Boolean = false,
	public val startScript: String? = null,
) {
	init {
		require(timeout > 0L) { "timeout must be positive" }
	}
}
