package com.example.d308.UI;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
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

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ExcursionDetails extends AppCompatActivity {
    String excursionTitle;
    String excursionDate;
    int excursionID;
    int vacationID;
    EditText editExcursionTitle;
    EditText editExcursionDate;
    Repository repository;
    DatePickerDialog.OnDateSetListener pickExcursionDate;
    final Calendar calendarExcursion = Calendar.getInstance();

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

        String myFormat = "MM/dd/yy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);

        editExcursionDate.setOnClickListener(v -> {
            String info = editExcursionDate.getText().toString();
            if (info.equals("")) info = "01/01/2025";

            try {
                calendarExcursion.setTime(sdf.parse(info));
            }
            catch (ParseException e) {
                e.printStackTrace();
            }

            new DatePickerDialog(ExcursionDetails.this, pickExcursionDate,
                    calendarExcursion.get(Calendar.YEAR),
                    calendarExcursion.get(Calendar.MONTH),
                    calendarExcursion.get(Calendar.DAY_OF_MONTH)).show();
        });

        pickExcursionDate = (view, year, month, dayOfMonth) -> {
            calendarExcursion.set(Calendar.YEAR, year);
            calendarExcursion.set(Calendar.MONTH, month);
            calendarExcursion.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateExcursionDateLabel();
        };

        editExcursionDate.setText(excursionDate);
        excursionID=getIntent().getIntExtra("id", -1);
        vacationID= getIntent().getIntExtra("vacationID", -1);

        Spinner spinner = findViewById(R.id.spinner);
        ArrayList<Vacation> vacationArrayList=new ArrayList<>();

        vacationArrayList.addAll(repository.getnAllVacations());

        ArrayAdapter<Vacation>vacationAdapter=new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, vacationArrayList);
        spinner.setAdapter(vacationAdapter);
        int spinnerIndex = 0;
        for (int i = 0; i < repository.getnAllVacations().size(); i++) {
            if (repository.getnAllVacations().get(i).getVacationID() == vacationID) {
                spinnerIndex = i;
                break;
            }
        }
        spinner.setSelection(spinnerIndex);


    }

    private void updateExcursionDateLabel() {
        String myFormat = "MM/dd/yy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        editExcursionDate.setText(sdf.format(calendarExcursion.getTime()));
    }

    private boolean isExcursionDuringVacation(int vacationID){
        Vacation vacation = repository.getVacationByID(vacationID);

        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy", Locale.US);
        try {
            Date vacationStart = sdf.parse(vacation.getStartDate());
            Date vacationEnd = sdf.parse(vacation.getEndDate());
            Date excursionDate = sdf.parse(editExcursionDate.getText().toString());

            if (excursionDate.before(vacationStart) || excursionDate.after(vacationEnd)) {
                return false;
            }
        }
        catch (ParseException e) {
            e.printStackTrace();
        }
        return true;
    }

    public boolean onCreateOptionsMenu(Menu menu){
        getMenuInflater().inflate(R.menu.menu_excursion_details, menu);
        return true;
    }
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId()==R.id.excursionnotify){
            String dateFromScreen = editExcursionDate.getText().toString();
            String myFormat = "MM/dd/yy";
            SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
            Date screenDate = null;
            try {
                screenDate = sdf.parse(String.valueOf(dateFromScreen));
            }
            catch (ParseException e) {
                e.printStackTrace();
            }
            Long trigger = screenDate.getTime();

            Intent intent = new Intent(ExcursionDetails.this, MyReceiver.class);
            String excursionTitle = editExcursionTitle.getText().toString();
            String excursionText = String.format("Your excursion, '%s', is today!", excursionTitle);
            intent.putExtra("excursionExtra", excursionText);
            PendingIntent sender = PendingIntent.getBroadcast(ExcursionDetails.this, ++MainActivity.numAlert, intent, PendingIntent.FLAG_IMMUTABLE);
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            alarmManager.set(AlarmManager.RTC_WAKEUP, trigger, sender);

            return true;
        }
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

            if (!isExcursionDuringVacation(vacationID)){
                Toast.makeText(this, "Excursion date must be during selected vacation", Toast.LENGTH_LONG).show();
                return true;
            }
            if (excursionID == -1) {
                if (repository.getnAllExcursions().size() == 0)
                    excursionID = 1;
                else
                    excursionID = repository.getnAllExcursions().get(repository.getnAllExcursions().size() - 1).getExcursionID() + 1;
                excursion = new Excursion(0,
                        editExcursionTitle.getText().toString(),
                        new SimpleDateFormat("MM/dd/yy", Locale.US).format(calendarExcursion.getTime()),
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
        this.finish();
        return true;
        }
    }