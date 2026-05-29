package com.tumbuhkembang.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "vaccines_master")
public class VaccineMasterEntity {
    @PrimaryKey
    public long id;

    @ColumnInfo(name = "name")
    public String name; // Nama Vaksin (misal: "Hepatitis B (HB-0)")

    @ColumnInfo(name = "age_month")
    public int ageMonth; // Usia target dalam bulan (misal: 0, 1, 2, dst.)

    @ColumnInfo(name = "type")
    public String type; // "WAJIB" atau "TAMBAHAN"

    @ColumnInfo(name = "description")
    public String description; // Keterangan tentang vaksin tersebut

    public VaccineMasterEntity() {}

    public VaccineMasterEntity(long id, String name, int ageMonth, String type, String description) {
        this.id = id;
        this.name = name;
        this.ageMonth = ageMonth;
        this.type = type;
        this.description = description;
    }
}
