package com.tumbuhkembang.data.local.dao;

import androidx.room.ColumnInfo;

public class MilestoneWithProgress {
    @ColumnInfo(name = "progress_id")
    public long progressId;

    @ColumnInfo(name = "child_id")
    public long childId;

    @ColumnInfo(name = "milestone_id")
    public long milestoneId;

    @ColumnInfo(name = "status")
    public String status; // "BELUM", "SUDAH", "PERLU_PERHATIAN"

    @ColumnInfo(name = "media_path")
    public String mediaPath;

    @ColumnInfo(name = "achieved_date")
    public Long achievedDate;

    @ColumnInfo(name = "age_month")
    public int ageMonth;

    @ColumnInfo(name = "domain")
    public String domain;

    @ColumnInfo(name = "description")
    public String description;

    @ColumnInfo(name = "description_en")
    public String descriptionEn;
}
