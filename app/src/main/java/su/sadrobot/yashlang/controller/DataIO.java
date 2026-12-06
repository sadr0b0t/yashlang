package su.sadrobot.yashlang.controller;

/*
 * Copyright (C) Anton Moiseev 2021 <github.com/sadr0b0t>
 *
 * YaShlang is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * YaShlang is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with YaShlang. If not, see <http://www.gnu.org/licenses/>.
 */

import android.content.Context;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import su.sadrobot.yashlang.ConfigOptions;
import su.sadrobot.yashlang.model.PlaylistInfo;
import su.sadrobot.yashlang.model.Profile;
import su.sadrobot.yashlang.model.VideoDatabase;
import su.sadrobot.yashlang.model.VideoItem;

public class DataIO {
    public static class PlaylistInfoWithVideoItems {
        private final PlaylistInfo playlistInfo;
        private final List<VideoItem> videoItems = new ArrayList<>();

        public PlaylistInfoWithVideoItems(final PlaylistInfo playlistInfo, final List<VideoItem> videoItems) {
            this.playlistInfo = playlistInfo;
            if (videoItems != null) {
                this.videoItems.addAll(videoItems);
            }
        }

        public PlaylistInfo getPlaylistInfo() {
            return playlistInfo;
        }

        public List<VideoItem> getVideoItems() {
            return videoItems;
        }
    }

    public static String exportPlaylistsToMarkdownOrYtdlScript(
            final Context context,
            final boolean exportYtdlScript,
            final boolean exportPlaylistList,
            final boolean exportOnlyEnabledPlaylists1,
            final boolean exportProfiles,
            final boolean exportPlaylistItems,
            final boolean exportOnlyEnabledPlaylists2,
            final boolean exportSkipBlocked,
            final boolean exportPlaylistItemsNames,
            final boolean exportPlaylistItemsUrls,
            final boolean exportStarred,
            final boolean exportBlacklist) {
        final StringBuilder stringBuilder = new StringBuilder();

        if (exportYtdlScript) {
            stringBuilder.append("#!/bin/sh").append("\n");
        }

        if (exportPlaylistList && !exportYtdlScript) {
            stringBuilder.append("# Playlists").append("\n");

            final List<PlaylistInfo> playlists = exportOnlyEnabledPlaylists1 ?
                    VideoDatabase.getDbInstance(context).playlistInfoDao().getEnabled() :
                    VideoDatabase.getDbInstance(context).playlistInfoDao().getAll();

            for (final PlaylistInfo plInfo : playlists) {
                stringBuilder.append("[").append(plInfo.getName()).append("]");
                stringBuilder.append("(").append(plInfo.getUrl()).append(")");
                stringBuilder.append("  \n");
            }
            stringBuilder.append("  \n");
        }

        if (exportProfiles && !exportYtdlScript) {
            stringBuilder.append("# Profiles").append("\n");

            final List<Profile> profiles = VideoDatabase.getDbInstance(context).
                    profileDao().getAll();
            for (final Profile profile : profiles) {
                stringBuilder.append("## ").append(profile.getName()).append("\n");

                final List<PlaylistInfo> playlists = VideoDatabase.getDbInstance(context).
                        profileDao().getProfilePlaylists(profile.getId());

                for (final PlaylistInfo plInfo : playlists) {
                    stringBuilder.append("[").append(plInfo.getName()).append("]");
                    stringBuilder.append("(").append(plInfo.getUrl()).append(")");
                    stringBuilder.append("  \n");
                }
            }

            stringBuilder.append("  \n");
        }

        if (exportPlaylistItems) {
            stringBuilder.append("# Playlists with items").append("\n");

            final List<PlaylistInfo> playlists = exportOnlyEnabledPlaylists2 ?
                    VideoDatabase.getDbInstance(context).playlistInfoDao().getEnabled() :
                    VideoDatabase.getDbInstance(context).playlistInfoDao().getAll();

            for (final PlaylistInfo plInfo : playlists) {
                stringBuilder.append("# ");
                stringBuilder.append("[").append(plInfo.getName()).append("]");
                stringBuilder.append("(").append(plInfo.getUrl()).append(")");
                stringBuilder.append("\n");

                final List<VideoItem> videoItems = exportSkipBlocked ?
                        VideoDatabase.getDbInstance(context).
                                videoItemPubListsDefaultDao().getByPlaylist(plInfo.getId()) :
                        VideoDatabase.getDbInstance(context).
                                videoItemDao().getByPlaylistAll(plInfo.getId());
                for (final VideoItem videoItem : videoItems) {

                    if (exportYtdlScript) {
                        stringBuilder.append("youtube-dl " + videoItem.getItemUrl());
                        stringBuilder.append("\n");
                    } else if (exportPlaylistItemsNames && exportPlaylistItemsUrls) {
                        stringBuilder.append("[").append(videoItem.getName()).append("]");
                        stringBuilder.append("(").append(videoItem.getItemUrl()).append(")");
                        stringBuilder.append("  \n");
                    } else if (exportPlaylistItemsNames) {
                        stringBuilder.append(videoItem.getName());
                        stringBuilder.append("  \n");
                    } else if (exportPlaylistItemsUrls) {
                        stringBuilder.append(videoItem.getItemUrl());
                        stringBuilder.append("  \n");
                    }
                }
                stringBuilder.append("  \n");
            }
        }

        if (exportStarred) {
            stringBuilder.append("# Starred").append("\n");

            final List<VideoItem> videoItems = VideoDatabase.getDbInstance(context).
                    videoItemPubListsDefaultDao().getStarred();
            for (final VideoItem videoItem : videoItems) {
                if (exportYtdlScript) {
                    stringBuilder.append("youtube-dl " + videoItem.getItemUrl());
                    stringBuilder.append("\n");
                } else {
                    stringBuilder.append("[").append(videoItem.getName()).append("]");
                    stringBuilder.append("(").append(videoItem.getItemUrl()).append(")");
                    stringBuilder.append("  \n");
                }
            }
            stringBuilder.append("  \n");
        }

        if (exportBlacklist) {
            stringBuilder.append("# Blacklist").append("\n");

            final List<VideoItem> videoItems = VideoDatabase.getDbInstance(context).
                    videoItemDao().getBlacklist();
            for (final VideoItem videoItem : videoItems) {
                if (exportYtdlScript) {
                    stringBuilder.append("youtube-dl " + videoItem.getItemUrl());
                    stringBuilder.append("\n");
                } else {
                    stringBuilder.append("[").append(videoItem.getName()).append("]");
                    stringBuilder.append("(").append(videoItem.getItemUrl()).append(")");
                    stringBuilder.append("  \n");
                }
            }
            stringBuilder.append("  \n");
        }

        return stringBuilder.toString();
    }


