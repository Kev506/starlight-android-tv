package com.starlight.binding.input.virtual_controller

import android.annotation.SuppressLint
import android.content.Context
import com.starlight.utils.Constants.CLICK_BYTE
import com.starlight.utils.Constants.EID_RT
import com.starlight.utils.Constants.RELEASE_BYTE

@SuppressLint("ViewConstructor")
class RightTrigger(controller: VirtualController, layer: Int, context: Context?) :
    DigitalButton(controller, EID_RT, layer, context) {

    init {
        addDigitalButtonListener(object : DigitalButtonListener {
            override fun onClick() {
                val inputContext = controller.controllerInputContext
                inputContext.rightTrigger = CLICK_BYTE
                controller.sendControllerInputContext()
            }

            override fun onLongClick() {} // do nothing

            override fun onRelease() {
                val inputContext = controller.controllerInputContext
                inputContext.rightTrigger = RELEASE_BYTE
                controller.sendControllerInputContext()
            }
        })
    }
}
