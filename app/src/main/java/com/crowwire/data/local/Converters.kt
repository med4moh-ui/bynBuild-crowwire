package com.crowwire.data.local

import androidx.room.TypeConverter
import com.crowwire.data.local.entity.ActionType
import com.crowwire.data.local.entity.Align
import com.crowwire.data.local.entity.ComponentType
import com.crowwire.data.local.entity.MotionPreset

class Converters {
    @TypeConverter fun fromComponentType(value: ComponentType): String = value.name
    @TypeConverter fun toComponentType(value: String): ComponentType = ComponentType.valueOf(value)
    @TypeConverter fun fromAlign(value: Align): String = value.name
    @TypeConverter fun toAlign(value: String): Align = Align.valueOf(value)
    @TypeConverter fun fromMotion(value: MotionPreset): String = value.name
    @TypeConverter fun toMotion(value: String): MotionPreset = MotionPreset.valueOf(value)
    @TypeConverter fun fromAction(value: ActionType): String = value.name
    @TypeConverter fun toAction(value: String): ActionType = ActionType.valueOf(value)
}
