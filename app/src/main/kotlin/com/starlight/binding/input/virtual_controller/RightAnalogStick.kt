package com.starlight.binding.input.virtual_controller

import android.annotation.SuppressLint
import android.content.Context
import com.starlight.utils.Constants.EID_RS
import com.starlight.utils.Constants.MAX_ANALOG_VALUE
import com.starlight.utils.Constants.RS_CLICK_FLAG

@SuppressLint("ViewConstructor")
class RightAnalogStick(controller: VirtualController, context: Context?) :
    AnalogStick(controller, context, EID_RS) {

    init {
        addAnalogStickListener(object : AnalogStickListener {
            override fun onMovement(x: Float, y: Float) {
                val inputContext = controller.controllerInputContext
                inputContext.rightStickX = (x * MAX_ANALOG_VALUE).toInt().toShort()
                inputContext.rightStickY = (y * MAX_ANALOG_VALUE).toInt().toShort()
                controller.sendControllerInputContext()
            }

            override fun onClick() {} // Not used for right analog stick

            override fun onDoubleClick() {
                val inputContext = controller.controllerInputContext
                inputContext.inputMap =
                    (inputContext.inputMap.toInt() or RS_CLICK_FLAG).toShort()
                controller.sendControllerInputContext()
            }

            override fun onRevoke() {
                val inputContext = controller.controllerInputContext
                inputContext.inputMap =
                    (inputContext.inputMap.toInt() and RS_CLICK_FLAG.inv()).toShort()
                controller.sendControllerInputContext()
            }
        })
    }
}
