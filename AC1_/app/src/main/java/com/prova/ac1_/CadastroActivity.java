package com.prova.ac1_;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CadastroActivity extends AppCompatActivity {

    public static final String EXTRA_CONTATO_ID = "com.prova.ac1_.EXTRA_CONTATO_ID";
    public static final long ID_NOVO_CONTATO = -1L;

    private Database dbHelper;
    private SQLiteDatabase db;

    private long idContato = ID_NOVO_CONTATO;

    private EditText etNome;
    private EditText etTelefone;
    private EditText etEmail;
    private Spinner spCategoria;
    private EditText etCidade;
    private CheckBox cbFavorito;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cadastro);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.cadastro_root), (v, insets) -> {
            Insets b = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(b.left, b.top, b.right, b.bottom);
            return insets;
        });

        idContato = getIntent().getLongExtra(EXTRA_CONTATO_ID, ID_NOVO_CONTATO);
        if (idContato >= 0) {
            setTitle(R.string.title_edicao);
        } else {
            setTitle(R.string.title_cadastro);
        }

        dbHelper = new Database(this);
        db = dbHelper.getWritableDatabase();

        etNome = findViewById(R.id.etNome);
        etTelefone = findViewById(R.id.etTelefone);
        etEmail = findViewById(R.id.etEmail);
        spCategoria = findViewById(R.id.spCategoria);
        etCidade = findViewById(R.id.etCidade);
        cbFavorito = findViewById(R.id.cbFavorito);

        ArrayAdapter<CharSequence> ad = ArrayAdapter.createFromResource(
                this, R.array.categorias, android.R.layout.simple_spinner_item);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategoria.setAdapter(ad);

        // se veio id, carrega do banco pra editar
        if (idContato >= 0) {
            Cursor c = db.query(
                    Database.TABLE_CONTATOS,
                    null,
                    Database.COL_ID + " = ?",
                    new String[]{String.valueOf(idContato)},
                    null,
                    null,
                    null);
            if (c == null || !c.moveToFirst()) {
                if (c != null) {
                    c.close();
                }
                finish();
            } else {
                etNome.setText(c.getString(c.getColumnIndexOrThrow(Database.COL_NOME)));
                etTelefone.setText(c.getString(c.getColumnIndexOrThrow(Database.COL_TELEFONE)));
                etEmail.setText(c.getString(c.getColumnIndexOrThrow(Database.COL_EMAIL)));

                String catSalva = c.getString(c.getColumnIndexOrThrow(Database.COL_CATEGORIA));
                String[] listaCat = getResources().getStringArray(R.array.categorias);
                for (int i = 0; i < listaCat.length; i++) {
                    if (listaCat[i].equals(catSalva)) {
                        spCategoria.setSelection(i);
                        break;
                    }
                }

                String cid = c.getString(c.getColumnIndexOrThrow(Database.COL_CIDADE));
                if (cid == null) {
                    etCidade.setText("");
                } else {
                    etCidade.setText(cid);
                }

                int fav = c.getInt(c.getColumnIndexOrThrow(Database.COL_FAVORITO));
                cbFavorito.setChecked(fav == 1);

                c.close();
            }
        }

        Button btnSalvar = findViewById(R.id.btnSalvar);
        btnSalvar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nome = etNome.getText().toString().trim();
                String tel = etTelefone.getText().toString().trim();
                String email = etEmail.getText().toString().trim();

                if (nome.length() == 0 || tel.length() == 0 || email.length() == 0) {
                    Toast.makeText(CadastroActivity.this, R.string.msg_preencha_obrigatorios,
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                ContentValues valores = new ContentValues();
                valores.put(Database.COL_NOME, nome);
                valores.put(Database.COL_TELEFONE, tel);
                valores.put(Database.COL_EMAIL, email);
                valores.put(Database.COL_CATEGORIA, spCategoria.getSelectedItem().toString());
                valores.put(Database.COL_CIDADE, etCidade.getText().toString().trim());
                if (cbFavorito.isChecked()) {
                    valores.put(Database.COL_FAVORITO, 1);
                } else {
                    valores.put(Database.COL_FAVORITO, 0);
                }

                if (idContato < 0) {
                    db.insert(Database.TABLE_CONTATOS, null, valores);
                } else {
                    db.update(
                            Database.TABLE_CONTATOS,
                            valores,
                            Database.COL_ID + " = ?",
                            new String[]{String.valueOf(idContato)});
                }

                finish();
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (db != null && db.isOpen()) {
            db.close();
        }
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }
}
