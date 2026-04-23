package com.studytounlock.data.local

import androidx.room.TypeConverter
import com.studytounlock.core.model.AppBlockMode
import com.studytounlock.core.model.BlockType
import com.studytounlock.core.model.FamiliarityLevel
import com.studytounlock.core.model.QuestionType
import com.studytounlock.core.model.UnlockSessionStatus

class RoomConverters {
    @TypeConverter
    fun toBlockType(value: String): BlockType = BlockType.valueOf(value)

    @TypeConverter
    fun fromBlockType(value: BlockType): String = value.name

    @TypeConverter
    fun toAppBlockMode(value: String): AppBlockMode = AppBlockMode.valueOf(value)

    @TypeConverter
    fun fromAppBlockMode(value: AppBlockMode): String = value.name

    @TypeConverter
    fun toQuestionType(value: String): QuestionType = QuestionType.valueOf(value)

    @TypeConverter
    fun fromQuestionType(value: QuestionType): String = value.name

    @TypeConverter
    fun toFamiliarityLevel(value: String): FamiliarityLevel = FamiliarityLevel.valueOf(value)

    @TypeConverter
    fun fromFamiliarityLevel(value: FamiliarityLevel): String = value.name

    @TypeConverter
    fun toUnlockSessionStatus(value: String): UnlockSessionStatus = UnlockSessionStatus.valueOf(value)

    @TypeConverter
    fun fromUnlockSessionStatus(value: UnlockSessionStatus): String = value.name
}