    public static JSONObject exportPlaylistsToJSON(
            final Context context,
            final boolean exportPlaylistList,
            final boolean exportOnlyEnabledPlaylists1,
            final boolean exportProfiles,
            final boolean exportPlaylistItems,
            final boolean exportOnlyEnabledPlaylists2,
            final boolean exportSkipBlocked,
            final boolean exportStarred,
            final boolean exportBlacklist) throws JSONException {
        final JSONObject jsonRoot = new JSONObject();

        if (exportPlaylistList) {
            final JSONArray jsonPlaylists = new JSONArray();

            final List<PlaylistInfo> playlists = exportOnlyEnabledPlaylists1 ?
                    VideoDatabase.getDbInstance(context).playlistInfoDao().getEnabled() :
                    VideoDatabase.getDbInstance(context).playlistInfoDao().getAll();

            for (final PlaylistInfo plInfo : playlists) {
                final JSONObject jsonPlInfo = new JSONObject();

                jsonPlInfo.put("name", plInfo.getName());
                jsonPlInfo.put("url", plInfo.getUrl());
                jsonPlInfo.put("thumb_url", plInfo.getThumbUrl());
                jsonPlInfo.put("type", plInfo.getType());

                jsonPlaylists.put(jsonPlInfo);
            }

            jsonRoot.put("playlists", jsonPlaylists);
        }

        if (exportProfiles) {
            final JSONArray jsonProfiles = new JSONArray();

            final List<Profile> profiles = VideoDatabase.getDbInstance(context).
                    profileDao().getAll();
            for (final Profile profile : profiles) {
                final JSONObject jsonProfile = new JSONObject();

                jsonProfile.put("name", profile.getName());

                final JSONArray jsonPlaylists = new JSONArray();
                final List<PlaylistInfo> playlists = VideoDatabase.getDbInstance(context).
                        profileDao().getProfilePlaylists(profile.getId());

                for (final PlaylistInfo plInfo : playlists) {
                    final JSONObject jsonPlInfo = new JSONObject();

                    jsonPlInfo.put("name", plInfo.getName());
                    jsonPlInfo.put("url", plInfo.getUrl());
                    jsonPlInfo.put("thumb_url", plInfo.getThumbUrl());
                    jsonPlInfo.put("type", plInfo.getType());

                    jsonPlaylists.put(jsonPlInfo);
                }

                jsonProfile.put("playlists", jsonPlaylists);
                jsonProfiles.put(jsonProfile);
            }

            jsonRoot.put("profiles", jsonProfiles);
        }

        if (exportPlaylistItems) {
            final JSONArray jsonPlaylistsWithVideos = new JSONArray();

            final List<PlaylistInfo> playlists = exportOnlyEnabledPlaylists2 ?
                    VideoDatabase.getDbInstance(context).playlistInfoDao().getEnabled() :
                    VideoDatabase.getDbInstance(context).playlistInfoDao().getAll();

            for (final PlaylistInfo plInfo : playlists) {
                final JSONObject jsonPlInfo = new JSONObject();

                jsonPlInfo.put("name", plInfo.getName());
                jsonPlInfo.put("url", plInfo.getUrl());
                jsonPlInfo.put("thumb_url", plInfo.getThumbUrl());
                jsonPlInfo.put("type", plInfo.getType());

                final JSONArray jsonVideoItems = new JSONArray();
                final List<VideoItem> videoItems = exportSkipBlocked ?
                        VideoDatabase.getDbInstance(context).videoItemPubListsDefaultDao().getByPlaylist(plInfo.getId()) :
                        VideoDatabase.getDbInstance(context).videoItemDao().getByPlaylistAll(plInfo.getId());

                for (final VideoItem videoItem : videoItems) {
                    final JSONObject jsonVideoItem = new JSONObject();

                    jsonVideoItem.put("name", videoItem.getName());
                    jsonVideoItem.put("item_url", videoItem.getItemUrl());
                    jsonVideoItem.put("starred", videoItem.isStarred());
                    jsonVideoItem.put("blocked", videoItem.isBlacklisted());
                    jsonVideoItem.put("last_viewed", videoItem.getLastViewedDate());

                    jsonVideoItems.put(jsonVideoItem);
                }

                jsonPlInfo.put("video_items", jsonVideoItems);
                jsonPlaylistsWithVideos.put(jsonPlInfo);
            }

            jsonRoot.put("videos", jsonPlaylistsWithVideos);
        }

        if (exportStarred) {
            final JSONArray jsonStarred = new JSONArray();

            final List<VideoItem> videoItems =
                    VideoDatabase.getDbInstance(context).videoItemPubListsDefaultDao().getStarred();
            for (final VideoItem videoItem : videoItems) {
                final JSONObject jsonVideoItem = new JSONObject();

                jsonVideoItem.put("name", videoItem.getName());
                jsonVideoItem.put("item_url", videoItem.getItemUrl());
                jsonVideoItem.put("starred", videoItem.isStarred());
                jsonVideoItem.put("blocked", videoItem.isBlacklisted());
                jsonVideoItem.put("last_viewed", videoItem.getLastViewedDate());

                jsonStarred.put(jsonVideoItem);
            }
            jsonRoot.put("starred", jsonStarred);
        }

        if (exportBlacklist) {
            final JSONArray jsonBlacklist = new JSONArray();

            final List<VideoItem> videoItems =
                    VideoDatabase.getDbInstance(context).videoItemPubListsDefaultDao().getStarred();
            for (final VideoItem videoItem : videoItems) {
                final JSONObject jsonVideoItem = new JSONObject();

                jsonVideoItem.put("name", videoItem.getName());
                jsonVideoItem.put("item_url", videoItem.getItemUrl());
                jsonVideoItem.put("starred", videoItem.isStarred());
                jsonVideoItem.put("blocked", videoItem.isBlacklisted());
                jsonVideoItem.put("last_viewed", videoItem.getLastViewedDate());

                jsonBlacklist.put(jsonVideoItem);
            }
            jsonRoot.put("blacklist", jsonBlacklist);
        }

        return jsonRoot;
    }

