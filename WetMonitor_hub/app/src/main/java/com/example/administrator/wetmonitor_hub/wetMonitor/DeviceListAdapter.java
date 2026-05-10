package com.example.administrator.wetmonitor_hub.wetMonitor;


import static com.example.administrator.wetmonitor_hub.wetMonitor.MainActivity.ch;
import static com.example.administrator.wetmonitor_hub.wetMonitor.MainActivity.writeDataToCharacteristic;

import java.util.ArrayList;
import java.util.Arrays;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import com.example.administrator.wetmonitor_hub.dbcontrol.BleDevice;
import com.example.administrator.wetmonitor_hub.R;

@SuppressLint("SimpleDateFormat")
public class DeviceListAdapter extends BaseAdapter {
    private ArrayList<BleDevice> mBleDevices;
    private BleDevice tmpDevice;
    private LayoutInflater mInflater;
    private static BluetoothGatt mBluetoothGatt;
    private Activity activity;
    private BluetoothDevice bluetoothDevice;
    byte[] dataToWrite;
    public DeviceListAdapter(Activity par) {
        super();
        mBleDevices = new ArrayList<BleDevice>();
        mInflater = par.getLayoutInflater();
        activity = par;

    }
    public void addDevice(String name, String address, int rssi, String value , String battery,String pid) {
        tmpDevice = new BleDevice(name, address, null, null, null,pid);
        if (mBleDevices.contains(tmpDevice) == false) {
            tmpDevice.setmName(name);
            tmpDevice.setmRSSI(rssi);
            tmpDevice.setmValue(value);
            tmpDevice.setmBattery(battery);
            mBleDevices.add(tmpDevice);
        } else {
            upDateDevice(address, rssi, value, true,battery,pid);
        }
    }
    public void delete(String address ) {
        tmpDevice = new BleDevice(null, address, null, null, null,null);
        tmpDevice.clear();
        for(int i=0;i<mBleDevices.size();i++){
            if(mBleDevices.get(i).getmAddress().equals(address)){
                mBleDevices.remove(i);
                break;
            }
        }
    }

    public void upDateDevice(String address, int rssi, String value, boolean isDevice ,String battery,String pid) {
        tmpDevice = new BleDevice(null, address, null, null, null,null);
        tmpDevice.clear();
        for(int i=0;i<mBleDevices.size();i++){
            if(mBleDevices.get(i).getmAddress().equals(address)){
                mBleDevices.get(i).setmRSSI(rssi);
                mBleDevices.get(i).setmValue(value);
                mBleDevices.get(i).setmBattery(battery);
                mBleDevices.get(i).setmPid(pid);
            }
        }
    }
    public String getDevice(int index) {
        return mBleDevices.get(index).getmAddress();
    }

    @Override
    public int getCount() {
        return mBleDevices.size();
    }
    @Override
    public Object getItem(int position) {
        return getDevice(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    public BluetoothDevice getBluetoothDevice() {
        return bluetoothDevice;
    }
    @SuppressLint("InflateParams")
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        // get already available view or create new if necessary
        FieldReferences fields;
        if (convertView == null) {
            convertView = mInflater.inflate(R.layout.activity_scanning_item, null);
            fields = new FieldReferences();
            fields.deviceAddress = (TextView) convertView.findViewById(R.id.deviceAddress);
            fields.deviceName = (TextView) convertView.findViewById(R.id.deviceName);
            fields.deviceRssi = (TextView) convertView.findViewById(R.id.deviceRssi);
            fields.batteryLV = (TextView) convertView.findViewById(R.id.batteryLV);
            fields.smValue = (TextView) convertView.findViewById(R.id.smValue);
            fields.max = (EditText) convertView.findViewById(R.id.max);
            fields.min = (EditText) convertView.findViewById(R.id.min);
            fields.btconnectButton = (Button) convertView.findViewById(R.id.btconnect);
            convertView.setTag(fields);
        } else {
            fields = (FieldReferences) convertView.getTag();
        }
        final String name = mBleDevices.get(position).getmName();
        final String address = mBleDevices.get(position).getmAddress();
        final int rssi = mBleDevices.get(position).getmRSSI();
        final String ppid= String.valueOf(mBleDevices.get(position).getmPid());
//        Log.e("ththththth",name);
        String value = mBleDevices.get(position).getmValue();
//        Log.e("9966556",value);
        String rssiString = (rssi == 0) ? "N/A" : rssi + " dBm";
        fields.smValue.setVisibility(View.VISIBLE);
        String batLV = mBleDevices.get(position).getmBattery();
        if (ppid.equals("03")) {
            if(Float.parseFloat(value) >37.5||Float.parseFloat(value) < 35){
                fields.smValue.setTextColor(Color.RED);
            }else{
                fields.smValue.setTextColor(0xff0080ff);
            }
            fields.smValue.setText(value + "°C");
        }
        if(ppid.equals("02")||ppid.equals("06")){
            fields.smValue.setText(value+"%");
            if(Float.parseFloat(value) < 70){
                fields.smValue.setTextColor(0xff0080ff);
            }else{
                fields.smValue.setTextColor(Color.RED);
            }
        }
        if (ppid.equals("05")) {
            if (value.equals("0")) {
                fields.smValue.setText("");
            } else if (value.equals("1")) {
            }
        }
        //        Log.e("nnname",nnname);
        fields.batteryLV.setText(batLV + "%");
        fields.deviceName.setText(name);
        fields.deviceAddress.setText(address);
        fields.deviceRssi.setText(rssiString);
        fields.btconnectButton.setOnClickListener(view->{
            Log.e("click", "YOU CLICKED");
            dataToWrite = new byte[6];
            // 當 btconnect 被點擊時執行的程式碼
            int mind = Integer.parseInt(fields.min.getText().toString());
            int maxd = Integer.parseInt(fields.max.getText().toString());
            Log.e("mind", String.valueOf(mind));
            Log.e("maxd", String.valueOf(maxd));
            dataToWrite[0] = (byte) (4 & 0xFF);
            dataToWrite[1] = (byte) ((4 >> 8) & 0xFF);
            dataToWrite[2] = (byte) (mind & 0xFF);
            dataToWrite[3] = (byte) ((mind >> 8) & 0xFF);
            dataToWrite[4] = (byte) (maxd & 0xFF);
            dataToWrite[5] = (byte) ((maxd >> 8) & 0xFF);
            writeDataToCharacteristic(ch, dataToWrite);
            Log.e("writeCH", Arrays.toString(dataToWrite));
        });
        return convertView;
    }
    private class FieldReferences {
        TextView deviceName;
        TextView deviceRssi;
        TextView deviceAddress;
        TextView batteryLV;
        TextView smValue;
        EditText min;
        EditText max;
        Button btconnectButton;
    }
}
