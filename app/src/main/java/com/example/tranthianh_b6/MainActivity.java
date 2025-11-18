package com.example.tranthianh_b6;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private List<CongViec> congViecList;
    private ArrayAdapter<CongViec> adapter;
    private ListView listView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setSupportActionBar(findViewById(R.id.toolbar));

        databaseHelper = new DatabaseHelper(this);
        listView = findViewById(R.id.list_view);
        congViecList = new ArrayList<>();

        loadCongViec();

        adapter = new ArrayAdapter<CongViec>(this, R.layout.list_item_todo, congViecList) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                if (convertView == null) {
                    convertView = LayoutInflater.from(getContext()).inflate(R.layout.list_item_todo, parent, false);
                }

                TextView textView = convertView.findViewById(R.id.text_view_todo);
                ImageView imageViewEdit = convertView.findViewById(R.id.image_view_edit);
                ImageView imageViewDelete = convertView.findViewById(R.id.image_view_delete);

                final CongViec congViec = getItem(position);
                textView.setText(congViec.getTenCongViec());

                imageViewEdit.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showUpdateDialog(congViec);
                    }
                });

                imageViewDelete.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showDeleteDialog(congViec);
                    }
                });

                return convertView;
            }
        };

        listView.setAdapter(adapter);
    }

    private void loadCongViec() {
        congViecList.clear();
        congViecList.addAll(databaseHelper.getAllCongViec());
        if(adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_add) {
            showAddDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showAddDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.MyAlertDialogStyle);
        builder.setTitle("Thêm công việc");

        final EditText input = new EditText(this);
        builder.setView(input);

        builder.setPositiveButton("Thêm", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String tenCongViec = input.getText().toString();
                if (!tenCongViec.isEmpty()) {
                    databaseHelper.addCongViec(new CongViec(0, tenCongViec));
                    loadCongViec();
                } else {
                    Toast.makeText(MainActivity.this, "Vui lòng nhập tên công việc", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Hủy", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });

        builder.show();
    }

    private void showUpdateDialog(final CongViec congViec) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.MyAlertDialogStyle);
        builder.setTitle("Cập nhật công việc");

        final EditText input = new EditText(this);
        input.setText(congViec.getTenCongViec());
        builder.setView(input);

        builder.setPositiveButton("Xác nhận", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String tenCongViec = input.getText().toString();
                if (!tenCongViec.isEmpty()) {
                    congViec.setTenCongViec(tenCongViec);
                    databaseHelper.updateCongViec(congViec);
                    loadCongViec();
                } else {
                    Toast.makeText(MainActivity.this, "Vui lòng nhập tên công việc", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Hủy", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });

        builder.show();
    }

    private void showDeleteDialog(final CongViec congViec) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.MyAlertDialogStyle);
        builder.setTitle("Xóa công việc");
        builder.setMessage("Bạn có muốn xóa công việc " + congViec.getTenCongViec() + " không?");

        builder.setPositiveButton("Có", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                databaseHelper.deleteCongViec(congViec);
                loadCongViec();
            }
        });
        builder.setNegativeButton("Không", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });

        builder.show();
    }
}
