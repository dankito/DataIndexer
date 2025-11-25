package net.dankito.data.ui.api

import jakarta.ws.rs.Consumes
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType

@Path("/data-indexer/api/v1")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
class DataIndexerResource {

    @GET
    @Path("/version")
    @Produces(MediaType.TEXT_PLAIN)
    fun getVersion(): String = "1.0.0"

}