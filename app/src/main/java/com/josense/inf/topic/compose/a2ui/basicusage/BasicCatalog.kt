package com.josense.inf.topic.compose.a2ui.basicusage

import androidx.a2ui.compose.ui.catalog.A2uiBasicCatalogV1
import androidx.a2ui.model.protocol.A2uiExecutionContext
import androidx.compose.material3.a2ui.catalog.MaterialA2uiBasicCatalogV1Defaults
import androidx.compose.material3.a2ui.catalog.materialA2uiBasicCatalogV1
import coil3.compose.AsyncImage

// Instantiate the provided Basic Catalog (implemented with Material 3)
val basicCatalog = materialA2uiBasicCatalogV1(
    // Example: Wire up Coil for image loading (via AsyncImage)
    image = MaterialA2uiBasicCatalogV1Defaults.image { url, description, scale, modifier, onError ->
        AsyncImage(
            model = url,
            contentDescription = description,
            contentScale = scale,
            modifier = modifier,
            onError = { state -> onError(state.result.throwable) },
        )
    },

    // Example: Use ExoPlayer/Media3 for video
    video = MaterialA2uiBasicCatalogV1Defaults.video { url, modifier, onError ->
        // Custom ExoPlayer video integration here
    },

    // Example: Use an audio player
    audioPlayer = MaterialA2uiBasicCatalogV1Defaults.audioPlayer { url, description, modifier, onError ->
        // Custom audio integration here
    },

    functions = object : A2uiBasicCatalogV1.Functions {
        override fun openUrl(
            url: String,
            executionContext: A2uiExecutionContext
        ) {

        }
    }

    // Handle outbound URLs, such as using an app navigator or context intents.

//    urlOpener = { url ->
//        appNavigator.openUrl(url)
//    },

    // Handle localized message formatting
//    messageFormatter = { pattern, locale, args ->
//        MessageFormat.format(context, locale, pattern, args)
//    },
//    localeProvider = A2uiLocaleProvider.Default,
)