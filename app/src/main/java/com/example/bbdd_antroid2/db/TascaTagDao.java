package com.example.bbdd_antroid2.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface TascaTagDao {

    @Insert
    void insertTascaTag(TascaTag tascaTag);

    @Query("SELECT * FROM tasca_tag")
    List<TascaTag> getAllTascaTags();

    @Query("DELETE FROM tasca_tag WHERE tascaId = :tascaId AND tagId = :tagId")
    void deleteTascaTag(int tascaId, int tagId);

    @Query("SELECT tag.* FROM tag " +
            "INNER JOIN tasca_tag ON tag.id = tasca_tag.tagId " +
            "WHERE tasca_tag.tascaId = :tascaId")
    List<Tag> getTagsForTasca(int tascaId);

    @Query("SELECT tasca.* FROM tasca " +
            "INNER JOIN tasca_tag ON tasca.id = tasca_tag.tascaId " +
            "WHERE tasca_tag.tagId = :tagId")
    List<Tasca> getTasquesByTag(int tagId);
}