package tsuki.webview

import okhttp3.Headers
import tsuki.network.UserAgents

/**
 * Request captured during [tsuki.MangaLoaderContext.interceptWebViewRequests].
 *
 * @property url full request url
 * @property method HTTP method (e.g. `"GET"`, `"POST"`)
 * @property headers request headers sent by the WebView
 * @property timestamp capture time in milliseconds
 */
public data class InterceptedRequest(
	public val url: String,
	public val method: String,
	public val headers: Headers,
	public val timestamp: Long,
)

/**
 * Configuration for [tsuki.MangaLoaderContext.interceptWebViewRequests].
 *
 * @property timeout max time in milliseconds before stopping interception
 * @property maxRequests max number of matching requests to collect
 * @property urlPattern optional regex to filter requests by url, or `null` to collect all
 * @property script optional JavaScript injected into the page
 * @property blockImages block image loading in the WebView
 * @property onStart inject [script] on page start (`true`) or finish (`false`)
 * @property userAgent User-Agent for the WebView
 */
public data class InterceptionConfig(
	public val timeout: Long = 30_000L,
	public val maxRequests: Int = 100,
	public val urlPattern: Regex? = null,
	public val script: String? = null,
	public val blockImages: Boolean = false,
	public val onStart: Boolean = true,
	public val userAgent: String = UserAgents.CHROME_MOBILE,
) {
	init {
		require(timeout > 0L) { "timeout must be positive" }
		require(maxRequests > 0) { "maxRequests must be positive" }
	}
}
