package com.example.kuyatechfix;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class TechnicianAdapter extends RecyclerView.Adapter<TechnicianAdapter.ViewHolder> {

    private Context context;
    private List<Technician> technicianList;

    // ✅ Updated constructor with context
    public TechnicianAdapter(Context context, List<Technician> technicianList) {
        this.context = context;
        this.technicianList = technicianList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_technician, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Technician tech = technicianList.get(position);

        holder.textName.setText(tech.getName());
        holder.textSkill.setText("Skill: " + tech.getSkill());
        holder.textPhone.setText("📞 " + tech.getPhone());

        // ✅ Load image safely with Glide
        Glide.with(context)
                .load(tech.getImageUri()) // make sure your Technician class has getImageUri()
                .placeholder(R.drawable.ic_person) // default icon
                .into(holder.imageTechnician);
    }

    @Override
    public int getItemCount() {
        return technicianList.size();
    }

    // ✅ ViewHolder
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textName, textSkill, textPhone;
        ImageView imageTechnician;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.textTechName);
            textSkill = itemView.findViewById(R.id.textTechSkill);
            textPhone = itemView.findViewById(R.id.textTechPhone);
            imageTechnician = itemView.findViewById(R.id.imageTechnician);
        }
    }
}
