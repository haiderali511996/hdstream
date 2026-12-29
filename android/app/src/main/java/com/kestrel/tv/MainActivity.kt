package com.kestrel.tv

import android.app.PictureInPictureParams
import android.app.UiModeManager
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.kestrel.tv.ui.KestrelRoot
import androidx.compose.material3.Surface
import com.kestrel.tv.ui.theme.K
import com.kestrel.tv.ui.theme.KestrelTheme

class MainActivity : ComponentActivity() {
    /** Set by the player screen while it is showing. */
    var pipAllowed = false

    var inPip by mutableStateOf(false)
        private set

    val isTv: Boolean by lazy {
        (getSystemService(UI_MODE_SERVICE) as UiModeManager).currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
    }

    val canPip: Boolean by lazy {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KestrelTheme {
                // Sets the default text colour for every screen, the player included.
                Surface(color = K.Ink, contentColor = K.Paper) { KestrelRoot() }
            }
        }
    }

    fun enterPip() {
        if (!canPip || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        runCatching {
            enterPictureInPictureMode(PictureInPictureParams.Builder().setAspectRatio(Rational(16, 9)).build())
        }
    }

    // Leaving the app with the home button while watching keeps playing in a small window.
    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (pipAllowed && !isTv) enterPip()
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        inPip = isInPictureInPictureMode
    }

    fun openLink(url: String) {
        runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }
}
