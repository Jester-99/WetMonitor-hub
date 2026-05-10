package com.example.administrator.wetmonitor_hub.wetMonitor;
import static android.widget.Toast.LENGTH_SHORT;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.UUID;

import android.widget.TextView;
import android.widget.Toast;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.ListActivity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnClickListener;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.LocationManager;
//import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Message;
import android.support.annotation.NonNull;
import android.support.v4.app.ActivityCompat;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.example.administrator.wetmonitor_hub.R;
public class MainActivity extends ListActivity {
    //    static BluetoothAdapter btAdapter = BluetoothService.bluetoothAdapter;
    //    private boolean mConnected = false;
    private SharedPreferences mSharedPreferences;//可以記錄上次使用的資料
    private static final String DATA = "DATA";
    private static final String FIRST = "FIRST";
    private static final String IPIP = "IPIP";
    private static final String HUB = "HUB";
    private static final String TEST = "TEST";
    private static int firstopen=0;
    String hubnum="",all=null,tag31byte="",save=null,macmac="",TESTDATA="",TESTMAC="";
    String address, rs, str, deviceName=null,data = "",ip="";
    //    NetworkInfo info;
    int intValue , five=0,oo=0,sec=0,test=0;
    ArrayList<String> hubname = new ArrayList<>();
    ArrayList<String> hubdata = new ArrayList<>();
    ArrayList<String> hubaddress = new ArrayList<>();//紀錄傳送過的tag mac address資料 ，可將此arraylist當作收過tag的目錄來看
    ArrayList<Integer> hubtimer = new ArrayList<>();
    TextView Readmin ;
    TextView Readmax ;
    public static boolean mScanning = false;
    private DeviceListAdapter mDevicesListAdapter = null;
    private Context mContext;
    private BluetoothManager mBluetoothManager;
    private static BluetoothAdapter mBluetoothAdapter;
    static Context mParent;
    static BluetoothGattCharacteristic ch = null;
    byte[] dataToWrite;
    //    mParent = getApplicationContext();
    private SimpleDateFormat df,td;
    Calendar mCalendar;
    String sss,value="",kkk;
    static String re = "";
    static boolean bl = false;
    byte[] rawValue ;
    int firstlog=0,second,openble,timeToUpload=0;
    public static String mac = null;
    WifiManager mWifiManager;
    WifiInfo mWifiInfo;
    private BluetoothDevice mSelectedBluetoothDevice;
    private static BluetoothGatt mBluetoothGatt;
    private BluetoothGattService mBluetoothSelectedService;
    private BluetoothDevice mBluetoothDevice =null;
    UUID blueserverlink = UUID.fromString("00001809-0000-1000-8000-00805f9b34fb"); //"Health Thermometer"
    UUID bluereadcode = UUID.fromString("00002a21-0000-1000-8000-00805f9b34fb");  //Measurement Interval
    private static final int ACCESS_COARSE_LOCATION_REQUEST_CODE = 1;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //可以記錄上次使用的資料，資料的儲存格式是XML檔，可供app讀取
        //取得SharedPreferences物件
        mSharedPreferences = getSharedPreferences(DATA, MODE_PRIVATE);//MODE_PRIVATE:只允許本應用程式內存取﹑檔名為DATA.xml。
        hubnum=mSharedPreferences.getString(HUB, "WetHub");        //讀取上次存取的資料(型態為String)//取到hubname
        mSharedPreferences.edit()//寫入設定檔
                .putString(HUB, hubnum)//資料標籤為HUB
                .commit();//真正寫入
        test= Integer.parseInt(mSharedPreferences.getString(TEST,"0"));//讀取上次使用的資料，資料標籤為TEST(紀錄是否進入前就讓應用程式到背景執行(目前沒什麼用到))
        readData();//讀取之前寫入的資料(firstopen)//是否為第一次進入
        CheckFirstIn();//確認是否第一次開啟app，若是的話需要輸入伺服器IP
        ip=mSharedPreferences.getString(IPIP, "");//讀取檔案DATA.xml裡面，標籤為IPIP的資料

