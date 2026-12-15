package io.termoio.app

import org.junit.Assert.*
import org.junit.Test

class LocalOriginPolicyTest {
    @Test fun acceptsPackagedAssets() {
        assertTrue(LocalOriginPolicy.allows(LocalOriginPolicy.HOME))
        assertTrue(LocalOriginPolicy.allows("https://appassets.androidplatform.net/assets/js/app.js"))
    }
    @Test fun rejectsRemoteAndLocalFileUrls() {
        listOf("https://example.com/assets/index.html", "file:///sdcard/index.html",
            "http://appassets.androidplatform.net/assets/index.html",
            "https://appassets.androidplatform.net.evil.example/assets/index.html",
            "https://user@appassets.androidplatform.net/assets/index.html",
            "https://appassets.androidplatform.net:444/assets/index.html",
            "https://appassets.androidplatform.net/other", "not a URL").forEach {
            assertFalse(it, LocalOriginPolicy.allows(it))
        }
    }
}
