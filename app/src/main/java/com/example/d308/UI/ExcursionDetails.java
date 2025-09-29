package com.example.d308.UI;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.d308.R;
import com.example.d308.database.Repository;
import com.example.d308.entities.Excursion;
import com.example.d308.entities.Vacation;

import java.util.ArrayList;

public class ExcursionDetails extends AppCompatActivity {
    String excursionTitle;
    String excursionDate;
    int excursionID;
    int vacationID;
    EditText editExcursionTitle;
    EditText editExcursionDate;
    Repository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_excursion_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        repository = new Repository(getApplication());
        excursionTitle =getIntent().getStringExtra("title");
        editExcursionTitle =findViewById(R.id.excursion_title_user);
        editExcursionTitle.setText(excursionTitle);
        excursionDate =getIntent().getStringExtra("date");
        editExcursionDate=findViewById(R.id.excursion_date_user);
        editExcursionDate.setText(excursionDate);
        excursionID=getIntent().getIntExtra("id", -1);
        vacationID= getIntent().getIntExtra("vacationID", -1);

        Spinner spinner = findViewById(R.id.spinner);
        ArrayList<Vacation> vacationArrayList=new ArrayList<>();

        vacationArrayList.addAll(repository.getnAllVacations());

        ArrayAdapter<Vacation>vacationAdapter=new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, vacationArrayList);
        spinner.setAdapter(vacationAdapter);
        spinner.setSelection(0);


    }

    public boolean onCreateOptionsMenu(Menu menu){
        getMenuInflater().inflate(R.menu.menu_excursion_details, menu);
        return true;
    }
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId()==R.id.excursiondelete){
            Excursion excursion = new Excursion(
                    excursionID,
                    editExcursionTitle.getText().toString(),
                    editExcursionDate.getText().toString(),
                    vacationID
            );
            repository.delete(excursion);
            Toast.makeText(this, "Excursion successfully deleted", Toast.LENGTH_SHORT).show();

            this.finish();
            return true;
        }
        if (item.getItemId()==R.id.excursionsave){
            Excursion excursion;
            Spinner spinner = findViewById(R.id.spinner);
            Vacation selectedVacation =(Vacation) spinner.getSelectedItem();
            vacationID = selectedVacation.getVacationID();
            if (excursionID == -1) {
                if (repository.getnAllExcursions().size() == 0)
                    excursionID = 1;
                else
                    excursionID = repository.getnAllExcursions().get(repository.getnAllExcursions().size() - 1).getExcursionID() + 1;
                excursion = new Excursion(0,
                        editExcursionTitle.getText().toString(),
                        editExcursionDate.getText().toString(),
                        vacationID
                );
                repository.insert(excursion);
                this.finish();
            }
            else {
                excursion = new Excursion(excursionID, editExcursionTitle.getText().toString(), editExcursionDate.getText().toString(), vacationID);
                repository.update(excursion);
                }
            }
        return true;
        }
    }