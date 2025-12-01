package net.dankito.datafinder.ui.api

import jakarta.ws.rs.Consumes
import jakarta.ws.rs.GET
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.QueryParam
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.dankito.datafinder.search.IndexQuery
import net.dankito.datafinder.ui.api.dto.FileDataIndexDto
import net.dankito.datafinder.ui.service.DataIndexerApiService

@Path("/api/v1")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
class DataIndexerResource(
    private val service: DataIndexerApiService,
) {

    private val scope = CoroutineScope(Dispatchers.IO)

    @GET
    @Path("/index")
    fun search(@QueryParam("query") query: String) =
        service.search(IndexQuery(query))

    @POST
    @Path("/index")
    fun index(dto: FileDataIndexDto): Response {
        scope.launch {
            service.indexAsync(dto)
        }

        return Response.accepted().build()
    }

    @GET
    @Path("/version")
    @Produces(MediaType.TEXT_PLAIN)
    fun getVersion(): String = "1.0.0"

}