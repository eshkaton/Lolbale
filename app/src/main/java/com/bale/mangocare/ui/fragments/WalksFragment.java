package com.bale.mangocare.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.bale.mangocare.R;
import com.bale.mangocare.data.model.PetModel;
import com.bale.mangocare.ui.main.WalkActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class WalksFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_walks, container, false);
        v.findViewById(R.id.btnStartWalk).setOnClickListener(x -> elegirMascota());
        return v;
    }

    /** Carga las mascotas del usuario y deja elegir quién sale a pasear. */
    private void elegirMascota() {
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        if (u == null) return;
        FirebaseFirestore.getInstance().collection("usuarios").document(u.getUid())
                .collection("mascotas").get()
                .addOnSuccessListener(snap -> {
                    if (!isAdded()) return;
                    List<PetModel> pets = new ArrayList<>();
                    for (DocumentSnapshot d : snap.getDocuments()) {
                        PetModel p = d.toObject(PetModel.class);
                        if (p != null) { p.setId(d.getId()); pets.add(p); }
                    }
                    if (pets.isEmpty()) {
                        Toast.makeText(requireContext(), "Primero agrega una mascota", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String[] nombres = new String[pets.size()];
                    for (int i = 0; i < pets.size(); i++) nombres[i] = pets.get(i).getNombre();
                    new AlertDialog.Builder(requireContext())
                            .setTitle("¿Quién sale a pasear?")
                            .setItems(nombres, (dlg, i) -> startActivity(
                                    new Intent(requireContext(), WalkActivity.class)
                                            .putExtra("petId", pets.get(i).getId())
                                            .putExtra("petName", pets.get(i).getNombre())))
                            .show();
                })
                .addOnFailureListener(e -> {
                    if (isAdded()) Toast.makeText(requireContext(), "Error de conexión: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}