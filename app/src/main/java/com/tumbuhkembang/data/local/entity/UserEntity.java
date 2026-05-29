package com.tumbuhkembang.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class UserEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "email")
    public String email;

    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "password")
    public String password;

    @ColumnInfo(name = "created_at")
    public long createdAt;

    @ColumnInfo(name = "deleted_at")
    public Long deletedAt; // Nullable for soft-delete

    public UserEntity() {}

    public UserEntity(String email, String name, String password, long createdAt) {
        this.email = email;
        this.name = name;
        this.password = password;
        this.createdAt = createdAt;
    }
}
