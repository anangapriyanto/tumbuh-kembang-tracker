package com.tumbuhkembang.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.tumbuhkembang.data.local.entity.MilestoneProgressEntity;
import java.util.List;

@Dao
public interface MilestoneProgressDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertAll(List<MilestoneProgressEntity> progressList);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insert(MilestoneProgressEntity progress);

    @Update
    void update(MilestoneProgressEntity progress);

    @Query("SELECT * FROM milestone_progress WHERE child_id = :childId AND milestone_id = :milestoneId LIMIT 1")
    MilestoneProgressEntity getByChildAndMilestone(long childId, long milestoneId);

    @Query("SELECT p.id as progress_id, p.child_id, p.milestone_id, p.status, p.media_path, p.achieved_date, " +
           "m.age_month, m.domain, m.description, m.description_en " +
           "FROM milestone_progress p " +
           "INNER JOIN milestones_master m ON p.milestone_id = m.id " +
           "WHERE p.child_id = :childId " +
           "ORDER BY m.age_month ASC, m.id ASC")
    List<MilestoneWithProgress> getMilestonesWithProgress(long childId);

    @Query("SELECT COUNT(*) FROM milestone_progress WHERE child_id = :childId AND status = 'SUDAH'")
    int getCompletedMilestoneCount(long childId);
}
