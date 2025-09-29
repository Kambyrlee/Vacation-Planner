package com.example.d308.database;

import android.app.Application;

import com.example.d308.dao.ExcursionDAO;
import com.example.d308.dao.VacationDAO;
import com.example.d308.entities.Excursion;
import com.example.d308.entities.Vacation;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Repository {
    private ExcursionDAO nExcursionDAO;
    private VacationDAO nVacationDAO;

    private List<Vacation> nAllVacations;
    private List<Excursion> nAllExcursions;

    private static int NUMBER_OF_THREADS=4;
    static final ExecutorService databaseExecutor= Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public Repository(Application application){
        VacationDatabaseBuilder db=VacationDatabaseBuilder.getDatabase(application);
        nExcursionDAO=db.excursionDAO();
        nVacationDAO=db.vacationDAO();
    }

    public List<Vacation>getnAllVacations(){
        databaseExecutor.execute(()->{
            nAllVacations=nVacationDAO.getAllVacations();
        });

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        return nAllVacations;
    }

    public void insert(Vacation vacation){
        databaseExecutor.execute(()->{
            nVacationDAO.insert(vacation);
        });

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void update(Vacation vacation){
        databaseExecutor.execute(()->{
            nVacationDAO.update(vacation);
        });

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    public void delete(Vacation vacation){
        databaseExecutor.execute(()->{
            nVacationDAO.delete(vacation);
        });

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    public List<Excursion>getnAllExcursions(){
        databaseExecutor.execute(()->{
            nAllExcursions=nExcursionDAO.getAllExcursions();
        });

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        return nAllExcursions;
    }

    public List<Excursion>getnAssociatedExcursions(int vacationID){
        databaseExecutor.execute(()->{
            nAllExcursions=nExcursionDAO.getAssociatedExcursions(vacationID);
        });

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        return nAllExcursions;
    }
    public void insert(Excursion excursion){
        databaseExecutor.execute(()->{
            nExcursionDAO.insert(excursion);
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void update(Excursion excursion){
        databaseExecutor.execute(()->{
            nExcursionDAO.update(excursion);
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void delete(Excursion excursion){
        databaseExecutor.execute(()->{
            nExcursionDAO.delete(excursion);
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    public Vacation getVacationByID(int vacationID) {
        List<Vacation> allVacations = getnAllVacations();
        for (Vacation v : allVacations) {
            if (v.getVacationID() == vacationID) return v;
        }
        return null;
    }

}
