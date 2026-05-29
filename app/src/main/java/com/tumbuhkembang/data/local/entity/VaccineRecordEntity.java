package com.tumbuhkembang.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "vaccine_records",
    foreignKeys = {
        @ForeignKey(
            entity = ChildEntity.class,
            parentColumns = "id",
            childColumns = "child_id",
            onDelete = ForeignKey.CASCADE
        ),
        @ForeignKey(
            entity = VaccineMasterEntity.class,
            parentColumns = "id",
            childColumns = "vaccine_id",
            onDelete = ForeignKey.CASCADE
        )
    },
    indices = {
        @Index("child_id"),
        @Index("vaccine_id")
    }
)
public class VaccineRecordEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "child_id")
    public long childId;

    @ColumnInfo(name = "vaccine_id")
    public Long vaccineId; // Nullable untuk vaksin kustom yang dibuat pengguna

    @ColumnInfo(name = "status")
    public String status; // "TERJADWAL", "SUDAH_DIBERIKAN", "TERLAMBAT", "DITUNDA"

    @ColumnInfo(name = "given_date")
    public Long givenDate; // Tanggal pemberian vaksin (millis), nullable jika belum diberikan

    @ColumnInfo(name = "facility")
    public String facility; // Fasilitas kesehatan pemberian vaksin (opsional)

    @ColumnInfo(name = "batch_number")
    public String batchNumber; // Nomor batch vaksin (opsional)

    @ColumnInfo(name = "notes")
    public String notes; // Catatan tambahan (opsional)

    // Field tambahan untuk vaksin kustom
    @ColumnInfo(name = "custom_name")
    public String customName; // Nama vaksin kustom jika vaccineId = null

    @ColumnInfo(name = "custom_age_month")
    public Integer customAgeMonth; // Target usia bulan untuk vaksin kustom jika vaccineId = null

    public VaccineRecordEntity() {}

    public VaccineRecordEntity(long childId, Long vaccineId, String status, Long givenDate, 
                               String facility, String batchNumber, String notes, 
                               String customName, Integer customAgeMonth) {
        this.childId = childId;
        this.vaccineId = vaccineId;
        this.status = status;
        this.givenDate = givenDate;
        this.facility = facility;
        this.batchNumber = batchNumber;
        this.notes = notes;
        this.customName = customName;
        this.customAgeMonth = customAgeMonth;
    }
}
