package com.tumbuhkembang.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.tumbuhkembang.data.local.entity.MilestoneMasterEntity;
import java.util.List;

@Dao
public interface MilestoneMasterDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<MilestoneMasterEntity> milestones);

    @Query("SELECT * FROM milestones_master ORDER BY age_month ASC, id ASC")
    List<MilestoneMasterEntity> getAll();

    @Query("SELECT * FROM milestones_master WHERE age_month = :ageMonth")
    List<MilestoneMasterEntity> getByAge(int ageMonth);

    @Query("SELECT * FROM milestones_master WHERE id = :id LIMIT 1")
    MilestoneMasterEntity getById(long id);
}
