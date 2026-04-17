package com.hh.app.libbase.recycleview

import androidx.recyclerview.widget.DiffUtil

class DiffChecker(
    private val oldItemsList: List<AdapterItem<*>>,
    private val newItemsList: List<AdapterItem<*>>
) : DiffUtil.Callback() {

    override fun getOldListSize(): Int = oldItemsList.size

    override fun getNewListSize(): Int = newItemsList.size

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return getOldItem(oldItemPosition).isTheSame(getNewItem(newItemPosition))
    }

    @Suppress("UNCHECKED_CAST")
    override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        val oldItem = getOldItem(oldItemPosition)
        val newItem = getNewItem(newItemPosition)
        return oldItem.isContentsTheSame(newItem)
    }

    override fun getChangePayload(oldItemPosition: Int, newItemPosition: Int): Any? {
        return getOldItem(oldItemPosition).getChangePayload(getNewItem(newItemPosition))
    }

    private fun getOldItem(position: Int): AdapterItem<*> = oldItemsList[position]

    private fun getNewItem(position: Int): AdapterItem<*> = newItemsList[position]

    fun calculateDiff(): DiffUtil.DiffResult {
        return DiffUtil.calculateDiff(this)
    }
}
