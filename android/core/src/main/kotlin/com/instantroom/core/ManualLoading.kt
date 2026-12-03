package com.instantroom.core

data class FilmStock(val format: FilmFormat, val appearance: Appearance) {
    val assetKey get() = "${format.name.lowercase()}_${appearance.name.lowercase()}"

    companion object {
        val catalog = FilmFormat.entries.flatMap { format ->
            Appearance.entries.map { FilmStock(format, it) }
        }
    }
}

enum class ManualStage {
    LOCKED, UNLOCKED, OPEN, EXTRACTING, SELECT, CARTON_CLOSED, OPENING, REVEAL,
    PARTIAL_EXTRACTION, EXTRACTED, READY_TO_INSERT, ALIGNED, PARTIAL_INSERTION,
    SEATED, CLOSING;

    val isUnboxing get() = this in CARTON_CLOSED..READY_TO_INSERT
}

data class ManualLoad(
    val operationId: String,
    val stage: ManualStage = ManualStage.LOCKED,
    val stock: FilmStock? = null
) {
    init {
        require(operationId.isNotBlank())
        require((stock != null) == (stage >= ManualStage.CARTON_CLOSED))
    }

    fun select(product: FilmStock): ManualLoad {
        check(stage == ManualStage.SELECT)
        return copy(stage = ManualStage.CARTON_CLOSED, stock = product)
    }

    fun advance(): ManualLoad {
        check(stage != ManualStage.SELECT && stage != ManualStage.CLOSING)
        return copy(stage = ManualStage.entries[stage.ordinal + 1])
    }

    fun chooseAgain(): ManualLoad {
        check(stage.isUnboxing)
        return copy(stage = ManualStage.SELECT, stock = null)
    }

    fun realign(): ManualLoad {
        check(stage == ManualStage.PARTIAL_INSERTION)
        return copy(stage = ManualStage.ALIGNED)
    }

    fun encode() = listOf(operationId, stage.name, stock?.format?.name.orEmpty(),
        stock?.appearance?.name.orEmpty()).joinToString("|")

    companion object {
        fun decode(value: String?): ManualLoad? = value?.let {
            runCatching {
                val (id, stage, format, appearance) = it.split('|')
                ManualLoad(id, ManualStage.valueOf(stage),
                    if (format.isEmpty() && appearance.isEmpty()) null
                    else FilmStock(FilmFormat.valueOf(format), Appearance.valueOf(appearance)))
            }.getOrNull()
        }
    }
}
