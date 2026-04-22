package com.example.crudalunos;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap; // ADICIONADO
import android.graphics.BitmapFactory; // ADICIONADO
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView; // ADICIONADO
import android.widget.PopupMenu;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;

import android.graphics.Color; // ADICIONADO para o cabeçalho

import java.util.List;

public class ListaAlunosActivity extends AppCompatActivity {

    AppDatabase db;
    AlunoDao alunoDao;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.lista_alunos);

        db = Room.databaseBuilder(
                getApplicationContext(),
                AppDatabase.class,
                "meu-banco"
        ).allowMainThreadQueries().build();

        alunoDao = db.alunoDao();

        exibirDadosNaTabela();
    }

    private void exibirDadosNaTabela() {
        TableLayout tableAlunos = findViewById(R.id.tableAlunos);

        int count = tableAlunos.getChildCount();
        if (count > 1) {
            tableAlunos.removeViews(1, count - 1);
        }

        try {
            List<Aluno> lista = alunoDao.listarTodos();

            for (Aluno aluno : lista) {

                TableRow linha = new TableRow(this);

                String idAluno = String.valueOf(aluno.getId());
                String nomeAluno = aluno.getNome();

                linha.addView(criarCelula(idAluno));
                linha.addView(criarCelula(aluno.getNome()));
                linha.addView(criarCelula(aluno.getCpf()));
                linha.addView(criarCelula(aluno.getTelefone()));
                linha.addView(criarCelula(aluno.getCurso()));
                linha.addView(criarCelula(aluno.getEndereco()));

                // FOTO
                ImageView imgMiniatura = new ImageView(this);

                if (aluno.getFotoBytes() != null) {
                    Bitmap bitmap = BitmapFactory.decodeByteArray(
                            aluno.getFotoBytes(), 0, aluno.getFotoBytes().length
                    );
                    imgMiniatura.setImageBitmap(bitmap);
                } else {
                    imgMiniatura.setImageResource(android.R.drawable.ic_menu_camera);
                }

                TableRow.LayoutParams params = new TableRow.LayoutParams(100, 100);
                imgMiniatura.setLayoutParams(params);
                imgMiniatura.setPadding(8, 8, 8, 8);

                linha.addView(imgMiniatura);

                linha.setOnClickListener(v -> mostrarMenu(v, idAluno, nomeAluno));

                tableAlunos.addView(linha);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void mostrarMenu(View v, String id, String nome) {
        PopupMenu popup = new PopupMenu(this, v);
        popup.getMenu().add("Editar " + nome);
        popup.getMenu().add("Excluir " + nome);

        popup.setOnMenuItemClickListener(item -> {
            if (item.getTitle().toString().contains("Editar")) {
                abrirEdicao(id);
            } else {
                excluirAluno(id);
            }
            return true;
        });
        popup.show();
    }

    private void abrirEdicao(String id) {
        try {
            Aluno aluno = null;

            for (Aluno a : alunoDao.listarTodos()) {
                if (a.getId() == Integer.parseInt(id)) {
                    aluno = a;
                    break;
                }
            }

            if (aluno != null) {
                Intent intent = new Intent(this, MainActivity.class);

                intent.putExtra("id", String.valueOf(aluno.getId()));
                intent.putExtra("nome", aluno.getNome());
                intent.putExtra("cpf", aluno.getCpf());
                intent.putExtra("telefone", aluno.getTelefone());
                intent.putExtra("curso", aluno.getCurso());
                intent.putExtra("endereco", aluno.getEndereco());

                if (aluno.getFotoBytes() != null) {
                    intent.putExtra("foto", aluno.getFotoBytes());
                }

                startActivity(intent);
                finish();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void excluirAluno(String id) {
        try {
            Aluno aluno = new Aluno();
            aluno.setId(Integer.parseInt(id));

            alunoDao.deletar(aluno);

            Toast.makeText(this, "Excluído com sucesso!", Toast.LENGTH_SHORT).show();
            recreate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private TextView criarCelula(String texto) {
        TextView tv = new TextView(this);
        tv.setText(texto != null ? texto : "");
        tv.setPadding(15, 15, 15, 15);
        return tv;
    }
}
