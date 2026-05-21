package com.gustavo.controle_energy.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.gustavo.controle_energy.models.Device;

import java.util.List;

@Dao
public interface DeviceDao {

    @Insert
    void insert(Device device);

    @Query("SELECT * FROM devices")
    List<Device> getAll();

    @Delete
    void delete(Device device);

}