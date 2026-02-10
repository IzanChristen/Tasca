package com.example.bbdd_antroid2.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface TascaDao {

    @Insert
    long insertTasca(Tasca tasca);

    @Update
    void updateTasca(Tasca tasca);

    @Query("SELECT * FROM tasca")
    List<Tasca> getAllTasques();

    @Query("SELECT * FROM tasca WHERE id = :id")
    Tasca getTascaById(int id);

    @Query("DELETE FROM tasca WHERE id = :id")
    void deleteTasca(int id);
}