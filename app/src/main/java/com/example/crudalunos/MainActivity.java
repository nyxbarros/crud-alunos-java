package com.example.crudalunos;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import androidx.room.Room;

public class MainActivity extends AppCompatActivity {

    AppDatabase db;
    AlunoDao alunoDao;

    private EditText editNome, editCpf, editTelefone, editCurso, editEndereco;
    private ImageView imageView;
    private static final int CAMERA_PERMISSION_CODE = 100;
    private static final int REQUEST_IMAGE_CAPTURE = 200;
    private String idParaAtualizar = null;
    private byte[] fotoBytes = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1️⃣ Inicializa os componentes primeiro
        editNome = findViewById(R.id.inputNome);
        editCpf = findViewById(R.id.inputCpf);
        editTelefone = findViewById(R.id.inputTelefone);
        editCurso = findViewById(R.id.inputCurso);
        editEndereco = findViewById(R.id.inputEndereco);
        imageView = findViewById(R.id.imageView);

        // 2️⃣ Banco e DAO
        db = Room.databaseBuilder(
                getApplicationContext(),
                AppDatabase.class,
                "meu-banco"
        ).allowMainThreadQueries().build();
        alunoDao = db.alunoDao();

        // 3️⃣ Carrega dados para edição (se houver)
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            idParaAtualizar = extras.getString("id");

            editNome.setText(extras.getString("nome"));
            editCpf.setText(extras.getString("cpf"));
            editTelefone.setText(extras.getString("telefone"));
            editCurso.setText(extras.getString("curso"));
            editEndereco.setText(extras.getString("endereco"));

            byte[] fotoExistente = extras.getByteArray("foto");
            if (fotoExistente != null) {
                fotoBytes = fotoExistente;
                Bitmap bitmap = BitmapFactory.decodeByteArray(fotoExistente, 0, fotoExistente.length);
                imageView.setImageBitmap(bitmap);
            }

            Button btnSalvar = findViewById(R.id.buttonSalvar);
            btnSalvar.setText("Atualizar Dados");
        }
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
            Bundle extras = data.getExtras();
            Bitmap imageBitmap = (Bitmap) extras.get("data");
            if (imageBitmap != null) {
                // Exibe a imagem no ImageView
                imageView.setImageBitmap(imageBitmap);

                // Converte Bitmap para byte[] para salvar no banco
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                imageBitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream);
                fotoBytes = stream.toByteArray();
            }
        }
    }
    public void cadastrar(View v) {
        try {
            Aluno aluno = new Aluno();
            aluno.setNome(editNome.getText().toString());
            aluno.setCpf(editCpf.getText().toString());
            aluno.setTelefone(editTelefone.getText().toString());
            aluno.setCurso(editCurso.getText().toString());
            aluno.setEndereco(editEndereco.getText().toString());
            aluno.setFotoBytes(fotoBytes);

            if (idParaAtualizar == null) {
                // Insere novo aluno
                alunoDao.inserir(aluno);
                Toast.makeText(this, "Salvo com sucesso!", Toast.LENGTH_SHORT).show();
            } else {
                // Atualiza aluno existente
                aluno.setId(Integer.parseInt(idParaAtualizar));
                alunoDao.atualizar(aluno);
                Toast.makeText(this, "Atualizado com sucesso!", Toast.LENGTH_SHORT).show();
                idParaAtualizar = null; // Reseta para próximo cadastro
            }

            limparCampos();

        } catch (Exception e) {
            Toast.makeText(this, "Erro: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    private void limparCampos() {
        editNome.setText("");
        editCpf.setText("");
        editTelefone.setText("");
        editCurso.setText("");
        editEndereco.setText("");
        imageView.setImageResource(android.R.drawable.ic_menu_camera);
        fotoBytes = null;
        editNome.requestFocus();
    }

    public void tirarFoto(View view) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);
        } else {
            abrirCamera();
        }
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                abrirCamera();
            } else {
                Toast.makeText(this, "Permissão de câmera negada", Toast.LENGTH_SHORT).show();
            }
        }
    }
    private void abrirCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (cameraIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(cameraIntent, REQUEST_IMAGE_CAPTURE);
        }
    }
    public void exibirDados(View v) {
        Intent intent = new Intent(this, ListaAlunosActivity.class);
        startActivity(intent);
    }

}
