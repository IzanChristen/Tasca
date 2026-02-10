package com.example.bbdd_antroid2.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface TagDao {

    @Insert
    long insertTag(Tag tag);

    @Query("SELECT * FROM tag")
    List<Tag> getAllTags();

    @Query("SELECT * FROM tag WHERE nom = :nom LIMIT 1")
    Tag getTagByNom(String nom);

    @Query("SELECT * FROM tag WHERE id = :id")
    Tag getTagById(int id);
}