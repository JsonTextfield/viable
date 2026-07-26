package com.jsontextfield.viable.data.repositories

import com.jsontextfield.viable.data.database.IViaRailDatabase
import com.jsontextfield.viable.data.database.entities.Shape
import com.jsontextfield.viable.data.database.entities.Station
import com.jsontextfield.viable.network.TrainService
import com.jsontextfield.viable.network.model.TrainApiModel

class TrainRepository(
    private val db: IViaRailDatabase,
    private val trainService: TrainService,
) : ITrainRepository {
    override suspend fun getTrains(): List<TrainApiModel> {
        return trainService.getTrains()
    }

    override suspend fun getStation(id: String): Station? {
        return db.getStation(id)
    }

    override suspend fun getLine(id: String): List<Shape> {
        return db.getPoints(id)
    }

}
