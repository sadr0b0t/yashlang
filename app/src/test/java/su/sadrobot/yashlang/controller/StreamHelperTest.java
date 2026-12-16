package su.sadrobot.yashlang.controller;

import org.junit.Test;

import org.schabi.newpipe.DownloaderTestImpl;
import org.schabi.newpipe.extractor.MediaFormat;
import org.schabi.newpipe.extractor.NewPipe;
import org.schabi.newpipe.extractor.exceptions.ExtractionException;
import org.schabi.newpipe.extractor.stream.AudioStream;
import org.schabi.newpipe.extractor.stream.StreamExtractor;
import org.schabi.newpipe.extractor.stream.VideoStream;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import su.sadrobot.yashlang.ConfigOptions;

public class StreamHelperTest {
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

    private static boolean assertEqual(final List actual, final List expected) {
        //System.out.println(message + ": ");
        final boolean pass = actual.equals(expected);
        if (pass) {
            System.out.print("PASS: ");
        } else {
            System.out.print("FAIL: ");
        }
        System.out.println();
        System.out.print("actual: ");
        printStreamList(actual);
        System.out.println();
        System.out.print("expected: ");
        printStreamList(expected);
        System.out.println();

        return pass;
    }

    private static boolean assertNull(final Object actual) {
        //System.out.println(message + ": ");
        final boolean pass = actual == null;
        if (pass) {
            System.out.print("PASS: ");
        } else {
            System.out.print("FAIL: ");
        }
        System.out.println("test if actual value is NULL");

        return pass;
    }

    private static String streamToString(StreamHelper.StreamInfo stream) {
        return "[" + stream.getResolution() +
                (stream.isOnline() ? "" : " offline") +
                (stream.getStreamType() == StreamHelper.StreamType.BOTH ? " VIDEO+AUDIO" : "") +
                "]";
    }

    private static void printStreamList(final List<StreamHelper.StreamInfo> streamList) {
        for (final StreamHelper.StreamInfo stream : streamList) {
            System.out.print(streamToString(stream) + " ");
        }
    }

