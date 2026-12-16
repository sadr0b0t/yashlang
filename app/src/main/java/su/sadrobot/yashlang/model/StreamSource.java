package su.sadrobot.yashlang.model;

/*
 * Copyright (C) Anton Moiseev 2026 <github.com/sadr0b0t>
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

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import su.sadrobot.yashlang.controller.StreamHelper;

@Entity(tableName = "stream_source",
        foreignKeys = @ForeignKey(entity = VideoItem.class,
                parentColumns = "_id",
                childColumns = "video_id",
                onDelete = ForeignKey.CASCADE),
        indices=@Index(value="video_id"))
public class StreamSource {
    /**
     * Значение поля id для элементов, не добавленных в базу. Это же значение
     * должно быть устновлено для элементов, которые можно добавить в базу так,
     * чтобы сработал механизм autogenerate (поэтому ID_NONE=0, а не, например, -1).
     * Действующие id элементов в базе начинаются с 1.
     */
    public static long ID_NONE = 0;

    // Id должен быть только long, иначе из метода @Insert не получится получить id вновь созданной записи
    // https://developer.android.com/training/data-storage/room/accessing-data#convenience-insert
    // If the @Insert method receives only 1 parameter, it can return a long, which is the new rowId
    // for the inserted item. If the parameter is an array or a collection,
    // it should return long[] or List<Long> instead.

    // также _id должен быть равен нулю в тех случаях, когда мы добавляем объект в базу для того,
    // чтобы работал механизм autogenerate (id в базе начинаются с 1)

    @PrimaryKey(autoGenerate = true)
    private long _id;

    @ColumnInfo(name = "video_id")
    private long videoId;

    @ColumnInfo(name = "url")
    private String url;

    /**
     * StreamType: VIDEO, AUDIO, BOTH
     */
    @ColumnInfo(name = "stream_type")
    private String streamType;

    /**
     * Stream format name: MP4, MPEG-4, WEBM etc
     */
    @ColumnInfo(name = "format_name")
    private String formatName;

    /**
     * Stream format suffix: mp4, webm, mp3 etc
     * (расширение файла при сохранении потока в файл)
     */
    @ColumnInfo(name = "format_suffix")
    private String formatSuffix;

    /**
     * Stream resolution: "1080p", "720p", "480p", "360p", "240p", "144p" etc
     */
    @ColumnInfo(name = "resolution")
    private String resolution;

    public long getId() {
        return _id;
    }

    public void setId(long _id) {
        this._id = _id;
    }

    public long getVideoId() {
        return videoId;
    }

    public void setVideoId(long videoId) {
        this.videoId = videoId;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getStreamType() {
        return streamType;
    }

    public StreamHelper.StreamType getStreamTypeEnum() {
        return StreamHelper.StreamType.valueOf(streamType);
    }

    public void setStreamType(String streamType) {
        this.streamType = streamType;
    }

    public void setStreamType(StreamHelper.StreamType streamType) {
        this.streamType = streamType.name();
    }

    public String getFormatName() {
        return formatName;
    }

    public void setFormatName(String formatName) {
        this.formatName = formatName;
    }

    public String getFormatSuffix() {
        return formatSuffix;
    }

    public void setFormatSuffix(String formatSuffix) {
        this.formatSuffix = formatSuffix;
    }

    public String getResolution() {
        return resolution;
    }

    public void setResolution(String resolution) {
        this.resolution = resolution;
    }
}
