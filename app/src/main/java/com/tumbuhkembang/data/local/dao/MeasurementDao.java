package com.tumbuhkembang.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.tumbuhkembang.data.local.entity.MeasurementEntity;
import java.util.List;

@Dao
public interface MeasurementDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(MeasurementEntity measurement);

    @Update
    void update(MeasurementEntity measurement);

    @Delete
    void delete(MeasurementEntity measurement);

    @Query("SELECT * FROM measurements WHERE id = :id LIMIT 1")
    MeasurementEntity getById(long id);

    @Query("SELECT * FROM measurements WHERE child_id = :childId ORDER BY date ASC")
    List<MeasurementEntity> getMeasurementsByChild(long childId);

    @Query("SELECT * FROM measurements WHERE child_id = :childId AND date = :date LIMIT 1")
    MeasurementEntity getMeasurementByChildAndDate(long childId, String date);

    @Query("SELECT * FROM measurements WHERE child_id = :childId ORDER BY date DESC LIMIT 1")
    MeasurementEntity getLatestMeasurement(long childId);
}
