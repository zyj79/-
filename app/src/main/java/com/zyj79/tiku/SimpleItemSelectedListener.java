package com.zyj79.tiku;

import android.widget.AdapterView;

/** Small listener adapter for dynamically-created filter spinners. */
final class SimpleItemSelectedListener implements AdapterView.OnItemSelectedListener {
    interface Selection { void selected(int position); }
    private final Selection selection;

    SimpleItemSelectedListener(Selection selection) { this.selection = selection; }

    @Override public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
        selection.selected(position);
    }

    @Override public void onNothingSelected(AdapterView<?> parent) { }
}
