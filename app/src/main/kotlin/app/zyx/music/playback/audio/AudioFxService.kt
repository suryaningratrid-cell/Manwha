/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * Mochy-Music (2026) | Original work by © Mochy
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.playback.audio

import app.zyx.music.audiodsp.AudioFxConfigProvider
import app.zyx.music.audiodsp.EightDParams
import app.zyx.music.audiodsp.LoudnessParams
import app.zyx.music.audiodsp.ReverbParams
import app.zyx.music.audiodsp.SpatialParams
import app.zyx.music.audiodsp.StageParams
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioFxService @Inject constructor() : AudioFxConfigProvider {
    @Volatile
    override var reverb: ReverbParams = ReverbParams()

    @Volatile
    override var loudness: LoudnessParams = LoudnessParams()

    @Volatile
    override var spatial: SpatialParams = SpatialParams()

    @Volatile
    override var eightD: EightDParams = EightDParams()

    @Volatile
    override var stage: StageParams = StageParams.Off

    override val stageLevels: FloatArray = FloatArray(6)

    @Volatile
    override var loudnessReductionDb: Float = 0f
}
