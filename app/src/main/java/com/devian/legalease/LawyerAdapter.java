package com.devian.legalease;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class LawyerAdapter extends RecyclerView.Adapter<LawyerAdapter.LawyerViewHolder> {

    private List<Lawyer> lawyerList;

    public LawyerAdapter(List<Lawyer> lawyerList) {
        this.lawyerList = lawyerList;
    }

    @NonNull
    @Override
    public LawyerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_lawyer, parent, false);
        return new LawyerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LawyerViewHolder holder, int position) {
        Lawyer lawyer = lawyerList.get(position);
        holder.textViewName.setText(lawyer.getName());
        holder.textViewSpecialization.setText(lawyer.getSpecialization());
        holder.textViewContact.setText(lawyer.getContact());
        holder.textViewLocation.setText(lawyer.getLocation());
    }

    @Override
    public int getItemCount() {
        return lawyerList.size();
    }

    public static class LawyerViewHolder extends RecyclerView.ViewHolder {
        TextView textViewName, textViewSpecialization, textViewContact, textViewLocation;

        public LawyerViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.textViewName);
            textViewSpecialization = itemView.findViewById(R.id.textViewSpecialization);
            textViewContact = itemView.findViewById(R.id.textViewContact);
            textViewLocation = itemView.findViewById(R.id.textViewLocation);
        }
    }
}