    public static JSONObject exportPlaylistsToJSON(final List<PlaylistInfo> playlists) throws JSONException {
        final JSONObject jsonRoot = new JSONObject();

        final JSONArray jsonPlaylists = new JSONArray();

        for (final PlaylistInfo plInfo : playlists) {
            final JSONObject jsonPlInfo = new JSONObject();

            jsonPlInfo.put("name", plInfo.getName());
            jsonPlInfo.put("url", plInfo.getUrl());
            jsonPlInfo.put("thumb_url", plInfo.getThumbUrl());
            jsonPlInfo.put("type", plInfo.getType());

            jsonPlaylists.put(jsonPlInfo);
        }

        jsonRoot.put("playlists", jsonPlaylists);

        return jsonRoot;
    }

    public static List<PlaylistInfo> loadPlaylistsFromJSON(final String jsonString) throws JSONException {
        final List<PlaylistInfo> playlistList = new ArrayList<>();

        final JSONObject jsonRoot = new JSONObject(jsonString);
        final JSONArray jsonPlaylists = jsonRoot.getJSONArray("playlists");
        for (int i = 0; i < jsonPlaylists.length(); i++) {
            final JSONObject jsonPlaylistInfo = jsonPlaylists.getJSONObject(i);

            if(!jsonPlaylistInfo.has("_ignore") || !jsonPlaylistInfo.getBoolean("_ignore")) {
                final PlaylistInfo plInfo = new PlaylistInfo(
                        jsonPlaylistInfo.getString("name"),
                        jsonPlaylistInfo.getString("url"),
                        jsonPlaylistInfo.getString("thumb_url"),
                        jsonPlaylistInfo.getString("type"));
                playlistList.add(plInfo);
            }
        }

        return playlistList;
    }

