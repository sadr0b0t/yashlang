package su.sadrobot.yashlang.controller;

import org.junit.Test;

import org.json.JSONException;

import java.io.IOException;
import java.util.List;

import su.sadrobot.yashlang.model.PlaylistInfo;
import su.sadrobot.yashlang.model.VideoItem;

public class DataIOTest {

    @Test
    public void runAll() {
        testLoadPlaylistsFromJSON();
        testLoadPlaylistInfoFromJSONLocal();
        testLoadVideoItemsFromJSON();
    }

    public static void testLoadPlaylistsFromJSON() {
        System.out.println("***** TEST: loadPlaylistsFromJSON *****");

        // src/main/res/raw vs src/main/assets
        // https://medium.com/mobile-app-development-publication/assets-or-resource-raw-folder-of-android-5bdc042570e0

        // ресурсы из res отсюда можно загружать просто так
        // ресурсы из assets просто так уже не загружаются (прилетает null)
        // чтобы загружал, в app/build.gradle добавили запись
        //    android {
        //        sourceSets {
        //            main {
        //                resources {
        //                    srcDirs 'src/main/assets'
        //                }
        //            }
        //        }
        //    }
        // (по ссылке немного не так настроено, но хоть какая подсказка, жесть, пипец, часа 4 просрал)
        // https://blog.codetitans.pl/post/howto-assets-android-unittest/

        // (для того, чтобы ресурс загружался внутри приложения, такая конструкция, возможно, не нужна,
        // но это не точно)

        // пути для ресурсов из res будут в духе:
        // /home/user/Android/Sdk/platforms/android-29/data/res/values/strings.xml
        // пути для ресурсов assets будут в духе:
        // /home/user/devel/yashlang/app/build/intermediates/java_res/debug/out/abc.json

        // интересно, что в первом случае в начале нужен слеш, а во втором - не нужен:
        //System.out.println(DataIOTest.class.getResource("/values/strings.xml"));
        //System.out.println(DataIOTest.class.getClassLoader().getResource("values/strings.xml"));
        //System.out.println(DataIOTest.class.getResource("/abc.json"));
        //System.out.println(DataIOTest.class.getClassLoader().getResource("abc.json"));

        // Пока не автотесты, а просто проверка, что загрузка файла работает
        try {
            final String loadedFileContent = DataIO.loadFromResource("/su/sadrobot/yashlang/data/recommended-playlists-test.json");

            final List<PlaylistInfo> loadedPlaylists = DataIO.loadPlaylistsFromJSON(loadedFileContent);
            for (final PlaylistInfo plInfo : loadedPlaylists) {
                System.out.println(plInfo.getName() + " " + plInfo.getUrl() + " " + PlaylistInfo.PlaylistType.valueOf(plInfo.getType()).name());
            }
        } catch (JSONException | IOException | RuntimeException e) {
            e.printStackTrace();
        }
    }

    public static void testLoadPlaylistInfoFromJSONLocal() {
        System.out.println("***** TEST: testLoadPlaylistInfoFromJSON: local playlist *****");

        // Пока не автотесты, а просто проверка, что загрузка файла работает
        // загрузка локального плейлиста - без поля url
        try {
            final String loadedFileContent = DataIO.loadFromResource("/su/sadrobot/yashlang/data/blender-open-movies-local-test.json");
            //final String loadedFileContent = DataIO.loadFromResource("/su/sadrobot/yashlang/data/blender-open-movies-4devel.json");

            final PlaylistInfo playlistInfo = DataIO.loadPlaylistInfoFromJSON(loadedFileContent);
            System.out.println("name: " + playlistInfo.getName());
            System.out.println("type: " + playlistInfo.getType());
            System.out.println("thumb_url: " + playlistInfo.getThumbUrl());
        } catch (JSONException | IOException | RuntimeException e) {
            e.printStackTrace();
        }
    }

    public static void testLoadVideoItemsFromJSON() {
        System.out.println("***** TEST: testLoadVideoItemsFromJSON *****");

        // Пока не автотесты, а просто проверка, что загрузка файла работает
        try {
            final String loadedFileContent = DataIO.loadFromResource("/su/sadrobot/yashlang/data/blender-open-movies-local-test.json");
            //final String loadedFileContent = DataIO.loadFromResource("/su/sadrobot/yashlang/data/blender-open-movies-4devel.json");

            final DataIO.PlaylistInfoWithVideoItems playlistInfoWithVideoItems = DataIO.loadVideoItemsFromJSON(loadedFileContent);
            final PlaylistInfo playlistInfo = playlistInfoWithVideoItems.getPlaylistInfo();
            System.out.println("playlist.name: " + playlistInfo.getName());
            System.out.println("playlist.type: " + playlistInfo.getType());
            System.out.println("playlist.thumb_url: " + playlistInfo.getThumbUrl());

            final List<VideoItem> videoItems = playlistInfoWithVideoItems.getVideoItems();
            for (final VideoItem videoItem : videoItems) {
                System.out.println("video.name: " + videoItem.getName());
                System.out.println("video.itemUrl: " + videoItem.getItemUrl());
                System.out.println("video.thumbUrl: " + videoItem.getThumbUrl());

                final StreamHelper.StreamSources streamSources = videoItem.getStreamSources();
                System.out.println("video streams: " + streamSources.getVideoStreams().size());
                for (final StreamHelper.StreamInfo streamInfo : streamSources.getVideoStreams()) {
                    System.out.println("stream.streamType: " + streamInfo.getStreamType().name());
                    System.out.println("stream.formatName: " + streamInfo.getFormatName());
                    System.out.println("stream.formatSuffix: " + streamInfo.getFormatSuffix());
                    System.out.println("stream.resolution: " + streamInfo.getResolution());
                    System.out.println("stream.url: " + streamInfo.getUrl());
                }

                System.out.println("audio streams: " + streamSources.getAudioStreams().size());
                for (final StreamHelper.StreamInfo streamInfo : streamSources.getAudioStreams()) {
                    System.out.println("stream.streamType: " + streamInfo.getStreamType().name());
                    System.out.println("stream.formatName: " + streamInfo.getFormatName());
                    System.out.println("stream.formatSuffix: " + streamInfo.getFormatSuffix());
                    System.out.println("stream.resolution: " + streamInfo.getResolution());
                    System.out.println("stream.url: " + streamInfo.getUrl());
                }
            }

        } catch (JSONException | IOException | RuntimeException e) {
            e.printStackTrace();
        }
    }
}
