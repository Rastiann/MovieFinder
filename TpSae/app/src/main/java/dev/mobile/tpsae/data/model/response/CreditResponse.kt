package dev.mobile.tpsae.data.model.response

import dev.mobile.tpsae.data.model.CastMember
import dev.mobile.tpsae.data.model.CrewMember
import kotlinx.serialization.Serializable

@Serializable
data class CreditResponse(
    val crew: List<CrewMember>,
    val cast: List<CastMember>
)