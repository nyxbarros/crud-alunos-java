package com.example.crudalunos;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {Aluno.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {

    public abstract AlunoDao alunoDao();
}