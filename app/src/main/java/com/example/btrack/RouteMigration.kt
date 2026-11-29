
package com.example.btrack

import com.google.firebase.firestore.FirebaseFirestore

object RouteMigration {

    fun uploadRoutes(
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    ) {

        val db = FirebaseFirestore.getInstance()
        val routes = RouteData.getAllRoutes()

        val batch = db.batch()

        for (route in routes) {

            val routeRef = db.collection("routes")
                .document(route.routeId)

            val stopsList = route.stops.map { stop ->

                hashMapOf<String, Any?>(
                    "stopNumber" to stop.stopNumber,
                    "stopName" to stop.stopName,
                    "pickupTime" to stop.pickupTime,
                    "latitude" to stop.coordinate?.latitude,
                    "longitude" to stop.coordinate?.longitude
                )
            }

            val routeData = hashMapOf<String, Any?>(
                "routeId" to route.routeId,
                "routeName" to route.routeName,
                "startingPoint" to route.startingPoint,
                "startingTime" to route.startingTime,
                "campusArrivalTime" to route.campusArrivalTime,
                "rosterEffectiveDate" to route.rosterEffectiveDate,
                "stops" to stopsList
            )

            batch.set(routeRef, routeData)
        }

        batch.commit()
            .addOnSuccessListener {
                onSuccess("Successfully uploaded ${routes.size} routes!")
            }
            .addOnFailureListener { exception ->
                onFailure(exception)
            }
    }
}
