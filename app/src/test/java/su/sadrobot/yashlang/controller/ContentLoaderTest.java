package su.sadrobot.yashlang.controller;

import org.junit.Test;
import org.schabi.newpipe.DownloaderTestImpl;
import org.schabi.newpipe.extractor.NewPipe;
import org.schabi.newpipe.extractor.stream.AudioStream;
import org.schabi.newpipe.extractor.stream.StreamExtractor;
import org.schabi.newpipe.extractor.stream.VideoStream;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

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
        dumpVideoStreamFromPeerTube();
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

    public static void dumpVideoStreamFromPeerTube() {
        System.out.println("***** TEST: dumpVideoStreamFromPeerTube *****");
        try {
            // здесь есть потоки с неопределенной длительностью
            final String itemUrl = "https://video.blender.org/videos/watch/04da454b-9893-4184-98f3-248d00625efe";
            // для 720p
            // stream.resolution=720p
            // выдает url:
            // stream.url=https://video.blender.org/object-storage/web_videos/70528f27-fd51-479f-8146-abb5a7a81fff-720.mp4
            // stream.url=https://video.blender.org/lazy-static/torrents/5a62b425-4873-4738-891c-76d78493fd9d-720.torrent
            // stream.url=https://video.blender.org/object-storage/streaming_playlists/hls/04da454b-9893-4184-98f3-248d00625efe/3a70cab5-c349-43ff-94b3-2b489d0d2eea-720-fragmented.mp4
            // stream.url=https://video.blender.org/object-storage/streaming_playlists/hls/04da454b-9893-4184-98f3-248d00625efe/3a70cab5-c349-43ff-94b3-2b489d0d2eea-720.m3u8
            // stream.url=https://video.blender.org/lazy-static/torrents/6edb7208-e0ef-46c7-9c88-3312cf089911-720-hls.torrent
            // остальные поля идентичные во всех потоках
            // stream.format.name=MPEG-4
            // stream.format.mime=video/mp4
            // stream.format.suffix=mp4
            // stream.quality=null
            // stream.codec=null
            // stream.resolution=720p
            // stream.bitrate=0
            // stream.initstart=0
            // stream.initend=0
            // stream.fps=0
            // stream.width=0
            // stream.height=0
            // stream.itag=-1
            // stream.itagitem=null
            NewPipe.init(DownloaderTestImpl.getInstance());
            final StreamExtractor extractor = ContentLoader.getInstance().getStreamExtractor(itemUrl);
            extractor.fetchPage();

            final List<VideoStream> _videoStreams = new ArrayList<>();
            final List<VideoStream> _videoOnlyStreams = new ArrayList<>();

            _videoStreams.addAll(extractor.getVideoStreams());
            _videoOnlyStreams.addAll(extractor.getVideoOnlyStreams());

            Collections.sort(_videoStreams, new Comparator<VideoStream>() {
                @Override
                public int compare(final VideoStream vs1, final VideoStream vs2) {
                    // отсортируем по качеству (численно) по убыванию
                    return Integer.valueOf(vs1.getResolution().replaceAll("p.*", "")).compareTo(
                            Integer.valueOf(vs2.getResolution().replaceAll("p.*", "")));
                }
            });
            Collections.reverse(_videoStreams);

            Collections.sort(_videoOnlyStreams, new Comparator<VideoStream>() {
                @Override
                public int compare(final VideoStream vs1, final VideoStream vs2) {
                    // отсортируем по качеству (численно) по убыванию
                    return Integer.valueOf(vs1.getResolution().replaceAll("p.*", "")).compareTo(
                            Integer.valueOf(vs2.getResolution().replaceAll("p.*", "")));
                }
            });
            Collections.reverse(_videoStreams);

            System.out.println("video streams:");
            for (final VideoStream videoStream : _videoStreams) {
                dumpVideoStreamInfo(videoStream);
                System.out.println();
            }

            System.out.println("video only streams:");
            for (final VideoStream videoStream : _videoOnlyStreams) {
                dumpVideoStreamInfo(videoStream);
                System.out.println();
            }

            System.out.println("audio streams:");
            for (final AudioStream audioStream : extractor.getAudioStreams()) {
                dumpAudioStreamInfo(audioStream);
                System.out.println();
            }
        } catch (final Exception e) {
            e.printStackTrace();
        }
    }

    public static void dumpVideoStreamInfo(final VideoStream stream) {
        System.out.println("stream.url=" + stream.getUrl());
        System.out.println("stream.format.name=" + stream.getFormat().getName());
        System.out.println("stream.format.mime=" + stream.getFormat().getMimeType());
        System.out.println("stream.format.suffix=" + stream.getFormat().getSuffix());
        System.out.println("stream.quality=" + stream.getQuality());
        System.out.println("stream.codec=" + stream.getCodec());
        System.out.println("stream.resolution=" + stream.getResolution());
        System.out.println("stream.bitrate=" + stream.getBitrate());
        System.out.println("stream.initstart=" + stream.getInitStart());
        System.out.println("stream.initend=" + stream.getInitEnd());
        System.out.println("stream.fps=" + stream.getFps());
        System.out.println("stream.width=" + stream.getWidth());
        System.out.println("stream.height=" + stream.getHeight());

        System.out.println("stream.itag=" + stream.getItag());
        if (stream.getItagItem() == null) {
            System.out.println("stream.itagitem=null");
        } else {
            System.out.println("stream.itagitem.codec=" + stream.getItagItem().getCodec());
            System.out.println("stream.itagitem.xtags=" + stream.getItagItem().getXtags());
            System.out.println("stream.itagitem.contentlength=" + stream.getItagItem().getContentLength());
            System.out.println("stream.itagitem.mediaformat.mime=" + stream.getItagItem().getMediaFormat().getMimeType());
        }
    }

    public static void dumpAudioStreamInfo(final AudioStream stream) {
        System.out.println("stream.url=" + stream.getUrl());
        System.out.println("stream.format.name=" + stream.getFormat().getName());
        System.out.println("stream.format.mime=" + stream.getFormat().getMimeType());
        System.out.println("stream.format.suffix=" + stream.getFormat().getSuffix());
        System.out.println("stream.quality=" + stream.getQuality());
        System.out.println("stream.codec=" + stream.getCodec());
        System.out.println("stream.bitrate=" + stream.getBitrate());
        System.out.println("stream.initstart=" + stream.getInitStart());
        System.out.println("stream.initend=" + stream.getInitEnd());

        System.out.println("stream.itag=" + stream.getItag());
        if (stream.getItagItem() == null) {
            System.out.println("stream.itagitem=null");
        } else {
            System.out.println("stream.itagitem.codec=" + stream.getItagItem().getCodec());
            System.out.println("stream.itagitem.xtags=" + stream.getItagItem().getXtags());
            System.out.println("stream.itagitem.contentlength=" + stream.getItagItem().getContentLength());
            System.out.println("stream.itagitem.mediaformat.mime=" + stream.getItagItem().getMediaFormat().getMimeType());
        }
    }
}
