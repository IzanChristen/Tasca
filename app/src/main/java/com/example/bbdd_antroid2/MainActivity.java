package com.example.bbdd_antroid2;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import com.example.bbdd_antroid2.db.*;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private DBManager db;
    private TascaDao tascaDao;
    private TagDao tagDao;
    private TascaTagDao tascaTagDao;

    private EditText editTitol, editDescripcio, editNouTag;
    private Spinner spinnerEstat, spinnerTagsFiltre;
    private LinearLayout tagsContainer;
    private ListView listViewTasques;
    private TextView tvLlistaTasques;

    private ArrayAdapter<String> estatAdapter;
    private ArrayAdapter<String> tagsFiltreAdapter;
    private ArrayAdapter<String> listAdapter;

    private List<Tag> todosLosTags = new ArrayList<>();
    private Map<Integer, CheckBox> tagCheckBoxes = new HashMap<>();
    private List<Tasca> tareasMostradas = new ArrayList<>();

    private ExecutorService executorService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        executorService = Executors.newSingleThreadExecutor();

        inicializarVistas();
        inicializarDB();

        executorService.execute(() -> {
            try {
                Thread.sleep(500); // Pequeña pausa para asegurar inicialización
                runOnUiThread(this::cargarTags);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });

        configurarListeners();
    }

    private void inicializarVistas() {
        editTitol = findViewById(R.id.editTitol);
        editDescripcio = findViewById(R.id.editDescripcio);
        editNouTag = findViewById(R.id.editNouTag);
        spinnerEstat = findViewById(R.id.spinnerEstat);
        spinnerTagsFiltre = findViewById(R.id.spinnerTagsFiltre);
        tagsContainer = findViewById(R.id.tagsContainer);
        listViewTasques = findViewById(R.id.listViewTasques);
        tvLlistaTasques = findViewById(R.id.tvLlistaTasques);

        String[] estados = {"pendent", "en procés", "completada"};
        estatAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, estados);
        estatAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEstat.setAdapter(estatAdapter);

        listAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1);
        listViewTasques.setAdapter(listAdapter);
    }

    private void inicializarDB() {
        db = DBManager.getDbInstance(this);
        tascaDao = db.tascaDao();
        tagDao = db.tagDao();
        tascaTagDao = db.tascaTagDao();
    }

    private void cargarTags() {
        executorService.execute(() -> {
            try {
                todosLosTags = tagDao.getAllTags();
                runOnUiThread(this::actualizarInterfazTags);
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(this, "Error carregant tags: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
            }
        });
    }

    private void actualizarInterfazTags() {
        tagsContainer.removeAllViews();
        tagCheckBoxes.clear();

        for (Tag tag : todosLosTags) {
            CheckBox checkBox = new CheckBox(this);
            checkBox.setText(tag.getNom());
            checkBox.setTag(tag.getId());
            tagsContainer.addView(checkBox);
            tagCheckBoxes.put(tag.getId(), checkBox);
        }

        List<String> nombresTags = new ArrayList<>();
        nombresTags.add("-- Selecciona un tag --");
        for (Tag tag : todosLosTags) {
            nombresTags.add(tag.getNom());
        }

        tagsFiltreAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, nombresTags);
        tagsFiltreAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTagsFiltre.setAdapter(tagsFiltreAdapter);
    }

    private void configurarListeners() {
        Button btnAfegirTasca = findViewById(R.id.btnAfegirTasca);
        btnAfegirTasca.setOnClickListener(v -> afegirTasca());

        Button btnAfegirTag = findViewById(R.id.btnAfegirTag);
        btnAfegirTag.setOnClickListener(v -> afegirTag());

        Button btnVeureTotes = findViewById(R.id.btnVeureTotes);
        btnVeureTotes.setOnClickListener(v -> veureTotesTasques());

        Button btnFiltrarTag = findViewById(R.id.btnFiltrarTag);
        btnFiltrarTag.setOnClickListener(v -> filtrarPerTag());

        listViewTasques.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < tareasMostradas.size()) {
                mostrarDetallesTasca(tareasMostradas.get(position));
            }
        });
    }

    private void afegirTasca() {
        final String titol = editTitol.getText().toString().trim();
        final String descripcio = editDescripcio.getText().toString().trim();
        final String estat = spinnerEstat.getSelectedItem().toString();

        if (titol.isEmpty()) {
            Toast.makeText(this, "Introdueix un títol", Toast.LENGTH_SHORT).show();
            return;
        }

        // Guardar los tags seleccionados antes de ejecutar en otro thread
        final List<Integer> tagsSeleccionados = new ArrayList<>();
        for (Map.Entry<Integer, CheckBox> entry : tagCheckBoxes.entrySet()) {
            if (entry.getValue().isChecked()) {
                tagsSeleccionados.add(entry.getKey());
            }
        }

        executorService.execute(() -> {
            try {
                long currentTime = System.currentTimeMillis();
                Tasca tasca = new Tasca(titol, descripcio, estat, currentTime, currentTime);
                long tascaId = tascaDao.insertTasca(tasca);

                // Insertar las relaciones con los tags seleccionados
                for (Integer tagId : tagsSeleccionados) {
                    TascaTag tascaTag = new TascaTag((int) tascaId, tagId);
                    tascaTagDao.insertTascaTag(tascaTag);
                }

                runOnUiThread(() -> {
                    Toast.makeText(this, "Tasca afegida correctament!", Toast.LENGTH_SHORT).show();
                    limpiarFormulario();
                    veureTotesTasques();
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(this, "Error afegint tasca: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
            }
        });
    }

    private void afegirTag() {
        final String nomTag = editNouTag.getText().toString().trim();

        if (nomTag.isEmpty()) {
            Toast.makeText(this, "Introdueix un nom per al tag", Toast.LENGTH_SHORT).show();
            return;
        }

        executorService.execute(() -> {
            try {
                Tag tagExistente = tagDao.getTagByNom(nomTag);
                if (tagExistente != null) {
                    runOnUiThread(() ->
                            Toast.makeText(this, "Aquest tag ja existeix", Toast.LENGTH_SHORT).show());
                    return;
                }

                tagDao.insertTag(new Tag(nomTag));

                runOnUiThread(() -> {
                    Toast.makeText(this, "Tag afegit correctament!", Toast.LENGTH_SHORT).show();
                    editNouTag.setText("");
                    cargarTags();
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(this, "Error afegint tag: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
            }
        });
    }

    private void veureTotesTasques() {
        executorService.execute(() -> {
            try {
                tareasMostradas = tascaDao.getAllTasques();
                if (tareasMostradas == null) {
                    tareasMostradas = new ArrayList<>();
                }

                runOnUiThread(() -> {
                    tvLlistaTasques.setText("TOTES LES TASQUES (" + tareasMostradas.size() + ")");
                    mostrarTasquesEnLista(tareasMostradas);
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(this, "Error carregant tasques: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
            }
        });
    }

    private void filtrarPerTag() {
        final String tagSeleccionado = spinnerTagsFiltre.getSelectedItem().toString();

        if (tagSeleccionado.equals("-- Selecciona un tag --")) {
            Toast.makeText(this, "Selecciona un tag vàlid", Toast.LENGTH_SHORT).show();
            return;
        }

        executorService.execute(() -> {
            try {
                Tag tag = tagDao.getTagByNom(tagSeleccionado);
                if (tag != null) {
                    tareasMostradas = tascaTagDao.getTasquesByTag(tag.getId());
                    if (tareasMostradas == null) {
                        tareasMostradas = new ArrayList<>();
                    }

                    runOnUiThread(() -> {
                        tvLlistaTasques.setText("TASQUES AMB TAG: " + tagSeleccionado +
                                " (" + tareasMostradas.size() + ")");
                        mostrarTasquesEnLista(tareasMostradas);
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(this, "Error filtrant tasques: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
            }
        });
    }

    private void mostrarTasquesEnLista(List<Tasca> tasques) {
        listAdapter.clear();

        if (tasques == null || tasques.isEmpty()) {
            listAdapter.add("No hi ha tasques per mostrar");
            listAdapter.notifyDataSetChanged();
            return;
        }

        executorService.execute(() -> {
            try {
                List<String> items = new ArrayList<>();

                for (Tasca tasca : tasques) {
                    List<Tag> tags = tascaTagDao.getTagsForTasca(tasca.getId());
                    StringBuilder tagsStr = new StringBuilder();

                    if (tags != null) {
                        for (Tag tag : tags) {
                            tagsStr.append(tag.getNom()).append(" ");
                        }
                    }

                    String item = tasca.getTitol() + " [" + tasca.getEstat() + "]\n" +
                            "Tags: " + (tagsStr.toString().isEmpty() ? "Sense tags" : tagsStr.toString());
                    items.add(item);
                }

                runOnUiThread(() -> {
                    listAdapter.clear();
                    listAdapter.addAll(items);
                    listAdapter.notifyDataSetChanged();
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(this, "Error mostrant tasques: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
            }
        });
    }

    private void mostrarDetallesTasca(final Tasca tasca) {
        if (tasca == null) {
            return;
        }

        executorService.execute(() -> {
            try {
                List<Tag> tags = tascaTagDao.getTagsForTasca(tasca.getId());
                StringBuilder tagsStr = new StringBuilder();

                if (tags != null) {
                    for (Tag tag : tags) {
                        if (tagsStr.length() > 0) {
                            tagsStr.append(", ");
                        }
                        tagsStr.append(tag.getNom());
                    }
                }

                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                String descripcion = tasca.getDescripcio();
                if (descripcion == null || descripcion.isEmpty()) {
                    descripcion = "Sense descripció";
                }

                String detalles = "ID: " + tasca.getId() + "\n" +
                        "Títol: " + tasca.getTitol() + "\n" +
                        "Descripció: " + descripcion + "\n" +
                        "Estat: " + tasca.getEstat() + "\n" +
                        "Data creació: " + dateFormat.format(new Date(tasca.getDataCreacio())) + "\n" +
                        "Data últim canvi: " + dateFormat.format(new Date(tasca.getDataCanvi())) + "\n" +
                        "Tags: " + (tagsStr.toString().isEmpty() ? "Sense tags" : tagsStr.toString());

                runOnUiThread(() ->
                        new AlertDialog.Builder(MainActivity.this)
                                .setTitle("Detalls de la tasca")
                                .setMessage(detalles)
                                .setPositiveButton("Tancar", null)
                                .show());
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(this, "Error mostrant detalls: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
            }
        });
    }

    private void limpiarFormulario() {
        editTitol.setText("");
        editDescripcio.setText("");
        spinnerEstat.setSelection(0);

        for (CheckBox checkBox : tagCheckBoxes.values()) {
            checkBox.setChecked(false);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarTags();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}