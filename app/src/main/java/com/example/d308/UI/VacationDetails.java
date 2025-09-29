package com.example.d308.UI;

import static android.app.PendingIntent.FLAG_IMMUTABLE;
import static android.app.ProgressDialog.show;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.DatePickerDialog.OnDateSetListener;
import android.app.PendingIntent;
import android.content.Context;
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

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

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

    DatePickerDialog.OnDateSetListener pickStartDate;
    DatePickerDialog.OnDateSetListener pickEndDate;

    final Calendar calendarStart = Calendar.getInstance();
    final Calendar calendarEnd = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_vacation_details);

        repository = new Repository(getApplication());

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

        //Replace old unvalidated string dates with format validated ones.
        //editStartDate.setText(start_date);
        //editEndDate.setText(end_date);

        final String myFormat = "MM/dd/yy";
        final SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);

        //Autopopulate correct date for viewing/updating existing vacations
        try {
            if (start_date != null && !start_date.isEmpty()){
                Date date = sdf.parse(start_date);
                calendarStart.setTime(date);
            }
        }
        catch (ParseException e) {
            e.printStackTrace();
        }
        updateLabel(editStartDate, calendarStart);

        try {
            if (end_date != null && !end_date.isEmpty()){
                Date date = sdf.parse(end_date);
                calendarEnd.setTime(date);
            }
        }
        catch (ParseException e) {
            e.printStackTrace();
        }
        updateLabel(editEndDate, calendarEnd);

        editStartDate.setOnClickListener(v -> {
            String info = editStartDate.getText().toString();
            if(info.equals("")) info = "01/01/2025";
            try {
                calendarStart.setTime(sdf.parse(info));
            }
            catch (ParseException e) {
                e.printStackTrace();
            }
            new DatePickerDialog(VacationDetails.this, pickStartDate,
                    calendarStart.get(Calendar.YEAR),
                    calendarStart.get(Calendar.MONTH),
                    calendarStart.get(Calendar.DAY_OF_MONTH)).show();
        });

        pickStartDate = (view, year, month, dayOfMonth) -> {
            calendarStart.set(Calendar.YEAR, year);
            calendarStart.set(Calendar.MONTH, month);
            calendarStart.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateLabel(editStartDate, calendarStart);
        };

        editEndDate.setOnClickListener(v -> {
            String info = editEndDate.getText().toString();
            if(info.equals("")) info = "01/01/2025";
            try {
                calendarEnd.setTime(sdf.parse(info));
            }
            catch (ParseException e) {
                e.printStackTrace();
            }
            new DatePickerDialog(VacationDetails.this, pickEndDate,
                    calendarEnd.get(Calendar.YEAR),
                    calendarEnd.get(Calendar.MONTH),
                    calendarEnd.get(Calendar.DAY_OF_MONTH)).show();
        });

        pickEndDate = (view, year, month, dayOfMonth) -> {
            calendarEnd.set(Calendar.YEAR, year);
            calendarEnd.set(Calendar.MONTH,month);
            calendarEnd.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateLabel(editEndDate, calendarEnd);
        };

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(VacationDetails.this, ExcursionDetails.class);
                intent.putExtra("vacationID", vacationID);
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

    private void updateLabel(EditText editText, Calendar calendar){
        String myFormat = "MM/dd/yy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        editText.setText(sdf.format(calendar.getTime()));
    }
    private boolean isVacationRangeValid() {
        return !calendarEnd.before(calendarStart);
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_vacation_details, menu);
        return true;
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId()==android.R.id.home){
            this.finish();
            return true;
        }
        if (item.getItemId()==R.id.vacationnotify){
            String startFromScreen = editStartDate.getText().toString();
            String endFromScreen = editEndDate.getText().toString();
            String myFormat = "MM/dd/yy";
            SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
            Date screenStartDate = null;
            Date screenEndDate = null;
            try {
                screenStartDate = sdf.parse(String.valueOf(startFromScreen));
                screenEndDate = sdf.parse(String.valueOf(endFromScreen));
            }
            catch (ParseException e) {
                e.printStackTrace();
            }
            Long trigger = screenStartDate.getTime();
            Long trigger2 = screenEndDate.getTime();

            Intent intent = new Intent(VacationDetails.this, MyReceiver.class);
            String vacationTitle = editName.getText().toString();
            String start_text = String.format("Your vacation, '%s' starts today! ☺", vacationTitle);
            intent.putExtra("startExtra", start_text);
            PendingIntent sender=PendingIntent.getBroadcast(VacationDetails.this, ++MainActivity.numAlert, intent, PendingIntent.FLAG_IMMUTABLE);
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            alarmManager.set(AlarmManager.RTC_WAKEUP, trigger, sender);

            Intent endIntent = new Intent(VacationDetails.this, MyReceiver.class);
            String endText = String.format("Your vacation, '%s', ends today! ☹", vacationTitle);
            endIntent.putExtra("endExtra", endText);

            PendingIntent sender2=PendingIntent.getBroadcast(VacationDetails.this, ++MainActivity.numAlert, endIntent, PendingIntent.FLAG_IMMUTABLE);
            alarmManager.set(AlarmManager.RTC_WAKEUP, trigger2, sender2);

            return true;
        }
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
            if (!isVacationRangeValid()){
                Toast.makeText(this, "No vacations to the past! End date must be after start date.", Toast.LENGTH_LONG).show();
                //return to ensure save does NOT continue
                return true;
            }
            Vacation vacation;
            if (vacationID == -1) {
                if (repository.getnAllVacations().size() == 0) vacationID = 1;
                else
                    vacationID = repository.getnAllVacations().get(repository.getnAllVacations().size() - 1).getVacationID() + 1;
                vacation = new Vacation(0,
                    editName.getText().toString(),
                    editLodging.getText().toString(),
                    new SimpleDateFormat("MM/dd/yy", Locale.US).format(calendarStart.getTime()),
                    new SimpleDateFormat("MM/dd/yy", Locale.US).format(calendarEnd.getTime())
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