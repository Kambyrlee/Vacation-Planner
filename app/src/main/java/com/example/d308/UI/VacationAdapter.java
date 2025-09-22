package com.example.d308.UI;

import android.content.Context;
import android.content.Intent;
import android.text.Layout;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.d308.R;
import com.example.d308.entities.Vacation;

import java.util.List;

public class VacationAdapter extends RecyclerView.Adapter<VacationAdapter.VacationViewHolder> {
    private List<Vacation> nVacations;
    private final Context context;
    private final LayoutInflater nInflater;
    public VacationAdapter(Context context){
        nInflater= LayoutInflater.from(context);
        this.context=context;
    }
    public class VacationViewHolder extends RecyclerView.ViewHolder{
        private final TextView vacationItemView;
        public VacationViewHolder(@NonNull View itemView) {
            super(itemView);
            vacationItemView=itemView.findViewById(R.id.textView7);
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position=getBindingAdapterPosition();
                    final Vacation current=nVacations.get(position);
                    Intent intent=new Intent(context, VacationDetails.class);
                    intent.putExtra("vacationID", current.getVacationID());
                    intent.putExtra("title", current.getVacationTitle());
                    intent.putExtra("lodging", current.getLodging());
                    intent.putExtra("start_date", current.getStartDate());
                    intent.putExtra("end_date", current.getEndDate());
                    context.startActivity(intent);

                }
            });
        }
    }

    @NonNull
    @Override
    public VacationAdapter.VacationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView=nInflater.inflate(R.layout.vacation_list_item,parent,false);
        return new VacationViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull VacationAdapter.VacationViewHolder holder, int position) {
        if(nVacations!=null){
            Vacation current=nVacations.get(position);
            String name=current.getVacationTitle();
            holder.vacationItemView.setText(name);
        }
        else {
            holder.vacationItemView.setText("No vacation title");
        }

    }

    @Override
    public int getItemCount() {
        if(nVacations!=null){
            return nVacations.size();
        }
        else return 0;
    }

    public void setVacations(List<Vacation> vacations){
        nVacations=vacations;
        notifyDataSetChanged();
    }


}
