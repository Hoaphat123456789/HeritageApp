package com.hh.app.libbase.common

import androidx.databinding.ViewDataBinding

open class BindingViewHolder<T : ViewDataBinding>(private val binding: T) :
    androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root)