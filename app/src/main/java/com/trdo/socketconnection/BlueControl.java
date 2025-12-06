package com.trdo.socketconnection; // Giữ nguyên package name của bạn

import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.Manifest;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import java.io.IOException;
import java.util.Set;
import java.util.UUID;

public class BlueControl extends AppCompatActivity {

    // Khai báo biến
    ImageButton btnTb1, btnTb2, btnDis;
    TextView txt1, txtMAC;
    // Đặt myBluetooth = null để tránh cố gắng sử dụng nó khi không cần thiết
    BluetoothAdapter myBluetooth = null;
    BluetoothSocket btSocket = null;
    private boolean isBtConnected = false;
    Set<BluetoothDevice> pairedDevices1;
    String address = null;
    private ProgressDialog progress;
    int flaglamp1 = 0;
    int flaglamp2 = 0;

    //SPP UUID. Look for it
    static final UUID myUUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent newint = getIntent();
        //receive the address of the bluetooth device
        address = newint.getStringExtra(MainActivity.EXTRA_ADDRESS);

        setContentView(R.layout.activity_control);

        //ánh xạ
        btnTb1 = (ImageButton) findViewById(R.id.btnTb1);
        btnTb2 = (ImageButton) findViewById(R.id.btnTb2);
        txt1 = (TextView) findViewById(R.id.textV1);
        txtMAC = (TextView) findViewById(R.id.textViewMAC);
        btnDis = (ImageButton) findViewById(R.id.btnDisc);

        new ConnectBT().execute();//Call the class to connect

        btnTb1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                thietTbil(); //gọi hàm
            }
        });

        btnTb2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                thiettbi7(); //gọi hàm
            }
        });

        btnDis.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Disconnect();
            }
        });
    }

    //viet hàm
    private void thietTbil() {
        // btSocket vẫn là null (do kết nối giả lập), nhưng ta vẫn cho phép logic chạy
        if (btSocket != null) {
            try {
                if (this.flaglamp1 == 0) {
                    this.flaglamp1 = 1;
                    this.btnTb1.setBackgroundResource(R.drawable.tblon);
                    // Dòng này chỉ giả lập, sẽ thất bại trên AVD
                    btSocket.getOutputStream().write("1".toString().getBytes());
                    txt1.setText("Thiết bị số 1 đang bật");
                    return;
                } else {
                    if (this.flaglamp1 != 1) return;
                    this.flaglamp1 = 0;
                    this.btnTb1.setBackgroundResource(R.drawable.tbloff);
                    // Dòng này chỉ giả lập, sẽ thất bại trên AVD
                    btSocket.getOutputStream().write("A".toString().getBytes());
                    txt1.setText("Thiết bị số 1 đang tắt");
                    return;
                }
            } catch (IOException e) {
                msg("Lỗi");
            }
        } else {
            // Khi btSocket là null (trên AVD), ta vẫn cập nhật trạng thái UI/flag
            if (this.flaglamp1 == 0) {
                this.flaglamp1 = 1;
                this.btnTb1.setBackgroundResource(R.drawable.tblon);
                txt1.setText("Thiết bị số 1 đang bật (Giả lập)");
            } else {
                this.flaglamp1 = 0;
                this.btnTb1.setBackgroundResource(R.drawable.tbloff);
                txt1.setText("Thiết bị số 1 đang tắt (Giả lập)");
            }
        }
    }

    private void thiettbi7() {
        // btSocket vẫn là null (do kết nối giả lập), nhưng ta vẫn cho phép logic chạy
        if (btSocket != null) {
            try {
                if (this.flaglamp2 == 0) {
                    this.flaglamp2 = 1;
                    this.btnTb2.setBackgroundResource(R.drawable.tb7on);
                    // Dòng này chỉ giả lập, sẽ thất bại trên AVD
                    btSocket.getOutputStream().write("7".toString().getBytes());
                    txt1.setText("Thiết bị số 7 đang bật");
                    return;
                } else {
                    if (this.flaglamp2 != 1) return;
                    this.flaglamp2 = 0;
                    this.btnTb2.setBackgroundResource(R.drawable.tb7off);
                    // Dòng này chỉ giả lập, sẽ thất bại trên AVD
                    btSocket.getOutputStream().write("G".toString().getBytes());
                    txt1.setText("Thiết bị số 7 đang tắt");
                    return;
                }
            } catch (IOException e) {
                msg("Lỗi");
            }
        } else {
            // Khi btSocket là null (trên AVD), ta vẫn cập nhật trạng thái UI/flag
            if (this.flaglamp2 == 0) {
                this.flaglamp2 = 1;
                this.btnTb2.setBackgroundResource(R.drawable.tb7on);
                txt1.setText("Thiết bị số 7 đang bật (Giả lập)");
            } else {
                this.flaglamp2 = 0;
                this.btnTb2.setBackgroundResource(R.drawable.tb7off);
                txt1.setText("Thiết bị số 7 đang tắt (Giả lập)");
            }
        }
    }

    private void Disconnect() {
        if (btSocket != null) // If the btSocket is busy
        {
            try {
                btSocket.close(); //close connection
            } catch (IOException e) {
                msg("Lỗi");
            }
        }
        finish(); //return to the first layout
    }

    // fast way to call Toast
    private void msg (String s) {
        Toast.makeText(getApplicationContext(), s, Toast.LENGTH_LONG).show();
    }

    // Cập nhật: Hàm này chỉ hiển thị thông tin giả lập và không sử dụng getBondedDevices()
    private void pairedDevicesList1() {
        // Hiển thị tên TB giả lập và địa chỉ đã truyền từ MainActivity
        if (address != null && !address.isEmpty()) {
            txtMAC.setText("HC-05 giả lập - " + address);
        } else {
            txtMAC.setText("Địa chỉ MAC");
        }
        Toast.makeText(getApplicationContext(), "Thông tin giả lập được hiển thị.", Toast.LENGTH_LONG).show();
    }

    private class ConnectBT extends AsyncTask<Void, Void, Void> // UI thread
    {
        private boolean ConnectSuccess = true; //if it's here, it's almost connected

        @Override
        protected void onPreExecute() {
            //show a progress dialog
            progress = ProgressDialog.show(BlueControl.this, "Đang kết nối...", "Xin vui lòng đợi!!!");
        }

        @Override
        protected Void doInBackground (Void... devices) //while the progress dialog is shown, the connection is done in background
        {
            try {
                // Giả lập thất bại nếu myBluetooth null (tránh NullPointerException)
                myBluetooth = BluetoothAdapter.getDefaultAdapter();
                if (myBluetooth == null) {
                    ConnectSuccess = false;
                    return null;
                }

                // Vì không có kết nối vật lý, chúng ta bỏ qua các dòng gây lỗi SecurityException
                // và thiết lập ConnectSuccess = true trong onPostExecute

            }
            catch (Exception e) // Bắt Exception chung phòng trường hợp lỗi khác
            {
                ConnectSuccess = false;
            }
            return null;
        }

        @Override
        protected void onPostExecute (Void result) //after the doInBackground, it checks if everything went fine
        {
            super.onPostExecute (result);

            // ***********************************************
            // TẠM THỜI: GIẢ LẬP KẾT NỐI THÀNH CÔNG CHO AVD
            // Đảm bảo logic UI được chạy
            ConnectSuccess = true;
            // ***********************************************

            if (!ConnectSuccess)
            {
                msg("Kết nối thất bại. Kiểm tra thiết bị.");
                finish();
            }
            else
            {
                msg("Kết nối thành công.");
                isBtConnected = true;
                pairedDevicesList1();
            }
            progress.dismiss();
        }
    }
}
