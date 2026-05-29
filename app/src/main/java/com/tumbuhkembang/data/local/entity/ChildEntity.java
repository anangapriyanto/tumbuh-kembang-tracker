package com.tumbuhkembang.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "children",
    foreignKeys = @ForeignKey(
        entity = UserEntity.class,
        parentColumns = "id",
        childColumns = "user_id",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("user_id")}
)
public class ChildEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "user_id")
    public long userId;

    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "birth_date")
    public String birthDate; // format: "yyyy-MM-dd"

    @ColumnInfo(name = "gender")
    public String gender; // "L" (Laki-laki) atau "P" (Perempuan)

    @ColumnInfo(name = "birth_weight")
    public double birthWeight; // dalam gram (misal: 3200)

    @ColumnInfo(name = "birth_height")
    public double birthHeight; // dalam cm (misal: 49.5)

    @ColumnInfo(name = "birth_head_circ")
    public double birthHeadCirc; // dalam cm (misal: 33.0)

    @ColumnInfo(name = "photo_path")
    public String photoPath; // Lokasi penyimpanan internal foto profil anak

    @ColumnInfo(name = "doctor_name")
    public String doctorName; // Nama dokter/bidan

    public ChildEntity() {}

    public ChildEntity(long userId, String name, String birthDate, String gender, 
                       double birthWeight, double birthHeight, double birthHeadCirc,
                       String photoPath, String doctorName) {
        this.userId = userId;
        this.name = name;
        this.birthDate = birthDate;
        this.gender = gender;
        this.birthWeight = birthWeight;
        this.birthHeight = birthHeight;
        this.birthHeadCirc = birthHeadCirc;
        this.photoPath = photoPath;
        this.doctorName = doctorName;
    }
}
