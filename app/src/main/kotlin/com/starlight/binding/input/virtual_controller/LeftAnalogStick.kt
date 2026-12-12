package com.starlight.binding.input.virtual_controller

import android.annotation.SuppressLint
import android.content.Context
import com.starlight.utils.Constants.EID_LS
import com.starlight.utils.Constants.LS_CLICK_FLAG
import com.starlight.utils.Constants.MAX_ANALOG_VALUE

@SuppressLint("ViewConstructor")
class LeftAnalogStick(controller: VirtualController, context: Context?) :
    AnalogStick(controller, context, EID_LS) {

    init {
        addAnalogStickListener(object : AnalogStickListener {
            override fun onMovement(x: Float, y: Float) {
                val inputContext = controller.controllerInputContext
                inputContext.leftStickX = (x * MAX_ANALOG_VALUE).toInt().toShort()
                inputContext.leftStickY = (y * MAX_ANALOG_VALUE).toInt().toShort()
                controller.sendControllerInputContext()
            }

            override fun onClick() {} // Not used for left analog stick

            override fun onDoubleClick() {
                val inputContext = controller.controllerInputContext
                inputContext.inputMap =
                    (inputContext.inputMap.toInt() or LS_CLICK_FLAG).toShort()
                controller.sendControllerInputContext()
            }

            override fun onRevoke() {
                val inputContext = controller.controllerInputContext
                inputContext.inputMap =
                    (inputContext.inputMap.toInt() and LS_CLICK_FLAG.inv()).toShort()
                controller.sendControllerInputContext()
            }
        })
    }
}