    public static PlaylistInfo loadPlaylistInfoFromJSON(final JSONObject jsonPlaylistInfo) throws JSONException {
        final PlaylistInfo videoItem = new PlaylistInfo(
                jsonPlaylistInfo.getString("name"),
                jsonPlaylistInfo.has("url") ? jsonPlaylistInfo.getString("url").trim() : null,
                jsonPlaylistInfo.getString("thumb_url"),
                PlaylistInfo.PlaylistType.valueOf(jsonPlaylistInfo.getString("type")));
        return videoItem;
    }

    public static VideoItem loadVideoItemFromJSON(final JSONObject jsonVideoItem) throws JSONException {
        final VideoItem videoItem = new VideoItem(
                jsonVideoItem.has("item_url") ? jsonVideoItem.getString("item_url") : null,
                jsonVideoItem.getString("name"),
                jsonVideoItem.has("uploader") ? jsonVideoItem.getString("uploader") : null,
                jsonVideoItem.getLong("duration"),
                jsonVideoItem.getString("thumb_url"));
        return videoItem;
    }

    public static StreamHelper.StreamInfo loadStreamInfoFromJSON(final JSONObject jsonStreamInfo) throws JSONException {
        final StreamHelper.StreamInfo streamInfo = new StreamHelper.StreamInfo(
                StreamHelper.StreamType.valueOf(jsonStreamInfo.getString("stream_type")),
                true,
                jsonStreamInfo.has("resolution") ? jsonStreamInfo.getString("resolution") : "",
                "",
                jsonStreamInfo.has("format_name") ? jsonStreamInfo.getString("format_name") : "",
                "",
                "",
                jsonStreamInfo.getString("url"));
        return streamInfo;
    }

    public static PlaylistInfo loadPlaylistInfoFromJSON(final String jsonString) throws JSONException {
        PlaylistInfo playlistInfo = null;

        final JSONObject jsonRoot = new JSONObject(jsonString);
        final JSONArray jsonVideos = jsonRoot.getJSONArray("videos");

        if (jsonVideos.length() > 0) {
            playlistInfo = loadPlaylistInfoFromJSON(jsonVideos.getJSONObject(0).getJSONObject("playlist_info"));
        }
        return playlistInfo;
    }

    public static PlaylistInfoWithVideoItems loadVideoItemsFromJSON(final String jsonString) throws JSONException {
        PlaylistInfo playlistInfo = null;
        final List<VideoItem> videoItems = new ArrayList<>();

        final JSONObject jsonRoot = new JSONObject(jsonString);
        final JSONArray jsonVideos = jsonRoot.getJSONArray("videos");

        if (jsonVideos.length() > 0) {
            playlistInfo = loadPlaylistInfoFromJSON(jsonVideos.getJSONObject(0).getJSONObject("playlist_info"));
            final JSONArray jsonVideoItems = jsonVideos.getJSONObject(0).getJSONArray("video_items");

            for (int i = 0; i < jsonVideoItems.length(); i++) {
                final JSONObject jsonVideoItem = jsonVideoItems.getJSONObject(i);
                final VideoItem videoItem = loadVideoItemFromJSON(jsonVideoItem);

                if (jsonVideoItem.has("stream_sources")) {
                    final JSONArray jsonStreamSources = jsonVideoItem.getJSONArray("stream_sources");
                    for (int j = 0; j < jsonStreamSources.length(); j++) {
                        final JSONObject jsonStreamSource = jsonStreamSources.getJSONObject(j);
                        final StreamHelper.StreamInfo streamInfo = loadStreamInfoFromJSON(jsonStreamSource);
                        if (streamInfo.getStreamType() == StreamHelper.StreamType.AUDIO) {
                            videoItem.getStreamSources().getAudioStreams().add(streamInfo);
                        } else {
                            videoItem.getStreamSources().getVideoStreams().add(streamInfo);
                        }
                    }
                }
                videoItems.add(videoItem);
            }
        }
        return new PlaylistInfoWithVideoItems(playlistInfo, videoItems);
    }

