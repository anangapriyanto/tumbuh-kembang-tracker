package com.tumbuhkembang.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.tumbuhkembang.data.local.entity.VaccineRecordEntity;
import java.util.List;

@Dao
public interface VaccineRecordDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertAll(List<VaccineRecordEntity> records);

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(VaccineRecordEntity record);

    @Update
    void update(VaccineRecordEntity record);

    @Delete
    void delete(VaccineRecordEntity record);

    @Query("SELECT * FROM vaccine_records WHERE id = :id LIMIT 1")
    VaccineRecordEntity getById(long id);

    @Query("SELECT r.id as record_id, r.child_id, r.vaccine_id, r.status, r.given_date, r.facility, r.batch_number, r.notes, " +
           "r.custom_name, r.custom_age_month, m.name as master_name, m.age_month as master_age_month, " +
           "m.type as master_type, m.description as master_description " +
           "FROM vaccine_records r " +
           "LEFT JOIN vaccines_master m ON r.vaccine_id = m.id " +
           "WHERE r.child_id = :childId " +
           "ORDER BY COALESCE(m.age_month, r.custom_age_month) ASC, r.id ASC")
    List<VaccineWithRecord> getVaccinesWithRecords(long childId);

    @Query("SELECT * FROM vaccine_records WHERE child_id = :childId AND vaccine_id = :vaccineId LIMIT 1")
    VaccineRecordEntity getByChildAndVaccine(long childId, long vaccineId);
}
