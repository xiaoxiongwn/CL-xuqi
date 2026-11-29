package com.checkin.app.web

import android.webkit.CookieManager
import com.checkin.app.data.Site

/** 只清某一个站的 Cookie，不影响别的站。
 *  CookieManager 没有“按域名删除”的接口，做法是对每个 Cookie 名发一条
 *  Max-Age=0 的过期指令；Cookie 可能是“仅本域”或“Domain=.父域”两种，
 *  两种写法都发一遍才删得干净。 */
object CookieUtil {
    fun clearForSite(site: Site) {
        val cm = CookieManager.getInstance()
        val urls = listOfNotNull(site.homeUrl, site.checkinUrl.ifBlank { null })
        for (url in urls) {
            val host = try { java.net.URI(url).host } catch (e: Exception) { null } ?: continue
            val parent = host.split(".").takeLast(2).joinToString(".")
            val names = cm.getCookie(url)?.split(";")
                ?.map { it.substringBefore("=").trim() }
                ?.filter { it.isNotEmpty() } ?: continue
            for (name in names) {
                cm.setCookie(url, "$name=; Max-Age=0; Path=/")
                cm.setCookie(url, "$name=; Max-Age=0; Path=/; Domain=$host")
                cm.setCookie(url, "$name=; Max-Age=0; Path=/; Domain=.$parent")
            }
        }
        cm.flush()
    }
}
