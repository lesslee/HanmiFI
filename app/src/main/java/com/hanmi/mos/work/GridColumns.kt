package com.hanmi.mos.work

import com.rubensousa.decorator.ColumnProvider

class GridColumns (private val columnCount:Int):ColumnProvider {
    override fun getNumberOfColumns()=columnCount
}