package com.hh.app.libbase.recycleview

import android.view.View
import androidx.recyclerview.widget.RecyclerView

abstract class BaseViewHolderDemo<T>(view: View) : RecyclerView.ViewHolder(view) {

    abstract fun binData(t: T)
}