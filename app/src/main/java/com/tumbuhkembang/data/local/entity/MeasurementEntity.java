package com.tumbuhkembang.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "measurements",
    foreignKeys = @ForeignKey(
        entity = ChildEntity.class,
        parentColumns = "id",
        childColumns = "child_id",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("child_id")}
)
public class MeasurementEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "child_id")
    public long childId;

    @ColumnInfo(name = "date")
    public String date; // format: "yyyy-MM-dd"

    @ColumnInfo(name = "weight")
    public double weight; // Berat badan dalam kg (misal: 6.8)

    @ColumnInfo(name = "height")
    public double height; // Tinggi/Panjang badan dalam cm (misal: 65.2)

    @ColumnInfo(name = "head_circ")
    public double headCirc; // Lingkar kepala dalam cm (misal: 41.5)

    @ColumnInfo(name = "notes")
    public String notes; // Catatan tambahan (opsional)

    @ColumnInfo(name = "created_at")
    public long createdAt;

    public MeasurementEntity() {}

    public MeasurementEntity(long childId, String date, double weight, double height, 
                             double headCirc, String notes, long createdAt) {
        this.childId = childId;
        this.date = date;
        this.weight = weight;
        this.height = height;
        this.headCirc = headCirc;
        this.notes = notes;
        this.createdAt = createdAt;
    }
}
