package com.tumbuhkembang.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.tumbuhkembang.data.local.entity.VaccineMasterEntity;
import java.util.List;

@Dao
public interface VaccineMasterDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<VaccineMasterEntity> vaccines);

    @Query("SELECT * FROM vaccines_master ORDER BY age_month ASC, id ASC")
    List<VaccineMasterEntity> getAll();

    @Query("SELECT * FROM vaccines_master WHERE age_month = :ageMonth")
    List<VaccineMasterEntity> getByAge(int ageMonth);

    @Query("SELECT * FROM vaccines_master WHERE id = :id LIMIT 1")
    VaccineMasterEntity getById(long id);
}
