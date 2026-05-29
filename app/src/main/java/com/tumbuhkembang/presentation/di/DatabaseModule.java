package com.tumbuhkembang.presentation.di;

import android.content.Context;
import com.tumbuhkembang.data.local.dao.ChildDao;
import com.tumbuhkembang.data.local.dao.MeasurementDao;
import com.tumbuhkembang.data.local.dao.MilestoneMasterDao;
import com.tumbuhkembang.data.local.dao.MilestoneProgressDao;
import com.tumbuhkembang.data.local.dao.UserDao;
import com.tumbuhkembang.data.local.dao.VaccineMasterDao;
import com.tumbuhkembang.data.local.dao.VaccineRecordDao;
import com.tumbuhkembang.data.local.db.AppDatabase;
import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;
import javax.inject.Singleton;

@Module
@InstallIn(SingletonComponent.class)
public class DatabaseModule {

    @Provides
    @Singleton
    public static AppDatabase provideDatabase(@ApplicationContext Context context) {
        return AppDatabase.getInstance(context);
    }

    @Provides
    public static UserDao provideUserDao(AppDatabase database) {
        return database.userDao();
    }

    @Provides
    public static ChildDao provideChildDao(AppDatabase database) {
        return database.childDao();
    }

    @Provides
    public static MeasurementDao provideMeasurementDao(AppDatabase database) {
        return database.measurementDao();
    }

    @Provides
    public static MilestoneMasterDao provideMilestoneMasterDao(AppDatabase database) {
        return database.milestoneMasterDao();
    }

    @Provides
    public static MilestoneProgressDao provideMilestoneProgressDao(AppDatabase database) {
        return database.milestoneProgressDao();
    }

    @Provides
    public static VaccineMasterDao provideVaccineMasterDao(AppDatabase database) {
        return database.vaccineMasterDao();
    }

    @Provides
    public static VaccineRecordDao provideVaccineRecordDao(AppDatabase database) {
        return database.vaccineRecordDao();
    }
}
