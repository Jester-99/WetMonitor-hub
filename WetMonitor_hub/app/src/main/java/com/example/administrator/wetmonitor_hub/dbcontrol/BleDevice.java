package com.example.administrator.wetmonitor_hub.dbcontrol;

import android.bluetooth.BluetoothDevice;

/**
*要在listview上顯示的資料，使用一個class負責儲存tag中各項數據，如:名子、ip address、pid等
*/
public class BleDevice implements Comparable<BleDevice> {
    private String mName;
    private String mAddress;
    private Integer mRSSI;
    private byte[] mRecord;
    private String mID1;
    private String mValue;
    private String mBattery;
    String name = "";
    private String mPid;

    public BleDevice(String mName, String mAddress, Integer mRSSI,
                     byte[] mRecord ,String ID1,String mPid) {
        // TODO Auto-generated constructor stub
        this.mName = mName;         //tag 名
        this.mAddress = mAddress;   //tag address
        this.mRSSI = mRSSI;         //tag rssi
        this.mRecord = mRecord;
        this.mID1 = ID1;
        this.mPid=mPid;             //tag pid
    }

    ///BleDevice基本get、set函數
    public void setmName(String mName) {
        this.mName = mName;
    }
    public String getmName() {
        return mName;
    }
    public String getmAddress() {
        return mAddress;
    }
    public void setmRSSI(Integer mRSSI) {
        this.mRSSI = mRSSI;
    }
    public Integer getmRSSI() {
        return mRSSI;
    }
    public byte[] getmRecord() {
        return mRecord;
    }
    public void setmPid(String mPid) {
        this.mPid = mPid;
    }
    public String getmPid() {
        return mPid;
    }
    public void setmValue(String ID1) {
        this.mValue = ID1;
    }
    public String getmValue() {
        return this.mValue;
    }
    public void setmBattery(String mBattery) {
        this.mBattery = mBattery;
    }
    public String getmBattery() {
        return this.mBattery;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getName() {
        return name;
    }
    public void clear() {
        this.mName = "";
        this.mAddress = "";
    }
    /**
     * 判斷相等
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (!(obj instanceof BleDevice)) return false;
        BleDevice other = (BleDevice) obj;
        if (mAddress == null) {
            return other.mAddress == null;
        } else if (!mAddress.equals(other.getmAddress()))
            return false;
        return true;
    }
    @Override
    public int compareTo(BleDevice o) {
        // TODO Auto-generated method stub
        if ((getmRecord()[4] & 0xff) == (o.getmRecord()[4] & 0xff))
            return 0;
        if (getmRecord() == null)
            return -1;
        if (o.getmRecord() == null)
            return 1;
        if ((getmRecord()[4] & 0xff) > (o.getmRecord()[4] & 0xff))
            return -1;
        return 1;
    }
}