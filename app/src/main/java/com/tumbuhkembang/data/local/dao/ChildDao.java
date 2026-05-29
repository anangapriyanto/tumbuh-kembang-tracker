package com.tumbuhkembang.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.tumbuhkembang.data.local.entity.ChildEntity;
import java.util.List;

@Dao
public interface ChildDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(ChildEntity child);

    @Update
    void update(ChildEntity child);

    @Delete
    void delete(ChildEntity child);

    @Query("SELECT * FROM children WHERE id = :id LIMIT 1")
    ChildEntity getById(long id);

    @Query("SELECT * FROM children WHERE user_id = :userId")
    List<ChildEntity> getChildrenByUserId(long userId);

    @Query("SELECT COUNT(*) FROM children WHERE user_id = :userId")
    int getChildCountByUserId(long userId);
}
