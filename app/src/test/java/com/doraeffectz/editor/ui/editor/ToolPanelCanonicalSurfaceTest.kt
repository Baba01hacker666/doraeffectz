package com.doraeffectz.editor.ui.editor

import org.junit.Assert.assertEquals
import org.junit.Test

class ToolPanelCanonicalSurfaceTest {

    @Test
    fun editMenuStartsWithTheCanonicalFourTools() {
        assertEquals(
            listOf("split", "trim", "duplicate", "speed"),
            editActionIds().take(4),
        )
    }

    @Test
    fun projectEditMenuStaysOnTheCanonicalFourTools() {
        assertEquals(
            listOf("split", "trim", "duplicate", "speed"),
            projectEditActionIds(),
        )
    }

    @Test
    fun fxMenuSurfacesGradeTransitionsKeyframesAndEffects() {
        assertEquals(
            setOf("color_grade", "transition", "keyframes", "effects"),
            effectsActionIds(),
        )
    }
}
