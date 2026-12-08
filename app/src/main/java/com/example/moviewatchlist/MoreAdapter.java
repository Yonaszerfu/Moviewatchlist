package com.example.moviewatchlist;

import android.content.Context;
import android.graphics.PorterDuff;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.util.List;

public class MoreAdapter extends ArrayAdapter<MoreOption> {
    public MoreAdapter(@NonNull Context context, @NonNull List<MoreOption> objects) {
        super(context, 0, objects);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_more_option, parent, false);
        }

        MoreOption option = getItem(position);
        ImageView icon = convertView.findViewById(R.id.optionIcon);
        TextView title = convertView.findViewById(R.id.optionTitle);

        if (option != null) {
            title.setText(option.getTitle());
            icon.setImageResource(option.getIconResId());
            icon.setColorFilter(option.getIconColor(), PorterDuff.Mode.SRC_IN);
        }

        return convertView;
    }
}