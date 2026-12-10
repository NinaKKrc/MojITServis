package com.example.mojitservis;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class RezervacijaActivity extends AppCompatActivity {

    private EditText vnosIme, vnosEposta, vnosTelefon, vnosOpis;
    private Button gumbDatum, gumbUra;
    private RadioGroup izbiraKontakta;
    private String naprava, poseg, kontakt = "";
    private Calendar datum = Calendar.getInstance();
    private int ura = 12, minuta = 0;
    private boolean datumIzbran = false, uraIzbrana = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_rezervacija);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets tipkovnica = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right,
                    Math.max(systemBars.bottom, tipkovnica.bottom));
            return insets;
        });

        naprava = getIntent().getStringExtra("naprava");
        if (naprava == null) {
            naprava = getString(R.string.racunalnik);
        }
        TextView naslov = findViewById(R.id.naslovRezervacije);
        naslov.setText(getString(R.string.naslov_rezervacije, naprava));

        vnosIme = findViewById(R.id.vnosIme);
        vnosEposta = findViewById(R.id.vnosEposta);
        vnosTelefon = findViewById(R.id.vnosTelefon);
        vnosOpis = findViewById(R.id.vnosOpis);
        gumbDatum = findViewById(R.id.gumbDatum);
        gumbUra = findViewById(R.id.gumbUra);
        izbiraKontakta = findViewById(R.id.izbiraKontakta);

        Spinner izbiraPosega = findViewById(R.id.izbiraPosega);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.posegi, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        izbiraPosega.setAdapter(adapter);
        poseg = getResources().getStringArray(R.array.posegi)[0];
        izbiraPosega.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                poseg = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        izbiraKontakta.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                RadioButton izbrani = findViewById(checkedId);
                if (izbrani != null) {
                    kontakt = izbrani.getText().toString();
                    Toast.makeText(RezervacijaActivity.this,
                            getString(R.string.kontakt_izbran, kontakt), Toast.LENGTH_SHORT).show();
                }
            }
        });

        findViewById(R.id.gumbNazaj).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        gumbDatum.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                izberiDatum();
            }
        });
        gumbUra.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                izberiUro();
            }
        });
        findViewById(R.id.gumbPotrdi).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                potrdiRezervacijo();
            }
        });

        // Besedilo polj Android shrani sam, izbrani termin pa shranimo posebej.
        if (savedInstanceState != null) {
            datum.setTimeInMillis(savedInstanceState.getLong("datum"));
            ura = savedInstanceState.getInt("ura");
            minuta = savedInstanceState.getInt("minuta");
            datumIzbran = savedInstanceState.getBoolean("datumIzbran");
            uraIzbrana = savedInstanceState.getBoolean("uraIzbrana");
            osveziTermin();
        }
    }

    private void izberiDatum() {
        DatePickerDialog okno = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        datum.set(year, month, dayOfMonth, 0, 0, 0);
                        datum.set(Calendar.MILLISECOND, 0);
                        datumIzbran = true;
                        osveziTermin();
                    }
                }, datum.get(Calendar.YEAR), datum.get(Calendar.MONTH), datum.get(Calendar.DAY_OF_MONTH));
        okno.getDatePicker().setMinDate(System.currentTimeMillis());
        okno.show();
    }

    private void izberiUro() {
        TimePickerDialog okno = new TimePickerDialog(this,
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                        ura = hourOfDay;
                        minuta = minute;
                        uraIzbrana = true;
                        osveziTermin();
                    }
                }, ura, minuta, true);
        okno.show();
    }

    private String datumBesedilo() {
        return new SimpleDateFormat("dd. MM. yyyy", Locale.getDefault()).format(datum.getTime());
    }

    private String uraBesedilo() {
        return String.format(Locale.getDefault(), "%02d:%02d", ura, minuta);
    }

    private void osveziTermin() {
        if (datumIzbran) {
            gumbDatum.setText(getString(R.string.datum_izpis, datumBesedilo()));
        }
        if (uraIzbrana) {
            gumbUra.setText(getString(R.string.ura_izpis, uraBesedilo()));
        }
    }

    private boolean preveriPolje(EditText polje) {
        if (polje.getText().toString().trim().isEmpty()) {
            polje.setError(getString(R.string.obvezno_polje));
            polje.requestFocus();
            return false;
        }
        polje.setError(null);
        return true;
    }

    private void potrdiRezervacijo() {
        if (!preveriPolje(vnosIme) || !preveriPolje(vnosEposta)
                || !preveriPolje(vnosTelefon) || !preveriPolje(vnosOpis)) {
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(vnosEposta.getText().toString().trim()).matches()) {
            vnosEposta.setError(getString(R.string.napacna_eposta));
            vnosEposta.requestFocus();
            return;
        }
        if (!datumIzbran) {
            Toast.makeText(this, R.string.manjka_datum, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!uraIzbrana) {
            Toast.makeText(this, R.string.manjka_ura, Toast.LENGTH_SHORT).show();
            return;
        }

        Calendar danes = Calendar.getInstance();
        danes.set(Calendar.HOUR_OF_DAY, 0);
        danes.set(Calendar.MINUTE, 0);
        danes.set(Calendar.SECOND, 0);
        danes.set(Calendar.MILLISECOND, 0);
        if (datum.before(danes)) {
            Toast.makeText(this, R.string.datum_preteklost, Toast.LENGTH_SHORT).show();
            return;
        }
        Calendar termin = (Calendar) datum.clone();
        termin.set(Calendar.HOUR_OF_DAY, ura);
        termin.set(Calendar.MINUTE, minuta);
        if (termin.before(Calendar.getInstance())) {
            Toast.makeText(this, R.string.ura_preteklost, Toast.LENGTH_SHORT).show();
            return;
        }
        if (izbiraKontakta.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, R.string.manjka_kontakt, Toast.LENGTH_SHORT).show();
            return;
        }
        RadioButton izbraniKontakt = findViewById(izbiraKontakta.getCheckedRadioButtonId());
        kontakt = izbraniKontakt.getText().toString();

        String povzetek = getString(R.string.povzetek, naprava, poseg,
                vnosIme.getText().toString().trim(), vnosEposta.getText().toString().trim(),
                vnosTelefon.getText().toString().trim(), vnosOpis.getText().toString().trim(),
                datumBesedilo(), uraBesedilo(), kontakt);

        new AlertDialog.Builder(this)
                .setTitle(R.string.potrditev_naslov)
                .setMessage(povzetek)
                .setPositiveButton(R.string.potrdi, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Toast.makeText(RezervacijaActivity.this,
                                R.string.uspesno, Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton(R.string.preklici, null)
                .show();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong("datum", datum.getTimeInMillis());
        outState.putInt("ura", ura);
        outState.putInt("minuta", minuta);
        outState.putBoolean("datumIzbran", datumIzbran);
        outState.putBoolean("uraIzbrana", uraIzbrana);
    }
}
