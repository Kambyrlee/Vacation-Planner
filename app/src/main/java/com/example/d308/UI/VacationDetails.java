package com.example.d308.UI;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.d308.R;
import com.example.d308.database.Repository;
import com.example.d308.entities.Excursion;
import com.example.d308.entities.Vacation;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class VacationDetails extends AppCompatActivity {
    String title;
    String lodging;
    String start_date;
    String end_date;
    int vacationID;

    EditText editName;
    EditText editLodging;
    EditText editStartDate;
    EditText editEndDate;
    Repository repository;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_vacation_details);

        FloatingActionButton fab = findViewById(R.id.floatingActionButton4);

        vacationID = getIntent().getIntExtra("vacationID", -1);

        editName = findViewById(R.id.vacation_title_user);
        editLodging = findViewById(R.id.vacation_lodging_user);
        editStartDate = findViewById(R.id.vacation_start_user);
        editEndDate = findViewById(R.id.vacation_end_user);
        title = getIntent().getStringExtra("title");
        lodging = getIntent().getStringExtra("lodging");
        start_date = getIntent().getStringExtra("start_date");
        end_date = getIntent().getStringExtra("end_date");
        editName.setText(title);
        editLodging.setText(lodging);
        editStartDate.setText(start_date);
        editEndDate.setText(end_date);

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(VacationDetails.this, ExcursionDetails.class);
                startActivity(intent);
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        RecyclerView recyclerView = findViewById(R.id.excursion_recycler_view);
        repository = new Repository(getApplication());
        final ExcursionAdapter excursionAdapter = new ExcursionAdapter(this);
        recyclerView.setAdapter(excursionAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        List<Excursion> filteredExcursions = new ArrayList<>();
        for (Excursion e : repository.getnAllExcursions()) {
            if (e.getVacationID() == vacationID) filteredExcursions.add(e);
        }
        excursionAdapter.setExcursions(filteredExcursions);
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_vacation_details, menu);
        return true;
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId()== R.id.vacationshare){

            StringBuilder shareText = new StringBuilder();

            shareText.append("✨Vacation Details✨\n");
            shareText.append("Title: ").append(editName.getText().toString()).append("\n");
            shareText.append("Lodging: ").append(editLodging.getText().toString()).append("\n");
            shareText.append("Start Date: ").append(editStartDate.getText().toString()).append("\n");
            shareText.append("End Date: ").append(editEndDate.getText().toString()).append("\n");

            List<Excursion> shareExcursions = repository.getnAssociatedExcursions(vacationID);
            if (shareExcursions != null && !shareExcursions.isEmpty()){
                shareText.append("~Excursions~\n");
                for (Excursion excursion : shareExcursions) {
                    shareText.append("• ")
                            .append(excursion.getExcursionTitle())
                            .append("(")
                            .append(excursion.getExcursionDate())
                            .append(")\n");
                }
            }

            Intent sentIntent = new Intent();
            sentIntent.setAction(Intent.ACTION_SEND);

            sentIntent.putExtra(Intent.EXTRA_TEXT, shareText.toString());
            sentIntent.setType("text/plain");
            Intent shareIntent=Intent.createChooser(sentIntent, null);
            startActivity(shareIntent);
            return true;
        }
        if (item.getItemId()==R.id.vacationdelete){
            List<Excursion> associatedExcursions = repository.getnAssociatedExcursions(vacationID);

            if (associatedExcursions != null && !associatedExcursions.isEmpty()){
                Toast.makeText(this, "Unable to delete a vacation with associated excursions", Toast.LENGTH_LONG).show();
            }
            else {
            Vacation vacation = new Vacation(
                    vacationID,
                    editName.getText().toString(),
                    editLodging.getText().toString(),
                    editStartDate.getText().toString(),
                    editEndDate.getText().toString()
            );
            repository.delete(vacation);
            Toast.makeText(this,"Vacation successfully deleted", Toast.LENGTH_SHORT).show();

            this.finish();
            return true;
            }
        }

        if (item.getItemId() == R.id.vacationsave) {
            Vacation vacation;
            if (vacationID == -1) {
                if (repository.getnAllVacations().size() == 0) vacationID = 1;
                else
                    vacationID = repository.getnAllVacations().get(repository.getnAllVacations().size() - 1).getVacationID() + 1;
                vacation = new Vacation(0,
                    editName.getText().toString(),
                    editLodging.getText().toString(),
                    editStartDate.getText().toString(),
                    editEndDate.getText().toString()
                    );
                    repository.insert(vacation);
                    this.finish();

            }
            else {
                vacation = new Vacation(vacationID, editName.getText().toString(), editLodging.getText().toString(), editStartDate.getText().toString(), editEndDate.getText().toString());
                repository.update(vacation);
                this.finish();
            }
        }
        return true;
    }
    @Override
    protected void onResume(){
        super.onResume();
        List<Excursion> associatedExcursions = repository.getnAssociatedExcursions(vacationID);
        RecyclerView recyclerView=findViewById(R.id.excursion_recycler_view);
        final ExcursionAdapter excursionAdapter = new ExcursionAdapter(this);
        recyclerView.setAdapter(excursionAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        excursionAdapter.setExcursions(associatedExcursions);
    }
}