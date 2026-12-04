package com.adapty.kmp.internal.plugin.response

import com.adapty.kmp.models.AdaptyUIDialogActionType

/** A dialog action this SDK version doesn't know reads as [AdaptyUIDialogActionType.PRIMARY]. */
internal fun String.asAdaptyUIDialogActionType(): AdaptyUIDialogActionType {
    return when (this) {
        "secondary" -> AdaptyUIDialogActionType.SECONDARY
        else -> AdaptyUIDialogActionType.PRIMARY
    }
}
