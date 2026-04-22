package com.example.crudalunos;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;
import androidx.room.Update;

import java.util.List;

@Dao
public interface AlunoDao {

    @Insert
    void inserir(Aluno aluno);

    @Update
    void atualizar(Aluno aluno);

    @Delete
    void deletar(Aluno aluno);

    @Query("SELECT * FROM alunos")
    List<Aluno> listarTodos();
}