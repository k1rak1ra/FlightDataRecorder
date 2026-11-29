package net.k1ra.flight_data_recorder_server.routes

import io.ktor.http.HttpStatusCode
import io.ktor.server.plugins.ratelimit.RateLimitName
import io.ktor.server.plugins.ratelimit.rateLimit
import io.ktor.server.response.respond
import io.ktor.server.response.respondBytes
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import net.k1ra.flight_data_recorder_server.viewmodel.fileManagement.NfsViewModel

fun Route.image() {
    rateLimit(RateLimitName("regular")) {
        route("/webapi/image/{name}") {
            get {
                val fileName = call.request.pathVariables["name"]!!

                if (NfsViewModel.fileExists(fileName))
                    call.respondBytes(NfsViewModel.getFile(fileName))
                else
                    call.respond(HttpStatusCode.NotFound)
            }
        }
    }
}