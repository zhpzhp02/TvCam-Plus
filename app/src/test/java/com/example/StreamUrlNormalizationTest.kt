package com.example

import com.example.model.deriveMainStreamUrl
import com.example.model.deriveSubStreamUrl
import com.example.model.normalizeStreamUrl
import org.junit.Assert.assertEquals
import org.junit.Test

class StreamUrlNormalizationTest {

  @Test
  fun `password containing at-sign is percent-encoded using last at as separator`() {
    assertEquals(
      "rtsp://admin:p%40ss@192.168.1.64:554/stream1",
      normalizeStreamUrl("rtsp://admin:p@ss@192.168.1.64:554/stream1"),
    )
  }

  @Test
  fun `existing percent encoding is not double encoded`() {
    assertEquals(
      "rtsp://admin:p%40ss@192.168.1.64:554/stream1",
      normalizeStreamUrl("rtsp://admin:p%40ss@192.168.1.64:554/stream1"),
    )
  }

  @Test
  fun `url without userinfo is returned unchanged`() {
    assertEquals(
      "rtsp://192.168.1.64:554/stream1",
      normalizeStreamUrl("rtsp://192.168.1.64:554/stream1"),
    )
  }

  @Test
  fun `non ascii credentials are utf8 percent encoded and host path are preserved`() {
    assertEquals(
      "rtsp://%E7%94%A8%E6%88%B7:%E5%AF%86%E7%A0%81@192.168.1.64:554/cam/realmonitor?channel=1&subtype=0",
      normalizeStreamUrl("rtsp://用户:密码@192.168.1.64:554/cam/realmonitor?channel=1&subtype=0"),
    )
  }

  @Test
  fun `query and fragment containing at-sign are untouched`() {
    assertEquals(
      "rtsp://admin:x%40y@192.168.1.64:554/live?x=a@b#f@c",
      normalizeStreamUrl("rtsp://admin:x@y@192.168.1.64:554/live?x=a@b#f@c"),
    )
  }

  @Test
  fun `hikvision main and sub av_stream paths derive both directions`() {
    assertEquals(
      "rtsp://admin:123456@192.168.1.64:554/h264/ch1/sub/av_stream",
      deriveSubStreamUrl("rtsp://admin:123456@192.168.1.64:554/h264/ch1/main/av_stream"),
    )
    assertEquals(
      "rtsp://admin:123456@192.168.1.64:554/h264/ch1/main/av_stream",
      deriveMainStreamUrl("rtsp://admin:123456@192.168.1.64:554/h264/ch1/sub/av_stream"),
    )
  }
}