    private static void dumpVideoStreamInfo(final VideoStream stream) {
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

    private static void dumpAudioStreamInfo(final AudioStream stream) {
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

    @Test
    public void runAll() {
        // https://ru.wikipedia.org/wiki/480p
        // разрешение может быть указано как 480p или 480p60 (60 - количество кадров в секунду)
        System.out.println("480p60".replaceAll("p.*", "") );

        // вывести список потоков для ролика (не тест, требуется интернет)
        dumpSampleStreams();
        dumpSampleStreams2();
        dumpVideoStreamsFromPeerTube();

        testNextVideoPlaybackStreamMaxRes();
        testNextVideoPlaybackStreamMinRes();
        testNextVideoPlaybackStreamForRes();
        testSortVideoStreamsForRes();
        testSortAndFilterStreamsForBackgroundPlayback();
    }

    public static void dumpSampleStreams() {
        System.out.println("***** TEST: dumpSampleStreams *****");
        //printStreamsInfo();
        // Лунтик: есть несколько потоков с одинаковым форматом и одинаковым разрешением
        /// https://www.youtube.com/watch?v=4BkgG03EG7U
        final String itemUrl = "https://www.youtube.com/watch?v=4BkgG03EG7U";
        //final String itemUrl = "https://www.youtube.com/watch?v=5t4YzhKeI6A";
        //final String itemUrl = "https://mult.sadrobot.su/w/6bnGpropidecqT8spxbB9i";
        //final String itemUrl = "https://mult.sadrobot.su/videos/watch/6bnGpropidecqT8spxbB9i";

        try {
            // библиотека nanojson в build.gradle должна быть добавлена вот так:
            // testImplementation "com.github.TeamNewPipe:nanojson"
            // как в https://github.com/TeamNewPipe/NewPipeExtractor/blob/dev/extractor/build.gradle
            // иначе будет NullPointer в процессе экстракта потоков
            final StreamHelper.StreamSources streamSources = ContentLoader.getInstance().extractStreams(itemUrl);
            for (final StreamHelper.StreamInfo stream : streamSources.getVideoStreams()) {
                System.out.println(stream.getResolution() + " " +
                        stream.getFormatName() + " " +
                        stream.getStreamType());
            }
            for (final StreamHelper.StreamInfo stream : streamSources.getAudioStreams()) {
                System.out.println(stream.getResolution() + " " +
                        stream.getFormatName() + " " +
                        stream.getStreamType());
            }

            // для https://www.youtube.com/watch?v=4BkgG03EG7U
            // получаем:
            // 1080p WebM VIDEO
            // 1080p MPEG-4 VIDEO
            // 720p WebM VIDEO
            // 720p MPEG-4 VIDEO
            // 720p MPEG-4 BOTH
            // 480p WebM VIDEO
            // 480p MPEG-4 VIDEO
            // 360p WebM VIDEO
            // 360p MPEG-4 VIDEO
            // 360p MPEG-4 BOTH
            // 240p WebM VIDEO
            // 240p MPEG-4 VIDEO
            // 144p WebM VIDEO
            // 144p MPEG-4 VIDEO
            // 144p 3GPP BOTH
            // null m4a AUDIO
            // null m4a AUDIO
            // null WebM Opus AUDIO
            // null WebM Opus AUDIO
            // null WebM Opus AUDIO
        } catch (ExtractionException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void dumpSampleStreams2() {
        System.out.println("***** TEST: dumpSampleStreams2 *****");
        final String itemUrl = "https://www.youtube.com/watch?v=4BkgG03EG7U";
        //final String itemUrl = "https://mult.sadrobot.su/videos/watch/6bnGpropidecqT8spxbB9i";
        try {
            NewPipe.init(DownloaderTestImpl.getInstance());
            final StreamExtractor extractor = ContentLoader.getInstance().getStreamExtractor(itemUrl);
            extractor.fetchPage();

            for (final VideoStream stream : extractor.getVideoStreams()) {
                System.out.println(stream.getResolution() + " " +
                        stream.getFormat().getName() + " " +
                        stream.getFormat().getMimeType() + " " +
                        stream.getFormat().getSuffix());
            }
            System.out.println();
            for (final VideoStream stream : extractor.getVideoOnlyStreams()) {
                System.out.println(stream.getResolution() + " " +
                        stream.getFormat().getName() + " " +
                        stream.getFormat().getMimeType() + " " +
                        stream.getFormat().getSuffix());
            }
            System.out.println();
            for (final AudioStream stream : extractor.getAudioStreams()) {
                System.out.println(stream.getBitrate() + " " +
                        stream.getFormat().getName() + " " +
                        stream.getFormat().getMimeType() + " " +
                        stream.getFormat().getSuffix());
            }

            // для: https://www.youtube.com/watch?v=4BkgG03EG7U
            // 144p 3GPP video/3gpp 3gp
            // 360p MPEG-4 video/mp4 mp4
            // 720p MPEG-4 video/mp4 mp4
            // 1080p MPEG-4 video/mp4 mp4
            // 1080p WebM video/webm webm
            //
            // 720p MPEG-4 video/mp4 mp4
            // 720p WebM video/webm webm
            // 480p MPEG-4 video/mp4 mp4
            // 480p WebM video/webm webm
            // 360p MPEG-4 video/mp4 mp4
            // 360p WebM video/webm webm
            // 240p MPEG-4 video/mp4 mp4
            // 240p WebM video/webm webm
            // 144p MPEG-4 video/mp4 mp4
            // 144p WebM video/webm webm
            //
            // 50001 m4a audio/mp4 m4a
            // 130461 m4a audio/mp4 m4a
            // 62153 WebM Opus audio/webm webm
            // 81639 WebM Opus audio/webm webm
            // 155264 WebM Opus audio/webm webm

            // для https://mult.sadrobot.su/videos/watch/6bnGpropidecqT8spxbB9i
            // 720p MPEG-4 video/mp4 mp4
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void dumpVideoStreamsFromPeerTube() {
        System.out.println("***** TEST: dumpVideoStreamFromPeerTube *****");
        try {
            // здесь есть потоки с неопределенной длительностью
            // Charge - Blender Open Movie
            final String itemUrl = "https://video.blender.org/videos/watch/04da454b-9893-4184-98f3-248d00625efe";
            // здесь есть отдельная аудио-дорожка
            // Making Of Sintel - Blender Open Movie
            //final String itemUrl = "https://video.blender.org/videos/watch/6a12c7a4-6c0f-46db-a5fd-e212a83661f8";

            // Charge - Blender Open Movie
            // https://video.blender.org/videos/watch/04da454b-9893-4184-98f3-248d00625efe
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

            // Making Of Sintel - Blender Open Movie
            // https://video.blender.org/videos/watch/6a12c7a4-6c0f-46db-a5fd-e212a83661f8
            // ...
            // audio streams:
            // stream.url=https://video.blender.org/object-storage/web_videos/8dfcceba-5d13-48df-8c6d-1a6f1acee476-0.mp4
            // stream.format.name=MPEG-4
            // stream.format.mime=video/mp4
            // stream.format.suffix=mp4
            // stream.quality=null
            // stream.codec=null
            // stream.bitrate=0
            // stream.initstart=0
            // stream.initend=0
            // stream.itag=-1
            // stream.itagitem=null
            // stream.url=https://video.blender.org/lazy-static/torrents/ea925081-9857-476d-8f27-533dfc963c2a-0.torrent
            // stream.format.name=MPEG-4
            // stream.format.mime=video/mp4
            // stream.format.suffix=mp4
            // stream.quality=null
            // stream.codec=null
            // stream.bitrate=0
            // stream.initstart=0
            // stream.initend=0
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

    public static void testNextVideoPlaybackStreamMaxRes() {
        System.out.println("***** TEST: testNextVideoPlaybackStreamMaxRes *****");

        final List<StreamHelper.StreamInfo> videoSources1 = new ArrayList<>();
        videoSources1.add(new StreamHelper.StreamInfo(
                new VideoStream.Builder().setResolution("1080p").
                        setMediaFormat(MediaFormat.MPEG_4).setId(VideoStream.ID_UNKNOWN).
                        setContent("urll", true).setIsVideoOnly(true).build()));
        videoSources1.add(new StreamHelper.StreamInfo(
                new VideoStream.Builder().setResolution("480p").
                        setMediaFormat(MediaFormat.MPEG_4).setId(VideoStream.ID_UNKNOWN).
                        setContent("urll", true).setIsVideoOnly(true).build()));
        videoSources1.add(new StreamHelper.StreamInfo(
                new VideoStream.Builder().setResolution("360p").
                        setMediaFormat(MediaFormat.MPEG_4).setId(VideoStream.ID_UNKNOWN).
                        setContent("urll", true).setIsVideoOnly(true).build()));
        videoSources1.add(new StreamHelper.StreamInfo(
                new VideoStream.Builder().setResolution("240p").
                        setMediaFormat(MediaFormat.MPEG_4).setId(VideoStream.ID_UNKNOWN).
                        setContent("urll", true).setIsVideoOnly(true).build()));
        videoSources1.add(new StreamHelper.StreamInfo(
                new VideoStream.Builder().setResolution("144p").
                        setMediaFormat(MediaFormat.MPEG_4).setId(VideoStream.ID_UNKNOWN).
                        setContent("urll", true).setIsVideoOnly(true).build()));

        StreamHelper.StreamInfo nextStream;
        nextStream = StreamHelper.getNextVideoPlaybackStreamMaxRes(videoSources1, null);
        assertEqual(nextStream.getResolution(), "1080p");

        nextStream = StreamHelper.getNextVideoPlaybackStreamMaxRes(videoSources1, nextStream);
        assertEqual(nextStream.getResolution(), "480p");

        nextStream = StreamHelper.getNextVideoPlaybackStreamMaxRes(videoSources1, nextStream);
        assertEqual(nextStream.getResolution(), "360p");

        nextStream = StreamHelper.getNextVideoPlaybackStreamMaxRes(videoSources1, nextStream);
        assertEqual(nextStream.getResolution(), "240p");

        nextStream = StreamHelper.getNextVideoPlaybackStreamMaxRes(videoSources1, nextStream);
        assertEqual(nextStream.getResolution(), "144p");

        nextStream = StreamHelper.getNextVideoPlaybackStreamMaxRes(videoSources1, nextStream);
        assertNull(nextStream);
    }

    public static void testNextVideoPlaybackStreamMinRes() {
        System.out.println("***** TEST: testNextVideoPlaybackStreamMinRes *****");

        final List<StreamHelper.StreamInfo> videoSources1 = new ArrayList<>();
        videoSources1.add(new StreamHelper.StreamInfo(
                new VideoStream.Builder().setResolution("1080p").
                        setMediaFormat(MediaFormat.MPEG_4).setId(VideoStream.ID_UNKNOWN).
                        setContent("urll", true).setIsVideoOnly(true).build()));
        videoSources1.add(new StreamHelper.StreamInfo(
                new VideoStream.Builder().setResolution("480p").
                        setMediaFormat(MediaFormat.MPEG_4).setId(VideoStream.ID_UNKNOWN).
                        setContent("urll", true).setIsVideoOnly(true).build()));
        videoSources1.add(new StreamHelper.StreamInfo(
                new VideoStream.Builder().setResolution("360p").
                        setMediaFormat(MediaFormat.MPEG_4).setId(VideoStream.ID_UNKNOWN).
                        setContent("urll", true).setIsVideoOnly(true).build()));
        videoSources1.add(new StreamHelper.StreamInfo(
                new VideoStream.Builder().setResolution("240p").
                        setMediaFormat(MediaFormat.MPEG_4).setId(VideoStream.ID_UNKNOWN).
                        setContent("urll", true).setIsVideoOnly(true).build()));
        videoSources1.add(new StreamHelper.StreamInfo(
                new VideoStream.Builder().setResolution("144p").
                        setMediaFormat(MediaFormat.MPEG_4).setId(VideoStream.ID_UNKNOWN).
                        setContent("urll", true).setIsVideoOnly(true).build()));

        StreamHelper.StreamInfo nextStream;
        nextStream = StreamHelper.getNextVideoPlaybackStreamMinRes(videoSources1, null);
        assertEqual(nextStream.getResolution(), "144p");

        nextStream = StreamHelper.getNextVideoPlaybackStreamMinRes(videoSources1, nextStream);
        assertEqual(nextStream.getResolution(), "240p");

        nextStream = StreamHelper.getNextVideoPlaybackStreamMinRes(videoSources1, nextStream);
        assertEqual(nextStream.getResolution(), "360p");

        nextStream = StreamHelper.getNextVideoPlaybackStreamMinRes(videoSources1, nextStream);
        assertEqual(nextStream.getResolution(), "480p");

        nextStream = StreamHelper.getNextVideoPlaybackStreamMinRes(videoSources1, nextStream);
        assertEqual(nextStream.getResolution(), "1080p");

        nextStream = StreamHelper.getNextVideoPlaybackStreamMinRes(videoSources1, nextStream);
        assertNull(nextStream);
    }

    public static void testNextVideoPlaybackStreamForRes() {
        System.out.println("***** TEST: testNextVideoPlaybackStreamForRes *****");

        // video sources list - v1
        final List<StreamHelper.StreamInfo> videoSources1 = new ArrayList<>();
        videoSources1.add(new StreamHelper.StreamInfo(
                new VideoStream.Builder().setResolution("1080p").
                        setMediaFormat(MediaFormat.MPEG_4).setId(VideoStream.ID_UNKNOWN).
                        setContent("urll", true).setIsVideoOnly(true).build()));
        videoSources1.add(new StreamHelper.StreamInfo(
                new VideoStream.Builder().setResolution("480p60").
                        setMediaFormat(MediaFormat.MPEG_4).setId(VideoStream.ID_UNKNOWN).
                        setContent("urll", true).setIsVideoOnly(true).build()));
        // пусть этого варианта нет в списке
        //videoSources1.add(new VideoStream("urll", MediaFormat.MPEG_4, "360p"));
        videoSources1.add(new StreamHelper.StreamInfo(
                new VideoStream.Builder().setResolution("240p").
                        setMediaFormat(MediaFormat.MPEG_4).setId(VideoStream.ID_UNKNOWN).
                        setContent("urll", true).setIsVideoOnly(true).build()));
        videoSources1.add(new StreamHelper.StreamInfo(
                new VideoStream.Builder().setResolution("144p").
                        setMediaFormat(MediaFormat.MPEG_4).setId(VideoStream.ID_UNKNOWN).
                        setContent("urll", true).setIsVideoOnly(true).build()));

        StreamHelper.StreamInfo nextStream;

        // ***** TEST-0 *****
        // выбор первого элемента
        // проверка точного совпадения
        nextStream = StreamHelper.getNextVideoPlaybackStreamForRes("480p",
                ConfigOptions.VideoStreamSelectPreferRes.HIGHER_RES, videoSources1, null);
        assertEqual(nextStream.getResolution(), "480p60");

        nextStream = StreamHelper.getNextVideoPlaybackStreamForRes("1080p",
                ConfigOptions.VideoStreamSelectPreferRes.HIGHER_RES, videoSources1, null);
        assertEqual(nextStream.getResolution(), "1080p");

        nextStream = StreamHelper.getNextVideoPlaybackStreamForRes("1081p",
                ConfigOptions.VideoStreamSelectPreferRes.HIGHER_RES, videoSources1, null);
        assertEqual(nextStream.getResolution(), "1080p");


        nextStream = StreamHelper.getNextVideoPlaybackStreamForRes("480p",
                ConfigOptions.VideoStreamSelectPreferRes.LOWER_RES, videoSources1, null);
        assertEqual(nextStream.getResolution(), "480p60");

        nextStream = StreamHelper.getNextVideoPlaybackStreamForRes("144p",
                ConfigOptions.VideoStreamSelectPreferRes.LOWER_RES, videoSources1, null);
        assertEqual(nextStream.getResolution(), "144p");

        nextStream = StreamHelper.getNextVideoPlaybackStreamForRes("140p",
                ConfigOptions.VideoStreamSelectPreferRes.LOWER_RES, videoSources1, null);
        assertEqual(nextStream.getResolution(), "144p");

        // ***** TEST-1 *****
        // Последовательный выбор элементов
        // предпочитать видео с более высоким разрешением, следующее за текущим
        // здесь в настройках указано разрешение, которого нет в списке
        nextStream = StreamHelper.getNextVideoPlaybackStreamForRes("360p",
                ConfigOptions.VideoStreamSelectPreferRes.HIGHER_RES, videoSources1, null);
        assertEqual(nextStream.getResolution(), "480p60");

        nextStream = StreamHelper.getNextVideoPlaybackStreamForRes("360p",
                ConfigOptions.VideoStreamSelectPreferRes.HIGHER_RES, videoSources1, nextStream);
        assertEqual(nextStream.getResolution(), "1080p");

        nextStream = StreamHelper.getNextVideoPlaybackStreamForRes("360p",
                ConfigOptions.VideoStreamSelectPreferRes.HIGHER_RES, videoSources1, nextStream);
        assertEqual(nextStream.getResolution(), "240p");

        nextStream = StreamHelper.getNextVideoPlaybackStreamForRes("360p",
                ConfigOptions.VideoStreamSelectPreferRes.HIGHER_RES, videoSources1, nextStream);
        assertEqual(nextStream.getResolution(), "144p");

        nextStream = StreamHelper.getNextVideoPlaybackStreamForRes("360p",
                ConfigOptions.VideoStreamSelectPreferRes.HIGHER_RES, videoSources1, nextStream);
        assertNull(nextStream);

        // ***** TEST-2 *****
        // Последовательный выбор элементов:
        // предпочитать видео с более низким разрешением, следующее за текущим
        // здесь в настройках указано разрешение, которого нет в списке
        nextStream = StreamHelper.getNextVideoPlaybackStreamForRes("360p",
                ConfigOptions.VideoStreamSelectPreferRes.LOWER_RES, videoSources1, null);
        assertEqual(nextStream.getResolution(), "240p");

        nextStream = StreamHelper.getNextVideoPlaybackStreamForRes("360p",
                ConfigOptions.VideoStreamSelectPreferRes.LOWER_RES, videoSources1, nextStream);
        assertEqual(nextStream.getResolution(), "144p");

        nextStream = StreamHelper.getNextVideoPlaybackStreamForRes("360p",
                ConfigOptions.VideoStreamSelectPreferRes.LOWER_RES, videoSources1, nextStream);
        assertEqual(nextStream.getResolution(), "480p60");

        nextStream = StreamHelper.getNextVideoPlaybackStreamForRes("360p",
                ConfigOptions.VideoStreamSelectPreferRes.LOWER_RES, videoSources1, nextStream);
        assertEqual(nextStream.getResolution(), "1080p");

        nextStream = StreamHelper.getNextVideoPlaybackStreamForRes("360p",
                ConfigOptions.VideoStreamSelectPreferRes.LOWER_RES, videoSources1, nextStream);
        assertNull(nextStream);
    }

    public static void testSortVideoStreamsForRes() {
        System.out.println("***** TEST: testSortVideoStreamsForRes *****");
        // Этот вариант лучше, чем testNextVideoPlaybackStreamForRes , т.к. сразу видно порядок выборки потоков
        // (это стало возможжно, т.к. перевел алгоритм выборки потоков на механизм предварительной сортировки).
        // но исходные тесты пусть тоже останутся просто так для истории

        final StreamHelper.StreamInfo stream_r1080p_vid_online = new StreamHelper.StreamInfo(
                StreamHelper.StreamType.VIDEO, true, "1080p",
                "whatever_quality", "whatever_formatName", "whatever_formatMimeType",
                "whatever_formatSuffix", "whatever_url");
        final StreamHelper.StreamInfo stream_r1080p_both_online = new StreamHelper.StreamInfo(
                StreamHelper.StreamType.BOTH, true, "1080p",
                "whatever_quality", "whatever_formatName", "whatever_formatMimeType",
                "whatever_formatSuffix", "whatever_url");
        final StreamHelper.StreamInfo stream_r480p60_vid_online = new StreamHelper.StreamInfo(
                StreamHelper.StreamType.VIDEO, true, "480p60",
                "whatever_quality", "whatever_formatName", "whatever_formatMimeType",
                "whatever_formatSuffix", "whatever_url");
        final StreamHelper.StreamInfo stream_r360p_vid_online = new StreamHelper.StreamInfo(
                StreamHelper.StreamType.VIDEO, true, "360p",
                "whatever_quality", "whatever_formatName", "whatever_formatMimeType",
                "whatever_formatSuffix", "whatever_url");
        final StreamHelper.StreamInfo stream_r360p_both_online = new StreamHelper.StreamInfo(
                StreamHelper.StreamType.BOTH, true, "360p",
                "whatever_quality", "whatever_formatName", "whatever_formatMimeType",
                "whatever_formatSuffix", "whatever_url");
        final StreamHelper.StreamInfo stream_r360p_vid_offline = new StreamHelper.StreamInfo(
                StreamHelper.StreamType.VIDEO, false, "360p",
                "whatever_quality", "whatever_formatName", "whatever_formatMimeType",
                "whatever_formatSuffix", "whatever_url");
        final StreamHelper.StreamInfo stream_r240p_vid_online = new StreamHelper.StreamInfo(
                StreamHelper.StreamType.VIDEO, true, "240p",
                "whatever_quality", "whatever_formatName", "whatever_formatMimeType",
                "whatever_formatSuffix", "whatever_url");
        final StreamHelper.StreamInfo stream_r144p_vid_online = new StreamHelper.StreamInfo(
                StreamHelper.StreamType.VIDEO, true, "144p",
                "whatever_quality", "whatever_formatName", "whatever_formatMimeType",
                "whatever_formatSuffix", "whatever_url");
        final StreamHelper.StreamInfo stream_r144p_vid_offline = new StreamHelper.StreamInfo(
                StreamHelper.StreamType.VIDEO, false, "144p",
                "whatever_quality", "whatever_formatName", "whatever_formatMimeType",
                "whatever_formatSuffix", "whatever_url");

        final List<StreamHelper.StreamInfo> videoSources1 = new ArrayList<>();
        videoSources1.add(stream_r1080p_vid_online);
        videoSources1.add(stream_r1080p_both_online);
        videoSources1.add(stream_r480p60_vid_online);
        videoSources1.add(stream_r360p_vid_online);
        videoSources1.add(stream_r360p_both_online);
        videoSources1.add(stream_r360p_vid_offline);
        videoSources1.add(stream_r240p_vid_online);
        videoSources1.add(stream_r144p_vid_online);
        videoSources1.add(stream_r144p_vid_offline);

        List<StreamHelper.StreamInfo> sortedStreams;
        List<StreamHelper.StreamInfo> expectedStreams = new ArrayList<>();

        sortedStreams = StreamHelper.sortVideoStreamsForRes(
                "144p", ConfigOptions.VideoStreamSelectPreferRes.HIGHER_RES, videoSources1);
        System.out.print("prefer=HIGHER_RES, target=144p: ");
        for (final StreamHelper.StreamInfo stream : sortedStreams) {
            System.out.print(streamToString(stream) + " ");
        }
        System.out.println();
        expectedStreams.clear();
        expectedStreams.add(stream_r144p_vid_offline);
        expectedStreams.add(stream_r144p_vid_online);
        expectedStreams.add(stream_r240p_vid_online);
        expectedStreams.add(stream_r360p_vid_offline);
        expectedStreams.add(stream_r360p_both_online);
        expectedStreams.add(stream_r360p_vid_online);
        expectedStreams.add(stream_r480p60_vid_online);
        expectedStreams.add(stream_r1080p_both_online);
        expectedStreams.add(stream_r1080p_vid_online);
        assertEqual(sortedStreams, expectedStreams);


        System.out.println();
        sortedStreams = StreamHelper.sortVideoStreamsForRes(
                "240p", ConfigOptions.VideoStreamSelectPreferRes.HIGHER_RES, videoSources1);
        System.out.print("prefer=HIGHER_RES, target=240p: ");
        printStreamList(sortedStreams);
        System.out.println();
        expectedStreams.clear();
        expectedStreams.add(stream_r240p_vid_online);
        expectedStreams.add(stream_r360p_vid_offline);
        expectedStreams.add(stream_r360p_both_online);
        expectedStreams.add(stream_r360p_vid_online);
        expectedStreams.add(stream_r480p60_vid_online);
        expectedStreams.add(stream_r1080p_both_online);
        expectedStreams.add(stream_r1080p_vid_online);
        expectedStreams.add(stream_r144p_vid_offline);
        expectedStreams.add(stream_r144p_vid_online);
        assertEqual(sortedStreams, expectedStreams);

        System.out.println();
        sortedStreams = StreamHelper.sortVideoStreamsForRes(
                "360p", ConfigOptions.VideoStreamSelectPreferRes.HIGHER_RES, videoSources1);
        System.out.print("prefer=HIGHER_RES, target=360p: ");
        printStreamList(sortedStreams);
        System.out.println();
        expectedStreams.clear();
        expectedStreams.add(stream_r360p_vid_offline);
        expectedStreams.add(stream_r360p_both_online);
        expectedStreams.add(stream_r360p_vid_online);
        expectedStreams.add(stream_r480p60_vid_online);
        expectedStreams.add(stream_r1080p_both_online);
        expectedStreams.add(stream_r1080p_vid_online);
        expectedStreams.add(stream_r240p_vid_online);
        expectedStreams.add(stream_r144p_vid_offline);
        expectedStreams.add(stream_r144p_vid_online);
        assertEqual(sortedStreams, expectedStreams);


        System.out.println();
        sortedStreams = StreamHelper.sortVideoStreamsForRes(
                "480p", ConfigOptions.VideoStreamSelectPreferRes.HIGHER_RES, videoSources1);
        System.out.print("prefer=HIGHER_RES, target=480p: ");
        printStreamList(sortedStreams);
        System.out.println();
        expectedStreams.clear();
        expectedStreams.add(stream_r480p60_vid_online);
        expectedStreams.add(stream_r1080p_both_online);
        expectedStreams.add(stream_r1080p_vid_online);
        expectedStreams.add(stream_r360p_vid_offline);
        expectedStreams.add(stream_r360p_both_online);
        expectedStreams.add(stream_r360p_vid_online);
        expectedStreams.add(stream_r240p_vid_online);
        expectedStreams.add(stream_r144p_vid_offline);
        expectedStreams.add(stream_r144p_vid_online);
        assertEqual(sortedStreams, expectedStreams);


        System.out.println();
        sortedStreams = StreamHelper.sortVideoStreamsForRes(
                "1080p", ConfigOptions.VideoStreamSelectPreferRes.HIGHER_RES, videoSources1);
        System.out.print("prefer=HIGHER_RES, target=1080p: ");
        printStreamList(sortedStreams);
        System.out.println();
        expectedStreams.clear();
        expectedStreams.add(stream_r1080p_both_online);
        expectedStreams.add(stream_r1080p_vid_online);
        expectedStreams.add(stream_r480p60_vid_online);
        expectedStreams.add(stream_r360p_vid_offline);
        expectedStreams.add(stream_r360p_both_online);
        expectedStreams.add(stream_r360p_vid_online);
        expectedStreams.add(stream_r240p_vid_online);
        expectedStreams.add(stream_r144p_vid_offline);
        expectedStreams.add(stream_r144p_vid_online);
        assertEqual(sortedStreams, expectedStreams);


        System.out.println();
        sortedStreams = StreamHelper.sortVideoStreamsForRes(
                "144p", ConfigOptions.VideoStreamSelectPreferRes.LOWER_RES, videoSources1);
        System.out.print("prefer=LOWER_RES, target=144p: ");
        printStreamList(sortedStreams);
        System.out.println();
        expectedStreams.clear();
        expectedStreams.add(stream_r144p_vid_offline);
        expectedStreams.add(stream_r144p_vid_online);
        expectedStreams.add(stream_r240p_vid_online);
        expectedStreams.add(stream_r360p_vid_offline);
        expectedStreams.add(stream_r360p_both_online);
        expectedStreams.add(stream_r360p_vid_online);
        expectedStreams.add(stream_r480p60_vid_online);
        expectedStreams.add(stream_r1080p_both_online);
        expectedStreams.add(stream_r1080p_vid_online);
        assertEqual(sortedStreams, expectedStreams);

        System.out.println();
        sortedStreams = StreamHelper.sortVideoStreamsForRes(
                "240p", ConfigOptions.VideoStreamSelectPreferRes.LOWER_RES, videoSources1);
        System.out.print("prefer=LOWER_RES, target=240p: ");
        printStreamList(sortedStreams);
        System.out.println();
        expectedStreams.clear();
        expectedStreams.add(stream_r240p_vid_online);
        expectedStreams.add(stream_r144p_vid_offline);
        expectedStreams.add(stream_r144p_vid_online);
        expectedStreams.add(stream_r360p_vid_offline);
        expectedStreams.add(stream_r360p_both_online);
        expectedStreams.add(stream_r360p_vid_online);
        expectedStreams.add(stream_r480p60_vid_online);
        expectedStreams.add(stream_r1080p_both_online);
        expectedStreams.add(stream_r1080p_vid_online);
        assertEqual(sortedStreams, expectedStreams);

        System.out.println();
        sortedStreams = StreamHelper.sortVideoStreamsForRes(
                "360p", ConfigOptions.VideoStreamSelectPreferRes.LOWER_RES, videoSources1);
        System.out.print("prefer=LOWER_RES, target=360p: ");
        printStreamList(sortedStreams);
        System.out.println();
        expectedStreams.clear();
        expectedStreams.add(stream_r360p_vid_offline);
        expectedStreams.add(stream_r360p_both_online);
        expectedStreams.add(stream_r360p_vid_online);
        expectedStreams.add(stream_r240p_vid_online);
        expectedStreams.add(stream_r144p_vid_offline);
        expectedStreams.add(stream_r144p_vid_online);
        expectedStreams.add(stream_r480p60_vid_online);
        expectedStreams.add(stream_r1080p_both_online);
        expectedStreams.add(stream_r1080p_vid_online);
        assertEqual(sortedStreams, expectedStreams);

        System.out.println();
        sortedStreams = StreamHelper.sortVideoStreamsForRes(
                "480p", ConfigOptions.VideoStreamSelectPreferRes.LOWER_RES, videoSources1);
        System.out.print("prefer=LOWER_RES, target=480p: ");
        printStreamList(sortedStreams);
        System.out.println();
        expectedStreams.clear();
        expectedStreams.add(stream_r480p60_vid_online);
        expectedStreams.add(stream_r360p_vid_offline);
        expectedStreams.add(stream_r360p_both_online);
        expectedStreams.add(stream_r360p_vid_online);
        expectedStreams.add(stream_r240p_vid_online);
        expectedStreams.add(stream_r144p_vid_offline);
        expectedStreams.add(stream_r144p_vid_online);
        expectedStreams.add(stream_r1080p_both_online);
        expectedStreams.add(stream_r1080p_vid_online);
        assertEqual(sortedStreams, expectedStreams);

        System.out.println();
        sortedStreams = StreamHelper.sortVideoStreamsForRes(
                "1080p", ConfigOptions.VideoStreamSelectPreferRes.LOWER_RES, videoSources1);
        System.out.print("prefer=LOWER_RES, target=1080p: ");
        printStreamList(sortedStreams);
        System.out.println();
        expectedStreams.clear();
        expectedStreams.add(stream_r1080p_both_online);
        expectedStreams.add(stream_r1080p_vid_online);
        expectedStreams.add(stream_r480p60_vid_online);
        expectedStreams.add(stream_r360p_vid_offline);
        expectedStreams.add(stream_r360p_both_online);
        expectedStreams.add(stream_r360p_vid_online);
        expectedStreams.add(stream_r240p_vid_online);
        expectedStreams.add(stream_r144p_vid_offline);
        expectedStreams.add(stream_r144p_vid_online);
        assertEqual(sortedStreams, expectedStreams);
    }

    public static void testSortAndFilterStreamsForBackgroundPlayback() {
        System.out.println("***** TEST: testSortAndFilterStreamsForBackgroundPlayback *****");

        final StreamHelper.StreamInfo stream_r1080p_vid_online = new StreamHelper.StreamInfo(
                StreamHelper.StreamType.VIDEO, true, "1080p",
                "whatever_quality", "whatever_formatName", "whatever_formatMimeType",
                "whatever_formatSuffix", "whatever_url");
        final StreamHelper.StreamInfo stream_r1080p_both_online = new StreamHelper.StreamInfo(
                StreamHelper.StreamType.BOTH, true, "1080p",
                "whatever_quality", "whatever_formatName", "whatever_formatMimeType",
                "whatever_formatSuffix", "whatever_url");
        final StreamHelper.StreamInfo stream_r360p_both_online = new StreamHelper.StreamInfo(
                StreamHelper.StreamType.BOTH, true, "360p",
                "whatever_quality", "whatever_formatName", "whatever_formatMimeType",
                "whatever_formatSuffix", "whatever_url");
        final StreamHelper.StreamInfo stream_r1080p_both_offline = new StreamHelper.StreamInfo(
                StreamHelper.StreamType.BOTH, false, "1080p",
                "whatever_quality", "whatever_formatName", "whatever_formatMimeType",
                "whatever_formatSuffix", "whatever_url");
        final StreamHelper.StreamInfo stream_r360p_both_offline = new StreamHelper.StreamInfo(
                StreamHelper.StreamType.BOTH, false, "360p",
                "whatever_quality", "whatever_formatName", "whatever_formatMimeType",
                "whatever_formatSuffix", "whatever_url");
        final StreamHelper.StreamInfo stream_1000_audio_online = new StreamHelper.StreamInfo(
                StreamHelper.StreamType.AUDIO, true, "1000",
                "whatever_quality", "whatever_formatName", "whatever_formatMimeType",
                "whatever_formatSuffix", "whatever_url");
        final StreamHelper.StreamInfo stream_500_audio_online = new StreamHelper.StreamInfo(
                StreamHelper.StreamType.AUDIO, true, "500",
                "whatever_quality", "whatever_formatName", "whatever_formatMimeType",
                "whatever_formatSuffix", "whatever_url");
        final StreamHelper.StreamInfo stream_1000_audio_offline = new StreamHelper.StreamInfo(
                StreamHelper.StreamType.AUDIO, false, "1000",
                "whatever_quality", "whatever_formatName", "whatever_formatMimeType",
                "whatever_formatSuffix", "whatever_url");
        final StreamHelper.StreamInfo stream_500_audio_ofline = new StreamHelper.StreamInfo(
                StreamHelper.StreamType.AUDIO, false, "500",
                "whatever_quality", "whatever_formatName", "whatever_formatMimeType",
                "whatever_formatSuffix", "whatever_url");

        final List<StreamHelper.StreamInfo> videoSources1 = new ArrayList<>();
        videoSources1.add(stream_r1080p_vid_online);
        videoSources1.add(stream_r1080p_both_online);
        videoSources1.add(stream_r360p_both_online);
        videoSources1.add(stream_r1080p_both_offline);
        videoSources1.add(stream_r360p_both_offline);
        videoSources1.add(stream_1000_audio_online);
        videoSources1.add(stream_500_audio_online);
        videoSources1.add(stream_1000_audio_offline);
        videoSources1.add(stream_500_audio_ofline);

        List<StreamHelper.StreamInfo> sortedStreams;
        List<StreamHelper.StreamInfo> expectedStreams = new ArrayList<>();

        sortedStreams = StreamHelper.sortAndFilterStreamsForBackgroundPlayback(videoSources1);

        expectedStreams.add(stream_1000_audio_offline);
        expectedStreams.add(stream_500_audio_ofline);
        expectedStreams.add(stream_r360p_both_offline);
        expectedStreams.add(stream_r1080p_both_offline);
        expectedStreams.add(stream_1000_audio_online);
        expectedStreams.add(stream_500_audio_online);
        expectedStreams.add(stream_r360p_both_online);
        expectedStreams.add(stream_r1080p_both_online);

        assertEqual(sortedStreams, expectedStreams);
    }
}
