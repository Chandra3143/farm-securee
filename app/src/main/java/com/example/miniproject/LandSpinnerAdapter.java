package com.example.miniproject;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.util.List;

public class LandSpinnerAdapter extends ArrayAdapter<Land> {

    private final LayoutInflater mInflater;
    private final int mResource;
    private final List<Land> lands;

    public LandSpinnerAdapter(@NonNull Context context, int resource, @NonNull List<Land> objects) {
        super(context, resource, 0, objects);
        mInflater = LayoutInflater.from(context);
        mResource = resource;
        lands = objects;
    }

    @Override
    public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        return createItemView(position, convertView, parent);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        return createItemView(position, convertView, parent);
    }

    private View createItemView(int position, View convertView, ViewGroup parent) {
        final View view = mInflater.inflate(mResource, parent, false);

        TextView textView = view.findViewById(android.R.id.text1);
        Land land = lands.get(position);
        textView.setText(land.name);

        return view;
    }
}
