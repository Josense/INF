package com.josense.inf.topic.uirender.scroll

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
import android.widget.FrameLayout
import androidx.activity.ComponentActivity


class GestureDemoActivity: ComponentActivity() {
    companion object {
        private const val DEBUG_TAG = "GestureDemoActivity"
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        window.decorView.setOnClickListener {
//            Log.d(DEBUG_TAG, "DecorView onClick!")
//        }
        window.decorView.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    Log.d(DEBUG_TAG, "decorView$${window.decorView.hashCode()} receive << Action was DOWN, view:${view.hashCode()}")
                    false
                }
                MotionEvent.ACTION_MOVE -> {
                    Log.d(DEBUG_TAG, "decorView$${window.decorView.hashCode()} receive << Action was MOVE, view:${view.hashCode()}")
                    false
                }
                MotionEvent.ACTION_UP -> {
                    Log.d(DEBUG_TAG, "decorView$${window.decorView.hashCode()} receive << Action was UP, view:${view.hashCode()}")
                    false
                }
                MotionEvent.ACTION_CANCEL -> {
                    Log.d(DEBUG_TAG, "decorView$${window.decorView.hashCode()} receive << Action was CANCEL, view:${view.hashCode()}")
                    false
                }
                MotionEvent.ACTION_OUTSIDE -> {
                    Log.d(DEBUG_TAG, "decorView$${window.decorView.hashCode()} receive << Movement occurred outside bounds of current screen element, view:${view.hashCode()}")
                    false
                }
                else -> {
                    Log.d(DEBUG_TAG, "decorView$${window.decorView.hashCode()} receive << event: ${event.action}, view:${view.hashCode()}")
                    super.onTouchEvent(event)
                }
            }
        }

        val root = FrameLayout(this).apply {
            layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT)

            setOnTouchListener { view, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        Log.d(DEBUG_TAG, "innerView$${this.hashCode()} receive << Action was DOWN, view:${view.hashCode()}")
                        false
                    }
                    MotionEvent.ACTION_MOVE -> {
                        Log.d(DEBUG_TAG, "innerView$${this.hashCode()} receive << Action was MOVE, view:${view.hashCode()}")
                        true
                    }
                    MotionEvent.ACTION_UP -> {
                        Log.d(DEBUG_TAG, "innerView$${this.hashCode()} receive << Action was UP, view:${view.hashCode()}")
                        true
                    }
                    MotionEvent.ACTION_CANCEL -> {
                        Log.d(DEBUG_TAG, "innerView$${this.hashCode()} receive << Action was CANCEL, view:${view.hashCode()}")
                        true
                    }
                    MotionEvent.ACTION_OUTSIDE -> {
                        Log.d(DEBUG_TAG, "innerView$${this.hashCode()} receive << Movement occurred outside bounds of current screen element, view:${view.hashCode()}")
                        true
                    }
                    else -> {
                        Log.d(DEBUG_TAG, "innerView$${this.hashCode()} receive << event: ${event.action}, view:${view.hashCode()}")
                        super.onTouchEvent(event)
                    }
                }
            }
        }
        setContentView(root)
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                Log.d(DEBUG_TAG, "activity dispatch >> Action was DOWN")
            }
            MotionEvent.ACTION_MOVE -> {
                Log.d(DEBUG_TAG, "activity dispatch >> Action was MOVE")
            }
            MotionEvent.ACTION_UP -> {
                Log.d(DEBUG_TAG, "activity dispatch >> Action was UP")
            }
            MotionEvent.ACTION_CANCEL -> {
                Log.d(DEBUG_TAG, "activity dispatch >> Action was CANCEL")
            }
            MotionEvent.ACTION_OUTSIDE -> {
                Log.d(DEBUG_TAG, "activity dispatch >> Movement occurred outside bounds of current screen element")
            }
            else -> {
                Log.d(DEBUG_TAG, "activity dispatch >> event: ${event.action}")
            }
        }
        return super.dispatchTouchEvent(event)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        return when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                Log.d(DEBUG_TAG, "activity receive << Action was DOWN")
                true
            }
            MotionEvent.ACTION_MOVE -> {
                Log.d(DEBUG_TAG, "activity receive << Action was MOVE")
                true
            }
            MotionEvent.ACTION_UP -> {
                Log.d(DEBUG_TAG, "activity receive << Action was UP")
                true
            }
            MotionEvent.ACTION_CANCEL -> {
                Log.d(DEBUG_TAG, "activity receive << Action was CANCEL")
                true
            }
            MotionEvent.ACTION_OUTSIDE -> {
                Log.d(DEBUG_TAG, "activity receive << Movement occurred outside bounds of current screen element")
                true
            }
            else -> {
                Log.d(DEBUG_TAG, "activity receive << event: ${event.action}")
                super.onTouchEvent(event)
            }
        }
    }
}