        getWindow().setFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON, WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getActionBar().setTitle(hubnum);//設定動作欄的標題(Hub Name)
        mContext = MainActivity.this;
        mWifiManager = (WifiManager) mContext.getSystemService(Context.WIFI_SERVICE);//返回一個系統級的服務(返回型態Object)
        mWifiInfo = mWifiManager.getConnectionInfo();
        /*返回有關當前Wi-Fi連接的動態信息（如果有）。
        在連接狀態下，訪問SSID和BSSID需要與getScanResults（）相同的權限。 如果不允許這樣的訪問，WifiInfo.getSSID（）將返回“<unknown ssid>”並且WifiInfo.getBSSID（）將返回“02：00：00：00：00：00”。*/
        enableBLE();//開啟定位系統
        //抓藍芽控制器
        mBluetoothManager = (BluetoothManager) mContext.getSystemService(Context.BLUETOOTH_SERVICE);
        mBluetoothAdapter = mBluetoothManager.getAdapter();
        mBluetoothAdapter.startLeScan(leScanDeviceCallback);//取得藍芽發送的資料

        if (!getPackageManager().hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)) {     //檢查藍芽可不可以使用，PackageManager
            Toast.makeText(this, R.string.ble_not_supported, Toast.LENGTH_SHORT).show();
            finish();

        } else {
            if (!mBluetoothAdapter.isEnabled()) {//藍芽若沒打開
                mBluetoothAdapter.enable();//自動打開藍芽
            }
        }
        mac = getMacAddress(mContext);
        mDevicesListAdapter = new DeviceListAdapter(this);
        setListAdapter(mDevicesListAdapter);
        // Automatically start scanning for devices
        mScanning = true;

        setListener();
    }
    public void setListener(){
        Log.e("MainActivity", "setListener");
    }
    public String getMacAddress(Context context) {
        WifiManager wifiMan = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        WifiInfo wifiInf = wifiMan.getConnectionInfo();
        return wifiInf.getMacAddress();
    }
    private void readData() {//讀取之前寫入的資料
        firstopen = mSharedPreferences.getInt(FIRST, 0);//讀取之前寫入的整數值
    }

    private void saveData() {//儲存
        mSharedPreferences.edit()
                .putInt(FIRST, 1)
                .commit();
    }
    private void CheckFirstIn() {//確認是否為第一次進入，是的話讓使用者輸入IP，預設IP為120.105.161.186
        if (firstopen==0||test==0) {
            //自訂對話框(樣式為connect.xml)，輸入模式
            final View item = LayoutInflater.from(MainActivity.this).inflate(R.layout.connect, null);
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle(R.string.input_ip)//設定標題"請輸入IP"  R.string.input_ip在string.xml裡面有紀錄
                    .setView(item)//設定畫面
                    .setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {//點選確定
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            EditText editText = (EditText) item.findViewById(R.id.editText3);
                            if (editText.getText().toString().equals("")) {//IP預設為120.105.161.186
                                ip = "120.105.161.186";
                            } else {
                                ip = editText.getText().toString();
                            }
                            test=1;//設定過伺服器端IP
                            mSharedPreferences = getSharedPreferences(DATA, MODE_PRIVATE);//寫入記錄檔DATA.xml，
                            mSharedPreferences.edit()//寫入記錄檔
                                    .putString(IPIP,ip)//將取到的IP寫入DATAxml檔案，標籤為IPIP
                                    .putString(TEST, String.valueOf(test))//將取到的test值寫入DATAxml檔案，標籤為TEST
                                    .commit();//真正寫入
                        }
                    })
                    .show();
        }
    }
    @Override
    protected void onResume() {//應用程式暫停的時候
        super.onResume();
    }
    //藍芽資料
    private BluetoothAdapter.LeScanCallback leScanDeviceCallback = new BluetoothAdapter.LeScanCallback() {
        @Override
        public void onLeScan(final BluetoothDevice device, final int rssi, final byte[] record) {
            deviceName =device.getName();//取得tag名稱
            if (deviceName!=null) {//有取到裝置的話才往下做
                oo = 0;//辨認是否為新的tag 預設為0
                macmac="";
                address = device.getAddress();      //Log.e("函式取到的mac address:", address);//取到tag的mac address
                rs = String.valueOf(rssi);          //Log.e("rssi:", rs);//取到tag的rssi
                intValue = (int) (record[13] & 0xFF);//取到封包資料(型態int)
                str = String.valueOf(intValue);//將封包資料轉為string
                //先辨識是否為曾經收過的tag(這裡可以改成先看看hubaddress裡面有沒有這個address)
                mBluetoothAdapter.stopLeScan(leScanDeviceCallback);
//                connectToDevice(address);
                for (int i = 0; i <hubaddress.size(); i++) {
                    if(!hubaddress.isEmpty()) {
                        if (address.equals(hubaddress.get(i))) {//若曾經收過這個tag
                            hubname.set(i,deviceName);
                            hubdata.set(i,str);//取得封包資料
                            hubaddress.set(i,address);
                            hubtimer.set(i,0);//表示有收過時間歸零
                            sec=i;
                            oo = 1;
                            break;
                        }
                    }
                }
                if (oo != 1) {
                    hubname.add( deviceName);
                    hubdata.add( str);
                    hubaddress.add( address);
                    hubtimer.add(0);
                    sec=hubaddress.size()-1;
//                    Log.e("kkkkkkkkkk", String.valueOf(sec));
                }
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        // 更新 UI 顯示裝置列表
                        mDevicesListAdapter.notifyDataSetChanged();
                        try {
                            ArrayList<String> intValueArray = new ArrayList<>();
                            data = "";
//                            Log.e("recordlength", String.valueOf(record.length));
                            for (int i = 0; i < record.length; i++) {
                                String hexString = Integer.toHexString(Byte.valueOf(record[i]).intValue() & 0xff);        //toHexString()->轉16進位
                                if (hexString.length() == 1) {
                                    hexString = "0" + hexString;
                                }
                                intValueArray.add(hexString);
                                data += intValueArray.get(i);
                            }
                            //Log.e("封包資料:",data);//62byte
                            mCalendar = Calendar.getInstance();
                            df = new SimpleDateFormat("yyyy/MM/dd-HH:mm:ss"); //今天時間(包含時分秒)
                            sss = df.format(mCalendar.getTime());
                            td = new SimpleDateFormat("yyyy-MM-dd");   //今天日期
                            kkk = td.format(mCalendar.getTime());
                            firstlog++;
                            tag31byte=data.toUpperCase().substring(0,62);   //31byte
                            String hsmac=data.toUpperCase().substring(84,96);  //62byte裡的addr
                            //Log.e("前31byte的資料",tag31byte);
                            for(int i=0;i<12;i++){//把mac address加上分號
                                if(i%2==0){
                                    macmac =macmac+hsmac.substring(i,i+1);
                                }else{
                                    if(i!=11){
                                        macmac=macmac+hsmac.substring(i,i+1)+":";
                                    }else{
                                        macmac=macmac+hsmac.substring(i,i+1);
                                    }
                                }
                            }
                            address = device.getAddress();
//                            Log.e("mac address",macmac);
                            if(data.substring(10 , 14).equals("9687") ) {
                                if(address.equals(macmac)){
                                    TESTDATA = data;
                                    TESTMAC = macmac;
                                    //Log.e("函式取到的mac address:", address);//取到tag的mac
                                    String batteryStr = data.substring(56, 58);//電量
                                    int batteryInt = Integer.parseInt(batteryStr, 16);
//                                    Log.e("華星底層MAC",address);
//                                    Log.e("華星封包MAC",macmac);
                                    hubnum = mSharedPreferences.getString(HUB, "");
//                                Log.e("前31byte: ",tag31byte);
                                    if (data.substring(8, 10).equals("ff") || data.substring(8, 10).equals("FF") ) {
                                        logToDisplay(device.getName(), macmac, data.toUpperCase().substring(0, 62), rssi, batteryInt + "");
                                    }
                                    if(all==null&&save==null){//當為五筆資料中的第一筆
                                        hubnum = mSharedPreferences.getString(HUB, "");
                                        all="";
                                        all=macmac+","+tag31byte +","+hubnum+","+String.valueOf(sss);//單個tag 要傳送的內容
                                        save="";
                                        save=value+","+rs;
                                        five++;
                                    }else {//不為五筆資料的第一筆=>直接往後加
                                        hubnum = mSharedPreferences.getString(HUB, "");
                                        all=all+","+macmac+","+tag31byte+","+hubnum+","+String.valueOf(sss);
                                        save=save+","+value+","+rs;
                                        five++;
//                                    Log.e("all",all);
                                    }
                                }
                            }
                        } catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                });
            }
        }
    };
    @Override
    protected void onPause() {
        super.onPause();
        saveData();
    };
    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
    private void enableBLE()//開啟定位系統
    {
        if (Build.VERSION.SDK_INT >= 23)
        {
            final LocationManager LocManager = (LocationManager) getSystemService( Context.LOCATION_SERVICE );
            //檢查手機的定位功能是否已開啟
            if (LocManager.isProviderEnabled( LocationManager.GPS_PROVIDER ))
            {
                if ( ActivityCompat.checkSelfPermission(MainActivity.this, Manifest.permission.ACCESS_COARSE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED )
                {
                    //已經授權APP使用定位服務，接著的動作
                }
                else
                {
                    //尚未授權使用定位服務時，向使用者詢問。
                    ActivityCompat.requestPermissions(MainActivity.this,
                            new String[]{android.Manifest.permission.ACCESS_COARSE_LOCATION},
                            ACCESS_COARSE_LOCATION_REQUEST_CODE);
                }
            }
            else
            {
                //詢問是否要開啟手機定位功能
                AlertDialog.Builder ad = new AlertDialog.Builder(this);
                ad.setTitle("需啟動定位功能");
                ad.setMessage("啟用定位功能才可進行藍芽連線");
                ad.setCancelable(false); // 避免點選畫面其他地方而關閉 AlertDialog
                ad.setPositiveButton("Yes", new DialogInterface.OnClickListener()
                {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i)
                    {
                        startActivity(new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                    }
                });
                ad.setNegativeButton("No" , new OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                    }
                });
                ad.show();
            }
        }
    }
    private void logToDisplay(final String name, final String Address,                          //把資料丟到DeviceListAdapter
                              final String data, final int RSSI, final String battery) {
        runOnUiThread(new Runnable() {
            public void run() {
                String pid = data.substring(18, 20);
//                Log.e("batteryyy",battery);
                if (pid.equals("03")) {
                    value = transValue(data);//在BleDevice 的自訂函數//12~15bytes
//                    Log.e("temp",value);
                } else if (pid.equals("02")) {//02 is wetness
                    String value_string = data.substring(26, 28); //13bytes
                    int wet_value = Integer.parseInt(value_string, 16);
                    value = String.valueOf(wet_value);
//                    Log.e("wet",value);
                }else if (pid.equals("06")) {
                    String value_string = data.substring(26, 28); //13bytes
                    int wet_value = Integer.parseInt(value_string, 16);
                    value = String.valueOf(wet_value);
                }else if ( pid.equals("05")) {
                    String value_string = data.substring(20, 21);
//                    Log.e("spb",value_string);
                    if(value_string.equals("0")){
                        value="0";
                    }else{
                        value="1";
                    }
                }
                mDevicesListAdapter.addDevice(name, Address, RSSI, value, battery,pid);
                mDevicesListAdapter.notifyDataSetChanged();                                    //更新listview
                /*只知道第16byte是電量  第21~24byte是第一溫度  第26~29byte是第二溫度*/
                // 點擊列表時，保存選中的藍芽裝置
                getListView().setOnItemClickListener(new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
//                        mSelectedBluetoothDevice = mDevicesListAdapter.getDevice(position).getBluetoothDevice();
                        // 可以在這裡顯示一些 UI 提示，表示已經選中了裝置
                    }
                });
            }
        });
    }
    public String transValue(String ID1) {
        byte data1 = (byte) (Integer.parseInt(ID1.substring(40, 42), 16) & 0xff);
        byte data2 = (byte) (Integer.parseInt(ID1.substring(42, 44), 16) & 0xff);
        byte data3 = (byte) (Integer.parseInt(ID1.substring(44, 46), 16) & 0xff);
        byte data4 = (byte) (Integer.parseInt(ID1.substring(46, 48), 16) & 0xff);
        float tem = bytesToFloat(data1, data2, data3, data4);//decodeTempLevel(data,0);
        return tem + "";
    }
    // transform data
    /**
     * Convert signed bytes to a 32-bit short float value.
     */
    float bytesToFloat(byte b0, byte b1, byte b2, byte b3) {
        int mantissa = unsignedToSigned(unsignedByteToInt(b0) + (unsignedByteToInt(b1) << 8) + (unsignedByteToInt(b2) << 16), 24);
        return (float) (mantissa * Math.pow(10, b3));
    }
    /**
     * Convert a signed byte to an unsigned int.
     */
    int unsignedByteToInt(byte b) {
        return b & 0xFF;
    }
    /**
     * Convert an unsigned integer value to a two's-complement encoded signed value.
     */
    int unsignedToSigned(int unsigned, int size) {
        if ((unsigned & (1 << size - 1)) != 0) {
            unsigned = -1 * ((1 << size - 1) - (unsigned & ((1 << size - 1) - 1)));
        }
        return unsigned;
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == ACCESS_COARSE_LOCATION_REQUEST_CODE)
        {
            if ( grantResults[0] != PackageManager.PERMISSION_GRANTED )
            {
                //當使用者不同意授權時，顯示出訊息
                Toast.makeText(this,"Please make the Location enabled, otherwise you can't connect to the BLE device.",Toast.LENGTH_SHORT).show();
                // showMsgByAD(null, "Please make the Location enabled, otherwise you can't connect to the BLE device.");
            }
        }
    }
    //===================================藍芽連線區=======================================
