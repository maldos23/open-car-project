package org.opencarproject.launcher.core.pure

/** What the island's resting bubble shows: an ongoing call, the route being guided, the music playing or the last notification. */
enum class IslandIndicator { CALL, ROUTE, MEDIA, NOTIFICATION }

/**
 * Picks the island's resting bubble: an ongoing call first, then the route being guided, then the
 * music playing, then the newest notification. Ids are those of the candidates; the ones the user
 * swiped away are skipped so the next in line shows instead.
 */
object IslandResting {

    fun pick(
        callId: String?,
        routeId: String?,
        playingMediaId: String?,
        newestNotificationId: String?,
        swipedAwayIds: Set<String>,
    ): IslandIndicator? =
        listOf(
            IslandIndicator.CALL to callId,
            IslandIndicator.ROUTE to routeId,
            IslandIndicator.MEDIA to playingMediaId,
            IslandIndicator.NOTIFICATION to newestNotificationId,
        ).firstOrNull { (_, id) -> id != null && id !in swipedAwayIds }?.first
}
