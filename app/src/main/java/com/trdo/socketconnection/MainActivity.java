package com.trdo.socketconnection; // Giữ nguyên package name của bạn

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import java.util.Set;
import android.widget.Toast;
import android.content.Intent;
import androidx.core.app.ActivityCompat;
import android.Manifest;
import android.content.pm.PackageManager;
import android.view.View;
import java.util.ArrayList;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {
    Button btnPaired;
    ListView listDanhSach;
    public static int REQUEST_BLUETOOTH = 1;
    //Bluetooth
    private BluetoothAdapter myBluetooth = null;
    private Set<BluetoothDevice> pairedDevices;
    public static String EXTRA_ADDRESS = "device_address";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ********* BƯỚC 1: YÊU CẦU QUYỀN RUNTIME *********
        // Cần thiết để tránh SecurityException
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.BLUETOOTH_CONNECT,
                            Manifest.permission.BLUETOOTH_SCAN,
                            Manifest.permission.ACCESS_FINE_LOCATION
                    },
                    REQUEST_BLUETOOTH);
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    REQUEST_BLUETOOTH);
        }
        // ****************************************************

        setContentView(R.layout.activity_main);

        //ánh xạ
        btnPaired = (Button) findViewById(R.id.btnTimthietbi);
        listDanhSach = (ListView) findViewById(R.id.listTb);

        //Kiểm tra thiết bị có Bluetooth
        myBluetooth = BluetoothAdapter.getDefaultAdapter();

        if(myBluetooth == null) {
            //Show a message. that the device has no bluetooth adapter
            Toast.makeText(getApplicationContext(), "Thiết bị Bluetooth chưa bật", Toast.LENGTH_LONG).show();
            //finish apk
            finish();
        } else if(!myBluetooth.isEnabled()){
            //Ask to the user turn the bluetooth on
            Intent turnBTon = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);

            // Không cần kiểm tra quyền ở đây vì đã gọi requestPermissions ở trên
            Toast.makeText(getApplicationContext(), "Thiết bị Bluetooth đã bật", Toast.LENGTH_LONG).show();
            startActivityForResult(turnBTon, REQUEST_BLUETOOTH);
        }
        //Kết thúc kiểm tra thiết bị có bluetooth

        // thực hiện tìm thiết bị
        btnPaired.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // KIỂM TRA: BẮT BUỘC DÒNG TOAST NÀY PHẢI HIỆN RA KHI NHẤN NÚT
                Toast.makeText(getApplicationContext(), "Nút đã được nhấn! Đang tìm TB...", Toast.LENGTH_SHORT).show();
                pairedDevicesList(); //gọi hàm tìm thiết bị
            }
        });
    }

    //viet hom
    private void pairedDevicesList() {

        // ********* BƯỚC 2: CHỈ SỬ DỤNG LOGIC GIẢ LẬP *********
        // Bỏ qua tất cả logic kiểm tra quyền và lấy thiết bị thực tế để tránh SecurityException/Lỗi Runtime

        ArrayList list = new ArrayList();

        // CẬP NHẬT: Luôn thêm một thiết bị giả lập vào danh sách để kiểm tra luồng
        list.add("HC-05 giả lập" + "\n" + "00:00:00:00:00:00");
        Toast.makeText(getApplicationContext(), "Đang sử dụng giả lập.", Toast.LENGTH_LONG).show();

        // ****************************************************

        final ArrayAdapter adapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, list);
        listDanhSach.setAdapter(adapter);
        listDanhSach.setOnItemClickListener(myListClickListener); //Method called when the device from the list is clicked
    }

    private AdapterView.OnItemClickListener myListClickListener = new AdapterView.OnItemClickListener() {
        public void onItemClick (AdapterView<?> av, View v, int arg2, long arg3) {
            // Get the device MAC address, which is the last 17 chars in the View
            String info = ((TextView) v).getText().toString();
            String address = info.substring(info.length() - 17);

            // Make an intent to start next activity.
            Intent i = new Intent(MainActivity.this, BlueControl.class);

            //Change the activity.
            i.putExtra(EXTRA_ADDRESS, address); //this will be received at BlueControl (class)
            startActivity(i);
        }
    };
}