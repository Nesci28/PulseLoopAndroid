package com.pulseloop.ring

/**
 * The Da Rings B11 bracelet, maintained in the Nesci28/PulseLoopAndroid fork.
 *
 * The B11 speaks the same `fdda` CRP protocol as the Colmi R11, but its firmware family
 * (`MOY-I3W3-*`) behaves differently. It keeps 48 half-hour step counts per local day, and it
 * computes sleep with GoMore. Every B11-only wire behavior checks [isB11], so the Colmi R11 and the
 * R100 keep the upstream CRP behavior.
 */
object DaRingsB11 {
    const val MODEL_ID = "da-rings-b11"

    fun isB11(modelId: String?): Boolean = modelId == MODEL_ID
}
