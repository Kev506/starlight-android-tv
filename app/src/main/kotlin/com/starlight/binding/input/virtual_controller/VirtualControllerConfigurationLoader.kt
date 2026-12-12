package com.starlight.binding.input.virtual_controller

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.starlight.binding.input.virtual_controller.DigitalButton.DigitalButtonListener
import com.starlight.preferences.DataStoreConfiguration
import com.starlight.utils.Constants.A
import com.starlight.utils.Constants.ANALOG_L_BASE_X
import com.starlight.utils.Constants.ANALOG_L_BASE_Y
import com.starlight.utils.Constants.ANALOG_R_BASE_X
import com.starlight.utils.Constants.ANALOG_R_BASE_Y
import com.starlight.utils.Constants.ANALOG_SIZE
import com.starlight.utils.Constants.B
import com.starlight.utils.Constants.BACK
import com.starlight.utils.Constants.BACK_X
import com.starlight.utils.Constants.BUTTON_BASE_X
import com.starlight.utils.Constants.BUTTON_BASE_Y
import com.starlight.utils.Constants.BUTTON_SIZE
import com.starlight.utils.Constants.DEFAULT_PERCENT
import com.starlight.utils.Constants.DEFAULT_SCREEN_HEIGHT
import com.starlight.utils.Constants.DIGITAL_PAD_DIRECTION_DOWN
import com.starlight.utils.Constants.DIGITAL_PAD_DIRECTION_LEFT
import com.starlight.utils.Constants.DIGITAL_PAD_DIRECTION_RIGHT
import com.starlight.utils.Constants.DIGITAL_PAD_DIRECTION_UP
import com.starlight.utils.Constants.DOWN
import com.starlight.utils.Constants.DPAD_BASE_X
import com.starlight.utils.Constants.DPAD_BASE_Y
import com.starlight.utils.Constants.DPAD_SIZE
import com.starlight.utils.Constants.EID_A
import com.starlight.utils.Constants.EID_B
import com.starlight.utils.Constants.EID_BACK
import com.starlight.utils.Constants.EID_LB
import com.starlight.utils.Constants.EID_LSB
import com.starlight.utils.Constants.EID_RB
import com.starlight.utils.Constants.EID_RSB
import com.starlight.utils.Constants.EID_START
import com.starlight.utils.Constants.EID_X
import com.starlight.utils.Constants.EID_Y
import com.starlight.utils.Constants.L3_R3_BASE_Y
import com.starlight.utils.Constants.LB
import com.starlight.utils.Constants.LEFT
import com.starlight.utils.Constants.LS_CLICK
import com.starlight.utils.Constants.PLAY
import com.starlight.utils.Constants.RB
import com.starlight.utils.Constants.RIGHT
import com.starlight.utils.Constants.RS_CLICK
import com.starlight.utils.Constants.START_BACK_HEIGHT
import com.starlight.utils.Constants.START_BACK_WIDTH
import com.starlight.utils.Constants.START_BACK_Y
import com.starlight.utils.Constants.START_X
import com.starlight.utils.Constants.TRIGGER_BASE_Y
import com.starlight.utils.Constants.TRIGGER_DISTANCE
import com.starlight.utils.Constants.TRIGGER_HEIGHT
import com.starlight.utils.Constants.TRIGGER_L_BASE_X
import com.starlight.utils.Constants.TRIGGER_R_BASE_X
import com.starlight.utils.Constants.TRIGGER_WIDTH
import com.starlight.utils.Constants.UP
import com.starlight.utils.Constants.X
import com.starlight.utils.Constants.Y
import com.starlight.utils.Starlight.Companion.applicationScope
import com.starlight.utils.Starlight.Companion.dataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.json.JSONException
import org.json.JSONObject

@Suppress("SameParameterValue")
object VirtualControllerConfigurationLoader {

    @Suppress("unused")
    private fun getPercent(percent: Int, total: Int): Int {
        return (total.toFloat() / DEFAULT_PERCENT * percent.toFloat()).toInt()
    }

    // The default controls are specified using a grid of 128*72 cells at 16:9
    private fun screenScale(units: Int, screenHeight: Int): Int {
        return (screenHeight.toFloat() / DEFAULT_SCREEN_HEIGHT * units).toInt()
    }

    private fun createDigitalPad(controller: VirtualController, context: Context): DigitalPad {
        val digitalPad = DigitalPad(controller, context)
        digitalPad.addDigitalPadListener { direction ->
            val inputContext = controller.controllerInputContext
            inputContext.inputMap = inputContext.inputMap.toInt().let { currentMap ->
                var newMap = currentMap
                newMap = if (direction and DIGITAL_PAD_DIRECTION_LEFT != 0) {
                    newMap or LEFT
                } else {
                    newMap and LEFT.inv()
                }
                newMap = if (direction and DIGITAL_PAD_DIRECTION_RIGHT != 0) {
                    newMap or RIGHT
                } else {
                    newMap and RIGHT.inv()
                }
                newMap = if (direction and DIGITAL_PAD_DIRECTION_UP != 0) {
                    newMap or UP
                } else {
                    newMap and UP.inv()
                }
                newMap = if (direction and DIGITAL_PAD_DIRECTION_DOWN != 0) {
                    newMap or DOWN
                } else {
                    newMap and DOWN.inv()
                }
                newMap.toShort()
            }
            controller.sendControllerInputContext()
        }
        return digitalPad
    }

