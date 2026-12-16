package com.josense.inf.topic.thirdpartylibrary.amap

import android.content.Context
import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.amap.api.maps.MapView
import com.amap.api.maps.MapsInitializer

/** 仅在用户已阅读隐私说明并同意后调用。 */
@Composable
internal fun AMapComponent(mapType: Int, modifier: Modifier = Modifier) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val state = rememberSaveable(saver = MapViewState.Saver) { MapViewState() }
    key(lifecycle) {
        AndroidView(
            modifier = modifier,
            factory = { context -> state.create(context, lifecycle) },
            update = { view ->
                if (view.map.mapType != mapType) view.map.mapType = mapType
            },
            onRelease = { state.release(lifecycle) },
        )
    }
}

private class MapViewState(private var savedState: Bundle? = null) : DefaultLifecycleObserver {
    private var view: MapView? = null
    private var resumed = false

    fun create(context: Context, lifecycle: Lifecycle): MapView {
        MapsInitializer.updatePrivacyShow(context, true, true)
        MapsInitializer.updatePrivacyAgree(context, true)
        return MapView(context).also {
            it.onCreate(savedState)
            view = it
            lifecycle.addObserver(this)
        }
    }

    override fun onResume(owner: LifecycleOwner) {
        view?.onResume()
        resumed = true
    }

    override fun onPause(owner: LifecycleOwner) {
        view?.onPause()
        resumed = false
    }

    fun release(lifecycle: Lifecycle) {
        lifecycle.removeObserver(this)
        if (resumed) view?.onPause()
        resumed = false
        view?.onDestroy()
        view = null
    }

    companion object {
        val Saver = Saver<MapViewState, Bundle>(
            save = { state -> state.view?.let { Bundle().apply { it.onSaveInstanceState(this) } } },
            restore = { MapViewState(it) },
        )
    }
}
