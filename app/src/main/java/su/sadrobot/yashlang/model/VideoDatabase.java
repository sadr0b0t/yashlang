package su.sadrobot.yashlang.model;

/*
 * Copyright (C) Anton Moiseev 2019 <github.com/sadr0b0t>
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
import android.database.Cursor;
import android.database.sqlite.SQLiteCursorDriver;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteQuery;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import su.sadrobot.yashlang.ConfigOptions;


@Database(entities = {VideoItem.class, PlaylistInfo.class,
        StreamSource.class, StreamCache.class,
        Profile.class, ProfilePlaylists.class, ProfileNfcTags.class}, version = 7)
public abstract class VideoDatabase extends RoomDatabase {
    private static volatile VideoDatabase INSTANCE;

    private Context context;

    public abstract VideoItemDao videoItemDao();
    public abstract PlaylistInfoDao playlistInfoDao();
    public abstract ProfileDao profileDao();
    public abstract StreamCacheDao streamCacheDao();
    public abstract StreamSourceDao streamSourceDao();


    public abstract VideoItemPubListsDao videoItemPubListsDefaultDao();
    public abstract VideoItemPubListsOfflineDao videoItemPubListsOfflineDao();

    public VideoItemPubListsDao videoItemPubListsDao() {
        if (!ConfigOptions.getOfflineModeOn(context)) {
            return videoItemPubListsDefaultDao();
        } else {
            return videoItemPubListsOfflineDao();
        }
    }

    public abstract PlaylistInfoPubListsDao playlistInfoPubListsDefaultDao();
    public abstract PlaylistInfoPubListsOfflineDao playlistInfoPubListsOfflineDao();

    public PlaylistInfoPubListsDao playlistInfoPubListsDao() {
        if (!ConfigOptions.getOfflineModeOn(context)) {
            return playlistInfoPubListsDefaultDao();
        } else {
            return playlistInfoPubListsOfflineDao();
        }
    }

    public static VideoDatabase getDbInstance(final Context context) {
        if (INSTANCE == null) {
            synchronized (VideoDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            VideoDatabase.class, "video-db")
                            .addMigrations(MIGRATION_1_2)
                            .addMigrations(MIGRATION_2_3)
                            .addMigrations(MIGRATION_3_4)
                            .addMigrations(MIGRATION_4_5)
                            .addMigrations(MIGRATION_5_6)
                            .addMigrations(MIGRATION_6_7)
                            //.fallbackToDestructiveMigration()
                            //.allowMainThreadQueries()
                            .build();
                    INSTANCE.context = context;
                }
            }
        }
        return INSTANCE;
    }

    // Миграция при изменении структуры базы:
    // https://startandroid.ru/ru/courses/architecture-components/27-course/architecture-components/540-urok-12-migracija-versij-bazy-dannyh.html
    // Посмотреть текущую структуру бызы:
    //   - файл с базой /data/data/su.sadrobot.yashlang/databases/video-db
    //   - выкачать на компьютер
    //   - из эмулятора в Android Studio: справа внизу вкладка Device File Explorer
    //   - на компьютере - открыть в любом редакторе файлов баз SQLite
    //   - например: "DB Browser for SQLite" или Sqliteman есть в репозитории Убунты
    //   - можно переименовать файл - добавить расширение ".db" video-db.db
    //       (нужно было сразу так назвать, сейчас уже поздно)
    //   - "DB Browser for SQLite" лучше, позволяет смотреть структуру базы, в т.ч.
    //       типы данных и настройки колонок (показывает команду создания базы) и выполнять запросы SQL
    private static Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(final SupportSQLiteDatabase database) {
            // Здесь добавляем новую колонку item_url - это полная ссылка на страницу ролика,
            // колонка yt_id теперь будет deprecated

            // Хороший вариант был бы переименовать yt_id-> item_url с правкой значений
            // но RENAME COLUMN появилась в SQLite с версии 3.25, а в Андроиде API 27 SQLite 3.19
            // https://www.sqlitetutorial.net/sqlite-rename-column/
            // https://developer.android.com/reference/android/database/sqlite/package-summary
            // ALTER TABLE video_item RENAME COLUMN yt_id TO item_url
            // UPDATE video_item SET item_url='https://youtube.com/watch?v=' || item_url

            // Удалить тоже не получится
            // https://stackoverflow.com/questions/5938048/delete-column-from-sqlite-table/5987838
            // ALTER TABLE video_item DROP COLUMN yt_id

            database.execSQL("ALTER TABLE video_item ADD COLUMN item_url TEXT");
            // https://www.sqlitetutorial.net/sqlite-string-functions/sqlite-concat/
            database.execSQL("UPDATE video_item SET item_url='https://www.youtube.com/watch?v=' || yt_id");
        }
    };

    private static Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(final SupportSQLiteDatabase database) {
            // CREATE TABLE profile (_id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT)
            // CREATE TABLE profile_playlists (
            //   _id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            //   profile_id INTEGER NOT NULL, playlist_id INTEGER NOT NULL,
            //   FOREIGN KEY(profile_id) REFERENCES profile(_id) ON UPDATE NO ACTION ON DELETE CASCADE,
            //   FOREIGN KEY(playlist_id) REFERENCES playlist_info(_id) ON UPDATE NO ACTION ON DELETE CASCADE )
            // CREATE INDEX index_profile_playlists_profile_id ON profile_playlists (profile_id)
            // CREATE INDEX index_profile_playlists_playlist_id ON profile_playlists (playlist_id)

            database.execSQL("CREATE TABLE profile (_id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT)");
            database.execSQL("CREATE TABLE profile_playlists (" +
                    "_id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "profile_id INTEGER NOT NULL, playlist_id INTEGER NOT NULL, " +
                    "FOREIGN KEY(profile_id) REFERENCES profile(_id) ON UPDATE NO ACTION ON DELETE CASCADE, " +
                    "FOREIGN KEY(playlist_id) REFERENCES playlist_info(_id) ON UPDATE NO ACTION ON DELETE CASCADE)");

            database.execSQL("CREATE INDEX index_profile_playlists_profile_id ON profile_playlists (profile_id)");
            database.execSQL("CREATE INDEX index_profile_playlists_playlist_id ON profile_playlists (playlist_id)");
        }
    };

    private static Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(final SupportSQLiteDatabase database) {
            // API NewPipe раньше (как минимум в версии 0.20.2 - yashlang 0.6.0) возвращал
            // адрес видео в виде (так плохо - это ссылка на json):
            // https://open.tube/api/v1/videos/0e8f12de-da85-4f10-bb0b-673680e38f61
            // а потом начала в виде (так хорошо - это ссылка на веб):
            // https://open.tube/videos/watch/0e8f12de-da85-4f10-bb0b-673680e38f61
            // Проблема в том, что старые ролики PeerTube сохранились в базе с неправильным
            // адресом, а новые (начиная с версии 0.7.0) начнут сохраняться с правильным.
            // Проблемы:
            //   - адреса старых роликов будут копироваться неправильно в интерфейсе приложения
            //   - разница в формате адресов ломает механизм определения новых роликов для плейлистов PeerTube
            // Решение: обновить адреса роликов PeerTube в базе, схему базы не меняем.
            // https://www.sqlitetutorial.net/sqlite-replace-function/
            // SELECT * FROM video_item where item_url LIKE '%api/v1%'
            // SELECT * FROM video_item where item_url LIKE '%videos/watch%'
            // Проверял скрипт в Sqliteman
            database.execSQL("UPDATE video_item SET item_url = REPLACE(item_url, '/api/v1/videos/', '/videos/watch/')");

            // исправить ссылку на иконку плейлиста с лоуреза на нормальное качество (для совсем старых установок,
            // новые уже и так сохраняются с качеством получше)
            // по умолчанию ютюб предлагает вариант =s48-, какое-то время назад я заменял их на =s100-, потом остановился на =s240-
            // и пока больше не планирую менять (если потребуют иконки еще больше, можно будет подменять строку на лету)
            // вариант как было:
            // https://yt3.ggpht.com/a/AATXAJyrcud4u0wZRamlOQyHYV0pREVXNpPFfgs9dYec0g=s48-c-k-c0x00ffffff-no-rj
            // вариант как должно быть:
            // https://yt3.ggpht.com/a/AATXAJyrcud4u0wZRamlOQyHYV0pREVXNpPFfgs9dYec0g=s240-c-k-c0x00ffffff-no-rj
            // SELECT * FROM playlist_info WHERE (type='YT_USER' OR type='YT_CHANNEL') AND (thumb_url like '%=s48-%' OR thumb_url like '%=s100-%')
            database.execSQL("UPDATE playlist_info SET thumb_url = REPLACE(thumb_url, '=s48-', '=s240-') WHERE type='YT_USER' OR type='YT_CHANNEL'");
            database.execSQL("UPDATE playlist_info SET thumb_url = REPLACE(thumb_url, '=s100-', '=s240-') WHERE type='YT_USER' OR type='YT_CHANNEL'");
        }
    };

    private static Migration MIGRATION_4_5 = new Migration(4, 5) {
        @Override
        public void migrate(final SupportSQLiteDatabase database) {
            // SQL берем из schemas/su.sadrobot.yashlang.model.VideoDatabase.5.json
            database.execSQL("CREATE TABLE IF NOT EXISTS stream_cache (" +
                    "`_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`video_id` INTEGER NOT NULL, " +
                    "`stream_type` TEXT, " +
                    "`stream_res` TEXT, " +
                    "`stream_format` TEXT, " +
                    "`stream_mime_type` TEXT, " +
                    "`stream_format_suffix` TEXT, " +
                    "`file_name` TEXT, " +
                    "`stream_size` INTEGER NOT NULL, " +
                    "`downloaded` INTEGER NOT NULL, " +
                    "FOREIGN KEY(`video_id`) REFERENCES `video_item`(`_id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_stream_cache_video_id` ON stream_cache (`video_id`)");

            database.execSQL("ALTER TABLE video_item ADD COLUMN has_offline INTEGER NOT NULL DEFAULT 0");
        }
    };

    private static Migration MIGRATION_5_6 = new Migration(5, 6) {
        @Override
        public void migrate(final SupportSQLiteDatabase database) {
            // SQL берем из schemas/su.sadrobot.yashlang.model.VideoDatabase.6.json
            // "createSql": "CREATE TABLE IF NOT EXISTS `profile_nfc_tags` (`_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `profile_id` INTEGER NOT NULL, `nfc_tag_id` TEXT, `nfc_tag_label` TEXT, FOREIGN KEY(`profile_id`) REFERENCES `profile`(`_id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
            // "createSql": "CREATE INDEX IF NOT EXISTS `index_profile_nfc_tags_profile_id` ON `profile_nfc_tags` (`profile_id`)"
            // "createSql": "CREATE UNIQUE INDEX IF NOT EXISTS `index_profile_nfc_tags_nfc_tag_id` ON `profile_nfc_tags` (`nfc_tag_id`)"
            database.execSQL("CREATE TABLE IF NOT EXISTS `profile_nfc_tags` (" +
                    "`_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`profile_id` INTEGER NOT NULL, " +
                    "`nfc_tag_id` TEXT, " +
                    "`nfc_tag_label` TEXT, " +
                    "FOREIGN KEY(`profile_id`) REFERENCES `profile`(`_id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_profile_nfc_tags_profile_id` ON `profile_nfc_tags` (`profile_id`)");
            database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_profile_nfc_tags_nfc_tag_id` ON `profile_nfc_tags` (`nfc_tag_id`)");
        }
    };

    private static Migration MIGRATION_6_7 = new Migration(6, 7) {
        @Override
        public void migrate(final SupportSQLiteDatabase database) {
            // SQL берем из schemas/su.sadrobot.yashlang.model.VideoDatabase.7.json
            // "createSql": "CREATE TABLE IF NOT EXISTS `stream_source` (`_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `video_id` INTEGER NOT NULL, `url` TEXT, `stream_type` TEXT, `format_name` TEXT, `resolution` TEXT, FOREIGN KEY(`video_id`) REFERENCES `video_item`(`_id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
            // "createSql": "CREATE INDEX IF NOT EXISTS `index_stream_source_video_id` ON `stream_source` (`video_id`)"
            database.execSQL("CREATE TABLE IF NOT EXISTS `stream_source` (" +
                    "`_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`video_id` INTEGER NOT NULL, " +
                    "`url` TEXT, " +
                    "`stream_type` TEXT, " +
                    "`format_name` TEXT, " +
                    "`resolution` TEXT, " +
                    "FOREIGN KEY(`video_id`) REFERENCES `video_item`(`_id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_stream_source_video_id` ON `stream_source` (`video_id`)");

            // в таблице stream_cache "переименовать" колонки
            // (т.к. RENAME не доступна в старых версиях sqlite, приходится создавать новую колонку
            // и копировать в нее старые значения; удалить старую колонку тоже нельзя)

            // stream_res в stream_resolution
            //database.execSQL("ALTER TABLE stream_cache RENAME COLUMN stream_res TO stream_resolution");
            database.execSQL("ALTER TABLE stream_cache ADD COLUMN stream_resolution TEXT");
            database.execSQL("UPDATE stream_cache SET stream_resolution=stream_res");

            // stream_format в stream_format_name
            //database.execSQL("ALTER TABLE stream_cache RENAME COLUMN stream_format TO stream_format_name");
            database.execSQL("ALTER TABLE stream_cache ADD COLUMN stream_format_name TEXT");
            database.execSQL("UPDATE stream_cache SET stream_format_name=stream_format");

            // stream_mime_type в stream_format_mime_type
            //database.execSQL("ALTER TABLE stream_cache RENAME COLUMN stream_mime_type TO stream_format_mime_type");
            database.execSQL("ALTER TABLE stream_cache ADD COLUMN stream_format_mime_type TEXT");
            database.execSQL("UPDATE stream_cache SET stream_format_mime_type=stream_mime_type");
        }
    };
}
