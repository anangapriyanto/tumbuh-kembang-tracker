package com.tumbuhkembang.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "milestone_progress",
    foreignKeys = {
        @ForeignKey(
            entity = ChildEntity.class,
            parentColumns = "id",
            childColumns = "child_id",
            onDelete = ForeignKey.CASCADE
        ),
        @ForeignKey(
            entity = MilestoneMasterEntity.class,
            parentColumns = "id",
            childColumns = "milestone_id",
            onDelete = ForeignKey.CASCADE
        )
    },
    indices = {
        @Index("child_id"),
        @Index("milestone_id")
    }
)
public class MilestoneProgressEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "child_id")
    public long childId;

    @ColumnInfo(name = "milestone_id")
    public long milestoneId;

    @ColumnInfo(name = "status")
    public String status; // "BELUM", "SUDAH", "PERLU_PERHATIAN"

    @ColumnInfo(name = "media_path")
    public String mediaPath; // Path gambar/video yang disimpan lokal

    @ColumnInfo(name = "achieved_date")
    public Long achievedDate; // Timestamp tanggal tercapai (millis), nullable jika belum tercapai

    public MilestoneProgressEntity() {}

    public MilestoneProgressEntity(long childId, long milestoneId, String status, String mediaPath, Long achievedDate) {
        this.childId = childId;
        this.milestoneId = milestoneId;
        this.status = status;
        this.mediaPath = mediaPath;
        this.achievedDate = achievedDate;
    }
}
