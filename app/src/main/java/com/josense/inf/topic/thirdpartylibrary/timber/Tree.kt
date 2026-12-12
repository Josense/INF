package com.josense.inf.topic.thirdpartylibrary.timber

import android.os.Build
import android.util.Log
import kotlinx.coroutines.yield
import java.util.concurrent.CopyOnWriteArrayList
import java.util.regex.Pattern
import kotlin.stackTrace

abstract class Tree {
    protected val explicitTag = ThreadLocal<String>()
    protected open val tag: String?
        get() {
            val tag = explicitTag.get()
            if (tag != null) {
                explicitTag.remove()
            }
            Log.d("Timber", "==== ${tag} ===")
            return tag
        }

    open fun isLoggable(tag: String?, priority: Int): Boolean = true

    open fun logV(msg: String?) {
        prepareLog(Log.VERBOSE, msg)
    }

    private fun prepareLog(priority: Int, msg: String?) {
        if (msg.isNullOrEmpty()) return
        val tag = tag
        if (isLoggable(tag, priority).not()) return
        log(priority, tag, msg)
    }

    abstract fun log(priority: Int, tag: String?, msg: String)
}

object Forest: Tree() {

    private val trees = CopyOnWriteArrayList<Tree>()

    val treeCount: Int = trees.size

    fun tag(tag: String) {
        trees.forEach { explicitTag.set(tag) }
    }

    fun plant(tree: Tree) {
        trees.add(tree)
    }

    fun uproot(tree: Tree) {
        trees.remove(tree)
    }

    fun uprootAll() {
        trees.clear()
    }

    fun forest(): List<Tree> {
        return trees.toList()
    }

    override fun logV(msg: String?) {
        trees.forEach { it.logV(msg) }
    }

    override fun log(priority: Int, tag: String?, msg: String) {
        trees.forEach { it.log(priority, tag, msg) }
    }
}


open class DebugTree: Tree() {
    private val fqcnIgnore = listOf(Tree::class.java.name, Forest::class.java.name, DebugTree::class.java.name)

    override val tag: String?
        get() = super.tag ?: run {
            Throwable().stackTrace.forEach {
                Log.d("Timber", "== ${it.className} ==")
            }
            Throwable().stackTrace
                .first { it.className !in fqcnIgnore}
                .let(::createStackElementTag)
        }

    protected open fun createStackElementTag(element: StackTraceElement): String? {
        Log.d("Timber", "======= ${element.className} ===")
        var tag = element.className.substringAfterLast('.')
        val m = ANONYMOUS_CLASS.matcher(tag)
        if (m.find()) {
            tag = m.replaceAll("")
        }
        return if (tag.length <= MAX_TAG_LENGTH || Build.VERSION.SDK_INT >= 26) {
            tag
        } else {
            tag.substring(0, MAX_TAG_LENGTH)
        }
    }

    override fun log(priority: Int, tag: String?, msg: String) {
        msg.splitToSequence("\n")
            .flatMap { it.chunkedSequence(MAX_LOG_LENGTH).ifEmpty { sequenceOf("") } }
            .forEach { part ->
                conditionLog(priority, tag, part)
            }
    }

    private fun conditionLog(priority: Int, tag: String?, shortMsg: String) {
        if (priority == Log.ASSERT) {
            Log.wtf(tag, shortMsg)
        } else {
            Log.println(priority, tag, shortMsg)
        }
    }

    companion object {
        private const val MAX_LOG_LENGTH = 4000
        private const val MAX_TAG_LENGTH = 23
        private val ANONYMOUS_CLASS = Pattern.compile("(\\$\\d+)+$")
    }
}

