package com.tumbuhkembang.data.local.dao;

import androidx.room.ColumnInfo;

public class VaccineWithRecord {
    @ColumnInfo(name = "record_id")
    public long recordId;

    @ColumnInfo(name = "child_id")
    public long childId;

    @ColumnInfo(name = "vaccine_id")
    public Long vaccineId; // Nullable untuk vaksin kustom

    @ColumnInfo(name = "status")
    public String status; // "TERJADWAL", "SUDAH_DIBERIKAN", "TERLAMBAT", "DITUNDA"

    @ColumnInfo(name = "given_date")
    public Long givenDate;

    @ColumnInfo(name = "facility")
    public String facility;

    @ColumnInfo(name = "batch_number")
    public String batchNumber;

    @ColumnInfo(name = "notes")
    public String notes;

    @ColumnInfo(name = "custom_name")
    public String customName; // Hanya terisi jika vaksin kustom

    @ColumnInfo(name = "custom_age_month")
    public Integer customAgeMonth; // Hanya terisi jika vaksin kustom

    @ColumnInfo(name = "master_name")
    public String masterName; // Dari vaccines_master, null jika vaksin kustom

    @ColumnInfo(name = "master_age_month")
    public Integer masterAgeMonth; // Dari vaccines_master, null jika vaksin kustom

    @ColumnInfo(name = "master_type")
    public String masterType; // Dari vaccines_master, null jika vaksin kustom ("WAJIB" / "TAMBAHAN")

    @ColumnInfo(name = "master_description")
    public String masterDescription; // Dari vaccines_master, null jika vaksin kustom
}
