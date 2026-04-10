package com.prova.ac1_;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final int MENU_EXCLUIR = 1;

    private Database dbHelper;
    private SQLiteDatabase db;
    private SimpleCursorAdapter adapter;

    private Spinner spCategoria;
    private CheckBox cbFavoritos;
    private EditText etBusca;
    private Spinner spOrdem;
    private ListView listView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        View raiz = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(raiz, (v, insets) -> {
            Insets b = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(b.left, b.top, b.right, b.bottom);
            return insets;
        });

        dbHelper = new Database(this);
        db = dbHelper.getWritableDatabase();

        spCategoria = findViewById(R.id.spFiltroCategoria);
        cbFavoritos = findViewById(R.id.cbSomenteFavoritos);
        etBusca = findViewById(R.id.etBuscaNome);
        spOrdem = findViewById(R.id.spOrdenacao);
        listView = findViewById(R.id.listViewContatos);

        // botao novo contato
        Button btnNovo = findViewById(R.id.btnNovoContato);
        btnNovo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(MainActivity.this, CadastroActivity.class);
                startActivity(i);
            }
        });

        // filtro por categoria
        ArrayAdapter<CharSequence> adCat = ArrayAdapter.createFromResource(
                this, R.array.filtro_categorias, android.R.layout.simple_spinner_item);
        adCat.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategoria.setAdapter(adCat);
        spCategoria.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                atualizarLista();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // so favoritos
        cbFavoritos.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                atualizarLista();
            }
        });

        // busca pelo nome
        etBusca.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                atualizarLista();
            }
        });

        // ordenacao A-Z ou Z-A
        ArrayAdapter<CharSequence> adOrd = ArrayAdapter.createFromResource(
                this, R.array.ordenacao_nome, android.R.layout.simple_spinner_item);
        adOrd.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spOrdem.setAdapter(adOrd);
        spOrdem.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                atualizarLista();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // lista
        String[] de = {
                Database.COL_NOME,
                Database.COL_TELEFONE,
                Database.COL_EMAIL,
                Database.COL_CATEGORIA,
                Database.COL_CIDADE
        };
        int[] para = {
                R.id.tvNome,
                R.id.tvTelefone,
                R.id.tvEmail,
                R.id.tvCategoria,
                R.id.tvCidade
        };
        adapter = new SimpleCursorAdapter(this, R.layout.item_contato, null, de, para, 0);
        listView.setAdapter(adapter);
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Cursor c = (Cursor) parent.getItemAtPosition(position);
                if (c != null) {
                    long idContato = c.getLong(c.getColumnIndexOrThrow("_id"));
                    Intent i = new Intent(MainActivity.this, CadastroActivity.class);
                    i.putExtra(CadastroActivity.EXTRA_CONTATO_ID, idContato);
                    startActivity(i);
                }
            }
        });
        registerForContextMenu(listView);
    }

    @Override
    protected void onResume() {
        super.onResume();
        atualizarLista();
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        menu.add(0, MENU_EXCLUIR, 0, R.string.menu_excluir);
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        if (item.getItemId() == MENU_EXCLUIR) {
            AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
            if (info != null) {
                Cursor c = (Cursor) listView.getItemAtPosition(info.position);
                if (c != null) {
                    long idApagar = c.getLong(c.getColumnIndexOrThrow("_id"));
                    db.delete(Database.TABLE_CONTATOS, Database.COL_ID + " = ?",
                            new String[]{String.valueOf(idApagar)});
                    atualizarLista();
                }
            }
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private Cursor montarConsulta() {
        String colunas = Database.COL_ID + " AS _id, "
                + Database.COL_NOME + ", "
                + Database.COL_TELEFONE + ", "
                + Database.COL_EMAIL + ", "
                + Database.COL_CATEGORIA + ", "
                + Database.COL_CIDADE + ", "
                + Database.COL_FAVORITO;

        String sql = "SELECT " + colunas + " FROM " + Database.TABLE_CONTATOS;

        ArrayList<String> partesWhere = new ArrayList<String>();
        ArrayList<String> valores = new ArrayList<String>();

        String cat = spCategoria.getSelectedItem().toString();
        String todas = getResources().getStringArray(R.array.filtro_categorias)[0];
        if (!cat.equals(todas)) {
            partesWhere.add(Database.COL_CATEGORIA + " = ?");
            valores.add(cat);
        }

        if (cbFavoritos.isChecked()) {
            partesWhere.add(Database.COL_FAVORITO + " = 1");
        }

        String textoBusca = etBusca.getText().toString().trim();
        if (textoBusca.length() > 0) {
            partesWhere.add("(" + Database.COL_NOME + " COLLATE NOCASE) LIKE ?");
            valores.add("%" + textoBusca + "%");
        }

        if (partesWhere.size() > 0) {
            sql = sql + " WHERE ";
            for (int i = 0; i < partesWhere.size(); i++) {
                if (i > 0) {
                    sql = sql + " AND ";
                }
                sql = sql + partesWhere.get(i);
            }
        }

        if (spOrdem.getSelectedItemPosition() == 0) {
            sql = sql + " ORDER BY " + Database.COL_NOME + " COLLATE NOCASE ASC";
        } else {
            sql = sql + " ORDER BY " + Database.COL_NOME + " COLLATE NOCASE DESC";
        }

        String[] args = new String[valores.size()];
        for (int i = 0; i < valores.size(); i++) {
            args[i] = valores.get(i);
        }
        if (args.length == 0) {
            return db.rawQuery(sql, null);
        }
        return db.rawQuery(sql, args);
    }

    private void atualizarLista() {
        if (adapter == null) {
            return;
        }
        Cursor novo = montarConsulta();
        Cursor velho = adapter.swapCursor(novo);
        if (velho != null && !velho.isClosed()) {
            velho.close();
        }
    }

    @Override
    protected void onDestroy() {
        if (adapter != null) {
            Cursor c = adapter.getCursor();
            if (c != null && !c.isClosed()) {
                c.close();
            }
            adapter.changeCursor(null);
        }
        if (db != null && db.isOpen()) {
            db.close();
        }
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }
}
