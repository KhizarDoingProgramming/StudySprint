package com.example.studysprint;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

/**
 * Resource Hub screen: uses the framework default {@link ArrayAdapter}
 * together with an internal string-array data source to populate a ListView.
 * Tapping an item opens a popup menu with extra options.
 */
public class ResourcesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resources);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeButtonEnabled(true);
        }
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Internal data source: string-array defined in res/values/strings.xml
        String[] resources = getResources().getStringArray(R.array.resource_items);

        ListView listView = findViewById(R.id.listResources);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, R.layout.item_resource, R.id.tvResourceTitle, resources);
        listView.setAdapter(adapter);

        TextView tvEmpty = findViewById(R.id.tvEmptyResources);
        tvEmpty.setVisibility(resources.length == 0 ? View.VISIBLE : View.GONE);

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                showResourcePopupMenu(view, resources[position]);
            }
        });
    }

    private void showResourcePopupMenu(View anchor, final String resource) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenuInflater().inflate(R.menu.menu_resource_popup, popup.getMenu());
        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(android.view.MenuItem item) {
                int itemId = item.getItemId();
                String action;
                if (itemId == R.id.action_open) {
                    action = "Open";
                } else if (itemId == R.id.action_bookmark) {
                    action = "Bookmark";
                } else if (itemId == R.id.action_share) {
                    action = "Share";
                } else {
                    return false;
                }
                Toast.makeText(ResourcesActivity.this,
                        getString(R.string.msg_resource_action, action, resource),
                        Toast.LENGTH_SHORT).show();
                return true;
            }
        });
        popup.show();
    }
}
