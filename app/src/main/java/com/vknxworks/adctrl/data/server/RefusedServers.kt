package com.vknxworks.adctrl.data.server

import android.content.Context
import androidx.core.content.edit

/** The ids of the servers that refused their saved sign-in, in a file of their own: no address and no password. */
class RefusedServers(context: Context) : AbstractMutableSet<String>() {
    private val sp by lazy { context.getSharedPreferences("refused_sign_ins", Context.MODE_PRIVATE) }

    override val size: Int get() = sp.all.size
    override fun iterator(): MutableIterator<String> = sp.all.keys.toMutableList().iterator()
    override fun contains(element: String): Boolean = sp.contains(element)

    override fun add(element: String): Boolean = (element !in this).also { if (it) sp.edit { putBoolean(element, true) } }
    override fun remove(element: String): Boolean = (element in this).also { if (it) sp.edit { remove(element) } }
    override fun clear() { if (sp.all.isNotEmpty()) sp.edit { clear() } }
}
