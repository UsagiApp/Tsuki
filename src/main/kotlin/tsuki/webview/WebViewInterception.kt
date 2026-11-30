package tsuki.webview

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
	public val headers: Map<String, String>,
	public val timestamp: Long,
)

/**
 * Configuration for [tsuki.MangaLoaderContext.interceptWebViewRequests].
 *
 * @property timeoutMs max time in milliseconds before stopping interception
 * @property maxRequests max number of matching requests to collect
 * @property urlPattern optional regex to filter requests by url, or `null` to collect all
 * @property pageScript optional JavaScript injected into the page
 * @property blockImages block image loading in the WebView
 * @property injectOnStart inject [pageScript] on page start (`true`) or finish (`false`)
 * @property userAgent optional custom User-Agent for the WebView
 */
public data class InterceptionConfig(
	public val timeoutMs: Long = 30_000L,
	public val maxRequests: Int = 100,
	public val urlPattern: Regex? = null,
	public val pageScript: String? = null,
	public val blockImages: Boolean = false,
	public val injectOnStart: Boolean = true,
	public val userAgent: String? = null,
) {
	init {
		require(timeoutMs > 0L) { "timeoutMs must be positive" }
		require(maxRequests > 0) { "maxRequests must be positive" }
	}
}
