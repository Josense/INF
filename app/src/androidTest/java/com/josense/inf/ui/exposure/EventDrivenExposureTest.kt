package com.josense.inf.ui.exposure

import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.core.view.doOnPreDraw
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.josense.inf.topic.uirender.scroll.ScrollDemoActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class EventDrivenExposureTest {
    @Test
    fun trackersKeepSeparateThresholdsAndSubscriptions() {
        ActivityScenario.launch(ScrollDemoActivity::class.java).use { scenario ->
            val legacy = mutableListOf<Int>()
            val events = mutableListOf<Int>()
            lateinit var list: RecyclerView
            lateinit var eventSubscription: AutoCloseable
            scenario.frame { activity ->
                list = ExposureRecyclerView(activity).apply {
                    layoutManager = LinearLayoutManager(activity)
                    adapter = Cards()
                    itemAnimator = null
                }
                val root = FrameLayout(activity)
                root.addView(list, FrameLayout.LayoutParams(200, 150, Gravity.CENTER))
                activity.setContentView(root)
                list.trackExposures(activity, 0.75f, { it }) { key, _, _ -> legacy.add(key) }
                eventSubscription = list.trackExposuresOnEvents(activity, 0.5f, { it }) { key, _, _ ->
                    events.add(key)
                }
            }
            assertEquals(listOf(0), legacy)
            assertEquals(listOf(0, 1), events)

            scenario.frame { list.scrollBy(0, 25) }
            assertEquals(listOf(0, 1), legacy)
            assertEquals(listOf(0, 1), events)

            scenario.frame {
                eventSubscription.close()
                list.scrollBy(0, 100)
            }
            assertEquals(listOf(0, 1, 2), legacy)
            assertEquals(listOf(0, 1), events)
        }
    }

    @Test
    fun lateRegistrationChecksImmediatelyAndOnlyLegacyTrackerScansEveryDraw() {
        ActivityScenario.launch(ScrollDemoActivity::class.java).use { scenario ->
            lateinit var list: RecyclerView
            scenario.frame { activity ->
                list = RecyclerView(activity).apply {
                    layoutManager = LinearLayoutManager(activity)
                    adapter = Cards()
                }
                activity.setContentView(list)
            }
            var eventReads = 0
            var drawReads = 0
            scenario.onActivity { activity ->
                list.trackExposuresOnEvents(activity, itemKey = { it.also { eventReads++ } }) { _, _, _ -> }
                assertTrue(eventReads > 0)
                list.trackExposures(activity, itemKey = { it.also { drawReads++ } }) { _, _, _ -> }
            }
            scenario.frame { }
            val eventsBefore = eventReads
            val drawsBefore = drawReads
            scenario.frame { }
            assertEquals(eventsBefore, eventReads)
            assertTrue(drawReads > drawsBefore)
        }
    }

    @Test
    fun coalescesScrollEventsAndSkipsUnrelatedDraws() {
        ActivityScenario.launch(ScrollDemoActivity::class.java).use { scenario ->
            val reported = mutableListOf<Int>()
            var keyReads = 0
            lateinit var list: RecyclerView
            lateinit var subscription: AutoCloseable

            // 每张卡片高 100px，第二张在首屏露出 49px。
            scenario.frame { activity ->
                list = ExposureRecyclerView(activity).apply {
                    layoutManager = LinearLayoutManager(activity)
                    adapter = Cards()
                    itemAnimator = null
                }
                val root = FrameLayout(activity)
                root.addView(list, FrameLayout.LayoutParams(200, 149, Gravity.CENTER))
                activity.setContentView(root)
                subscription = list.trackExposuresOnEvents(
                    owner = activity,
                    itemKey = { position ->
                        keyReads++
                        position
                    },
                ) { key, _, _ -> reported.add(key) }
            }
            assertEquals(listOf(0), reported)
            val initialReads = keyReads
            scenario.frame { }
            assertEquals(initialReads, keyReads)

            scenario.frame {
                list.scrollBy(0, 2)
                list.scrollBy(0, -1)
            }
            assertEquals(listOf(0, 1), reported)
            assertEquals(initialReads + 2, keyReads)

            scenario.frame { list.scrollBy(0, 250) }
            scenario.frame { list.scrollBy(0, -251) }
            assertEquals(listOf(0, 1, 3), reported)

            scenario.frame { list.visibility = View.INVISIBLE }
            scenario.frame { list.visibility = View.VISIBLE }
            assertEquals(listOf(0, 1, 3, 0), reported)

            scenario.frame {
                list.scrollBy(0, 1)
                subscription.close()
            }
            assertEquals(listOf(0, 1, 3, 0), reported)
        }
    }

    private fun ActivityScenario<ScrollDemoActivity>.frame(action: (ScrollDemoActivity) -> Unit) {
        val drawn = CountDownLatch(1)
        onActivity { activity ->
            action(activity)
            val root = activity.window.decorView
            root.doOnPreDraw { root.post { drawn.countDown() } }
            root.invalidate()
        }
        assertTrue("Timed out waiting for draw", drawn.await(5, TimeUnit.SECONDS))
    }

    private class Cards : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        override fun getItemCount() = 10
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val card = View(parent.context)
            card.layoutParams = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 100)
            return object : RecyclerView.ViewHolder(card) {}
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) = Unit
    }
}
