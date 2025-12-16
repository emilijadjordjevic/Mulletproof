package com.example.start

import android.content.Context
import com.bumptech.glide.Glide
import com.bumptech.glide.Registry
import com.bumptech.glide.annotation.GlideModule
import com.bumptech.glide.module.AppGlideModule
import java.io.InputStream
import android.graphics.drawable.PictureDrawable

@GlideModule
class MyGlideModule : AppGlideModule() {

    override fun registerComponents(
        context: Context,
        glide: Glide,
        registry: Registry
    ) {
        registry
            .register(
                PictureDrawable::class.java,
                PictureDrawable::class.java,
                SvgDrawableTranscoder()
            )
            .append(
                InputStream::class.java,
                PictureDrawable::class.java,
                SvgDecoder()
            )
    }

    override fun isManifestParsingEnabled(): Boolean = false
}