    public static File saveToFile(final Context context, final String fileExt, final String contentStr) throws IOException {
        // https://www.zoftino.com/saving-files-to-internal-storage-&-external-storage-in-android
        // https://stackoverflow.com/questions/51565897/saving-files-in-android-for-beginners-internal-external-storage

        // пользователь не сможет жмякать кнопку больше раза в секунду,
        // поэтому идентификатор с секундной точностью можно считать уникальным
        // (а даже если жмякнет, ничего страшного - перезапишет только что сохраненный файл)
        final String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());

        final String fileName = "yashlang-video-db-%s.%ext".replace("%ext", fileExt).replace("%s", timestamp);

        final File file = new File(context.getExternalFilesDir(null), fileName);
        final FileWriter fw = new FileWriter(file);

        try {
            file.createNewFile();
            fw.write(contentStr);
            fw.flush();
        } finally {
            fw.close();
        }
        return file;
    }

    public static String loadFromUrl(final Context context, final String contentUrl) throws IOException {
        final String loadedFileContent;
        if (contentUrl.startsWith("jar:file:")) {
            final String resPath = contentUrl.replaceFirst("jar:file:", "");
            loadedFileContent = DataIO.loadFromResource(resPath);
        } else if (contentUrl.startsWith("https://") || contentUrl.startsWith("http://")) {
            loadedFileContent = loadFromHttpUrl(contentUrl);
        } else {
            loadedFileContent = DataIO.loadFromUri(context, Uri.parse(contentUrl));
        }
        return loadedFileContent;
    }

    /**
     * @param uri
     * @return resource content as String
     */
    public static String loadFromUri(final Context context, final Uri uri) throws IOException {
        final StringBuilder fileContent = new StringBuilder();

        BufferedReader bufferedReader = null;
        try {
            final InputStream in = context.getContentResolver().openInputStream(uri);
            bufferedReader = new BufferedReader(new InputStreamReader(in));

            String line;
            while ((line = bufferedReader.readLine()) != null) {
                fileContent.append(line);
            }
        } finally {
            if (bufferedReader != null) {
                bufferedReader.close();
            }
        }
        return fileContent.toString();
    }

    public static String loadFromHttpUrl(final String contentUrl) throws IOException {
        final StringBuilder contentStringBuilder = new StringBuilder();
        final HttpURLConnection conn = (HttpURLConnection) new URL(contentUrl).openConnection();

        // настройки таймаутов
        // https://github.com/sadr0b0t/yashlang/issues/132
        // https://stackoverflow.com/questions/45199702/httpurlconnection-timeout-defaults
        // https://github.com/TeamNewPipe/NewPipe/blob/v0.23.1/app/src/main/java/org/schabi/newpipe/player/datasource/YoutubeHttpDataSource.java
        conn.setConnectTimeout(ConfigOptions.DEFAULT_CONNECT_TIMEOUT_MILLIS);
        conn.setReadTimeout(ConfigOptions.DEFAULT_READ_TIMEOUT_MILLIS);
        conn.connect();

        InputStream input = null;

        try {
            input = conn.getInputStream();

            final BufferedReader in = new BufferedReader(new InputStreamReader(input));
            String inputLine;
            while ((inputLine = in.readLine()) != null)
                contentStringBuilder.append(inputLine);
            in.close();
        } finally {
            if (input != null) {
                input.close();
            }
            if (conn.getErrorStream() != null) {
                // Сюда попадаем, если connection.getInputStream() вылетает с эксепшеном
                // (на сервере нет файла, который пытаемся скачать)
                conn.getErrorStream().close();
            }
            conn.disconnect();
        }
        return contentStringBuilder.toString();
    }

    /**
     *
     * @param resPath например: "/su/sadrobot/yashlang/data/recommended-playlists.json"
     * @return resource content as String
     */
    public static String loadFromResource(final String resPath) throws IOException {
        final InputStream in = DataIO.class.getResourceAsStream(resPath);

        // так лаконичней, но не для API level 17
        // final String loadedFileContent = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)).
        //     lines().collect(Collectors.joining("\n"));

        final StringBuilder textBuilder = new StringBuilder();
        try (Reader reader = new BufferedReader(new InputStreamReader
                (in, Charset.forName("UTF-8")))) {
            int c;
            while ((c = reader.read()) != -1) {
                textBuilder.append((char) c);
            }
        }
        return textBuilder.toString();
    }
}
