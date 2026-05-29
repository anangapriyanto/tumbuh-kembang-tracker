package com.tumbuhkembang.data.local.db;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.tumbuhkembang.data.local.dao.ChildDao;
import com.tumbuhkembang.data.local.dao.MeasurementDao;
import com.tumbuhkembang.data.local.dao.MilestoneMasterDao;
import com.tumbuhkembang.data.local.dao.MilestoneProgressDao;
import com.tumbuhkembang.data.local.dao.UserDao;
import com.tumbuhkembang.data.local.dao.VaccineMasterDao;
import com.tumbuhkembang.data.local.dao.VaccineRecordDao;
import com.tumbuhkembang.data.local.entity.ChildEntity;
import com.tumbuhkembang.data.local.entity.MeasurementEntity;
import com.tumbuhkembang.data.local.entity.MilestoneMasterEntity;
import com.tumbuhkembang.data.local.entity.MilestoneProgressEntity;
import com.tumbuhkembang.data.local.entity.UserEntity;
import com.tumbuhkembang.data.local.entity.VaccineMasterEntity;
import com.tumbuhkembang.data.local.entity.VaccineRecordEntity;
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory;

@Database(
    entities = {
        UserEntity.class,
        ChildEntity.class,
        MeasurementEntity.class,
        MilestoneMasterEntity.class,
        MilestoneProgressEntity.class,
        VaccineMasterEntity.class,
        VaccineRecordEntity.class
    },
    version = 1,
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    static {
        System.loadLibrary("sqlcipher");
    }

    private static final String DATABASE_NAME = "tumbuhkembang.db";
    private static volatile AppDatabase instance;

    public abstract UserDao userDao();
    public abstract ChildDao childDao();
    public abstract MeasurementDao measurementDao();
    public abstract MilestoneMasterDao milestoneMasterDao();
    public abstract MilestoneProgressDao milestoneProgressDao();
    public abstract VaccineMasterDao vaccineMasterDao();
    public abstract VaccineRecordDao vaccineRecordDao();

    public static AppDatabase getInstance(final Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    // Encryption passphrase (in production, retrieved from Android Keystore securely)
                    byte[] passphrase = "TumbuhKembangEncryptedSecureKey2026!".getBytes();
                    SupportOpenHelperFactory factory = new SupportOpenHelperFactory(passphrase);

                    instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            DATABASE_NAME
                        )
                        .openHelperFactory(factory) // SQLCipher encryption
                        .fallbackToDestructiveMigration()
                        .build();
                }
            }
        }
        return instance;
    }
}
