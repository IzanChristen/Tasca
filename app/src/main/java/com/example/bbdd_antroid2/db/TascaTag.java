package com.example.bbdd_antroid2.db;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;

@Entity(
        tableName = "tasca_tag",
        primaryKeys = {"tascaId", "tagId"},
        foreignKeys = {
                @ForeignKey(entity = Tasca.class, parentColumns = "id", childColumns = "tascaId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Tag.class, parentColumns = "id", childColumns = "tagId", onDelete = ForeignKey.CASCADE)
        }
)
public class TascaTag {

    @ColumnInfo(name = "tascaId")
    public int tascaId;

    @ColumnInfo(name = "tagId")
    public int tagId;

    public TascaTag(int tascaId, int tagId) {
        this.tascaId = tascaId;
        this.tagId = tagId;
    }
}
