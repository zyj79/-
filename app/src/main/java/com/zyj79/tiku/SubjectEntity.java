package com.zyj79.tiku;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "subjects", indices = {@Index(value = {"name"}, unique = true)})
public class SubjectEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String name;

    public SubjectEntity(String name) {
        this.name = name;
    }
}
