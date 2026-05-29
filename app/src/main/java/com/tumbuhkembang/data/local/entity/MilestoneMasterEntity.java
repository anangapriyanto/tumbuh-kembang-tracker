package com.tumbuhkembang.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "milestones_master")
public class MilestoneMasterEntity {
    @PrimaryKey
    public long id;

    @ColumnInfo(name = "age_month")
    public int ageMonth; // Usia target dalam bulan (misal: 1, 2, 3, 4, dst.)

    @ColumnInfo(name = "domain")
    public String domain; // "MOTORIK_KASAR", "MOTORIK_HALUS", "BAHASA", "KOGNITIF_SOSIAL"

    @ColumnInfo(name = "description")
    public String description; // Penjelasan bahasa Indonesia

    @ColumnInfo(name = "description_en")
    public String descriptionEn; // Penjelasan bahasa Inggris

    public MilestoneMasterEntity() {}

    public MilestoneMasterEntity(long id, int ageMonth, String domain, String description, String descriptionEn) {
        this.id = id;
        this.ageMonth = ageMonth;
        this.domain = domain;
        this.description = description;
        this.descriptionEn = descriptionEn;
    }
}
