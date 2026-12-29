package com.example.model

import java.nio.charset.StandardCharsets

/**
 * Percent-encodes credential characters that would otherwise break authority parsing,
 * e.g. a password containing `@` (`rtsp://admin:a@b@192.168.1.64:554/live`). The userinfo
 * is everything before the LAST `@` of the authority (the host never contains `@`), so a
 * literal `@`, space, `#`, `?`, `:` in the password becomes `%40`, `%20`, `%23`, `%3F`, `%3A`.
 *
 * Existing `%XX` sequences are left untouched so already-encoded URLs are not double-encoded,
 * and the host, port, path and query are preserved verbatim.
 */
fun normalizeStreamUrl(url: String): String {
  val trimmed = url.trim()
  val schemeEnd = trimmed.indexOf("://")
  if (schemeEnd <= 0) return trimmed
  val rest = trimmed.substring(schemeEnd + 3)
  val authEnd = rest.indexOfFirst { it == '/' || it == '?' || it == '#' }
  val authority = if (authEnd >= 0) rest.substring(0, authEnd) else rest
  val tail = if (authEnd >= 0) rest.substring(authEnd) else ""
  val at = authority.lastIndexOf('@')
  if (at <= 0) return trimmed

  val userInfo = authority.substring(0, at)
  val hostPort = authority.substring(at + 1)
  val colon = userInfo.indexOf(':')
  val user = if (colon >= 0) userInfo.substring(0, colon) else userInfo
  val pass = if (colon >= 0) userInfo.substring(colon + 1) else null

  val encodedUser = encodeUserInfoPart(user)
  val encodedPass = pass?.let { encodeUserInfoPart(it) }
  val newUserInfo = if (encodedPass != null) "$encodedUser:$encodedPass" else encodedUser
  return "${trimmed.substring(0, schemeEnd)}://$newUserInfo@$hostPort$tail"
}

/** RFC 3986 unreserved ASCII characters allowed in userinfo without encoding. */
private fun isUserInfoUnreserved(ch: Char): Boolean =
  ch.code < 0x80 && (ch.isLetterOrDigit() || ch == '-' || ch == '.' || ch == '_' || ch == '~')

private fun encodeUserInfoPart(value: String): String {
  val sb = StringBuilder(value.length)
  var i = 0
  while (i < value.length) {
    val ch = value[i]
    if (ch == '%' && i + 2 < value.length && value[i + 1].isHexDigit() && value[i + 2].isHexDigit()) {
      sb.append(ch).append(value[i + 1]).append(value[i + 2])
      i += 3
      continue
    }
    if (isUserInfoUnreserved(ch)) {
      sb.append(ch)
    } else {
      val bytes = ch.toString().toByteArray(StandardCharsets.UTF_8)
      for (b in bytes) {
        sb.append('%').append(HEX[(b.toInt() ushr 4) and 0xF]).append(HEX[b.toInt() and 0xF])
      }
    }
    i++
  }
  return sb.toString()
}

private val HEX = "0123456789ABCDEF".toCharArray()

private fun Char.isHexDigit(): Boolean =
  this in '0'..'9' || this in 'a'..'f' || this in 'A'..'F'
