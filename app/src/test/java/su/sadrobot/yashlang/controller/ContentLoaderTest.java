package su.sadrobot.yashlang.controller;

import org.junit.Test;

import su.sadrobot.yashlang.model.PlaylistInfo;

public class ContentLoaderTest {
    private static boolean assertEqual(final String actual, final String expected) {
        //System.out.println(message + ": ");
        final boolean pass = actual.equals(expected);
        if (pass) {
            System.out.print("PASS: ");
        } else {
            System.out.print("FAIL: ");
        }
        System.out.println("test if actual value '" + actual + "' is EQUAL to expected '" + expected + "'");

        return pass;
    }

    @Test
    public void runAll() {
        testDetectPlaylistTypeFromUrl();
    }

    public static void testDetectPlaylistTypeFromUrl() {
        System.out.println("***** TEST: testDetectPlaylistTypeFromUrl *****");

        assertEqual(
                ContentLoader.getInstance().detectPlaylistTypeFromUrl("https://www.youtube.com/channel/UCoVS2PU1QJpXrO9oTyke2cw").name(),
                PlaylistInfo.PlaylistType.YT_CHANNEL.name());
        assertEqual(
                ContentLoader.getInstance().detectPlaylistTypeFromUrl("https://www.youtube.com/c/eralash").name(),
                PlaylistInfo.PlaylistType.YT_USER.name());
        assertEqual(
                ContentLoader.getInstance().detectPlaylistTypeFromUrl("https://www.youtube.com/user/TVSmeshariki").name(),
                PlaylistInfo.PlaylistType.YT_USER.name());
        assertEqual(
                ContentLoader.getInstance().detectPlaylistTypeFromUrl("https://www.youtube.com/playlist?list=PL7DB3215F59FB91BE").name(),
                PlaylistInfo.PlaylistType.YT_PLAYLIST.name());
        assertEqual(
                ContentLoader.getInstance().detectPlaylistTypeFromUrl("https://video.blender.org/c/blender_channel/videos").name(),
                PlaylistInfo.PlaylistType.PT_CHANNEL.name());
        assertEqual(
                ContentLoader.getInstance().detectPlaylistTypeFromUrl("https://video.blender.org/c/blender_studio/videos").name(),
                PlaylistInfo.PlaylistType.PT_CHANNEL.name());
        assertEqual(
                ContentLoader.getInstance().detectPlaylistTypeFromUrl("https://video.blender.org/c/blender_open_movies/videos").name(),
                PlaylistInfo.PlaylistType.PT_CHANNEL.name());
        assertEqual(
                ContentLoader.getInstance().detectPlaylistTypeFromUrl("https://video.blender.org/a/blender/videos").name(),
                PlaylistInfo.PlaylistType.PT_USER.name());
        assertEqual(
                ContentLoader.getInstance().detectPlaylistTypeFromUrl("https://video.blender.org/w/p/sAwZBgB3jjWRp78v83gxHU?playlistPosition=1").name(),
                PlaylistInfo.PlaylistType.PT_PLAYLIST.name());
        assertEqual(
                ContentLoader.getInstance().detectPlaylistTypeFromUrl("https://video.blender.org/w/p/dzmMLL24PVKqxGws4TFCo7?playlistPosition=1").name(),
                PlaylistInfo.PlaylistType.PT_PLAYLIST.name());
        assertEqual(
                ContentLoader.getInstance().detectPlaylistTypeFromUrl("whatever").name(),
                PlaylistInfo.PlaylistType.YASHLANG_JSON_PLAYLIST.name());
    }
}