//    private void connectToDevice(String deviceAddress) {
//        Log.e("deviceAddress",deviceAddress);
//        mBluetoothDevice = mBluetoothAdapter.getRemoteDevice(deviceAddress);
//        mBluetoothGatt = mBluetoothDevice.connectGatt(this, false, mGattCallback);
//    }
//    private final BluetoothGattCallback mGattCallback = new BluetoothGattCallback() {
//        @Override
//        public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
//            super.onConnectionStateChange(gatt, status, newState);
//            Log.e("連線_連線狀態改變","onConnectionStateChange");
//            Message msg = new Message();
//            if (newState == BluetoothProfile.STATE_CONNECTED) {
//                Log.i("BluetoothGattCallback", "Connected to GATT server.");
//                // 连接成功，可以进行后续操作
//                mBluetoothGatt.discoverServices();   //開始搜尋服務
//                Log.e("writeCharacter1", String.valueOf(mBluetoothGatt));
//                Log.e("連線_mBluetoothGatt", String.valueOf(mBluetoothGatt));
//                msg.what = 1 ;
//            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
//                Log.i("BluetoothGattCallback", "Disconnected from GATT server.");
//                // 连接断开，可以处理相应的逻辑
//                mBluetoothGatt.close();
//                mBluetoothDevice = mBluetoothAdapter.getRemoteDevice(address);
//                Log.e("連線失敗值", String.valueOf(newState));
//                Log.e("連線_mBluetoothGatt", String.valueOf(mBluetoothGatt));
//                mBluetoothGatt = mBluetoothDevice.connectGatt(mParent, false, mGattCallback);
//            }
//        }
//        //===================================GATT特徵值=======================================
//        @Override
//        public void onServicesDiscovered(BluetoothGatt gatt, int status) {
//            Log.e("連線_搜尋到服務","onServicesDiscovered");
//            Log.e("disc",String.valueOf(status)); //0成功
//            if (status == BluetoothGatt.GATT_SUCCESS) {
//                mBluetoothSelectedService = mBluetoothGatt.getService(blueserverlink);
//                ch = mBluetoothSelectedService.getCharacteristic(bluereadcode);
//                Log.e("write", String.valueOf(ch));
//                Log.e("write", String.valueOf(bluereadcode));
//                // 讀GATT
//                mBluetoothGatt.readCharacteristic(ch);
//            }
//        }
//        @Override
//        public void onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
//            Log.e("連線_讀取參數","onCharacteristicRead");
//            Log.e("read123",String.valueOf(status));     //0成功
//            if (status == BluetoothGatt.GATT_SUCCESS) {
//                // 读取特征值成功，处理你的数据
//                getWetParameter(characteristic) ;
//                byte[] data = characteristic.getValue();
//                Log.i("CharacValue", Arrays.toString(data));
//                Readmin = findViewById(R.id.readmin);
//                Readmin.setText(Arrays.toString(data));
//            }
////            disconnect();
//        }
//    };
//    static public void writeDataToCharacteristic(final BluetoothGattCharacteristic ch,final byte[] dataToWrite) {
//        if (mBluetoothAdapter == null || mBluetoothGatt == null ||ch == null) return;
//        ch.setValue(dataToWrite);
//        Log.e("writeCharacteristic1", Arrays.toString(dataToWrite));
//        byte [] raw;
//        raw = ch.getValue();
//        for(int i = 0;i < 6;i++){
//            Log.e("raw["+i+"]", String.valueOf(raw[i]));
//        }
//        bl = mBluetoothGatt.writeCharacteristic(ch);
//        Log.e("writeCharacteristic2", String.valueOf(bl));
//        if (bl){
//            Log.d("WriteCharacteristic", "Characteristic write successful");
//        }else {
//            Log.e("WriteCharacteristic", "Characteristic write failed");
//        }
//        mBluetoothGatt.readCharacteristic(ch);
//        disconnect();
//    }
//    public void getWetParameter(BluetoothGattCharacteristic characteristic) {
//        if (mBluetoothAdapter == null || mBluetoothGatt == null || characteristic == null) return;
//        rawValue = characteristic.getValue();
//        for(int i = 0;i < 6;i++){
//            Log.e("setup_raw["+i+"]", String.valueOf(rawValue[i]));
//        }
//    }
//    static public void disconnect() {
//        mBluetoothGatt.disconnect();
//        mBluetoothGatt.close();
//        Log.e("Setup連線", "結束連線");
//    }
//    private void showToast(String message) {
//        runOnUiThread(() -> Toast.makeText(this, message, Toast.LENGTH_SHORT).show());
//    }
}