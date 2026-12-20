@file:Suppress("RedundantVisibilityModifier")

package tsuki

import tsuki.model.Manga

public interface MangaParserAuthProvider {

	/**
	 * URL for authentication web page, if applicable.
	 * May be null if auth is handled differently.
	 */
	public val authUrl: String

	/**
	 * Check if user is authorized.
	 * Backward-compatible suspend function version.
	 */
	public suspend fun isAuthorized(): Boolean

	/**
	 * Get username of authorized user.
	 * Backward-compatible for parsers that implemented this.
	 */
	public suspend fun getUsername(): String? = null

	/**
	 * Get history list of authorized user.
	 * Backward-compatible for parsers that implemented this.
	 */
	public suspend fun getHistoryList(page: Int = 1): List<Manga> = emptyList()

	/**
	 * Get favourites list of authorized user.
	 * Backward-compatible for parsers that implemented this.
	 */
	public suspend fun getFavouritesList(page: Int = 1): List<Manga> = emptyList()
}
