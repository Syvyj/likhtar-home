package com.likhtar.home.core.tv

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaylistFailureTest {
    @Test fun cloudflarePageIsNotM3u() =
        assertEquals(PlaylistFailure.NotM3u, playlistFailure("<!DOCTYPE html><title>Just a moment...</title>", 0))

    @Test fun emptyM3u() = assertEquals(PlaylistFailure.Empty, playlistFailure("#EXTM3U x-tvg-url=\"http://e\"\n", 0))

    @Test fun bomPrefixedM3uWithChannelsIsFine() = assertEquals(null, playlistFailure("﻿#EXTM3U\n#EXTINF:-1,One\nhttp://a\n", 1))

    @Test fun headerlessExtinfIsM3u() = assertEquals(PlaylistFailure.Empty, playlistFailure("#EXTINF:-1,One\n", 0))
}
