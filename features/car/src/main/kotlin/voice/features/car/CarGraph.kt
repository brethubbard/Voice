package voice.features.car

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import voice.core.common.rootGraphAs
import voice.core.playback.PlayerController

@ContributesTo(AppScope::class)
interface CarGraph {
  val playerController: PlayerController
  val carPlayback: CarPlayback
  val carContent: CarContent
}

internal val carGraph: CarGraph
  get() = rootGraphAs()
