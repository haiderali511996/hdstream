package com.kestrel.tv

import android.app.Application
import com.kestrel.tv.data.Remote
import com.kestrel.tv.data.Repository

class KestrelApp : Application() {
    val repository by lazy { Repository(this) }
    val remote by lazy { Remote(this, repository) }
}
