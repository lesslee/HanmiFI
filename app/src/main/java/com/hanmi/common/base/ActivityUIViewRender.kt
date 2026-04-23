package com.hanmi.common.base

import android.os.Bundle
import android.view.View

interface ActivityUIViewRender {

    fun render(savedInstanceState: Bundle?): View
}