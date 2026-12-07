package com.example.teammaravillaapp.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme
import java.util.Locale

/** Imagen remota con recurso local o abreviatura como alternativa si falla la carga. */
@Composable
fun ProductImage(
    name: String,
    imageUrl: String?,
    @DrawableRes imageRes: Int?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    showAbbrFallback: Boolean = true,
    @DrawableRes placeholderRes: Int = R.drawable.michi_symbol_day,
    @DrawableRes errorRes: Int = R.drawable.michi_symbol_day
) {
    val context = LocalContext.current
    val abbr = name.trim().take(3).uppercase(Locale.getDefault()).ifEmpty { "?" }

    when {
        !imageUrl.isNullOrBlank() -> {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = name,
                modifier = modifier,
                contentScale = contentScale
            ) {
                when (painter.state) {
                    is AsyncImagePainter.State.Loading -> {
                        if (imageRes != null && imageRes != 0) {
                            Image(
                                painter = painterResource(imageRes),
                                contentDescription = name,
                                modifier = modifier,
                                contentScale = contentScale
                            )
                        } else {
                            Image(
                                painter = painterResource(placeholderRes),
                                contentDescription = null,
                                modifier = modifier,
                                contentScale = contentScale
                            )
                        }
                    }

                    is AsyncImagePainter.State.Error -> {
                        when {
                            imageRes != null && imageRes != 0 -> Image(
                                painter = painterResource(imageRes),
                                contentDescription = name,
                                modifier = modifier,
                                contentScale = contentScale
                            )

                            showAbbrFallback -> Box(
                                modifier = modifier,
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = abbr, style = MaterialTheme.typography.labelMedium)
                            }

                            else -> Image(
                                painter = painterResource(errorRes),
                                contentDescription = name,
                                modifier = modifier,
                                contentScale = contentScale
                            )
                        }
                    }

                    else -> {
                        SubcomposeAsyncImageContent()
                    }
                }
            }
        }

        imageRes != null && imageRes != 0 -> {
            Image(
                painter = painterResource(imageRes),
                contentDescription = name,
                contentScale = contentScale,
                modifier = modifier
            )
        }

        showAbbrFallback -> {
            Box(modifier = modifier, contentAlignment = Alignment.Center) {
                Text(text = abbr, style = MaterialTheme.typography.labelMedium)
            }
        }

        else -> {
            Image(
                painter = painterResource(errorRes),
                contentDescription = name,
                contentScale = contentScale,
                modifier = modifier
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductImagePreview() {
    TeamMaravillaAppTheme {
        ProductImage(
            name = "Manzana",
            imageUrl = null,
            imageRes = R.drawable.michi_symbol_day
        )
    }
}