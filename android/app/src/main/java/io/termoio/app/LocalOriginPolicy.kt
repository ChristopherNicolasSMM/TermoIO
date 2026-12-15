package io.termoio.app

import java.net.URI

/**
 * Limita a navegação à origem virtual usada pelo WebViewAssetLoader.
 * Comparar a autoridade inteira evita domínios parecidos, credenciais na URL
 * e portas alternativas. Uma URL malformada é rejeitada por padrão.
 */
internal object LocalOriginPolicy {
    const val HOME = "https://appassets.androidplatform.net/assets/index.html"

    fun allows(raw: String): Boolean = try {
        val uri = URI(raw)
        uri.scheme == "https" &&
            uri.rawAuthority == "appassets.androidplatform.net" &&
            uri.rawPath?.startsWith("/assets/") == true
    } catch (_: IllegalArgumentException) {
        false
    } catch (_: java.net.URISyntaxException) {
        false
    }
}