    private fun createDigitalButton(
        elementId: Int, keyShort: Int, keyLong: Int, layer: Int, text: String, icon: Int,
        controller: VirtualController, context: Context
    ): DigitalButton {

        val button = DigitalButton(controller, elementId, layer, context)
        button.setText(text)
        button.setIcon(icon)
        button.addDigitalButtonListener(object : DigitalButtonListener {
            override fun onClick() {
                val inputContext = controller.controllerInputContext
                inputContext.inputMap = (inputContext.inputMap.toInt() or keyShort).toShort()
                controller.sendControllerInputContext()
            }

            override fun onLongClick() {
                val inputContext = controller.controllerInputContext
                inputContext.inputMap = (inputContext.inputMap.toInt() or keyLong).toShort()
                controller.sendControllerInputContext()
            }

            override fun onRelease() {
                val inputContext = controller.controllerInputContext
                inputContext.inputMap = (inputContext.inputMap.toInt() and keyShort.inv()).toShort()
                inputContext.inputMap = (inputContext.inputMap.toInt() and keyLong.inv()).toShort()
                controller.sendControllerInputContext()
            }
        })
        return button
    }

    private fun createLeftTrigger(
        layer: Int, text: String, icon: Int, controller: VirtualController,
        context: Context
    ): DigitalButton {
        val button = LeftTrigger(controller, layer, context)
        button.setText(text)
        button.setIcon(icon)
        return button
    }

    private fun createRightTrigger(
        layer: Int, text: String, icon: Int, controller: VirtualController,
        context: Context
    ): DigitalButton {
        val button = RightTrigger(controller, layer, context)
        button.setText(text)
        button.setIcon(icon)
        return button
    }

    private fun createLeftStick(controller: VirtualController, context: Context): AnalogStick {
        return LeftAnalogStick(controller, context)
    }

    private fun createRightStick(controller: VirtualController, context: Context): AnalogStick {
        return RightAnalogStick(controller, context)
    }

