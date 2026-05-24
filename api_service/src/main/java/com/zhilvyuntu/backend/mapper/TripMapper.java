package com.zhilvyuntu.backend.mapper;

import com.zhilvyuntu.backend.model.entity.TripEntity;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface TripMapper {

    @Select("SELECT * FROM trips ORDER BY created_at DESC")
    List<TripEntity> findAll();

    @Select("SELECT * FROM trips WHERE trip_id = #{tripId}")
    TripEntity findById(String tripId);

    @Insert("INSERT INTO trips (trip_id, destination, summary, itinerary_data) " +
            "VALUES (#{tripId}, #{destination}, #{summary}, #{itineraryData}) " +
            "ON DUPLICATE KEY UPDATE " +
            "destination = #{destination}, " +
            "summary = #{summary}, " +
            "itinerary_data = #{itineraryData}")
    int save(TripEntity trip);

    @Delete("DELETE FROM trips WHERE trip_id = #{tripId}")
    int deleteById(String tripId);
}