    fun createDefaultLayout(
        controller: VirtualController,
        context: Context,
        config: DataStoreConfiguration
    ) {
        val screen = context.resources.displayMetrics

        // Displace controls on the right by this amount of pixels to account for different aspect ratios
        val rightDisplacement = screen.widthPixels - screen.heightPixels * 16 / 9
        val height = screen.heightPixels

        // NOTE: Some of these getPercent() expressions seem like they can be combined
        // into a single call. Due to floating point rounding, this isn't actually possible.
        if (!config.onlyL3R3) {
            controller.addElement(
                createDigitalPad(controller, context),
                screenScale(DPAD_BASE_X, height),
                screenScale(DPAD_BASE_Y, height),
                screenScale(DPAD_SIZE, height),
                screenScale(DPAD_SIZE, height)
            )
            controller.addElement(
                createDigitalButton(
                    EID_A,
                    if (!config.flipFaceButtons) A else B,
                    0,
                    1,
                    if (!config.flipFaceButtons) "A" else "B",
                    -1,
                    controller,
                    context
                ),
                screenScale(BUTTON_BASE_X, height) + rightDisplacement,
                screenScale(BUTTON_BASE_Y + 2 * BUTTON_SIZE, height),
                screenScale(BUTTON_SIZE, height),
                screenScale(BUTTON_SIZE, height)
            )
            controller.addElement(
                createDigitalButton(
                    EID_B,
                    if (config.flipFaceButtons) A else B,
                    0,
                    1,
                    if (config.flipFaceButtons) "A" else "B",
                    -1,
                    controller,
                    context
                ),
                screenScale(BUTTON_BASE_X + BUTTON_SIZE, height) + rightDisplacement,
                screenScale(BUTTON_BASE_Y + BUTTON_SIZE, height),
                screenScale(BUTTON_SIZE, height),
                screenScale(BUTTON_SIZE, height)
            )
            controller.addElement(
                createDigitalButton(
                    EID_X,
                    if (!config.flipFaceButtons) X else Y,
                    0,
                    1,
                    if (!config.flipFaceButtons) "X" else "Y",
                    -1,
                    controller,
                    context
                ),
                screenScale(BUTTON_BASE_X - BUTTON_SIZE, height) + rightDisplacement,
                screenScale(BUTTON_BASE_Y + BUTTON_SIZE, height),
                screenScale(BUTTON_SIZE, height),
                screenScale(BUTTON_SIZE, height)
            )
            controller.addElement(
                createDigitalButton(
                    EID_Y,
                    if (config.flipFaceButtons) X else Y,
                    0,
                    1,
                    if (config.flipFaceButtons) "X" else "Y",
                    -1,
                    controller,
                    context
                ),
                screenScale(BUTTON_BASE_X, height) + rightDisplacement,
                screenScale(BUTTON_BASE_Y, height),
                screenScale(BUTTON_SIZE, height),
                screenScale(BUTTON_SIZE, height)
            )
            controller.addElement(
                createLeftTrigger(
                    1, "LT", -1, controller, context
                ),
                screenScale(TRIGGER_L_BASE_X, height),
                screenScale(TRIGGER_BASE_Y, height),
                screenScale(TRIGGER_WIDTH, height),
                screenScale(TRIGGER_HEIGHT, height)
            )
            controller.addElement(
                createRightTrigger(
                    1, "RT", -1, controller, context
                ),
                screenScale(TRIGGER_R_BASE_X + TRIGGER_DISTANCE, height) + rightDisplacement,
                screenScale(TRIGGER_BASE_Y, height),
                screenScale(TRIGGER_WIDTH, height),
                screenScale(TRIGGER_HEIGHT, height)
            )
            controller.addElement(
                createDigitalButton(
                    EID_LB,
                    LB, 0, 1, "LB", -1, controller, context
                ),
                screenScale(TRIGGER_L_BASE_X + TRIGGER_DISTANCE, height),
                screenScale(TRIGGER_BASE_Y, height),
                screenScale(TRIGGER_WIDTH, height),
                screenScale(TRIGGER_HEIGHT, height)
            )
            controller.addElement(
                createDigitalButton(
                    EID_RB,
                    RB, 0, 1, "RB", -1, controller, context
                ),
                screenScale(TRIGGER_R_BASE_X, height) + rightDisplacement,
                screenScale(TRIGGER_BASE_Y, height),
                screenScale(TRIGGER_WIDTH, height),
                screenScale(TRIGGER_HEIGHT, height)
            )
            controller.addElement(
                createLeftStick(controller, context),
                screenScale(ANALOG_L_BASE_X, height),
                screenScale(ANALOG_L_BASE_Y, height),
                screenScale(ANALOG_SIZE, height),
                screenScale(ANALOG_SIZE, height)
            )
            controller.addElement(
                createRightStick(controller, context),
                screenScale(ANALOG_R_BASE_X, height) + rightDisplacement,
                screenScale(ANALOG_R_BASE_Y, height),
                screenScale(ANALOG_SIZE, height),
                screenScale(ANALOG_SIZE, height)
            )
            controller.addElement(
                createDigitalButton(
                    EID_BACK,
                    BACK, 0, 2, "BACK", -1, controller, context
                ),
                screenScale(BACK_X, height),
                screenScale(START_BACK_Y, height),
                screenScale(START_BACK_WIDTH, height),
                screenScale(START_BACK_HEIGHT, height)
            )
            controller.addElement(
                createDigitalButton(
                    EID_START,
                    PLAY, 0, 3, "START", -1, controller, context
                ),
                screenScale(START_X, height) + rightDisplacement,
                screenScale(START_BACK_Y, height),
                screenScale(START_BACK_WIDTH, height),
                screenScale(START_BACK_HEIGHT, height)
            )
        } else {
            controller.addElement(
                createDigitalButton(
                    EID_LSB,
                    LS_CLICK, 0, 1, "L3", -1, controller, context
                ),
                screenScale(TRIGGER_L_BASE_X, height),
                screenScale(L3_R3_BASE_Y, height),
                screenScale(TRIGGER_WIDTH, height),
                screenScale(TRIGGER_HEIGHT, height)
            )
            controller.addElement(
                createDigitalButton(
                    EID_RSB,
                    RS_CLICK, 0, 1, "R3", -1, controller, context
                ),
                screenScale(TRIGGER_R_BASE_X + TRIGGER_DISTANCE, height) + rightDisplacement,
                screenScale(L3_R3_BASE_Y, height),
                screenScale(TRIGGER_WIDTH, height),
                screenScale(TRIGGER_HEIGHT, height)
            )
        }
        controller.setOpacity(config.oscOpacity)
    }

    fun saveProfile(
        controller: VirtualController,
        context: Context
    ) {
        controller.getElements().forEach { element ->
            val prefKey = "" + element.elementId
            try {
                applicationScope.launch {
                    context.dataStore.edit { preferences ->
                        preferences[stringPreferencesKey(prefKey)] =
                            element.configuration.toString()
                    }
                }
            } catch (e: JSONException) {
                e.printStackTrace()
            }
        }
    }

    fun loadFromPreferences(controller: VirtualController, context: Context) {

        controller.getElements().forEach { element ->
            val prefKey = "" + element.elementId
            var jsonConfig = ""
            applicationScope.launch {
                context.dataStore.data.map { preferences ->
                    jsonConfig = preferences[stringPreferencesKey(prefKey)] ?: ""
                }.first()
            }
            if (jsonConfig != "") {
                try {
                    element.loadConfiguration(JSONObject(jsonConfig))
                } catch (e: JSONException) {
                    e.printStackTrace()

                    // Remove the corrupt element from the preferences
                    applicationScope.launch {
                        context.dataStore.edit { preferences ->
                            preferences.remove(stringPreferencesKey(prefKey))
                        }
                    }
                }
            }
        }
    }
}